package com.lttbdt.homnayangi.ui.profile

import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.lttbdt.homnayangi.core.components.DarkLuxuryButton
import com.lttbdt.homnayangi.core.components.GoldButton
import com.lttbdt.homnayangi.core.theme.AccentGold
import com.lttbdt.homnayangi.core.theme.BackgroundDark
import com.lttbdt.homnayangi.core.theme.CardBorder
import com.lttbdt.homnayangi.core.theme.DangerRed
import com.lttbdt.homnayangi.core.theme.PrimaryGold
import com.lttbdt.homnayangi.core.theme.SurfaceCard
import com.lttbdt.homnayangi.core.theme.SurfaceElevated
import com.lttbdt.homnayangi.core.theme.TextOnGold
import com.lttbdt.homnayangi.core.theme.TextPrimary
import com.lttbdt.homnayangi.core.theme.TextSecondary
import com.lttbdt.homnayangi.data.repository.FoodRepository

@Composable
fun ProfileScreen(
    onNavigateToHistory: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToUpgradeRegister: () -> Unit,
    onLogoutToWelcome: () -> Unit
) {
    val context = LocalContext.current
    val favoriteIds by FoodRepository.favoriteIds.collectAsState()
    val spinHistory by FoodRepository.spinHistory.collectAsState()
    val userProfile by FoodRepository.userProfile.collectAsState()

    val auth = remember { FirebaseAuth.getInstance() }
    var firebaseUser by remember { mutableStateOf(auth.currentUser) }

    LaunchedEffect(Unit) {
        FoodRepository.ensureSyncedOnScreenOpen()
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            firebaseUser = firebaseAuth.currentUser
            FoodRepository.syncFromFirebaseUser(firebaseAuth.currentUser)
            if (firebaseAuth.currentUser != null) {
                FoodRepository.ensureSyncedOnScreenOpen()
            }
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    val isAnonymousUser = firebaseUser?.isAnonymous ?: true
    val realDisplayName = when {
        isAnonymousUser -> userProfile.userName.ifBlank { "Khách Ẩn Danh" }
        !firebaseUser?.displayName.isNullOrBlank() -> firebaseUser?.displayName!!
        !firebaseUser?.email.isNullOrBlank() ->
            firebaseUser!!.email!!.substringBefore("@").replaceFirstChar { it.uppercase() }
        else -> userProfile.userName.ifBlank { "Hội Viên Ẩm Thực" }
    }

    val realEmail = when {
        isAnonymousUser -> "Phiên dùng thử ẩn danh • Chưa liên kết"
        !firebaseUser?.email.isNullOrBlank() -> firebaseUser?.email!!
        else -> userProfile.userEmail
    }

    val realPhotoUrl = firebaseUser?.photoUrl?.toString() ?: userProfile.photoUrl

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var isDeletingAccount by remember { mutableStateOf(false) }
    var mealReminderEnabled by remember { mutableStateOf(true) }

    // Edit User Display Name Dialog
    if (showEditProfileDialog) {
        var newName by remember { mutableStateOf(realDisplayName) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            containerColor = SurfaceCard,
            title = {
                Text(
                    text = "Cập nhật Tên Hiển Thị",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGold
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Họ và tên", color = TextSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceElevated,
                            unfocusedContainerColor = SurfaceElevated,
                            focusedBorderColor = PrimaryGold,
                            unfocusedBorderColor = CardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = PrimaryGold
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleanName = newName.trim().ifBlank { realDisplayName }
                        val current = auth.currentUser
                        if (current != null) {
                            val req = UserProfileChangeRequest.Builder()
                                .setDisplayName(cleanName)
                                .build()
                            current.updateProfile(req).addOnCompleteListener {
                                FoodRepository.syncFromFirebaseUser(auth.currentUser)
                                FoodRepository.userName = cleanName
                                FoodRepository.syncAuthWithBackend(
                                    firebaseUser = auth.currentUser,
                                    customDisplayName = cleanName
                                )
                                firebaseUser = auth.currentUser
                            }
                        } else {
                            FoodRepository.userName = cleanName
                            FoodRepository.syncAuthWithBackend(
                                firebaseUser = null,
                                customDisplayName = cleanName
                            )
                        }
                        showEditProfileDialog = false
                    }
                ) {
                    Text("CẬP NHẬT", color = PrimaryGold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("HỦY", color = TextSecondary)
                }
            }
        )
    }

    // Delete Account Confirmation Dialog (Google Play Policy: DELETE /api/user/account + Firebase delete)
    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeletingAccount) showDeleteAccountDialog = false },
            containerColor = SurfaceCard,
            title = {
                Text(
                    text = "Xác nhận Xóa Tài Khoản?",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = DangerRed
                )
            },
            text = {
                Text(
                    text = "Tài khoản trên hệ thống máy chủ, Firebase Authentication cùng toàn bộ danh sách yêu thích và lịch sử quay sẽ bị xóa vĩnh viễn.",
                    fontSize = 13.sp,
                    color = TextPrimary
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isDeletingAccount,
                    onClick = {
                        isDeletingAccount = true
                        FoodRepository.deleteUserAccount {
                            isDeletingAccount = false
                            showDeleteAccountDialog = false
                            Toast.makeText(
                                context,
                                "Đã xóa tài khoản và toàn bộ dữ liệu thành công",
                                Toast.LENGTH_SHORT
                            ).show()
                            onLogoutToWelcome()
                        }
                    }
                ) {
                    Text(
                        text = if (isDeletingAccount) "ĐANG XÓA..." else "XÓA VĨNH VIỄN",
                        color = DangerRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeletingAccount,
                    onClick = { showDeleteAccountDialog = false }
                ) {
                    Text("GIỮ LẠI", color = PrimaryGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Column {
                Text(
                    text = "ẨM THỰC THƯỢNG HẠNG",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Tài Khoản",
                    fontFamily = FontFamily.Serif,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        }

        // User Profile Card with Real Firebase Data (DisplayName, Email, Google PhotoURL)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(PrimaryGold, AccentGold.copy(alpha = 0.4f), PrimaryGold)
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(SurfaceElevated)
                            .border(2.dp, PrimaryGold, RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!realPhotoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = realPhotoUrl,
                                contentDescription = "Avatar Google",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Avatar mặc định",
                                tint = PrimaryGold,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = realDisplayName,
                            fontFamily = FontFamily.Serif,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = PrimaryGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = realEmail,
                        fontSize = 13.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = PrimaryGold.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, PrimaryGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = PrimaryGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAnonymousUser) {
                                    "PHIÊN KHÁCH ẨN DANH (ANONYMOUS GUEST)"
                                } else {
                                    "ĐÃ KÍCH HOẠT • HỘI VIÊN VÀNG (GOLD MEMBER)"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryGold
                            )
                        }
                    }

                    // If Anonymous Guest -> Show Gold Upgrade Button leading to RegisterScreen
                    if (isAnonymousUser) {
                        Spacer(modifier = Modifier.height(14.dp))
                        GoldButton(
                            text = "Nâng cấp / Tạo tài khoản chính thức",
                            onClick = onNavigateToUpgradeRegister,
                            icon = Icons.Filled.PersonAdd
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Đồng bộ toàn bộ món yêu thích & lịch sử mở hòm sang tài khoản chính thức",
                            fontSize = 11.sp,
                            color = AccentGold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Single full-width "Chỉnh sửa hồ sơ" button (Ngân sách button removed)
                    DarkLuxuryButton(
                        text = "Chỉnh sửa hồ sơ",
                        onClick = { showEditProfileDialog = true },
                        icon = Icons.Filled.Edit,
                        goldBorder = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 2 Balanced Dynamic Stats Cards (50% - 50%): MÓN YÊU THÍCH & LẦN QUAY MÓN
        item {
            Column {
                Text(
                    text = "CHỈ SỐ TRẢI NGHIỆM ẨM THỰC",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGold,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatLuxuryCard(
                        icon = Icons.Filled.Favorite,
                        value = "${favoriteIds.size}",
                        label = "MÓN YÊU THÍCH",
                        onClick = onNavigateToFavorites,
                        modifier = Modifier.weight(1f)
                    )
                    StatLuxuryCard(
                        icon = Icons.Filled.Casino,
                        value = "${spinHistory.size}",
                        label = "LẦN QUAY MÓN",
                        onClick = onNavigateToHistory,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Menu Navigation Items (Ngân sách mặc định row removed)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    ProfileMenuItem(
                        icon = Icons.Filled.Favorite,
                        title = "Món yêu thích (${favoriteIds.size} món)",
                        subtitle = "Xem và quản lý thực đơn lưu trữ từ vòng quay",
                        onClick = onNavigateToFavorites
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = CardBorder)
                    ProfileMenuItem(
                        icon = Icons.Filled.History,
                        title = "Lịch sử chọn món (${spinHistory.size} lượt)",
                        subtitle = "Nhật ký mở hòm và quay roulette ẩm thực",
                        onClick = onNavigateToHistory
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = CardBorder)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PrimaryGold.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = PrimaryGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Thông báo & Giờ ăn",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Gợi ý bữa trưa 11:30 & bữa tối 18:30",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = mealReminderEnabled,
                            onCheckedChange = { mealReminderEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = TextOnGold,
                                checkedTrackColor = PrimaryGold,
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = SurfaceElevated
                            )
                        )
                    }
                }
            }
        }

        // Logout & Delete Account Buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DarkLuxuryButton(
                    text = "ĐĂNG XUẤT TÀI KHOẢN",
                    onClick = {
                        FoodRepository.signOut()
                        Toast.makeText(context, "Đã đăng xuất tài khoản", Toast.LENGTH_SHORT).show()
                        onLogoutToWelcome()
                    },
                    icon = Icons.AutoMirrored.Filled.Logout,
                    goldBorder = true
                )

                OutlinedButton(
                    onClick = { showDeleteAccountDialog = true },
                    enabled = !isDeletingAccount,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteForever,
                        contentDescription = null,
                        tint = DangerRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isDeletingAccount) "ĐANG XÓA TÀI KHOẢN..." else "XÓA TÀI KHOẢN",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DangerRed
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StatLuxuryCard(
    icon: ImageVector,
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, PrimaryGold.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryGold,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontFamily = FontFamily.Serif,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PrimaryGold.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryGold,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = PrimaryGold
        )
    }
}
