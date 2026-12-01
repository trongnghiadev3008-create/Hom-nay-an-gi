package com.lttbdt.homnayangi.core.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.lttbdt.homnayangi.core.components.BottomNavBar
import com.lttbdt.homnayangi.core.theme.BackgroundDark
import com.lttbdt.homnayangi.data.repository.FoodRepository
import com.lttbdt.homnayangi.ui.auth.ForgotPasswordScreen
import com.lttbdt.homnayangi.ui.auth.LoginScreen
import com.lttbdt.homnayangi.ui.auth.RegisterScreen
import com.lttbdt.homnayangi.ui.auth.WelcomeScreen
import com.lttbdt.homnayangi.ui.explore.ExploreScreen
import com.lttbdt.homnayangi.ui.explore.FavoriteScreen
import com.lttbdt.homnayangi.ui.explore.FoodDetailScreen
import com.lttbdt.homnayangi.ui.profile.HistoryScreen
import com.lttbdt.homnayangi.ui.profile.ProfileScreen
import com.lttbdt.homnayangi.ui.spin.HomeSpinScreen

object AppRoutes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val HOME_SPIN = "home_spin"
    const val EXPLORE = "explore"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
    const val HISTORY = "history"
    const val FOOD_DETAIL = "food_detail/{foodId}"

    fun foodDetail(foodId: String) = "food_detail/$foodId"
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Check active Firebase user OR Local Guest Session on startup
    val startDestination = remember {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            FoodRepository.syncFromFirebaseUser(currentUser)
            AppRoutes.HOME_SPIN
        } else if (FoodRepository.hasActiveSession()) {
            FoodRepository.syncFromFirebaseUser(null)
            AppRoutes.HOME_SPIN
        } else {
            AppRoutes.WELCOME
        }
    }

    val mainTabRoutes = setOf(
        AppRoutes.HOME_SPIN,
        AppRoutes.EXPLORE,
        AppRoutes.FAVORITES,
        AppRoutes.PROFILE
    )
    val showBottomBar = currentRoute in mainTabRoutes

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BackgroundDark,
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { targetRoute ->
                        if (targetRoute != currentRoute) {
                            navController.navigate(targetRoute) {
                                popUpTo(AppRoutes.HOME_SPIN) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppRoutes.WELCOME) {
                WelcomeScreen(
                    onNavigateToLogin = {
                        navController.navigate(AppRoutes.LOGIN)
                    },
                    onNavigateToRegister = {
                        navController.navigate(AppRoutes.REGISTER)
                    },
                    onAuthSuccess = {
                        navController.navigate(AppRoutes.HOME_SPIN) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(AppRoutes.LOGIN) {
                LoginScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNavigateToRegister = {
                        navController.navigate(AppRoutes.REGISTER)
                    },
                    onNavigateToForgotPassword = {
                        navController.navigate(AppRoutes.FORGOT_PASSWORD)
                    },
                    onLoginSuccess = {
                        navController.navigate(AppRoutes.HOME_SPIN) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(AppRoutes.REGISTER) {
                RegisterScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNavigateToLogin = {
                        navController.navigate(AppRoutes.LOGIN) {
                            popUpTo(AppRoutes.WELCOME) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onRegisterSuccess = {
                        navController.navigate(AppRoutes.HOME_SPIN) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(AppRoutes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(
                    onBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(AppRoutes.HOME_SPIN) {
                HomeSpinScreen(
                    onFoodClick = { foodId ->
                        navController.navigate(AppRoutes.foodDetail(foodId))
                    },
                    onHistoryClick = {
                        navController.navigate(AppRoutes.HISTORY)
                    },
                    onExploreClick = {
                        navController.navigate(AppRoutes.EXPLORE) {
                            popUpTo(AppRoutes.HOME_SPIN) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(AppRoutes.EXPLORE) {
                ExploreScreen(
                    onFoodClick = { foodId ->
                        navController.navigate(AppRoutes.foodDetail(foodId))
                    }
                )
            }

            composable(AppRoutes.FAVORITES) {
                FavoriteScreen(
                    onFoodClick = { foodId ->
                        navController.navigate(AppRoutes.foodDetail(foodId))
                    },
                    onExploreMoreClick = {
                        navController.navigate(AppRoutes.EXPLORE) {
                            popUpTo(AppRoutes.HOME_SPIN) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(AppRoutes.PROFILE) {
                ProfileScreen(
                    onNavigateToHistory = {
                        navController.navigate(AppRoutes.HISTORY)
                    },
                    onNavigateToFavorites = {
                        navController.navigate(AppRoutes.FAVORITES) {
                            popUpTo(AppRoutes.HOME_SPIN) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToUpgradeRegister = {
                        navController.navigate(AppRoutes.REGISTER)
                    },
                    onLogoutToWelcome = {
                        navController.navigate(AppRoutes.WELCOME) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(AppRoutes.HISTORY) {
                HistoryScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onSpinContinueClick = {
                        navController.navigate(AppRoutes.HOME_SPIN) {
                            popUpTo(AppRoutes.HOME_SPIN) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onFoodClick = { foodId ->
                        navController.navigate(AppRoutes.foodDetail(foodId))
                    }
                )
            }

            composable(
                route = AppRoutes.FOOD_DETAIL,
                arguments = listOf(navArgument("foodId") { type = NavType.StringType })
            ) { backStackEntry ->
                val foodId = backStackEntry.arguments?.getString("foodId").orEmpty()
                FoodDetailScreen(
                    foodId = foodId,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
