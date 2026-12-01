package com.lttbdt.homnayangi.data.remote

import androidx.annotation.Keep
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.Strictness
import com.google.gson.annotations.SerializedName
import com.lttbdt.homnayangi.data.model.Food
import com.lttbdt.homnayangi.data.model.Restaurant
import com.lttbdt.homnayangi.data.model.normalizeMainGroup
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@Keep
data class FirebaseSyncRequest(
    @SerializedName("firebaseUid") val firebaseUid: String,
    @SerializedName("email") val email: String? = null,
    @SerializedName("name") val name: String? = null
)

@Keep
data class BackendLoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

@Keep
data class SpinEventRequest(
    @SerializedName("foodId") val foodId: String,
    @SerializedName("historyId") val historyId: String? = null,
    @SerializedName("timestampMillis") val timestampMillis: Long = System.currentTimeMillis()
)

@Keep
data class FavoriteActionRequest(
    @SerializedName("foodId") val foodId: String,
    @SerializedName("isFavorite") val isFavorite: Boolean
)

@Keep
data class SpinSyncEntry(
    @SerializedName("id") val id: String,
    @SerializedName("foodId") val foodId: String,
    @SerializedName("timestampMillis") val timestampMillis: Long
)

@Keep
data class UserSyncStateRequest(
    @SerializedName("favoriteIds") val favoriteIds: List<String>,
    @SerializedName("spinHistory") val spinHistory: List<SpinSyncEntry>
)

interface ApiService {
    @POST("auth/firebase-sync")
    suspend fun firebaseSync(
        @Body request: FirebaseSyncRequest
    ): Response<JsonElement>

    @POST("auth/login")
    suspend fun login(
        @Body request: BackendLoginRequest
    ): Response<JsonElement>

    @GET("foods")
    suspend fun getFoods(): Response<JsonElement>

    @POST("foods/spin")
    suspend fun recordSpin(
        @Body request: SpinEventRequest
    ): Response<JsonElement>

    @POST("user/favorites/{foodId}")
    suspend fun toggleFavorite(
        @Path("foodId") foodId: String,
        @Body request: FavoriteActionRequest
    ): Response<JsonElement>

    @POST("user/sync-state")
    suspend fun syncUserState(
        @Body request: UserSyncStateRequest
    ): Response<JsonElement>

    @GET("user/profile")
    suspend fun getUserProfile(): Response<JsonElement>

    @DELETE("user/account")
    suspend fun deleteAccount(): Response<JsonElement>
}

object ApiClient {
    const val BASE_URL = "https://homnayangi-api-mtfm.onrender.com/api/"

    private val gson: Gson = GsonBuilder()
        .setStrictness(Strictness.LENIENT)
        .create()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.NONE
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor())
            .addInterceptor(loggingInterceptor)
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }

    /**
     * Extracts JWT token from backend auth responses:
     * { "token": "..." }, { "accessToken": "..." }, { "jwt": "..." }, or { "data": { "token": "..." } }
     */
    fun extractJwtToken(element: JsonElement?): String? {
        if (element == null || !element.isJsonObject) return null
        val obj = element.asJsonObject
        val directKeys = listOf("token", "accessToken", "jwt", "id_token")
        for (key in directKeys) {
            val v = obj.get(key)
            if (v != null && v.isJsonPrimitive && v.asString.isNotBlank()) {
                return v.asString
            }
        }
        val nestedData = obj.get("data")
        if (nestedData != null && nestedData.isJsonObject) {
            return extractJwtToken(nestedData)
        }
        return null
    }

    /**
     * Extracts favorite food IDs if returned in user profile or sync response.
     */
    fun extractFavoriteIds(element: JsonElement?): Set<String>? {
        if (element == null || !element.isJsonObject) return null
        val obj = element.asJsonObject
        val targetObj = when {
            obj.get("favoriteIds")?.isJsonArray == true -> obj
            obj.get("user")?.isJsonObject == true -> obj.getAsJsonObject("user")
            obj.get("data")?.isJsonObject == true -> obj.getAsJsonObject("data")
            else -> obj
        }
        val favElement = targetObj.get("favoriteIds") ?: targetObj.get("favorites") ?: return null
        if (!favElement.isJsonArray) return null
        val result = mutableSetOf<String>()
        favElement.asJsonArray.forEach { item ->
            if (item.isJsonPrimitive) {
                val id = item.asString.trim()
                if (id.isNotEmpty()) result.add(id)
            } else if (item.isJsonObject) {
                val itemObj = item.asJsonObject
                val id = itemObj.get("id")?.asString ?: itemObj.get("_id")?.asString
                if (!id.isNullOrBlank()) result.add(id)
            }
        }
        return result
    }

    /**
     * Parses GET /api/foods response whether raw array [...] or wrapped { "data": [...] } / { "foods": [...] }.
     */
    fun parseFoodsResponse(element: JsonElement?): List<Food> {
        if (element == null || element.isJsonNull) return emptyList()
        val array: JsonArray = when {
            element.isJsonArray -> element.asJsonArray
            element.isJsonObject -> {
                val obj = element.asJsonObject
                when {
                    obj.get("data")?.isJsonArray == true -> obj.getAsJsonArray("data")
                    obj.get("foods")?.isJsonArray == true -> obj.getAsJsonArray("foods")
                    obj.get("items")?.isJsonArray == true -> obj.getAsJsonArray("items")
                    obj.get("results")?.isJsonArray == true -> obj.getAsJsonArray("results")
                    else -> return emptyList()
                }
            }
            else -> return emptyList()
        }

        val list = mutableListOf<Food>()
        for (item in array) {
            if (!item.isJsonObject) continue
            val obj = item.asJsonObject
            try {
                val raw = gson.fromJson(obj, Food::class.java) ?: continue
                val resolvedId = raw.id.ifBlank {
                    obj.optString("_id").ifBlank { obj.optString("foodId") }
                }
                if (resolvedId.isBlank()) continue

                val resolvedGroup = normalizeMainGroup(
                    raw.mainGroup.ifBlank { obj.optString("category") }
                )
                val resolvedImage = raw.imageUrl.trim().ifBlank {
                    obj.optString("imageUrl").trim()
                        .ifBlank { obj.optString("image_url").trim() }
                        .ifBlank { obj.optString("image").trim() }
                        .ifBlank { obj.optString("thumbnail").trim() }
                }
                @Suppress("SENSELESS_COMPARISON")
                val safeRestaurant = if (raw.restaurant != null && raw.restaurant.name.isNotBlank()) {
                    raw.restaurant
                } else {
                    Restaurant(
                        name = obj.optString("restaurantName").ifBlank { "Quán Ngon Sài Gòn" },
                        address = obj.optString("restaurantAddress").ifBlank { "TP. Hồ Chí Minh" },
                        lat = obj.optDouble("lat", 10.7769),
                        lng = obj.optDouble("lng", 106.7009)
                    )
                }

                list.add(
                    raw.copy(
                        id = resolvedId,
                        mainGroup = resolvedGroup,
                        subCategory = raw.subCategory.orEmpty(),
                        rarity = raw.rarity.ifBlank { "THƯỜNG" },
                        description = raw.description.orEmpty(),
                        imageUrl = resolvedImage,
                        restaurant = safeRestaurant
                    )
                )
            } catch (_: Exception) {
            }
        }
        return list
    }

    private fun JsonObject.optString(key: String): String {
        val el = this.get(key) ?: return ""
        return if (el.isJsonPrimitive) el.asString else ""
    }

    private fun JsonObject.optDouble(key: String, defaultVal: Double): Double {
        val el = this.get(key) ?: return defaultVal
        return try {
            if (el.isJsonPrimitive) el.asDouble else defaultVal
        } catch (_: Exception) {
            defaultVal
        }
    }
}
