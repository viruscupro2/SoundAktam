plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.pc2phonemic"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.pc2phonemic"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "1.0"
    }
}
