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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.lttbdt.homnayangi.core.components.DarkLuxuryButton
import com.lttbdt.homnayangi.core.components.GoldButton
import com.lttbdt.homnayangi.core.theme.AccentGold
import com.lttbdt.homnayangi.core.theme.BackgroundDark
import com.lttbdt.homnayangi.core.theme.CardBorder
import com.lttbdt.homnayangi.core.theme.DangerRed
import com.lttbdt.homnayangi.core.theme.LuxuryGold
import com.lttbdt.homnayangi.core.theme.StatusGreen
import com.lttbdt.homnayangi.core.theme.SurfaceCard
import com.lttbdt.homnayangi.core.theme.TextPrimary
import com.lttbdt.homnayangi.core.theme.TextSecondary

@Composable
fun ForgotPasswordScreen(
    onBackToLogin: () -> Unit
) {
    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    fun handleSendResetEmail() {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            errorMessage = "Vui lòng nhập địa chỉ Email đã đăng ký hợp lệ."
            successMessage = null
            return
        }

        isLoading = true
        errorMessage = null
        successMessage = null

        FirebaseAuth.getInstance().sendPasswordResetEmail(cleanEmail)
            .addOnCompleteListener { task ->
                isLoading = false
                if (task.isSuccessful) {
                    successMessage = "Đã gửi liên kết đặt lại mật khẩu tới $cleanEmail. Vui lòng kiểm tra hộp thư đến hoặc thư mục Spam."
                    Toast.makeText(
                        context,
                        "Đã gửi email đặt lại mật khẩu!",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    errorMessage = translateFirebaseError(task.exception)
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Back to Login Top Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onBackToLogin() }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Quay lại",
                tint = LuxuryGold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "QUAY LẠI ĐĂNG NHẬP",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryGold,
                letterSpacing = 0.8.sp
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Luxury Gold Emblem
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(SurfaceCard)
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(listOf(LuxuryGold, AccentGold, LuxuryGold)),
                    shape = RoundedCornerShape(22.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.RestaurantMenu,
                contentDescription = null,
                tint = LuxuryGold,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "KHÔI PHỤC QUYỀN TRUY CẬP",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = LuxuryGold,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Quên Mật Khẩu?",
            fontFamily = FontFamily.Serif,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Nhập email đã đăng ký để nhận hướng dẫn đặt lại mật khẩu an toàn từ hoàng gia ẩm thực.",
            fontSize = 13.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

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

        if (successMessage != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                color = StatusGreen.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, StatusGreen)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = StatusGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = successMessage!!,
                        fontSize = 12.sp,
                        color = Color(0xFFB9F6CA),
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Main Form Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "EMAIL TÀI KHOẢN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("quy-khach@amthuc.vn", color = TextSecondary.copy(alpha = 0.6f))
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Email, contentDescription = null, tint = LuxuryGold)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = authOutlinedTextFieldColors()
                )

                Spacer(modifier = Modifier.height(18.dp))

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
                    text = if (isLoading) "ĐANG GỬI..." else "GỬI LIÊN KẾT ĐẶT LẠI",
                    onClick = { handleSendResetEmail() },
                    enabled = !isLoading,
                    icon = Icons.Filled.History
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Quick Support Notice Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF241D0F)),
            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Filled.HelpOutline,
                    contentDescription = null,
                    tint = LuxuryGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "HỖ TRỢ NHANH",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryGold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Không nhận được thư? Kiểm tra thư mục Rác (Spam) hoặc thử lại sau 60 giây.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Bạn đã nhớ lại mật khẩu của mình?",
            fontSize = 12.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        DarkLuxuryButton(
            text = "QUAY LẠI ĐĂNG NHẬP",
            onClick = onBackToLogin,
            icon = Icons.Filled.Key,
            goldBorder = true
        )
    }
}
