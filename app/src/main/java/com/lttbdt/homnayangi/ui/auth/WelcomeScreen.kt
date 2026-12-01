package com.lttbdt.homnayangi.ui.auth

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.lttbdt.homnayangi.R
import com.lttbdt.homnayangi.core.components.FoodAsyncImage
import com.lttbdt.homnayangi.core.components.GoldButton
import com.lttbdt.homnayangi.core.theme.AccentGold
import com.lttbdt.homnayangi.core.theme.BackgroundDark
import com.lttbdt.homnayangi.core.theme.CardBorder
import com.lttbdt.homnayangi.core.theme.DangerRed
import com.lttbdt.homnayangi.core.theme.LuxuryGold
import com.lttbdt.homnayangi.core.theme.PrimaryGold
import com.lttbdt.homnayangi.core.theme.SurfaceCard
import com.lttbdt.homnayangi.core.theme.SurfaceElevated
import com.lttbdt.homnayangi.core.theme.TextPrimary
import com.lttbdt.homnayangi.core.theme.TextSecondary
import com.lttbdt.homnayangi.data.repository.FoodRepository
import kotlinx.coroutines.launch

@Suppress("DEPRECATION")
@Composable
fun WelcomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val webClientId = stringResource(id = R.string.default_web_client_id)

    val foods by FoodRepository.foods.collectAsState()
    val previewFoods = remember(foods) { foods.take(3) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun firebaseSignInWithGoogleIdToken(idToken: String) {
        isLoading = true
        errorMessage = null
        val auth = FirebaseAuth.getInstance()
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val current = auth.currentUser

        val authTask = if (current != null && current.isAnonymous) {
            current.linkWithCredential(credential)
        } else {
            auth.signInWithCredential(credential)
        }

        authTask.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                isLoading = false
                FoodRepository.syncFromFirebaseUser(auth.currentUser)
                FoodRepository.syncAuthWithBackend(auth.currentUser)
                Toast.makeText(context, "Đăng nhập Google thành công!", Toast.LENGTH_SHORT).show()
                onAuthSuccess()
            } else {
                // If link failed because account already exists, sign in directly with credential
                auth.signInWithCredential(credential).addOnCompleteListener { fallbackTask ->
                    isLoading = false
                    if (fallbackTask.isSuccessful) {
                        FoodRepository.syncFromFirebaseUser(auth.currentUser)
                        FoodRepository.syncAuthWithBackend(auth.currentUser)
                        Toast.makeText(context, "Đăng nhập Google thành công!", Toast.LENGTH_SHORT).show()
                        onAuthSuccess()
                    } else {
                        errorMessage = translateFirebaseError(fallbackTask.exception)
                    }
                }
            }
        }
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account.idToken
                if (!idToken.isNullOrBlank()) {
                    firebaseSignInWithGoogleIdToken(idToken)
                } else {
                    isLoading = false
                    errorMessage = "Không lấy được ID Token từ Google."
                }
            } catch (e: ApiException) {
                isLoading = false
                errorMessage = "Đăng nhập Google bị hủy hoặc gặp lỗi (Mã: ${e.statusCode})."
            }
        } else {
            isLoading = false
        }
    }

    fun startGoogleSignIn() {
        if (isLoading) return
        isLoading = true
        errorMessage = null

        coroutineScope.launch {
            try {
                val credentialManager = CredentialManager.create(context)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(
                    request = request,
                    context = context
                )

                val cred = result.credential
                if (cred is CustomCredential &&
                    cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(cred.data)
                    firebaseSignInWithGoogleIdToken(googleIdTokenCredential.idToken)
                } else {
                    isLoading = false
                    errorMessage = "Loại thông tin xác thực Google không được hỗ trợ."
                }
            } catch (e: Exception) {
                // Fallback to GoogleSignInClient intent
                try {
                    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestIdToken(webClientId)
                        .requestEmail()
                        .build()
                    val googleSignInClient = GoogleSignIn.getClient(context, gso)
                    googleSignInLauncher.launch(googleSignInClient.signInIntent)
                } catch (ex: Exception) {
                    isLoading = false
                    errorMessage = "Không thể khởi chạy Google Sign-In: ${ex.localizedMessage}"
                }
            }
        }
    }

    fun signInAsAnonymousGuest() {
        if (isLoading) return
        isLoading = true
        errorMessage = null

        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser != null) {
            isLoading = false
            FoodRepository.syncFromFirebaseUser(auth.currentUser)
            FoodRepository.syncAuthWithBackend(auth.currentUser)
            onAuthSuccess()
            return
        }

        auth.signInAnonymously().addOnCompleteListener { task ->
            isLoading = false
            if (task.isSuccessful) {
                FoodRepository.syncFromFirebaseUser(auth.currentUser)
                FoodRepository.syncAuthWithBackend(auth.currentUser)
                Toast.makeText(
                    context,
                    "Đang trải nghiệm với tư cách Khách Ẩn Danh",
                    Toast.LENGTH_SHORT
                ).show()
                onAuthSuccess()
            } else {
                // Automatically fallback to Local Guest Session when Anonymous Auth is restricted
                // ("This operation is restricted to administrators only") or unavailable
                FoodRepository.activateLocalGuestSession()
                Toast.makeText(
                    context,
                    "Đang trải nghiệm chế độ Khách",
                    Toast.LENGTH_SHORT
                ).show()
                onAuthSuccess()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(6.dp))

            // 1. Capybara Brand Logo Box (decoded off Main Thread via Coil AsyncImage)
            val logoImageRequest = remember(context) {
                ImageRequest.Builder(context)
                    .data(R.drawable.logo_capybara)
                    .size(256)
                    .crossfade(false)
                    .build()
            }
            Box(
                modifier = Modifier
                    .size(108.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0D1117))
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(LuxuryGold, AccentGold, LuxuryGold)
                        ),
                        shape = RoundedCornerShape(24.dp)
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

            Spacer(modifier = Modifier.height(18.dp))

            // Small gold header "ẨM THỰC THƯỢNG HẠNG"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = LuxuryGold,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ẨM THỰC THƯỢNG HẠNG",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryGold,
                    letterSpacing = 1.4.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = LuxuryGold,
                    modifier = Modifier.size(13.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Large Gold Title "HÔM NAY ĂN GÌ?"
            Text(
                text = "HÔM NAY ĂN GÌ?",
                fontFamily = FontFamily.Serif,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = LuxuryGold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Khám phá món ngon, lưu lại khẩu vị của bạn.",
                fontSize = 13.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Intro Feature Card: "Vòng Quay May Mắn - Ẩm thực tinh hoa • Trao quyền quyết định"
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(LuxuryGold.copy(alpha = 0.15f))
                                .border(1.dp, LuxuryGold.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Casino,
                                contentDescription = null,
                                tint = LuxuryGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Vòng Quay May Mắn ♕",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentGold
                            )
                            Text(
                                text = "Ẩm thực tinh hoa • Trao quyền quyết định",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.Restaurant,
                        contentDescription = null,
                        tint = LuxuryGold.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (errorMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    color = DangerRed.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(10.dp),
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

            if (isLoading) {
                CircularProgressIndicator(
                    color = LuxuryGold,
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .size(32.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Button 1: GoldButton "ĐĂNG NHẬP" -> LoginScreen
            GoldButton(
                text = "ĐĂNG NHẬP",
                onClick = onNavigateToLogin,
                enabled = !isLoading,
                icon = Icons.Filled.Lock
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Button 2: Dark Background Gold Border "TẠO TÀI KHOẢN" -> RegisterScreen
            OutlinedButton(
                onClick = onNavigateToRegister,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceCard,
                    contentColor = LuxuryGold
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.EditNote,
                    contentDescription = null,
                    tint = LuxuryGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "TẠO TÀI KHOẢN",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryGold,
                    letterSpacing = 0.8.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Divider "HOẶC TIẾP TỤC VỚI"
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = CardBorder)
                Text(
                    text = "  HOẶC TIẾP TỤC VỚI  ",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = CardBorder)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Button 3: "G Tiếp tục với Google"
            OutlinedButton(
                onClick = { startGoogleSignIn() },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceCard,
                    contentColor = TextPrimary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "G",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF4285F4)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Tiếp tục với Google",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Button 4: Gold text "Tiếp tục không cần tài khoản (Khách) →"
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = !isLoading) { signInAsAnonymousGuest() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Tiếp tục không cần tài khoản (Khách)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryGold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = LuxuryGold,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Tự do quay số và khám phá ẩm thực không giới hạn",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Bottom Section: "HÔM NAY BẠN MUỐN GÌ?" with 3 Featured Food Cards
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HÔM NAY BẠN MUỐN GÌ?",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = "3 Gợi Ý Nổi Bật",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryGold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                previewFoods.forEach { food ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(118.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.35f))
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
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
                                                Color.Transparent,
                                                Color(0xEE121212)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = food.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = food.subCategory.ifBlank { food.mainGroup },
                                    fontSize = 9.sp,
                                    color = LuxuryGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Bằng cách tiếp tục, bạn đồng ý với Điều Khoản Phục Vụ và Chính Sách Khẩu Vị của chúng tôi.",
                fontSize = 10.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
