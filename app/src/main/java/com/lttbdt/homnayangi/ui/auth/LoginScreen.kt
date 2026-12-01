package com.lttbdt.homnayangi.ui.auth

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.lttbdt.homnayangi.R
import com.lttbdt.homnayangi.core.components.DarkLuxuryButton
import com.lttbdt.homnayangi.core.components.GoldButton
import com.lttbdt.homnayangi.core.theme.AccentGold
import com.lttbdt.homnayangi.core.theme.BackgroundDark
import com.lttbdt.homnayangi.core.theme.CardBorder
import com.lttbdt.homnayangi.core.theme.DangerRed
import com.lttbdt.homnayangi.core.theme.LuxuryGold
import com.lttbdt.homnayangi.core.theme.SurfaceCard
import com.lttbdt.homnayangi.core.theme.TextPrimary
import com.lttbdt.homnayangi.core.theme.TextSecondary
import com.lttbdt.homnayangi.data.repository.FoodRepository

@Composable
fun LoginScreen(
    onBackClick: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun handleEmailLogin() {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            errorMessage = "Vui lòng nhập địa chỉ Email hợp lệ."
            return
        }
        if (password.isEmpty()) {
            errorMessage = "Vui lòng nhập mật khẩu của bạn."
            return
        }

        isLoading = true
        errorMessage = null

        val auth = FirebaseAuth.getInstance()
        auth.signInWithEmailAndPassword(cleanEmail, password)
            .addOnCompleteListener { task ->
                isLoading = false
                if (task.isSuccessful) {
                    FoodRepository.syncFromFirebaseUser(auth.currentUser)
                    FoodRepository.syncAuthWithBackend(
                        firebaseUser = auth.currentUser,
                        emailOverride = cleanEmail,
                        plainPassword = password
                    )
                    Toast.makeText(context, "Chào mừng trở lại!", Toast.LENGTH_SHORT).show()
                    onLoginSuccess()
                } else {
                    errorMessage = translateFirebaseError(task.exception)
                }
            }
    }

    fun handleGuestLogin() {
        if (isLoading) return
        isLoading = true
        errorMessage = null

        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser != null) {
            isLoading = false
            FoodRepository.syncFromFirebaseUser(auth.currentUser)
            FoodRepository.syncAuthWithBackend(auth.currentUser)
            onLoginSuccess()
            return
        }

        auth.signInAnonymously().addOnCompleteListener { task ->
            isLoading = false
            if (task.isSuccessful) {
                FoodRepository.syncFromFirebaseUser(auth.currentUser)
                FoodRepository.syncAuthWithBackend(auth.currentUser)
                Toast.makeText(
                    context,
                    "Đang tiếp tục với tư cách Khách Ẩn Danh",
                    Toast.LENGTH_SHORT
                ).show()
                onLoginSuccess()
            } else {
                // Automatically fallback to Local Guest Session when Anonymous Auth is restricted
                // ("This operation is restricted to administrators only") or unavailable
                FoodRepository.activateLocalGuestSession()
                Toast.makeText(
                    context,
                    "Đang trải nghiệm chế độ Khách",
                    Toast.LENGTH_SHORT
                ).show()
                onLoginSuccess()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SurfaceCard)
                    .border(1.dp, CardBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = LuxuryGold
                )
            }

            Text(
                text = "ĐĂNG NHẬP HỘI VIÊN",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryGold,
                letterSpacing = 1.sp
            )

            Box(modifier = Modifier.size(40.dp))
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Capybara Brand Logo Emblem (decoded off Main Thread via Coil AsyncImage)
        val logoImageRequest = remember(context) {
            ImageRequest.Builder(context)
                .data(R.drawable.logo_capybara)
                .size(256)
                .crossfade(false)
                .build()
        }
        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF0D1117))
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(listOf(LuxuryGold, AccentGold, LuxuryGold)),
                    shape = RoundedCornerShape(22.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = logoImageRequest,
                contentDescription = "Logo Hôm Nay Ăn Gì?",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = LuxuryGold,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "HỘI VIÊN ẨM THỰC",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = LuxuryGold,
                letterSpacing = 1.2.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Chào mừng trở lại!",
            fontFamily = FontFamily.Serif,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Đăng nhập để tiếp tục hành trình khám phá món ngon và đồng bộ danh sách yêu thích.",
            fontSize = 13.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        if (errorMessage != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                color = DangerRed.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f))
            ) {
                Text(
                    text = errorMessage!!,
                    fontSize = 12.sp,
                    color = Color(0xFFFF8A80),
                    modifier = Modifier.padding(12.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Main Login Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "EMAIL HOẶC TÊN ĐĂNG NHẬP",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("gourmet@homnayangi.vn", color = TextSecondary.copy(alpha = 0.6f))
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Email, contentDescription = null, tint = LuxuryGold)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = authOutlinedTextFieldColors()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "MẬT KHẨU",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("••••••••••••", color = TextSecondary.copy(alpha = 0.6f))
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = LuxuryGold)
                    },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Ẩn/Hiện mật khẩu",
                                tint = TextSecondary
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = authOutlinedTextFieldColors()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = LuxuryGold,
                                checkmarkColor = BackgroundDark,
                                uncheckedColor = CardBorder
                            )
                        )
                        Text(
                            text = "Ghi nhớ đăng nhập",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    Text(
                        text = "Quên mật khẩu?",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryGold,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable { onNavigateToForgotPassword() }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = LuxuryGold,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                GoldButton(
                    text = if (isLoading) "ĐANG ĐĂNG NHẬP..." else "ĐĂNG NHẬP",
                    onClick = { handleEmailLogin() },
                    enabled = !isLoading,
                    icon = Icons.Filled.Restaurant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = BackgroundDark.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = null,
                            tint = LuxuryGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Bảo mật chuẩn mã hóa cao cấp Firebase Authentication.",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Chưa có tài khoản? ",
                fontSize = 13.sp,
                color = TextSecondary
            )
            Text(
                text = "Đăng ký ngay",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = LuxuryGold,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { onNavigateToRegister() }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = CardBorder)
            Text(
                text = "  HOẶC  ",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = CardBorder)
        }

        Spacer(modifier = Modifier.height(14.dp))

        DarkLuxuryButton(
            text = "Tiếp tục với tư cách Khách",
            onClick = { handleGuestLogin() },
            icon = Icons.Filled.PersonOutline,
            goldBorder = true
        )
    }
}
