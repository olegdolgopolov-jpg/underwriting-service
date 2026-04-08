rootProject.name = "template-service"

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        google()
        maven {
            name = "Commons"
            url = uri("https://maven.pkg.github.com/huspy/commons")
            credentials {
                username = System.getenv("GIT_USERNAME")
                password = System.getenv("GIT_PASSWORD")
            }
        }
    }
}

pluginManagement {
    val kotlinVersion: String by settings
    val springBootVersion: String by settings
    val ktlintPluginVersion: String by settings
    val jibPluginVersion: String by settings
    val sonarqubePluginVersion: String by settings

    plugins {
        id("org.jetbrains.kotlin.jvm") version kotlinVersion
        id("org.jetbrains.kotlin.plugin.serialization") version kotlinVersion
        id("org.jetbrains.kotlin.plugin.noarg") version kotlinVersion
        id("org.jetbrains.kotlin.plugin.spring") version kotlinVersion
        id("org.springframework.boot") version springBootVersion
        id("org.sonarqube") version sonarqubePluginVersion
        id("org.jlleitschuh.gradle.ktlint") version ktlintPluginVersion
        id("com.google.cloud.tools.jib") version jibPluginVersion
    }
}

include(
    "application",
    "core",
    "web",
)

// Dynamically include all infra modules
file("infra").listFiles().forEach { file ->
    if (file.isDirectory() && file.name.startsWith(".") == false) {
        include("infra:${file.name}")
    }
}
