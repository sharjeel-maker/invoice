package com.invoicechat.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.invoicechat.app.data.local.AppDatabase
import com.invoicechat.app.data.model.DocType
import com.invoicechat.app.data.repository.InvoiceRepository
import com.invoicechat.app.ui.catalog.CatalogScreen
import com.invoicechat.app.ui.catalog.CatalogViewModel
import com.invoicechat.app.ui.client.ClientDetailScreen
import com.invoicechat.app.ui.client.ClientListScreen
import com.invoicechat.app.ui.client.ClientViewModel
import com.invoicechat.app.ui.components.BottomNavBar
import com.invoicechat.app.ui.dashboard.DashboardScreen
import com.invoicechat.app.ui.dashboard.DashboardViewModel
import com.invoicechat.app.ui.document.CreateDocumentViewModel
import com.invoicechat.app.ui.document.CreateEditDocumentScreen
import com.invoicechat.app.ui.document.DocumentPreviewScreen
import com.invoicechat.app.ui.document.DocumentPreviewViewModel
import com.invoicechat.app.ui.profile.BusinessProfileScreen
import com.invoicechat.app.ui.profile.BusinessProfileViewModel
import com.invoicechat.app.ui.settings.SettingsScreen
import com.invoicechat.app.ui.settings.SettingsViewModel
import com.invoicechat.app.ui.templates.TemplatesScreen
import com.invoicechat.app.ui.templates.TemplatesViewModel

@Composable
fun AppNavigation(
    db: AppDatabase,
    repository: InvoiceRepository,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Dashboard.route,
        Screen.Documents.route,
        Screen.Clients.route,
        Screen.BusinessProfile.route,
        Screen.Settings.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Dashboard.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                val vm = DashboardViewModel(repository)
                DashboardScreen(
                    viewModel = vm,
                    onCreateDoc = { type ->
                        navController.navigate(Screen.CreateEditDocument.createRoute(docType = type.name))
                    },
                    onViewDoc = { docId ->
                        navController.navigate(Screen.DocumentPreview.createRoute(docId))
                    },
                    onOpenProfile = {
                        navController.navigate(Screen.BusinessProfile.route)
                    }
                )
            }

            composable(Screen.Documents.route) {
                val vm = com.invoicechat.app.ui.document.DocumentListViewModel(repository)
                com.invoicechat.app.ui.document.DocumentListScreen(
                    viewModel = vm,
                    onViewDoc = { docId ->
                        navController.navigate(Screen.DocumentPreview.createRoute(docId))
                    },
                    onCreateDoc = { type ->
                        navController.navigate(Screen.CreateEditDocument.createRoute(docType = type.name))
                    }
                )
            }

            composable(
                route = Screen.CreateEditDocument.route,
                arguments = listOf(
                    navArgument("docId") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("docType") { type = NavType.StringType; defaultValue = "INVOICE" }
                )
            ) { backStackEntry ->
                val docIdArg = backStackEntry.arguments?.getLong("docId")
                val docId = if (docIdArg != null && docIdArg > 0) docIdArg else null
                val docTypeStr = backStackEntry.arguments?.getString("docType") ?: "INVOICE"
                val initialType = if (docTypeStr == "QUOTE") DocType.QUOTE else DocType.INVOICE

                val vm = CreateDocumentViewModel(repository)
                CreateEditDocumentScreen(
                    docId = docId,
                    initialDocType = initialType,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onSavedAndPreview = { createdId ->
                        navController.popBackStack()
                        navController.navigate(Screen.DocumentPreview.createRoute(createdId))
                    }
                )
            }

            composable(
                route = Screen.DocumentPreview.route,
                arguments = listOf(navArgument("docId") { type = NavType.LongType })
            ) { backStackEntry ->
                val docId = backStackEntry.arguments?.getLong("docId") ?: 0L
                val vm = DocumentPreviewViewModel(repository)
                DocumentPreviewScreen(
                    docId = docId,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onEditDoc = { idToEdit ->
                        navController.navigate(Screen.CreateEditDocument.createRoute(docId = idToEdit))
                    }
                )
            }

            composable(Screen.Clients.route) {
                val vm = ClientViewModel(repository)
                ClientListScreen(
                    viewModel = vm,
                    onClientClick = { id ->
                        navController.navigate(Screen.ClientDetail.createRoute(id))
                    }
                )
            }

            composable(
                route = Screen.ClientDetail.route,
                arguments = listOf(navArgument("clientId") { type = NavType.LongType })
            ) { backStackEntry ->
                val clientId = backStackEntry.arguments?.getLong("clientId") ?: 0L
                val vm = ClientViewModel(repository)
                ClientDetailScreen(
                    clientId = clientId,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onViewDoc = { docId ->
                        navController.navigate(Screen.DocumentPreview.createRoute(docId))
                    }
                )
            }

            composable(Screen.Catalog.route) {
                val vm = CatalogViewModel(repository)
                CatalogScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.BusinessProfile.route) {
                val vm = BusinessProfileViewModel(repository)
                BusinessProfileScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Templates.route) {
                val vm = TemplatesViewModel(repository)
                TemplatesScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Settings.route) {
                val vm = SettingsViewModel(db)
                SettingsScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onOpenCatalog = { navController.navigate(Screen.Catalog.route) },
                    onOpenTemplates = { navController.navigate(Screen.Templates.route) }
                )
            }
        }
    }
}
