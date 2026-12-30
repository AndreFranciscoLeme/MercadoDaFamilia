package com.lemefamilia.mercado.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.lemefamilia.mercado.domain.MercadoCalculo

@Database(
    entities = [
        MarketEntity::class,
        ItemEntity::class,
        FavoriteEntity::class,
        ShoppingSessionEntity::class,
        PurchaseEntity::class,
        PurchaseItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MercadoDatabase : RoomDatabase() {
    abstract fun dao(): MercadoDao

    companion object {
        @Volatile
        private var INSTANCE: MercadoDatabase? = null

        fun get(context: Context): MercadoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MercadoDatabase::class.java,
                    "mercado_familia.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }

        /** Seeds ONLY the 3 required markets and the 1 initial item (Toddy). No fake data. */
        suspend fun seedIfEmpty(dao: MercadoDao) {
            if (dao.countMarkets() == 0) {
                dao.insertMarkets(
                    listOf(
                        MarketEntity(name = "Supermercado Sampaio"),
                        MarketEntity(name = "Supermercado Piracicaba"),
                        MarketEntity(name = "Supermercado Lane")
                    )
                )
            }
            if (dao.countAllItems() == 0) {
                dao.upsertItem(
                    ItemEntity(
                        name = "Toddy",
                        nameKey = MercadoCalculo.normalizeKey("Toddy"),
                        brand = "Toddy",
                        sizeText = "1,8 kg",
                        sizeValue = 1.8,
                        sizeUnit = "kg",
                        quantity = 1.0,
                        unit = "un",
                        priority = "acabando",
                        category = "Mercearia",
                        toWeigh = false,
                        status = "pending",
                        addedBy = "André"
                    )
                )
            }
        }
    }
}
