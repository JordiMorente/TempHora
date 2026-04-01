package com.touware.temphora

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.*
import com.touware.temphora.model.*
import com.touware.temphora.api.TempHoraApi
import kotlinx.coroutines.launch

@Composable
fun CalendarView(user: AuthResponse, api: TempHoraApi) {
    val currentStrings = strings()
    val scope = rememberCoroutineScope()
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    var currentYear by remember { mutableStateOf(today.year) }
    var isLoading by remember { mutableStateOf(false) }
    
    // Almacenamiento local para los días marcados (desde la API)
    val marcados = remember { mutableStateMapOf<String, Set<Int>>() }

    // Función para recargar todo
    val refreshData: () -> Unit = {
        scope.launch {
            isLoading = true
            try {
                val laborDays = api.getLaborDays(user.empresaId.toInt(), currentYear, user.token)
                val vacations = api.getVacations(user.userId, currentYear, user.token)
                val pending = api.getMyRequests(user.userId, user.token)

                marcados.clear()
                
                laborDays.forEach { day ->
                    val date = LocalDate.parse(day.date.split("T")[0])
                    val key = "${date.year}-${date.monthNumber - 1}-${day.type.lowercase()}"
                    val currentSet = marcados[key]?.toMutableSet() ?: mutableSetOf()
                    currentSet.add(date.dayOfMonth)
                    marcados[key] = currentSet
                }

                vacations.forEach { day ->
                    val date = LocalDate.parse(day.date.split("T")[0])
                    val key = "${date.year}-${date.monthNumber - 1}-vacaciones"
                    val currentSet = marcados[key]?.toMutableSet() ?: mutableSetOf()
                    currentSet.add(date.dayOfMonth)
                    marcados[key] = currentSet
                }

                pending.forEach { req ->
                    val date = LocalDate.parse(req.date.split("T")[0])
                    val key = "${date.year}-${date.monthNumber - 1}-pending"
                    val currentSet = marcados[key]?.toMutableSet() ?: mutableSetOf()
                    currentSet.add(date.dayOfMonth)
                    marcados[key] = currentSet
                }
            } catch (e: Exception) {
                // Error
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(currentYear) {
        refreshData()
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF3F4F6)).padding(16.dp)) {
        // ... (Header and Progress)
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            elevation = 2.dp,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                 Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Calendario $currentYear",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2563EB)
                    )
                    Row {
                        IconButton(onClick = { currentYear-- }) {
                            Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Prev")
                        }
                        IconButton(onClick = { currentYear++ }) {
                            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next")
                        }
                    }
                }
                
                if (isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(2.dp).padding(top = 4.dp))
                }
                
                val annualGoalHours = remember(currentYear, user, marcados.keys.size) {
                    var total = 0.0
                    for (m in 1..12) {
                        val days = getDaysInMonth(currentYear, m)
                        for (d in 1..days) {
                            val date = LocalDate(currentYear, m, d)
                            val dStr = date.toString()
                            
                            // 1. Excepciones
                            val exc = user.jornadaExcepciones?.find { it.fecha.split("T")[0] == dStr }
                            if (exc != null) {
                                total += exc.horas
                                continue
                            }
                            
                            // 2. Vacaciones (Aprobadas)
                             val isVacation = marcados["$currentYear-${m-1}-vacaciones"]?.contains(d) ?: false
                             if (isVacation) continue

                            // 3. Festivos
                            val isFestivo = marcados["$currentYear-${m-1}-festivo"]?.contains(d) ?: false
                            // Si es domingo por defecto (sin marca manual de laborable)
                            val isSunday = date.dayOfWeek == DayOfWeek.SUNDAY
                            if (isFestivo || (isSunday && marcados["$currentYear-${m-1}-laborable"]?.contains(d) != true)) continue
                            
                            // 4. Jornada estándar
                            val det = user.jornadaDetalles?.find { it.mes == m }
                            val h = if (det != null) {
                                when (date.dayOfWeek.isoDayNumber) {
                                    1 -> det.lunesHoras; 2 -> det.martesHoras; 3 -> det.miercolesHoras; 4 -> det.juevesHoras; 5 -> det.viernesHoras; 6 -> det.sabadoHoras; 7 -> det.domingoHoras; else -> 0.0
                                }
                            } else {
                                when (date.dayOfWeek.isoDayNumber) {
                                    1 -> user.lunesHoras; 2 -> user.martesHoras; 3 -> user.miercolesHoras; 4 -> user.juevesHoras; 5 -> user.viernesHoras; 6 -> user.sabadoHoras; 7 -> user.domingoHoras; else -> 0.0
                                }
                            }
                            total += h
                        }
                    }
                    total
                }

                val totalVacationDays = remember(currentYear, marcados.keys.size) {
                    var count = 0
                    for (m in 0..11) {
                        count += marcados["$currentYear-$m-vacaciones"]?.size ?: 0
                    }
                    count
                }

                if (annualGoalHours > 0 || totalVacationDays > 0) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${currentStrings.lblAnnualTotalHours}: ${annualGoalHours.toInt()}h",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D4ED8)
                        )
                        if (totalVacationDays > 0) {
                            Spacer(Modifier.width(8.dp))
                            Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFDCFCE7)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                Text("$totalVacationDays ${currentStrings.days}", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFF166534))
                            }
                        }
                    }
                }
            }
        }
        
        val diasSemana = listOf("L", "M", "X", "J", "V", "S", "D")

        // Leyenda
        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(Color(0xFFF87171), currentStrings.lblHoliday)
                LegendItem(Color(0xFF38BDF8), currentStrings.lblWorkdayExt)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(Color(0xFF4ADE80), currentStrings.lblApproved)
                LegendItem(Color(0xFFFBBF24), currentStrings.lblRequested)
            }
        }

        // Listado de Meses
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            for (mesIndex in 0 until 12) {
                MonthCard(
                    year = currentYear,
                    monthIndex = mesIndex,
                    monthName = currentStrings.months[mesIndex],
                    diasSemana = diasSemana,
                    marcados = marcados,
                    onDayClick = { day ->
                        val dateStr = "${currentYear}-${(mesIndex + 1).toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
                        scope.launch {
                            try {
                                isLoading = true
                                api.requestVacation(user.userId, dateStr, user.token)
                                refreshData()
                            } catch (e: Exception) {
                                // Error
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                )
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Spacer(Modifier.width(2.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
    }
}

@Composable
fun MonthCard(
    year: Int,
    monthIndex: Int,
    monthName: String,
    diasSemana: List<String>,
    marcados: Map<String, Set<Int>>,
    onDayClick: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = 1.dp,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFF3F4F6))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                monthName,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF374151),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            Row(modifier = Modifier.fillMaxWidth()) {
                diasSemana.forEach { dia ->
                    Text(
                        dia,
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.LightGray
                    )
                }
            }
            
            Spacer(Modifier.height(4.dp))

            val firstDayOfMonth = LocalDate(year, monthIndex + 1, 1)
            val daysInMonth = getDaysInMonth(year, monthIndex + 1)
            val firstDayOfWeek = firstDayOfMonth.dayOfWeek.isoDayNumber
            val paddingDays = firstDayOfWeek - 1

            val totalCells = paddingDays + daysInMonth
            val rows = (totalCells + 6) / 7

            for (row in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val day = cellIndex - paddingDays + 1
                        
                        Box(modifier = Modifier.weight(1f).aspectRatio(1f).padding(2.dp)) {
                            if (day in 1..daysInMonth) {
                                val keyPrefix = "$year-$monthIndex"
                                val isFestivo = marcados["$keyPrefix-festivo"]?.contains(day) ?: false
                                val isLaborable = marcados["$keyPrefix-laborable"]?.contains(day) ?: false
                                val isVacaciones = marcados["$keyPrefix-vacaciones"]?.contains(day) ?: false
                                val isPending = marcados["$keyPrefix-pending"]?.contains(day) ?: false

                                DayCell(
                                    day = day,
                                    year = year,
                                    month = monthIndex + 1,
                                    isFestivoManual = isFestivo,
                                    isLaborableManual = isLaborable,
                                    isVacacionesManual = isVacaciones,
                                    isPendingManual = isPending,
                                    onClick = { onDayClick(day) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DayCell(
    day: Int, 
    year: Int, 
    month: Int,
    isFestivoManual: Boolean,
    isLaborableManual: Boolean,
    isVacacionesManual: Boolean,
    isPendingManual: Boolean,
    onClick: () -> Unit
) {
    val date = LocalDate(year, month, day)
    val dayOfWeek = date.dayOfWeek
    
    val isSunday = dayOfWeek == DayOfWeek.SUNDAY
    val isWorkDay = dayOfWeek.isoDayNumber in 1..5
    
    val bgColor = when {
        isVacacionesManual -> Color(0xFF4ADE80)
        isPendingManual -> Color(0xFFFBB224) 
        isFestivoManual -> Color(0xFFF87171)
        isLaborableManual -> Color(0xFF38BDF8)
        isSunday -> Color(0xFFFEE2E2).copy(alpha = 0.5f)
        isWorkDay -> Color(0xFFE0F2FE).copy(alpha = 0.5f)
        else -> Color.White
    }
    
    val textColor = when {
        isFestivoManual || isLaborableManual || isVacacionesManual || isPendingManual -> Color.White
        isSunday -> Color(0xFFDC2626)
        isWorkDay -> Color(0xFF0284C7)
        else -> Color(0xFF4B5563)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .clickable { onClick() }
            .border(0.5.dp, if (isFestivoManual||isLaborableManual||isVacacionesManual||isPendingManual) bgColor else Color(0xFFE5E7EB), RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "$day",
            fontSize = 11.sp,
            fontWeight = if (isFestivoManual||isLaborableManual||isVacacionesManual||isPendingManual) FontWeight.Bold else FontWeight.Medium,
            color = textColor
        )
    }
}

fun getDaysInMonth(year: Int, month: Int): Int {
    return when (month) {
        2 -> if (isLeapYear(year)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
}

fun isLeapYear(year: Int): Boolean {
    return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
}
