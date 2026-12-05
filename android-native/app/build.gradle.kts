plugins {
 id("com.android.application")
 id("org.jetbrains.kotlin.android")
 id("org.jetbrains.kotlin.plugin.compose")
 id("org.jetbrains.kotlin.plugin.serialization")
}
android {
 namespace = "com.colab.hiphae"
 compileSdk = 36
 compileOptions {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
 }
 kotlinOptions {
  jvmTarget = "17"
 }
 defaultConfig {
  applicationId = "com.colab.hiphae"
  minSdk = 26
  targetSdk = 36
  versionCode = 1
  versionName = "0.1.0"
  testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  buildConfigField("String", "SUPABASE_URL", "\""+(providers.gradleProperty("SUPABASE_URL").orNull ?: "")+"\"")
  buildConfigField("String", "SUPABASE_PUBLISHABLE_KEY", "\""+(providers.gradleProperty("SUPABASE_PUBLISHABLE_KEY").orNull ?: "")+"\"")
 }
 buildFeatures { compose = true; buildConfig = true }
}
dependencies {
 implementation(platform("androidx.compose:compose-bom:2025.12.00"))
 implementation("androidx.activity:activity-compose:1.12.1")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.ui:ui-tooling-preview")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.material:material-icons-extended")
 implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
 implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
 implementation("androidx.navigation:navigation-compose:2.9.6")
 implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
 implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
 implementation(platform("io.github.jan-tennert.supabase:bom:3.5.0"))
 implementation("io.github.jan-tennert.supabase:auth-kt")
 implementation("io.github.jan-tennert.supabase:postgrest-kt")
 implementation("io.ktor:ktor-client-android:3.0.3")
 testImplementation("junit:junit:4.13.2")
 debugImplementation("androidx.compose.ui:ui-tooling")
}
