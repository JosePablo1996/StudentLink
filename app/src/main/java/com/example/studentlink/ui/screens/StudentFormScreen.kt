package com.example.studentlink.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.studentlink.ui.viewmodels.StudentViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFormScreen(
    studentId: Long? = null,
    onBack: () -> Unit,
    onSaveSuccess: () -> Unit,
    viewModel: StudentViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()

    // CORRECCIÓN: Usar uiState del ViewModel
    val uiState by viewModel.uiState.collectAsState()

    // Estado del formulario
    var nombre by remember { mutableStateOf(TextFieldValue()) }
    var email by remember { mutableStateOf(TextFieldValue()) }
    var telefono by remember { mutableStateOf(TextFieldValue()) }

    // Uri de la imagen seleccionada (Galería o Cámara)
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showImageSourceDialog by remember { mutableStateOf(false) }

    // Errores de validación
    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }

    // Estado de validación
    val nameValid = remember { derivedStateOf { nombre.text.isNotBlank() && nombre.text.length <= 50 } }
    val emailValid = remember { derivedStateOf { email.text.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(email.text).matches() } }
    val phoneValid = remember { derivedStateOf { telefono.text.isNotBlank() && telefono.text.matches(Regex("^[0-9]{8,15}\$")) } }
    val photoSelected = remember { derivedStateOf { selectedImageUri != null } }

    // Cargar estudiante existente solo si estamos editando - CORREGIDO
    LaunchedEffect(studentId) {
        if (studentId != null) {
            // CORRECCIÓN: Buscar en la lista de estudiantes del estado
            val student = uiState.students.find { it.id == studentId }
            if (student != null) {
                nombre = TextFieldValue(student.nombre)
                email = TextFieldValue(student.email ?: "")
                telefono = TextFieldValue(student.telefono)
                student.fotoUrl?.let { uriString ->
                    try {
                        selectedImageUri = Uri.parse(uriString)
                        println("🖼️ Cargando imagen existente: $uriString")
                    } catch (e: Exception) {
                        println("❌ Error al cargar imagen existente: ${e.message}")
                    }
                }
            }
        } else {
            // Resetear formulario para nuevo estudiante
            nombre = TextFieldValue()
            email = TextFieldValue()
            telefono = TextFieldValue()
            selectedImageUri = null
        }
    }

    /**
     * Crea un archivo temporal en el caché para guardar la foto capturada por la cámara.
     */
    fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = context.externalCacheDir ?: context.cacheDir
        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        ).apply {
            createNewFile()
        }
    }

    // Variable para almacenar la URI del archivo temporal
    var cameraTempUri by remember { mutableStateOf<Uri?>(null) }

    /**
     * Función que maneja la selección de Uri.
     */
    fun updateImageSelection(uri: Uri?) {
        selectedImageUri = uri
        println("📸 Imagen seleccionada: $uri")
    }

    // Launcher para GALERÍA (Pick Visual Media)
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            updateImageSelection(uri)
            scope.launch {
                snackbarHostState.showSnackbar("Foto seleccionada de la galería")
            }
        }
    }

    // Launcher para CÁMARA (TakePicture) - CORREGIDO
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraTempUri?.let { uri ->
                updateImageSelection(uri)
                scope.launch {
                    snackbarHostState.showSnackbar("Foto tomada exitosamente")
                }
            }
        } else {
            cameraTempUri = null
            scope.launch {
                snackbarHostState.showSnackbar("Captura cancelada")
            }
        }
    }

    /**
     * Función para abrir la cámara - CORREGIDA
     */
    fun launchCamera() {
        showImageSourceDialog = false
        try {
            // 1. Crear el archivo temporal
            val file = createImageFile()

            // 2. Obtener la URI usando FileProvider (CORRECCIÓN IMPORTANTE)
            val fileUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider", // Debe coincidir con el authorities del manifiesto
                file
            )

            // 3. Guardar la URI temporal antes de lanzar
            cameraTempUri = fileUri

            // 4. Lanzar la cámara
            cameraLauncher.launch(fileUri)

        } catch (e: Exception) {
            scope.launch {
                snackbarHostState.showSnackbar("Error al abrir la cámara: ${e.message}")
            }
            println("❌ Error en launchCamera: ${e.message}")
            e.printStackTrace()
        }
    }

    // Función para abrir la galería
    fun launchGallery() {
        showImageSourceDialog = false
        galleryLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    // Función para validar el formulario
    fun validateForm(): Boolean {
        var isValid = true

        if (nombre.text.isBlank()) {
            nameError = "El nombre completo es requerido"
            isValid = false
        } else if (nombre.text.length > 50) {
            nameError = "El nombre no puede tener más de 50 caracteres"
            isValid = false
        } else {
            nameError = null
        }

        if (email.text.isBlank()) {
            emailError = "El email es requerido"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.text).matches()) {
            emailError = "Ingrese un email válido"
            isValid = false
        } else {
            emailError = null
        }

        if (telefono.text.isBlank()) {
            phoneError = "El teléfono es requerido"
            isValid = false
        } else if (!telefono.text.matches(Regex("^[0-9]{8,15}\$"))) {
            phoneError = "Ingrese un teléfono válido (8-15 dígitos)"
            isValid = false
        } else {
            phoneError = null
        }

        return isValid
    }

    // Función para guardar el estudiante - CORREGIDA
    fun saveStudent() {
        if (!validateForm()) return

        isLoading = true

        scope.launch {
            try {
                println("💾 Guardando estudiante...")
                println("📸 URI de imagen a guardar: $selectedImageUri")

                val success = if (studentId == null) {
                    // Crear nuevo estudiante
                    viewModel.addStudent(
                        nombre = nombre.text.trim(),
                        email = email.text.trim(),
                        telefono = telefono.text.trim(),
                        imageUri = selectedImageUri
                    )
                } else {
                    // Actualizar estudiante existente
                    viewModel.updateStudent(
                        studentId = studentId,
                        nombre = nombre.text.trim(),
                        email = email.text.trim(),
                        telefono = telefono.text.trim(),
                        imageUri = selectedImageUri
                    )
                }

                if (success) {
                    println("✅ Operación completada exitosamente")
                    showSuccessDialog = true
                    // Forzar actualización de la lista
                    viewModel.loadStudents()
                } else {
                    snackbarHostState.showSnackbar("❌ Error al ${if (studentId == null) "crear" else "actualizar"} estudiante")
                }
            } catch (e: Exception) {
                snackbarHostState.showSnackbar("❌ Error: ${e.message ?: "Error desconocido"}")
                println("❌ Error en saveStudent: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    // Efecto para mostrar mensajes de error del ViewModel
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearMessages()
        }
    }

    // Efecto para mostrar mensajes de éxito del ViewModel
    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { success ->
            snackbarHostState.showSnackbar(success)
            viewModel.clearMessages()
        }
    }

    // Efecto para manejar el éxito de guardado
    LaunchedEffect(showSuccessDialog) {
        if (showSuccessDialog) {
            // Forzar actualización de la lista
            viewModel.loadStudents()
        }
    }

    // --- DIÁLOGOS ---

    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = {
                Text(
                    text = "Seleccionar Foto de Perfil",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "¿Cómo desea seleccionar la imagen?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { launchCamera() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Text("Abrir Cámara")
                    }
                    Button(
                        onClick = { launchGallery() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Text("Abrir Galería")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showImageSourceDialog = false }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.primary)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                onSaveSuccess()
            },
            title = {
                Text(
                    text = "✅ Éxito",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (studentId == null)
                            "Estudiante creado exitosamente"
                        else
                            "Estudiante actualizado exitosamente",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (selectedImageUri != null) {
                        Text(
                            text = "La foto de perfil se ha guardado correctamente",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        onSaveSuccess()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Continuar")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    // --- PANTALLA PRINCIPAL ---

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (studentId == null) "Agregar Estudiante" else "Editar Estudiante",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .background(MaterialTheme.colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Sección de Header de Perfil
            ProfileHeaderModern(
                nombre = nombre.text,
                email = email.text,
                telefono = telefono.text,
                selectedImageUri = selectedImageUri,
                onAvatarClick = { showImageSourceDialog = true },
                nameValid = nameValid.value,
                emailValid = emailValid.value,
                phoneValid = phoneValid.value,
                photoSelected = photoSelected.value
            )

            // Contenedor principal del formulario
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = "Información del Estudiante",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    // Campo Nombre Completo
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Nombre completo *",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = {
                                if (it.text.length <= 50) {
                                    nombre = it
                                    nameError = null
                                }
                            },
                            placeholder = {
                                Text(
                                    "Ej: José Pablo Miranda Quintanilla",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = "Nombre",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            isError = nameError != null,
                            supportingText = {
                                if (nameError != null) {
                                    Text(
                                        text = nameError!!,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                } else {
                                    Text(
                                        "${nombre.text.length}/50 caracteres",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                cursorColor = MaterialTheme.colorScheme.primary,
                                errorBorderColor = MaterialTheme.colorScheme.error
                            )
                        )
                    }

                    // Campo Email
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Email *",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                emailError = null
                            },
                            placeholder = {
                                Text(
                                    "Ej: jmirandaquintanilla@gmail.com",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Email,
                                    contentDescription = "Email",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            isError = emailError != null,
                            supportingText = {
                                if (emailError != null) {
                                    Text(
                                        text = emailError!!,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                } else if (emailValid.value) {
                                    Text(
                                        text = "✓ Email válido",
                                        color = Color(0xFF4CAF50)
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                cursorColor = MaterialTheme.colorScheme.primary,
                                errorBorderColor = MaterialTheme.colorScheme.error
                            )
                        )
                    }

                    // Campo Teléfono
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Teléfono *",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = telefono,
                            onValueChange = {
                                if (it.text.all { char -> char.isDigit() } && it.text.length <= 15) {
                                    telefono = it
                                    phoneError = null
                                }
                            },
                            placeholder = {
                                Text(
                                    "Ej: 61446660",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Phone,
                                    contentDescription = "Teléfono",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = phoneError != null,
                            supportingText = {
                                if (phoneError != null) {
                                    Text(
                                        text = phoneError!!,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                } else if (phoneValid.value) {
                                    Text(
                                        text = "✓ Teléfono válido",
                                        color = Color(0xFF4CAF50)
                                    )
                                } else {
                                    Text(
                                        "Ej: 1234567890 (8-15 dígitos)",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                cursorColor = MaterialTheme.colorScheme.primary,
                                errorBorderColor = MaterialTheme.colorScheme.error
                            )
                        )
                    }
                }
            }

            // Información Detallada del Perfil
            ValidationInfoCard(
                nameValid = nameValid.value,
                emailValid = emailValid.value,
                phoneValid = phoneValid.value,
                photoSelected = photoSelected.value,
                nameLength = nombre.text.length
            )

            Spacer(modifier = Modifier.weight(1f))

            // Botones de acción mejorados
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                if (uiState.isLoading || isLoading) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (studentId == null) "Creando estudiante..." else "Actualizando estudiante...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    val isFormValid = nameValid.value && emailValid.value && phoneValid.value

                    Button(
                        onClick = { saveStudent() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        enabled = isFormValid && !uiState.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        )
                    ) {
                        Text(
                            text = if (studentId == null) "CREAR ESTUDIANTE" else "ACTUALIZAR ESTUDIANTE",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("CANCELAR")
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileHeaderModern(
    nombre: String,
    email: String,
    telefono: String,
    selectedImageUri: Uri?,
    onAvatarClick: () -> Unit,
    nameValid: Boolean,
    emailValid: Boolean,
    phoneValid: Boolean,
    photoSelected: Boolean
) {
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.secondaryContainer
        )
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = gradientBrush)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar con botón de acción
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(120.dp)
            ) {
                // Imagen de perfil
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onAvatarClick)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    if (selectedImageUri != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(selectedImageUri)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Foto de perfil",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Agregar foto",
                            modifier = Modifier
                                .size(60.dp)
                                .align(Alignment.Center),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }

                // Botón flotante (+) para agregar foto
                FloatingActionButton(
                    onClick = onAvatarClick,
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.BottomEnd),
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Agregar Foto"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nombre
            Text(
                text = if (nombre.isBlank()) "Nombre del Estudiante" else nombre,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            // Email
            Text(
                text = if (email.isBlank()) "email@ejemplo.com" else email,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )

            // Teléfono
            Text(
                text = if (telefono.isBlank()) "12345678" else telefono,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Resumen de estado de validación
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatusItem(
                    label = "Estado",
                    value = if (nameValid && emailValid && phoneValid) "Completo" else "Pendiente",
                    isValid = nameValid && emailValid && phoneValid
                )
                StatusItem(
                    label = "Email",
                    value = if (emailValid) "Válido" else "Pendiente",
                    isValid = emailValid
                )
                StatusItem(
                    label = "Teléfono",
                    value = if (phoneValid) "Válido" else "Pendiente",
                    isValid = phoneValid
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun StatusItem(label: String, value: String, isValid: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = if (isValid) Color(0xFF8BC34A) else Color(0xFFFFCC80),
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun ValidationInfoCard(
    nameValid: Boolean,
    emailValid: Boolean,
    phoneValid: Boolean,
    photoSelected: Boolean,
    nameLength: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .offset(y = (-40).dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Información del Perfil",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(16.dp))

            ValidationRow(
                label = "Foto de perfil",
                value = if (photoSelected) "Sí" else "No",
                isValid = photoSelected
            )
            ValidationRow(
                label = "Longitud del nombre",
                value = "$nameLength caracteres",
                isValid = nameValid
            )
            ValidationRow(
                label = "Email verificado",
                value = if (emailValid) "Sí" else "No",
                isValid = emailValid
            )
            ValidationRow(
                label = "Teléfono verificado",
                value = if (phoneValid) "Sí" else "No",
                isValid = phoneValid
            )
        }
    }
}

@Composable
fun ValidationRow(label: String, value: String, isValid: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// Paleta de colores oscura mejorada
private val DarkColorPalette = darkColorScheme(
    primary = Color(0xFFBB86FC),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF3700B3),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFF03DAC6),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF018786),
    onSecondaryContainer = Color(0xFFA0F1E8),
    background = Color(0xFF121212),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF2D2D2D),
    onSurfaceVariant = Color(0xFFC8C8C8),
    surfaceContainerHigh = Color(0xFF2C2C2C),
    outline = Color(0xFF444444),
    error = Color(0xFFCF6679)
)

@Preview(showBackground = true)
@Composable
fun StudentFormScreenPreview() {
    MaterialTheme(colorScheme = DarkColorPalette) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            StudentFormScreen(
                studentId = null,
                onBack = { },
                onSaveSuccess = { }
            )
        }
    }
}