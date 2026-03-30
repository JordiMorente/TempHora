package com.touware.temphora

import androidx.compose.material.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
actual fun PlatformLogoImage(modifier: Modifier) {
    Icon(
        imageVector = Icons.Default.Timer,
        contentDescription = "Logo",
        modifier = modifier,
        tint = Color(0xFF3B5998)
    )
}

@Composable
actual fun PlatformFaceIdImage(modifier: Modifier) {
    Icon(
        imageVector = Icons.Default.Face,
        contentDescription = "Face ID",
        modifier = modifier,
        tint = Color(0xFF3B5998)
    )
}
