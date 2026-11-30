package com.example.data.model

enum class MealSlot(val displayName: String) {
  DINNER("Dinner"),
  BREAKFAST("Breakfast"),
  LUNCH("Lunch"),
}

enum class HandoverTargetSlot(val displayName: String) {
  MORNING_BREAKFAST("Morning Breakfast"),
  NEXT_DINNER("Next Dinner"),
}

enum class OrderChannel(val label: String, val filterGroup: String) {
  ZOMATO("Zomato", "online"),
  SWIGGY("Swiggy", "online"),
  SUBS("Subs", "subs"),
  WHATSAPP_POS("WhatsApp POS", "offline"),
}

enum class OrderStatus(val label: String) {
  QUEUED("Queued"),
  PREPPING("Prepping"),
  READY("Ready"),
}

enum class WasteReason(val label: String) {
  OVER_PREPPED("Over-Prepped"),
  SPOILED("Spoiled"),
  BURNT("Burnt"),
  RETURN("Return"),
}

data class BatchPrepItem(
  val id: String,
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
)

data class Auto86Item(
  val id: String,
  val dishName: String,
  val subtitle: String,
  val reservedSubsPortions: Int,
  val freeToSellPortions: Int,
  val auto86Enabled: Boolean,
) {
  val isLowStock: Boolean
    get() = freeToSellPortions < 3
}

data class KitchenOrder(
  val id: String,
  val orderCode: String,
  val channel: OrderChannel,
  val slotLabel: String,
  val elapsedText: String,
  val isElapsedWarning: Boolean,
  val isElapsedDanger: Boolean,
  val itemsSummary: String,
  val note: String,
  val status: OrderStatus,
  val isSubsLocked: Boolean,
  val createdAtMillis: Long,
)

data class PosDishItem(
  val id: String,
  val name: String,
  val priceInr: Int,
  val freePortions: Int,
  val isLockedForSubs: Boolean,
)

data class SubscriberItem(
  val id: String,
  val name: String,
  val planAndSlot: String,
  val statusLabel: String,
  val statusType: SubscriberStatusType,
  val isCutoffLocked: Boolean,
  val note: String,
)

enum class SubscriberStatusType {
  CONFIRMED,
  SWAPPED,
  PAUSED,
}

data class RawStockItem(
  val id: String,
  val name: String,
  val sourceBadge: String,
  val subtitle: String,
  val shelfLifeBadge: String,
  val isShelfLifeOptimal: Boolean,
  val physicalText: String,
  val subReservedText: String,
  val freeToSellText: String,
  val isFreeDanger: Boolean,
  val parStatusText: String,
  val isParOptimal: Boolean,
  val bomId: String?,
)

data class PrepBatchStockItem(
  val id: String,
  val name: String,
  val shelfLifeBadge: String,
  val breakdownText: String,
)

data class BomIngredient(val label: String, val quantityText: String)

data class RecipeBomItem(
  val id: String,
  val dishName: String,
  val summaryText: String,
  val ingredients: List<BomIngredient>,
  val yieldLossPercent: Int,
  val maxFreePortions: Int,
  val auto86LinkedDishId: String?,
  val sharedSlots: List<String>,
)

data class CarryoverItem(
  val id: String,
  val title: String,
  val subtitle: String,
  val expiryBadge: String,
  val isExpiredBlocked: Boolean,
  val isCarriedOver: Boolean,
  val isFlashSent: Boolean,
)

data class VendorPurchaseItem(
  val name: String,
  val grossMinusCarryover: String,
  val netQtyText: String,
)

data class AuditCountItem(
  val id: String,
  val name: String,
  val expectedQty: Double,
  val physicalQty: Double,
  val unit: String,
  val isWithinParNote: Boolean,
) {
  val variancePercent: Double
    get() = if (expectedQty <= 0.0) 0.0 else ((physicalQty - expectedQty) / expectedQty) * 100.0
}

data class RepurposeIdea(
  val title: String,
  val detail: String,
  val yieldBadge: String,
)
