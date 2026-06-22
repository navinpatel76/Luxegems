package com.navin.luxegems.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.navin.luxegems.presentation.categories.CategoriesScreen
import com.navin.luxegems.presentation.filter.FilterScreen
import com.navin.luxegems.presentation.home.HomeScreen
import com.navin.luxegems.presentation.onboarding.OnboardingScreen
import com.navin.luxegems.presentation.productdetail.ProductDetailScreen
import com.navin.luxegems.presentation.productlist.ProductListScreen
import com.navin.luxegems.presentation.aboutus.AboutUsScreen
import com.navin.luxegems.presentation.account.AccountScreen
import com.navin.luxegems.presentation.account.RecentlyViewedScreen
import com.navin.luxegems.presentation.contactus.ContactUsScreen
import com.navin.luxegems.presentation.enquiry.EnquiryScreen
import com.navin.luxegems.presentation.enquiry.EnquirySuccessScreen
import com.navin.luxegems.presentation.orders.OrdersScreen
import com.navin.luxegems.presentation.search.SearchScreen
import com.navin.luxegems.presentation.splash.SplashScreen
import com.navin.luxegems.presentation.storelocator.StoreLocatorScreen
import com.navin.luxegems.presentation.wishlist.WishlistScreen
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Badge
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navin.luxegems.presentation.AppShellViewModel
import com.navin.luxegems.ui.theme.BottomNavBg
import com.navin.luxegems.ui.theme.Champagne
import com.navin.luxegems.ui.theme.DMSans
import com.navin.luxegems.ui.theme.DeepNavy
import com.navin.luxegems.ui.theme.RoseGold
import com.navin.luxegems.ui.theme.WarmGray
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val bottomNavItems by lazy {
    listOf(
        BottomNavItem(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
        BottomNavItem(Routes.CATEGORIES, "Categories", Icons.Outlined.GridView, Icons.Outlined.GridView),
        BottomNavItem(Routes.WISHLIST, "Wishlist", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
        BottomNavItem(Routes.ORDERS, "Orders", Icons.Filled.Receipt, Icons.Outlined.Receipt),
        BottomNavItem(Routes.ACCOUNT, "Account", Icons.Filled.Person, Icons.Outlined.Person),
    )
}

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in Screen.bottomNavRoutes
    val fullScreenRoutes = setOf(Routes.SPLASH, Routes.ONBOARDING)
    val shellViewModel: AppShellViewModel = hiltViewModel()
    val wishlistCount by shellViewModel.wishlistCount.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = BottomNavBg,
        bottomBar = {
            if (showBottomBar) {
                LuxeBottomNavigationBar(
                    currentRoute = currentRoute,
                    wishlistCount = wishlistCount,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Routes.HOME) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = if (currentRoute in fullScreenRoutes) {
                Modifier
            } else {
                Modifier.padding(innerPadding)
            },
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    onNavigateToOnboarding = {
                        navController.navigate(Screen.Onboarding.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    },
                    onNavigateToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    },
                )
            }
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onNavigateToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    },
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToSearch = {
                        navController.navigate(Screen.Search.route)
                    },
                    onNavigateToFilter = {
                        navController.navigate(Screen.Filter.createRoute("all"))
                    },
                    onNavigateToWishlist = {
                        navController.navigate(Screen.Wishlist.route)
                    },
                    onNavigateToCategories = {
                        navController.navigate(Screen.Categories.route)
                    },
                    onNavigateToCategory = { categoryId, categoryName ->
                        navController.navigate(
                            Screen.CategoryProducts.createRoute(categoryId, categoryName),
                        )
                    },
                    onNavigateToProduct = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    },
                )
            }
            composable(Screen.Categories.route) {
                CategoriesScreen(
                    onCategoryClick = { categoryId, categoryName ->
                        navController.navigate(
                            Screen.CategoryProducts.createRoute(categoryId, categoryName),
                        )
                    },
                )
            }
            composable(Screen.Wishlist.route) {
                WishlistScreen(
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(Screen.Home.route) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onEnquireWishlist = { productId ->
                        navController.navigate(Screen.Enquiry.createRoute(productId))
                    },
                )
            }
            composable(Screen.Orders.route) {
                OrdersScreen(
                    onBrowseCollections = {
                        navController.navigate(Screen.Categories.route) {
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(Screen.Account.route) {
                AccountScreen(
                    onNavigateToWishlist = {
                        navController.navigate(Screen.Wishlist.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToEnquiries = {
                        navController.navigate(Screen.Orders.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToRecentlyViewed = {
                        navController.navigate(Screen.RecentlyViewed.route)
                    },
                    onNavigateToStoreLocator = {
                        navController.navigate(Screen.StoreLocator.route)
                    },
                    onNavigateToContactUs = {
                        navController.navigate(Screen.ContactUs.route)
                    },
                    onNavigateToAboutUs = {
                        navController.navigate(Screen.AboutUs.route)
                    },
                )
            }
            composable(
                route = Screen.CategoryProducts.ROUTE,
                arguments = listOf(
                    navArgument(Screen.CategoryProducts.CATEGORY_ID) { type = NavType.StringType },
                    navArgument(Screen.CategoryProducts.CATEGORY_NAME) { type = NavType.StringType },
                ),
            ) { entry ->
                val categoryId = entry.arguments
                    ?.getString(Screen.CategoryProducts.CATEGORY_ID)
                    .orEmpty()
                ProductListScreen(
                    onBack = { navController.popBackStack() },
                    onSearch = { navController.navigate(Screen.Search.route) },
                    onOpenFilters = {
                        navController.navigate(Screen.Filter.createRoute(categoryId.ifBlank { "all" }))
                    },
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    },
                )
            }
            composable(
                route = Screen.ProductDetail.ROUTE,
                arguments = listOf(
                    navArgument(Screen.ProductDetail.PRODUCT_ID) { type = NavType.StringType },
                ),
            ) {
                ProductDetailScreen(
                    onBack = { navController.popBackStack() },
                    onEnquire = { productId ->
                        navController.navigate(Screen.Enquiry.createRoute(productId))
                    },
                    onRelatedProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    },
                )
            }
            composable(Screen.Search.route) {
                SearchScreen(
                    onBack = { navController.popBackStack() },
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    },
                    onCategoryClick = { categoryId, categoryName ->
                        navController.navigate(
                            Screen.CategoryProducts.createRoute(categoryId, categoryName),
                        )
                    },
                )
            }
            composable(Screen.RecentlyViewed.route) {
                RecentlyViewedScreen(
                    onBack = { navController.popBackStack() },
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    },
                )
            }
            composable(Screen.StoreLocator.route) {
                StoreLocatorScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.AboutUs.route) {
                AboutUsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.ContactUs.route) {
                ContactUsScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Screen.Filter.ROUTE,
                arguments = listOf(
                    navArgument(Screen.Filter.CATEGORY_ID) { type = NavType.StringType },
                ),
            ) {
                FilterScreen(
                    onBack = { navController.popBackStack() },
                    onApplied = { navController.popBackStack() },
                )
            }
            composable(
                route = Screen.Enquiry.ROUTE,
                arguments = listOf(
                    navArgument(Screen.Enquiry.PRODUCT_ID) { type = NavType.StringType },
                ),
            ) {
                EnquiryScreen(
                    onBack = { navController.popBackStack() },
                    onViewEnquiries = {
                        navController.navigate(Screen.Orders.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onContinueShopping = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(
                route = Screen.EnquirySuccess.ROUTE,
                arguments = listOf(
                    navArgument(Screen.EnquirySuccess.ENQUIRY_ID) { type = NavType.StringType },
                ),
            ) {
                EnquirySuccessScreen(
                    onViewEnquiries = {
                        navController.navigate(Screen.Orders.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onContinueShopping = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun LuxeBottomNavigationBar(
    currentRoute: String?,
    wishlistCount: Int,
    onNavigate: (String) -> Unit,
) {
    NavigationBar(
        containerColor = BottomNavBg,
        contentColor = DeepNavy,
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                alwaysShowLabel = true,
                icon = {
                    if (item.route == Routes.WISHLIST && wishlistCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = RoseGold) {
                                    Text(
                                        text = wishlistCount.coerceAtMost(99).toString(),
                                        fontSize = 10.sp,
                                        fontFamily = DMSans,
                                        color = Champagne,
                                    )
                                }
                            },
                        ) {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                        )
                    }
                },
                label = {
                    Text(
                        text = item.label,
                        fontFamily = DMSans,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = true)),
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = RoseGold,
                    selectedTextColor = DeepNavy,
                    unselectedIconColor = WarmGray,
                    unselectedTextColor = WarmGray,
                    indicatorColor = RoseGold.copy(alpha = 0.12f),
                ),
            )
        }
    }
}
