package com.touware.temphora

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.LocalAuthentication.*
import platform.Foundation.NSError
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_async

@Composable
actual fun rememberBiometricAuthenticator(
    onSuccess: () -> Unit,
    onError: (String) -> Unit
): BiometricAuthenticator {
    return remember {
        object : BiometricAuthenticator {
            override fun authenticate(title: String, subtitle: String) {
                val context = LAContext()
                val error = null as NSError?
                
                if (context.canEvaluatePolicy(LAPolicyDeviceOwnerAuthenticationWithBiometrics, null)) {
                    context.evaluatePolicy(
                        LAPolicyDeviceOwnerAuthenticationWithBiometrics,
                        localizedReason = "$title: $subtitle"
                    ) { success, nsError ->
                        dispatch_async(dispatch_get_main_queue()) {
                            if (success) {
                                onSuccess()
                            } else {
                                onError(nsError?.localizedDescription ?: "Error de autenticación")
                            }
                        }
                    }
                } else {
                    onError("Biometría no disponible")
                }
            }

            override fun isAvailable(): Boolean {
                val context = LAContext()
                return context.canEvaluatePolicy(LAPolicyDeviceOwnerAuthenticationWithBiometrics, null)
            }
        }
    }
}
