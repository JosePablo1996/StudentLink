package com.example.studentlink.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studentlink.ui.screens.SplashAnimation // ✅ Agregar esta importación
import com.example.studentlink.ui.screens.HomeScreen
import com.example.studentlink.ui.screens.StudentFormScreen
import com.example.studentlink.ui.screens.StudentListScreen
import com.example.studentlink.ui.screens.AboutScreen
import com.example.studentlink.ui.viewmodels.StudentViewModel
import com.example.studentlink.ui.viewmodels.StudentViewModelFactory

/**
 * Define la estructura de navegación de la aplicación usando Jetpack Compose Navigation.
 */
@Composable
fun AppNavigation(
    viewModelFactory: StudentViewModelFactory
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route // ✅ Cambiar a splash como inicio
    ) {
        // ✅ Pantalla de Splash/Animación
        composable(Screen.Splash.route) {
            SplashAnimation(navController = navController)
        }

        // Pantalla de Inicio - HomeScreen
        composable(Screen.Home.route) {
            HomeScreen(
                navController = navController
            )
        }

        // Pantalla principal: Lista de estudiantes
        composable(Screen.StudentList.route) {
            val studentViewModel: StudentViewModel = viewModel(
                factory = viewModelFactory
            )

            StudentListScreen(
                onAddStudent = {
                    navController.navigate("${Screen.StudentForm.route}/-1")
                },
                onEditStudent = { studentId ->
                    navController.navigate("${Screen.StudentForm.route}/$studentId")
                },
                onBack = { navController.popBackStack() },
                viewModel = studentViewModel
            )
        }

        // Pantalla de Formulario (Agregar/Editar Estudiante)
        composable(
            route = "${Screen.StudentForm.route}/{${Screen.ARG_STUDENT_ID}}",
            arguments = listOf(
                navArgument(Screen.ARG_STUDENT_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val studentId = backStackEntry.arguments?.getLong(Screen.ARG_STUDENT_ID)?.takeIf { it != -1L }
            val studentViewModel: StudentViewModel = viewModel(
                factory = viewModelFactory
            )

            StudentFormScreen(
                studentId = studentId,
                onBack = { navController.popBackStack() },
                onSaveSuccess = { navController.popBackStack() },
                viewModel = studentViewModel
            )
        }

        // Pantalla About
        composable(Screen.About.route) {
            AboutScreen(navController = navController)
        }
    }
}

/**
 * Rutas y Argumentos de la pantalla.
 */
sealed class Screen(val route: String) {
    object Splash : Screen("splash") // ✅ Nueva ruta para splash
    object Home : Screen("home")
    object StudentList : Screen("student_list")
    object StudentForm : Screen("student_form")
    object About : Screen("about")

    // Constante para el argumento de navegación
    companion object {
        const val ARG_STUDENT_ID = "studentId"
    }
}