package com.touware.temphora

object Config {
    // CAMBIA ESTO A false PARA PRODUCCIÓN (temphora.net)
    const val DEBUG = false 

    private const val PRODUCTION_URL = "https://temphora.net:5001"
    private const val DEBUG_URL = "https://192.168.1.210:5001"

    val API_BASE_URL = if (DEBUG) DEBUG_URL else PRODUCTION_URL
}
