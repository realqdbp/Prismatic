package codes.qdbp.prismatic.settings

import codes.qdbp.prismatic.PluginManager
import codes.qdbp.prismatic.PluginManager.themeByNameOrDefault
import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.dsl.builder.bindItem
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.panel

internal class SettingsConfigurable : BoundConfigurable("Prismatic") {

    override fun createPanel(): DialogPanel {
        val settings = PluginManager.settings

        return panel {
            group("Time in which a Dark Theme should be used") {
                row {
                    label("From:")
                    textField().bindText(settings::timeForDarkThemeStart)

                    label("To:")
                    textField().bindText(settings::timeForDarkThemeEnd)
                }
            }

            group("Themes that should be used") {
                val themes = PluginManager.lafManager.installedThemes.map { it.name }.toList()
                row {
                    label("Light:")
                    comboBox(themes)
                        .bindItem(
                            getter = { themeByNameOrDefault(settings.lightTheme)?.name },
                            setter = { settings.lightTheme = it ?: "" }
                        )

                    label("Dark:")
                    comboBox(themes)
                        .bindItem(
                            getter = { themeByNameOrDefault(settings.darkTheme)?.name },
                            setter = { settings.darkTheme = it ?: "" }
                        )
                }
            }

            onApply {
                PluginManager.updateThemeByTime()
                PluginManager.themeUpdateScheduler.scheduleThemeUpdate()
            }
        }
    }
}