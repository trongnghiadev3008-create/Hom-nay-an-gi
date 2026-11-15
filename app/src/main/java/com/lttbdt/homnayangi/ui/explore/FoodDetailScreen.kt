package com.lttbdt.homnayangi.ui.explore

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.lttbdt.homnayangi.core.components.DarkLuxuryButton
import com.lttbdt.homnayangi.core.components.GoldButton
import com.lttbdt.homnayangi.core.theme.AccentGold
import com.lttbdt.homnayangi.core.theme.BackgroundDark
import com.lttbdt.homnayangi.core.theme.CardBorder
import com.lttbdt.homnayangi.core.theme.PrimaryGold
import com.lttbdt.homnayangi.core.theme.SurfaceCard
import com.lttbdt.homnayangi.core.theme.TextPrimary
import com.lttbdt.homnayangi.core.theme.TextSecondary
import com.lttbdt.homnayangi.core.theme.VegGreen
import com.lttbdt.homnayangi.core.theme.getRarityColor
import com.lttbdt.homnayangi.data.repository.FoodRepository
import com.lttbdt.homnayangi.data.repository.formattedPrice
import com.lttbdt.homnayangi.ui.spin.openGoogleMaps
import com.lttbdt.homnayangi.ui.spin.openGrabFood

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoodDetailScreen(
    foodId: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val foods by FoodRepository.foods.collectAsState()
    val favoriteIds by FoodRepository.favoriteIds.collectAsState()

    val food = foods.find { it.id == foodId } ?: foods.firstOrNull()

    if (food == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundDark),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Không tìm thấy thông tin món ăn", color = TextPrimary)
        }
        return
    }

    val isFavorite = favoriteIds.contains(food.id)
    val rarityColor = getRarityColor(food.rarity)

    fun shareFood() {
        val shareText = buildString {
            append("✨ Hôm Nay Ăn Gì? - Vật Phẩm Ẩm Thực [${food.rarity}] ✨\n")
            append("🍽 Món ngon: ${food.name} (${food.formattedPrice()})\n")
            append("📂 Nhóm: ${food.mainGroup} • ${food.subCategory}\n")
            append("⭐ Đánh giá: ${food.rating}/5.0\n")
            append("📍 Quán đề xuất: ${food.restaurant.name} - ${food.restaurant.address}\n")
            append("👉 ${food.description}")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Hôm Nay Ăn Gì? - ${food.name}")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Chia sẻ món ngon với bạn bè"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        // Top Navigation Bar with Back, Favorite & Share
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(SurfaceCard)
                    .border(1.dp, CardBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = TextPrimary
                )
            }

            Text(
                text = "CHI TIẾT MÓN ĂN",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PrimaryGold,
                letterSpacing = 1.2.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { FoodRepository.toggleFavorite(food.id) },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SurfaceCard)
                        .border(
                            1.dp,
                            if (isFavorite) PrimaryGold else CardBorder,
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Yêu thích",
                        tint = if (isFavorite) PrimaryGold else TextPrimary
                    )
                }

                IconButton(
                    onClick = { shareFood() },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SurfaceCard)
                        .border(1.dp, CardBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Chia sẻ",
                        tint = PrimaryGold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Large Rounded Food Image with Rarity Badge & Price Badge
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(275.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.dp, rarityColor),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = food.imageUrl,
                    contentDescription = food.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    Color(0xEE121212)
                                )
                            )
                        )
                )

                // Top badges: Rarity + Vegetarian
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = rarityColor,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "ĐỘ HIẾM: ${food.rarity.uppercase()}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    if (food.isVegetarian) {
                        Surface(
                            color = VegGreen,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "THUẦN CHAY",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Price Badge bottom-left & Rating bottom-right
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Surface(
                        color = BackgroundDark.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrimaryGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "GIÁ THAM KHẢO",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                            Text(
                                text = food.formattedPrice(),
                                fontFamily = FontFamily.Serif,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryGold
                            )
                        }
                    }

                    Surface(
                        color = BackgroundDark.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = PrimaryGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${food.rating}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Text(
                                text = " / 5.0",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Dish Title & Category Tags
        Text(
            text = "★ ${food.mainGroup.uppercase()} • ${food.subCategory.uppercase()}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryGold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = food.name,
            fontFamily = FontFamily.Serif,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Metadata Tags FlowRow
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tags = buildList {
                add(food.mainGroup)
                if (food.subCategory.isNotBlank()) add(food.subCategory)
                add("Hạng ${food.rarity}")
                if (food.isVegetarian) add("Món Chay Thanh Đạm")
            }
            tags.forEach { tag ->
                Surface(
                    color = SurfaceCard,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, PrimaryGold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "✦ $tag",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Detailed Culinary Review Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = PrimaryGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "CẢM QUAN ẨM THỰC",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryGold,
                        letterSpacing = 0.8.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "\"${food.description}\"",
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    fontStyle = FontStyle.Italic,
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // "Quán Ngon Gần Bạn" Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.5.dp, PrimaryGold.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = PrimaryGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "QUÁN NGON GẦN BẠN",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryGold,
                            letterSpacing = 0.8.sp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = PrimaryGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Đối tác Tinh Hoa",
                            fontSize = 11.sp,
                            color = AccentGold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = food.restaurant.name,
                    fontFamily = FontFamily.Serif,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = food.restaurant.address,
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                HorizontalDivider(thickness = 1.dp, color = CardBorder)

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("TỌA ĐỘ GPS", fontSize = 10.sp, color = TextSecondary)
                        Text(
                            text = "${food.restaurant.lat}, ${food.restaurant.lng}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentGold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("THỜI GIAN DI CHUYỂN", fontSize = 10.sp, color = TextSecondary)
                        Text(
                            text = "~ 5 - 10 phút",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                GoldButton(
                    text = "CHỈ ĐƯỜNG GOOGLE MAPS",
                    onClick = {
                        openGoogleMaps(
                            context = context,
                            lat = food.restaurant.lat,
                            lng = food.restaurant.lng,
                            name = food.restaurant.name
                        )
                    },
                    icon = Icons.Filled.Map
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DarkLuxuryButton(
                        text = "ĐẶT GRABFOOD",
                        onClick = { openGrabFood(context, food.name) },
                        icon = Icons.Filled.DeliveryDining,
                        goldBorder = true,
                        modifier = Modifier.weight(1f)
                    )

                    DarkLuxuryButton(
                        text = "CHIA SẺ MÓN",
                        onClick = { shareFood() },
                        icon = Icons.Filled.Share,
                        goldBorder = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
