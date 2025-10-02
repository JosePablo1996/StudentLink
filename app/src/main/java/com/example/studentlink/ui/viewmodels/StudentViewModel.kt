package com.example.studentlink.ui.viewmodels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModelProvider
import com.example.studentlink.data.models.Student
import com.example.studentlink.data.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

/**
 * Clase de datos que representa el estado actual de la UI (Carga, Éxito, Error).
 */
data class StudentUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val students: List<Student> = emptyList(),
    val successMessage: String? = null
)

/**
 * ViewModel que gestiona la lógica de negocio y el estado de los estudiantes.
 */
class StudentViewModel(
    private val repository: StudentRepository
) : ViewModel() {

    // --- ESTADO DE LA UI ---
    private val _uiState = MutableStateFlow(StudentUiState(isLoading = true))
    val uiState: StateFlow<StudentUiState> = _uiState.asStateFlow()

    // Control de estado interno para evitar bucles
    private var isFirstLoad = true
    private var isObserving = false
    private var hasInitialLoadStarted = false

    init {
        println("🎬 [VIEWMODEL] StudentViewModel inicializado")

        // Iniciar observación y carga inicial
        startObservingStudents()
        loadInitialStudentsIfNeeded()
    }

    // --- LÓGICA DE CARGA Y ESTADO ---

    /**
     * Inicia la observación del flow de estudiantes del repositorio
     */
    private fun startObservingStudents() {
        if (isObserving) {
            println("⏸️ [VIEWMODEL] Ya se está observando el flow, omitiendo...")
            return
        }

        viewModelScope.launch {
            try {
                isObserving = true
                println("👀 [VIEWMODEL] Iniciando observación del flow de estudiantes...")

                // Observar también el estado de carga del repositorio
                repository.getLoadingState().collect { isLoading ->
                    println("🔄 [VIEWMODEL] Estado de carga del repositorio: $isLoading")
                    // Solo actualizar si el repositorio terminó de cargar y nosotros estamos en loading
                    if (!isLoading && _uiState.value.isLoading) {
                        _uiState.update { it.copy(isLoading = false) }
                        println("📡 [VIEWMODEL] Loading actualizado a false desde repositorio")
                    }
                }
            } catch (e: Exception) {
                println("❌ [VIEWMODEL] Error observando estado de carga: ${e.message}")
            }
        }

        viewModelScope.launch {
            try {
                repository.getStudents().collect { studentList ->
                    println("🔄 [VIEWMODEL] Flow emitió: ${studentList.size} estudiantes")

                    _uiState.update { currentState ->
                        currentState.copy(
                            students = studentList,
                            // No cambiar isLoading aquí para evitar conflictos con el estado del repositorio
                            errorMessage = currentState.errorMessage,
                            successMessage = currentState.successMessage
                        )
                    }

                    // DEBUG: Mostrar información de estudiantes
                    if (studentList.isNotEmpty()) {
                        studentList.forEachIndexed { index, student ->
                            println("   ${index + 1}. ${student.nombre} (ID: ${student.id})")
                        }
                    } else {
                        println("ℹ️ [VIEWMODEL] No hay estudiantes en la base de datos")
                    }

                    // Marcar que la primera carga ha terminado
                    if (isFirstLoad && studentList.isNotEmpty()) {
                        isFirstLoad = false
                        println("✅ [VIEWMODEL] Primera carga completada con ${studentList.size} estudiantes")
                    }
                }
            } catch (e: Exception) {
                println("❌ [VIEWMODEL] Error en observeStudents: ${e.message}")
                _uiState.update {
                    it.copy(
                        errorMessage = "Error al observar estudiantes: ${e.message}",
                        isLoading = false
                    )
                }
                isObserving = false
            }
        }
    }

    /**
     * Carga la lista de estudiantes desde el repositorio (para uso externo)
     */
    fun loadStudents() {
        viewModelScope.launch {
            println("🔄 [VIEWMODEL] Solicitando carga manual de estudiantes...")

            // Verificar si ya está cargando para evitar bucles
            if (repository.isLoading()) {
                println("⏸️ [VIEWMODEL] Repository ya está cargando, omitiendo...")
                return@launch
            }

            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }

            try {
                repository.loadStudents(forceRefresh = true)
                println("📡 [VIEWMODEL] Carga manual completada")

            } catch (e: Exception) {
                println("❌ [VIEWMODEL] Error en carga manual: ${e.message}")
                _uiState.update {
                    it.copy(
                        errorMessage = "Error al cargar estudiantes: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    /**
     * Carga estudiantes iniciales solo si es necesario
     */
    fun loadInitialStudentsIfNeeded() {
        viewModelScope.launch {
            if (hasInitialLoadStarted) {
                println("⏸️ [VIEWMODEL] Carga inicial ya iniciada, omitiendo...")
                return@launch
            }

            // Verificar si necesitamos cargar datos iniciales
            if (!repository.hasInitialData() && !repository.isLoading() && _uiState.value.students.isEmpty()) {
                println("🔄 [VIEWMODEL] Cargando estudiantes iniciales...")
                hasInitialLoadStarted = true
                _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }

                try {
                    repository.loadStudents()
                    println("📡 [VIEWMODEL] Llamada a loadStudents completada")
                } catch (e: Exception) {
                    println("❌ [VIEWMODEL] Error al cargar estudiantes iniciales: ${e.message}")
                    _uiState.update {
                        it.copy(
                            errorMessage = "Error al cargar estudiantes: ${e.message}",
                            isLoading = false
                        )
                    }
                    hasInitialLoadStarted = false
                }
            } else {
                println("⏸️ [VIEWMODEL] No es necesario cargar datos iniciales")
                println("   - hasInitialData: ${repository.hasInitialData()}")
                println("   - isLoading: ${repository.isLoading()}")
                println("   - students count: ${_uiState.value.students.size}")
            }
        }
    }

    /**
     * Refresca la lista de estudiantes (pull-to-refresh)
     */
    fun refresh() {
        viewModelScope.launch {
            println("🔄 [VIEWMODEL] Refrescando estudiantes (pull-to-refresh)...")

            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }

            try {
                repository.refreshStudents()
                println("✅ [VIEWMODEL] Refresh completado")

            } catch (e: Exception) {
                println("❌ [VIEWMODEL] Error en refresh: ${e.message}")
                _uiState.update {
                    it.copy(
                        errorMessage = "Error al refrescar: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    /**
     * Resetea el mensaje de éxito o error después de que la UI lo haya consumido.
     */
    fun clearMessages() {
        println("🧹 [VIEWMODEL] Limpiando mensajes de error y éxito")
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null
            )
        }
    }

    // --- OPERACIONES CRUD ---

    /**
     * Añade un nuevo estudiante
     */
    suspend fun addStudent(
        nombre: String,
        email: String,
        telefono: String,
        imageUri: Uri? = null
    ): Boolean {
        println("➕ [VIEWMODEL] Iniciando agregar estudiante: $nombre")

        // LIMPIAR MENSAJES ANTES DE CUALQUIER OPERACIÓN
        clearMessages()

        val validation = validateStudentData(nombre, email, telefono)
        if (validation is ValidationResult.Error) {
            println("❌ [VIEWMODEL] Validación falló: ${validation.message}")
            _uiState.update { it.copy(errorMessage = validation.message) }
            return false
        }

        _uiState.update { it.copy(isLoading = true) }

        return try {
            val newStudent = repository.createStudent(nombre, email, telefono, imageUri)

            if (newStudent != null) {
                _uiState.update {
                    it.copy(
                        successMessage = "✅ Estudiante agregado: ${newStudent.nombre}",
                        isLoading = false
                    )
                }
                println("✅ [VIEWMODEL] Estudiante agregado exitosamente: ${newStudent.nombre}")
                true
            } else {
                _uiState.update {
                    it.copy(
                        errorMessage = "❌ No se pudo crear el estudiante",
                        isLoading = false
                    )
                }
                println("❌ [VIEWMODEL] Error al agregar estudiante - repositorio retornó null")
                false
            }
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    errorMessage = "❌ Error al agregar estudiante: ${e.message}",
                    isLoading = false
                )
            }
            println("❌ [VIEWMODEL] Excepción al agregar estudiante: ${e.message}")
            false
        }
    }

    /**
     * Actualiza un estudiante existente
     * CORREGIDO: Manejo mejorado de estado para evitar conflictos
     */
    suspend fun updateStudent(
        studentId: Long,
        nombre: String,
        email: String,
        telefono: String,
        imageUri: Uri? = null
    ): Boolean {
        println("✏️ [VIEWMODEL] Iniciando actualización del estudiante ID: $studentId")

        // LIMPIAR MENSAJES ANTES DE CUALQUIER OPERACIÓN
        clearMessages()

        val validation = validateStudentData(nombre, email, telefono)
        if (validation is ValidationResult.Error) {
            println("❌ [VIEWMODEL] Validación falló: ${validation.message}")
            _uiState.update { it.copy(errorMessage = validation.message) }
            return false
        }

        _uiState.update { it.copy(isLoading = true) }

        return try {
            val updatedStudent = repository.updateStudent(studentId, nombre, email, telefono, imageUri)

            if (updatedStudent != null) {
                // CORRECCIÓN: Usar una única actualización de estado para evitar race conditions
                _uiState.update { currentState ->
                    currentState.copy(
                        successMessage = "✅ Estudiante actualizado: ${updatedStudent.nombre}",
                        isLoading = false,
                        errorMessage = null // GARANTIZAR que no hay error
                    )
                }
                println("✅ [VIEWMODEL] Estudiante actualizado exitosamente: ${updatedStudent.nombre}")
                true
            } else {
                // CORRECCIÓN: Usar una única actualización de estado
                _uiState.update { currentState ->
                    currentState.copy(
                        errorMessage = "❌ No se pudo actualizar el estudiante",
                        isLoading = false,
                        successMessage = null // GARANTIZAR que no hay éxito
                    )
                }
                println("❌ [VIEWMODEL] Error al actualizar estudiante - repositorio retornó null")
                false
            }
        } catch (e: Exception) {
            // CORRECCIÓN: Usar una única actualización de estado
            _uiState.update { currentState ->
                currentState.copy(
                    errorMessage = "❌ Error al actualizar estudiante: ${e.message}",
                    isLoading = false,
                    successMessage = null // GARANTIZAR que no hay éxito
                )
            }
            println("❌ [VIEWMODEL] Excepción al actualizar estudiante: ${e.message}")
            false
        }
    }

    /**
     * Elimina un estudiante por ID
     * CORREGIDO: Manejo mejorado de estado
     */
    fun deleteStudent(studentId: Long) {
        viewModelScope.launch {
            println("🗑️ [VIEWMODEL] Eliminando estudiante ID: $studentId")

            // LIMPIAR MENSAJES ANTES DE CUALQUIER OPERACIÓN
            clearMessages()

            _uiState.update { it.copy(isLoading = true) }

            try {
                val success = repository.deleteStudent(studentId)

                if (success) {
                    _uiState.update { currentState ->
                        currentState.copy(
                            successMessage = "✅ Estudiante eliminado correctamente",
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    println("✅ [VIEWMODEL] Estudiante eliminado exitosamente")
                } else {
                    _uiState.update { currentState ->
                        currentState.copy(
                            errorMessage = "❌ No se pudo eliminar el estudiante",
                            isLoading = false,
                            successMessage = null
                        )
                    }
                    println("❌ [VIEWMODEL] No se pudo eliminar el estudiante - repositorio retornó false")
                }
            } catch (e: Exception) {
                println("❌ [VIEWMODEL] Error al eliminar estudiante: ${e.message}")
                _uiState.update { currentState ->
                    currentState.copy(
                        errorMessage = "❌ Error al eliminar estudiante: ${e.message}",
                        isLoading = false,
                        successMessage = null
                    )
                }
            }
        }
    }

    // --- FUNCIONES DE SOPORTE Y VALIDACIÓN ---

    /**
     * Busca un estudiante por ID
     */
    fun findStudentById(id: Long): Student? {
        return _uiState.value.students.find { it.id == id }
    }

    /**
     * Valida datos del estudiante antes de procesarlos
     */
    private fun validateStudentData(nombre: String, email: String, telefono: String): ValidationResult {
        return when {
            nombre.isBlank() -> ValidationResult.Error("El nombre es requerido")
            nombre.length < 2 -> ValidationResult.Error("El nombre debe tener al menos 2 caracteres")
            nombre.length > 50 -> ValidationResult.Error("El nombre no puede tener más de 50 caracteres")
            email.isBlank() -> ValidationResult.Error("El email es requerido")
            !Student.isValidEmail(email) -> ValidationResult.Error("El email no es válido")
            telefono.isBlank() -> ValidationResult.Error("El teléfono es requerido")
            !Student.isValidPhone(telefono) -> ValidationResult.Error("El teléfono no es válido (8-15 dígitos, puede incluir +)")
            else -> ValidationResult.Success
        }
    }

    /**
     * Verifica si hay datos cargados
     */
    fun hasData(): Boolean {
        return _uiState.value.students.isNotEmpty() && !_uiState.value.isLoading
    }

    /**
     * Obtiene información de debug del ViewModel
     */
    fun getDebugInfo(): String {
        return """
            🔍 ViewModel Debug Info:
            - Estudiantes: ${_uiState.value.students.size}
            - Loading: ${_uiState.value.isLoading}
            - Error: ${_uiState.value.errorMessage ?: "null"}
            - Success: ${_uiState.value.successMessage ?: "null"}
            - isFirstLoad: $isFirstLoad
            - isObserving: $isObserving
            - hasInitialLoadStarted: $hasInitialLoadStarted
        """.trimIndent()
    }

    /**
     * Función para debug - imprime el estado actual
     */
    fun printCurrentState() {
        println("🔍 [VIEWMODEL] Estado actual:")
        println("   - Loading: ${_uiState.value.isLoading}")
        println("   - Error: ${_uiState.value.errorMessage}")
        println("   - Success: ${_uiState.value.successMessage}")
        println("   - Estudiantes: ${_uiState.value.students.size}")
    }

    sealed class ValidationResult {
        object Success : ValidationResult()
        data class Error(val message: String) : ValidationResult()
    }
}

/**
 * Factory para instanciar StudentViewModel inyectando el StudentRepository
 */
class StudentViewModelFactory(
    private val repository: StudentRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudentViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StudentViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}