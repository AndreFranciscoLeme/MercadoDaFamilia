package com.lemefamilia.mercado.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MercadoDao {
    // Markets
    @Query("SELECT * FROM markets ORDER BY name ASC")
    fun observeMarkets(): Flow<List<MarketEntity>>

    @Query("SELECT COUNT(*) FROM markets")
    suspend fun countMarkets(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarkets(markets: List<MarketEntity>)

    // Active (non-deleted) items
    @Query("SELECT * FROM items WHERE deletedAt IS NULL ORDER BY updatedAt DESC")
    fun observeActiveItems(): Flow<List<ItemEntity>>

    @Query("SELECT COUNT(*) FROM items")
    suspend fun countAllItems(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: ItemEntity)

    @Update
    suspend fun updateItem(item: ItemEntity)

    @Query("UPDATE items SET deletedAt = :timestamp, updatedAt = :timestamp WHERE id = :id")
    suspend fun softDeleteItem(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM items WHERE deletedAt IS NULL AND status = 'pending' AND nameKey = :nameKey LIMIT 1")
    suspend fun findPendingByNameKey(nameKey: String): ItemEntity?

    // Favorites
    @Query("SELECT * FROM favorites ORDER BY name ASC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites WHERE nameKey = :nameKey LIMIT 1")
    suspend fun findFavoriteByKey(nameKey: String): FavoriteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(fav: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE nameKey = :nameKey")
    suspend fun deleteFavoriteByKey(nameKey: String)

    // Shopping sessions
    @Query("SELECT * FROM shopping_sessions WHERE finishedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveSession(): Flow<ShoppingSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: ShoppingSessionEntity)

    // Purchases
    @Query("SELECT * FROM purchases ORDER BY purchasedAt DESC")
    fun observePurchases(): Flow<List<PurchaseEntity>>

    @Query("SELECT * FROM purchases ORDER BY purchasedAt DESC LIMIT 1")
    suspend fun getLatestPurchase(): PurchaseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPurchase(purchase: PurchaseEntity)

    @Query("DELETE FROM purchases WHERE id = :id")
    suspend fun deletePurchase(id: String)

    // Purchase items
    @Query("SELECT * FROM purchase_items ORDER BY id DESC")
    fun observeAllPurchaseItems(): Flow<List<PurchaseItemEntity>>

    @Query("SELECT * FROM purchase_items WHERE purchaseId = :purchaseId")
    suspend fun getItemsForPurchase(purchaseId: String): List<PurchaseItemEntity>

    @Query("SELECT * FROM purchase_items WHERE nameKey = :nameKey ORDER BY rowid ASC")
    suspend fun getPriceHistoryForKey(nameKey: String): List<PurchaseItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseItems(items: List<PurchaseItemEntity>)

    @Query("DELETE FROM purchase_items WHERE purchaseId = :purchaseId")
    suspend fun deletePurchaseItemsByPurchase(purchaseId: String)
}
