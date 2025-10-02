package com.example.studentlink.data.repository

import android.content.Context
import android.net.Uri
import com.example.studentlink.data.SupabaseManager
import com.example.studentlink.data.models.Student
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class StudentRepository(private val context: Context) {

    private val supabase = SupabaseManager.client

    // StateFlow para mantener el estado actual de los estudiantes
    private val _students = MutableStateFlow<List<Student>>(emptyList())
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    // Control de estado para evitar bucles
    private var isInitialLoad = true
    private var isLoadInProgress = false
    private var hasLoadedSuccessfully = false

    /**
     * Obtiene la lista de todos los estudiantes desde Supabase como Flow.
     * Este es el método principal que debe usar el ViewModel.
     */
    fun getStudents(): Flow<List<Student>> = _students.asStateFlow()

    /**
     * Obtiene el estado de carga
     */
    fun getLoadingState(): Flow<Boolean> = _isLoading.asStateFlow()

    /**
     * Obtiene el estado de error
     */
    fun getErrorState(): Flow<String?> = _error.asStateFlow()

    /**
     * Carga los estudiantes desde Supabase y actualiza el StateFlow
     */
    suspend fun loadStudents(forceRefresh: Boolean = false) {
        // Evitar múltiples cargas simultáneas
        if (isLoadInProgress && !forceRefresh) {
            println("⏸️ Carga ya en progreso, omitiendo...")
            return
        }

        // Si ya tenemos datos cargados exitosamente y no es un refresh forzado, no recargar
        if (hasLoadedSuccessfully && _students.value.isNotEmpty() && !forceRefresh) {
            println("⏸️ Datos ya cargados exitosamente, omitiendo carga...")
            return
        }

        try {
            isLoadInProgress = true
            _isLoading.value = true
            _error.value = null

            println("🔄 [REPOSITORY] Cargando estudiantes desde tabla 'usuarios'...")

            val studentsList = supabase
                .from("usuarios")
                .select(columns = Columns.list("*"))
                .decodeList<Student>()

            println("✅ [REPOSITORY] Estudiantes cargados: ${studentsList.size}")

            // DEBUG: Mostrar información de cada estudiante
            studentsList.forEachIndexed { index, student ->
                println("   📍 Estudiante ${index + 1}: ${student.nombre} (ID: ${student.id})")
                println("      Email: ${student.email}")
                println("      Teléfono: ${student.telefono}")
                println("      Foto URL: ${student.fotoUrl}")
                println("      Creado En: ${student.creadoEn}")
            }

            // Actualizar el StateFlow
            _students.value = studentsList.sortedBy { it.nombre }
            isInitialLoad = false
            hasLoadedSuccessfully = true

        } catch (e: Exception) {
            val errorMessage = "Error al cargar estudiantes: ${e.message}"
            println("❌ [REPOSITORY] $errorMessage")
            e.printStackTrace()
            _error.value = errorMessage
            _students.value = emptyList()
            hasLoadedSuccessfully = false
        } finally {
            _isLoading.value = false
            isLoadInProgress = false
            println("🏁 [REPOSITORY] Carga completada - Loading: false")
        }
    }

    /**
     * Crea un nuevo estudiante en Supabase y actualiza la lista.
     */
    suspend fun createStudent(
        nombre: String,
        email: String,
        telefono: String,
        imageUri: Uri? = null
    ): Student? {
        return try {
            _isLoading.value = true
            _error.value = null

            var fotoUrl: String? = null

            // 1. Subir imagen a Supabase Storage si existe
            imageUri?.let { uri ->
                fotoUrl = uploadImageToSupabase(uri, nombre)
            }

            // 2. Crear estudiante en Supabase (tabla usuarios)
            val student = Student(
                nombre = nombre,
                email = email,
                telefono = telefono,
                fotoUrl = fotoUrl
            )

            println("💾 [REPOSITORY] Insertando en tabla 'usuarios': $student")

            val createdStudent = supabase
                .from("usuarios")
                .insert(student) {
                    select(columns = Columns.list("*"))
                }
                .decodeSingle<Student>()

            println("✅ [REPOSITORY] Estudiante creado en Supabase: $createdStudent")

            // 3. Actualizar la lista de estudiantes localmente sin recargar toda la lista
            _students.update { currentList ->
                (currentList + createdStudent).sortedBy { it.nombre }
            }

            createdStudent

        } catch (e: Exception) {
            val errorMessage = "Error al crear estudiante: ${e.message}"
            println("❌ [REPOSITORY] $errorMessage")
            e.printStackTrace()
            _error.value = errorMessage
            null
        } finally {
            _isLoading.value = false
        }
    }

    /**
     * Actualiza un estudiante existente en Supabase y actualiza la lista.
     * CORREGIDO: Manejo mejorado de fotoUrl y validaciones
     */
    suspend fun updateStudent(
        studentId: Long,
        nombre: String,
        email: String,
        telefono: String,
        imageUri: Uri? = null
    ): Student? {
        return try {
            _isLoading.value = true
            _error.value = null

            println("🔄 [REPOSITORY] Iniciando actualización del estudiante ID: $studentId")

            // 1. Obtener estudiante existente primero
            val existingStudent = getStudentById(studentId)
            if (existingStudent == null) {
                _error.value = "No se encontró el estudiante con ID: $studentId"
                println("❌ [REPOSITORY] ${_error.value}")
                return null
            }

            println("📋 [REPOSITORY] Estudiante existente: $existingStudent")

            var fotoUrl: String? = existingStudent.fotoUrl

            // 2. Subir nueva imagen a Supabase si existe
            imageUri?.let { uri ->
                println("📤 [REPOSITORY] Subiendo nueva imagen...")
                val newFotoUrl = uploadImageToSupabase(uri, nombre)
                if (newFotoUrl != null) {
                    fotoUrl = newFotoUrl
                    println("✅ [REPOSITORY] Nueva imagen subida: $fotoUrl")
                } else {
                    println("⚠️ [REPOSITORY] No se pudo subir la nueva imagen, manteniendo la anterior")
                }
            }

            // 3. CORRECCIÓN CRÍTICA: Usar mapOf en lugar de buildMap para evitar problemas de serialización
            val updateData = mapOf(
                "nombre" to nombre,
                "email" to email,
                "telefono" to telefono,
                "foto_url" to fotoUrl  // Enviar null está bien, no convertir a ""
            )

            println("📝 [REPOSITORY] Datos a actualizar: $updateData")

            // 4. Actualizar estudiante en Supabase
            val updatedStudent = supabase
                .from("usuarios")
                .update(updateData) {
                    select(columns = Columns.list("*"))
                    filter { eq("id", studentId) }
                }
                .decodeSingle<Student>()

            println("✅ [REPOSITORY] Estudiante actualizado en Supabase: $updatedStudent")

            // 5. Actualizar la lista de estudiantes localmente SIN recargar toda la lista
            _students.update { currentList ->
                val updatedList = currentList.map { student ->
                    if (student.id == studentId) updatedStudent else student
                }.sortedBy { it.nombre }
                println("🔄 [REPOSITORY] Lista local actualizada: ${updatedList.size} estudiantes")
                updatedList
            }

            updatedStudent

        } catch (e: Exception) {
            val errorMessage = "Error al actualizar estudiante ID $studentId: ${e.message}"
            println("❌ [REPOSITORY] $errorMessage")
            println("📋 [REPOSITORY] Datos que causaron el error: nombre=$nombre, email=$email, telefono=$telefono, imageUri=${imageUri?.toString()}")
            e.printStackTrace()
            _error.value = errorMessage
            null
        } finally {
            _isLoading.value = false
            println("🏁 [REPOSITORY] Actualización completada")
        }
    }

    /**
     * Elimina un estudiante por ID de Supabase y actualiza la lista.
     */
    suspend fun deleteStudent(id: Long): Boolean {
        return try {
            _isLoading.value = true
            _error.value = null

            println("🗑️ [REPOSITORY] Eliminando estudiante ID $id de tabla 'usuarios'")

            supabase
                .from("usuarios")
                .delete {
                    filter { eq("id", id) }
                }

            println("✅ [REPOSITORY] Estudiante eliminado de Supabase: ID $id")

            // Actualizar la lista de estudiantes localmente SIN recargar toda la lista
            _students.update { currentList ->
                currentList.filter { it.id != id }
            }

            true
        } catch (e: Exception) {
            val errorMessage = "Error al eliminar estudiante: ${e.message}"
            println("❌ [REPOSITORY] $errorMessage")
            e.printStackTrace()
            _error.value = errorMessage
            false
        } finally {
            _isLoading.value = false
        }
    }

    /**
     * Obtiene un estudiante individual por ID desde Supabase.
     * CORREGIDO: Manejo mejorado de errores
     */
    suspend fun getStudentById(id: Long): Student? {
        return try {
            _error.value = null

            println("🔍 [REPOSITORY] Buscando estudiante ID: $id")

            val result = supabase
                .from("usuarios")
                .select(columns = Columns.list("*")) {
                    filter { eq("id", id) }
                }

            // Verificar si hay resultados
            val students = result.decodeList<Student>()

            if (students.isEmpty()) {
                println("❌ [REPOSITORY] No se encontró estudiante con ID: $id")
                return null
            }

            val student = students.first()
            println("✅ [REPOSITORY] Estudiante encontrado: ${student.nombre}")
            student
        } catch (e: Exception) {
            val errorMessage = "Error al obtener estudiante por ID: ${e.message}"
            println("❌ [REPOSITORY] $errorMessage")
            _error.value = errorMessage
            null
        }
    }

    /**
     * Método para forzar la recarga de estudiantes
     */
    suspend fun refreshStudents() {
        println("🔄 [REPOSITORY] Refresh forzado de estudiantes...")
        loadStudents(forceRefresh = true)
    }

    /**
     * Limpia el estado de error
     */
    fun clearError() {
        _error.value = null
    }

    /**
     * Busca estudiantes por nombre
     */
    suspend fun searchStudents(query: String): List<Student> {
        return try {
            if (query.isBlank()) {
                return _students.value
            }

            println("🔍 [REPOSITORY] Buscando estudiantes con query: '$query'")

            val results = supabase
                .from("usuarios")
                .select(columns = Columns.list("*")) {
                    filter {
                        ilike("nombre", "%$query%")
                    }
                }
                .decodeList<Student>()

            println("✅ [REPOSITORY] Búsqueda completada: ${results.size} resultados")
            results
        } catch (e: Exception) {
            println("❌ [REPOSITORY] Error al buscar estudiantes: ${e.message}")
            emptyList()
        }
    }

    /**
     * Verifica si ya se cargaron los datos inicialmente
     */
    fun hasInitialData(): Boolean {
        return hasLoadedSuccessfully && _students.value.isNotEmpty()
    }

    /**
     * Verifica si está cargando actualmente
     */
    fun isLoading(): Boolean {
        return _isLoading.value
    }

    /**
     * Resetea el estado del repository (útil para tests o logout)
     */
    fun reset() {
        _students.value = emptyList()
        _isLoading.value = false
        _error.value = null
        isInitialLoad = true
        isLoadInProgress = false
        hasLoadedSuccessfully = false
        println("🔄 [REPOSITORY] Estado reiniciado")
    }

    /**
     * Obtiene el estado actual del repository para debug
     */
    fun getDebugInfo(): String {
        return """
            Repository Debug Info:
            - Estudiantes: ${_students.value.size}
            - Loading: ${_isLoading.value}
            - Error: ${_error.value}
            - isInitialLoad: $isInitialLoad
            - isLoadInProgress: $isLoadInProgress
            - hasLoadedSuccessfully: $hasLoadedSuccessfully
        """.trimIndent()
    }

    /**
     * Sube una imagen a Supabase Storage y retorna la URL pública.
     * CORREGIDO: Manejo mejorado de errores
     */
    private suspend fun uploadImageToSupabase(uri: Uri, studentName: String): String? {
        return try {
            val bytes = uriToBytes(uri)

            if (bytes == null) {
                println("❌ [REPOSITORY] No se pudieron leer los bytes de la imagen")
                return null
            }

            // Validar tamaño máximo (5MB)
            if (bytes.size > 5 * 1024 * 1024) {
                println("❌ [REPOSITORY] La imagen es demasiado grande: ${bytes.size / 1024 / 1024}MB")
                return null
            }

            // Generar nombre único para el archivo
            val fileName = "student_${studentName.replace("\\s+".toRegex(), "_")}_${System.currentTimeMillis()}.jpg"
            val filePath = "photos/$fileName"

            println("📤 [REPOSITORY] Subiendo imagen a Supabase: $filePath (${bytes.size} bytes)")

            // Subir a Supabase Storage
            supabase.storage.from("StudentMgmt_FastApi")
                .upload(
                    path = filePath,
                    data = bytes,
                    upsert = true
                )

            // Obtener URL pública
            val publicUrl = supabase.storage.from("StudentMgmt_FastApi")
                .publicUrl(filePath)

            println("✅ [REPOSITORY] Imagen subida exitosamente: $publicUrl")
            publicUrl

        } catch (e: Exception) {
            println("❌ [REPOSITORY] Error subiendo imagen a Supabase: ${e.message}")
            e.printStackTrace()
            null
        }
    }

    /**
     * Función auxiliar para convertir Uri a bytes
     */
    private suspend fun uriToBytes(uri: Uri): ByteArray? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.readBytes()
            }
        } catch (e: Exception) {
            println("❌ [REPOSITORY] Error al convertir Uri a bytes: ${e.message}")
            null
        }
    }
}