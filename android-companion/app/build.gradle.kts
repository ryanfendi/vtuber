plugins {
  id("com.android.application")
  id("org.jetbrains.kotlin.android")
}
android {
  namespace = "id.webp.pngtuberstreamer"
  compileSdk = 35
  defaultConfig {
    applicationId = "id.webp.pngtuberstreamer"
    minSdk = 26
    targetSdk = 35
    versionCode = 1
    versionName = "0.1.0"
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  kotlinOptions { jvmTarget = "17" }
}
configurations.configureEach {
  resolutionStrategy.force(
    "org.jetbrains.kotlin:kotlin-stdlib:2.2.21",
    "org.jetbrains.kotlin:kotlin-stdlib-jdk7:2.2.21",
    "org.jetbrains.kotlin:kotlin-stdlib-jdk8:2.2.21"
  )
}
dependencies {
  implementation("com.github.pedroSG94.RootEncoder:library:2.8.2")
  implementation("androidx.core:core-ktx:1.15.0")
  implementation("androidx.activity:activity-ktx:1.10.0")
  implementation("androidx.appcompat:appcompat:1.7.0")
}
