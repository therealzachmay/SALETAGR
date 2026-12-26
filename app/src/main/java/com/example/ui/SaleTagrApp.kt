package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.R
import com.example.ui.navigation.AccountRoute
import com.example.ui.navigation.AdminDashboardRoute
import com.example.ui.navigation.CheckoutCancelRoute
import com.example.ui.navigation.CreateListingRoute
import com.example.ui.navigation.PosterSuccessRoute
import com.example.ui.navigation.PublicSaleRoute
import com.example.ui.navigation.SalesListRoute
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.CheckoutCancelScreen
import com.example.ui.screens.CreateListingScreen
import com.example.ui.screens.PosterSuccessScreen
import com.example.ui.screens.PublicSaleScreen
import com.example.ui.screens.SalesListScreen
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceElevated
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkOnDarkMuted
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange

private data class TopLevelDestination(
    val route: Any,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val matches: (androidx.navigation.NavDestination?) -> Boolean
)

@Composable
fun SaleTagrApp(
    viewModel: SaleTagrViewModel,
    windowSizeClass: WindowSizeClass
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val listings by viewModel.listings.collectAsStateWithLifecycle()
    val adminState by viewModel.adminState.collectAsStateWithLifecycle()

    val topLevelItems = listOf(
        TopLevelDestination(
            route = CreateListingRoute,
            labelRes = R.string.nav_create,
            selectedIcon = Icons.Filled.AddCircle,
            unselectedIcon = Icons.Outlined.AddCircleOutline,
            testTag = "nav_create",
            matches = { dest -> dest?.hasRoute<CreateListingRoute>() == true }
        ),
        TopLevelDestination(
            route = SalesListRoute,
            labelRes = R.string.nav_sales,
            selectedIcon = Icons.Filled.Storefront,
            unselectedIcon = Icons.Outlined.Storefront,
            testTag = "nav_sales",
            matches = { dest -> dest?.hasRoute<SalesListRoute>() == true }
        ),
        TopLevelDestination(
            route = AdminDashboardRoute,
            labelRes = R.string.nav_admin,
            selectedIcon = Icons.Filled.AdminPanelSettings,
            unselectedIcon = Icons.Outlined.AdminPanelSettings,
            testTag = "nav_admin",
            matches = { dest -> dest?.hasRoute<AdminDashboardRoute>() == true }
        )
    )

    val showTopLevelChrome = topLevelItems.any { it.matches(currentDestination) }
    val useRail = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded

    val navigateToTopLevel: (Any) -> Unit = { destination ->
        navController.navigate(destination) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = CharcoalDark,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showTopLevelChrome && !useRail) {
                NavigationBar(
                    containerColor = CharcoalSurface,
                    contentColor = Color.White
                ) {
                    topLevelItems.forEach { item ->
                        val selected = item.matches(currentDestination)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTopLevel(item.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.labelRes)
                                )
                            },
                            label = { Text(stringResource(item.labelRes)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = InkBlack,
                                selectedTextColor = NeonGreen,
                                indicatorColor = NeonGreen,
                                unselectedIconColor = InkOnDarkMuted,
                                unselectedTextColor = InkOnDarkMuted
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(CharcoalDark)
                .padding(innerPadding)
        ) {
            if (showTopLevelChrome && useRail) {
                NavigationRail(
                    containerColor = CharcoalSurface,
                    contentColor = Color.White,
                    modifier = Modifier.windowInsetsPadding(WindowInsets(0))
                ) {
                    topLevelItems.forEach { item ->
                        val selected = item.matches(currentDestination)
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTopLevel(item.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.labelRes)
                                )
                            },
                            label = { Text(stringResource(item.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = InkBlack,
                                selectedTextColor = NeonOrange,
                                indicatorColor = NeonGreen,
                                unselectedIconColor = InkOnDarkMuted,
                                unselectedTextColor = InkOnDarkMuted
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .background(CharcoalDark)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = CreateListingRoute
                ) {
                    composable<CreateListingRoute> {
                        CreateListingScreen(
                            onCompleteListingCheckout = { email, title, location, startsAt, endsAt ->
                                viewModel.completeListingCheckout(
                                    email = email,
                                    title = title,
                                    location = location,
                                    startsAtMillis = startsAt,
                                    endsAtMillis = endsAt
                                ).map { it.id }
                            },
                            onCompleteSubscriptionCheckout = { email ->
                                viewModel.completeSubscriptionCheckout(email).map { it.userEmail }
                            },
                            onNavigateToSuccess = { listingId ->
                                navController.navigate(PosterSuccessRoute(listingId = listingId))
                            },
                            onNavigateToCancel = {
                                navController.navigate(CheckoutCancelRoute)
                            },
                            onNavigateToAccount = { email ->
                                navController.navigate(AccountRoute(email = email))
                            }
                        )
                    }

                    composable<SalesListRoute> {
                        SalesListScreen(
                            listings = listings,
                            onCreateNew = { navigateToTopLevel(CreateListingRoute) },
                            onOpenSale = { slug ->
                                navController.navigate(PublicSaleRoute(slug = slug))
                            },
                            onOpenPosters = { listingId ->
                                navController.navigate(PosterSuccessRoute(listingId = listingId))
                            }
                        )
                    }

                    composable<AdminDashboardRoute> {
                        AdminDashboardScreen(
                            state = adminState,
                            onExpireListing = viewModel::expireListing,
                            onExtendListing3d = viewModel::extendListingThreeDays,
                            onOpenSale = { slug ->
                                navController.navigate(PublicSaleRoute(slug = slug))
                            },
                            onOpenPosters = { listingId ->
                                navController.navigate(PosterSuccessRoute(listingId = listingId))
                            }
                        )
                    }

                    composable<PosterSuccessRoute> { entry ->
                        val args = entry.toRoute<PosterSuccessRoute>()
                        PosterSuccessScreen(
                            listingFlow = viewModel.observeListingById(args.listingId),
                            onBack = { navController.popBackStack() },
                            onReturnHome = {
                                navController.popBackStack(CreateListingRoute, inclusive = false)
                            },
                            onViewPublicSale = { slug ->
                                navController.navigate(PublicSaleRoute(slug = slug))
                            },
                            onPosterGenerated = viewModel::recordPosterGenerated
                        )
                    }

                    composable<PublicSaleRoute> { entry ->
                        val args = entry.toRoute<PublicSaleRoute>()
                        PublicSaleScreen(
                            listingFlow = viewModel.observeListingBySlug(args.slug),
                            onBack = { navController.popBackStack() },
                            onOpenPosters = { listingId ->
                                navController.navigate(PosterSuccessRoute(listingId = listingId))
                            }
                        )
                    }

                    composable<CheckoutCancelRoute> {
                        CheckoutCancelScreen(
                            onReturnHome = {
                                navController.popBackStack(CreateListingRoute, inclusive = false)
                            }
                        )
                    }

                    composable<AccountRoute> { entry ->
                        val args = entry.toRoute<AccountRoute>()
                        AccountScreen(
                            email = args.email,
                            onReturnHome = {
                                navController.popBackStack(CreateListingRoute, inclusive = false)
                            }
                        )
                    }
                }
            }
        }
    }
}
