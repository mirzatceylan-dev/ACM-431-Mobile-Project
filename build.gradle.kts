// Top-level build file where you can add configuration options common to all sub-projects/modules.

// AGP 9'un yerleşik Kotlin'i varsayılan olarak Kotlin 2.2.10 derleyicisini kullanır.
// Firebase BoM 35 kütüphaneleri Kotlin 2.4 ile derlendi; 2.2 derleyicisi bunları okuyamıyor.
// Kotlin 2.3.x hem Firebase'i (bir üst sürümü okuyabilir) hem de Hilt 2.59'un desteklediği
// metadata sürümünü (en fazla 2.3) karşılar. Hilt, Kotlin 2.4 metadata'sını destekleyince 2.4'e geçilebilir.
// Bkz. https://developer.android.com/build/migrate-to-built-in-kotlin
buildscript {
    dependencies {
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.google.services) apply false
}