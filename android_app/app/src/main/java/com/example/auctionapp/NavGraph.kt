package com.example.auctionapp

import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auctionapp.ui.auction.AuctionDetailScreen
import com.example.auctionapp.ui.auction.AuctionListScreen
import com.example.auctionapp.ui.auth.AuthViewModel
import com.example.auctionapp.ui.auth.LoginScreen
import com.example.auctionapp.ui.auth.RegisterScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val AUCTION_LIST = "auction_list"
    const val AUCTION_DETAIL = "auction_detail"
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    // The AuthViewModel is scoped to the NavHost, so it's shared between login and register screens.
    val authViewModel: AuthViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    // Navigate to the main app screen and clear the auth back stack
                    navController.navigate(Routes.AUCTION_LIST) {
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
                    // Navigate to the main app screen and clear the auth back stack
                    navController.navigate(Routes.AUCTION_LIST) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() } // Go back to the login screen
            )
        }
        composable(Routes.AUCTION_LIST) {
            AuctionListScreen(
                onAuctionClick = { auctionId ->
                    navController.navigate("${Routes.AUCTION_DETAIL}/$auctionId")
                }
            )
        }
        composable(
            route = "${Routes.AUCTION_DETAIL}/{auctionId}",
            arguments = listOf(navArgument("auctionId") { type = NavType.IntType })
        ) {
            // The AuctionDetailViewModel will be automatically created with the auctionId from the route.
            AuctionDetailScreen()
        }
    }
}
