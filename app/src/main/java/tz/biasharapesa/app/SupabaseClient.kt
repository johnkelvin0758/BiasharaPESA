package tz.biasharapesa.app

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json

val supabase = createSupabaseClient(
    supabaseUrl = SupabaseConfig.SUPABASE_URL,
    supabaseKey = SupabaseConfig.SUPABASE_KEY
) {
    defaultSerializer = KotlinXSerializer(
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            explicitNulls = false
            coerceInputValues = true
        }
    )
    install(Postgrest)
    install(Auth) {
        // Kiungo cha kuthibitisha email (biasharapesa://login-callback) kirudishe mtumiaji ndani ya app
        scheme = "biasharapesa"
        host = "login-callback"
    }
}
