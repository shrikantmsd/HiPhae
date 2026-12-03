package com.colab.hiphae.core.data
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable
@Serializable data class FamilyDto(val id:String,val name:String)
@Serializable private data class NewFamily(val name:String,val created_by:String)
class HiPhaeRepository {
 private val db get() = SupabaseProvider.client
 suspend fun signIn(email:String,password:String) { db.auth.signInWith(Email) { this.email=email.trim(); this.password=password } }
 suspend fun signUp(email:String,password:String) { db.auth.signUpWith(Email) { this.email=email.trim(); this.password=password } }
 suspend fun signOut() = db.auth.signOut()
 fun currentUserId():String? = db.auth.currentSessionOrNull()?.user?.id
 suspend fun createFamily(name:String) {
  val user=currentUserId() ?: error("Session expired. Sign in again.")
  db.from("families").insert(NewFamily(name.trim(),user))
 }
 suspend fun families():List<FamilyDto> = db.from("families").select().decodeList<FamilyDto>()
}
