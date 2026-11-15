package com.lttbdt.homnayangi.data.model

data class Restaurant(
    val name: String = "",
    val address: String = "",
    val lat: Double = 10.7769,
    val lng: Double = 106.7009
)

data class Food(
    val id: String = "",
    val name: String = "",
    val price: Int = 0,
    val mainGroup: String = "Ăn trưa",      // "Ăn trưa", "Đồ uống", "Ăn vặt", "Món nhậu"
    val subCategory: String = "",
    val rarity: String = "THƯỜNG",          // "THƯỜNG", "HIẾM", "SỬ THI", "HUYỀN THOẠI", "CỔ VẬT"
    val isVegetarian: Boolean = false,
    val rating: Double = 4.8,
    val description: String = "",
    val imageUrl: String = "",
    val restaurant: Restaurant = Restaurant()
)

data class SpinHistoryItem(
    val id: String,
    val food: Food,
    val timestampMillis: Long
)
