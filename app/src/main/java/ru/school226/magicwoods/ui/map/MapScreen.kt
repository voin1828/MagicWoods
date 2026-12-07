package ru.school226.magicwoods.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.school226.magicwoods.AppContainer
import ru.school226.magicwoods.model.MapApi
import ru.school226.magicwoods.ui.common.containerViewModel

@Composable
fun MapScreen(container: AppContainer) {
    val viewModel = containerViewModel {
        MapViewModel(MapApi(container.httpClient))
    }

    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.updateMap()
    }

    Column(
        modifier = Modifier.padding(16.dp),
    ) {
        Spacer(modifier = Modifier.height(50.dp))
        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp))
        } else {
            if (state.error == null) {
                Text("Карта успешно загружена!", color = Color.Blue)
            } else {
                Text("Ошибка: ${state.error}", color = Color.Red)
            }
        }
        Button(
            enabled = !state.isLoading,
            onClick = { viewModel.updateMap() }
        ) {
            Text("Обновить")
        }
        Spacer(modifier = Modifier.height(10.dp))

        MapGrid(state)

        Text("Вы находитесь в точке [${state.x}, ${state.y}]")
        Text(if (state.blocked) "Вы упёрлись в дерево. Прохода нет!" else "")
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { viewModel.move(0, -1) }
            ) {
                Text("Вверх")
            }
            Row {
                Button(
                    onClick = { viewModel.move(-1, 0) }
                ) {
                    Text("Влево")
                }
                Spacer(modifier = Modifier.width(16.dp))
                Button(
                    onClick = { viewModel.move(1, 0) }
                ) {
                    Text("Вправо")
                }
            }
            Button(
                onClick = { viewModel.move(0, 1) }
            ) {
                Text("Вниз")
            }
        }
    }
}

@Composable
fun MapGrid(state: MapState) {
    Column {
        for (y in -9 .. 9) {
            Row {
                for (x in -9 .. 9) {

                    val hasTree = state.trees.any {
                        it.x == x && it.y == y
                    }

                    Text(
                        text = if (x == state.x && y == state.y) "🚶"
                            else if (hasTree) "🌳" else " ",
                        modifier = Modifier.size(20.dp).background(Color.Green)
                    )
                }
            }
        }
    }

}
