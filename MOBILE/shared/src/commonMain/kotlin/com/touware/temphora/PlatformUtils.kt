package com.touware.temphora

import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalDate

@Composable
expect fun PlatformBackHandler(onBack: () -> Unit)

@Composable
expect fun showDatePicker(
    show: Boolean,
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
)

@Composable
expect fun showTimePicker(
    show: Boolean,
    initialHour: Int,
    initialMinute: Int,
    onTimeSelected: (Int, Int) -> Unit,
    onDismiss: () -> Unit
)

expect val systemLanguage: String

expect val isTablet: Boolean

suspend fun getCurrentCoordinates(): Pair<String, String>? {
    return getPlatformCoordinates()
}

expect suspend fun getPlatformCoordinates(): Pair<String, String>?
