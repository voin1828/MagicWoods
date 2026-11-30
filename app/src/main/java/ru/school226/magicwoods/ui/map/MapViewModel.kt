package ru.school226.magicwoods.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.school226.magicwoods.model.ApiResult
import ru.school226.magicwoods.model.MapApi
import ru.school226.magicwoods.model.TreeDto
import kotlin.time.Duration.Companion.milliseconds

data class MapState(
    val x: Int = 0,
    val y: Int = 0,
    val blocked: Boolean = false,
    val trees: List<TreeDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class MapViewModel(private val mapApi: MapApi) : ViewModel() {
    private val _state = MutableStateFlow(MapState())
    val state = _state.asStateFlow()

    var isUpdatingActive = false

    fun startMapUpdating() {
        if (!isUpdatingActive) {
            isUpdatingActive = true
            viewModelScope.launch {
                while (true) {
                    updateMap()
                    delay(5000.milliseconds)
                }
            }
        }
    }

    suspend fun updateMap() {
        _state.update {
            it.copy(isLoading = true, error = null)
        }

        when (val result = mapApi.getTrees()) {
            is ApiResult.Success -> {
                _state.update {
                    it.copy(
                        trees = result.value,
                        isLoading = false
                    )
                }
            }

            is ApiResult.Failure -> {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
            }

            else -> {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Не удаётся загрузить карту"
                    )
                }

            }
        }
    }

    fun move(dx: Int, dy: Int) {
        val newX = _state.value.x + dx
        val newY = _state.value.y + dy

        if (_state.value.trees.any { it.x == newX && it.y == newY }) {
            _state.update {
                it.copy(
                    blocked = true
                )
            }
        } else {
            _state.update {
                it.copy(
                    x = newX,
                    y = newY,
                    blocked = false
                )
            }
        }
    }
}