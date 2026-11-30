package ru.school226.magicwoods

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.defaultRequest

class AppContainer {
    val httpClient = HttpClient(CIO) {
        expectSuccess = false
        defaultRequest {
//            url("http://192.168.1.76:8080")
            url("http://10.0.2.2:8080")
        }
    }
}
