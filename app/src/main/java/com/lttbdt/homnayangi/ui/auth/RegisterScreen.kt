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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.lttbdt.homnayangi.core.components.GoldButton
import com.lttbdt.homnayangi.core.theme.AccentGold
import com.lttbdt.homnayangi.core.theme.BackgroundDark
import com.lttbdt.homnayangi.core.theme.CardBorder
import com.lttbdt.homnayangi.core.theme.DangerRed
import com.lttbdt.homnayangi.core.theme.LuxuryGold
import com.lttbdt.homnayangi.core.theme.SurfaceCard
import com.lttbdt.homnayangi.core.theme.SurfaceElevated
import com.lttbdt.homnayangi.core.theme.TextPrimary
import com.lttbdt.homnayangi.core.theme.TextSecondary
import com.lttbdt.homnayangi.data.repository.FoodRepository

@Composable
fun RegisterScreen(
    onBackClick: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val context = LocalContext.current

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var agreedTerms by remember { mutableStateOf(true) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun handleRegister() {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim()

        if (cleanName.isEmpty()) {
            errorMessage = "Vui lòng nhập họ và tên của bạn."
            return
        }
        if (cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            errorMessage = "Vui lòng nhập địa chỉ Email hợp lệ."
            return
        }
        if (password.length < 6) {
            errorMessage = "Mật khẩu quá yếu. Vui lòng nhập tối thiểu 6 ký tự."
            return
        }
        if (password != confirmPassword) {
            errorMessage = "Mật khẩu xác nhận không khớp."
            return
        }
        if (!agreedTerms) {
            errorMessage = "Vui lòng đồng ý với Điều khoản dịch vụ và Chính sách bảo mật."
            return
        }

        isLoading = true
        errorMessage = null

        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(cleanName)
            .build()

        // If currently logged in as Anonymous Guest, link with Email credential to preserve history & favorites
        if (currentUser != null && currentUser.isAnonymous) {
            val credential = EmailAuthProvider.getCredential(cleanEmail, password)
            currentUser.linkWithCredential(credential).addOnCompleteListener { linkTask ->
                if (linkTask.isSuccessful) {
                    val linkedUser = linkTask.result?.user ?: auth.currentUser
                    linkedUser?.updateProfile(profileUpdates)?.addOnCompleteListener {
                        isLoading = false
                        FoodRepository.syncFromFirebaseUser(auth.currentUser)
                        FoodRepository.userName = cleanName
                        FoodRepository.syncAuthWithBackend(
                            firebaseUser = auth.currentUser,
                            emailOverride = cleanEmail,
                            plainPassword = password,
                            customDisplayName = cleanName
                        )
                        Toast.makeText(
                            context,
                            "Đã nâng cấp và đồng bộ tài khoản thành công!",
                            Toast.LENGTH_SHORT
                        ).show()
                        onRegisterSuccess()
                    }
                } else {
                    isLoading = false
                    errorMessage = translateFirebaseError(linkTask.exception)
                }
            }
        } else {
            auth.createUserWithEmailAndPassword(cleanEmail, password)
                .addOnCompleteListener { createTask ->
                    if (createTask.isSuccessful) {
                        val newUser = createTask.result?.user ?: auth.currentUser
                        newUser?.updateProfile(profileUpdates)?.addOnCompleteListener {
                            isLoading = false
                            FoodRepository.syncFromFirebaseUser(auth.currentUser)
                            FoodRepository.userName = cleanName
                            FoodRepository.syncAuthWithBackend(
                                firebaseUser = auth.currentUser,
                                emailOverride = cleanEmail,
                                plainPassword = password,
                                customDisplayName = cleanName
                            )
                            Toast.makeText(
                                context,
                                "Tạo tài khoản Hội viên thành công!",
                                Toast.LENGTH_SHORT
                            ).show()
                            onRegisterSuccess()
                        }
                    } else {
                        isLoading = false
                        errorMessage = translateFirebaseError(createTask.exception)
                    }
                }
        }
    }

    val passwordStrengthLabel = when {
        password.isEmpty() -> "CHƯA NHẬP"
        password.length < 6 -> "YẾU"
        password.length < 9 -> "TRUNG BÌNH"
        else -> "MẠNH"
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
                text = "ĐĂNG KÝ HỘI VIÊN",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryGold,
                letterSpacing = 1.sp
            )

            Box(modifier = Modifier.size(40.dp))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Gold Icon Emblem
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceCard)
                .border(1.dp, LuxuryGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Restaurant,
                contentDescription = null,
                tint = LuxuryGold,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Tạo tài khoản mới",
            fontFamily = FontFamily.Serif,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Lưu món yêu thích và tìm lại lựa chọn của bạn bất cứ lúc nào.",
            fontSize = 13.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Member Privilege Sync Notice Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckBox,
                    contentDescription = null,
                    tint = LuxuryGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "ĐẶC QUYỀN HỘI VIÊN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryGold,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tự động đồng bộ hóa toàn bộ danh sách mỹ vị đã chọn lọc từ phiên dùng thử của bạn.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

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

        // Form Input Fields
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Họ và tên
            Column {
                Text(
                    text = "HỌ VÀ TÊN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Nguyễn Hoàng Long", color = TextSecondary.copy(alpha = 0.6f)) },
                    leadingIcon = {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = LuxuryGold)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = authOutlinedTextFieldColors()
                )
            }

            // 2. Địa chỉ Email
            Column {
                Text(
                    text = "ĐỊA CHỈ EMAIL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("hoanglong@epicure.vn", color = TextSecondary.copy(alpha = 0.6f)) },
                    leadingIcon = {
                        Icon(Icons.Filled.Email, contentDescription = null, tint = LuxuryGold)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = authOutlinedTextFieldColors()
                )
            }

            // 3. Mật khẩu
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "MẬT KHẨU",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryGold
                    )
                    Text(
                        text = passwordStrengthLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (password.length >= 6) AccentGold else TextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("••••••••••••", color = TextSecondary.copy(alpha = 0.6f)) },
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
            }

            // 4. Xác nhận mật khẩu
            Column {
                Text(
                    text = "XÁC NHẬN MẬT KHẨU",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("••••••••••••", color = TextSecondary.copy(alpha = 0.6f)) },
                    leadingIcon = {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = LuxuryGold)
                    },
                    trailingIcon = {
                        IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                            Icon(
                                imageVector = if (showConfirmPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Ẩn/Hiện mật khẩu",
                                tint = TextSecondary
                            )
                        }
                    },
                    visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = authOutlinedTextFieldColors()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Terms & Privacy Policy Checkbox
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = agreedTerms,
                onCheckedChange = { agreedTerms = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = LuxuryGold,
                    checkmarkColor = BackgroundDark,
                    uncheckedColor = CardBorder
                )
            )
            Text(
                text = "Tôi đồng ý với Điều khoản dịch vụ và Chính sách bảo mật của ẩm thực hoàng gia.",
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.clickable { agreedTerms = !agreedTerms }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator(
                color = LuxuryGold,
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .size(32.dp)
            )
        }

        GoldButton(
            text = if (isLoading) "ĐANG XỬ LÝ..." else "TẠO TÀI KHOẢN →",
            onClick = { handleRegister() },
            enabled = !isLoading,
            icon = Icons.AutoMirrored.Filled.ArrowForward
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Đã có tài khoản? ",
                fontSize = 13.sp,
                color = TextSecondary
            )
            Text(
                text = "Đăng nhập",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = LuxuryGold,
                modifier = Modifier.clickable { onNavigateToLogin() }
            )
        }
    }
}

@Composable
fun authOutlinedTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = SurfaceCard,
    unfocusedContainerColor = SurfaceCard,
    focusedBorderColor = LuxuryGold,
    unfocusedBorderColor = CardBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = LuxuryGold
)
