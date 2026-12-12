import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.aboutLibraries)
    alias(libs.plugins.serialization)
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.lifecycle.compose)
            implementation(libs.serialization.json)
        }
    }
}

aboutLibraries {
    export {
        outputFile = file("src/commonMain/composeResources/files/aboutlibraries.json")
    }
}

val updateLoaderSize by tasks.registering {
    val distDir = layout.buildDirectory.dir("dist/wasmJs/productionExecutable")

    doLast {
        val dist = distDir.get().asFile
        val xmlName = Regex("(mp|br|dmz)-default_16_(9|10)\\.xml")

        val total = dist.walkTopDown()
            .filter { it.isFile }
            .filter { file ->
                file.extension == "wasm" ||
                        xmlName.matches(file.name) ||
                        (file.parentFile.name == "font" && file.name.startsWith("Josefin", ignoreCase = true))
            }
            .sumOf { it.length() }

        val index = dist.resolve("index.html")
        val html = index.readText()
        val pattern = Regex("const TOTAL = [0-9_]+;")

        check(pattern.containsMatchIn(html)) {
            "Line 'const TOTAL = ...;' not found here: $index"
        }

        index.writeText(pattern.replace(html, "const TOTAL = $total;"))
        logger.lifecycle("Loader size: $total byte")
    }
}

tasks.matching { it.name == "wasmJsBrowserDistribution" }.configureEach {
    finalizedBy(updateLoaderSize)
}