package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ops_state")
data class OpsStateEntity(
  @PrimaryKey val id: Int = 1,
  val currentSlot: String,
  val handoverTargetSlot: String,
  val isPrepLocked: Boolean,
  val selectedWasteReason: String?,
  val nextOfflineSeq: Int,
)

@Entity(tableName = "batch_preps")
data class BatchPrepEntity(
  @PrimaryKey val id: String,
  val title: String,
  val subtitle: String,
  val badgeLabel: String,
  val metric1Label: String,
  val metric1Value: String,
  val metric2Label: String,
  val metric2Value: String,
  val metric3Label: String,
  val metric3Value: String,
  val isCooking: Boolean,
  val sortOrder: Int,
)

@Entity(tableName = "auto_86_items")
data class Auto86Entity(
  @PrimaryKey val id: String,
  val dishName: String,
  val subtitle: String,
  val reservedSubsPortions: Int,
  val freeToSellPortions: Int,
  val auto86Enabled: Boolean,
  val sortOrder: Int,
)

@Entity(tableName = "kitchen_orders")
data class OrderEntity(
  @PrimaryKey val id: String,
  val orderCode: String,
  val channel: String,
  val slotLabel: String,
  val elapsedText: String,
  val isElapsedWarning: Boolean,
  val isElapsedDanger: Boolean,
  val itemsSummary: String,
  val note: String,
  val status: String,
  val isSubsLocked: Boolean,
  val createdAtMillis: Long,
)

@Entity(tableName = "pos_dishes")
data class PosDishEntity(
  @PrimaryKey val id: String,
  val name: String,
  val priceInr: Int,
  val freePortions: Int,
  val isLockedForSubs: Boolean,
  val linkedAuto86Id: String?,
  val sortOrder: Int,
)

@Entity(tableName = "bom_yields")
data class BomYieldEntity(
  @PrimaryKey val id: String,
  val yieldLossPercent: Int,
)

@Entity(tableName = "carryover_items")
data class CarryoverEntity(
  @PrimaryKey val id: String,
  val title: String,
  val subtitle: String,
  val expiryBadge: String,
  val isExpiredBlocked: Boolean,
  val isCarriedOver: Boolean,
  val isFlashSent: Boolean,
  val sortOrder: Int,
)

@Entity(tableName = "audit_items")
data class AuditItemEntity(
  @PrimaryKey val id: String,
  val name: String,
  val expectedQty: Double,
  val physicalQty: Double,
  val unit: String,
  val isWithinParNote: Boolean,
  val sortOrder: Int,
)
