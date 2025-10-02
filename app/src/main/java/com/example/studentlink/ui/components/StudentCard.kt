package com.example.studentlink.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentlink.data.models.Student

/**
 * Tarjeta que muestra la información de un estudiante y permite editar/eliminar.
 */
@Composable
fun StudentCard(
    student: Student,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            // Hacemos que toda la tarjeta sea clickable para una mejor UX
            .clickable(onClick = onEdit)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sección de Información
            StudentInfo(
                student = student,
                modifier = Modifier.weight(1f)
            )

            // Sección de Acciones
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // Botón de Eliminar
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar Estudiante",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
                // El botón de editar es opcional si toda la tarjeta es clickeable, pero lo mantengo por claridad.
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar Estudiante",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

/**
 * Componente interno solo para mostrar la información del estudiante.
 */
@Composable
fun StudentInfo(
    student: Student,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Nombre Completo
        Text(
            text = student.nombre,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Email
        Text(
            text = student.email.toString() ,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Teléfono
        Text(
            text = "Tel: ${student.telefono}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Fecha de creación (si existe) - Formateada manualmente
        student.creadoEn?.let { fecha ->
            Text(
                text = "Creado: ${formatDate(fecha)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

/**
 * Función auxiliar para formatear la fecha
 */
private fun formatDate(dateString: String): String {
    return try {
        // Intentar formatear la fecha - esto es una simplificación
        // En una app real, usarías SimpleDateFormat o DateTimeFormatter
        if (dateString.length >= 10) {
            dateString.substring(0, 10) // Tomar solo la parte de la fecha (YYYY-MM-DD)
        } else {
            dateString
        }
    } catch (e: Exception) {
        dateString
    }
}

@Preview(showBackground = true)
@Composable
fun StudentCardPreview() {
    MaterialTheme {
        StudentCard(
            student = Student(
                nombre = "Pablo Miranda",
                email = "pablo.m@example.com",
                telefono = "12345678",
                creadoEn = "2024-01-15T10:30:00Z"
            ),
            onEdit = {},
            onDelete = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StudentCardPreviewWithoutDate() {
    MaterialTheme {
        StudentCard(
            student = Student(
                nombre = "María García",
                email = "maria.g@example.com",
                telefono = "87654321"
            ),
            onEdit = {},
            onDelete = {}
        )
    }
}