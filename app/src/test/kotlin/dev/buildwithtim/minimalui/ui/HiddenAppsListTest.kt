package dev.buildwithtim.minimalui.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import dev.buildwithtim.minimalui.core.LauncherApp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class HiddenAppsListTest {
    @get:Rule
    val rule = createComposeRule()

    /** The hidden apps; unhiding one takes it out, as the launcher's store does. */
    private val hidden = mutableStateListOf<LauncherApp>()
    private val unhidden = mutableListOf<String>()

    private fun show(count: Int) {
        hidden += (0 until count).map { LauncherApp(rowLabel(it), "pkg.$it", "pkg.$it.Main") }
        rule.setContent {
            MinimalTheme {
                HiddenAppsList(
                    title = "Hidden apps",
                    apps = hidden.toList(),
                    onUnhide = {
                        unhidden += it.label
                        hidden.remove(it)
                    },
                    onClose = {},
                    state = PillListState(),
                )
            }
        }
    }

    private fun rowLabel(row: Int) = "App %02d".format(Locale.ROOT, row)

    private fun press(key: Key) = rule.onRoot().performKeyInput { pressKey(key) }

    @Test
    fun `unhiding an app selects the app that takes its row`() {
        show(4)
        press(Key.DirectionDown)

        press(Key.Enter)
        assertEquals(listOf(rowLabel(1)), unhidden)
        rule.onNodeWithText(rowLabel(2)).assertIsFocused()
    }

    @Test
    fun `unhiding the last app selects the new last one`() {
        show(3)
        press(Key.DirectionUp)

        press(Key.Enter)
        assertEquals(listOf(rowLabel(2)), unhidden)
        rule.onNodeWithText(rowLabel(1)).assertIsFocused()
    }
}
