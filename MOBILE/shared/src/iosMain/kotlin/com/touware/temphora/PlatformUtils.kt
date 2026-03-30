package com.touware.temphora

import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalDate

@Composable
actual fun PlatformBackHandler(onBack: () -> Unit) {
    // iOS no tiene botón físico de atrás que requiera este handler
}

@Composable
actual fun showDatePicker(
    show: Boolean,
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    // Implementación simplificada para iOS. 
    // En una App real se usaría interop con UIDatePicker.
    // Por ahora, si es necesario, se puede usar un diálogo de Compose.
}

@Composable
actual fun showTimePicker(
    show: Boolean,
    initialHour: Int,
    initialMinute: Int,
    onTimeSelected: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    // Implementación simplificada para iOS (UIDatePicker mode time)
}

actual val systemLanguage: String
    get() = platform.Foundation.NSLocale.currentLocale.languageCode

actual val isTablet: Boolean
    get() {
        val idiom = platform.UIKit.UIDevice.currentDevice.userInterfaceIdiom
        return idiom == platform.UIKit.UIUserInterfaceIdiomPad
    }

actual suspend fun getPlatformCoordinates(): Pair<String, String>? {
    return null
}
