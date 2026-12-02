package com.pillpal.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pillpal.ui.screens.drugform.DrugFormScreen
import com.pillpal.ui.screens.expiry.ExpiryCentreScreen
import com.pillpal.ui.screens.family.FamilyProfilesScreen
import com.pillpal.ui.screens.home.HomeScreen
import com.pillpal.ui.screens.scan.ScanScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToScan = { navController.navigate(Screen.Scan.route) },
                onNavigateToDrugForm = { navController.navigate(Screen.DrugForm.createRoute()) },
                onNavigateToExpiry = { navController.navigate(Screen.ExpiryCentre.route) },
                onNavigateToFamily = { navController.navigate(Screen.FamilyProfiles.route) }
            )
        }
        composable(Screen.Scan.route) {
            ScanScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Screen.DrugForm.route,
            arguments = listOf(
                navArgument(Screen.DrugForm.ARG_MEDICINE_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            DrugFormScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
        composable(Screen.ExpiryCentre.route) {
            ExpiryCentreScreen(
                onBack = { navController.popBackStack() },
                onMedicineClick = { id -> navController.navigate(Screen.DrugForm.createRoute(id)) }
            )
        }
        composable(Screen.FamilyProfiles.route) {
            FamilyProfilesScreen(onBack = { navController.popBackStack() })
        }
    }
}
