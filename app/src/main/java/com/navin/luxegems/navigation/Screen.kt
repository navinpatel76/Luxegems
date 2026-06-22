package com.navin.luxegems.navigation

/**
 * Route string constants — defined outside [Screen] to avoid static-init ordering issues
 * between companion objects and nested `data object` instances.
 */
object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val WISHLIST = "wishlist"
    const val ORDERS = "orders"
    const val ACCOUNT = "account"
    const val SEARCH = "search"
    const val ENQUIRY_SUCCESS = "enquiry_success/{enquiryId}"
    const val ABOUT_US = "about_us"
    const val CONTACT_US = "contact_us"
    const val RECENTLY_VIEWED = "recently_viewed"
    const val STORE_LOCATOR = "store_locator"

    const val CATEGORY_PRODUCTS = "category_products/{categoryId}/{categoryName}"
    const val PRODUCT_DETAIL = "product_detail/{productId}"
    const val FILTER = "filter/{categoryId}"
    const val ENQUIRY = "enquiry/{productId}"

    val BOTTOM_NAV = setOf(HOME, CATEGORIES, WISHLIST, ORDERS, ACCOUNT)
}

/**
 * LuxeGems navigation destinations.
 */
sealed class Screen(val route: String) {

    data object Splash : Screen(Routes.SPLASH)
    data object Onboarding : Screen(Routes.ONBOARDING)

    data object Home : Screen(Routes.HOME)
    data object Categories : Screen(Routes.CATEGORIES)
    data object Wishlist : Screen(Routes.WISHLIST)
    data object Orders : Screen(Routes.ORDERS)
    data object Account : Screen(Routes.ACCOUNT)

    data object CategoryProducts : Screen(Routes.CATEGORY_PRODUCTS) {
        const val ROUTE = Routes.CATEGORY_PRODUCTS
        const val CATEGORY_ID = "categoryId"
        const val CATEGORY_NAME = "categoryName"

        fun createRoute(categoryId: String, categoryName: String): String =
            "category_products/$categoryId/${categoryName.encodeRouteArg()}"
    }

    data object ProductDetail : Screen(Routes.PRODUCT_DETAIL) {
        const val ROUTE = Routes.PRODUCT_DETAIL
        const val PRODUCT_ID = "productId"

        fun createRoute(productId: String): String = "product_detail/$productId"
    }

    data object Search : Screen(Routes.SEARCH)

    data object Filter : Screen(Routes.FILTER) {
        const val ROUTE = Routes.FILTER
        const val CATEGORY_ID = "categoryId"

        fun createRoute(categoryId: String): String = "filter/$categoryId"
    }

    data object Enquiry : Screen(Routes.ENQUIRY) {
        const val ROUTE = Routes.ENQUIRY
        const val PRODUCT_ID = "productId"

        fun createRoute(productId: String): String = "enquiry/$productId"
    }

    data object EnquirySuccess : Screen(Routes.ENQUIRY_SUCCESS) {
        const val ROUTE = Routes.ENQUIRY_SUCCESS
        const val ENQUIRY_ID = "enquiryId"

        fun createRoute(enquiryId: String): String = "enquiry_success/$enquiryId"
    }
    data object ContactUs : Screen(Routes.CONTACT_US)
    data object RecentlyViewed : Screen(Routes.RECENTLY_VIEWED)
    data object AboutUs : Screen(Routes.ABOUT_US)
    data object StoreLocator : Screen(Routes.STORE_LOCATOR)

    companion object {
        val bottomNavRoutes: Set<String> = Routes.BOTTOM_NAV
    }
}

private fun String.encodeRouteArg(): String = replace("/", "%2F")

internal fun String.decodeRouteArg(): String = replace("%2F", "/")
