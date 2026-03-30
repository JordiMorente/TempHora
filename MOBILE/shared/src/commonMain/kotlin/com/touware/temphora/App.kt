package com.touware.temphora

import androidx.compose.foundation.background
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
                // Si el email guardado coincide con alguno de la lista, lo pre-seleccionamos
                selectedUser = users.find { it.email == savedEmail }
            } catch (e: Exception) {
                // error = "Error cargando usuarios"
            } finally {
                isLoadingUsers = false
            }
        }
    }

    // Fondo con degradado moderno estilo "Premium"
    val gradientBackground = Brush.verticalGradient(
        colors = listOf(Color(0xFF3B5998), Color(0xFF8B9DC3))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBackground),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(if (isTablet) 0.6f else 0.85f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            elevation = 16.dp
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PlatformLogoImage(modifier = Modifier.size(if (isTablet) 140.dp else 100.dp))
                
                Spacer(Modifier.height(16.dp))

                Text(
                    currentStrings.appName,
                    fontSize = if (isTablet) 36.sp else 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF3B5998)
                )
                Text(
                    currentStrings.controlHorario,
                    fontSize = if (isTablet) 18.sp else 14.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(Modifier.height(32.dp))

                if (!isTablet) {
                    // Estilo "Facebook" con bordes redondeados y outlines limpios
                    // Selector de modo
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TextButton(
                            onClick = { loginMode = "user" },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = if (loginMode == "user") Color(0xFF3B5998) else Color.Gray
                            )
                        ) {
                            Text(currentStrings.loginWithUser, fontWeight = if (loginMode == "user") FontWeight.Bold else FontWeight.Normal)
                        }
                        TextButton(
                            onClick = { loginMode = "pin" },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = if (loginMode == "pin") Color(0xFF3B5998) else Color.Gray
                            )
                        ) {
                            Text(currentStrings.loginWithPin, fontWeight = if (loginMode == "pin") FontWeight.Bold else FontWeight.Normal)
                        }
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(currentStrings.emailPlaceholder) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = Color(0xFF3B5998),
                            unfocusedBorderColor = Color(0xFFD1D5DB)
                        )
                    )
                } else {
                    // MODO TABLET: Combo de usuarios
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { isUserMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFD1D5DB))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (selectedUser != null) selectedUser!!.username else "Selecciona tu nombre...",
                                    color = if (selectedUser != null) Color.Black else Color.Gray
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                            }
                        }
                        
                        DropdownMenu(
                            expanded = isUserMenuExpanded,
                            onDismissRequest = { isUserMenuExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.5f)
                        ) {
                            users.forEach { user ->
                                DropdownMenuItem(onClick = {
                                    selectedUser = user
                                    email = user.email
                                    isUserMenuExpanded = false
                                }) {
                                    Text(user.username)
                                }
                            }
                            if (users.isEmpty() && !isLoadingUsers) {
                                DropdownMenuItem(onClick = { isUserMenuExpanded = false }) {
                                    Text("No hay usuarios cargados", color = Color.Red)
                                }
                            }
                            if (isLoadingUsers) {
                                DropdownMenuItem(onClick = {}) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                    
                    // Si no hay usuarios, permitir poner un email para "vincular" el tablet
                    if (users.isEmpty() && !isLoadingUsers) {
                        Spacer(Modifier.height(8.dp))
                        Text("Escribe un email de la empresa para cargar la lista:", fontSize = 12.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = email,
                            onValueChange = { 
                                email = it
                                // Intentar cargar usuarios si el email parece válido
                                if (it.contains("@") && it.contains(".")) {
                                     scope.launch {
                                        isLoadingUsers = true
                                        try {
                                            users = api.getPublicUserList(it)
                                        } catch (e: Exception) {}
                                        isLoadingUsers = false
                                     }
                                }
                            },
                            label = { Text(currentStrings.emailPlaceholder) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                if (loginMode == "user" && !isTablet) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(currentStrings.passwordPlaceholder) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = Color(0xFF3B5998),
                            unfocusedBorderColor = Color(0xFFD1D5DB)
                        )
                    )
                } else {
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it },
                        label = { Text(currentStrings.pinPlaceholder) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = Color(0xFF3B5998),
                            unfocusedBorderColor = Color(0xFFD1D5DB)
                        )
                    )
                }

                if (error.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(error, color = Color(0xFFDC2626), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(32.dp))

                // Botón principal redondeado y llamativo
                Button(
                    onClick = {
                        if (email.isEmpty()) {
                            error = currentStrings.fieldsRequired
                            return@Button
                        }
                        if (loginMode == "user" && password.isEmpty()) {
                            error = currentStrings.fieldsRequired
                            return@Button
                        }
                        if (loginMode == "pin" && pin.isEmpty()) {
                            error = currentStrings.fieldsRequired
                            return@Button
                        }
                        scope.launch {
                            isLoggingIn = true
                            error = ""
                            try {
                                val publicIp = api.getPublicIp()
                                val coords = getCurrentCoordinates()
                                val result = if (loginMode == "pin") {
                                    api.login(email = email, pin = pin, latitud = coords?.first ?: "0.0", longitud = coords?.second ?: "0.0", ipPublica = publicIp)
                                } else {
                                    api.login(email = email, password = password, latitud = coords?.first ?: "0.0", longitud = coords?.second ?: "0.0", ipPublica = publicIp)
                                }
                                storage.save("SavedEmail", email)
                                storage.save("LastLoginMode", loginMode)
                                onLoginSuccess(result)
                            } catch (e: Exception) {
                                error = currentStrings.loginError
                            } finally {
                                isLoggingIn = false
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = Color(0xFF3B5998),
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.elevation(defaultElevation = 4.dp),
                    enabled = !isLoggingIn
                ) {
                    if (isLoggingIn) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(currentStrings.enterButton, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    }
                }

                val secureStorage = remember { createSecureStorage() }
                val biometricAuthenticator = rememberBiometricAuthenticator(
                    onSuccess = {
                        val savedToken = secureStorage.get("biometric_token")
                        val savedEmail = secureStorage.get("user_email")
                        if (savedToken != null && savedEmail != null) {
                            scope.launch {
                                isLoggingIn = true
                                try {
                                    val publicIp = api.getPublicIp()
                                    val coords = getCurrentCoordinates()
                                    val res = api.biometricLogin(savedEmail, savedToken, latitud = coords?.first ?: "0.0", longitud = coords?.second ?: "0.0", ipPublica = publicIp)
                                    onLoginSuccess(res)
                                } catch (e: Exception) {
                                    error = currentStrings.loginError
                                } finally {
                                    isLoggingIn = false
                                }
                            }
                        } else if (email.isNotEmpty() && password.isNotEmpty()) {
                            // Si el usuario ya puso contraseña y email, y pide biometría pero no hay token, lo vinculamos
                            scope.launch {
                                try {
                                    val token = api.enableBiometric(email, password)
                                    secureStorage.save("biometric_token", token)
                                    secureStorage.save("user_email", email)
                                    error = currentStrings.biometricLinked
                                } catch (e: Exception) {
                                    error = currentStrings.biometricLinkError
                                }
                            }
                        } else {
                            error = currentStrings.biometricPromptWait
                        }
                    },
                    onError = { error = it }
                )

                // Al cargar la pantalla, si hay token, podríamos intentar auto-auth
                LaunchedEffect(Unit) {
                    val savedToken = secureStorage.get("biometric_token")
                    val savedEmail = secureStorage.get("user_email")
                    if (savedToken != null && savedEmail != null) {
                        email = savedEmail
                        // Opcional: disparar automáticamente
                        // biometricAuthenticator.authenticate(...)
                    }
                }

                if (biometricAuthenticator.isAvailable()) {
                    Spacer(Modifier.height(16.dp))
                    IconButton(
                        onClick = {
                            biometricAuthenticator.authenticate(
                                currentStrings.faceIdTitle,
                                currentStrings.faceIdPrompt
                            )
                        }
                    ) {
                        PlatformFaceIdImage(modifier = Modifier.size(80.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    user: AuthResponse,
    api: TempHoraApi,
    onLogout: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var currentView by remember { mutableStateOf("home") } // "home", "records", "calendar"
    
    val nowLocal = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) }
    val today = remember { nowLocal.date }

    var fromDate by remember { mutableStateOf(today) }
    var toDate by remember { mutableStateOf(today) }
    var registros by remember { mutableStateOf<List<RegistroResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    var showFromPicker by remember { mutableStateOf(false) }
    var showToPicker by remember { mutableStateOf(false) }

    var showEditDialog by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<RegistroResponse?>(null) }
    var editDate by remember { mutableStateOf(nowLocal.date) }
    var editHour by remember { mutableStateOf("00") }
    var editMinute by remember { mutableStateOf("00") }
    var editSecond by remember { mutableStateOf("00") }
    var editMotivoId by remember { mutableStateOf<Int?>(null) }
    var editIsNotUpdated by remember { mutableStateOf(false) }
    var editTipo by remember { mutableStateOf("") }
    var isEditMotivoMenuExpanded by remember { mutableStateOf(false) }
    var isEditTipoMenuExpanded by remember { mutableStateOf(false) }

    var motivos by remember { mutableStateOf<List<Motivo>>(emptyList()) }
    var selectedMotivo by remember { mutableStateOf<Motivo?>(null) }
    var isMotivoMenuExpanded by remember { mutableStateOf(false) }

    showDatePicker(
        show = showFromPicker,
        initialDate = fromDate,
        onDateSelected = { fromDate = it; showFromPicker = false },
        onDismiss = { showFromPicker = false }
    )

    showDatePicker(
        show = showToPicker,
        initialDate = toDate,
        onDateSelected = { toDate = it; showToPicker = false },
        onDismiss = { showToPicker = false }
    )

    // Cargar registros al inicio y cuando cambian las fechas
    fun loadRegistros() {
        scope.launch {
            isLoading = true
            try {
                // Enviamos las fechas en formato ISO para el backend
                registros = api.getRegistros(
                    user.userId, 
                    from = fromDate.toString(), 
                    to = toDate.toString(),
                    lang = systemLanguage
                )
                // Establecer motivo por defecto
                val ultimo = registros.filter { it.usuarioId == user.userId }.maxByOrNull { it.fechaHora }
                if (ultimo == null || ultimo.tipo == "salida") {
                    selectedMotivo = motivos.find { it.codigo == "INICIO" }
                } else {
                    selectedMotivo = motivos.find { it.codigo == "FINAL" }
                }
            } catch (e: Exception) {
                // Error silencioso
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(fromDate, toDate) {
        loadRegistros()
    }

    LaunchedEffect(Unit) {
        try {
            motivos = api.getMotivos(systemLanguage)
        } catch (e: Exception) {}
    }

    fun openEditDialog(reg: RegistroResponse) {
        editingRecord = reg
        val localDateTime = try {
            Instant.parse(reg.fechaHora).toLocalDateTime(TimeZone.currentSystemDefault())
        } catch (e: Exception) { nowLocal }
        editDate = localDateTime.date
        editHour = localDateTime.hour.toString().padStart(2, '0')
        editMinute = localDateTime.minute.toString().padStart(2, '0')
        editSecond = localDateTime.second.toString().padStart(2, '0')
        editMotivoId = reg.motivoId
        editIsNotUpdated = reg.isNotUpdated
        editTipo = reg.tipo
        showEditDialog = true
    }
    val currentStrings = strings()
    val scaffoldState = rememberScaffoldState()
    var annualSummary by remember { mutableStateOf<AnnualSummaryResponse?>(null) }
    var summaryYear by remember { mutableStateOf(Clock.System.todayIn(TimeZone.currentSystemDefault()).year) }
    
    Scaffold(
        scaffoldState = scaffoldState,
        drawerGesturesEnabled = (currentView == "home"),
        drawerContent = {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text(
                    currentStrings.appName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color(0xFF3B5998),
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                
                Divider()
                
                TextButton(
                    onClick = { 
                        currentView = "records"
                        scope.launch { scaffoldState.drawerState.close() } 
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = if (currentView == "records") ButtonDefaults.textButtonColors(backgroundColor = Color(0xFFF3F4F6)) else ButtonDefaults.textButtonColors()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.List, contentDescription = null, tint = Color(0xFF3B5998))
                        Spacer(Modifier.width(16.dp))
                        Text(currentStrings.lastRecords, color = Color.Black, fontWeight = if (currentView == "records") FontWeight.Bold else FontWeight.Normal)
                    }
                }

                TextButton(
                    onClick = { 
                        currentView = "calendar"
                        scope.launch { scaffoldState.drawerState.close() } 
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = if (currentView == "calendar") ButtonDefaults.textButtonColors(backgroundColor = Color(0xFFF3F4F6)) else ButtonDefaults.textButtonColors()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null, tint = Color(0xFF3B5998))
                        Spacer(Modifier.width(16.dp))
                        Text(currentStrings.calendar, color = Color.Black, fontWeight = if (currentView == "calendar") FontWeight.Bold else FontWeight.Normal)
                    }
                }
                
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                
                TextButton(
                    onClick = { 
                        scope.launch { scaffoldState.drawerState.close() }
                        onLogout()
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = null, tint = Color.Red)
                        Spacer(Modifier.width(16.dp))
                        Text(currentStrings.logout, color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                }

                
                Spacer(Modifier.weight(1f))
            }
        },
        topBar = {
            TopAppBar(
                backgroundColor = Color(0xFF3B5998),
                contentColor = Color.White,
                elevation = 4.dp,
                modifier = Modifier.height(72.dp),
                navigationIcon = {
                    IconButton(
                        onClick = { 
                            if (currentView == "home") {
                                scope.launch { scaffoldState.drawerState.open() } 
                            } else {
                                currentView = "home"
                            }
                        },
                        modifier = Modifier.padding(top = 22.dp)
                    ) {
                        if (currentView == "home") {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        } else {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                title = {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy((-8).dp)
                    ) {
                        Text(
                            user.empresaName.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            user.username,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    if (currentView == "home") {
                        IconButton(
                            onClick = onLogout,
                            modifier = Modifier.padding(top = 22.dp)
                        ) {
                            Icon(
                                Icons.Default.Logout,
                                contentDescription = "Logout",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            if (currentView == "records") {
                RecordsView(
                    user = user, 
                    api = api, 
                    fromDate = fromDate, 
                    toDate = toDate,
                    onFromDateChange = { fromDate = it },
                    onToDateChange = { toDate = it },
                    onEditRecord = { openEditDialog(it) }
                )
            } else if (currentView == "calendar") {
                CalendarView(user = user, api = api)
            } else {
                // VISTA HOME (Lógica existente)
                Spacer(Modifier.height(8.dp))
                // ... (el resto del contenido de home)

            // --- RESUMEN ANUAL (DASHBOARD) ---
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp),
                backgroundColor = Color(0xFFF9FAFB)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.background(Color(0xFFE5E7EB), RoundedCornerShape(8.dp)).padding(horizontal = 4.dp)) {
                            IconButton(onClick = { summaryYear-- }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = null, tint = Color(0xFF3B5998))
                            }
                            Text(
                                "$summaryYear", 
                                fontSize = 12.sp, 
                                fontWeight = FontWeight.Bold, 
                                color = Color(0xFF3B5998)
                            )
                            IconButton(onClick = { summaryYear++ }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF3B5998))
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            currentStrings.annualSummary,
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        
                        if (annualSummary != null && annualSummary!!.totalHoursGoal > 0) {
                            Spacer(Modifier.weight(1f))
                            val percent = Math.round((annualSummary!!.totalHoursRealized / annualSummary!!.totalHoursGoal) * 100)
                            Text(
                                "$percent%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0D9488),
                                modifier = Modifier
                                    .background(Color(0xFFF0FDFA), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    
                    val summary = annualSummary
                    if (summary != null && summary.totalHoursGoal > 0) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                "${summary.totalHoursRealized.toInt()}h",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0D9488)
                            )
                            Text(
                                " / ${summary.totalHoursGoal.toInt()}h",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                            )
                        }
                        
                        Spacer(Modifier.height(8.dp))
                        
                        val progress = (summary.totalHoursRealized / summary.totalHoursGoal).toFloat().coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = progress,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = Color(0xFF14B8A6),
                            backgroundColor = Color(0xFFE5E7EB)
                        )
                    } else {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Sin objetivo anual definido para $summaryYear",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }
            }
            // ---------------------------------
            
            Spacer(Modifier.height(16.dp))

            // --- LÓGICA DE TIEMPO (RELOJ Y TOTAL) ---
            var totalSeconds by remember(registros) { mutableStateOf(0L) }
            var currentTime by remember { mutableStateOf(Clock.System.now()) }
            
            LaunchedEffect(registros, summaryYear) {
                while (true) {
                    val now = Clock.System.now()
                    currentTime = now
                    
                    var total = 0L
                    val sorted = registros.sortedBy { it.fechaHora }
                    var entradaInstant: Instant? = null
                    for (reg in sorted) {
                        if (reg.tipo == "entrada") {
                            try { entradaInstant = Instant.parse(reg.fechaHora) } catch (e: Exception) {}
                        } else if (reg.tipo == "salida" && entradaInstant != null) {
                            try {
                                val salidaInstant = Instant.parse(reg.fechaHora)
                                total += (salidaInstant.epochSeconds - entradaInstant!!.epochSeconds)
                                entradaInstant = null
                            } catch (e: Exception) {}
                        }
                    }
                    if (entradaInstant != null) {
                        total += (now.epochSeconds - entradaInstant.epochSeconds)
                    }
                    totalSeconds = total
                    
                    // Actualizar resumen anual
                    try {
                        annualSummary = api.getAnnualSummary(user.userId, summaryYear)
                    } catch (e: Exception) {}
                    
                    kotlinx.coroutines.delay(1000)
                }
            }
            // ------------------------


            // --- RELOJ DIGITAL Y FECHA ---
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp),
                backgroundColor = Color.White
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val localDateTime = currentTime.toLocalDateTime(TimeZone.currentSystemDefault())
                    val h = localDateTime.hour.toString().padStart(2, '0')
                    val m = localDateTime.minute.toString().padStart(2, '0')
                    val s = localDateTime.second.toString().padStart(2, '0')
                    val timeString = "$h:$m:$s"
                    
                    Text(
                        timeString,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF3B5998),
                        letterSpacing = 2.sp
                    )
                    val dateString = "${localDateTime.dayOfMonth} ${currentStrings.months[localDateTime.monthNumber - 1]} ${localDateTime.year}"
                    Text(
                        dateString,
                        fontSize = 16.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Selector de Rango de Fechas (MOVIDO AQUÍ)
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(currentStrings.dateFrom, fontSize = 12.sp, color = Color.Gray)
                            OutlinedButton(
                                onClick = { showFromPicker = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF3B5998))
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
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF3B5998))
                            ) {
                                Text("${toDate.dayOfMonth.toString().padStart(2, '0')}/${toDate.monthNumber.toString().padStart(2, '0')}/${toDate.year}")
                            }
                        }
                    }
                    
                    Spacer(Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(currentStrings.totalHours, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        // Note: totalHoursStr calculation is moved up to ensure availability
                        val tH = totalSeconds / 3600
                        val tM = (totalSeconds % 3600) / 60
                        val tS = totalSeconds % 60
                        val tStr = "${tH.toString().padStart(2, '0')}:${tM.toString().padStart(2, '0')}:${tS.toString().padStart(2, '0')}"
                        Text(tStr, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = Color(0xFF3B5998))
                    }
                }
            }


            
            val biometricAuthenticator = rememberBiometricAuthenticator(
                onSuccess = { /* Manejado dinÃ¡micamente */ },
                onError = { /* Error silencioso */ }
            )

            val lastTipo = registros.maxByOrNull { it.fechaHora }?.tipo
            val isEntradaDisabled = lastTipo == "entrada"
            val isSalidaDisabled = lastTipo != "entrada"



            // â±ï¸ Total de horas reactivo: se actualiza cada segundo

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (biometricAuthenticator.isAvailable()) {
                            biometricAuthenticator.authenticate(
                                currentStrings.identityVerification,
                                currentStrings.confirmFaceEntry
                            )
                        }
                        scope.launch {
                            try {
                                val now = Clock.System.now().toString()
                                val request = RegistroRequest(
                                    empresaId = user.empresaId.toInt(),
                                    usuarioId = user.userId,
                                    tipo = "entrada",
                                    fechaHora = now,
                                    latitud = "0.0",
                                    longitud = "0.0",
                                    motivoId = selectedMotivo?.id
                                )
                                api.postRegistro(request)
                                loadRegistros()
                            } catch (e: Exception) {
                                val msg = e.message ?: ""
                                when {
                                    msg.contains("ONLY_EXIT") -> scaffoldState.snackbarHostState.showSnackbar(currentStrings.errorOnlyExit)
                                    msg.contains("ONLY_ENTRY") -> scaffoldState.snackbarHostState.showSnackbar(currentStrings.errorOnlyEntry)
                                    else -> scaffoldState.snackbarHostState.showSnackbar("Error: ${e.message}")
                                }
                                loadRegistros()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).height(74.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF10B981)),
                    enabled = !isEntradaDisabled
                ) {
                    Text(currentStrings.entry, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Button(
                    onClick = {
                        if (biometricAuthenticator.isAvailable()) {
                            biometricAuthenticator.authenticate(
                                currentStrings.identityVerification,
                                currentStrings.confirmFaceExit
                            )
                        }
                        scope.launch {
                            try {
                                val now = Clock.System.now().toString()
                                val request = RegistroRequest(
                                    empresaId = user.empresaId.toInt(),
                                    usuarioId = user.userId,
                                    tipo = "salida",
                                    fechaHora = now,
                                    latitud = "0.0",
                                    longitud = "0.0",
                                    motivoId = selectedMotivo?.id
                                )
                                api.postRegistro(request)
                                loadRegistros()
                            } catch (e: Exception) {
                                val msg = e.message ?: ""
                                when {
                                    msg.contains("ONLY_EXIT") -> scaffoldState.snackbarHostState.showSnackbar(currentStrings.errorOnlyExit)
                                    msg.contains("ONLY_ENTRY") -> scaffoldState.snackbarHostState.showSnackbar(currentStrings.errorOnlyEntry)
                                    else -> scaffoldState.snackbarHostState.showSnackbar("Error: ${e.message}")
                                }
                                loadRegistros()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).height(74.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFEF4444)),
                    enabled = !isSalidaDisabled
                ) {
                    Text(currentStrings.exit, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }

            // --- SELECTOR DE MOTIVOS ---
            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { isMotivoMenuExpanded = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.LightGray)
                ) {
                    val label = selectedMotivo?.texto ?: currentStrings.selectReason
                    Text(label, color = if (selectedMotivo != null) Color.Black else Color.Gray)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                }
                DropdownMenu(
                    expanded = isMotivoMenuExpanded,
                    onDismissRequest = { isMotivoMenuExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    motivos.forEach { motivo ->
                        DropdownMenuItem(onClick = {
                            selectedMotivo = motivo
                            isMotivoMenuExpanded = false
                        }) {
                            Text(motivo.texto)
                        }
                    }
                }
            }
            // ---------------------------
            
            Spacer(Modifier.height(16.dp))

            
            // Se oculta la tabla de registros en la pantalla principal 
            // ya que se visualizan en otra secciÃ³n o pantalla, igual que en la versiÃ³n web mÃ³vil.
                Spacer(Modifier.weight(1f))
            } // Fin de else (home)

            if (showEditDialog && editingRecord != null) {
                AlertDialog(
                    onDismissRequest = { showEditDialog = false },
                    buttons = {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showEditDialog = false }) {
                                Text(currentStrings.cancel)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = {
                                val h = editHour.toIntOrNull() ?: 0
                                val m = editMinute.toIntOrNull() ?: 0
                                val s = editSecond.toIntOrNull() ?: 0
                                val newDateTime = LocalDateTime(editDate.year, editDate.monthNumber, editDate.dayOfMonth, h, m, s)
                                val instant = newDateTime.toInstant(TimeZone.currentSystemDefault())
                                scope.launch {
                                    val editRequest = ActualizarRegistroRequest(
                                        fechaHora = instant.toString(),
                                        latitud = editingRecord!!.latitud,
                                        longitud = editingRecord!!.longitud,
                                        motivoId = editMotivoId,
                                        isNotUpdated = editIsNotUpdated,
                                        tipo = editTipo
                                    )
                                    api.putRegistro(editingRecord!!.id, editRequest)
                                    loadRegistros()
                                    showEditDialog = false
                                }
                            }) {
                                Text(currentStrings.save)
                            }
                        }
                    },
                    title = { Text(currentStrings.editRecord, fontWeight = FontWeight.Bold) },
                    text = {
                        Column {
                            Text(currentStrings.dateFrom, fontSize = 12.sp, color = Color.Gray)
                            var showEditDatePicker by remember { mutableStateOf(false) }
                            showDatePicker(
                                show = showEditDatePicker,
                                initialDate = editDate,
                                onDateSelected = { editDate = it; showEditDatePicker = false },
                                onDismiss = { showEditDatePicker = false }
                            )
                            OutlinedButton(
                                onClick = { showEditDatePicker = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("${editDate.dayOfMonth.toString().padStart(2, '0')}/${editDate.monthNumber.toString().padStart(2, '0')}/${editDate.year}")
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(currentStrings.timeLabel, fontSize = 12.sp, color = Color.Gray)
                            
                            var showEditTimePicker by remember { mutableStateOf(false) }
                            showTimePicker(
                                show = showEditTimePicker,
                                initialHour = editHour.toIntOrNull() ?: 0,
                                initialMinute = editMinute.toIntOrNull() ?: 0,
                                onTimeSelected = { h, m ->
                                    editHour = h.toString().padStart(2, '0')
                                    editMinute = m.toString().padStart(2, '0')
                                    showEditTimePicker = false
                                },
                                onDismiss = { showEditTimePicker = false }
                            )

                            OutlinedButton(
                                onClick = { showEditTimePicker = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("$editHour:$editMinute:$editSecond")
                            }

                            Spacer(Modifier.height(16.dp))
                            Text(currentStrings.reasonLabel, fontSize = 12.sp, color = Color.Gray)
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { isEditMotivoMenuExpanded = true },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    val currentMotivo = motivos.find { it.id == editMotivoId }
                                    Text(currentMotivo?.texto ?: currentStrings.selectReason, color = if (currentMotivo != null) Color.Black else Color.Gray)
                                    Spacer(Modifier.weight(1f))
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                }
                                DropdownMenu(
                                    expanded = isEditMotivoMenuExpanded,
                                    onDismissRequest = { isEditMotivoMenuExpanded = false }
                                ) {
                                    motivos.forEach { motivo ->
                                        DropdownMenuItem(onClick = {
                                            editMotivoId = motivo.id
                                            isEditMotivoMenuExpanded = false
                                        }) {
                                            Text(motivo.texto)
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))
                            Text(currentStrings.type, fontSize = 12.sp, color = Color.Gray)
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { isEditTipoMenuExpanded = true },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    val label = if (editTipo == "entrada") currentStrings.entry else currentStrings.exit
                                    Text(label, color = Color.Black)
                                    Spacer(Modifier.weight(1f))
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                }
                                DropdownMenu(
                                    expanded = isEditTipoMenuExpanded,
                                    onDismissRequest = { isEditTipoMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(onClick = {
                                        editTipo = "entrada"
                                        isEditTipoMenuExpanded = false
                                    }) {
                                        Text(currentStrings.entry)
                                    }
                                    DropdownMenuItem(onClick = {
                                        editTipo = "salida"
                                        isEditTipoMenuExpanded = false
                                    }) {
                                        Text(currentStrings.exit)
                                    }
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}
