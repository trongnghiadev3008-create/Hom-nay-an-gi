package com.lttbdt.homnayangi.core.components

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.lttbdt.homnayangi.HomNayAnGiApp
import com.lttbdt.homnayangi.R

@Composable
fun FoodAsyncImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val placeholderPainter = painterResource(id = R.drawable.bg_food_placeholder)
    val cleanUrl = imageUrl?.trim()?.takeIf { it.isNotEmpty() }

    val imageRequest = remember(context, cleanUrl) {
        ImageRequest.Builder(context)
            .data(cleanUrl)
            .setHeader("User-Agent", HomNayAnGiApp.IMAGE_USER_AGENT)
            .crossfade(true)
            .build()
    }

    AsyncImage(
        model = imageRequest,
        contentDescription = contentDescription,
        placeholder = placeholderPainter,
        error = placeholderPainter,
        fallback = placeholderPainter,
        contentScale = contentScale,
        modifier = modifier.background(Color(0xFF1C1915))
    )
}
