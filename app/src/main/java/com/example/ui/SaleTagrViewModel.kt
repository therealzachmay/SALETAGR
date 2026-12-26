package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AuditLogEntity
import com.example.data.local.ListingEntity
import com.example.data.local.ListingStatus
import com.example.data.local.PaymentEntity
import com.example.data.local.PosterStyle
import com.example.data.local.SubscriptionEntity
import com.example.data.repository.SaleTagrRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdminDashboardState(
    val totalRevenueCents: Int = 0,
    val activeListingsCount: Int = 0,
    val expiringSoonCount: Int = 0,
    val listings: List<ListingEntity> = emptyList(),
    val subscriptions: List<SubscriptionEntity> = emptyList(),
    val payments: List<PaymentEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList()
)

class SaleTagrViewModel(
    private val repository: SaleTagrRepository
) : ViewModel() {

    val listings: StateFlow<List<ListingEntity>> = repository.listings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminState: StateFlow<AdminDashboardState> = combine(
        repository.listings,
        repository.subscriptions,
        repository.payments,
        repository.auditLogs
    ) { listings, subs, payments, audits ->
        val now = System.currentTimeMillis()
        val twentyFourHoursMs = 24L * 60L * 60L * 1000L
        AdminDashboardState(
            totalRevenueCents = payments.sumOf { it.amount },
            activeListingsCount = listings.count { it.status == ListingStatus.ACTIVE && now <= it.endsAt },
            expiringSoonCount = listings.count {
                it.status == ListingStatus.ACTIVE &&
                    it.endsAt > now &&
                    (it.endsAt - now) < twentyFourHoursMs
            },
            listings = listings,
            subscriptions = subs,
            payments = payments,
            auditLogs = audits
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminDashboardState())

    fun observeListingById(id: String): Flow<ListingEntity?> = repository.observeListingById(id)

    fun observeListingBySlug(slug: String): Flow<ListingEntity?> = repository.observeListingBySlug(slug)

    suspend fun completeListingCheckout(
        email: String,
        title: String,
        location: String,
        startsAtMillis: Long,
        endsAtMillis: Long
    ): Result<ListingEntity> {
        return runCatching {
            repository.createListingCheckout(
                email = email,
                title = title,
                location = location,
                startsAtMillis = startsAtMillis,
                endsAtMillis = endsAtMillis
            )
        }
    }

    suspend fun completeSubscriptionCheckout(email: String): Result<SubscriptionEntity> {
        return runCatching {
            repository.createSubscriptionCheckout(email = email)
        }
    }

    fun expireListing(listingId: String) {
        viewModelScope.launch {
            repository.expireListing(listingId)
        }
    }

    fun extendListingThreeDays(listingId: String) {
        viewModelScope.launch {
            repository.extendListingThreeDays(listingId)
        }
    }

    fun recordPosterGenerated(listingId: String, style: PosterStyle, filePath: String) {
        viewModelScope.launch {
            repository.recordPosterGenerated(listingId, style, filePath)
        }
    }

    class Factory(private val repository: SaleTagrRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SaleTagrViewModel::class.java)) {
                return SaleTagrViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
