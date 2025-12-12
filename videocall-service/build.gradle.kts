plugins {
  alias(libs.plugins.android.library)
  alias(libs.plugins.kotlin.android)
  alias(libs.plugins.devtools.ksp)
  alias(libs.plugins.kotlin.compose)

  // plugin publikasi Maven
  `maven-publish`
}

android {
  namespace = "com.neo.videocall_service"
  compileSdk = 36

  defaultConfig {
    minSdk = 24

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    consumerProguardFiles("consumer-rules.pro")
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  kotlinOptions {
    jvmTarget = "17"
  }
  buildFeatures {
    compose = true
  }
}

publishing {
  publications {
    create<MavenPublication>("release") {
      // Format yang digunakan JitPack: com.github.[User]:[Repo]:[Versi Tag]
      groupId = "com.github.kharozim"
      artifactId = "neocall"
      version = "1.0.0"

      // Ini akan mengambil komponen 'release' yang berisi AAR yang di-generate Android
      afterEvaluate {
        from(components["release"])
      }
    }
  }
}

dependencies {

  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.appcompat)
  implementation(libs.material)
  testImplementation(libs.junit)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.espresso.core)

  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.agora.full.sdk)
  implementation(libs.retrofit)
  implementation(platform(libs.okhttp.bom))
  implementation(libs.okhttp)
  implementation(libs.logging.interceptor)
  implementation(libs.converter.gson)

  // chucker
  debugImplementation(libs.library)
  releaseImplementation(libs.library.no.op)
}