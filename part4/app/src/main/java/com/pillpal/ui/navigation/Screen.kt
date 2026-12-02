package com.pillpal.ui.navigation

/**
 * 应用内所有页面的路由定义。
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Scan : Screen("scan")

    object DrugForm : Screen("drug_form/{medicineId}") {
        const val ARG_MEDICINE_ID = "medicineId"
        fun createRoute(medicineId: Long? = null): String = "drug_form/${medicineId ?: -1L}"
    }

    object ExpiryCentre : Screen("expiry_centre")
    object FamilyProfiles : Screen("family_profiles")
}
