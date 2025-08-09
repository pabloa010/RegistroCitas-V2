// Project-level build.gradle.kts
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.google.gms:google-services:4.4.2")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.10") // Updated to 1.9.10
        classpath("com.android.tools.build:gradle:8.12.0")
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}