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
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit.SECONDS
import kotlin.time.Duration.Companion.seconds


internal const val DEFAULT_TIME_FOR_DARK_THEME_START = "18:00"
internal const val DEFAULT_TIME_FOR_DARK_THEME_END = "06:00"

internal object PluginManager : AppLifecycleListener {

    val lafManager: LafManager
        get() = LafManager.getInstance()

    val themeUpdateScheduler: ThemeUpdateScheduler
        get() = service<ThemeUpdateScheduler>()

    val settings: Settings
        get() = Settings.getInstance()

    override fun appFrameCreated(commandLineArgs: List<String?>) {
        ApplicationManager.getApplication().invokeLater {
            updateThemeByTime()
            themeUpdateScheduler.scheduleThemeUpdate()
        }
    }

    internal fun updateThemeByTime() {
        val targetTheme = if (LocalDateTime.now().isInDarkThemeTime()) settings.darkTheme else settings.lightTheme

        val theme = themeByNameOrDefault(targetTheme) ?: return
        QuickChangeLookAndFeel.switchLafAndUpdateUI(lafManager, theme, false)
    }

    internal fun themeByNameOrDefault(name: String): UIThemeLookAndFeelInfo? {
        return lafManager.installedThemes.firstOrNull { it.name == name } ?: lafManager.defaultDarkLaf
    }

    private fun LocalDateTime.isInDarkThemeTime(): Boolean {
        // isAfter/isBefore are not inclusive, therefore pad start/end times with 1 minute
        val darkStart = settings.darkStartAsLocalDateTime().minusMinutes(1)
        val darkEnd = settings.darkEndAsLocalDateTime().plusMinutes(1)

        return this.isBetween(darkStart, darkEnd) || this.isBetween(darkStart.minusDays(1), darkEnd.minusDays(1))
    }

    private fun LocalDateTime.isBetween(start: LocalDateTime, end: LocalDateTime) = this.isAfter(start) && this.isBefore(end)

    @Service
    internal class ThemeUpdateScheduler(private val coroutineScope: CoroutineScope) {
        private var job: Job? = null

        fun scheduleThemeUpdate() {
            job?.cancel()

            val darkStart = settings.darkStartAsLocalDateTime()
            val darkEnd = settings.darkEndAsLocalDateTime()

            // Because the DarkTheme times are inclusive, the theme switch needs to take that into account
            // When calculating the time for the next theme switch, we need to take the inclusiveness into account.
            // If we are coming into the darkTheme zone, we need to have inclusiveness
            // If we are currently in the darkTheme zone, and the next switch happens to be to lightTheme, we don't have inclusiveness
            // Therefore, the switch happens either exactly at the time, or with one minute of delay
            val now = LocalDateTime.now()
            val timeUntilThemeChange = maxOf(
                SECONDS.between(now, darkStart),
                SECONDS.between(now, darkEnd.plusSeconds(61))
            )

            job = coroutineScope.launch {
                delay(timeUntilThemeChange.seconds)
                withContext(Dispatchers.EDT) { updateThemeByTime() }
            }
        }
    }
}