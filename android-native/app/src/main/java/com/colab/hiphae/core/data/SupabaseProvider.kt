package com.colab.hiphae.core.data
import com.colab.hiphae.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
object SupabaseProvider {
 val configured get() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_PUBLISHABLE_KEY.isNotBlank()
 val client by lazy {
  require(configured) { "Configure SUPABASE_URL and SUPABASE_PUBLISHABLE_KEY in ~/.gradle/gradle.properties." }
  createSupabaseClient(supabaseUrl=BuildConfig.SUPABASE_URL,supabaseKey=BuildConfig.SUPABASE_PUBLISHABLE_KEY) {
   install(Auth) { alwaysAutoRefresh = true }
   install(Postgrest)
  }
 }
}
