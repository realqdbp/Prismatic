import org.jetbrains.changelog.Changelog
import org.jetbrains.intellij.platform.gradle.TestFrameworkType

val versionProvider = providers.provider { project.version.toString() }

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.changelog")
    id("org.jetbrains.intellij.platform")
}

dependencies {
    testImplementation(libs.junit)
    testImplementation(libs.mockk)

    intellijPlatform {
        intellijIdea("2026.2.4")
        testFramework(TestFrameworkType.Platform)
    }
}

intellijPlatform {
    signing {
        privateKey = providers.fileContents(
            layout.projectDirectory.file(providers.environmentVariable("INTELLIJ_PRISMATIC_PRIVATE_KEY"))
        ).asText

        password = providers.environmentVariable("INTELLIJ_PRISMATIC_PRIVATE_KEY_PASSWORD")

        certificateChain = providers.fileContents(
            layout.projectDirectory.file(providers.environmentVariable("INTELLIJ_PRISMATIC_CERTIFICATE_CHAIN"))
        ).asText
    }

    publishing {
        token = providers.environmentVariable("INTELLIJ_PUBLISH_TOKEN")
    }

    pluginConfiguration {
        changeNotes = provider {
            changelog.getOrNull(versionProvider.get())?.let {
                changelog.renderItem(it, Changelog.OutputType.HTML)
            } ?: ""
        }
    }
}

changelog {
    version = versionProvider.get()
    path = file("CHANGELOG.md").path
    groups = listOf("Added", "Changed", "Removed", "Fixed")
    repositoryUrl = "https://github.com/realqdbp/Prismatic"
    itemPrefix = "-"
}