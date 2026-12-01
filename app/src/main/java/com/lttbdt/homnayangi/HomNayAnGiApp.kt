package com.lttbdt.homnayangi

import android.app.Application
import coil.Coil
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class HomNayAnGiApp : Application(), ImageLoaderFactory {

    companion object {
        const val IMAGE_USER_AGENT = "HomNayAnGiAndroid/1.0 (https://homnayangi.vn)"
    }

    override fun onCreate() {
        super.onCreate()
        Coil.setImageLoader(this)
    }

    override fun newImageLoader(): ImageLoader {
        val userAgentInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", IMAGE_USER_AGENT)
                .header("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
                .build()
            chain.proceed(request)
        }

        val imageOkHttpClient = OkHttpClient.Builder()
            .addInterceptor(userAgentInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(imageOkHttpClient)
            .respectCacheHeaders(false)
            .crossfade(true)
            .placeholder(R.drawable.bg_food_placeholder)
            .error(R.drawable.bg_food_placeholder)
            .fallback(R.drawable.bg_food_placeholder)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("food_image_cache"))
                    .maxSizeBytes(120L * 1024 * 1024)
                    .build()
            }
            .build()
    }
}
