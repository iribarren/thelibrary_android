package com.biblioteca.android.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.biblioteca.android.domain.model.GamePhase
import com.biblioteca.android.ui.auth.AuthScreen
import com.biblioteca.android.ui.game.chapter.ChapterScreen
import com.biblioteca.android.ui.game.completed.CompletedScreen
import com.biblioteca.android.ui.game.epilogue.EpilogueScreen
import com.biblioteca.android.ui.game.prologue.PrologueScreen
import com.biblioteca.android.ui.home.HomeScreen
import com.biblioteca.android.ui.navigation.PhaseRouter
import com.biblioteca.android.ui.navigation.Routes

@Composable
fun BibliotecaApp(appViewModel: AppViewModel = hiltViewModel()) {
    val startup by appViewModel.startup.collectAsStateWithLifecycle()

    when (val state = startup) {
        Startup.Loading -> LoadingScreen()
        Startup.NeedsAuth -> AuthScreen()
        is Startup.Ready -> GameNavHost(resumePhase = state.resumePhase)
    }
}

@Composable
private fun LoadingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun GameNavHost(resumePhase: GamePhase?) {
    val navController = rememberNavController()
    val startDestination = resumePhase?.let { PhaseRouter.routeFor(it) } ?: Routes.HOME

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.HOME) {
            HomeScreen(onNavigateToPhase = { navController.navigateToPhase(it) })
        }
        composable(Routes.PROLOGUE) {
            PrologueScreen(onNavigateToPhase = { navController.navigateToPhase(it) })
        }
        composable(Routes.CHAPTER) {
            ChapterScreen(onNavigateToPhase = { navController.navigateToPhase(it) })
        }
        composable(Routes.EPILOGUE) {
            EpilogueScreen(onNavigateToPhase = { navController.navigateToPhase(it) })
        }
        composable(Routes.COMPLETED) {
            CompletedScreen(
                onNavigateHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
    }
}

/**
 * Navigates to the screen for [phase], keeping HOME at the root of the back
 * stack so each phase replaces the previous one (matching the web flow).
 */
private fun NavHostController.navigateToPhase(phase: GamePhase) {
    val route = PhaseRouter.routeFor(phase)
    navigate(route) {
        popUpTo(Routes.HOME) { inclusive = false }
        launchSingleTop = true
    }
}
