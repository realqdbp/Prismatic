package codes.qdbp.prismatic.settings

import codes.qdbp.prismatic.DEFAULT_TIME_FOR_DARK_THEME_END
import codes.qdbp.prismatic.DEFAULT_TIME_FOR_DARK_THEME_START
import com.intellij.openapi.components.*
import com.intellij.util.xmlb.annotations.Property
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.text.split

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

    fun darkStartAsLocalDateTime(): LocalDateTime = LocalDateTime.of(LocalDate.now(), timeForDarkThemeStart.toLocalTime())

    fun darkEndAsLocalDateTime(): LocalDateTime {
        val darkEnd = timeForDarkThemeEnd.toLocalTime()
        return if (darkEnd.isBefore(timeForDarkThemeStart.toLocalTime())) {
            LocalDateTime.of(LocalDate.now().plusDays(1), darkEnd)
        } else LocalDateTime.of(LocalDate.now(), darkEnd)
    }
}

internal data class SettingsState(
    @JvmField @Property val timeForDarkThemeStart: String = DEFAULT_TIME_FOR_DARK_THEME_START,
    @JvmField @Property val timeForDarkThemeEnd: String = DEFAULT_TIME_FOR_DARK_THEME_END,
    @JvmField @Property val lightTheme: String = "",
    @JvmField @Property val darkTheme: String = "",
)


private fun String.asTimeString(): String {
    return try {
        val parts = this.split(":")
        String.format("%02d:%02d", parts[0].toIntOrZero(), parts[1].toIntOrZero())
    } catch (_: Exception) { "00:00" }
}

private fun String.toLocalTime(): LocalTime {
    return try {
        val parts = this.split(":")
        LocalTime.of(parts[0].toIntOrZero(), parts[1].toIntOrZero())
    } catch (_: Exception) { LocalTime.of(0, 0) }
}

private fun String.toIntOrZero() = this.toIntOrNull() ?: 0