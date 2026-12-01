package com.lttbdt.homnayangi.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.lttbdt.homnayangi.data.model.Food
import com.lttbdt.homnayangi.data.model.Restaurant
import com.lttbdt.homnayangi.data.model.SpinHistoryItem
import com.lttbdt.homnayangi.data.model.normalizeMainGroup
import com.lttbdt.homnayangi.data.remote.ApiClient
import com.lttbdt.homnayangi.data.remote.BackendLoginRequest
import com.lttbdt.homnayangi.data.remote.FavoriteActionRequest
import com.lttbdt.homnayangi.data.remote.FirebaseSyncRequest
import com.lttbdt.homnayangi.data.remote.SpinEventRequest
import com.lttbdt.homnayangi.data.remote.SpinSyncEntry
import com.lttbdt.homnayangi.data.remote.TokenManager
import com.lttbdt.homnayangi.data.remote.UserSyncStateRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

data class UserProfileState(
    val userName: String = "Khách Ẩn Danh",
    val userEmail: String = "",
    val photoUrl: String? = null,
    val isGuest: Boolean = true,
    val defaultBudget: Int = 100000
)

fun Food.formattedPrice(): String {
    val formatter = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"))
    return "${formatter.format(price)}đ"
}

fun SpinHistoryItem.formattedTime(): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault())
    return sdf.format(Date(timestampMillis))
}

object FoodRepository {
    private const val TAG = "FoodRepository"
    private const val PREFS_NAME = "hom_nay_an_gi_prefs_v3"
    private const val KEY_FAVORITES = "favorite_ids"
    private const val KEY_HISTORY = "spin_history_json"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_PHOTO_URL = "user_photo_url"
    private const val KEY_IS_GUEST = "is_guest"
    private const val KEY_DEFAULT_BUDGET = "default_budget"
    private const val KEY_LOCAL_GUEST_ACTIVE = "is_local_guest_active"
    private const val KEY_LOCAL_GUEST_UID = "local_guest_uid"

    private val gson = Gson()
    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val authMutex = Mutex()
    private val initStarted = AtomicBoolean(false)

    @Volatile
    private var prefs: SharedPreferences? = null

    @Volatile
    private var appContextRef: Context? = null

    @Volatile
    private var isLocalGuestActiveCached: Boolean = false

    @Volatile
    private var hasCompletedInitialBackendSync: Boolean = false

    private val _foods = MutableStateFlow<List<Food>>(emptyList())
    val foods: StateFlow<List<Food>> = _foods.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    private val _spinHistory = MutableStateFlow<List<SpinHistoryItem>>(emptyList())
    val spinHistory: StateFlow<List<SpinHistoryItem>> = _spinHistory.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfileState())
    val userProfile: StateFlow<UserProfileState> = _userProfile.asStateFlow()

    var userName: String
        get() = _userProfile.value.userName
        set(value) {
            _userProfile.value = _userProfile.value.copy(userName = value)
            repoScope.launch(Dispatchers.IO) {
                prefs?.edit()?.putString(KEY_USER_NAME, value)?.apply()
            }
        }

    var userEmail: String
        get() = _userProfile.value.userEmail
        set(value) {
            _userProfile.value = _userProfile.value.copy(userEmail = value)
            repoScope.launch(Dispatchers.IO) {
                prefs?.edit()?.putString(KEY_USER_EMAIL, value)?.apply()
            }
        }

    var isGuest: Boolean
        get() = _userProfile.value.isGuest
        set(value) {
            _userProfile.value = _userProfile.value.copy(isGuest = value)
            repoScope.launch(Dispatchers.IO) {
                prefs?.edit()?.putBoolean(KEY_IS_GUEST, value)?.apply()
            }
        }

    var defaultBudget: Int
        get() = _userProfile.value.defaultBudget
        set(value) {
            _userProfile.value = _userProfile.value.copy(defaultBudget = value)
            repoScope.launch(Dispatchers.IO) {
                prefs?.edit()?.putInt(KEY_DEFAULT_BUDGET, value)?.apply()
            }
        }

    var isLocalGuestActive: Boolean
        get() = isLocalGuestActiveCached
        set(value) {
            isLocalGuestActiveCached = value
            repoScope.launch(Dispatchers.IO) {
                prefs?.edit()?.putBoolean(KEY_LOCAL_GUEST_ACTIVE, value)?.apply()
            }
        }

    fun hasActiveSession(): Boolean {
        return FirebaseAuth.getInstance().currentUser != null || isLocalGuestActiveCached
    }

    /**
     * Non-blocking initialization: returns immediately on Main Thread and performs all
     * SharedPreferences, JSON parsing, and API synchronization on Dispatchers.IO.
     */
    fun init(context: Context) {
        val appContext = context.applicationContext
        appContextRef = appContext
        if (!initStarted.compareAndSet(false, true)) return

        repoScope.launch(Dispatchers.IO) {
            TokenManager.init(appContext)
            val sp = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs = sp
            isLocalGuestActiveCached = sp.getBoolean(KEY_LOCAL_GUEST_ACTIVE, false)

            // 1. Load local assets/foods.json on Dispatchers.IO
            if (_foods.value.isEmpty()) {
                _foods.value = loadFoodsFromAssets(appContext)
            }

            // 2. Load favorites on Dispatchers.IO
            val savedFavs = sp.getStringSet(KEY_FAVORITES, null)
            if (savedFavs != null) {
                _favoriteIds.value = savedFavs.toSet()
            } else {
                val seedFavs = _foods.value.take(4).map { it.id }.toSet()
                _favoriteIds.value = seedFavs
                sp.edit().putStringSet(KEY_FAVORITES, seedFavs).apply()
            }

            // 3. Load spin history on Dispatchers.IO
            val historyJson = sp.getString(KEY_HISTORY, null)
            if (!historyJson.isNullOrBlank()) {
                try {
                    val historyType = object : TypeToken<List<SpinHistoryItem>>() {}.type
                    val items: List<SpinHistoryItem> = gson.fromJson(historyJson, historyType) ?: emptyList()
                    _spinHistory.value = items.map { item ->
                        item.copy(food = item.food.copy(mainGroup = normalizeMainGroup(item.food.mainGroup)))
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to parse cached spin history: ${e.message}")
                }
            }

            val savedBudget = sp.getInt(KEY_DEFAULT_BUDGET, 100000)
            _userProfile.value = _userProfile.value.copy(defaultBudget = savedBudget)

            // 4. Sync user profile & Backend on Dispatchers.IO
            val currentFirebaseUser = FirebaseAuth.getInstance().currentUser
            syncFromFirebaseUserInternal(currentFirebaseUser)

            if (currentFirebaseUser != null || isLocalGuestActiveCached) {
                val authed = ensureBackendAuthenticated(
                    firebaseUser = currentFirebaseUser,
                    forceSync = true
                )
                if (authed) {
                    syncFavoritesAndHistoryWithBackend(currentFirebaseUser)
                }
            }

            // 5. Fetch live foods from Backend REST API -> Firestore -> assets/foods.json
            refreshFoodsInternal(appContext)
        }
    }

    fun ensureSyncedOnScreenOpen() {
        repoScope.launch(Dispatchers.IO) {
            val currentFirebaseUser = FirebaseAuth.getInstance().currentUser
            if (currentFirebaseUser == null && !isLocalGuestActiveCached) return@launch

            if (!hasCompletedInitialBackendSync || TokenManager.getToken().isNullOrBlank()) {
                val authed = ensureBackendAuthenticated(
                    firebaseUser = currentFirebaseUser,
                    forceSync = true
                )
                if (authed) {
                    syncFavoritesAndHistoryWithBackend(currentFirebaseUser)
                    refreshFoodsInternal(appContextRef)
                }
            }
        }
    }

    fun refreshFoods(context: Context? = appContextRef) {
        repoScope.launch(Dispatchers.IO) {
            refreshFoodsInternal(context)
        }
    }

    private suspend fun refreshFoodsInternal(context: Context? = appContextRef) {
        // 1. Try Backend REST API: GET /api/foods
        val backendFoods = try {
            val response = ApiClient.apiService.getFoods()
            if (response.isSuccessful) {
                ApiClient.parseFoodsResponse(response.body())
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Backend GET /api/foods unreachable, falling back: ${e.message}")
            emptyList()
        }

        if (backendFoods.isNotEmpty()) {
            _foods.value = backendFoods
            val foodMap = backendFoods.associateBy { it.id }
            if (_spinHistory.value.isNotEmpty()) {
                _spinHistory.value = _spinHistory.value.map { item ->
                    val freshFood = foodMap[item.food.id]
                    if (freshFood != null) item.copy(food = freshFood) else item
                }
            }
            Log.d(TAG, "Loaded ${backendFoods.size} foods from Backend REST API")
            return
        }

        // 2. Fallback to Cloud Firestore ("foods" collection)
        val firestoreFoods = try {
            val snapshot = FirebaseFirestore.getInstance()
                .collection("foods")
                .get()
                .await()
            snapshot.documents.mapNotNull { doc ->
                try {
                    val restMap = doc.get("restaurant") as? Map<*, *>
                    val restaurant = Restaurant(
                        name = (restMap?.get("name") as? String)
                            ?: doc.getString("restaurantName").orEmpty().ifBlank { "Quán Ngon Sài Gòn" },
                        address = (restMap?.get("address") as? String)
                            ?: doc.getString("restaurantAddress").orEmpty().ifBlank { "TP. Hồ Chí Minh" },
                        lat = (restMap?.get("lat") as? Number)?.toDouble() ?: 10.7769,
                        lng = (restMap?.get("lng") as? Number)?.toDouble() ?: 106.7009
                    )
                    val name = doc.getString("name").orEmpty()
                    if (name.isBlank()) return@mapNotNull null
                    Food(
                        id = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id,
                        name = name,
                        price = (doc.getLong("price") ?: 35000L).toInt(),
                        mainGroup = normalizeMainGroup(doc.getString("mainGroup")),
                        subCategory = doc.getString("subCategory").orEmpty(),
                        rarity = doc.getString("rarity").orEmpty().ifBlank { "THƯỜNG" },
                        isVegetarian = doc.getBoolean("isVegetarian") ?: false,
                        rating = doc.getDouble("rating") ?: 4.8,
                        description = doc.getString("description").orEmpty(),
                        imageUrl = (doc.getString("imageUrl") ?: doc.getString("image_url")).orEmpty().trim(),
                        restaurant = restaurant
                    )
                } catch (_: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Firestore fallback unavailable, using assets/foods.json: ${e.message}")
            emptyList()
        }

        if (firestoreFoods.isNotEmpty()) {
            _foods.value = firestoreFoods
            Log.d(TAG, "Loaded ${firestoreFoods.size} foods from Firestore")
            return
        }

        // 3. Fallback to local assets/foods.json
        if (_foods.value.isEmpty() && context != null) {
            _foods.value = loadFoodsFromAssets(context)
        }
    }

    private fun loadFoodsFromAssets(context: Context): List<Food> {
        return try {
            val jsonString = context.assets.open("foods.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<Food>>() {}.type
            val loaded: List<Food> = gson.fromJson(jsonString, listType) ?: emptyList()
            loaded.map { it.copy(mainGroup = normalizeMainGroup(it.mainGroup)) }
        } catch (e: Exception) {
            Log.w(TAG, "Failed loading assets/foods.json: ${e.message}")
            emptyList()
        }
    }

    fun activateLocalGuestSession() {
        isLocalGuestActiveCached = true
        val currentBudget = _userProfile.value.defaultBudget
        _userProfile.value = UserProfileState(
            userName = "Khách Ẩn Danh",
            userEmail = "Phiên Khách cục bộ (Local Guest)",
            photoUrl = null,
            isGuest = true,
            defaultBudget = currentBudget
        )

        repoScope.launch(Dispatchers.IO) {
            val sp = prefs
            val existingUid = sp?.getString(KEY_LOCAL_GUEST_UID, null)
            val guestUid = if (!existingUid.isNullOrBlank()) {
                existingUid
            } else {
                val generated = "guest_${UUID.randomUUID().toString().replace("-", "").take(12)}"
                sp?.edit()?.putString(KEY_LOCAL_GUEST_UID, generated)?.apply()
                generated
            }

            val savedName = sp?.getString(KEY_USER_NAME, null)
                ?.takeIf { it.isNotBlank() && it != "Hội Viên Ẩm Thực" }
                ?: "Khách Ẩn Danh"

            sp?.edit()
                ?.putBoolean(KEY_LOCAL_GUEST_ACTIVE, true)
                ?.putString(KEY_USER_NAME, savedName)
                ?.putString(KEY_USER_EMAIL, "")
                ?.putBoolean(KEY_IS_GUEST, true)
                ?.apply()

            _userProfile.value = _userProfile.value.copy(userName = savedName)

            val authed = ensureBackendAuthenticated(
                firebaseUser = null,
                customDisplayName = savedName,
                localGuestUidOverride = guestUid,
                forceSync = true
            )
            if (authed) {
                syncFavoritesAndHistoryWithBackend(null)
            }
        }
    }

    fun syncFromFirebaseUser(user: FirebaseUser? = FirebaseAuth.getInstance().currentUser) {
        repoScope.launch(Dispatchers.IO) {
            syncFromFirebaseUserInternal(user)
        }
    }

    private fun syncFromFirebaseUserInternal(user: FirebaseUser?) {
        val sp = prefs
        val savedBudget = sp?.getInt(KEY_DEFAULT_BUDGET, _userProfile.value.defaultBudget) ?: 100000
        if (user == null) {
            if (isLocalGuestActiveCached) {
                val savedGuestName = sp?.getString(KEY_USER_NAME, "Khách Ẩn Danh")
                    ?.ifBlank { "Khách Ẩn Danh" } ?: "Khách Ẩn Danh"
                _userProfile.value = UserProfileState(
                    userName = savedGuestName,
                    userEmail = "Phiên Khách cục bộ (Local Guest)",
                    photoUrl = null,
                    isGuest = true,
                    defaultBudget = savedBudget
                )
            } else {
                _userProfile.value = UserProfileState(
                    userName = "Khách Ẩn Danh",
                    userEmail = "",
                    photoUrl = null,
                    isGuest = true,
                    defaultBudget = savedBudget
                )
            }
            return
        }

        isLocalGuestActiveCached = false

        val isAnon = user.isAnonymous
        val emailStr = user.email.orEmpty()
        val savedCustomName = sp?.getString(KEY_USER_NAME, null)
            ?.takeIf { it.isNotBlank() && it != "Khách Ẩn Danh" && it != "Hội Viên Ẩm Thực" }
        val displayNameStr = when {
            !user.displayName.isNullOrBlank() -> user.displayName!!
            !savedCustomName.isNullOrBlank() && !isAnon -> savedCustomName
            emailStr.isNotBlank() -> emailStr.substringBefore("@").replaceFirstChar { it.uppercase() }
            isAnon -> "Khách Ẩn Danh"
            else -> "Hội Viên Ẩm Thực"
        }
        val photo = user.photoUrl?.toString()

        sp?.edit()
            ?.putBoolean(KEY_LOCAL_GUEST_ACTIVE, false)
            ?.putString(KEY_USER_NAME, displayNameStr)
            ?.putString(KEY_USER_EMAIL, emailStr)
            ?.putString(KEY_PHOTO_URL, photo)
            ?.putBoolean(KEY_IS_GUEST, isAnon)
            ?.apply()

        _userProfile.value = UserProfileState(
            userName = displayNameStr,
            userEmail = if (isAnon) "Phiên dùng thử ẩn danh (Guest)" else emailStr,
            photoUrl = photo,
            isGuest = isAnon,
            defaultBudget = savedBudget
        )
    }

    private suspend fun ensureBackendAuthenticated(
        firebaseUser: FirebaseUser? = FirebaseAuth.getInstance().currentUser,
        emailOverride: String? = null,
        plainPassword: String? = null,
        customDisplayName: String? = null,
        localGuestUidOverride: String? = null,
        forceSync: Boolean = false
    ): Boolean = authMutex.withLock {
        if (!forceSync && !TokenManager.getToken().isNullOrBlank()) {
            return true
        }

        try {
            if (firebaseUser != null) {
                val emailVal = (emailOverride ?: firebaseUser.email)
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }

                val savedCustomName = prefs?.getString(KEY_USER_NAME, null)
                    ?.takeIf { it.isNotBlank() && it != "Khách Ẩn Danh" }

                val nameVal = customDisplayName?.trim()?.takeIf { it.isNotEmpty() }
                    ?: firebaseUser.displayName?.trim()?.takeIf { it.isNotEmpty() }
                    ?: savedCustomName
                    ?: emailVal?.substringBefore("@")
                    ?: if (firebaseUser.isAnonymous) "Khách Ẩn Danh" else "Hội Viên Ẩm Thực"

                val syncReq = FirebaseSyncRequest(
                    firebaseUid = firebaseUser.uid,
                    email = emailVal,
                    name = nameVal
                )

                val syncResp = ApiClient.apiService.firebaseSync(syncReq)
                if (syncResp.isSuccessful) {
                    val token = ApiClient.extractJwtToken(syncResp.body())
                    if (!token.isNullOrBlank()) {
                        TokenManager.saveToken(token)
                        return true
                    }
                } else if (!plainPassword.isNullOrBlank() && !emailVal.isNullOrBlank()) {
                    val loginResp = ApiClient.apiService.login(
                        BackendLoginRequest(email = emailVal, password = plainPassword)
                    )
                    if (loginResp.isSuccessful) {
                        val token = ApiClient.extractJwtToken(loginResp.body())
                        if (!token.isNullOrBlank()) {
                            TokenManager.saveToken(token)
                            return true
                        }
                    }
                }
            } else if (isLocalGuestActiveCached || !localGuestUidOverride.isNullOrBlank()) {
                val guestUid = localGuestUidOverride
                    ?: prefs?.getString(KEY_LOCAL_GUEST_UID, null)
                    ?: "guest_local_default"
                val syncReq = FirebaseSyncRequest(
                    firebaseUid = guestUid,
                    email = null,
                    name = customDisplayName ?: _userProfile.value.userName.ifBlank { "Khách Ẩn Danh" }
                )
                val syncResp = ApiClient.apiService.firebaseSync(syncReq)
                if (syncResp.isSuccessful) {
                    val token = ApiClient.extractJwtToken(syncResp.body())
                    if (!token.isNullOrBlank()) {
                        TokenManager.saveToken(token)
                        return true
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "ensureBackendAuthenticated failed: ${e.message}")
        }
        return !TokenManager.getToken().isNullOrBlank()
    }

    private suspend fun syncFavoritesAndHistoryWithBackend(firebaseUser: FirebaseUser?) {
        if (firebaseUser != null && !firebaseUser.isAnonymous) {
            try {
                val userDoc = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(firebaseUser.uid)
                    .get()
                    .await()
                if (userDoc.exists()) {
                    val fsFavs = (userDoc.get("favoriteIds") as? List<*>)
                        ?.mapNotNull { it as? String }
                        ?.toSet()
                        .orEmpty()
                    if (fsFavs.isNotEmpty()) {
                        val merged = _favoriteIds.value + fsFavs
                        _favoriteIds.value = merged
                        prefs?.edit()?.putStringSet(KEY_FAVORITES, merged)?.apply()
                    }
                }
            } catch (_: Exception) {
            }
        }

        val currentFavorites = _favoriteIds.value.toList()
        val currentSpinEntries = _spinHistory.value
            .sortedBy { it.timestampMillis }
            .map { item ->
                SpinSyncEntry(
                    id = item.id,
                    foodId = item.food.id,
                    timestampMillis = item.timestampMillis
                )
            }

        try {
            var syncResp = ApiClient.apiService.syncUserState(
                UserSyncStateRequest(
                    favoriteIds = currentFavorites,
                    spinHistory = currentSpinEntries
                )
            )

            if (syncResp.code() == 401) {
                TokenManager.clearToken()
                if (ensureBackendAuthenticated(firebaseUser = firebaseUser, forceSync = true)) {
                    syncResp = ApiClient.apiService.syncUserState(
                        UserSyncStateRequest(
                            favoriteIds = currentFavorites,
                            spinHistory = currentSpinEntries
                        )
                    )
                }
            }

            if (syncResp.isSuccessful) {
                ApiClient.extractFavoriteIds(syncResp.body())?.let { serverFavs ->
                    if (serverFavs.isNotEmpty()) {
                        val merged = _favoriteIds.value + serverFavs
                        _favoriteIds.value = merged
                        prefs?.edit()?.putStringSet(KEY_FAVORITES, merged)?.apply()
                    }
                }
                hasCompletedInitialBackendSync = true
                return
            }

            if (syncResp.code() == 404) {
                for (favId in currentFavorites) {
                    runCatching {
                        ApiClient.apiService.toggleFavorite(
                            foodId = favId,
                            request = FavoriteActionRequest(foodId = favId, isFavorite = true)
                        )
                    }
                }
                for (entry in currentSpinEntries) {
                    runCatching {
                        ApiClient.apiService.recordSpin(
                            SpinEventRequest(
                                foodId = entry.foodId,
                                historyId = entry.id,
                                timestampMillis = entry.timestampMillis
                            )
                        )
                    }
                }
                hasCompletedInitialBackendSync = true
            }
        } catch (e: Exception) {
            Log.w(TAG, "syncFavoritesAndHistoryWithBackend failed: ${e.message}")
        }
    }

    fun syncAuthWithBackend(
        firebaseUser: FirebaseUser? = FirebaseAuth.getInstance().currentUser,
        emailOverride: String? = null,
        plainPassword: String? = null,
        customDisplayName: String? = null,
        localGuestUidOverride: String? = null
    ) {
        repoScope.launch(Dispatchers.IO) {
            val authed = ensureBackendAuthenticated(
                firebaseUser = firebaseUser,
                emailOverride = emailOverride,
                plainPassword = plainPassword,
                customDisplayName = customDisplayName,
                localGuestUidOverride = localGuestUidOverride,
                forceSync = true
            )
            if (authed) {
                syncFavoritesAndHistoryWithBackend(firebaseUser)
                refreshFoodsInternal(appContextRef)
            }
        }
    }

    fun getFoodById(id: String): Food? {
        return _foods.value.find { it.id == id }
    }

    fun toggleFavorite(id: String) {
        val current = _favoriteIds.value.toMutableSet()
        val isNowFavorite = if (current.contains(id)) {
            current.remove(id)
            false
        } else {
            current.add(id)
            true
        }
        val snapshotSet = current.toSet()
        _favoriteIds.value = snapshotSet

        repoScope.launch(Dispatchers.IO) {
            prefs?.edit()?.putStringSet(KEY_FAVORITES, snapshotSet)?.apply()
            try {
                if (TokenManager.getToken().isNullOrBlank() && hasActiveSession()) {
                    val synced = ensureBackendAuthenticated(forceSync = true)
                    if (synced && !hasCompletedInitialBackendSync) {
                        syncFavoritesAndHistoryWithBackend(FirebaseAuth.getInstance().currentUser)
                        return@launch
                    }
                }

                var resp = ApiClient.apiService.toggleFavorite(
                    foodId = id,
                    request = FavoriteActionRequest(foodId = id, isFavorite = isNowFavorite)
                )
                if (resp.code() == 401 && hasActiveSession()) {
                    TokenManager.clearToken()
                    if (ensureBackendAuthenticated(forceSync = true)) {
                        resp = ApiClient.apiService.toggleFavorite(
                            foodId = id,
                            request = FavoriteActionRequest(foodId = id, isFavorite = isNowFavorite)
                        )
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "POST /api/user/favorites/$id failed (offline): ${e.message}")
            }
        }
    }

    fun addSpinHistory(food: Food) {
        val now = System.currentTimeMillis()
        val newItem = SpinHistoryItem(
            id = UUID.randomUUID().toString(),
            food = food,
            timestampMillis = now
        )
        val updated = listOf(newItem) + _spinHistory.value
        _spinHistory.value = updated

        repoScope.launch(Dispatchers.IO) {
            saveHistoryToPrefsInternal(updated)
            try {
                if (TokenManager.getToken().isNullOrBlank() && hasActiveSession()) {
                    val synced = ensureBackendAuthenticated(forceSync = true)
                    if (synced && !hasCompletedInitialBackendSync) {
                        syncFavoritesAndHistoryWithBackend(FirebaseAuth.getInstance().currentUser)
                        return@launch
                    }
                }

                val spinReq = SpinEventRequest(
                    foodId = food.id,
                    historyId = newItem.id,
                    timestampMillis = now
                )
                var resp = ApiClient.apiService.recordSpin(spinReq)
                if (resp.code() == 401 && hasActiveSession()) {
                    TokenManager.clearToken()
                    if (ensureBackendAuthenticated(forceSync = true)) {
                        ApiClient.apiService.recordSpin(spinReq)
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "POST /api/foods/spin failed (offline): ${e.message}")
            }
        }
    }

    fun removeHistory(id: String) {
        val updated = _spinHistory.value.filterNot { it.id == id }
        _spinHistory.value = updated
        repoScope.launch(Dispatchers.IO) {
            saveHistoryToPrefsInternal(updated)
        }
    }

    fun clearAllHistory() {
        _spinHistory.value = emptyList()
        repoScope.launch(Dispatchers.IO) {
            saveHistoryToPrefsInternal(emptyList())
        }
    }

    fun updateUserInfo(name: String, email: String, guest: Boolean) {
        userName = name
        userEmail = email
        isGuest = guest
    }

    fun loginAsGuest() {
        val current = FirebaseAuth.getInstance().currentUser
        if (current != null) {
            syncFromFirebaseUser(current)
            syncAuthWithBackend(current)
        } else {
            activateLocalGuestSession()
        }
    }

    fun signOut() {
        FirebaseAuth.getInstance().signOut()
        isLocalGuestActiveCached = false
        hasCompletedInitialBackendSync = false
        TokenManager.clearToken()
        _userProfile.value = UserProfileState()
        repoScope.launch(Dispatchers.IO) {
            prefs?.edit()?.putBoolean(KEY_LOCAL_GUEST_ACTIVE, false)?.apply()
        }
    }

    fun deleteUserAccount(onComplete: () -> Unit) {
        repoScope.launch(Dispatchers.IO) {
            try {
                if (TokenManager.getToken().isNullOrBlank() && hasActiveSession()) {
                    ensureBackendAuthenticated(forceSync = true)
                }
                ApiClient.apiService.deleteAccount()
            } catch (e: Exception) {
                Log.w(TAG, "DELETE /api/user/account failed or offline: ${e.message}")
            }

            try {
                FirebaseAuth.getInstance().currentUser?.delete()?.await()
            } catch (e: Exception) {
                Log.w(TAG, "Firebase user.delete() warning: ${e.message}")
            }

            FirebaseAuth.getInstance().signOut()
            hasCompletedInitialBackendSync = false
            TokenManager.clearToken()
            resetAccountData()

            withContext(Dispatchers.Main) {
                onComplete()
            }
        }
    }

    fun resetAccountData() {
        _favoriteIds.value = emptySet()
        _spinHistory.value = emptyList()
        isLocalGuestActiveCached = false
        hasCompletedInitialBackendSync = false
        _userProfile.value = UserProfileState()
        repoScope.launch(Dispatchers.IO) {
            prefs?.edit()?.clear()?.apply()
        }
    }

    private fun saveHistoryToPrefsInternal(list: List<SpinHistoryItem>) {
        val json = gson.toJson(list)
        prefs?.edit()?.putString(KEY_HISTORY, json)?.apply()
    }
}
