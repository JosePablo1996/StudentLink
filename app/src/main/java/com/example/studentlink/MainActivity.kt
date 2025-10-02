package com.example.studentlink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.studentlink.data.repository.StudentRepository
import com.example.studentlink.navigation.AppNavigation
import com.example.studentlink.ui.theme.StudentLinkTheme
import com.example.studentlink.ui.viewmodels.StudentViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        println("🎬 [MAIN ACTIVITY] Aplicación iniciando...")

        // NOTA: SupabaseManager ya se inicializa automáticamente en su objeto companion
        // No es necesario llamar a ningún método initialize()

        setContent {
            StudentLinkTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Usar remember para evitar recrear las dependencias en recomposiciones
                    val context = LocalContext.current
                    val viewModelFactory = remember {
                        println("🏭 [MAIN ACTIVITY] Creando ViewModelFactory...")
                        val studentRepository = StudentRepository(context)
                        StudentViewModelFactory(studentRepository)
                    }

                    AppNavigation(viewModelFactory = viewModelFactory)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        println("🔚 [MAIN ACTIVITY] Activity destruida")
        // Aquí podrías limpiar recursos si es necesario
    }
}