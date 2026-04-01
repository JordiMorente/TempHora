package com.touware.temphora

import kotlinx.coroutines.launch

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.touware.temphora.api.TempHoraApi
import com.touware.temphora.model.*
import kotlinx.datetime.*

@Composable
fun RecordsView(
    user: AuthResponse,
    api: TempHoraApi,
    fromDate: LocalDate,
    toDate: LocalDate,
    onFromDateChange: (LocalDate) -> Unit,
    onToDateChange: (LocalDate) -> Unit,
    onEditRecord: (RegistroResponse) -> Unit
) {
    val currentStrings = strings()
    val scope = rememberCoroutineScope()
    
    var registros by remember { mutableStateOf<List<RegistroResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    
    var showFromPicker by remember { mutableStateOf(false) }
    var showToPicker by remember { mutableStateOf(false) }

    showDatePicker(
        show = showFromPicker,
        initialDate = fromDate,
        onDateSelected = { onFromDateChange(it); showFromPicker = false },
        onDismiss = { showFromPicker = false }
    )

    showDatePicker(
        show = showToPicker,
        initialDate = toDate,
        onDateSelected = { onToDateChange(it); showToPicker = false },
        onDismiss = { showToPicker = false }
    )

    fun load() {
        scope.launch {
            isLoading = true
            try {
                val raw = api.getRegistros(
                    user.userId,
                    from = fromDate.toString(),
                    to = toDate.toString()
                )
                // Filtrado local para respetar el día calendario del usuario (System TimeZone)
                registros = raw.filter { reg ->
                    try {
                        val instant = Instant.parse(reg.fechaHora)
                        val local = instant.toLocalDateTime(TimeZone.currentSystemDefault())
                        local.date in fromDate..toDate
                    } catch(e: Exception) { true }
                }
            } catch (e: Exception) {}
            finally { isLoading = false }
        }
    }

    LaunchedEffect(fromDate, toDate) {
        load()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Panel de Filtros
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            elevation = 2.dp,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(currentStrings.dateFrom, fontSize = 12.sp, color = Color.Gray)
                        OutlinedButton(
                            onClick = { showFromPicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("${fromDate.dayOfMonth.toString().padStart(2, '0')}/${fromDate.monthNumber.toString().padStart(2, '0')}/${fromDate.year}")
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(currentStrings.dateTo, fontSize = 12.sp, color = Color.Gray)
                        OutlinedButton(
                            onClick = { showToPicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("${toDate.dayOfMonth.toString().padStart(2, '0')}/${toDate.monthNumber.toString().padStart(2, '0')}/${toDate.year}")
                        }
                    }
                }
            }
        }

        Text(
            currentStrings.lastRecords,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (registros.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay registros", color = Color.Gray, fontStyle = FontStyle.Italic)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(registros.sortedByDescending { it.fechaHora }) { item ->
                    RecordCard(item, onEdit = onEditRecord)
                }
            }
        }
    }
}

@Composable
fun RecordCard(item: RegistroResponse, onEdit: (RegistroResponse) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = 1.dp,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val badgeColor = if (item.tipo == "entrada") Color(0xFFD1FAE5) else Color(0xFFFEE2E2)
                    val textColor = if (item.tipo == "entrada") Color(0xFF047857) else Color(0xFFB91C1C)
                    
                    Surface(
                        color = badgeColor,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            item.tipo.uppercase(),
                            color = textColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    
                    if (!item.motivoTexto.isNullOrBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            item.motivoTexto!!,
                            fontSize = 12.sp,
                            color = Color(0xFF0D9488),
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                
                Spacer(Modifier.height(4.dp))
                
                // Formatear fecha
                val displayDate = try {
                    val instant = Instant.parse(item.fechaHora)
                    val local = instant.toLocalDateTime(TimeZone.currentSystemDefault())
                    "${local.dayOfMonth.toString().padStart(2, '0')}/${local.monthNumber.toString().padStart(2, '0')}/${local.year} ${local.hour.toString().padStart(2, '0')}:${local.minute.toString().padStart(2, '0')}:${local.second.toString().padStart(2, '0')}"
                } catch (e: Exception) { item.fechaHora }
                
                Text(
                    displayDate,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF374151)
                )
            }

            if (!item.isNotUpdated) {
                IconButton(
                    onClick = { onEdit(item) },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFFFACC15), CircleShape)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            } else {
                Surface(
                    color = Color(0xFFDCFCE7),
                    shape = CircleShape,
                    modifier = Modifier.size(40.dp).border(1.dp, Color(0xFF86EFAC), CircleShape)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Check, contentDescription = "Verified", tint = Color(0xFF16A34A), modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    }
}
