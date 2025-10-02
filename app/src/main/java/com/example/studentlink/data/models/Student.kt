package com.example.studentlink.data.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Pattern

/**
 * Modelo de datos para representar un Estudiante (Usuario)
 * ACTUALIZADO: Para coincidir con la estructura real de la base de datos
 */
@Serializable
@OptIn(kotlinx.serialization.InternalSerializationApi::class)
data class Student(
    val id: Long? = null,
    val nombre: String,

    @SerialName("email")
    val email: String, // CORREGIDO: No puede ser null según la BD

    @SerialName("telefono")
    val telefono: String,

    @SerialName("foto_url")
    val fotoUrl: String? = null,

    @SerialName("creado_en")
    val creadoEn: String? = null // Supabase devuelve timestamps como String
) {
    // Propiedades computadas para compatibilidad
    val fullName: String
        get() = nombre

    val phone: String
        get() = telefono

    val photoUrl: String?
        get() = fotoUrl

    /**
     * Propiedad computada para compatibilidad con código existente.
     * Maneja diferentes formatos de fecha de Supabase.
     */
    val createdAt: Long
        get() = try {
            when {
                creadoEn == null -> System.currentTimeMillis()
                creadoEn.matches(Regex("\\d+")) -> creadoEn.toLong()
                else -> {
                    try {
                        val formats = arrayOf(
                            "yyyy-MM-dd'T'HH:mm:ss.SSSSSSX",
                            "yyyy-MM-dd'T'HH:mm:ssX",
                            "yyyy-MM-dd HH:mm:ss",
                            "yyyy-MM-dd"
                        )

                        var parsedDate: Date? = null
                        for (format in formats) {
                            try {
                                val sdf = SimpleDateFormat(format, Locale.getDefault())
                                sdf.timeZone = TimeZone.getTimeZone("UTC")
                                parsedDate = sdf.parse(creadoEn)
                                if (parsedDate != null) break
                            } catch (e: Exception) {
                                // Continuar con el siguiente formato
                            }
                        }
                        parsedDate?.time ?: System.currentTimeMillis()
                    } catch (e: Exception) {
                        System.currentTimeMillis()
                    }
                }
            }
        } catch (e: Exception) {
            System.currentTimeMillis()
        }

    // Companion Object para funciones de utilidad
    companion object {
        private val EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$"
        )
        private val PHONE_PATTERN = Pattern.compile(
            "^[+]?[0-9]{8,15}$"
        )

        fun isValidEmail(email: String): Boolean = email.isNotBlank() && EMAIL_PATTERN.matcher(email).matches()

        fun isValidPhone(phone: String): Boolean = phone.isNotBlank() && PHONE_PATTERN.matcher(phone).matches()

        /**
         * Constructor auxiliar para el repositorio
         */
        fun fromEnglishFields(
            id: Long? = null,
            fullName: String,
            email: String, // CORREGIDO: No puede ser null
            phone: String,
            photoUrl: String? = null,
            createdAt: String? = null
        ): Student {
            return Student(
                id = id,
                nombre = fullName,
                email = email,
                telefono = phone,
                fotoUrl = photoUrl,
                creadoEn = createdAt
            )
        }

        /**
         * Crea un estudiante de prueba para desarrollo
         */
        fun createTestStudent(): Student {
            return Student(
                id = 1,
                nombre = "Estudiante de Prueba",
                email = "test@example.com", // CORREGIDO: No puede ser null
                telefono = "+1234567890",
                fotoUrl = null,
                creadoEn = System.currentTimeMillis().toString()
            )
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Student

        if (id != other.id) return false
        if (nombre != other.nombre) return false
        if (email != other.email) return false
        if (telefono != other.telefono) return false
        if (fotoUrl != other.fotoUrl) return false
        if (creadoEn != other.creadoEn) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id?.hashCode() ?: 0
        result = 31 * result + nombre.hashCode()
        result = 31 * result + email.hashCode() // CORREGIDO: No necesita safe call
        result = 31 * result + telefono.hashCode()
        result = 31 * result + (fotoUrl?.hashCode() ?: 0)
        result = 31 * result + (creadoEn?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "Student(id=$id, nombre='$nombre', email='$email', telefono='$telefono', fotoUrl=$fotoUrl, creadoEn=$creadoEn)"
    }
}

/**
 * Extensión para obtener las iniciales (útil para avatares)
 */
@OptIn(kotlinx.serialization.InternalSerializationApi::class)
fun Student.getInitials(): String {
    return if (nombre.isNotBlank()) {
        nombre.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.firstOrNull()?.toString() ?: "" }
            .uppercase()
    } else {
        "E"
    }
}

/**
 * Extensión para verificar si es un estudiante nuevo (sin ID)
 */
@OptIn(kotlinx.serialization.InternalSerializationApi::class)
fun Student.isNew(): Boolean {
    return id == null
}

/**
 * Extensión para formatear el teléfono (ejemplo: 1234-5678)
 */
@OptIn(kotlinx.serialization.InternalSerializationApi::class)
fun Student.getFormattedPhone(): String {
    val cleanPhone = telefono.replace(Regex("[^\\d+]"), "")
    return when {
        cleanPhone.startsWith("+") && cleanPhone.length == 12 ->
            "+${cleanPhone.substring(1,4)} ${cleanPhone.substring(4,7)}-${cleanPhone.substring(7)}"
        cleanPhone.length == 10 ->
            "(${cleanPhone.substring(0,3)}) ${cleanPhone.substring(3,6)}-${cleanPhone.substring(6)}"
        cleanPhone.length == 8 ->
            "${cleanPhone.substring(0,4)}-${cleanPhone.substring(4)}"
        else -> telefono
    }
}

/**
 * Extensión para formatear la fecha de creación
 * Maneja múltiples formatos de fecha de Supabase
 */
@OptIn(kotlinx.serialization.InternalSerializationApi::class)
fun Student.getFormattedCreatedAt(): String {
    return try {
        if (creadoEn.isNullOrBlank()) {
            "Fecha no disponible"
        } else {
            val dateFormats = listOf(
                "yyyy-MM-dd'T'HH:mm:ss.SSSSSSX",
                "yyyy-MM-dd'T'HH:mm:ssX",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd"
            )

            var formattedDate: String? = null
            for (format in dateFormats) {
                try {
                    val sdf = SimpleDateFormat(format, Locale.getDefault())
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                    val date = sdf.parse(creadoEn)
                    if (date != null) {
                        val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                        formattedDate = outputFormat.format(date)
                        break
                    }
                } catch (e: Exception) {
                    // Continuar con el siguiente formato
                }
            }
            formattedDate ?: creadoEn
        }
    } catch (e: Exception) {
        "Fecha no disponible"
    }
}

/**
 * Extensión para debug - muestra toda la información del estudiante
 */
@OptIn(kotlinx.serialization.InternalSerializationApi::class)
fun Student.debugInfo(): String {
    return """
        Student Debug Info:
        ID: $id
        Nombre: $nombre
        Email: $email
        Teléfono: $telefono
        Foto URL: $fotoUrl
        Creado En: $creadoEn
        Created At (long): $createdAt
        Formatted Created At: ${getFormattedCreatedAt()}
        Is Valid: ${isValid()}
        Is New: ${isNew()}
    """.trimIndent()
}

/**
 * Extensión para verificar si el estudiante tiene datos válidos
 */
@OptIn(kotlinx.serialization.InternalSerializationApi::class)
fun Student.isValid(): Boolean {
    return nombre.isNotBlank() &&
            nombre.length >= 2 &&
            telefono.isNotBlank() &&
            Student.isValidPhone(telefono) &&
            email.isNotBlank() && // CORREGIDO: Email no puede estar vacío
            Student.isValidEmail(email)
}

/**
 * Extensión para obtener un resumen del estudiante
 */
@OptIn(kotlinx.serialization.InternalSerializationApi::class)
fun Student.getSummary(): String {
    return "$nombre - $email - ${getFormattedPhone()}" // CORREGIDO: Email no puede ser null
}

/**
 * Extensión para validación de campos individuales
 */
@OptIn(kotlinx.serialization.InternalSerializationApi::class)
fun Student.validateFields(): Map<String, String> {
    val errors = mutableMapOf<String, String>()

    if (nombre.isBlank()) {
        errors["nombre"] = "El nombre es requerido"
    } else if (nombre.length < 2) {
        errors["nombre"] = "El nombre debe tener al menos 2 caracteres"
    }

    if (telefono.isBlank()) {
        errors["telefono"] = "El teléfono es requerido"
    } else if (!Student.isValidPhone(telefono)) {
        errors["telefono"] = "Formato de teléfono inválido"
    }

    if (email.isBlank()) {
        errors["email"] = "El email es requerido" // CORREGIDO: Email es obligatorio
    } else if (!Student.isValidEmail(email)) {
        errors["email"] = "Formato de email inválido"
    }

    return errors
}