package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

enum class Role {
    USER,
    ADMIN
}

enum class ListingStatus {
    DRAFT,
    ACTIVE,
    EXPIRED
}

enum class PosterStyle {
    MINIMAL,
    BOLD,
    NEWS
}

enum class PaymentType {
    LISTING,
    SUBSCRIPTION
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val createdAt: Long,
    val stripeCustomerId: String? = null,
    val role: Role = Role.USER
)

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userEmail: String,
    val stripeSubId: String,
    val status: String,
    val currentPeriodEnd: Long,
    val createdAt: Long
)

@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey val id: String,
    val userId: String? = null,
    val email: String,
    val title: String,
    val location: String,
    val startsAt: Long,
    val endsAt: Long,
    val qrSlug: String,
    val status: ListingStatus = ListingStatus.DRAFT,
    val stripePaymentId: String? = null,
    val createdAt: Long
)

@Entity(tableName = "posters")
data class PosterEntity(
    @PrimaryKey val id: String,
    val listingId: String,
    val style: PosterStyle,
    val url: String,
    val createdAt: Long
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String,
    val listingId: String? = null,
    val userId: String? = null,
    val amount: Int,
    val currency: String = "usd",
    val type: PaymentType,
    val stripeIntent: String,
    val createdAt: Long
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val actor: String,
    val action: String,
    val targetId: String? = null,
    val meta: String? = null,
    val createdAt: Long
)

class Converters {
    @TypeConverter
    fun fromRole(value: Role): String = value.name

    @TypeConverter
    fun toRole(value: String): Role = Role.valueOf(value)

    @TypeConverter
    fun fromListingStatus(value: ListingStatus): String = value.name

    @TypeConverter
    fun toListingStatus(value: String): ListingStatus = ListingStatus.valueOf(value)

    @TypeConverter
    fun fromPosterStyle(value: PosterStyle): String = value.name

    @TypeConverter
    fun toPosterStyle(value: String): PosterStyle = PosterStyle.valueOf(value)

    @TypeConverter
    fun fromPaymentType(value: PaymentType): String = value.name

    @TypeConverter
    fun toPaymentType(value: String): PaymentType = PaymentType.valueOf(value)
}
