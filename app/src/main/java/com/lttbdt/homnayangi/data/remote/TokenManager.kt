package com.lttbdt.homnayangi.data.remote

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object TokenManager {
    private const val PREFS_NAME = "hom_nay_an_gi_auth_prefs"
    private const val KEY_JWT_TOKEN = "jwt_token"

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var cachedToken: String? = null

    @Volatile
    private var prefs: SharedPreferences? = null

    /**
     * Must be called from Dispatchers.IO (handled by FoodRepository.init).
     */
    fun init(context: Context) {
        if (prefs == null) {
            val appContext = context.applicationContext
            val sp = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs = sp
            cachedToken = sp.getString(KEY_JWT_TOKEN, null)
        }
    }

    fun getToken(): String? = cachedToken

    fun saveToken(token: String?) {
        val clean = token?.trim()?.takeIf { it.isNotEmpty() }
        cachedToken = clean
        ioScope.launch {
            prefs?.edit()?.apply {
                if (clean == null) {
                    remove(KEY_JWT_TOKEN)
                } else {
                    putString(KEY_JWT_TOKEN, clean)
                }
                apply()
            }
        }
    }

    fun clearToken() {
        cachedToken = null
        ioScope.launch {
            prefs?.edit()?.remove(KEY_JWT_TOKEN)?.apply()
        }
    }
}
