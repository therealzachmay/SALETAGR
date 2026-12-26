package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object CreateListingRoute

@Serializable
data object SalesListRoute

@Serializable
data object AdminDashboardRoute

@Serializable
data class PosterSuccessRoute(val listingId: String)

@Serializable
data class PublicSaleRoute(val slug: String)

@Serializable
data object CheckoutCancelRoute

@Serializable
data class AccountRoute(val email: String = "")
