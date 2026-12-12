package codes.qdbp.prismatic.settings

import codes.qdbp.prismatic.DEFAULT_TIME_FOR_DARK_THEME_END
import codes.qdbp.prismatic.DEFAULT_TIME_FOR_DARK_THEME_START
import codes.qdbp.prismatic.asTimeString
import codes.qdbp.prismatic.toLocalTime
import com.intellij.openapi.components.*
import com.intellij.util.xmlb.annotations.Property
import java.time.LocalDateTime


@Service
@State(name = "Settings", storages = [Storage("PrismaticSettings.xml")])
internal class Settings : SerializablePersistentStateComponent<SettingsState>(SettingsState()) {
    companion object {
        fun getInstance(): Settings = service()
    }

    var timeForDarkThemeStart: String
        get() = state.timeForDarkThemeStart.asTimeString()
        set(value) {
            updateState { it.copy(timeForDarkThemeStart = value.asTimeString()) }
        }

    var timeForDarkThemeEnd: String
        get() = state.timeForDarkThemeEnd.asTimeString()
        set(value) {
            updateState { it.copy(timeForDarkThemeEnd = value.asTimeString()) }
        }

    var lightTheme: String
        get() = state.lightTheme
        set(value) {
            updateState { it.copy(lightTheme = value) }
        }

    var darkTheme: String
        get() = state.darkTheme
        set(value) {
            updateState { it.copy(darkTheme = value) }
        }

    fun darkZone(now: LocalDateTime): Pair<LocalDateTime, LocalDateTime> {
        val darkStart = timeForDarkThemeStart.toLocalTime()
        val darkEnd = timeForDarkThemeEnd.toLocalTime()
        val crossesMidnight = darkEnd.isBefore(darkStart)
        val nowTime = now.toLocalTime()
        val nowDate = now.toLocalDate()

        return when (crossesMidnight) {
            false -> Pair(
                LocalDateTime.of(nowDate, darkStart),
                LocalDateTime.of(nowDate, darkEnd)
            )

            true if nowTime.isBefore(darkStart) -> Pair(
                LocalDateTime.of(nowDate.minusDays(1), darkStart),
                LocalDateTime.of(nowDate, darkEnd)
            )

            else -> Pair(
                LocalDateTime.of(nowDate, darkStart),
                LocalDateTime.of(nowDate.plusDays(1), darkEnd)
            )
        }
    }
}

internal data class SettingsState(
    @JvmField @Property val timeForDarkThemeStart: String = DEFAULT_TIME_FOR_DARK_THEME_START,
    @JvmField @Property val timeForDarkThemeEnd: String = DEFAULT_TIME_FOR_DARK_THEME_END,
    @JvmField @Property val lightTheme: String = "",
    @JvmField @Property val darkTheme: String = "",
)