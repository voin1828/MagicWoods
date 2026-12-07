
package ru.school226.magicwoods

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.delay
import org.junit.Rule
import org.junit.Test
import ru.school226.magicwoods.ui.map.MapScreen
import ru.school226.magicwoods.ui.theme.MagicWoodsTheme
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration.Companion.milliseconds

class MapScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun refreshButton_ignoresRapidRepeatedClicks() {
        val requestCount = AtomicInteger(0)

        val engine = MockEngine {
            requestCount.incrementAndGet()

            delay(500.milliseconds)

            respond(
                content = """
                    [
                        {"id": 1, "x": 1, "y": 1},
                        {"id": 2, "x": 3, "y": 2}
                    ]
                """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    "application/json"
                )
            )
        }

        val container = AppContainer(engine)

        composeRule.setContent {
            MagicWoodsTheme {
                MapScreen(container)
            }
        }

        // Дожидаемся первоначальной загрузки карты.
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule
                    .onNodeWithText("Карта успешно загружена!")
                    .assertExists()
            }.isSuccess
        }

        // Первоначальный запрос нас не интересует.
        requestCount.set(0)

        val refreshButton =
            composeRule.onNodeWithText("Обновить")

        // Два быстрых нажатия подряд.
        refreshButton.performTouchInput {
            click()
            click()
        }

        // Во время загрузки кнопка должна быть отключена.
        refreshButton.assertIsNotEnabled()

        // Дожидаемся завершения запроса.
        composeRule.waitUntil(5_000) {
            runCatching {
                refreshButton.assertIsEnabled()
            }.isSuccess
        }

        // Кнопка снова доступна.
        refreshButton.assertIsEnabled()

        // Несмотря на два нажатия, запрос был только один.
        assert(requestCount.get() == 1)

        container.httpClient.close()
    }
}
