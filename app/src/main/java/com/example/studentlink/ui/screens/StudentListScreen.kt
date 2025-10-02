package com.example.studentlink.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.studentlink.data.models.Student
import com.example.studentlink.data.models.getFormattedCreatedAt
import com.example.studentlink.data.models.getInitials
import com.example.studentlink.ui.viewmodels.StudentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentListScreen(
    onAddStudent: () -> Unit,
    onEditStudent: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: StudentViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Usamos uiState.students en lugar de viewModel.students
    val students = uiState.students

    var expandedStudentId by remember { mutableStateOf<Long?>(null) }
    var studentToDelete by remember { mutableStateOf<Student?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val colorScheme = MaterialTheme.colorScheme

    // DEBUG: Ver el estado actual - CON DEPENDENCIAS ESPECÍFICAS
    LaunchedEffect(uiState.isLoading, uiState.students.size, uiState.errorMessage, uiState.successMessage) {
        println("🔄 UI State actualizado - Loading: ${uiState.isLoading}, Estudiantes: ${uiState.students.size}, Error: ${uiState.errorMessage}, Success: ${uiState.successMessage}")
    }

    // Filtrar estudiantes basado en la búsqueda
    val filteredStudents = remember(students, searchQuery) {
        if (searchQuery.isEmpty()) {
            students
        } else {
            students.filter { student ->
                student.nombre.contains(searchQuery, ignoreCase = true) ||
                        student.email?.contains(searchQuery, ignoreCase = true) == true ||
                        student.telefono.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    // Efecto para limpiar el estudiante expandido cuando se elimina
    LaunchedEffect(students) {
        val currentExpandedStudent = students.find { it.id == expandedStudentId }
        if (currentExpandedStudent == null) {
            expandedStudentId = null
        }
    }

    // Mostrar mensajes de éxito
    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            println("✅ $message")
            // Limpiar después de un tiempo
            kotlinx.coroutines.delay(3000)
            viewModel.clearMessages()
        }
    }

    // Mostrar mensajes de error
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { error ->
            println("❌ Error en UI: $error")
            // No limpiar automáticamente, el usuario debe hacerlo
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "StudentLink",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = colorScheme.primary
                        )
                        Text(
                            "Gestión de Estudiantes",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface,
                    titleContentColor = colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Regresar",
                            tint = colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        println("🔄 Botón refresh presionado")
                        viewModel.refresh()
                        // Limpiar búsqueda al refrescar
                        searchQuery = ""
                    }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Actualizar lista",
                            tint = colorScheme.onSurface
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    println("➕ Botón agregar estudiante presionado")
                    onAddStudent()
                },
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary,
                modifier = Modifier.padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Agregar Estudiante", style = MaterialTheme.typography.labelLarge)
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorScheme.background)
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Barra de búsqueda mejorada
                EnhancedSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )

                // Contador de estudiantes
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredStudents.size} estudiante${if (filteredStudents.size != 1) "s" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )

                    // Indicador de carga
                    if (uiState.isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Cargando...",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                when {
                    uiState.errorMessage != null -> {
                        ErrorState(
                            errorMessage = uiState.errorMessage!!,
                            onRetry = {
                                println("🔄 Reintentando carga desde error state...")
                                viewModel.loadStudents()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    uiState.isLoading && students.isEmpty() -> {
                        // Pantalla de carga centrada y mejorada
                        EnhancedLoadingState(
                            message = "Cargando estudiantes...",
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    filteredStudents.isEmpty() && !uiState.isLoading -> {
                        if (searchQuery.isNotEmpty()) {
                            EmptySearchState(
                                searchQuery = searchQuery,
                                onClearSearch = { searchQuery = "" },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            EmptyState(
                                onAddStudent = onAddStudent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    else -> {
                        StudentList(
                            students = filteredStudents,
                            expandedStudentId = expandedStudentId,
                            onExpandedChange = { expandedStudentId = it },
                            onEditStudent = onEditStudent,
                            onDeleteRequested = { studentToDelete = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Footer con información del desarrollador
                DeveloperFooter(modifier = Modifier.fillMaxWidth())
            }
        }
    }

    // Modal de confirmación de borrado
    studentToDelete?.let { student ->
        DeleteConfirmationDialog(
            student = student,
            onConfirm = {
                student.id?.let { id ->
                    println("🗑️ Confirmando eliminación del estudiante ID: $id")
                    viewModel.deleteStudent(id)
                    // Limpiar inmediatamente el estudiante a eliminar
                    studentToDelete = null
                    // También limpiar el estudiante expandido si es el mismo
                    if (expandedStudentId == student.id) {
                        expandedStudentId = null
                    }
                }
            },
            onDismiss = {
                println("❌ Cancelando eliminación")
                studentToDelete = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                clip = true
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceContainerHigh
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Search,
                contentDescription = "Buscar",
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            TextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        "Buscar estudiantes...",
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                },
                colors = TextFieldDefaults.colors( // Usar TextFieldDefaults.colors() para M3
                    focusedContainerColor = Color.Transparent, // Parámetros M3
                    unfocusedContainerColor = Color.Transparent, // Parámetros M3
                    disabledContainerColor = Color.Transparent, // Parámetros M3
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    cursorColor = colorScheme.primary,
                    // FIX: Renombrar 'textColor' a 'unfocusedTextColor' y 'focusedTextColor' para Material 3
                    focusedTextColor = colorScheme.onSurface,
                    unfocusedTextColor = colorScheme.onSurface
                ),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium
            )

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Clear,
                        contentDescription = "Limpiar búsqueda",
                        tint = colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun StudentList(
    students: List<Student>,
    expandedStudentId: Long?,
    onExpandedChange: (Long?) -> Unit,
    onEditStudent: (Long) -> Unit,
    onDeleteRequested: (Student) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(students, key = { it.id ?: it.hashCode().toLong() }) { student ->
            EnhancedStudentListItem(
                student = student,
                onEditClick = {
                    student.id?.let { id ->
                        println("✏️ Editando estudiante ID: $id")
                        onEditStudent(id)
                    }
                },
                onDeleteRequested = {
                    println("🗑️ Solicitando eliminación de: ${student.nombre}")
                    onDeleteRequested(student)
                },
                isExpanded = expandedStudentId == student.id,
                onExpandedChange = { expanded ->
                    onExpandedChange(if (expanded) student.id else null)
                }
            )
        }
    }
}

@Composable
fun EnhancedStudentListItem(
    student: Student,
    onEditClick: () -> Unit,
    onDeleteRequested: () -> Unit,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var isMenuExpanded by remember { mutableStateOf(false) }

    val containerColor by animateColorAsState(
        targetValue = if (isExpanded) colorScheme.surfaceVariant else colorScheme.surface,
        label = "cardContainerColor"
    )
    val elevation by animateDpAsState(
        targetValue = if (isExpanded) 8.dp else 4.dp,
        label = "cardElevation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(20.dp),
                clip = true
            )
            .clickable(onClick = { onExpandedChange(!isExpanded) }),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Usamos shadow en su lugar
    ) {
        Column {
            // Header del estudiante
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EnhancedStudentAvatar(student = student)

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = student.nombre,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = student.email ?: "Sin email",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurface.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = formatPhoneNumber(student.telefono),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurface.copy(alpha = 0.5f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Menú de opciones
                StudentOptionsMenu(
                    isExpanded = isMenuExpanded,
                    onExpandedChange = { isMenuExpanded = it },
                    onEditClick = onEditClick,
                    onDeleteRequested = onDeleteRequested
                )
            }

            // Detalles expandidos
            if (isExpanded) {
                StudentDetails(student = student)
            }
        }
    }
}

@Composable
fun EnhancedStudentAvatar(student: Student) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .size(64.dp)
            .shadow(
                elevation = 3.dp,
                shape = CircleShape,
                clip = true
            ),
        shape = CircleShape,
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceVariant
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            student.fotoUrl?.let { fotoUrl ->
                if (fotoUrl.isNotBlank()) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(fotoUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Foto de ${student.nombre}",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop,
                        error = {
                            AvatarWithInitials(student = student)
                        },
                        loading = {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = colorScheme.primary
                            )
                        }
                    )
                } else {
                    AvatarWithInitials(student = student)
                }
            } ?: run {
                AvatarWithInitials(student = student)
            }
        }
    }
}

@Composable
fun AvatarWithInitials(student: Student) {
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        colorScheme.primary,
                        colorScheme.primary.copy(alpha = 0.8f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = student.getInitials(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}

@Composable
fun StudentOptionsMenu(
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onEditClick: () -> Unit,
    onDeleteRequested: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Box {
        IconButton(
            onClick = { onExpandedChange(true) },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                Icons.Default.MoreVert,
                contentDescription = "Opciones del estudiante",
                tint = colorScheme.onSurfaceVariant
            )
        }

        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { onExpandedChange(false) },
            modifier = Modifier
                .background(colorScheme.surfaceContainerHigh)
                .shadow(4.dp, RoundedCornerShape(12.dp))
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        "Editar estudiante",
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                },
                onClick = {
                    onEditClick()
                    onExpandedChange(false)
                },
                leadingIcon = {
                    // Nota: Se recomienda cambiar este ícono por algo más descriptivo como Icons.Default.Edit
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = null,
                        tint = colorScheme.primary
                    )
                }
            )
            DropdownMenuItem(
                text = {
                    Text(
                        "Eliminar estudiante",
                        color = colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                },
                onClick = {
                    onDeleteRequested()
                    onExpandedChange(false)
                },
                leadingIcon = {
                    // Nota: Se recomienda cambiar este ícono por algo más descriptivo como Icons.Default.Delete
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = null,
                        tint = colorScheme.error
                    )
                }
            )
        }
    }
}

@Composable
fun StudentDetails(student: Student) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp)
    ) {
        Divider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = colorScheme.onSurface.copy(alpha = 0.1f),
            thickness = 1.dp
        )

        DetailRow(
            icon = "📱",
            label = "Teléfono",
            value = formatPhoneNumber(student.telefono),
            colorScheme = colorScheme
        )

        DetailRow(
            icon = "📅",
            label = "Fecha de registro",
            value = student.getFormattedCreatedAt(),
            colorScheme = colorScheme
        )

        DetailRow(
            icon = "🆔",
            label = "ID",
            value = student.id?.toString() ?: "No asignado",
            colorScheme = colorScheme
        )
    }
}

// Función auxiliar para formatear números de teléfono
fun formatPhoneNumber(phone: String): String {
    val cleanPhone = phone.replace(Regex("[^\\d+]"), "")
    return when {
        cleanPhone.startsWith("+") && cleanPhone.length >= 12 ->
            "+${cleanPhone.substring(1,4)} ${cleanPhone.substring(4,7)}-${cleanPhone.substring(7)}"
        cleanPhone.length == 10 ->
            "(${cleanPhone.substring(0,3)}) ${cleanPhone.substring(3,6)}-${cleanPhone.substring(6)}"
        cleanPhone.length == 8 ->
            "${cleanPhone.substring(0,4)}-${cleanPhone.substring(4)}"
        else -> phone
    }
}

@Composable
fun DetailRow(icon: String, label: String, value: String?, colorScheme: ColorScheme) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = icon,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onSurface.copy(alpha = 0.8f),
            modifier = Modifier.width(120.dp)
        )
        Text(
            text = value ?: "No disponible",
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun EnhancedLoadingState(
    message: String = "Cargando estudiantes...",
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier
                .size(120.dp)
                .shadow(8.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = colorScheme.surfaceContainerHigh
            )
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = colorScheme.primary,
                    modifier = Modifier.size(48.dp),
                    strokeWidth = 4.dp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "📚",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = message,
            color = colorScheme.onSurface.copy(alpha = 0.8f),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Obteniendo información de los estudiantes...",
            color = colorScheme.onSurface.copy(alpha = 0.6f),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ErrorState(
    errorMessage: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier
                .size(100.dp)
                .shadow(4.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = colorScheme.errorContainer
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⚠️",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Error de conexión",
            color = colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = errorMessage,
            color = colorScheme.onSurface.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Verifica tu conexión a internet y las credenciales de Supabase",
            color = colorScheme.onSurface.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(50.dp)
        ) {
            Text(
                "Reintentar conexión",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun EmptyState(
    onAddStudent: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier
                .size(120.dp)
                .shadow(4.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = colorScheme.surfaceContainerHigh
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "👨‍🎓",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "No hay estudiantes",
            color = colorScheme.onSurface,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "La base de datos está conectada pero no hay estudiantes registrados",
            color = colorScheme.onSurface.copy(alpha = 0.8f),
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onAddStudent,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.height(54.dp)
        ) {
            Text(
                "Agregar Primer Estudiante",
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun EmptySearchState(
    searchQuery: String,
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier
                .size(100.dp)
                .shadow(4.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = colorScheme.surfaceContainerHigh
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🔍",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "No se encontraron resultados",
            color = colorScheme.onSurface,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "No hay estudiantes que coincidan con \"$searchQuery\"",
            color = colorScheme.onSurface.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onClearSearch,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.surfaceVariant,
                contentColor = colorScheme.onSurfaceVariant
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Limpiar búsqueda")
        }
    }
}

@Composable
fun DeleteConfirmationDialog(
    student: Student,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Eliminar estudiante",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                "¿Estás seguro de que quieres eliminar a ${student.nombre}? Esta acción no se puede deshacer.",
                color = colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = colorScheme.error
                )
            ) {
                Text("Eliminar", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun DeveloperFooter(modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme

    Text(
        text = "Desarrollado con ❤️ por Jose Pablo Miranda Quintanilla",
        style = MaterialTheme.typography.labelSmall,
        color = colorScheme.onSurface.copy(alpha = 0.4f),
        textAlign = TextAlign.Center,
        modifier = modifier.padding(16.dp)
    )
}
