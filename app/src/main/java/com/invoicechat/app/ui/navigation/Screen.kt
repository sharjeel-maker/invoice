package com.invoicechat.app.ui.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Documents : Screen("documents")
    object CreateEditDocument : Screen("create_edit_document?docId={docId}&docType={docType}") {
        fun createRoute(docId: Long? = null, docType: String = "INVOICE"): String {
            return "create_edit_document?docId=${docId ?: -1L}&docType=$docType"
        }
    }
    object DocumentPreview : Screen("document_preview/{docId}") {
        fun createRoute(docId: Long): String = "document_preview/$docId"
    }
    object Clients : Screen("clients")
    object ClientDetail : Screen("client_detail/{clientId}") {
        fun createRoute(clientId: Long): String = "client_detail/$clientId"
    }
    object Catalog : Screen("catalog")
    object BusinessProfile : Screen("business_profile")
    object Templates : Screen("templates")
    object Settings : Screen("settings")
}
