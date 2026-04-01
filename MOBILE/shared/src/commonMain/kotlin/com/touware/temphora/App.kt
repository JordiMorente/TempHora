package com.touware.temphora

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.touware.temphora.api.TempHoraApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Logout
import com.touware.temphora.model.*
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import androidx.compose.ui.graphics.vector.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check

@Composable
fun App() {
    val scope = rememberCoroutineScope()
    var currentUser by remember { mutableStateOf<AuthResponse?>(null) }
    val api = remember { 
        TempHoraApi(
            baseUrl = Config.API_BASE_URL,
            onUnauthorized = { currentUser = null }
        ) 
    }
    var registros by remember { mutableStateOf<List<RegistroResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    MaterialTheme(
        colors = lightColors(
            primary = Color(0xFF3B5998), // Facebook Blue
            primaryVariant = Color(0xFF2D4373),
            secondary = Color(0xFF42B72A)  // Facebook Green
        )
    ) {
         CompositionLocalProvider(LocalStrings provides getStringsForLanguage(currentUser?.language ?: systemLanguage)) {
            Surface(modifier = Modifier.fillMaxSize()) {
                if (currentUser == null) {
                    LoginScreen(onLoginSuccess = { user: AuthResponse ->
                        currentUser = user
                        scope.launch {
                            isLoading = true
                            try {
                                registros = api.getRegistros(user.userId)
                            } finally {
                                isLoading = false
                            }
                        }
                    }, api = api)
                } else {
                    PlatformBackHandler(onBack = { currentUser = null })
                    HomeScreen(
                        user = currentUser!!,
                        api = api,
                        onLogout = { currentUser = null }
                    )
                }
            }
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: (AuthResponse) -> Unit, api: TempHoraApi) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var loginMode by remember { mutableStateOf("user") } // "user" o "pin"
    var error by remember { mutableStateOf("") }
    var isLoggingIn by remember { mutableStateOf(false) }
    
    // Estados para Tablet
    var users by remember { mutableStateOf<List<UserPublicResponse>>(emptyList()) }
    var selectedUser by remember { mutableStateOf<UserPublicResponse?>(null) }
    var isUserMenuExpanded by remember { mutableStateOf(false) }
    var isLoadingUsers by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val storage = remember { createSecureStorage() }

    val currentStrings = strings()

    LaunchedEffect(Unit) {
        val savedEmail = storage.get("SavedEmail") ?: ""
        email = savedEmail
        
        if (isTablet) {
            loginMode = "pin" // En tablet forzamos modo PIN
        } else {
            storage.get("LastLoginMode")?.let { loginMode = it }
        }
        
        if (isTablet && savedEmail.isNotEmpty()) {
            isLoadingUsers = true
            try {
                users = api.getPublicUserList(savedEmail)
                selectedUser = users.find { it.email == savedEmail }
            } catch (e: Exception) {} finally {
                isLoadingUsers = false
            }
        }
    }

    val gradientBackground = Brush.verticalGradient(
        colors = listOf(Color(0xFF3B5998), Color(0xFF8B9DC3))
    )

    Box(
        modifier = Modifier.fillMaxSize().background(gradientBackground),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(if (isTablet) 0.6f else 0.85f).wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            elevation = 16.dp
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PlatformLogoImage(modifier = Modifier.size(if (isTablet) 140.dp else 100.dp))
                Spacer(Modifier.height(16.dp))
                Text(currentStrings.appName, fontSize = if (isTablet) 36.sp else 28.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF3B5998))
                Text(currentStrings.controlHorario, fontSize = if (isTablet) 18.sp else 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(32.dp))

                if (!isTablet) {
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.Center) {
                        TextButton(onClick = { loginMode = "user" }, colors = ButtonDefaults.textButtonColors(contentColor = if (loginMode == "user") Color(0xFF3B5998) else Color.Gray)) {
                            Text(currentStrings.loginWithUser, fontWeight = if (loginMode == "user") FontWeight.Bold else FontWeight.Normal)
                        }
                        TextButton(onClick = { loginMode = "pin" }, colors = ButtonDefaults.textButtonColors(contentColor = if (loginMode == "pin") Color(0xFF3B5998) else Color.Gray)) {
                            Text(currentStrings.loginWithPin, fontWeight = if (loginMode == "pin") FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(currentStrings.emailPlaceholder) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
                } else {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { isUserMenuExpanded = true }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color(0xFFD1D5DB))) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(text = if (selectedUser != null) selectedUser!!.username else "Selecciona tu nombre...", color = if (selectedUser != null) Color.Black else Color.Gray)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                            }
                        }
                        DropdownMenu(expanded = isUserMenuExpanded, onDismissRequest = { isUserMenuExpanded = false }, modifier = Modifier.fillMaxWidth(0.5f)) {
                            users.forEach { user -> DropdownMenuItem(onClick = { selectedUser = user; email = user.email; isUserMenuExpanded = false }) { Text(user.username) } }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                if (loginMode == "user" && !isTablet) {
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text(currentStrings.passwordPlaceholder) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), visualTransformation = PasswordVisualTransformation(), singleLine = true)
                } else {
                    OutlinedTextField(value = pin, onValueChange = { pin = it }, label = { Text(currentStrings.pinPlaceholder) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), visualTransformation = PasswordVisualTransformation(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }

                if (error.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp)); Text(error, color = Color(0xFFDC2626), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = {
                        if (email.isEmpty()) { error = currentStrings.fieldsRequired; return@Button }
                        scope.launch {
                            isLoggingIn = true; error = ""
                            try {
                                val publicIp = api.getPublicIp(); val coords = getCurrentCoordinates()
                                val result = if (loginMode == "pin") api.login(email = email, pin = pin, latitud = coords?.first ?: "0.0", longitud = coords?.second ?: "0.0", ipPublica = publicIp)
                                else api.login(email = email, password = password, latitud = coords?.first ?: "0.0", longitud = coords?.second ?: "0.0", ipPublica = publicIp)
                                storage.save("SavedEmail", email); storage.save("LastLoginMode", loginMode); onLoginSuccess(result)
                            } catch (e: Exception) { error = currentStrings.loginError } finally { isLoggingIn = false }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(27.dp), colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF3B5998), contentColor = Color.White), enabled = !isLoggingIn
                ) {
                    if (isLoggingIn) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    else Text(currentStrings.enterButton, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }

                val secureStorage = remember { createSecureStorage() }
                val biometricAuthenticator = rememberBiometricAuthenticator(
                    onSuccess = {
                        val savedToken = secureStorage.get("biometric_token"); val savedEmail = secureStorage.get("user_email")
                        if (savedToken != null && savedEmail != null) {
                            scope.launch {
                                isLoggingIn = true
                                try {
                                    val publicIp = api.getPublicIp(); val coords = getCurrentCoordinates()
                                    val res = api.biometricLogin(savedEmail, savedToken, latitud = coords?.first ?: "0.0", longitud = coords?.second ?: "0.0", ipPublica = publicIp)
                                    onLoginSuccess(res)
                                } catch (e: Exception) { error = currentStrings.loginError } finally { isLoggingIn = false }
                            }
                        }
                    },
                    onError = { error = it }
                )

                if (biometricAuthenticator.isAvailable()) {
                    Spacer(Modifier.height(16.dp))
                    IconButton(onClick = { biometricAuthenticator.authenticate(currentStrings.faceIdTitle, currentStrings.faceIdPrompt) }) {
                        PlatformFaceIdImage(modifier = Modifier.size(80.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(user: AuthResponse, api: TempHoraApi, onLogout: () -> Unit) {
    val scope = rememberCoroutineScope()
    var currentView by remember { mutableStateOf("home") }
    val nowLocal = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) }
    val today = remember { nowLocal.date }
    var fromDate by remember { mutableStateOf(today) }
    var toDate by remember { mutableStateOf(today) }
    var registros by remember { mutableStateOf<List<RegistroResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var summaryYear by remember { mutableStateOf(today.year) }
    var annualSummary by remember { mutableStateOf<AnnualSummaryResponse?>(null) }
    var showFromPicker by remember { mutableStateOf(false) }
    var showToPicker by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<RegistroResponse?>(null) }
    var editDate by remember { mutableStateOf(today) }
    var editHour by remember { mutableStateOf("00") }; var editMinute by remember { mutableStateOf("00") }; var editSecond by remember { mutableStateOf("00") }
    var editMotivoId by remember { mutableStateOf<Int?>(null) }; var editIsNotUpdated by remember { mutableStateOf(false) }; var editTipo by remember { mutableStateOf("") }
    var isEditMotivoMenuExpanded by remember { mutableStateOf(false) }; var isEditTipoMenuExpanded by remember { mutableStateOf(false) }
    var motivos by remember { mutableStateOf<List<Motivo>>(emptyList()) }
    var selectedMotivo by remember { mutableStateOf<Motivo?>(null) }
    var isMotivoMenuExpanded by remember { mutableStateOf(false) }
    val currentStrings = strings(); val scaffoldState = rememberScaffoldState()

    showDatePicker(show = showFromPicker, initialDate = fromDate, onDateSelected = { fromDate = it; showFromPicker = false }, onDismiss = { showFromPicker = false })
    showDatePicker(show = showToPicker, initialDate = toDate, onDateSelected = { toDate = it; showToPicker = false }, onDismiss = { showToPicker = false })

    fun loadRegistros() {
        scope.launch {
            isLoading = true
            try {
                val raw = api.getRegistros(user.userId, from = fromDate.toString(), to = toDate.toString(), lang = systemLanguage)
                // Filtrado local para ajustar el rango UTC del API a los días naturales locales
                registros = raw.filter { reg ->
                    try {
                        val instant = Instant.parse(reg.fechaHora)
                        val local = instant.toLocalDateTime(TimeZone.currentSystemDefault())
                        local.date in fromDate..toDate
                    } catch(e: Exception) { true }
                }
                val ultimo = registros.filter { it.usuarioId == user.userId }.maxByOrNull { it.fechaHora }
                selectedMotivo = if (ultimo == null || ultimo.tipo == "salida") motivos.find { it.codigo == "INICIO" } else motivos.find { it.codigo == "FINAL" }
            } catch (e: Exception) {} finally { isLoading = false }
        }
    }

    LaunchedEffect(fromDate, toDate) { loadRegistros() }
    LaunchedEffect(Unit) { try { motivos = api.getMotivos(systemLanguage) } catch (e: Exception) {} }
    LaunchedEffect(summaryYear) { 
        try { annualSummary = api.getAnnualSummary(user.userId, summaryYear) } catch (e: Exception) {}
    }

    fun openEditDialog(reg: RegistroResponse) {
        editingRecord = reg
        val dt = try { Instant.parse(reg.fechaHora).toLocalDateTime(TimeZone.currentSystemDefault()) } catch (e: Exception) { nowLocal }
        editDate = dt.date; editHour = dt.hour.toString().padStart(2, '0'); editMinute = dt.minute.toString().padStart(2, '0'); editSecond = dt.second.toString().padStart(2, '0')
        editMotivoId = reg.motivoId; editIsNotUpdated = reg.isNotUpdated; editTipo = reg.tipo; showEditDialog = true
    }

    Scaffold(
        scaffoldState = scaffoldState,
        topBar = {
            TopAppBar(
                backgroundColor = Color(0xFF3B5998), contentColor = Color.White, modifier = Modifier.height(72.dp),
                navigationIcon = { IconButton(onClick = { if (currentView == "home") scope.launch { scaffoldState.drawerState.open() } else currentView = "home" }, modifier = Modifier.padding(top = 22.dp)) { Icon(if (currentView == "home") Icons.Default.Menu else Icons.Default.ArrowBack, contentDescription = null) } },
                title = { Column(modifier = Modifier.fillMaxWidth().padding(top = 22.dp)) { Text(user.empresaName.uppercase(), fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f)); Text(user.username, fontSize = 16.sp, fontWeight = FontWeight.Bold) } },
                actions = { if (currentView == "home") IconButton(onClick = onLogout, modifier = Modifier.padding(top = 22.dp)) { Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(28.dp)) } }
            )
        },
        drawerContent = {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text(currentStrings.appName, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color(0xFF3B5998), modifier = Modifier.padding(bottom = 24.dp))
                Divider()
                TextButton(onClick = { currentView = "records"; scope.launch { scaffoldState.drawerState.close() } }) { Row { Icon(Icons.Default.List, null, tint = Color(0xFF3B5998)); Spacer(Modifier.width(16.dp)); Text(currentStrings.lastRecords, color = Color.Black) } }
                TextButton(onClick = { currentView = "calendar"; scope.launch { scaffoldState.drawerState.close() } }) { Row { Icon(Icons.Default.DateRange, null, tint = Color(0xFF3B5998)); Spacer(Modifier.width(16.dp)); Text(currentStrings.calendar, color = Color.Black) } }
                Divider(); TextButton(onClick = { onLogout() }) { Row { Icon(Icons.Default.Logout, null, tint = Color.Red); Spacer(Modifier.width(16.dp)); Text(currentStrings.logout, color = Color.Red) } }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 16.dp, vertical = 8.dp)) {
            if (currentView == "records") RecordsView(user, api, fromDate, toDate, { fromDate = it }, { toDate = it }, { openEditDialog(it) })
            else if (currentView == "calendar") CalendarView(user, api)
            else {
                var totalSeconds by remember(registros) { mutableStateOf(0L) }
                var currentTime by remember { mutableStateOf(Clock.System.now()) }
                val plannedSecondsInRange = remember(fromDate, toDate, user) {
                    var total = 0.0; var curr = fromDate
                    while (curr <= toDate) {
                        val currStr = curr.toString() // YYYY-MM-DD
                        val exception = user.jornadaExcepciones?.find { it.fecha.startsWith(currStr) }
                        
                        val h = if (exception != null) {
                           exception.horas
                        } else {
                           val mDet = user.jornadaDetalles?.find { it.mes == curr.monthNumber }
                           if (mDet != null) when(curr.dayOfWeek.isoDayNumber) { 1->mDet.lunesHoras; 2->mDet.martesHoras; 3->mDet.miercolesHoras; 4->mDet.juevesHoras; 5->mDet.viernesHoras; 6->mDet.sabadoHoras; 7->mDet.domingoHoras; else->0.0 }
                           else when(curr.dayOfWeek.isoDayNumber) { 1->user.lunesHoras; 2->user.martesHoras; 3->user.miercolesHoras; 4->user.juevesHoras; 5->user.viernesHoras; 6->user.sabadoHoras; 7->user.domingoHoras; else->0.0 }
                        }
                        total += h * 3600.0; curr = curr.plus(DatePeriod(days = 1))
                    }
                    total.toLong()
                }
                LaunchedEffect(registros) {
                    while(true) {
                        val now = Clock.System.now(); currentTime = now
                        var total = 0L; val sorted = registros.sortedBy { it.fechaHora }; var start: Instant? = null
                        for (r in sorted) { if (r.tipo == "entrada") start = try { Instant.parse(r.fechaHora) } catch(e:Exception) { null } else if (r.tipo == "salida" && start != null) { total += (Instant.parse(r.fechaHora).epochSeconds - start.epochSeconds); start = null } }
                        if (start != null) total += (now.epochSeconds - start.epochSeconds)
                        totalSeconds = total; kotlinx.coroutines.delay(1000)
                    }
                }

                Spacer(Modifier.height(8.dp))
                // 1. Resumen Anual (Diseño Igual a Homelogged.vue)
                Row(
                   modifier = Modifier
                       .fillMaxWidth()
                       .padding(bottom = 12.dp)
                       .background(Color(0xFFF9FAFB), RoundedCornerShape(12.dp))
                       .border(1.dp, Color(0xFFF3F4F6), RoundedCornerShape(12.dp))
                       .padding(horizontal = 12.dp, vertical = 6.dp),
                   verticalAlignment = Alignment.CenterVertically,
                   horizontalArrangement = Arrangement.SpaceBetween
                ) {
                   Row(verticalAlignment = Alignment.CenterVertically) {
                       // Selector de Año
                       Row(
                           modifier = Modifier
                               .background(Color.White, RoundedCornerShape(8.dp))
                               .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
                               .padding(horizontal = 4.dp),
                           verticalAlignment = Alignment.CenterVertically
                       ) {
                           IconButton(onClick = { summaryYear-- }, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.KeyboardArrowLeft, null, tint = Color(0xFF3B5998)) }
                           Text("$summaryYear", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9CA3AF))
                           IconButton(onClick = { summaryYear++ }, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.KeyboardArrowRight, null, tint = Color(0xFF3B5998)) }
                       }
                       
                       Spacer(Modifier.width(12.dp))
                       
                       // Horas y Barra
                       Column {
                           Row(verticalAlignment = Alignment.CenterVertically) {
                               Text("${annualSummary?.totalHoursRealized ?: 0.0}h", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF0D9488))
                               Text(" / ${annualSummary?.totalHoursGoal ?: 0.0}h", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold, fontStyle = FontStyle.Italic)
                           }
                           
                           val annualGoal = annualSummary?.totalHoursGoal ?: 0.0
                           val annualReal = annualSummary?.totalHoursRealized ?: 0.0
                           val annualProg = if (annualGoal > 0) (annualReal / annualGoal).toFloat().coerceIn(0f, 1f) else 0f
                           
                           Box(modifier = Modifier.width(100.dp).height(6.dp).background(Color(0xFFE5E7EB), RoundedCornerShape(3.dp))) {
                               Box(modifier = Modifier.fillMaxWidth(annualProg).fillMaxHeight().background(Color(0xFF0D9488), RoundedCornerShape(3.dp)))
                           }
                       }
                   }
                   
                   // Badge de %
                   annualSummary?.let { summary ->
                       if (summary.totalHoursGoal > 0) {
                           val porcentaje = ((summary.totalHoursRealized / summary.totalHoursGoal) * 100).toInt()
                           Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFCCFBF1)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                               Text("$porcentaje %", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFF115E59))
                           }
                       }
                   }
                }

                // 2. Desde/Hasta
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), elevation = 2.dp, shape = RoundedCornerShape(16.dp)) {
                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(modifier = Modifier.weight(1f)) { 
                            Text(currentStrings.dateFrom, fontSize = 12.sp, color = Color.Gray)
                            OutlinedButton(onClick = { showFromPicker = true }, shape = RoundedCornerShape(12.dp)) { 
                                Text("${fromDate.dayOfMonth.toString().padStart(2, '0')}/${fromDate.monthNumber.toString().padStart(2, '0')}/${fromDate.year}", fontSize = 12.sp) 
                            } 
                        }
                        Column(modifier = Modifier.weight(1f)) { 
                            Text(currentStrings.dateTo, fontSize = 12.sp, color = Color.Gray)
                            OutlinedButton(onClick = { showToPicker = true }, shape = RoundedCornerShape(12.dp)) { 
                                Text("${toDate.dayOfMonth.toString().padStart(2, '0')}/${toDate.monthNumber.toString().padStart(2, '0')}/${toDate.year}", fontSize = 12.sp) 
                            } 
                        }
                    }
                }
                // 3. Widgets de Horas
                val goal = plannedSecondsInRange; val extra = maxOf(0L, totalSeconds - goal); val capped = if (extra > 0) goal else totalSeconds
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SummaryWidget(currentStrings.plannedHours, formatDoubleToHMS(goal/3600.0), Color(0xFF3B5998), Modifier.weight(1f))
                    SummaryWidget(currentStrings.actualHours, formatDoubleToHMS(capped/3600.0), Color(0xFF0D9488), Modifier.weight(1f))
                    if (extra > 0) SummaryWidget(currentStrings.extraHours, formatDoubleToHMS(extra/3600.0), Color(0xFFEA580C), Modifier.weight(1f))
                }
                if (goal > 0) {
                    val prog = (totalSeconds.toFloat()/goal.toFloat()).coerceIn(0f, 1f)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                        Box(modifier = Modifier.weight(1f).height(6.dp).background(Color(0xFFE5E7EB), RoundedCornerShape(3.dp))) { Box(modifier = Modifier.fillMaxWidth(prog).fillMaxHeight().background(Color(0xFF0D9488), RoundedCornerShape(3.dp))) }
                        Spacer(Modifier.width(8.dp)); Text("${(prog*100).toInt()}%", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFF0D9488))
                    }
                }
                // 4. Reloj
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), elevation = 4.dp, shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        val dt = currentTime.toLocalDateTime(TimeZone.currentSystemDefault())
                        Text("${dt.hour.toString().padStart(2,'0')}:${dt.minute.toString().padStart(2,'0')}:${dt.second.toString().padStart(2,'0')}", fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF3B5998))
                        Text("${dt.dayOfMonth.toString().padStart(2, '0')} ${currentStrings.months[dt.monthNumber-1]} ${dt.year}", fontSize = 16.sp, color = Color.Gray)
                    }
                }
                // 5. Botones y Motivo
                val lastT = registros.maxByOrNull { it.fechaHora }?.tipo
                val biometricAuth = rememberBiometricAuthenticator(onSuccess = {}, onError = {})
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { if (biometricAuth.isAvailable()) biometricAuth.authenticate(currentStrings.identityVerification, currentStrings.confirmFaceEntry); scope.launch { try { api.postRegistro(RegistroRequest(user.empresaId.toInt(), user.userId, "entrada", Clock.System.now().toString(), "0.0", "0.0", selectedMotivo?.id)); loadRegistros() } catch(e:Exception) {} } }, modifier = Modifier.weight(1f).height(74.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF10B981)), enabled = lastT != "entrada") { Text(currentStrings.entry, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp) }
                    Button(onClick = { if (biometricAuth.isAvailable()) biometricAuth.authenticate(currentStrings.identityVerification, currentStrings.confirmFaceExit); scope.launch { try { api.postRegistro(RegistroRequest(user.empresaId.toInt(), user.userId, "salida", Clock.System.now().toString(), "0.0", "0.0", selectedMotivo?.id)); loadRegistros() } catch(e:Exception) {} } }, modifier = Modifier.weight(1f).height(74.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFEF4444)), enabled = lastT == "entrada") { Text(currentStrings.exit, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp) }
                }
                Spacer(Modifier.height(12.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { isMotivoMenuExpanded = true }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp)) {
                        Text(selectedMotivo?.texto ?: currentStrings.selectReason, color = if (selectedMotivo != null) Color.Black else Color.Gray)
                        Spacer(Modifier.weight(1f)); Icon(Icons.Default.ArrowDropDown, null, tint = Color.Gray)
                    }
                    DropdownMenu(expanded = isMotivoMenuExpanded, onDismissRequest = { isMotivoMenuExpanded = false }, modifier = Modifier.fillMaxWidth(0.9f)) { motivos.forEach { mot -> DropdownMenuItem(onClick = { selectedMotivo = mot; isMotivoMenuExpanded = false }) { Text(mot.texto) } } }
                }
                Spacer(Modifier.height(16.dp)); Spacer(Modifier.weight(1f))
            }
        }

        if (showEditDialog && editingRecord != null) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                buttons = { Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.End) { 
                    TextButton(onClick = { showEditDialog = false }) { Text(currentStrings.cancel) }
                    Button(onClick = { val instant = LocalDateTime(editDate.year, editDate.monthNumber, editDate.dayOfMonth, editHour.toInt(), editMinute.toInt(), editSecond.toInt()).toInstant(TimeZone.currentSystemDefault()); scope.launch { api.putRegistro(editingRecord!!.id, ActualizarRegistroRequest(instant.toString(), editingRecord!!.latitud, editingRecord!!.longitud, editMotivoId, editIsNotUpdated, editTipo)); loadRegistros(); showEditDialog = false } }) { Text(currentStrings.save) }
                } },
                title = { Text(currentStrings.editRecord, fontWeight = FontWeight.Bold) },
                text = { Column {
                    Text(currentStrings.dateFrom, fontSize = 12.sp, color = Color.Gray); var showEDP by remember { mutableStateOf(false) }; showDatePicker(showEDP, editDate, { editDate=it; showEDP=false }, { showEDP=false }); OutlinedButton(onClick = { showEDP=true }, modifier = Modifier.fillMaxWidth()) { Text("${editDate.dayOfMonth.toString().padStart(2, '0')}/${editDate.monthNumber.toString().padStart(2, '0')}/${editDate.year}") }
                    Spacer(Modifier.height(16.dp)); Text(currentStrings.timeLabel, fontSize = 12.sp, color = Color.Gray); var showETP by remember { mutableStateOf(false) }; showTimePicker(showETP, editHour.toInt(), editMinute.toInt(), { h,m -> editHour=h.toString().padStart(2,'0'); editMinute=m.toString().padStart(2,'0'); showETP=false }, { showETP=false }); OutlinedButton(onClick = { showETP=true }, modifier = Modifier.fillMaxWidth()) { Text("$editHour:$editMinute:$editSecond") }
                    Spacer(Modifier.height(16.dp)); Text(currentStrings.reasonLabel, fontSize = 12.sp, color = Color.Gray); Box(modifier = Modifier.fillMaxWidth()) { var isEMME by remember { mutableStateOf(false) }; OutlinedButton(onClick = { isEMME=true }, modifier = Modifier.fillMaxWidth()) { Text(motivos.find { it.id == editMotivoId }?.texto ?: currentStrings.selectReason); Spacer(Modifier.weight(1f)); Icon(Icons.Default.ArrowDropDown, null) }; DropdownMenu(isEMME, { isEMME=false }) { motivos.forEach { m -> DropdownMenuItem(onClick = { editMotivoId=m.id; isEMME=false }) { Text(m.texto) } } } }
                    Spacer(Modifier.height(16.dp)); Text(currentStrings.type, fontSize = 12.sp, color = Color.Gray); Box(modifier = Modifier.fillMaxWidth()) { var isETME by remember { mutableStateOf(false) }; OutlinedButton(onClick = { isETME=true }, modifier = Modifier.fillMaxWidth()) { Text(if (editTipo=="entrada") currentStrings.entry else currentStrings.exit); Spacer(Modifier.weight(1f)); Icon(Icons.Default.ArrowDropDown, null) }; DropdownMenu(isETME, { isETME=false }) { DropdownMenuItem(onClick = { editTipo="entrada"; isETME=false }) { Text(currentStrings.entry) }; DropdownMenuItem(onClick = { editTipo="salida"; isETME=false }) { Text(currentStrings.exit) } } }
                } }
            )
        }
    }
}

@Composable
fun SummaryWidget(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, elevation = 2.dp, shape = RoundedCornerShape(12.dp), backgroundColor = Color.White) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp)); Text(value, fontSize = 14.sp, fontWeight = FontWeight.Black, color = color)
        }
    }
}

private fun formatDoubleToHMS(hours: Double?): String {
    val totalSeconds = ((hours ?: 0.0) * 3600).toLong()
    val h = totalSeconds / 3600; val m = (totalSeconds % 3600) / 60; val s = totalSeconds % 60
    return "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
}
