plugins {
    // Android
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false

    // Kotlin
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.ktfmt) apply false
}

tasks.register("clean", Delete::class) {
    description = "Delete all generated files"
    delete(layout.buildDirectory)
}

tasks.register("verify") {
    group = "verification"
    description = "Runs formatting, Detekt, unit tests, Android Lint, and androidTest compilation."
    dependsOn(
        ":app:ktfmtCheck",
        ":app:detektDebug",
        ":app:detektDebugUnitTest",
        ":app:testDebugUnitTest",
        ":app:lintDebug",
        ":app:compileDebugAndroidTestKotlin",
    )
}
