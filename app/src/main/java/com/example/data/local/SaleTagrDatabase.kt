package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        UserEntity::class,
        SubscriptionEntity::class,
        ListingEntity::class,
        PosterEntity::class,
        PaymentEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SaleTagrDatabase : RoomDatabase() {
    abstract fun dao(): SaleTagrDao

    companion object {
        @Volatile
        private var INSTANCE: SaleTagrDatabase? = null

        fun getInstance(context: Context): SaleTagrDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SaleTagrDatabase::class.java,
                    "saletagr.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
