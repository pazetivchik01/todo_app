// Top-level build file
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.8.0") // Обновлено до 8.8.0
        classpath("com.google.gms:google-services:4.4.3")
    }
}

plugins {
    id("com.android.application") version "8.8.0" apply false // Обновлено до 8.8.0
    id("com.android.library") version "8.8.0" apply false     // Обновлено до 8.8.0
}
