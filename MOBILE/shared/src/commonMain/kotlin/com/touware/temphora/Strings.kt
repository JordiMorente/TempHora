package com.touware.temphora

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

interface Strings {
    val appName: String
    val controlHorario: String
    val emailPlaceholder: String
    val passwordPlaceholder: String
    val enterButton: String
    val loginError: String
    val fieldsRequired: String
    val faceIdPrompt: String
    val faceIdTitle: String
    val biometricLinked: String
    val biometricLinkError: String
    val biometricPromptWait: String
    val hello: String
    val company: String
    val logout: String
    val entry: String
    val exit: String
    val lastRecords: String
    val refresh: String
    val dateFrom: String
    val dateTo: String
    val filterTitle: String
    val locationRegistered: String
    val entrada: String
    val salida: String
    val identityVerification: String
    val confirmFaceEntry: String
    val confirmFaceExit: String
    val totalHours: String
    val edit: String
    val cancel: String
    val save: String
    val editRecord: String
    val timeLabel: String
    val reasonLabel: String
    val selectReason: String
    val pinPlaceholder: String
    val loginWithPin: String
    val loginWithUser: String
    val verifiedAndAccepted: String
    val calendar: String
    val annualSummary: String
    val lblHoliday: String
    val lblWorkdayExt: String
    val lblApproved: String
    val lblRequested: String
    val months: List<String>
    val errorOnlyExit: String
    val errorOnlyEntry: String
    val type: String
    val plannedHours: String
    val actualHours: String
    val extraHours: String
    val lblAnnualTotalHours: String
    val vacationControl: String
    val laboralCalendar: String
    val days: String
}

class SpanishStrings : Strings {
    override val appName = "TempHora"
    override val controlHorario = "Control de Horarios"
    override val emailPlaceholder = "Email o Usuario"
    override val passwordPlaceholder = "Contraseña"
    override val enterButton = "ENTRAR"
    override val loginError = "Credenciales incorrectas"
    override val fieldsRequired = "Todos los campos son obligatorios"
    override val faceIdPrompt = "Usa tu cara para entrar en TempHora"
    override val faceIdTitle = "Autenticación"
    override val biometricLinked = "Biometría vinculada correctamente"
    override val biometricLinkError = "Error al vincular"
    override val biometricPromptWait = "Introduce email/pass una vez para vincular"
    override val hello = "Hola"
    override val company = "Empresa"
    override val logout = "Cerrar Sesión"
    override val entry = "Entrada"
    override val exit = "Salida"
    override val lastRecords = "Registros"
    override val refresh = "Actualizar"
    override val dateFrom = "Desde"
    override val dateTo = "Hasta"
    override val filterTitle = "Filtro de Fechas"
    override val locationRegistered = "Ubicación registrada"
    override val entrada = "ENTRADA"
    override val salida = "SALIDA"
    override val identityVerification = "Verificación de Identidad"
    override val confirmFaceEntry = "Confirma tu cara para registrar entrada"
    override val confirmFaceExit = "Confirma tu cara para registrar salida"
    override val totalHours = "Total Horas"
    override val edit = "Editar"
    override val cancel = "Cancelar"
    override val save = "Guardar"
    override val editRecord = "Editar Registro"
    override val timeLabel = "Hora"
    override val reasonLabel = "Motivo"
    override val selectReason = "Seleccionar motivo"
    override val pinPlaceholder = "Código PIN"
    override val loginWithPin = "PIN"
    override val loginWithUser = "Usuario"
    override val verifiedAndAccepted = "Verificado y Aceptado"
    override val calendar = "Calendario"
    override val annualSummary = "Resumen Anual"
    override val lblHoliday = "Festivo"
    override val lblWorkdayExt = "Laborable Ext."
    override val lblApproved = "Aprobadas"
    override val lblRequested = "Solicitadas"
    override val months = listOf("Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre")
    override val errorOnlyExit = "Solo puede hacer salida"
    override val errorOnlyEntry = "Solo puede hacer entrada"
    override val type = "Tipo"
    override val plannedHours = "Horas Previstas"
    override val actualHours = "Horas Realizadas"
    override val extraHours = "Horas Extra"
    override val lblAnnualTotalHours = "Total Horas Anuales"
    override val vacationControl = "Control Vacaciones"
    override val laboralCalendar = "Calendario Laboral"
    override val days = "Días"
}

class CatalanStrings : Strings {
    override val appName = "TempHora"
    override val controlHorario = "Control d'Horaris"
    override val emailPlaceholder = "Email o Usuari"
    override val passwordPlaceholder = "Contrasenya"
    override val enterButton = "ENTRAR"
    override val loginError = "Credencials incorrectes"
    override val fieldsRequired = "Tots els camps són obligatoris"
    override val faceIdPrompt = "Utilitza la teva cara per entrar a TempHora"
    override val faceIdTitle = "Autenticació"
    override val biometricLinked = "Biometria vinculada correctament"
    override val biometricLinkError = "Error en vincular"
    override val biometricPromptWait = "Introdueix email/pass un cop per vincular"
    override val hello = "Hola"
    override val company = "Empresa"
    override val logout = "Tancar Sessió"
    override val entry = "Entrada"
    override val exit = "Sortida"
    override val lastRecords = "Registres"
    override val refresh = "Actualitzar"
    override val dateFrom = "Des de"
    override val dateTo = "Fins a"
    override val filterTitle = "Filtre de Dates"
    override val locationRegistered = "Ubicació registrada"
    override val entrada = "ENTRADA"
    override val salida = "SORTIDA"
    override val identityVerification = "Verificació d'Identitat"
    override val confirmFaceEntry = "Confirma la teva cara per registrar entrada"
    override val confirmFaceExit = "Confirma la teva cara per registrar sortida"
    override val totalHours = "Total Hores"
    override val edit = "Editar"
    override val cancel = "Cancel·lar"
    override val save = "Guardar"
    override val editRecord = "Editar Registre"
    override val timeLabel = "Hora"
    override val reasonLabel = "Motiu"
    override val selectReason = "Seleccionar motiu"
    override val pinPlaceholder = "Codi PIN"
    override val loginWithPin = "PIN"
    override val loginWithUser = "Usuari"
    override val verifiedAndAccepted = "Verificat i Acceptat"
    override val calendar = "Calendari"
    override val annualSummary = "Resum Anual"
    override val lblHoliday = "Festiu"
    override val lblWorkdayExt = "Laborable Ext."
    override val lblApproved = "Aprovades"
    override val lblRequested = "Sol·licitades"
    override val months = listOf("Gener", "Febrer", "Març", "Abril", "Maig", "Juny", "Juliol", "Agost", "Setembre", "Octubre", "Novembre", "Desembre")
    override val errorOnlyExit = "Només pot fer sortida"
    override val errorOnlyEntry = "Només pot fer entrada"
    override val type = "Tipus"
    override val plannedHours = "Hores Previstes"
    override val actualHours = "Hores Realitzades"
    override val extraHours = "Hores Extra"
    override val lblAnnualTotalHours = "Total Hores Anuals"
    override val vacationControl = "Control Vacances"
    override val laboralCalendar = "Calendari Laboral"
    override val days = "Dies"
}

class EnglishStrings : Strings {
    override val appName = "TempHora"
    override val controlHorario = "Time Tracking"
    override val emailPlaceholder = "Email or Username"
    override val passwordPlaceholder = "Password"
    override val enterButton = "LOG IN"
    override val loginError = "Invalid credentials"
    override val fieldsRequired = "All fields are required"
    override val faceIdPrompt = "Use Face ID to log in to TempHora"
    override val faceIdTitle = "Authentication"
    override val biometricLinked = "Biometrics linked successfully"
    override val biometricLinkError = "Linking error"
    override val biometricPromptWait = "Enter email/pass once to link"
    override val hello = "Hello"
    override val company = "Company"
    override val logout = "Log Out"
    override val entry = "Entry"
    override val exit = "Exit"
    override val lastRecords = "Records"
    override val refresh = "Refresh"
    override val dateFrom = "From"
    override val dateTo = "To"
    override val filterTitle = "Date Filter"
    override val locationRegistered = "Location registered"
    override val entrada = "ENTRY"
    override val salida = "EXIT"
    override val identityVerification = "Identity Verification"
    override val confirmFaceEntry = "Confirm your face to register entry"
    override val confirmFaceExit = "Confirm your face to register exit"
    override val totalHours = "Total Hours"
    override val edit = "Edit"
    override val cancel = "Cancel"
    override val save = "Save"
    override val editRecord = "Edit Record"
    override val timeLabel = "Time"
    override val reasonLabel = "Reason"
    override val selectReason = "Select reason"
    override val pinPlaceholder = "PIN Code"
    override val loginWithPin = "PIN"
    override val loginWithUser = "User"
    override val verifiedAndAccepted = "Verified and Accepted"
    override val calendar = "Calendar"
    override val annualSummary = "Annual Summary"
    override val lblHoliday = "Holiday"
    override val lblWorkdayExt = "Workday Ext."
    override val lblApproved = "Approved"
    override val lblRequested = "Requested"
    override val months = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
    override val errorOnlyExit = "You can only log an exit"
    override val errorOnlyEntry = "You can only log an entry"
    override val type = "Type"
    override val plannedHours = "Planned Hours"
    override val actualHours = "Actual Hours"
    override val extraHours = "Extra Hours"
    override val lblAnnualTotalHours = "Total Annual Hours"
    override val vacationControl = "Vacation Control"
    override val laboralCalendar = "Laboral Calendar"
    override val days = "Days"
}

class BasqueStrings : Strings {
    override val appName = "TempHora"
    override val controlHorario = "Ordutegien Kontrola"
    override val emailPlaceholder = "Emaila edo Erabiltzailea"
    override val passwordPlaceholder = "Pasahitza"
    override val enterButton = "SARTU"
    override val loginError = "Kredentzial okerrak"
    override val fieldsRequired = "Eremu guztiak nahitaezkoak dira"
    override val faceIdPrompt = "Erabili zure aurpegia TempHora-n sartzeko"
    override val faceIdTitle = "Autentifikazioa"
    override val biometricLinked = "Biometria ondo lotu da"
    override val biometricLinkError = "Errorea lotzean"
    override val biometricPromptWait = "Sartu emaila/pasahitza behin lotzeko"
    override val hello = "Kaixo"
    override val company = "Enpresa"
    override val logout = "Saioa Itxi"
    override val entry = "Sarrera"
    override val exit = "Irteera"
    override val lastRecords = "Erregistroak"
    override val refresh = "Gaurkotu"
    override val dateFrom = "Noiztik"
    override val dateTo = "Noiz arte"
    override val filterTitle = "Daten Iragazkia"
    override val locationRegistered = "Erregistratutako kokapena"
    override val entrada = "SARRERA"
    override val salida = "IRTEERA"
    override val identityVerification = "Nortasun Egiaztapena"
    override val confirmFaceEntry = "Berretsi zure aurpegia sarrera erregistratzeko"
    override val confirmFaceExit = "Berretsi zure aurpegia irteera erregistratzeko"
    override val totalHours = "Ordu Guztira"
    override val edit = "Editatu"
    override val cancel = "Utzi"
    override val save = "Gorde"
    override val editRecord = "Erregistroa Editatu"
    override val timeLabel = "Ordua"
    override val reasonLabel = "Arrazoia"
    override val selectReason = "Aukeratu arrazoia"
    override val pinPlaceholder = "PIN Kodea"
    override val loginWithPin = "PIN"
    override val loginWithUser = "Erabiltzailea"
    override val verifiedAndAccepted = "Egiaztatua eta Onartua"
    override val calendar = "Egutegia"
    override val annualSummary = "Urteko Laburpena"
    override val lblHoliday = "Jaieguna"
    override val lblWorkdayExt = "Lanegun Est."
    override val lblApproved = "Onartuak"
    override val lblRequested = "Eskatutakoak"
    override val months = listOf("Urtarrila", "Otsaila", "Martxoa", "Apirila", "Maiatza", "Ekaina", "Uztaila", "Abuztua", "Iraila", "Urria", "Azaroa", "Abendua")
    override val errorOnlyExit = "Irteera bakarrik egin dezakezu"
    override val errorOnlyEntry = "Sarrera bakarrik egin dezakezu"
    override val type = "Mota"
    override val plannedHours = "Aurreikusitako Orduak"
    override val actualHours = "Egindako Orduak"
    override val extraHours = "Aparteko Orduak"
    override val lblAnnualTotalHours = "Urteko Orduak Guztira"
    override val vacationControl = "Oporren Kontrola"
    override val laboralCalendar = "Laneko Egutegia"
    override val days = "Egunak"
}

class GalicianStrings : Strings {
    override val appName = "TempHora"
    override val controlHorario = "Control de Horarios"
    override val emailPlaceholder = "Email ou Usuario"
    override val passwordPlaceholder = "Contrasinal"
    override val enterButton = "ENTRAR"
    override val loginError = "Credenciais incorrectas"
    override val fieldsRequired = "Todos os campos son obrigatorios"
    override val faceIdPrompt = "Usa a túa cara para entrar en TempHora"
    override val faceIdTitle = "Autenticación"
    override val biometricLinked = "Biometría vinculada correctamente"
    override val biometricLinkError = "Erro ao vincular"
    override val biometricPromptWait = "Introduce email/pass unha vez para vincular"
    override val hello = "Ola"
    override val company = "Empresa"
    override val logout = "Pechar Sesión"
    override val entry = "Entrada"
    override val exit = "Saída"
    override val lastRecords = "Rexistros"
    override val refresh = "Actualizar"
    override val dateFrom = "Desde"
    override val dateTo = "Ata"
    override val filterTitle = "Filtro de Datas"
    override val locationRegistered = "Ubicación rexistrada"
    override val entrada = "ENTRADA"
    override val salida = "SAÍDA"
    override val identityVerification = "Verificación de Identidade"
    override val confirmFaceEntry = "Confirma a túa cara para rexistrar entrada"
    override val confirmFaceExit = "Confirma a túa cara para rexistrar saída"
    override val totalHours = "Total Horas"
    override val edit = "Editar"
    override val cancel = "Cancelar"
    override val save = "Gardar"
    override val editRecord = "Editar Rexistro"
    override val timeLabel = "Hora"
    override val reasonLabel = "Motivo"
    override val selectReason = "Seleccionar motivo"
    override val pinPlaceholder = "Código PIN"
    override val loginWithPin = "PIN"
    override val loginWithUser = "Usuario"
    override val verifiedAndAccepted = "Verificado e Aceptado"
    override val calendar = "Calendario"
    override val annualSummary = "Resumo Anual"
    override val lblHoliday = "Festivo"
    override val lblWorkdayExt = "Laborable Est."
    override val lblApproved = "Aprobadas"
    override val lblRequested = "Solicitadas"
    override val months = listOf("Xaneiro", "Febreiro", "Marzo", "Abril", "Maio", "Xuño", "Xullo", "Agosto", "Setembro", "Outubro", "Novembro", "Decembro")
    override val errorOnlyExit = "Só pode facer saída"
    override val errorOnlyEntry = "Só pode facer entrada"
    override val type = "Tipo"
    override val plannedHours = "Horas Previstas"
    override val actualHours = "Horas Realizadas"
    override val extraHours = "Horas Extra"
    override val lblAnnualTotalHours = "Total Horas Anuais"
    override val vacationControl = "Control Vacacións"
    override val laboralCalendar = "Calendario Laboral"
    override val days = "Días"
}

class FrenchStrings : Strings {
    override val appName = "TempHora"
    override val controlHorario = "Gestion du Temps"
    override val emailPlaceholder = "Email ou Utilisateur"
    override val passwordPlaceholder = "Mot de passe"
    override val enterButton = "SE CONNECTER"
    override val loginError = "Identifiants incorrects"
    override val fieldsRequired = "Tous les champs sont obligatoires"
    override val faceIdPrompt = "Utilisez votre visage pour vous connecter"
    override val faceIdTitle = "Authentification"
    override val biometricLinked = "Biométrie liée avec succès"
    override val biometricLinkError = "Erreur de liaison"
    override val biometricPromptWait = "Entrez email/pass une fois pour lier"
    override val hello = "Bonjour"
    override val company = "Entreprise"
    override val logout = "Se Déconnecter"
    override val entry = "Entrée"
    override val exit = "Sortie"
    override val lastRecords = "Registres"
    override val refresh = "Actualiser"
    override val dateFrom = "De"
    override val dateTo = "À"
    override val filterTitle = "Filtre de Dates"
    override val locationRegistered = "Emplacement enregistré"
    override val entrada = "ENTRÉE"
    override val salida = "SORTIE"
    override val identityVerification = "Vérification d'Identité"
    override val confirmFaceEntry = "Confirmez votre visage pour l'entrée"
    override val confirmFaceExit = "Confirmez votre visage pour la sortie"
    override val totalHours = "Total Heures"
    override val edit = "Modifier"
    override val cancel = "Annuler"
    override val save = "Enregistrer"
    override val editRecord = "Modifier le Registre"
    override val timeLabel = "Heure"
    override val reasonLabel = "Motif"
    override val selectReason = "Sélectionner un motif"
    override val pinPlaceholder = "Code PIN"
    override val loginWithPin = "PIN"
    override val loginWithUser = "Utilisateur"
    override val verifiedAndAccepted = "Vérifié et Accepté"
    override val calendar = "Calendrier"
    override val annualSummary = "Résumé Annuel"
    override val lblHoliday = "Jour Férié"
    override val lblWorkdayExt = "Gênant Ext."
    override val lblApproved = "Approuvé"
    override val lblRequested = "Demandé"
    override val months = listOf("Janvier", "Février", "Mars", "Avril", "Mai", "Juin", "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre")
    override val errorOnlyExit = "Vous ne pouvez que sortir"
    override val errorOnlyEntry = "Vous ne pouvez qu'entrer"
    override val type = "Type"
    override val plannedHours = "Heures Prévues"
    override val actualHours = "Heures Réalisées"
    override val extraHours = "Heures Suppl."
    override val lblAnnualTotalHours = "Total Heures Annuelles"
    override val vacationControl = "Contrôle Vacances"
    override val laboralCalendar = "Calendrier Laboral"
    override val days = "Jours"
}

class ItalianStrings : Strings {
    override val appName = "TempHora"
    override val controlHorario = "Controllo Orari"
    override val emailPlaceholder = "Email o Utente"
    override val passwordPlaceholder = "Password"
    override val enterButton = "ACCEDI"
    override val loginError = "Credenziali non valide"
    override val fieldsRequired = "Tutti i campi sono obbligatori"
    override val faceIdPrompt = "Usa il tuo volto para accedere"
    override val faceIdTitle = "Autenticazione"
    override val biometricLinked = "Biometria collegata con successo"
    override val biometricLinkError = "Errore di collegamento"
    override val biometricPromptWait = "Inserisci email/pass una vez per collegare"
    override val hello = "Ciao"
    override val company = "Azienda"
    override val logout = "Esci"
    override val entry = "Entrata"
    override val exit = "Uscita"
    override val lastRecords = "Registri"
    override val refresh = "Aggiorna"
    override val dateFrom = "Da"
    override val dateTo = "A"
    override val filterTitle = "Filtro Date"
    override val locationRegistered = "Posizione registrata"
    override val entrada = "ENTRATA"
    override val salida = "USCITA"
    override val identityVerification = "Verifica Identità"
    override val confirmFaceEntry = "Conferma il tuo volto per l'entrata"
    override val confirmFaceExit = "Conferma il tuo volto per l'uscita"
    override val totalHours = "Totale Ore"
    override val edit = "Modifica"
    override val cancel = "Annulla"
    override val save = "Salva"
    override val editRecord = "Modifica Registro"
    override val timeLabel = "Ora"
    override val reasonLabel = "Motivo"
    override val selectReason = "Seleziona motivo"
    override val pinPlaceholder = "Codice PIN"
    override val loginWithPin = "PIN"
    override val loginWithUser = "Utente"
    override val verifiedAndAccepted = "Verificato e Accettato"
    override val calendar = "Calendario"
    override val annualSummary = "Riepilogo Annuale"
    override val lblHoliday = "Festivo"
    override val lblWorkdayExt = "Lav. Est."
    override val lblApproved = "Approvato"
    override val lblRequested = "Richiesto"
    override val months = listOf("Gennaio", "Febbraio", "Marzo", "Aprile", "Maggio", "Giugno", "Luglio", "Agosto", "Settembre", "Ottobre", "Novembre", "Dicembre")
    override val errorOnlyExit = "Puoi solo uscire"
    override val errorOnlyEntry = "Puoi solo entrare"
    override val type = "Tipo"
    override val plannedHours = "Ore Previste"
    override val actualHours = "Ore Realizzate"
    override val extraHours = "Ore Extra"
    override val lblAnnualTotalHours = "Totale Ore Annuali"
    override val vacationControl = "Controllo Vacanze"
    override val laboralCalendar = "Calendario Laborale"
    override val days = "Giorni"
}

val LocalStrings = staticCompositionLocalOf<Strings> { SpanishStrings() }

@Composable
@ReadOnlyComposable
fun strings() = LocalStrings.current

fun getStringsForLanguage(languageCode: String): Strings {
    return when (languageCode.lowercase().take(2)) {
        "ca" -> CatalanStrings()
        "eu" -> BasqueStrings()
        "gl" -> GalicianStrings()
        "en" -> EnglishStrings()
        "fr" -> FrenchStrings()
        "it" -> ItalianStrings()
        else -> SpanishStrings()
    }
}
