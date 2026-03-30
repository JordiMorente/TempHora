package com.touware.temphora

expect class SecureStorage {
    fun save(key: String, value: String)
    fun get(key: String): String?
    fun delete(key: String)
}

expect fun createSecureStorage(): SecureStorage
