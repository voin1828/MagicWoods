package ru.school226.magicwoods

import android.app.Application
import kotlin.getValue

class MagicWoodsApplication : Application() {
    val container: AppContainer by lazy { AppContainer() }
}