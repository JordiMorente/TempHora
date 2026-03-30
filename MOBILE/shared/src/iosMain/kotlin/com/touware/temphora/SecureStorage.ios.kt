package com.touware.temphora

import platform.Foundation.*
import platform.Security.*
import kotlinx.cinterop.*

actual class SecureStorage {
    actual fun save(key: String, value: String) {
        val data = (value as NSString).dataUsingEncoding(NSUTF8StringEncoding) ?: return
        val query = mutableMapOf<Any?, Any?>(
            kSecClass to kSecClassGenericPassword,
            kSecAttrAccount to key,
            kSecValueData to data
        )
        
        SecItemDelete(query.toCFDictionary())
        val status = SecItemAdd(query.toCFDictionary(), null)
        if (status != errSecSuccess) {
            println("Error saving to Keychain: $status")
        }
    }

    actual fun get(key: String): String? {
        val query = mutableMapOf<Any?, Any?>(
            kSecClass to kSecClassGenericPassword,
            kSecAttrAccount to key,
            kSecReturnData to kCFBooleanTrue,
            kSecMatchLimit to kSecMatchLimitOne
        )

        val result = memScoped {
            val ptr = alloc<CFTypeRefVar>()
            val status = SecItemCopyMatching(query.toCFDictionary(), ptr.ptr)
            if (status == errSecSuccess) {
                val data = ptr.value as? NSData
                data?.let { NSString.create(it, NSUTF8StringEncoding) as String }
            } else {
                null
            }
        }
        return result
    }

    actual fun delete(key: String) {
        val query = mutableMapOf<Any?, Any?>(
            kSecClass to kSecClassGenericPassword,
            kSecAttrAccount to key
        )
        SecItemDelete(query.toCFDictionary())
    }
}

// Map conversion helper for iOS
private fun Map<Any?, Any?>.toCFDictionary(): CFDictionaryRef {
    val keys = this.keys.toList()
    val values = this.values.toList()
    return CFDictionaryCreate(
        kCFAllocatorDefault,
        keys.toCValues().ptr.reinterpret(),
        values.toCValues().ptr.reinterpret(),
        this.size.convert(),
        null,
        null
    )
}

actual fun createSecureStorage(): SecureStorage = SecureStorage()
