plugins {
    kotlin("jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

val composeVersion = project.property("composeVersion") as String

val macrofocusVersion = project.property("macrofocusVersion") as String
val composeMaterial3Version = project.property("composeMaterial3Version") as String

repositories {
    // The libraries of Macrofocus (TreeMap, High-D, TrendDisplay, CartoPlot and their dependencies)
    maven("https://maven.macrofocus.com/releases")
    mavenCentral()
    google()
}

dependencies {
    implementation("org.jetbrains.compose.desktop:desktop:$composeVersion")
    implementation("org.jetbrains.compose.material3:material3:$composeMaterial3Version")

    // High-D, and the libraries its API uses: molap (data frames), mkui and mkui-molap (user interface, visual state),
    // filters (axes) and common (selections)
    implementation("io.highd:highd:$macrofocusVersion")
    implementation("org.molap:molap:$macrofocusVersion")
    implementation("org.mkui:mkui:$macrofocusVersion")
    implementation("org.mkui:mkui-molap:$macrofocusVersion")
    implementation("org.mkui:mkui-filter:$macrofocusVersion")
    implementation("org.macrofocus:macrofocus-common:$macrofocusVersion")
}

compose.desktop {
    application {
        mainClass = "DemoKt"
    }
}
