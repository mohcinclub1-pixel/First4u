plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android { namespace = "xyz.first4u.tv"; compileSdk = 35
 defaultConfig { applicationId = "xyz.first4u.tv"; minSdk = 23; targetSdk = 35; versionCode = 2; versionName = "2.0-preview" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
dependencies {
 implementation("androidx.core:core-ktx:1.15.0")
 implementation("androidx.appcompat:appcompat:1.7.0")
 implementation("androidx.recyclerview:recyclerview:1.3.2")
 implementation("androidx.media3:media3-exoplayer:1.5.1")
 implementation("androidx.media3:media3-ui:1.5.1")
 implementation("androidx.media3:media3-exoplayer-hls:1.5.1")
 implementation("com.google.zxing:core:3.5.3")
}
