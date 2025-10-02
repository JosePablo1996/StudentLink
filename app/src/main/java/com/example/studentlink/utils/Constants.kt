// region API Configuration
object API {
    // URL actualizada con barra final
    const val BASE_URL = "https://studentmgmt-fastapi.onrender.com/"
    const val TIMEOUT_SECONDS = 30L

    // Endpoints - ACTUALIZADOS con la estructura real de tu API
    object Endpoints {
        const val STUDENTS = "api/usuarios"
        const val STUDENT_BY_ID = "api/usuarios/{id}"
        const val CREATE_STUDENT = "api/usuarios"
        const val UPDATE_STUDENT = "api/usuarios/{id}"
        const val DELETE_STUDENT = "api/usuarios/{id}"
    }

    // Headers
    object Headers {
        const val CONTENT_TYPE = "Content-Type"
        const val APPLICATION_JSON = "application/json"
        const val MULTIPART_FORM = "multipart/form-data"
    }

    // Parámetros para formularios multipart
    object FormFields {
        const val NOMBRE = "nombre"
        const val EMAIL = "email"
        const val TELEFONO = "telefono"
        const val FOTO = "foto"
    }
}
// endregion