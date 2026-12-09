package tz.biasharapesa.app

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email

class AuthRepository {

    suspend fun signUp(
        email: String,
        password: String
    ) {
        supabase.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signIn(
        email: String,
        password: String
    ) {
        supabase.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    fun currentUserId(): String? {
        return supabase.auth.currentUserOrNull()?.id
    }

    fun isLoggedIn(): Boolean {
        return supabase.auth.currentUserOrNull() != null
    }

    suspend fun signOut() {
        supabase.auth.signOut()
    }
}
