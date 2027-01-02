plugins {
    kotlin("multiplatform") version "2.1.21"
    id("org.jetbrains.compose") version "1.8.2"
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.21"
}
kotlin {
    compilerOptions { freeCompilerArgs.add("-Xnon-local-break-continue") }
    listOf(iosArm64(), iosSimulatorArm64()).forEach {
        it.binaries.framework { baseName = "Lumen"; isStatic = true }
    }
    sourceSets.commonMain.dependencies {
        implementation(compose.runtime); implementation(compose.foundation)
        implementation(compose.material3); implementation(compose.materialIconsExtended)
        implementation(compose.components.resources)
    }
}
compose.resources { packageOfResClass = "lumen.res" }
