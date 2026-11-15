package com.lttbdt.homnayangi.ui.auth

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

fun translateFirebaseError(e: Throwable?): String {
    if (e == null) return "Đã xảy ra lỗi không xác định. Vui lòng thử lại."
    return when (e) {
        is FirebaseAuthUserCollisionException -> "Email đã được sử dụng bởi một tài khoản khác."
        is FirebaseAuthWeakPasswordException -> "Mật khẩu quá yếu. Vui lòng nhập ít nhất 6 ký tự."
        is FirebaseAuthInvalidCredentialsException -> "Email hoặc mật khẩu không chính xác, hoặc định dạng email không hợp lệ."
        is FirebaseAuthInvalidUserException -> "Tài khoản không tồn tại hoặc đã bị vô hiệu hóa."
        is FirebaseNetworkException -> "Lỗi kết nối mạng. Vui lòng kiểm tra Internet của bạn."
        else -> {
            val msg = e.localizedMessage.orEmpty()
            when {
                msg.contains("email address is already in use", ignoreCase = true) ->
                    "Email đã được sử dụng bởi một tài khoản khác."
                msg.contains("password is invalid", ignoreCase = true) ||
                    msg.contains("INVALID_LOGIN_CREDENTIALS", ignoreCase = true) ->
                    "Email hoặc mật khẩu không chính xác."
                msg.contains("badly formatted", ignoreCase = true) ->
                    "Định dạng địa chỉ Email không hợp lệ."
                msg.contains("no user record", ignoreCase = true) ->
                    "Không tìm thấy tài khoản nào với địa chỉ Email này."
                else -> "Lỗi xác thực: ${msg.ifBlank { "Vui lòng thử lại sau." }}"
            }
        }
    }
}
