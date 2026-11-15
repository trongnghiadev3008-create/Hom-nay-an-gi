package com.lttbdt.homnayangi.ui.profile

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lttbdt.homnayangi.core.components.DarkLuxuryButton
import com.lttbdt.homnayangi.core.components.GoldButton
import com.lttbdt.homnayangi.core.theme.AccentGold
import com.lttbdt.homnayangi.core.theme.BackgroundDark
import com.lttbdt.homnayangi.core.theme.CardBorder
import com.lttbdt.homnayangi.core.theme.PrimaryGold
import com.lttbdt.homnayangi.core.theme.SurfaceCard
import com.lttbdt.homnayangi.core.theme.SurfaceElevated
import com.lttbdt.homnayangi.core.theme.TextPrimary
import com.lttbdt.homnayangi.core.theme.TextSecondary
import com.lttbdt.homnayangi.data.repository.FoodRepository

enum class AuthMode {
    WELCOME,
    LOGIN,
    REGISTER,
    FORGOT_PASSWORD
}

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(AuthMode.WELCOME) }

    var fullName by remember { mutableStateOf("Lê Hoàng Yến") }
    var email by remember { mutableStateOf("hoangyen.gourmet@epicure.vn") }
    var password by remember { mutableStateOf("12345678") }
    var confirmPassword by remember { mutableStateOf("12345678") }
    var showPassword by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top back row when not in WELCOME
        if (mode != AuthMode.WELCOME) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { mode = AuthMode.WELCOME }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = PrimaryGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "QUAY LẠI CHÀO ĐÓN",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Luxury Gold Crest Logo
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceCard)
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(listOf(PrimaryGold, AccentGold, PrimaryGold)),
                    shape = RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.RestaurantMenu,
                contentDescription = null,
                tint = PrimaryGold,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            color = PrimaryGold.copy(alpha = 0.14f),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, PrimaryGold.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = PrimaryGold,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "HỘI VIÊN ẨM THỰC HOÀNG GIA",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGold,
                    letterSpacing = 0.8.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (mode) {
            AuthMode.WELCOME -> {
                Text(
                    text = "HÔM NAY ĂN GÌ?",
                    fontFamily = FontFamily.Serif,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Khám phá món ngon, lưu lại khẩu vị tinh hoa và đồng bộ lịch sử quay thưởng cá nhân hóa của bạn.",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, PrimaryGold.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "✦ ĐẶC QUYỀN GOLD MEMBER",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "• Lưu trữ không giới hạn danh sách món yêu thích\n• Nhật ký lịch sử vòng quay & thống kê ngân sách\n• Đề xuất quán ngon chuẩn vị Sài Gòn",
                            fontSize = 13.sp,
                            color = TextPrimary,
                            lineHeight = 20.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                GoldButton(
                    text = "ĐĂNG NHẬP HỘI VIÊN",
                    onClick = { mode = AuthMode.LOGIN }
                )

                Spacer(modifier = Modifier.height(12.dp))

                DarkLuxuryButton(
                    text = "TẠO TÀI KHOẢN MỚI",
                    onClick = { mode = AuthMode.REGISTER },
                    goldBorder = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = { mode = AuthMode.FORGOT_PASSWORD }
                ) {
                    Text(
                        text = "Quên mật khẩu truy cập?",
                        fontSize = 12.sp,
                        color = AccentGold
                    )
                }
            }

            AuthMode.LOGIN -> {
                Text(
                    text = "Chào mừng trở lại!",
                    fontFamily = FontFamily.Serif,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Đăng nhập để tiếp tục hành trình khám phá mỹ vị",
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(22.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "EMAIL HOẶC TÊN ĐĂNG NHẬP",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Filled.Email, contentDescription = null, tint = PrimaryGold)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = luxuryTextFieldColors()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "MẬT KHẨU",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = PrimaryGold)
                            },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = null,
                                        tint = TextSecondary
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = luxuryTextFieldColors()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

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
                                        checkedColor = PrimaryGold,
                                        checkmarkColor = BackgroundDark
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
                                color = PrimaryGold,
                                modifier = Modifier.clickable { mode = AuthMode.FORGOT_PASSWORD }
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        GoldButton(
                            text = "ĐĂNG NHẬP NGAY",
                            onClick = {
                                val displayName = if (email.contains("@")) {
                                    email.substringBefore("@").replaceFirstChar { it.uppercase() }
                                } else {
                                    fullName
                                }
                                FoodRepository.updateUserInfo(
                                    name = if (fullName.isNotBlank()) fullName else displayName,
                                    email = email.ifBlank { "hoangyen.gourmet@epicure.vn" },
                                    guest = false
                                )
                                Toast.makeText(context, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
                                onAuthSuccess()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Chưa có tài khoản? ", fontSize = 13.sp, color = TextSecondary)
                    Text(
                        text = "Đăng ký ngay",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGold,
                        modifier = Modifier.clickable { mode = AuthMode.REGISTER }
                    )
                }
            }

            AuthMode.REGISTER -> {
                Text(
                    text = "Tạo tài khoản mới",
                    fontFamily = FontFamily.Serif,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Lưu món yêu thích và tìm lại lựa chọn của bạn bất cứ lúc nào",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "HỌ VÀ TÊN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = PrimaryGold)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = luxuryTextFieldColors()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "ĐỊA CHỈ EMAIL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Filled.Email, contentDescription = null, tint = PrimaryGold)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = luxuryTextFieldColors()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "MẬT KHẨU",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = PrimaryGold)
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = luxuryTextFieldColors()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "XÁC NHẬN MẬT KHẨU",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = PrimaryGold)
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = luxuryTextFieldColors()
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        GoldButton(
                            text = "TẠO TÀI KHOẢN →",
                            onClick = {
                                FoodRepository.updateUserInfo(
                                    name = fullName.ifBlank { "Hội Viên Hoàng Gia" },
                                    email = email.ifBlank { "member@homnayangi.vn" },
                                    guest = false
                                )
                                Toast.makeText(
                                    context,
                                    "Chào mừng Hội viên Vàng ${FoodRepository.userName}!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                onAuthSuccess()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Đã có tài khoản? ", fontSize = 13.sp, color = TextSecondary)
                    Text(
                        text = "Đăng nhập",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGold,
                        modifier = Modifier.clickable { mode = AuthMode.LOGIN }
                    )
                }
            }

            AuthMode.FORGOT_PASSWORD -> {
                Text(
                    text = "Quên Mật Khẩu?",
                    fontFamily = FontFamily.Serif,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Nhập email đã đăng ký để nhận hướng dẫn đặt lại mật khẩu an toàn từ Hoàng Gia Ẩm Thực.",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "EMAIL TÀI KHOẢN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Filled.Email, contentDescription = null, tint = PrimaryGold)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = luxuryTextFieldColors()
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        GoldButton(
                            text = "GỬI LIÊN KẾT ĐẶT LẠI",
                            onClick = {
                                Toast.makeText(
                                    context,
                                    "Đã gửi liên kết khôi phục tới $email",
                                    Toast.LENGTH_LONG
                                ).show()
                                mode = AuthMode.LOGIN
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                DarkLuxuryButton(
                    text = "← QUAY LẠI ĐĂNG NHẬP",
                    onClick = { mode = AuthMode.LOGIN }
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        HorizontalDivider(thickness = 1.dp, color = CardBorder)

        Spacer(modifier = Modifier.height(16.dp))

        // Mandatory Guest Mode Button
        DarkLuxuryButton(
            text = "Tiếp tục không cần tài khoản (Khách)",
            onClick = {
                FoodRepository.loginAsGuest()
                Toast.makeText(
                    context,
                    "Đang tiếp tục với tư cách Thực Khách Hoàng Gia",
                    Toast.LENGTH_SHORT
                ).show()
                onAuthSuccess()
            },
            icon = Icons.Filled.PersonOutline,
            goldBorder = true
        )
    }
}

@Composable
private fun luxuryTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = SurfaceElevated,
    unfocusedContainerColor = SurfaceElevated,
    focusedBorderColor = PrimaryGold,
    unfocusedBorderColor = CardBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = PrimaryGold
)
