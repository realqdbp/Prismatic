package codes.qdbp.prismatic

import codes.qdbp.prismatic.settings.Settings
import com.intellij.ide.AppLifecycleListener
import com.intellij.ide.actions.QuickChangeLookAndFeel
import com.intellij.ide.ui.LafManager
import com.intellij.ide.ui.laf.UIThemeLookAndFeelInfo
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.EDT
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import kotlinx.coroutines.*
import java.time.Clock
import java.time.LocalDateTime


internal const val DEFAULT_TIME_FOR_DARK_THEME_START = "18:00"
internal const val DEFAULT_TIME_FOR_DARK_THEME_END = "06:00"

internal object PluginManager : AppLifecycleListener {

    internal val CLOCK = Clock.systemDefaultZone()

    internal val lafManager: LafManager
        get() = LafManager.getInstance()

    internal val themeUpdateScheduler: ThemeUpdateScheduler
        get() = service<ThemeUpdateScheduler>()

    internal val settings: Settings
        get() = Settings.getInstance()

    override fun appFrameCreated(commandLineArgs: List<String?>) {
        ApplicationManager.getApplication().invokeLater {
            updateThemeByTime()
            themeUpdateScheduler.scheduleThemeUpdate()
        }
    }

    internal fun updateThemeByTime() {
        val targetTheme = if (LocalDateTime.now(CLOCK).isInDarkThemeTime()) settings.darkTheme else settings.lightTheme

        println(targetTheme)
        val theme = themeByNameOrDefault(targetTheme) ?: return
        QuickChangeLookAndFeel.switchLafAndUpdateUI(lafManager, theme, false)
    }

    internal fun themeByNameOrDefault(name: String): UIThemeLookAndFeelInfo? {
        return lafManager.installedThemes.firstOrNull { it.name == name } ?: lafManager.defaultDarkLaf
    }

    @Service
    internal class ThemeUpdateScheduler(private val coroutineScope: CoroutineScope) {
        private var job: Job? = null

        fun scheduleThemeUpdate() {
            job?.cancel()

            job = coroutineScope.launch {
                delay(secondsUntilThemeChange())
                withContext(Dispatchers.EDT) {
                    updateThemeByTime()
                    // TODO scheduleThemeUpdate()
                }
            }
        }
    }
}