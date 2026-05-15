package com.nammamistri.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nammamistri.app.core.datastore.TokenDataStore
import com.nammamistri.app.ui.screens.auth.LoginScreen
import com.nammamistri.app.ui.screens.auth.RegisterScreen
import com.nammamistri.app.ui.screens.home.HomeScreen
import com.nammamistri.app.ui.screens.project.CreateProjectScreen
import com.nammamistri.app.ui.screens.project.JoinProjectScreen
import com.nammamistri.app.ui.screens.project.MistriDashboard
import com.nammamistri.app.ui.screens.project.UserDashboard
import com.nammamistri.app.ui.screens.material.MaterialListScreen
import com.nammamistri.app.ui.screens.material.CalculatorScreen
import com.nammamistri.app.ui.screens.labor.LaborDiaryScreen
import com.nammamistri.app.ui.screens.labor.WorkerDetailScreen
import com.nammamistri.app.ui.screens.photo.PhotoScreen
import com.nammamistri.app.ui.screens.settings.LanguageScreen

@Composable
fun AppNavGraph(
    tokenDataStore: TokenDataStore = hiltViewModel<NavViewModel>().tokenDataStore
) {
    val navController = rememberNavController()
    val token by tokenDataStore.tokenFlow.collectAsState(initial = null)
    val startDestination = if (token != null) Routes.HOME else Routes.LOGIN

    NavHost(
        navController    = navController,
        startDestination = startDestination
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { _ ->
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToCreate   = { navController.navigate(Routes.CREATE_PROJECT) },
                onNavigateToJoin     = { navController.navigate(Routes.JOIN_PROJECT) },
                onOpenProject        = { projectId, projectName, role ->
                    if (role == "mistri") {
                        navController.navigate("mistri_dashboard/$projectId/$projectName")
                    } else {
                        navController.navigate("user_dashboard/$projectId/$projectName")
                    }
                },
                onNavigateToLanguage = { navController.navigate(Routes.LANGUAGE) },
                onLogout             = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.CREATE_PROJECT) {
            CreateProjectScreen(
                onProjectCreated = { navController.popBackStack() },
                onBack           = { navController.popBackStack() }
            )
        }

        composable(Routes.JOIN_PROJECT) {
            JoinProjectScreen(
                onProjectJoined = { navController.popBackStack() },
                onBack          = { navController.popBackStack() }
            )
        }

        composable(
            Routes.MISTRI_DASHBOARD,
            arguments = listOf(
                navArgument("projectId")   { type = NavType.StringType },
                navArgument("projectName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            MistriDashboard(
                projectId              = backStackEntry.arguments?.getString("projectId") ?: "",
                projectName            = backStackEntry.arguments?.getString("projectName") ?: "",
                onNavigateToMaterials  = { pid -> navController.navigate("material_list/$pid") },
                onNavigateToCalculator = { pid -> navController.navigate("calculator/$pid") },
                onNavigateToLabor      = { pid -> navController.navigate("labor_diary/$pid") },
                onNavigateToPhotos     = { pid -> navController.navigate("photos/$pid/true") },
                onBack                 = { navController.popBackStack() }
            )
        }

        composable(
            Routes.USER_DASHBOARD,
            arguments = listOf(
                navArgument("projectId")   { type = NavType.StringType },
                navArgument("projectName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            UserDashboard(
                projectId              = backStackEntry.arguments?.getString("projectId") ?: "",
                projectName            = backStackEntry.arguments?.getString("projectName") ?: "",
                onNavigateToMaterials  = { pid -> navController.navigate("material_list/$pid") },
                onNavigateToCalculator = { pid -> navController.navigate("calculator/$pid") },
                onNavigateToLabor      = { pid -> navController.navigate("labor_diary/$pid") },
                onNavigateToPhotos     = { pid -> navController.navigate("photos/$pid/false") },
                onBack                 = { navController.popBackStack() }
            )
        }

        composable(
            Routes.MATERIAL_LIST,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            MaterialListScreen(
                projectId = backStackEntry.arguments?.getString("projectId") ?: "",
                onBack    = { navController.popBackStack() }
            )
        }

        composable(
            Routes.CALCULATOR,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            CalculatorScreen(
                projectId = backStackEntry.arguments?.getString("projectId") ?: "",
                onBack    = { navController.popBackStack() }
            )
        }

        composable(
            Routes.LABOR_DIARY,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            LaborDiaryScreen(
                projectId     = backStackEntry.arguments?.getString("projectId") ?: "",
                onWorkerClick = { workerId, workerName, projectId ->
                    navController.navigate("worker_detail/$workerId/$workerName/$projectId")
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Routes.WORKER_DETAIL,
            arguments = listOf(
                navArgument("workerId")   { type = NavType.StringType },
                navArgument("workerName") { type = NavType.StringType },
                navArgument("projectId")  { type = NavType.StringType }
            )
        ) { backStackEntry ->
            WorkerDetailScreen(
                workerId   = backStackEntry.arguments?.getString("workerId") ?: "",
                workerName = backStackEntry.arguments?.getString("workerName") ?: "",
                projectId  = backStackEntry.arguments?.getString("projectId") ?: "",
                onBack     = { navController.popBackStack() }
            )
        }

        composable(
            Routes.PHOTOS,
            arguments = listOf(
                navArgument("projectId") { type = NavType.StringType },
                navArgument("isMistri")  { type = NavType.StringType }
            )
        ) { backStackEntry ->
            PhotoScreen(
                projectId = backStackEntry.arguments?.getString("projectId") ?: "",
                isMistri  = backStackEntry.arguments?.getString("isMistri") == "true",
                onBack    = { navController.popBackStack() }
            )
        }

        composable(Routes.LANGUAGE) {
            LanguageScreen(onBack = { navController.popBackStack() })
        }
    }
}