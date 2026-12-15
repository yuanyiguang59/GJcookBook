package com.example.gjcookbook.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.gjcookbook.data.image.ImageRef

@Composable
fun RecipeImage(
    imageRef: String?,
    contentDescription: String?,
    coverColor: Long,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    if (imageRef.isNullOrBlank()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(coverColor)),
        )
        return
    }
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(ImageRef.toCoilModel(context, imageRef))
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier.fillMaxSize(),
    )
}
