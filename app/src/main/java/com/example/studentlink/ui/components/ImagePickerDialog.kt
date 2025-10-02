import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// --- DEFINICIÓN AÑADIDA PARA RESOLVER EL ERROR 'UNRESOLVED REFERENCE' ---

/**
 * Diálogo personalizado para seleccionar una imagen desde la galería o la cámara.
 * Este componente es lo que faltaba en el código original.
 */
@Composable
fun ImagePickerDialog(
    onDismissRequest: () -> Unit,
    onImageSelected: (uri: Uri) -> Unit,
    onCameraSelected: () -> Unit
) {
    // Importación añadida: androidx.compose.material3.AlertDialog
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text("Seleccionar Fuente de Imagen")
        },
        text = {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Botón simulado para la Galería (el 'uri' devuelto es solo un ejemplo simulado)
                Button(
                    onClick = {
                        // Aquí, en una aplicación real, se lanzaría el selector de galería.
                        // Para que compile, simulamos una URI vacía.
                        onImageSelected(Uri.EMPTY)
                        onDismissRequest()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Abrir Galería")
                }

                // Botón simulado para la Cámara
                Button(
                    onClick = {
                        onCameraSelected()
                        onDismissRequest()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Abrir Cámara")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancelar")
            }
        }
    )
}

// --- TU CÓDIGO ORIGINAL (CON LAS IMPORTACIONES YA ARREGLADAS) ---

/**
 * Pantalla de formulario para estudiantes que incluye un selector de imagen.
 */
@Composable
fun StudentFormScreen() {
    var showImagePicker by remember { mutableStateOf(false) }

    // Ya no debería aparecer el error 'Cannot infer type' ya que 'Uri' está importado.
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    // ... resto del código ...

    // Botón para abrir el selector de imagen
    Button(onClick = { showImagePicker = true }) {
        Text("Seleccionar Foto")
    }

    // Diálogo de selección de imagen
    if (showImagePicker) {
        // Error 5: ¡RESUELTO! ImagePickerDialog ya está definida arriba.
        ImagePickerDialog(
            onDismissRequest = { showImagePicker = false },
            onImageSelected = { uri ->
                selectedImageUri = uri
                // Aquí puedes procesar la imagen seleccionada
            },
            onCameraSelected = {
                // Aquí abres la cámara
                // openCamera()
            }
        )
    }
}
