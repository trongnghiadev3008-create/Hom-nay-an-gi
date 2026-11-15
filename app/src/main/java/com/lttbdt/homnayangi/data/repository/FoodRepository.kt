package com.lttbdt.homnayangi.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.lttbdt.homnayangi.data.model.Food
import com.lttbdt.homnayangi.data.model.SpinHistoryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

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
    private const val PREFS_NAME = "hom_nay_an_gi_prefs_v3"
    private const val KEY_FAVORITES = "favorite_ids"
    private const val KEY_HISTORY = "spin_history_json"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_PHOTO_URL = "user_photo_url"
    private const val KEY_IS_GUEST = "is_guest"
    private const val KEY_DEFAULT_BUDGET = "default_budget"

    private val gson = Gson()
    private var prefs: SharedPreferences? = null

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
            prefs?.edit()?.putString(KEY_USER_NAME, value)?.apply()
            _userProfile.value = _userProfile.value.copy(userName = value)
        }

    var userEmail: String
        get() = _userProfile.value.userEmail
        set(value) {
            prefs?.edit()?.putString(KEY_USER_EMAIL, value)?.apply()
            _userProfile.value = _userProfile.value.copy(userEmail = value)
        }

    var isGuest: Boolean
        get() = _userProfile.value.isGuest
        set(value) {
            prefs?.edit()?.putBoolean(KEY_IS_GUEST, value)?.apply()
            _userProfile.value = _userProfile.value.copy(isGuest = value)
        }

    var defaultBudget: Int
        get() = _userProfile.value.defaultBudget
        set(value) {
            prefs?.edit()?.putInt(KEY_DEFAULT_BUDGET, value)?.apply()
            _userProfile.value = _userProfile.value.copy(defaultBudget = value)
        }

    fun init(context: Context) {
        val appContext = context.applicationContext
        if (prefs == null) {
            prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }

        if (_foods.value.isEmpty()) {
            try {
                val jsonString = appContext.assets.open("foods.json").bufferedReader().use { it.readText() }
                val listType = object : TypeToken<List<Food>>() {}.type
                val loadedFoods: List<Food> = gson.fromJson(jsonString, listType) ?: emptyList()
                _foods.value = loadedFoods
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Load favorites
        val savedFavs = prefs?.getStringSet(KEY_FAVORITES, null)
        if (savedFavs != null) {
            _favoriteIds.value = savedFavs.toSet()
        } else {
            val seedFavs = _foods.value.take(4).map { it.id }.toSet()
            _favoriteIds.value = seedFavs
            prefs?.edit()?.putStringSet(KEY_FAVORITES, seedFavs)?.apply()
        }

        // Load spin history
        val historyJson = prefs?.getString(KEY_HISTORY, null)
        if (!historyJson.isNullOrBlank()) {
            try {
                val historyType = object : TypeToken<List<SpinHistoryItem>>() {}.type
                val items: List<SpinHistoryItem> = gson.fromJson(historyJson, historyType) ?: emptyList()
                _spinHistory.value = items
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val savedBudget = prefs?.getInt(KEY_DEFAULT_BUDGET, 100000) ?: 100000
        _userProfile.value = _userProfile.value.copy(defaultBudget = savedBudget)

        // Sync with FirebaseAuth currentUser
        syncFromFirebaseUser(FirebaseAuth.getInstance().currentUser)
    }

    fun syncFromFirebaseUser(user: FirebaseUser? = FirebaseAuth.getInstance().currentUser) {
        val savedBudget = prefs?.getInt(KEY_DEFAULT_BUDGET, _userProfile.value.defaultBudget) ?: 100000
        if (user == null) {
            _userProfile.value = UserProfileState(
                userName = "Khách Ẩn Danh",
                userEmail = "",
                photoUrl = null,
                isGuest = true,
                defaultBudget = savedBudget
            )
            return
        }

        val isAnon = user.isAnonymous
        val emailStr = user.email.orEmpty()
        val displayNameStr = when {
            !user.displayName.isNullOrBlank() -> user.displayName!!
            emailStr.isNotBlank() -> emailStr.substringBefore("@").replaceFirstChar { it.uppercase() }
            isAnon -> "Khách Ẩn Danh"
            else -> "Hội Viên Ẩm Thực"
        }
        val photo = user.photoUrl?.toString()

        prefs?.edit()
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

    fun getFoodById(id: String): Food? {
        return _foods.value.find { it.id == id }
    }

    fun toggleFavorite(id: String) {
        val current = _favoriteIds.value.toMutableSet()
        if (current.contains(id)) {
            current.remove(id)
        } else {
            current.add(id)
        }
        _favoriteIds.value = current
        prefs?.edit()?.putStringSet(KEY_FAVORITES, current)?.apply()
    }

    fun addSpinHistory(food: Food) {
        val newItem = SpinHistoryItem(
            id = UUID.randomUUID().toString(),
            food = food,
            timestampMillis = System.currentTimeMillis()
        )
        val updated = listOf(newItem) + _spinHistory.value
        _spinHistory.value = updated
        saveHistoryToPrefs(updated)
    }

    fun removeHistory(id: String) {
        val updated = _spinHistory.value.filterNot { it.id == id }
        _spinHistory.value = updated
        saveHistoryToPrefs(updated)
    }

    fun clearAllHistory() {
        _spinHistory.value = emptyList()
        saveHistoryToPrefs(emptyList())
    }

    fun updateUserInfo(name: String, email: String, guest: Boolean) {
        userName = name
        userEmail = email
        isGuest = guest
    }

    fun loginAsGuest() {
        syncFromFirebaseUser(FirebaseAuth.getInstance().currentUser)
    }

    fun resetAccountData() {
        _favoriteIds.value = emptySet()
        _spinHistory.value = emptyList()
        prefs?.edit()?.clear()?.apply()
        defaultBudget = 100000
    }

    private fun saveHistoryToPrefs(list: List<SpinHistoryItem>) {
        val json = gson.toJson(list)
        prefs?.edit()?.putString(KEY_HISTORY, json)?.apply()
    }
}
