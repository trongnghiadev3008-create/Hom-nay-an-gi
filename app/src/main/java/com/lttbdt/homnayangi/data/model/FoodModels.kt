package com.lttbdt.homnayangi.data.model

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

const val MAIN_MEAL_LABEL = "Bữa chính"

/**
 * Normalizes legacy or code-based meal group values ("Ăn trưa", "LUNCH", "MAIN")
 * into the unified display & filter label "Bữa chính".
 */
fun normalizeMainGroup(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return MAIN_MEAL_LABEL
    return when (trimmed.uppercase()) {
        "ĂN TRƯA", "AN TRUA", "BỮA CHÍNH", "BUA CHINH", "LUNCH", "MAIN", "MAIN_MEAL" -> MAIN_MEAL_LABEL
        else -> trimmed
    }
}

@Keep
data class Restaurant(
    @SerializedName("name") val name: String = "",
    @SerializedName("address") val address: String = "",
    @SerializedName("lat") val lat: Double = 10.7769,
    @SerializedName("lng") val lng: Double = 106.7009
)

@Keep
data class Food(
    @SerializedName("id") val id: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("price") val price: Int = 0,
    @SerializedName("mainGroup") val mainGroup: String = MAIN_MEAL_LABEL, // "Bữa chính", "Đồ uống", "Ăn vặt", "Món nhậu"
    @SerializedName("subCategory") val subCategory: String = "",
    @SerializedName("rarity") val rarity: String = "THƯỜNG",              // "THƯỜNG", "HIẾM", "SỬ THI", "HUYỀN THOẠI", "CỔ VẬT"
    @SerializedName("isVegetarian") val isVegetarian: Boolean = false,
    @SerializedName("rating") val rating: Double = 4.8,
    @SerializedName("description") val description: String = "",
    @SerializedName(value = "imageUrl", alternate = ["image_url", "image", "thumbnail"]) val imageUrl: String = "",
    @SerializedName("restaurant") val restaurant: Restaurant = Restaurant()
)

@Keep
data class SpinHistoryItem(
    @SerializedName("id") val id: String,
    @SerializedName("food") val food: Food,
    @SerializedName("timestampMillis") val timestampMillis: Long
)
