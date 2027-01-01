pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }

    val kotlinVersion = providers.gradleProperty("kotlinVersion").get()

    plugins {
        kotlin("jvm") version kotlinVersion
    }
}

rootProject.name = "highd-kotlin-swing"
