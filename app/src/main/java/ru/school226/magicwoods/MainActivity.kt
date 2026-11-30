package ru.school226.magicwoods

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.school226.magicwoods.ui.map.MapScreen
import ru.school226.magicwoods.ui.theme.MagicWoodsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            MagicWoodsTheme {
                MapScreen((application as MagicWoodsApplication).container)
            }
        }
    }
}