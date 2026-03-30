package com.touware.temphora.api

import io.ktor.client.*
import io.ktor.client.engine.darwin.*
import platform.Foundation.*
import platform.Security.*

actual fun createUnsafeHttpClient(): HttpClient = HttpClient(Darwin) {
    engine {
        handleChallenge { _, _, challenge, completionHandler ->
            val protectionSpace = challenge.protectionSpace
            if (protectionSpace.authenticationMethod == NSURLAuthenticationMethodServerTrust) {
                val trust = protectionSpace.serverTrust
                completionHandler(NSURLSessionAuthChallengeUseCredential, NSURLCredential.credentialForTrust(trust))
            } else {
                completionHandler(NSURLSessionAuthChallengePerformDefaultHandling, null)
            }
        }
    }
}
