@file:JvmName("PlatformUtilsAndroid")
package com.touware.temphora

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalDate

@Composable
actual fun PlatformBackHandler(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
}

@Composable
actual fun showDatePicker(
    show: Boolean,
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    if (show) {
        val context = androidx.compose.ui.platform.LocalContext.current
        android.app.DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                onDateSelected(LocalDate(year, month + 1, dayOfMonth))
            },
            initialDate.year,
            initialDate.monthNumber - 1,
            initialDate.dayOfMonth
        ).apply {
            setOnDismissListener { onDismiss() }
            show()
        }
    }
}

@Composable
actual fun showTimePicker(
    show: Boolean,
    initialHour: Int,
    initialMinute: Int,
    onTimeSelected: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    if (show) {
        val context = androidx.compose.ui.platform.LocalContext.current
        android.app.TimePickerDialog(
            context,
            { _, hour, minute ->
                onTimeSelected(hour, minute)
            },
            initialHour,
            initialMinute,
            true // FORMATO 24H
        ).apply {
            setOnDismissListener { onDismiss() }
            show()
        }
    }
}

actual val systemLanguage: String
    get() = java.util.Locale.getDefault().language

actual val isTablet: Boolean
    get() {
        val context = androidContext ?: return false
        val configuration = context.resources.configuration
        return configuration.smallestScreenWidthDp >= 600
    }

private var androidContext: android.content.Context? = null

fun initAndroidPlatform(context: android.content.Context) {
    androidContext = context
}

actual suspend fun getPlatformCoordinates(): Pair<String, String>? {
    val context = androidContext ?: return null
    if (androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
        return null
    }
    
    return try {
        val locationManager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
        val location = locationManager.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER) 
            ?: locationManager.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER)
            
        location?.let {
            Pair(it.latitude.toString(), it.longitude.toString())
        }
    } catch (e: Exception) {
        null
    }
}
