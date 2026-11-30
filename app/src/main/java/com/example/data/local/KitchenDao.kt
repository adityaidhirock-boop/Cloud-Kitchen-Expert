package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KitchenDao {
  @Query("SELECT * FROM ops_state WHERE id = 1")
  fun observeOpsState(): Flow<OpsStateEntity?>

  @Query("SELECT * FROM ops_state WHERE id = 1")
  suspend fun getOpsStateOnce(): OpsStateEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertOpsState(state: OpsStateEntity)

  @Query("SELECT * FROM batch_preps ORDER BY sortOrder ASC")
  fun observeBatchPreps(): Flow<List<BatchPrepEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBatchPreps(items: List<BatchPrepEntity>)

  @Query("UPDATE batch_preps SET isCooking = :isCooking WHERE id = :id")
  suspend fun updateBatchCooking(id: String, isCooking: Boolean)

  @Query("SELECT * FROM auto_86_items ORDER BY sortOrder ASC")
  fun observeAuto86Items(): Flow<List<Auto86Entity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAuto86Items(items: List<Auto86Entity>)

  @Query("UPDATE auto_86_items SET auto86Enabled = :enabled WHERE id = :id")
  suspend fun updateAuto86Enabled(id: String, enabled: Boolean)

  @Query("UPDATE auto_86_items SET freeToSellPortions = :freePortions WHERE id = :id")
  suspend fun updateAuto86FreePortions(id: String, freePortions: Int)

  @Query("SELECT * FROM kitchen_orders ORDER BY createdAtMillis DESC")
  fun observeOrders(): Flow<List<OrderEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrders(orders: List<OrderEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrder(order: OrderEntity)

  @Query("UPDATE kitchen_orders SET status = :status WHERE id = :id")
  suspend fun updateOrderStatus(id: String, status: String)

  @Query("SELECT * FROM pos_dishes ORDER BY sortOrder ASC")
  fun observePosDishes(): Flow<List<PosDishEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPosDishes(items: List<PosDishEntity>)

  @Query("UPDATE pos_dishes SET freePortions = :freePortions WHERE id = :id")
  suspend fun updatePosDishFreePortions(id: String, freePortions: Int)

  @Query("SELECT * FROM bom_yields")
  fun observeBomYields(): Flow<List<BomYieldEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBomYields(items: List<BomYieldEntity>)

  @Query("UPDATE bom_yields SET yieldLossPercent = :yieldLoss WHERE id = :id")
  suspend fun updateBomYield(id: String, yieldLoss: Int)

  @Query("SELECT * FROM carryover_items ORDER BY sortOrder ASC")
  fun observeCarryoverItems(): Flow<List<CarryoverEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCarryoverItems(items: List<CarryoverEntity>)

  @Query("UPDATE carryover_items SET isCarriedOver = :carriedOver WHERE id = :id")
  suspend fun updateCarryoverStatus(id: String, carriedOver: Boolean)

  @Query("UPDATE carryover_items SET isFlashSent = :flashSent WHERE id = :id")
  suspend fun updateFlashSentStatus(id: String, flashSent: Boolean)

  @Query("SELECT * FROM audit_items ORDER BY sortOrder ASC")
  fun observeAuditItems(): Flow<List<AuditItemEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAuditItems(items: List<AuditItemEntity>)

  @Query("UPDATE audit_items SET physicalQty = :physicalQty WHERE id = :id")
  suspend fun updateAuditPhysicalQty(id: String, physicalQty: Double)
}
