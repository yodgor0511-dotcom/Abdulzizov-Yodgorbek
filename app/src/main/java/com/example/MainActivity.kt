package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.AvtoServisViewModel
import com.example.ui.screens.CatalogAndVouchersScreen
import com.example.ui.screens.ClientsAndFleetScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.OrdersAndInspectionScreen
import com.example.ui.screens.TeamScreen
import com.example.ui.theme.AvtoServisTheme

object AppRoutes {
    const val DASHBOARD = "dashboard"
    const val CLIENTS = "clients"
    const val ORDERS = "orders"
    const val CATALOG = "catalog"
    const val TEAM = "team"
}

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    NavDestination(
        route = AppRoutes.DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_dashboard"
    ),
    NavDestination(
        route = AppRoutes.CLIENTS,
        labelRes = R.string.nav_clients,
        selectedIcon = Icons.Filled.AccountBalance,
        unselectedIcon = Icons.Outlined.AccountBalance,
        testTag = "nav_clients"
    ),
    NavDestination(
        route = AppRoutes.ORDERS,
        labelRes = R.string.nav_orders,
        selectedIcon = Icons.Filled.Build,
        unselectedIcon = Icons.Outlined.Build,
        testTag = "nav_orders"
    ),
    NavDestination(
        route = AppRoutes.CATALOG,
        labelRes = R.string.nav_catalog,
        selectedIcon = Icons.Filled.Sell,
        unselectedIcon = Icons.Outlined.Sell,
        testTag = "nav_catalog"
    ),
    NavDestination(
        route = AppRoutes.TEAM,
        labelRes = R.string.nav_team,
        selectedIcon = Icons.Filled.Groups,
        unselectedIcon = Icons.Outlined.Groups,
        testTag = "nav_team"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AvtoServisTheme {
                AvtoServisApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvtoServisApp(
    viewModel: AvtoServisViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.DASHBOARD

    val analytics by viewModel.analytics.collectAsStateWithLifecycle()
    val employeeStats by viewModel.employeeStats.collectAsStateWithLifecycle()
    val clients by viewModel.clientsWithDetails.collectAsStateWithLifecycle()

    var ordersInitialTab by remember { mutableIntStateOf(0) }
    var catalogInitialTab by remember { mutableIntStateOf(0) }
    var pendingOrderVehicle by remember { mutableStateOf<Pair<Long, Long>?>(null) }
    var pendingInspectionVehicle by remember { mutableStateOf<Pair<Long, Long>?>(null) }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(AppRoutes.DASHBOARD) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val currentDest = topDestinations.firstOrNull { it.route == currentRoute } ?: topDestinations.first()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = if (currentRoute == AppRoutes.DASHBOARD) {
                                stringResource(R.string.app_name)
                            } else {
                                stringResource(currentDest.labelRes)
                            },
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.DASHBOARD,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AppRoutes.DASHBOARD) {
                        DashboardScreen(
                            analytics = analytics,
                            employeeStats = employeeStats,
                            clients = clients,
                            onQuickNewOrder = {
                                ordersInitialTab = 0
                                navigateTo(AppRoutes.ORDERS)
                            },
                            onQuickNewInspection = {
                                ordersInitialTab = 1
                                navigateTo(AppRoutes.ORDERS)
                            },
                            onOpenVouchers = {
                                catalogInitialTab = 1
                                navigateTo(AppRoutes.CATALOG)
                            },
                            onOpenEnterprises = {
                                navigateTo(AppRoutes.CLIENTS)
                            },
                            onOpenInspections = {
                                ordersInitialTab = 1
                                navigateTo(AppRoutes.ORDERS)
                            },
                            onOpenTeam = {
                                navigateTo(AppRoutes.TEAM)
                            }
                        )
                    }

                    composable(AppRoutes.CLIENTS) {
                        ClientsAndFleetScreen(
                            viewModel = viewModel,
                            onStartOrderForVehicle = { clientId, vehicleId ->
                                pendingOrderVehicle = clientId to vehicleId
                                ordersInitialTab = 0
                                navigateTo(AppRoutes.ORDERS)
                            },
                            onStartInspectionForVehicle = { clientId, vehicleId ->
                                pendingInspectionVehicle = clientId to vehicleId
                                ordersInitialTab = 1
                                navigateTo(AppRoutes.ORDERS)
                            }
                        )
                    }

                    composable(AppRoutes.ORDERS) {
                        OrdersAndInspectionScreen(
                            viewModel = viewModel,
                            initialTab = ordersInitialTab,
                            pendingOrderVehicle = pendingOrderVehicle,
                            pendingInspectionVehicle = pendingInspectionVehicle,
                            onConsumePendingActions = {
                                pendingOrderVehicle = null
                                pendingInspectionVehicle = null
                            }
                        )
                    }

                    composable(AppRoutes.CATALOG) {
                        CatalogAndVouchersScreen(
                            viewModel = viewModel,
                            initialTab = catalogInitialTab
                        )
                    }

                    composable(AppRoutes.TEAM) {
                        TeamScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
