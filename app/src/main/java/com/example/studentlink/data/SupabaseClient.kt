package com.example.studentlink.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import kotlinx.serialization.json.Json

object SupabaseManager {
    // Tus credenciales de Supabase
    private const val SUPABASE_URL = "https://icbsuzectmyzptjbotge.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImljYnN1emVjdG15enB0amJvdGdlIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTkxMzg5MjMsImV4cCI6MjA3NDcxNDkyM30.ViG4ALjQ8PWmVxqY8MhhLSGkGavbgJ_w41mlAoGHYTI"

    // Configurar Json para ignorar campos desconocidos
    private val jsonConfig = Json {
        ignoreUnknownKeys = true
    }

    // Cliente principal de Supabase
    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_ANON_KEY
    ) {
        defaultSerializer = io.github.jan.supabase.serializer.KotlinXSerializer(jsonConfig)
        install(Postgrest)
        install(Storage)
    }
}