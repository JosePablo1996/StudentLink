package com.example.studentlink.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashAnimation(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    // Animaciones mejoradas
    val scaleAnim = remember { Animatable(0f) }
    val rotationAnim = remember { Animatable(0f) }
    val alphaAnim = remember { Animatable(0f) }
    val pulseAnim = remember { Animatable(1f) }
    val textAlphaAnim = remember { Animatable(0f) }
    val subtitleAlphaAnim = remember { Animatable(0f) }
    val glowAnim = remember { Animatable(0f) }
    val textScaleAnim = remember { Animatable(0.8f) }
    val subtitleScaleAnim = remember { Animatable(0.9f) }

    // Control para el bucle de puntos
    val dotsState = remember { Animatable(0f) }

    // Iniciar animaciones cuando se compone
    LaunchedEffect(Unit) {
        // Iniciar animación de puntos
        launchDotsAnimation(dotsState)

        // Secuencia de animaciones mejorada y más fluida
        delay(200) // Delay inicial reducido

        // Animación de glow suave
        glowAnim.animateTo(1f, animationSpec = tween(durationMillis = 800))

        // Animación de entrada principal con mejor timing
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )

        // Fade in del logo con delay escalonado
        delay(100)
        alphaAnim.animateTo(1f, animationSpec = tween(durationMillis = 600))

        // Rotación continua mejorada
        rotationAnim.animateTo(
            targetValue = 360f,
            animationSpec = tween(durationMillis = 1800, easing = androidx.compose.animation.core.EaseInOut)
        )

        // Animación de pulso refinada
        repeat(2) {
            pulseAnim.animateTo(1.15f, animationSpec = tween(durationMillis = 300))
            pulseAnim.animateTo(0.98f, animationSpec = tween(durationMillis = 300))
        }
        pulseAnim.animateTo(1f, animationSpec = tween(durationMillis = 150))

        // Texto principal con animación escalonada
        delay(300)
        textAlphaAnim.animateTo(1f, animationSpec = tween(durationMillis = 700))
        textScaleAnim.animateTo(1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )

        // Subtítulo con entrada elegante
        delay(150)
        subtitleAlphaAnim.animateTo(1f, animationSpec = tween(durationMillis = 600))
        subtitleScaleAnim.animateTo(1f,
            animationSpec = tween(durationMillis = 500, easing = androidx.compose.animation.core.EaseOut)
        )

        // Esperar y navegar al home
        delay(1200)
        navController.navigate("home") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A0A0A),     // Negro profundo
                        Color(0xFF1A1A2E),     // Azul oscuro intenso
                        Color(0xFF16213E),     // Azul noche
                        Color(0xFF0F3460)      // Azul marino
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Logo animado mejorado
        EnhancedCyanogenModStyleLogo(
            scale = scaleAnim.value,
            rotation = rotationAnim.value,
            alpha = alphaAnim.value,
            pulse = pulseAnim.value,
            glow = glowAnim.value,
            modifier = Modifier.size(200.dp)
        )

        // Texto principal con tipografía mejorada y efecto neón
        Text(
            text = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        color = Color(0xFF00E5FF).copy(alpha = textAlphaAnim.value),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.SansSerif
                    )
                ) {
                    append("Student")
                }
                withStyle(
                    style = SpanStyle(
                        color = Color(0xFF7C4DFF).copy(alpha = textAlphaAnim.value),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif
                    )
                ) {
                    append("Link")
                }
            },
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 100.dp)
                .scale(textScaleAnim.value)
        )

        // Subtítulo con tipografía moderna y gradiente
        Text(
            text = "SISTEMA DE GESTIÓN ESTUDIANTIL",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 1.2.sp
            ),
            color = Color(0xFFBB86FC).copy(alpha = subtitleAlphaAnim.value),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 70.dp)
                .scale(subtitleScaleAnim.value)
        )

        // Texto de carga animado mejorado
        EnhancedLoadingText(
            dotsState = dotsState,
            alpha = subtitleAlphaAnim.value * 0.8f,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
        )
    }
}

// Función segura para la animación de puntos
private suspend fun launchDotsAnimation(dotsState: Animatable<Float, *>) {
    var elapsedTime = 0L
    val totalAnimationTime = 5000L // 5 segundos máximo

    while (elapsedTime < totalAnimationTime) {
        dotsState.animateTo(1f, animationSpec = tween(durationMillis = 400, easing = androidx.compose.animation.core.EaseInOut))
        dotsState.animateTo(0f, animationSpec = tween(durationMillis = 400, easing = androidx.compose.animation.core.EaseInOut))
        elapsedTime += 800L
    }
    dotsState.snapTo(0f)
}

@Composable
fun EnhancedCyanogenModStyleLogo(
    scale: Float,
    rotation: Float,
    alpha: Float,
    pulse: Float,
    glow: Float,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
    ) {
        // Aplicar transformaciones
        scale(scale = scale * pulse, pivot = center) {
            rotate(degrees = rotation, pivot = center) {

                // Colores mejorados - tema oscuro futurista
                val primaryColor = Color(0xFF00E5FF)    // Cyan neón brillante
                val secondaryColor = Color(0xFF7C4DFF)  // Púrpura eléctrico
                val accentColor = Color(0xFFFF4081)     // Rosa neón
                val glowColor = Color(0xFF18FFFF)       // Cyan neón para glow
                val darkBlue = Color(0xFF1A237E)        // Azul oscuro

                // Efecto de glow exterior animado mejorado
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = alpha * glow * 0.3f),
                            glowColor.copy(alpha = alpha * glow * 0.1f),
                            Color.Transparent
                        )
                    ),
                    radius = size.minDimension * 0.5f,
                    center = center
                )

                // Círculo exterior con gradiente
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            darkBlue.copy(alpha = alpha * 0.8f),
                            darkBlue.copy(alpha = alpha * 0.4f)
                        )
                    ),
                    radius = size.minDimension * 0.4f,
                    center = center
                )

                // Círculo intermedio animado con gradiente
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            secondaryColor.copy(alpha = alpha * 0.9f),
                            secondaryColor.copy(alpha = alpha * 0.5f)
                        )
                    ),
                    radius = size.minDimension * 0.32f * pulse,
                    center = center
                )

                // Círculo interior brillante con borde animado
                drawCircle(
                    color = primaryColor.copy(alpha = alpha),
                    radius = size.minDimension * 0.22f,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = size.minDimension * 0.025f * pulse
                    )
                )

                // Círculo interior con gradiente sutil
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = alpha * 0.3f),
                            primaryColor.copy(alpha = alpha * 0.1f)
                        )
                    ),
                    radius = size.minDimension * 0.19f,
                    center = center
                )

                // Elementos geométricos optimizados con mejor rendimiento
                val elementCount = 12
                val elementWidth = size.minDimension * 0.035f

                for (i in 0 until elementCount) {
                    val angle = (i * 360f / elementCount) + rotation * 1.5f
                    val radians = Math.toRadians(angle.toDouble()).toFloat()

                    val startRadius = size.minDimension * 0.15f
                    val endRadius = size.minDimension * 0.36f

                    val startX = center.x + startRadius * cos(radians)
                    val startY = center.y + startRadius * sin(radians)
                    val endX = center.x + endRadius * cos(radians)
                    val endY = center.y + endRadius * sin(radians)

                    // Líneas radiales con colores dinámicos
                    val lineColor = when (i % 3) {
                        0 -> primaryColor
                        1 -> accentColor
                        else -> secondaryColor
                    }

                    drawLine(
                        color = lineColor.copy(alpha = alpha * 0.7f),
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = elementWidth * pulse,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )

                    // Puntos en los extremos con efecto de brillo
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = alpha * 0.9f),
                                lineColor.copy(alpha = alpha * 0.6f)
                            )
                        ),
                        radius = elementWidth * 0.7f * pulse,
                        center = Offset(endX, endY)
                    )
                }

                // Centro brillante con gradiente
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = alpha),
                            primaryColor.copy(alpha = alpha * 0.6f)
                        )
                    ),
                    radius = size.minDimension * 0.07f * pulse,
                    center = center
                )
            }
        }
    }
}

@Composable
fun EnhancedLoadingText(
    dotsState: Animatable<Float, *>,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    val dots = when {
        dotsState.value < 0.33f -> " ."
        dotsState.value < 0.66f -> " . ."
        else -> " . . ."
    }

    Text(
        text = "Cargando$dots",
        style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.5.sp
        ),
        color = Color(0xFF64FFDA).copy(alpha = alpha),
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun SplashAnimationPreview() {
    MaterialTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            EnhancedCyanogenModStyleLogo(
                scale = 1f,
                rotation = 45f,
                alpha = 1f,
                pulse = 1f,
                glow = 1f,
                modifier = Modifier
                    .size(200.dp)
                    .align(Alignment.Center)
            )

            Text(
                text = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            color = Color(0xFF00E5FF),
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    ) {
                        append("Student")
                    }
                    withStyle(
                        style = SpanStyle(
                            color = Color(0xFF7C4DFF),
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Black
                        )
                    ) {
                        append("Link")
                    }
                },
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 100.dp)
            )

            Text(
                text = "SISTEMA DE GESTIÓN ESTUDIANTIL",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = Color(0xFFBB86FC),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 70.dp)
            )

            Text(
                text = "Cargando . . .",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                ),
                color = Color(0xFF64FFDA),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 40.dp)
            )
        }
    }
}