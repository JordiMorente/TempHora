package com.touware.temphora.api

import com.touware.temphora.Config
import com.touware.temphora.model.*

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import io.ktor.client.plugins.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.*


class TempHoraApi(
    private val baseUrl: String = Config.API_BASE_URL,
    private val onUnauthorized: (() -> Unit)? = null
) {
    
    private val client = createUnsafeHttpClient().config {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true
            })
        }

        install(HttpTimeout) {
            requestTimeoutMillis = 15000
            connectTimeoutMillis = 15000
            socketTimeoutMillis = 15000
        }

        install(Logging) {
            level = LogLevel.ALL
        }

        defaultRequest {
            header(HttpHeaders.UserAgent, "TempHoraApp/1.0")
            header(HttpHeaders.Accept, "*/*")
        }
        
        HttpResponseValidator {
            validateResponse { response ->
                if (response.status == HttpStatusCode.Unauthorized) {
                    onUnauthorized?.invoke()
                }
            }
        }
    }
    suspend fun getPublicIp(): String? {
        return try {
            client.get("https://api.ipify.org").bodyAsText()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun login(
        email: String? = null, 
        password: String? = null, 
        pin: String? = null,
        latitud: String? = null,
        longitud: String? = null,
        ipPublica: String? = null
    ): AuthResponse {
        val data = mutableMapOf<String, String>()
        if (pin != null) {
            if (email != null) data["email"] = email
            data["pin"] = pin
        } else if (email != null && password != null) {
            data["email"] = email
            data["password"] = password
        }
        
        if (latitud != null) data["latitud"] = latitud
        if (longitud != null) data["longitud"] = longitud
        if (ipPublica != null) data["ipPublica"] = ipPublica
        
        return client.post("$baseUrl/api/Auth/login") {
            contentType(ContentType.Application.Json)
            setBody(data)
        }.body()
    }

    suspend fun enableBiometric(email: String, password: String): String {
        val response: Map<String, String> = client.post("$baseUrl/api/Auth/enable-biometric") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("email" to email, "password" to password))
        }.body()
        return response["biometricToken"] ?: throw Exception("Token no recibido")
    }

    suspend fun biometricLogin(
        email: String, 
        token: String,
        latitud: String? = null,
        longitud: String? = null,
        ipPublica: String? = null
    ): AuthResponse {
        val data = mutableMapOf<String, String>(
            "email" to email, 
            "biometricToken" to token
        )
        if (latitud != null) data["latitud"] = latitud
        if (longitud != null) data["longitud"] = longitud
        if (ipPublica != null) data["ipPublica"] = ipPublica

        return client.post("$baseUrl/api/Auth/biometric-login") {
            contentType(ContentType.Application.Json)
            setBody(data)
        }.body()
    }

    suspend fun getRegistros(userId: Int, from: String? = null, to: String? = null, lang: String = "es"): List<RegistroResponse> {
        return client.get("$baseUrl/api/Registros/$userId") {
            if (from != null) parameter("from", from)
            if (to != null) parameter("to", to)
            parameter("lang", lang)
        }.body()
    }

    suspend fun postRegistro(request: RegistroRequest) {
        client.post("$baseUrl/api/Registros") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }

    suspend fun putRegistro(registroId: Int, request: ActualizarRegistroRequest) {
        client.put("$baseUrl/api/Registros/$registroId") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }

    suspend fun getMotivos(lang: String): List<Motivo> {
        return client.get("$baseUrl/api/Motivos") {
            parameter("lang", lang)
        }.body()
    }

    suspend fun getAnnualSummary(userId: Int, year: Int): AnnualSummaryResponse {
        return client.get("$baseUrl/api/Registros/AnnualSummary/$userId/$year").body()
    }

    suspend fun getLaborDays(empresaId: Int, year: Int, token: String): List<LaborDayResponse> {
        return client.get("$baseUrl/api/Calendar/LaborDays/$empresaId/$year") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body()
    }

    suspend fun getVacations(userId: Int, year: Int, token: String): List<VacationDayResponse> {
        return client.get("$baseUrl/api/Calendar/Vacations/$userId/$year") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body()
    }

    suspend fun getMyRequests(userId: Int, token: String): List<VacationRequestResponse> {
        return client.get("$baseUrl/api/Calendar/MyRequests/$userId") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body()
    }

    suspend fun requestVacation(userId: Int, date: String, token: String) {
        client.post("$baseUrl/api/Calendar/RequestVacation") {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer $token")
            setBody(VacationRequestDto(date = date, usuarioId = userId))
        }
    }

    suspend fun getPublicUserList(email: String): List<UserPublicResponse> {
        return client.get("$baseUrl/api/Usuario/PublicList/$email").body()
    }
}
