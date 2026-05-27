package com.example.elasaude.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.example.elasaude.ui.screens.*
import com.example.elasaude.viewmodel.AuthViewModel
import com.example.elasaude.viewmodel.ProfessionalsViewModel
import com.example.elasaude.viewmodel.AppointmentsViewModel

@Composable
fun AppNavigation(navController: NavHostController) {

    val authVM: AuthViewModel = viewModel()
    val profVM: ProfessionalsViewModel = viewModel()
    val appointmentsVM: AppointmentsViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {

        /** LOGIN **/
        composable(Routes.LOGIN) {
            LoginScreen(
                navController = navController,
                authVM = authVM
            )
        }

        /** CADASTRO **/
        composable(Routes.REGISTER) {
            RegisterScreen(
                navController = navController,
                authVM = authVM
            )
        }

        /** PROFISSIONAIS **/
        composable(Routes.PROFESSIONALS) {
            ProfessionalsScreen(
                navController = navController,
                profVM = profVM
            )
        }

        /** AGENDAR **/
        composable(
            route = "schedule/{profId}",
            arguments = listOf(
                navArgument("profId") { type = NavType.StringType }
            )
        ) { backStack ->
            val profId = backStack.arguments?.getString("profId") ?: ""

            ScheduleScreen(
                navController = navController,
                profIdStr = profId,
                appointmentsVM = appointmentsVM,
                authVM = authVM,
                professionalsVM = profVM
            )
        }

        /** MEUS AGENDAMENTOS **/
        composable(Routes.APPOINTMENTS) {
            AppointmentsScreen(
                navController = navController,
                appointmentsVM = appointmentsVM,
                authVM = authVM,
                profVM = profVM
            )
        }

        /** RECUPERAR SENHA **/
        composable(Routes.RECOVER) {
            RecoverScreen(
                navController = navController,
                authVM = authVM
            )
        }
    }
}
