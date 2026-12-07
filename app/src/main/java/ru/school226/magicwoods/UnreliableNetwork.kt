package ru.school226.magicwoods

import io.ktor.client.plugins.api.createClientPlugin
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

val UnreliableNetwork = createClientPlugin("UnreliableNetwork") {
    onRequest { request, _ ->
        delay((0..3).random().seconds)

        if ((1..6).random() == 1) {
            throw kotlinx.io.IOException("Соединение прервано")
        }
    }
}