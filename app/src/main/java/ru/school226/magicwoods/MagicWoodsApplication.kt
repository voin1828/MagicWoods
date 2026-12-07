package ru.school226.magicwoods

import android.app.Application
import io.ktor.client.engine.cio.CIO
import kotlin.getValue

class MagicWoodsApplication : Application() {
    val container: AppContainer by lazy { AppContainer(CIO.create(), true) }
}