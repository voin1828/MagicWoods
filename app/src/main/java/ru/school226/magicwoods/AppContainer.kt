package ru.school226.magicwoods

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.defaultRequest

class AppContainer (
    engine: HttpClientEngine,
    simulateErrors: Boolean = false
) {
    val httpClient = HttpClient(engine) {
        expectSuccess = false
        if (simulateErrors) {
            install(UnreliableNetwork)
        }
        defaultRequest {
//            url("http://192.168.1.76:8080")
            url("http://10.0.2.2:8080")
        }
    }
}
