package com.lemefamilia.mercado.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "markets")
data class MarketEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val familyId: String = "default-family",
    val name: String
)

@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val familyId: String = "default-family",
    val name: String,
    val nameKey: String,
    val brand: String? = null,
    val sizeText: String? = null,
    val sizeValue: Double? = null,
    val sizeUnit: String? = null,
    val quantity: Double = 1.0,
    val unit: String = "un",
    val priority: String = "comprar", // acabou | acabando | comprar
    val category: String = "Outros",
    val toWeigh: Boolean = false,
    val status: String = "pending", // pending | picked | not_found
    val unitPriceCents: Int? = null,
    val weightKg: Double? = null,
    val addedBy: String = "André",
    val notFoundDate: Long? = null,
    val addedDuringSession: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val deletedAt: Long? = null
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val familyId: String = "default-family",
    val nameKey: String,
    val name: String,
    val brand: String? = null,
    val sizeText: String? = null,
    val category: String = "Outros",
    val defaultQuantity: Double = 1.0,
    val unit: String = "un",
    val toWeigh: Boolean = false
)

@Entity(tableName = "shopping_sessions")
data class ShoppingSessionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val familyId: String = "default-family",
    val startedBy: String = "André",
    val marketName: String,
    val startedAt: Long = System.currentTimeMillis(),
    val finishedAt: Long? = null
)

@Entity(tableName = "purchases")
data class PurchaseEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val familyId: String = "default-family",
    val marketName: String,
    val purchasedAt: Long = System.currentTimeMillis(),
    val receiptTotalCents: Int,
    val cartTotalCents: Int,
    val receiptPhotoUri: String? = null,
    val receiptStatus: String = "none" // none | pending_reading | confirmed
)

@Entity(tableName = "purchase_items")
data class PurchaseItemEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val purchaseId: String,
    val name: String,
    val nameKey: String,
    val brand: String? = null,
    val sizeText: String? = null,
    val sizeValue: Double? = null,
    val sizeUnit: String? = null,
    val quantity: Double = 1.0,
    val unit: String = "un",
    val unitPriceCents: Int,
    val weightKg: Double? = null,
    val totalCents: Int,
    val normalizedPriceCents: Int,
    val normalizedUnit: String = "un" // kg | L | un
)
