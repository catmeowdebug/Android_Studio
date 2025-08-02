// Top of your project build.gradle.kts
buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.1.0")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.22")
    }
}

plugins {
    // This block should come AFTER the buildscript block
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
}