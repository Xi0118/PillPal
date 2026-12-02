package com.pillpal.ui.navigation

import android.net.Uri

/**
 * 应用内所有页面的路由定义。
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Scan : Screen("scan")

    object DrugForm : Screen("drug_form/{medicineId}?name={name}&expiryDate={expiryDate}&dosage={dosage}") {
        const val ARG_MEDICINE_ID = "medicineId"
        const val ARG_NAME = "name"
        const val ARG_EXPIRY_DATE = "expiryDate"
        const val ARG_DOSAGE = "dosage"

        fun createRoute(medicineId: Long? = null): String = "drug_form/${medicineId ?: -1L}"

        /**
         * 从扫描结果回填：仅拼接非空字段，值为 URL 编码以兼容中文 / 日期符号。
         */
        fun createRouteFromScan(name: String?, expiryDate: String?, dosage: String?): String {
            val params = buildList {
                name?.takeIf { it.isNotBlank() }?.let { add("name=${Uri.encode(it)}") }
                expiryDate?.takeIf { it.isNotBlank() }?.let { add("expiryDate=${Uri.encode(it)}") }
                dosage?.takeIf { it.isNotBlank() }?.let { add("dosage=${Uri.encode(it)}") }
            }
            val query = if (params.isEmpty()) "" else "?" + params.joinToString("&")
            return "drug_form/-1$query"
        }
    }

    object ExpiryCentre : Screen("expiry_centre")
    object FamilyProfiles : Screen("family_profiles")
}
