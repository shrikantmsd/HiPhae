package com.colab.hiphae
import org.junit.Assert.*
import org.junit.Test
class AuthValidationTest {
 private fun valid(email:String,password:String)=email.trim().contains("@") && password.length>=8
 @Test fun acceptsValidCredentials(){assertTrue(valid("member@example.com","strongpass1"))}
 @Test fun rejectsInvalidEmail(){assertFalse(valid("not-an-email","strongpass1"))}
 @Test fun rejectsShortPassword(){assertFalse(valid("member@example.com","short"))}
}
