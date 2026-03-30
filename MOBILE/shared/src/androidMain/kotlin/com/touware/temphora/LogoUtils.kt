package com.touware.temphora

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource

@Composable
actual fun PlatformLogoImage(modifier: Modifier) {
    Image(
        painter = painterResource(id = R.drawable.logo),
        contentDescription = "Logo",
        modifier = modifier
    )
}

@Composable
actual fun PlatformFaceIdImage(modifier: Modifier) {
    Image(
        painter = painterResource(id = R.drawable.face_auth_logo),
        contentDescription = "Face ID",
        modifier = modifier
    )
}
