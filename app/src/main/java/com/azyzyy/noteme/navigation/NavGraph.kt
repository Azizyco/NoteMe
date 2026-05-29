package com.azyzyy.noteme.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.azyzyy.noteme.ui.screens.*
import com.azyzyy.noteme.ui.viewmodel.AuthViewModel
import com.azyzyy.noteme.ui.viewmodel.NoteViewModel

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val ADD_EDIT = "add_edit/{noteId}"
    const val REMINDER = "reminder/{noteId}"

    fun addEdit(noteId: String = "new") = "add_edit/$noteId"
    fun reminder(noteId: String) = "reminder/$noteId"
}

@Composable
fun NoteNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    noteViewModel: NoteViewModel,
    isLoggedIn: Boolean
) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(
                isLoggedIn = isLoggedIn,
                onReady = { loggedIn ->
                    val dest = if (loggedIn) Routes.HOME else Routes.LOGIN
                    navController.navigate(dest) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                viewModel = noteViewModel,
                onAddNote = { navController.navigate(Routes.addEdit()) },
                onNoteClick = { noteId -> navController.navigate(Routes.addEdit(noteId)) },
                onSignOut = {
                    authViewModel.signOut()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.ADD_EDIT,
            arguments = listOf(navArgument("noteId") { type = NavType.StringType })
        ) { backStack ->
            val noteId = backStack.arguments?.getString("noteId") ?: "new"
            AddEditNoteScreen(
                noteId = noteId,
                viewModel = noteViewModel,
                onNavigateBack = { navController.popBackStack() },
                onReminderSet = {
                    // Kembali ke Home setelah set reminder — ReminderScreen hanya muncul saat notifikasi ditap
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.REMINDER,
            arguments = listOf(navArgument("noteId") { type = NavType.StringType }),
            deepLinks = listOf(navDeepLink { uriPattern = "noteme://reminder/{noteId}" })
        ) { backStack ->
            val noteId = backStack.arguments?.getString("noteId") ?: ""
            ReminderScreen(
                noteId = noteId,
                viewModel = noteViewModel,
                onNavigateBack = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}
