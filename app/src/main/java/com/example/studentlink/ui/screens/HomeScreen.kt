package com.example.studentlink.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.studentlink.navigation.Screen
import android.util.Log
import com.example.studentlink.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    // Gradiente idéntico al SplashAnimation
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0A0A0A),     // Negro profundo
            Color(0xFF1A1A2E),     // Azul oscuro intenso
            Color(0xFF16213E),     // Azul noche
            Color(0xFF0F3460)      // Azul marino
        )
    )

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(brush = gradientBrush)
            },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            HeaderSection()
            MainContentSection(
                onStudentListClick = {
                    try {
                        navController.navigate(Screen.StudentList.route)
                    } catch (e: Exception) {
                        Log.e("HomeScreen", "Navigation to StudentList failed: ${e.message}")
                    }
                },
                onAboutClick = {
                    try {
                        navController.navigate(Screen.About.route)
                    } catch (e: Exception) {
                        Log.e("HomeScreen", "Navigation to About failed: ${e.message}")
                    }
                }
            )
            FooterSection()
        }
    }
}

@Composable
fun HeaderSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 64.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo con efecto neón similar al splash
        Card(
            modifier = Modifier
                .size(140.dp)
                .clip(RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1A1A2E).copy(alpha = 0.8f)
            ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        // Efecto de borde neón
                        drawCircle(
                            color = Color(0xFF00E5FF).copy(alpha = 0.3f),
                            radius = size.minDimension * 0.48f,
                            center = center
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Imagen PNG con efecto moderno
                Image(
                    painter = painterResource(id = R.drawable.cyanogenmod),
                    contentDescription = "Logo de StudentLink",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(16.dp))
                )

                // Efecto de brillo interno
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .drawBehind {
                            drawCircle(
                                color = Color(0xFF00E5FF).copy(alpha = 0.1f),
                                radius = size.minDimension * 0.4f,
                                center = center
                            )
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Título con efecto neón
        Text(
            text = "StudentLink",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Black
            ),
            color = Color(0xFF00E5FF), // Cyan neón del splash
            textAlign = TextAlign.Center
        )

        // Subtítulo con color elegante del splash
        Text(
            text = "Sistema De Gestión Estudiantil",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFFBB86FC).copy(alpha = 0.9f), // Púrpura del splash
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun MainContentSection(
    onStudentListClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Tarjeta de Gestión de Estudiantes - Estilo neón
        FeatureCard(
            title = "GESTIÓN DE ESTUDIANTES",
            description = "Administra, agrega y edita la información de tus estudiantes de forma eficiente.",
            buttonText = "GESTIONAR ESTUDIANTES",
            onClick = onStudentListClick,
            isPrimary = true,
            cardColor = Color(0xFF1A1A2E).copy(alpha = 0.8f),
            titleColor = Color(0xFF00E5FF), // Cyan neón
            descriptionColor = Color(0xFFBB86FC).copy(alpha = 0.8f) // Púrpura
        )

        // Tarjeta de Acerca de - Estilo neón secundario
        FeatureCard(
            title = "ACERCA DE STUDENTLINK",
            description = "Conoce más sobre las características y el desarrollo de StudentLink",
            buttonText = "ACERCA DE LA APLICACIÓN",
            onClick = onAboutClick,
            isPrimary = false,
            cardColor = Color(0xFF16213E).copy(alpha = 0.8f),
            titleColor = Color(0xFF7C4DFF), // Púrpura eléctrico
            descriptionColor = Color(0xFF64FFDA).copy(alpha = 0.8f) // Verde agua
        )
    }
}

@Composable
fun FeatureCard(
    title: String,
    description: String,
    buttonText: String,
    onClick: () -> Unit,
    isPrimary: Boolean,
    cardColor: Color,
    titleColor: Color,
    descriptionColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Título con color neón
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Descripción con color secundario
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = descriptionColor,
                textAlign = TextAlign.Center,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.2
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Botón primario con efecto neón
            if (isPrimary) {
                Button(
                    onClick = onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00E5FF), // Cyan neón
                        contentColor = Color(0xFF0A0A0A) // Negro para contraste
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 8.dp,
                        pressedElevation = 12.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = buttonText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // Botón secundario con borde neón - CORREGIDO
                OutlinedButton(
                    onClick = onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color(0xFF7C4DFF) // Púrpura eléctrico
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        width = 2.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = buttonText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun FooterSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp, top = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Línea decorativa con color neón
        Divider(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .padding(bottom = 16.dp),
            color = Color(0xFF00E5FF).copy(alpha = 0.3f), // Cyan neón
            thickness = 1.dp
        )

        // Información de versión con icono neón
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = "Desarrollado con amor",
                modifier = Modifier.size(14.dp),
                tint = Color(0xFFFF4081) // Rosa neón del splash
            )
            Text(
                text = "Versión 1.0",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64FFDA).copy(alpha = 0.8f), // Verde agua
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Créditos del desarrollador
        Text(
            text = "Desarrollado con ❤️ por Jose Pablo Miranda Quintanilla",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFBB86FC).copy(alpha = 0.7f), // Púrpura
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Arquitectura MVVM • Jetpack Compose • Material Design 3",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF00E5FF).copy(alpha = 0.5f), // Cyan neón
            textAlign = TextAlign.Center
        )
    }
}

// Paleta de colores oscura inspirada en el splash
private val DarkNeonColorPalette = darkColorScheme(
    primary = Color(0xFF00E5FF),      // Cyan neón principal
    onPrimary = Color(0xFF0A0A0A),    // Negro para contraste
    primaryContainer = Color(0xFF007B91), // Cyan más oscuro
    onPrimaryContainer = Color(0xFF00E5FF),

    secondary = Color(0xFF7C4DFF),    // Púrpura eléctrico
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF5E35B1),
    onSecondaryContainer = Color(0xFFD1C4E9),

    tertiary = Color(0xFFFF4081),     // Rosa neón
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFAD1457),
    onTertiaryContainer = Color(0xFFFF80AB),

    background = Color(0xFF0A0A0A),   // Negro profundo
    onBackground = Color(0xFFE0E0E0),
    surface = Color(0xFF1A1A2E),      // Azul oscuro intenso
    onSurface = Color(0xFFE0E0E0),
    surfaceVariant = Color(0xFF16213E), // Azul noche
    onSurfaceVariant = Color(0xFFC8C8C8),
    outline = Color(0xFF00E5FF).copy(alpha = 0.3f) // Cyan neón suave
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    MaterialTheme(colorScheme = DarkNeonColorPalette) {
        HomeScreen(navController = rememberNavController())
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "HomeScreen Light")
@Composable
fun HomeScreenLightPreview() {
    MaterialTheme(colorScheme = lightColorScheme()) {
        HomeScreen(navController = rememberNavController())
    }
}