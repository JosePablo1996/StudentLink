package com.example.studentlink.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

/**
 * Pantalla About que muestra la estructura y funcionamiento de la aplicación
 *
 * Desarrollado con ❤️ por Jose Pablo Miranda Quintanilla
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(navController: NavController) {
    // Usando la paleta de colores de Material Theme
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Acerca de StudentLink",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Architecture,
                            contentDescription = "Arquitectura",
                            tint = primaryColor,
                            modifier = Modifier
                                .height(56.dp)
                                .width(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "StudentLink",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            color = onSurfaceColor
                        )
                        Text(
                            text = "Sistema de Gestión de Estudiantes",
                            style = MaterialTheme.typography.bodyLarge,
                            color = secondaryColor,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Arquitectura MVVM",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Descripción general
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Descripción",
                                tint = secondaryColor
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "📱 Descripción General",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = onSurfaceColor
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "StudentLink es una aplicación para la gestión integral de estudiantes, " +
                                    "desarrollada con las mejores prácticas de Android y arquitectura limpia. " +
                                    "Combina una interfaz intuitiva con un backend robusto para ofrecer " +
                                    "operaciones CRUD completas con almacenamiento en la nube.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Justify,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.2
                        )
                    }
                }

                // Arquitectura
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Layers,
                                contentDescription = "Arquitectura",
                                tint = primaryColor
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "🏗️ Arquitectura MVVM",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = onSurfaceColor
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        ArchitectureLayer(
                            icon = Icons.Default.PhoneAndroid,
                            title = "UI Layer (Compose)",
                            description = "Interfaz de usuario reactiva con Jetpack Compose",
                            color = primaryColor
                        )

                        ArchitectureLayer(
                            icon = Icons.Default.Dashboard,
                            title = "ViewModel Layer",
                            description = "Gestiona el estado de la UI y coordina con el repositorio",
                            color = secondaryColor
                        )

                        ArchitectureLayer(
                            icon = Icons.Default.Storage,
                            title = "Repository Layer",
                            description = "Abstracción de fuentes de datos (local y remoto)",
                            color = tertiaryColor
                        )

                        ArchitectureLayer(
                            icon = Icons.Default.Architecture,
                            title = "Data Layer",
                            description = "Modelos de datos y servicios de API",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Estructura de Proyecto
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = "Estructura",
                                tint = tertiaryColor
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "📁 Estructura del Proyecto",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = onSurfaceColor
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        ProjectStructureItem("📊 data/", "Capa de datos y modelos", primaryColor)
                        ProjectStructureItem("  └── api/", "Comunicación HTTP con FastAPI", primaryColor.copy(alpha = 0.8f))
                        ProjectStructureItem("  └── model/", "Modelos de datos y entidades", primaryColor.copy(alpha = 0.8f))
                        ProjectStructureItem("  └── repository/", "Lógica de acceso a datos", primaryColor.copy(alpha = 0.8f))

                        ProjectStructureItem("🎨 ui/", "Capa de presentación", secondaryColor)
                        ProjectStructureItem("  └── screens/", "Pantallas con Compose", secondaryColor.copy(alpha = 0.8f))
                        ProjectStructureItem("  └── components/", "Componentes reutilizables", secondaryColor.copy(alpha = 0.8f))

                        ProjectStructureItem("⚡ viewmodel/", "Lógica de negocio y estado", tertiaryColor)
                        ProjectStructureItem("  └── StudentViewModel", "Gestión de estudiantes", tertiaryColor.copy(alpha = 0.8f))
                    }
                }

                // Tecnologías Utilizadas
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = "Tecnologías",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "🛠️ Tecnologías y Librerías",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = onSurfaceColor
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        TechItem("Android Jetpack Compose", "UI declarativa moderna", primaryColor)
                        TechItem("ViewModel & LiveData", "Gestion del ciclo de vida", secondaryColor)
                        TechItem("Coroutines & Flow", "Programación asíncrona", tertiaryColor)
                        TechItem("Retrofit2", "Cliente HTTP para FastAPI", primaryColor)
                        TechItem("Room Database", "Almacenamiento local (opcional)", secondaryColor)
                        TechItem("Coil", "Carga y cache de imágenes", tertiaryColor)
                        TechItem("FastAPI", "Backend Python con Supabase", primaryColor)
                        TechItem("Supabase Postgres", "Base de datos en la nube", secondaryColor)
                    }
                }

                // Flujo de Datos
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "Flujo de datos",
                                tint = tertiaryColor
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "🔄 Flujo de Datos",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = onSurfaceColor
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        DataFlowStep("1. UI → ViewModel", "Usuario interactúa con la interfaz", primaryColor)
                        DataFlowStep("2. ViewModel → Repository", "Solicita operaciones CRUD", secondaryColor)
                        DataFlowStep("3. Repository → FastAPI", "Envía peticiones HTTP", tertiaryColor)
                        DataFlowStep("4. FastAPI → Supabase", "Persiste en PostgreSQL", primaryColor)
                        DataFlowStep("5. Supabase → FastAPI → App", "Retorna datos actualizados", secondaryColor)
                        DataFlowStep("6. ViewModel → UI", "Actualiza estado reactivo", tertiaryColor)
                    }
                }

                // Funcionalidades Principales
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Funcionalidades",
                                tint = secondaryColor
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "⭐ Funcionalidades Principales",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = onSurfaceColor
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        FeatureItem("🎯", "CRUD completo de estudiantes", primaryColor)
                        FeatureItem("🖼️", "Subida de fotos de perfil", secondaryColor)
                        FeatureItem("⚡", "Validación de datos en tiempo real", tertiaryColor)
                        FeatureItem("🎨", "Interfaz moderna con Material Design 3", primaryColor)
                        FeatureItem("☁️", "Sincronización con base de datos en la nube", secondaryColor)
                        FeatureItem("🔄", "Manejo de estados de carga y error", tertiaryColor)
                        FeatureItem("🧭", "Navegación entre pantallas", primaryColor)
                    }
                }

                // Footer
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Desarrollado con amor",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .height(40.dp)
                                .width(40.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Desarrollado con ❤️ por",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Jose Pablo Miranda Quintanilla",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = onSurfaceColor
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Arquitectura MVVM • Código limpio • Mejores prácticas",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ArchitectureLayer(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = color,
            modifier = Modifier
                .width(28.dp)
                .height(28.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.1
            )
        }
    }
}

@Composable
private fun ProjectStructureItem(path: String, description: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = path,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = color,
            modifier = Modifier.width(140.dp)
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TechItem(tech: String, description: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = "• $tech",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = color,
            modifier = Modifier.width(200.dp)
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DataFlowStep(step: String, description: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = step,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.width(160.dp)
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FeatureItem(icon: String, feature: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = icon,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.width(32.dp)
        )
        Text(
            text = feature,
            style = MaterialTheme.typography.bodyMedium,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}