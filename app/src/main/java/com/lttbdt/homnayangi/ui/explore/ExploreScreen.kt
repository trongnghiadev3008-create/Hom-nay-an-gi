package com.lttbdt.homnayangi.ui.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lttbdt.homnayangi.core.components.FoodAsyncImage
import com.lttbdt.homnayangi.core.theme.AccentGold
import com.lttbdt.homnayangi.core.theme.BackgroundDark
import com.lttbdt.homnayangi.core.theme.CardBorder
import com.lttbdt.homnayangi.core.theme.LuxuryGold
import com.lttbdt.homnayangi.core.theme.PrimaryGold
import com.lttbdt.homnayangi.core.theme.SurfaceCard
import com.lttbdt.homnayangi.core.theme.SurfaceElevated
import com.lttbdt.homnayangi.core.theme.TextOnGold
import com.lttbdt.homnayangi.core.theme.TextPrimary
import com.lttbdt.homnayangi.core.theme.TextSecondary
import com.lttbdt.homnayangi.core.theme.VegGreen
import com.lttbdt.homnayangi.core.theme.getRarityColor
import com.lttbdt.homnayangi.data.model.Food
import com.lttbdt.homnayangi.data.model.MAIN_MEAL_LABEL
import com.lttbdt.homnayangi.data.model.normalizeMainGroup
import com.lttbdt.homnayangi.data.repository.FoodRepository
import com.lttbdt.homnayangi.data.repository.formattedPrice
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ExploreScreen(
    onFoodClick: (String) -> Unit
) {
    val foods by FoodRepository.foods.collectAsState()
    val favoriteIds by FoodRepository.favoriteIds.collectAsState()
    val userProfile by FoodRepository.userProfile.collectAsState()

    val mainGroups = listOf("Tất cả", MAIN_MEAL_LABEL, "Đồ uống", "Ăn vặt", "Món nhậu")
    var selectedMainGroup by remember { mutableStateOf("Tất cả") }
    var selectedSubCategory by remember { mutableStateOf("Tất cả") }
    var vegetarianOnly by remember { mutableStateOf(false) }

    val subCategories = remember(foods, selectedMainGroup) {
        val relevant = if (selectedMainGroup == "Tất cả") {
            foods
        } else {
            foods.filter { normalizeMainGroup(it.mainGroup) == selectedMainGroup }
        }
        listOf("Tất cả") + relevant.map { it.subCategory }.filter { it.isNotBlank() }.distinct()
    }

    LaunchedEffect(selectedMainGroup) {
        selectedSubCategory = "Tất cả"
    }

    val maxPriceInDataset = remember(foods) {
        (foods.maxOfOrNull { it.price } ?: 200000).coerceAtLeast(150000)
    }

    val initialBudget = userProfile.defaultBudget.coerceIn(15000, maxPriceInDataset).toFloat()
    var maxBudgetSlider by remember(maxPriceInDataset) { mutableFloatStateOf(maxPriceInDataset.toFloat()) }

    val roundedBudget = remember(maxBudgetSlider) {
        ((maxBudgetSlider / 5000f).roundToInt() * 5000).coerceIn(15000, maxPriceInDataset)
    }

    val filteredFoods = remember(
        foods,
        selectedMainGroup,
        selectedSubCategory,
        roundedBudget,
        vegetarianOnly
    ) {
        foods.filter { food ->
            val matchGroup = selectedMainGroup == "Tất cả" ||
                normalizeMainGroup(food.mainGroup) == selectedMainGroup
            val matchSub = selectedSubCategory == "Tất cả" || food.subCategory == selectedSubCategory
            val matchBudget = food.price <= roundedBudget
            val matchVeg = !vegetarianOnly || food.isVegetarian
            matchGroup && matchSub && matchBudget && matchVeg
        }
    }

    val vnFormatter = remember { NumberFormat.getInstance(Locale.forLanguageTag("vi-VN")) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "KHÁM PHÁ KHO ẨM THỰC (${foods.size} MÓN)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Chọn Gu Hôm Nay",
                        fontFamily = FontFamily.Serif,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard)
                        .border(1.dp, PrimaryGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = null,
                        tint = PrimaryGold
                    )
                }
            }
        }

        // 1. Main Groups Filter ("Tất cả", "Bữa chính", "Đồ uống", "Ăn vặt", "Món nhậu")
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = PrimaryGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Nhóm Chính & Phân Loại",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = "Đặt lại bộ lọc",
                        fontSize = 12.sp,
                        color = PrimaryGold,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable {
                            selectedMainGroup = "Tất cả"
                            selectedSubCategory = "Tất cả"
                            vegetarianOnly = false
                            maxBudgetSlider = maxPriceInDataset.toFloat()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(mainGroups) { group ->
                        val isSelected = selectedMainGroup == group
                        val labelColor = if (isSelected) Color(0xFF121212) else Color.White
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedMainGroup = group },
                            label = {
                                Text(
                                    text = group,
                                    color = labelColor,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFD4AF37),
                                selectedLabelColor = Color(0xFF121212),
                                containerColor = Color(0xFF1E1E1E),
                                labelColor = Color.White,
                                disabledContainerColor = Color(0xFF1E1E1E),
                                disabledLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = CardBorder,
                                selectedBorderColor = Color(0xFFD4AF37)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 2. SubCategory Filter Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(subCategories) { sub ->
                        val isSelected = selectedSubCategory == sub
                        val subLabelColor = if (isSelected) Color(0xFF121212) else Color.White
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedSubCategory = sub },
                            label = {
                                Text(
                                    text = sub,
                                    color = subLabelColor,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFD4AF37),
                                selectedLabelColor = Color(0xFF121212),
                                containerColor = Color(0xFF1E1E1E),
                                labelColor = Color.White,
                                disabledContainerColor = Color(0xFF1E1E1E),
                                disabledLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = CardBorder,
                                selectedBorderColor = Color(0xFFD4AF37)
                            )
                        )
                    }
                }
            }
        }

        // 3. Budget Slider & Vegetarian Switch Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, PrimaryGold.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalanceWallet,
                                contentDescription = null,
                                tint = PrimaryGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Ngân Sách Tối Đa",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        Text(
                            text = "${vnFormatter.format(roundedBudget)}đ",
                            fontFamily = FontFamily.Serif,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryGold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Slider(
                        value = maxBudgetSlider,
                        onValueChange = { maxBudgetSlider = it },
                        valueRange = 15000f..maxPriceInDataset.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = PrimaryGold,
                            activeTrackColor = PrimaryGold,
                            inactiveTrackColor = SurfaceElevated
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("15.000đ", fontSize = 11.sp, color = TextSecondary)
                        Text(
                            text = "Mặc định: ${vnFormatter.format(initialBudget.toInt())}đ",
                            fontSize = 11.sp,
                            color = AccentGold,
                            modifier = Modifier.clickable { maxBudgetSlider = initialBudget }
                        )
                        Text("${vnFormatter.format(maxPriceInDataset)}đ", fontSize = 11.sp, color = TextSecondary)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Vegetarian Toggle Switch ("Chỉ món Chay")
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = SurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (vegetarianOnly) VegGreen else CardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Eco,
                                    contentDescription = null,
                                    tint = VegGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Chỉ món Chay",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Lọc nhanh các món thanh đạm thuần chay",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Switch(
                                checked = vegetarianOnly,
                                onCheckedChange = { vegetarianOnly = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = VegGreen,
                                    uncheckedThumbColor = TextSecondary,
                                    uncheckedTrackColor = SurfaceCard
                                )
                            )
                        }
                    }
                }
            }
        }

        // 4. Filtered Results Count Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Danh Sách Món Hợp Gu",
                    fontFamily = FontFamily.Serif,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Surface(
                    color = PrimaryGold.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, PrimaryGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "${filteredFoods.size} món",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (filteredFoods.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Không có món nào khớp bộ lọc hiện tại",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Hãy thử nâng mức ngân sách hoặc tắt chế độ 'Chỉ món Chay'.",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredFoods, key = { it.id }) { food ->
                ExploreFoodItemCard(
                    food = food,
                    isFavorite = favoriteIds.contains(food.id),
                    onToggleFavorite = { FoodRepository.toggleFavorite(food.id) },
                    onClick = { onFoodClick(food.id) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ExploreFoodItemCard(
    food: Food,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val rarityColor = getRarityColor(food.rarity)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, rarityColor.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.5.dp, rarityColor, RoundedCornerShape(14.dp))
            ) {
                FoodAsyncImage(
                    imageUrl = food.imageUrl,
                    contentDescription = food.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = rarityColor,
                    shape = RoundedCornerShape(bottomEnd = 8.dp),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = food.rarity.uppercase(),
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                if (food.isVegetarian) {
                    Surface(
                        color = VegGreen,
                        shape = RoundedCornerShape(topEnd = 8.dp),
                        modifier = Modifier.align(Alignment.BottomStart)
                    ) {
                        Text(
                            text = "Chay",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = food.name,
                        fontFamily = FontFamily.Serif,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Yêu thích",
                            tint = if (isFavorite) LuxuryGold else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = "${normalizeMainGroup(food.mainGroup)} • ${food.subCategory}",
                    fontSize = 11.sp,
                    color = AccentGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = food.restaurant.name,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = food.formattedPrice(),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = PrimaryGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${food.rating}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = food.rarity.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = rarityColor
                        )
                    }
                }
            }
        }
    }
}
