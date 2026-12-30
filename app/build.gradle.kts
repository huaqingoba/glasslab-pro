plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.glasslab.pro"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.glasslab.pro"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release { isMinifyEnabled = false }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }
}

dependencies {
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.compose.runtime:runtime:1.13.0")
    implementation("androidx.compose.foundation:foundation:1.13.0")
    implementation("androidx.compose.ui:ui:1.13.0")
    implementation("androidx.compose.material3:material3:1.5.0")

    // 材质：Haze 2
    implementation("dev.chrisbanes.haze:haze:2.3.0")
    implementation("dev.chrisbanes.haze:haze-blur:2.3.0")
    implementation("dev.chrisbanes.haze:haze-blur-materials:2.3.0")
    implementation("dev.chrisbanes.haze:haze-glass:2.3.0")

    // 组件 / 皮肤：Miuix
    implementation("top.yukonga.miuix.kmp:miuix-ui-android:0.9.5-rc08")
    implementation("top.yukonga.miuix.kmp:miuix-material-android:0.9.5-rc08")
    implementation("top.yukonga.miuix.kmp:miuix-preference-android:0.9.5-rc08")

    // 多皮肤：Mochi
    implementation("io.github.feice11:mochi-compose:0.8.8")
    implementation("io.github.feice11:mochi-ios:0.8.8")
    implementation("io.github.feice11:mochi-nothing:0.8.8")
    implementation("io.github.feice11:mochi-m3:0.8.8")

    // 拖拽排序
    implementation("sh.calvin.reorderable:reorderable:3.1.0")
}
