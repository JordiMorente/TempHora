package com.touware.temphora.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class AuthResponse(
    val token: String,
    val userId: Int,
    val username: String,
    @SerialName("empresaID")
    val empresaId: String,
    val empresaName: String,
    val role: String,
    val language: String = "es"
)

@Serializable
data class RegistroResponse(
    val id: Int,
    val tipo: String, // "entrada" o "salida"
    val fechaHora: String,
    val fechaHoraOriginal: String,
    val latitud: String?,
    val longitud: String?,
    val latitudOriginal: String?,
    val longitudOriginal: String?,
    val empresaId: Int,
    val empresaNombre: String,
    val usuarioId: Int,
    val usuarioNombre: String,
    val motivoId: Int?,
    val motivoTexto: String?,
    val isNotUpdated: Boolean = false
)

@Serializable
data class RegistroRequest(
    val empresaId: Int,
    val usuarioId: Int,
    val tipo: String,
    val fechaHora: String,
    val latitud: String?,
    val longitud: String?,
    val motivoId: Int?
)

@Serializable
data class Motivo(
    val id: Int,
    val codigo: String,
    val texto: String
)

@Serializable
data class ActualizarRegistroRequest(
    val fechaHora: String,
    val latitud: String?,
    val longitud: String?,
    val motivoId: Int?,
    val isNotUpdated: Boolean = false,
    val tipo: String? = null
)

@Serializable
data class AnnualSummaryResponse(
    val totalHoursRealized: Double,
    val totalHoursGoal: Double
)

@Serializable
data class LaborDayResponse(
    val id: Int,
    val date: String,
    val type: String,
    val empresaId: Int
)

@Serializable
data class VacationDayResponse(
    val id: Int,
    val date: String,
    val usuarioId: Int
)

@Serializable
data class VacationRequestResponse(
    val id: Int,
    val date: String,
    val usuarioId: Int,
    val status: String
)

@Serializable
data class VacationRequestDto(
    val date: String,
    val usuarioId: Int
)

@Serializable
data class UserPublicResponse(
    val id: Int,
    val username: String,
    val email: String,
    val language: String? = null
)
