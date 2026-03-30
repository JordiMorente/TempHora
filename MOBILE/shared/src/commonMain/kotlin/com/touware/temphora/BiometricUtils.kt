package com.touware.temphora

import androidx.compose.runtime.Composable

@Composable
expect fun rememberBiometricAuthenticator(
    onSuccess: () -> Unit,
    onError: (String) -> Unit
): BiometricAuthenticator

interface BiometricAuthenticator {
    fun authenticate(title: String, subtitle: String)
    fun isAvailable(): Boolean
}
