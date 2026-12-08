import org.jetbrains.intellij.platform.gradle.TestFrameworkType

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
        privateKey = providers.environmentVariable("INTELLIJ_PRISMATIC_PRIVATE_KEY")
        password = providers.environmentVariable("INTELLIJ_PRISMATIC_PRIVATE_KEY_PASSWORD")
        certificateChain = providers.environmentVariable("INTELLIJ_PRISMATIC_CERTIFICATE_CHAIN")
    }
}