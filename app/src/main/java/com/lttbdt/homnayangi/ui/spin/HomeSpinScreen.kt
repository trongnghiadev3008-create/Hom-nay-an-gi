package com.lttbdt.homnayangi.ui.spin

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lttbdt.homnayangi.core.components.FoodAsyncImage
import com.lttbdt.homnayangi.core.components.GoldButton
import com.lttbdt.homnayangi.core.theme.AccentGold
import com.lttbdt.homnayangi.core.theme.BackgroundDark
import com.lttbdt.homnayangi.core.theme.CardBorder
import com.lttbdt.homnayangi.core.theme.DarkGold
import com.lttbdt.homnayangi.core.theme.LuxuryGold
import com.lttbdt.homnayangi.core.theme.PrimaryGold
import com.lttbdt.homnayangi.core.theme.SurfaceCard
import com.lttbdt.homnayangi.core.theme.SurfaceElevated
import com.lttbdt.homnayangi.core.theme.TextOnGold
import com.lttbdt.homnayangi.core.theme.TextPrimary
import com.lttbdt.homnayangi.core.theme.TextSecondary
import com.lttbdt.homnayangi.core.theme.VegGreen
import com.lttbdt.homnayangi.core.theme.getRarityColor
import com.lttbdt.homnayangi.core.utils.GachaFeedbackHelper
import com.lttbdt.homnayangi.core.utils.findActivity
import com.lttbdt.homnayangi.core.utils.launchMapsNearCoordinates
import com.lttbdt.homnayangi.core.utils.openNearbyMapsForFood
import com.lttbdt.homnayangi.data.model.Food
import com.lttbdt.homnayangi.data.model.MAIN_MEAL_LABEL
import com.lttbdt.homnayangi.data.model.normalizeMainGroup
import com.lttbdt.homnayangi.data.repository.FoodRepository
import com.lttbdt.homnayangi.data.repository.formattedPrice
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.random.Random

data class BudgetTierOption(
    val label: String,
    val maxPrice: Int?
)

private val lunchAndPubBudgets = listOf(
    BudgetTierOption("Hết tiền rồi • ≤ 35k", 35000),
    BudgetTierOption("Bình dân • ≤ 55k", 55000),
    BudgetTierOption("Rủng rỉnh • ≤ 100k", 100000),
    BudgetTierOption("Đại gia • ≤ 160k", 160000),
    BudgetTierOption("Không giới hạn • Tất cả", null)
)

private val drinkAndSnackBudgets = listOf(
    BudgetTierOption("Hết tiền rồi • ≤ 20k", 20000),
    BudgetTierOption("Tiết kiệm • ≤ 30k", 30000),
    BudgetTierOption("Thoải mái • ≤ 45k", 45000),
    BudgetTierOption("Không giới hạn • Tất cả", null)
)

@Composable
fun HomeSpinScreen(
    onFoodClick: (String) -> Unit,
    onHistoryClick: () -> Unit,
    onExploreClick: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()

    val gachaFeedbackHelper = remember(context) { GachaFeedbackHelper(context) }
    var isSoundEnabled by remember { mutableStateOf(true) }

    DisposableEffect(gachaFeedbackHelper) {
        onDispose {
            gachaFeedbackHelper.release()
        }
    }

    val foods by FoodRepository.foods.collectAsState()
    val favoriteIds by FoodRepository.favoriteIds.collectAsState()
    val userProfile by FoodRepository.userProfile.collectAsState()

    val mainGroups = listOf(MAIN_MEAL_LABEL, "Đồ uống", "Ăn vặt", "Món nhậu")
    var selectedGroup by remember { mutableStateOf(MAIN_MEAL_LABEL) }

    val availableBudgets = remember(selectedGroup) {
        if (selectedGroup == MAIN_MEAL_LABEL || selectedGroup == "Món nhậu") {
            lunchAndPubBudgets
        } else {
            drinkAndSnackBudgets
        }
    }

    var selectedBudget by remember { mutableStateOf(availableBudgets.last()) }
    var budgetDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        FoodRepository.ensureSyncedOnScreenOpen()
    }

    LaunchedEffect(selectedGroup) {
        selectedBudget = availableBudgets.last()
    }

    // All foods of the currently selected mainGroup (backward-compatible with "Ăn trưa" / "LUNCH" / "MAIN")
    val groupFoods = remember(foods, selectedGroup) {
        foods.filter { normalizeMainGroup(it.mainGroup) == selectedGroup }
    }

    // Filtered pool for the Horizontal Loot Box Strip (matches group & budget)
    val spinPool = remember(groupFoods, selectedBudget) {
        val maxP = selectedBudget.maxPrice
        val matched = if (maxP == null) {
            groupFoods
        } else {
            groupFoods.filter { it.price <= maxP }
        }
        matched.ifEmpty { groupFoods }
    }

    var isSpinning by remember { mutableStateOf(false) }
    var winningFood by remember { mutableStateOf<Food?>(null) }

    // Animatable representing the horizontal card index at the center pointer
    val spinAnimatable = remember { Animatable(0f) }
    var lastTickIndex by remember { mutableIntStateOf(0) }

    val itemWidthPx = remember(density) { with(density) { 136.dp.toPx() } }

    fun triggerLootBoxSpin() {
        if (isSpinning || spinPool.isEmpty()) return
        isSpinning = true
        winningFood = null

        val targetWinnerIndex = Random.nextInt(spinPool.size)
        val chosenFood = spinPool[targetWinnerIndex]

        coroutineScope.launch {
            val currentFloor = floor(spinAnimatable.value).toInt()
            lastTickIndex = currentFloor

            val minExtraCards = 32
            val cycles = (minExtraCards / spinPool.size).coerceAtLeast(1)
            val extraCards = cycles * spinPool.size
            val currentMod = ((currentFloor % spinPool.size) + spinPool.size) % spinPool.size
            val deltaToWinner = (targetWinnerIndex - currentMod + spinPool.size) % spinPool.size
            val targetPosition = (currentFloor + extraCards + deltaToWinner).toFloat()

            spinAnimatable.animateTo(
                targetValue = targetPosition,
                animationSpec = tween(
                    durationMillis = 2500,
                    easing = FastOutSlowInEasing
                )
            ) {
                val offsetPx = value * itemWidthPx
                val currentIndex = (offsetPx / itemWidthPx).toInt()
                if (currentIndex != lastTickIndex) {
                    lastTickIndex = currentIndex
                    gachaFeedbackHelper.playTick()
                }
            }

            isSpinning = false
            winningFood = chosenFood
            gachaFeedbackHelper.playRevealWin(chosenFood.rarity)
            FoodRepository.addSpinHistory(chosenFood)
        }
    }

    val inventoryPairs = remember(groupFoods) {
        groupFoods.chunked(2)
    }

    // Winning Result Dialog with Rarity Border
    winningFood?.let { winner ->
        if (!isSpinning) {
            LootBoxResultDialog(
                food = winner,
                isFavorite = favoriteIds.contains(winner.id),
                onToggleFavorite = { FoodRepository.toggleFavorite(winner.id) },
                onDismiss = { winningFood = null },
                onOpenDetail = {
                    val id = winner.id
                    winningFood = null
                    onFoodClick(id)
                },
                onOpenMaps = {
                    // Launch Maps/Browser directly using host Activity context before any dialog dismissal
                    openNearbyMapsForFood(context = context, foodName = winner.name)
                },
                onOrderGrabFood = {
                    openGrabFood(context = context, foodName = winner.name)
                },
                onSpinAgain = {
                    triggerLootBoxSpin()
                }
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Header Bar with Sound Toggle & History Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceCard)
                            .border(1.dp, LuxuryGold.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Restaurant,
                            contentDescription = null,
                            tint = LuxuryGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "HÔM NAY ĂN GÌ? • LOOT BOX",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryGold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Xin chào, ${userProfile.userName}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Sound On/Off Quick Toggle Button
                    IconButton(
                        onClick = {
                            isSoundEnabled = !isSoundEnabled
                            gachaFeedbackHelper.isSoundEnabled = isSoundEnabled
                            Toast.makeText(
                                context,
                                if (isSoundEnabled) "Đã bật âm thanh vòng quay" else "Đã tắt âm thanh vòng quay",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SurfaceCard)
                            .border(
                                1.dp,
                                if (isSoundEnabled) LuxuryGold.copy(alpha = 0.6f) else CardBorder,
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = if (isSoundEnabled) {
                                Icons.AutoMirrored.Filled.VolumeUp
                            } else {
                                Icons.AutoMirrored.Filled.VolumeOff
                            },
                            contentDescription = "Bật/Tắt âm thanh",
                            tint = if (isSoundEnabled) LuxuryGold else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Spin History Button
                    IconButton(
                        onClick = onHistoryClick,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SurfaceCard)
                            .border(1.dp, CardBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = "Lịch sử mở hòm",
                            tint = LuxuryGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // 2. Horizontal Loot Box Strip (Height 160.dp, Gold Border #D4AF37, Fixed Vertical Gold Pointer)
        item {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Casino,
                            contentDescription = null,
                            tint = LuxuryGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSpinning) "ĐANG KHAI MỞ HÒM MỸ VỊ..." else "HÒM VẬT PHẨM ẨM THỰC",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryGold,
                            letterSpacing = 0.8.sp
                        )
                    }
                    Text(
                        text = "${spinPool.size} vật phẩm khả dụng",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                HorizontalLootBoxStrip(
                    foods = spinPool,
                    animatedIndex = spinAnimatable.value,
                    isSpinning = isSpinning,
                    onCardClick = { food ->
                        if (!isSpinning) onFoodClick(food.id)
                    }
                )

                if (isSpinning) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = LuxuryGold,
                        trackColor = SurfaceCard
                    )
                }
            }
        }

        // 3. Row of 4 Main Group Tabs: "Bữa chính", "Đồ uống", "Ăn vặt", "Món nhậu"
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                mainGroups.forEach { group ->
                    val isSelected = selectedGroup == group
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = !isSpinning) { selectedGroup = group },
                        color = if (isSelected) LuxuryGold else SurfaceCard,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) LuxuryGold else CardBorder
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = group,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isSelected) Color(0xFF121212) else Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 4. Control Row: Budget Dropdown on Left (40% width) + Gold "KHAI MỞ NGAY" Button on Right (60% width)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left 40%: Budget Dropdown
                Box(modifier = Modifier.weight(0.4f)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isSpinning) { budgetDropdownExpanded = true },
                        color = SurfaceCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "NGÂN SÁCH",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LuxuryGold
                                )
                                Text(
                                    text = selectedBudget.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = "Chọn ngân sách",
                                tint = LuxuryGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = budgetDropdownExpanded,
                        onDismissRequest = { budgetDropdownExpanded = false },
                        modifier = Modifier
                            .background(SurfaceCard)
                            .border(1.dp, LuxuryGold.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    ) {
                        availableBudgets.forEach { tier ->
                            val isChosen = tier.label == selectedBudget.label
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = tier.label,
                                        fontSize = 13.sp,
                                        fontWeight = if (isChosen) FontWeight.ExtraBold else FontWeight.Normal,
                                        color = if (isChosen) LuxuryGold else Color.White
                                    )
                                },
                                onClick = {
                                    selectedBudget = tier
                                    budgetDropdownExpanded = false
                                },
                                colors = MenuDefaults.itemColors(
                                    textColor = Color.White,
                                    leadingIconColor = LuxuryGold,
                                    trailingIconColor = LuxuryGold
                                )
                            )
                        }
                    }
                }

                // Right 60%: Gold Button "KHAI MỞ NGAY"
                GoldButton(
                    text = if (isSpinning) "ĐANG MỞ..." else "KHAI MỞ NGAY",
                    onClick = { triggerLootBoxSpin() },
                    enabled = !isSpinning && spinPool.isNotEmpty(),
                    icon = Icons.Filled.Casino,
                    modifier = Modifier
                        .weight(0.6f)
                        .defaultMinSize(minHeight = 52.dp)
                )
            }
        }

        // 5. Section Header: "Trong kho có gì?"
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "KHO VẬT PHẨM • ${selectedGroup.uppercase()}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryGold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Trong kho có gì? (${groupFoods.size} món)",
                        fontFamily = FontFamily.Serif,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Text(
                    text = "Bộ lọc chi tiết →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryGold,
                    modifier = Modifier.clickable { onExploreClick() }
                )
            }
        }

        // 6. 2-Column Grid of all foods in the selected group
        items(inventoryPairs) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { food ->
                    InventoryLootCard(
                        food = food,
                        isFavorite = favoriteIds.contains(food.id),
                        onToggleFavorite = { FoodRepository.toggleFavorite(food.id) },
                        onClick = { onFoodClick(food.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun HorizontalLootBoxStrip(
    foods: List<Food>,
    animatedIndex: Float,
    isSpinning: Boolean,
    onCardClick: (Food) -> Unit
) {
    val cardWidthDp = 126.dp
    val cardSpacingDp = 10.dp
    val stepDp = cardWidthDp + cardSpacingDp
    val density = LocalDensity.current

    val baseIndex = floor(animatedIndex).toInt()
    val fraction = animatedIndex - baseIndex

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF151515))
            .border(1.5.dp, LuxuryGold, RoundedCornerShape(16.dp))
            .clipToBounds()
    ) {
        val centerX = with(density) { (maxWidth / 2).toPx() }
        val halfCardPx = with(density) { (cardWidthDp / 2).toPx() }
        val stepPx = with(density) { stepDp.toPx() }

        if (foods.isNotEmpty()) {
            // Render visible horizontal strip cards around center
            for (rel in -3..4) {
                val logicalIdx = baseIndex + rel
                val safeIdx = ((logicalIdx % foods.size) + foods.size) % foods.size
                val item = foods[safeIdx]
                val rarityColor = getRarityColor(item.rarity)

                val distanceFromCenter = rel - fraction
                val xOffsetPx = (centerX - halfCardPx + distanceFromCenter * stepPx).roundToInt()
                val isUnderNeedle = abs(distanceFromCenter) < 0.48f

                Box(
                    modifier = Modifier
                        .offset { IntOffset(xOffsetPx, 0) }
                        .width(cardWidthDp)
                        .fillMaxHeight()
                        .padding(vertical = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard)
                        .border(
                            width = if (isUnderNeedle) 2.dp else 1.5.dp,
                            color = rarityColor,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(enabled = !isSpinning) { onCardClick(item) }
                ) {
                    FoodAsyncImage(
                        imageUrl = item.imageUrl,
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.35f),
                                        Color.Transparent,
                                        Color(0xEE121212)
                                    )
                                )
                            )
                    )

                    // Rarity badge top-left
                    Surface(
                        color = rarityColor,
                        shape = RoundedCornerShape(bottomEnd = 8.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = item.rarity.uppercase(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    // Food Name & Price at bottom
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = item.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.formattedPrice(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentGold
                        )
                    }
                }
            }
        }

        // Left & Right edge vignette shadows
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xDD121212),
                        0.15f to Color.Transparent,
                        0.85f to Color.Transparent,
                        1.0f to Color(0xDD121212)
                    )
                )
        )

        // Fixed Vertical Gold Pointer Line in the Exact Center
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(3.dp)
                .fillMaxHeight()
                .background(LuxuryGold)
        )

        // Top & Bottom Gold Pointer Caps
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .width(16.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                .background(LuxuryGold)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .width(16.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                .background(LuxuryGold)
        )
    }
}

@Composable
private fun InventoryLootCard(
    food: Food,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rarityColor = getRarityColor(food.rarity)

    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column {
            // Rarity Color Bar at the very top edge of the card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(rarityColor)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
            ) {
                FoodAsyncImage(
                    imageUrl = food.imageUrl,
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
                                    Color.Black.copy(alpha = 0.65f)
                                )
                            )
                        )
                )

                // Green "Chay" badge if isVegetarian == true
                if (food.isVegetarian) {
                    Surface(
                        color = VegGreen,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "Chay",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                // Favorite heart toggle button top-right
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(BackgroundDark.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Thả tim",
                        tint = if (isFavorite) LuxuryGold else TextPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = food.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = food.subCategory.ifBlank { normalizeMainGroup(food.mainGroup) },
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Bottom row: Bold White Price on Left, Rarity Name on Bottom-Right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = food.formattedPrice(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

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

@Composable
private fun LootBoxResultDialog(
    food: Food,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit,
    onOpenDetail: () -> Unit,
    onOpenMaps: () -> Unit,
    onOrderGrabFood: () -> Unit,
    onSpinAgain: () -> Unit
) {
    val rarityColor = getRarityColor(food.rarity)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(2.5.dp, rarityColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = rarityColor,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ĐỘ HIẾM: ${food.rarity.uppercase()}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SurfaceElevated)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Yêu thích",
                            tint = if (isFavorite) LuxuryGold else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Chúc Mừng! Vật Phẩm Khai Mở",
                    fontFamily = FontFamily.Serif,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryGold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, rarityColor.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .clickable { onOpenDetail() }
                ) {
                    FoodAsyncImage(
                        imageUrl = food.imageUrl,
                        contentDescription = food.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xEE121212))
                                )
                            )
                    )

                    if (food.isVegetarian) {
                        Surface(
                            color = VegGreen,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "Món Chay",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = food.name,
                            fontFamily = FontFamily.Serif,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = food.formattedPrice(),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = LuxuryGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${food.rating} • ${food.subCategory}",
                                fontSize = 12.sp,
                                color = AccentGold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Nearest Restaurant Info
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = LuxuryGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = food.restaurant.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = food.restaurant.address,
                                fontSize = 11.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3 Required Action Buttons (flexible height, maxLines = 2, softWrap = true)
                val goldGradient = Brush.horizontalGradient(
                    colors = listOf(DarkGold, PrimaryGold, AccentGold, PrimaryGold)
                )
                Button(
                    onClick = onOpenMaps,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .background(brush = goldGradient, shape = RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = TextOnGold
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Map,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = TextOnGold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TÌM QUÁN GẦN TÔI (GOOGLE MAPS)",
                            fontSize = 13.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextOnGold,
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onOrderGrabFood,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrimaryGold.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceCard,
                            contentColor = PrimaryGold
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeliveryDining,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = PrimaryGold
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "ĐẶT GRABFOOD",
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryGold,
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onSpinAgain,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceCard,
                            contentColor = TextPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = PrimaryGold
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "KHAI MỞ LẦN NỮA",
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

fun openGoogleMaps(context: Context, lat: Double, lng: Double, name: String) {
    launchMapsNearCoordinates(context, lat, lng, name)
}

fun openGrabFood(context: Context, foodName: String) {
    try {
        val url = "https://food.grab.com/vn/vi/restaurants?search=${Uri.encode(foodName)}"
        val activity = context.findActivity()
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            if (activity == null) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        (activity ?: context).startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Không thể mở trình duyệt", Toast.LENGTH_SHORT).show()
    }
}
