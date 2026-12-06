package com.example.sipengembangandiridtedi.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sipengembangandiridtedi.ui.screens.landing.LandingScreen
import com.example.sipengembangandiridtedi.ui.screens.login.LoginScreen
import com.example.sipengembangandiridtedi.ui.screens.otp.OtpScreen
import com.example.sipengembangandiridtedi.ui.screens.register.RegisterScreen
import com.example.sipengembangandiridtedi.ui.screens.resetpassword.ResetPasswordScreen

sealed class Route(val path: String) {
    data object Landing : Route("landing")
    data object Login : Route("login")
    data object Register : Route("register")
    data object Otp : Route("otp")
    data object ResetPassword : Route("reset_password/{email}/{token}") {
        fun create(email: String, token: String) =
            "reset_password/${Uri.encode(email)}/${Uri.encode(token)}"
    }
}

@Composable
fun AppNavHost(
    onAuthSuccess: () -> Unit,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = Route.Landing.path) {

        composable(Route.Landing.path) {
            LandingScreen(
                onLogin = { navController.navigate(Route.Login.path) },
            )
        }

        composable(Route.Login.path) {
            LoginScreen(
                onBack = { navController.popBackStack() },
                onRegister = { navController.navigate(Route.Register.path) },
                onForgot = { navController.navigate(Route.Otp.path) },
                onSuccess = onAuthSuccess,
            )
        }

        composable(Route.Register.path) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onLogin = { navController.popBackStack() },
                onRegistered = onAuthSuccess,
            )
        }

        composable(Route.Otp.path) {
            OtpScreen(
                onBack = { navController.popBackStack() },
                onConfirmed = { email, resetToken ->
                    navController.navigate(Route.ResetPassword.create(email, resetToken))
                },
            )
        }

        composable(
            route = Route.ResetPassword.path,
            arguments = listOf(
                navArgument("email") { type = NavType.StringType },
                navArgument("token") { type = NavType.StringType },
            ),
        ) { entry ->
            val email = Uri.decode(entry.arguments?.getString("email").orEmpty())
            val token = Uri.decode(entry.arguments?.getString("token").orEmpty())
            ResetPasswordScreen(
                email = email,
                resetToken = token,
                onBack = { navController.popBackStack() },
                onDone = {
                    navController.navigate(Route.Login.path) {
                        popUpTo(Route.Landing.path)
                    }
                },
            )
        }
    }
}
