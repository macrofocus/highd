plugins {
    id("org.openjfx.javafxplugin") version "0.1.0"
    application
}

tasks.compileJava {
    options.release.set(17)
}

repositories {
    // The libraries of Macrofocus (TreeMap, High-D, TrendDisplay, CartoPlot and their dependencies)
    maven("https://maven.macrofocus.com/releases")
    mavenCentral()
    google()
}

javafx {
    version = project.property("javaFxVersion") as String
    modules("javafx.graphics", "javafx.controls")
}

// Picks the javafx variants of the libraries of Macrofocus, which also have those of Compose, Android and the browser
val frameworkAttribute = Attribute.of("mkui", String::class.java)
configurations.all {
    attributes.attribute(frameworkAttribute, "javafx")
}

dependencies {
    // High-D, and the libraries its API uses: molap (data frames), mkui and mkui-molap (user interface, visual state),
    // filters (axes) and common (selections)
    val macrofocusVersion = project.property("macrofocusVersion") as String
    implementation("io.highd:highd-javafx:$macrofocusVersion")
    implementation("org.molap:molap:$macrofocusVersion")
    implementation("org.mkui:mkui-javafx:$macrofocusVersion")
    implementation("org.mkui:mkui-molap-javafx:$macrofocusVersion")
    implementation("org.mkui:mkui-filter-javafx:$macrofocusVersion")
    implementation("org.macrofocus:macrofocus-common:$macrofocusVersion")
}

application {
    mainClass.set("Demo")
}

// Compose, which the libraries use, comes as two jars named runtime-desktop, of which that of JetBrains is empty: the
// distribution takes the other
distributions.main {
    contents {
        exclude { "org.jetbrains.compose.runtime" in it.file.path }
    }
}
