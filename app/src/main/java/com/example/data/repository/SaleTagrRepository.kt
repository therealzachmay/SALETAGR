package com.example.data.repository

import com.example.core.Pricing
import com.example.data.local.AuditLogEntity
import com.example.data.local.ListingEntity
import com.example.data.local.ListingStatus
import com.example.data.local.PaymentEntity
import com.example.data.local.PaymentType
import com.example.data.local.PosterEntity
import com.example.data.local.PosterStyle
import com.example.data.local.Role
import com.example.data.local.SaleTagrDao
import com.example.data.local.SubscriptionEntity
import com.example.data.local.UserEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class SaleTagrRepository(private val dao: SaleTagrDao) {

    val listings: Flow<List<ListingEntity>> = dao.observeListings()
    val subscriptions: Flow<List<SubscriptionEntity>> = dao.observeSubscriptions()
    val payments: Flow<List<PaymentEntity>> = dao.observePayments()
    val auditLogs: Flow<List<AuditLogEntity>> = dao.observeAuditLogs()

    fun observeListingById(id: String): Flow<ListingEntity?> = dao.observeListingById(id)

    fun observeListingBySlug(slug: String): Flow<ListingEntity?> = dao.observeListingBySlug(slug)

    fun observePostersForListing(listingId: String): Flow<List<PosterEntity>> =
        dao.observePostersForListing(listingId)

    /**
     * Simulates the /api/checkout + Stripe webhook flow on-device.
     * TODO: Replace with real backend / Stripe Checkout integration when deployed.
     */
    suspend fun createListingCheckout(
        email: String,
        title: String,
        location: String,
        startsAtMillis: Long,
        endsAtMillis: Long
    ): ListingEntity {
        Pricing.assertThreeDayWindow(startsAtMillis, endsAtMillis)

        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        val slug = UUID.randomUUID().toString().replace("-", "").take(8)
        val paymentIntent = "demo_pi_${UUID.randomUUID().toString().replace("-", "").take(12)}"

        val listing = ListingEntity(
            id = id,
            email = email.trim(),
            title = title.trim(),
            location = location.trim(),
            startsAt = startsAtMillis,
            endsAt = endsAtMillis,
            qrSlug = slug,
            status = ListingStatus.ACTIVE,
            stripePaymentId = paymentIntent,
            createdAt = now
        )
        dao.insertListing(listing)

        val payment = PaymentEntity(
            id = UUID.randomUUID().toString(),
            listingId = id,
            amount = Pricing.LISTING_PRICE_CENTS,
            currency = "usd",
            type = PaymentType.LISTING,
            stripeIntent = paymentIntent,
            createdAt = now
        )
        dao.insertPayment(payment)

        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                actor = email.trim(),
                action = "CHECKOUT_LISTING_DEMO",
                targetId = id,
                meta = "slug=$slug;amount=${Pricing.LISTING_PRICE_CENTS}",
                createdAt = now
            )
        )
        return listing
    }

    /**
     * Simulates the subscription checkout completion (mirrors /account placeholder).
     * TODO: Replace with real billing flow if subscriptions are enabled on backend.
     */
    suspend fun createSubscriptionCheckout(email: String): SubscriptionEntity {
        val cleanEmail = email.trim()
        val now = System.currentTimeMillis()
        val existingUser = dao.getUserByEmail(cleanEmail)
        val user = existingUser ?: UserEntity(
            id = UUID.randomUUID().toString(),
            email = cleanEmail,
            createdAt = now,
            role = Role.USER
        ).also { dao.insertUser(it) }

        val subId = "demo_sub_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val thirtyDaysMs = 30L * 24L * 60L * 60L * 1000L
        val sub = SubscriptionEntity(
            id = UUID.randomUUID().toString(),
            userId = user.id,
            userEmail = cleanEmail,
            stripeSubId = subId,
            status = "active",
            currentPeriodEnd = now + thirtyDaysMs,
            createdAt = now
        )
        dao.insertSubscription(sub)

        dao.insertPayment(
            PaymentEntity(
                id = UUID.randomUUID().toString(),
                userId = user.id,
                amount = Pricing.SUBSCRIPTION_PRICE_MONTHLY_CENTS,
                currency = "usd",
                type = PaymentType.SUBSCRIPTION,
                stripeIntent = subId,
                createdAt = now
            )
        )

        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                actor = cleanEmail,
                action = "CHECKOUT_SUBSCRIPTION_DEMO",
                targetId = sub.id,
                meta = "amount=${Pricing.SUBSCRIPTION_PRICE_MONTHLY_CENTS}",
                createdAt = now
            )
        )
        return sub
    }

    suspend fun expireListing(listingId: String) {
        val existing = dao.getListingById(listingId) ?: return
        val updated = existing.copy(status = ListingStatus.EXPIRED)
        dao.updateListing(updated)
        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                actor = "admin",
                action = "EXPIRE_LISTING",
                targetId = listingId,
                meta = "slug=${existing.qrSlug}",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun extendListingThreeDays(listingId: String) {
        val existing = dao.getListingById(listingId) ?: return
        val now = System.currentTimeMillis()
        val baseEnd = maxOf(existing.endsAt, now)
        val threeDaysMs = 72L * 60L * 60L * 1000L
        val updated = existing.copy(
            endsAt = baseEnd + threeDaysMs,
            status = ListingStatus.ACTIVE
        )
        dao.updateListing(updated)
        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                actor = "admin",
                action = "EXTEND_LISTING_3D",
                targetId = listingId,
                meta = "slug=${existing.qrSlug}",
                createdAt = now
            )
        )
    }

    suspend fun recordPosterGenerated(
        listingId: String,
        style: PosterStyle,
        filePath: String
    ) {
        val now = System.currentTimeMillis()
        dao.insertPoster(
            PosterEntity(
                id = UUID.randomUUID().toString(),
                listingId = listingId,
                style = style,
                url = filePath,
                createdAt = now
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                id = UUID.randomUUID().toString(),
                actor = "host",
                action = "POSTER_GENERATED",
                targetId = listingId,
                meta = "style=${style.name}",
                createdAt = now
            )
        )
    }
}
