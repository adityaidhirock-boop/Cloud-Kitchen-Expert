package com.example.data.repository

import com.example.data.local.AuditItemEntity
import com.example.data.local.Auto86Entity
import com.example.data.local.BatchPrepEntity
import com.example.data.local.BomYieldEntity
import com.example.data.local.CarryoverEntity
import com.example.data.local.KitchenDao
import com.example.data.local.OpsStateEntity
import com.example.data.local.OrderEntity
import com.example.data.local.PosDishEntity
import com.example.data.model.AuditCountItem
import com.example.data.model.Auto86Item
import com.example.data.model.BatchPrepItem
import com.example.data.model.BomIngredient
import com.example.data.model.CarryoverItem
import com.example.data.model.HandoverTargetSlot
import com.example.data.model.KitchenOrder
import com.example.data.model.MealSlot
import com.example.data.model.OrderChannel
import com.example.data.model.OrderStatus
import com.example.data.model.PosDishItem
import com.example.data.model.PrepBatchStockItem
import com.example.data.model.RawStockItem
import com.example.data.model.RecipeBomItem
import com.example.data.model.RepurposeIdea
import com.example.data.model.SubscriberItem
import com.example.data.model.SubscriberStatusType
import com.example.data.model.VendorPurchaseItem
import com.example.data.model.WasteReason
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class KitchenRepository(private val dao: KitchenDao) {

  val currentSlot: Flow<MealSlot> =
    dao.observeOpsState().map { state ->
      MealSlot.entries.firstOrNull { it.name == state?.currentSlot } ?: MealSlot.DINNER
    }

  val handoverTargetSlot: Flow<HandoverTargetSlot> =
    dao.observeOpsState().map { state ->
      HandoverTargetSlot.entries.firstOrNull { it.name == state?.handoverTargetSlot }
        ?: HandoverTargetSlot.MORNING_BREAKFAST
    }

  val isPrepLocked: Flow<Boolean> =
    dao.observeOpsState().map { state -> state?.isPrepLocked ?: false }

  val selectedWasteReason: Flow<WasteReason?> =
    dao.observeOpsState().map { state ->
      WasteReason.entries.firstOrNull { it.name == state?.selectedWasteReason }
    }

  val batchPreps: Flow<List<BatchPrepItem>> =
    dao.observeBatchPreps().map { list ->
      list.map {
        BatchPrepItem(
          id = it.id,
          title = it.title,
          subtitle = it.subtitle,
          badgeLabel = it.badgeLabel,
          metric1Label = it.metric1Label,
          metric1Value = it.metric1Value,
          metric2Label = it.metric2Label,
          metric2Value = it.metric2Value,
          metric3Label = it.metric3Label,
          metric3Value = it.metric3Value,
          isCooking = it.isCooking,
        )
      }
    }

  val auto86Items: Flow<List<Auto86Item>> =
    dao.observeAuto86Items().map { list ->
      list.map {
        Auto86Item(
          id = it.id,
          dishName = it.dishName,
          subtitle = it.subtitle,
          reservedSubsPortions = it.reservedSubsPortions,
          freeToSellPortions = it.freeToSellPortions,
          auto86Enabled = it.auto86Enabled,
        )
      }
    }

  val orders: Flow<List<KitchenOrder>> =
    dao.observeOrders().map { list ->
      list.map {
        KitchenOrder(
          id = it.id,
          orderCode = it.orderCode,
          channel = OrderChannel.entries.firstOrNull { c -> c.name == it.channel }
            ?: OrderChannel.ZOMATO,
          slotLabel = it.slotLabel,
          elapsedText = it.elapsedText,
          isElapsedWarning = it.isElapsedWarning,
          isElapsedDanger = it.isElapsedDanger,
          itemsSummary = it.itemsSummary,
          note = it.note,
          status = OrderStatus.entries.firstOrNull { s -> s.name == it.status }
            ?: OrderStatus.QUEUED,
          isSubsLocked = it.isSubsLocked,
          createdAtMillis = it.createdAtMillis,
        )
      }
    }

  val posDishes: Flow<List<PosDishItem>> =
    dao.observePosDishes().map { list ->
      list.map {
        PosDishItem(
          id = it.id,
          name = it.name,
          priceInr = it.priceInr,
          freePortions = it.freePortions,
          isLockedForSubs = it.isLockedForSubs,
        )
      }
    }

  val bomYields: Flow<Map<String, Int>> =
    dao.observeBomYields().map { list -> list.associate { it.id to it.yieldLossPercent } }

  val carryoverItems: Flow<List<CarryoverItem>> =
    dao.observeCarryoverItems().map { list ->
      list.map {
        CarryoverItem(
          id = it.id,
          title = it.title,
          subtitle = it.subtitle,
          expiryBadge = it.expiryBadge,
          isExpiredBlocked = it.isExpiredBlocked,
          isCarriedOver = it.isCarriedOver,
          isFlashSent = it.isFlashSent,
        )
      }
    }

  val auditItems: Flow<List<AuditCountItem>> =
    dao.observeAuditItems().map { list ->
      list.map {
        AuditCountItem(
          id = it.id,
          name = it.name,
          expectedQty = it.expectedQty,
          physicalQty = it.physicalQty,
          unit = it.unit,
          isWithinParNote = it.isWithinParNote,
        )
      }
    }

  suspend fun ensureSeeded() {
    if (dao.getOpsStateOnce() != null) return

    dao.upsertOpsState(
      OpsStateEntity(
        id = 1,
        currentSlot = MealSlot.DINNER.name,
        handoverTargetSlot = HandoverTargetSlot.MORNING_BREAKFAST.name,
        isPrepLocked = false,
        selectedWasteReason = null,
        nextOfflineSeq = 119,
      )
    )

    dao.insertBatchPreps(
      listOf(
        BatchPrepEntity(
          id = "makhani_gravy",
          title = "Makhani Gravy Base",
          subtitle = "95 Locked Subs + 25 Forecast (120 portions)",
          badgeLabel = "Hold Batch 2",
          metric1Label = "Batch 1",
          metric1Value = "12.0 L",
          metric2Label = "Carryover",
          metric2Value = "3.0 L",
          metric3Label = "Tomato/Butter",
          metric3Value = "Locked",
          isCooking = false,
          sortOrder = 0,
        ),
        BatchPrepEntity(
          id = "boiled_potatoes",
          title = "Boiled Potatoes (Aloo Paratha)",
          subtitle = "48 Breakfast Subs + 18 Forecast (66 portions)",
          badgeLabel = "Hold Batch 2",
          metric1Label = "Batch 1",
          metric1Value = "5.5 kg",
          metric2Label = "From Dinner",
          metric2Value = "2.2 kg",
          metric3Label = "Yield Loss",
          metric3Value = "8%",
          isCooking = false,
          sortOrder = 1,
        ),
      )
    )

    dao.insertAuto86Items(
      listOf(
        Auto86Entity(
          id = "pbm",
          dishName = "Paneer Butter Masala",
          subtitle = "Shares Fresh Paneer with Morning Breakfast",
          reservedSubsPortions = 42,
          freeToSellPortions = 2,
          auto86Enabled = true,
          sortOrder = 0,
        ),
        Auto86Entity(
          id = "biryani",
          dishName = "Chicken Biryani",
          subtitle = "Basmati Rice + Marinated Chicken locked",
          reservedSubsPortions = 28,
          freeToSellPortions = 14,
          auto86Enabled = false,
          sortOrder = 1,
        ),
      )
    )

    val now = System.currentTimeMillis()
    dao.insertOrders(
      listOf(
        OrderEntity(
          id = "ord_zom_4812",
          orderCode = "#ZOM-4812",
          channel = OrderChannel.ZOMATO.name,
          slotLabel = "Dinner",
          elapsedText = "04:18",
          isElapsedWarning = true,
          isElapsedDanger = false,
          itemsSummary = "2x Paneer Butter Masala • 4x Butter Roti",
          note = "Note: Medium spice, extra butter",
          status = OrderStatus.QUEUED.name,
          isSubsLocked = false,
          createdAtMillis = now - 1000L,
        ),
        OrderEntity(
          id = "ord_sub_094",
          orderCode = "#SUB-094",
          channel = OrderChannel.SUBS.name,
          slotLabel = "Dinner",
          elapsedText = "06:45",
          isElapsedWarning = false,
          isElapsedDanger = false,
          itemsSummary = "1x Standard Veg Thali (No Onion/Garlic)",
          note = "Subscriber: Ananya Sharma • Cutoff Locked",
          status = OrderStatus.QUEUED.name,
          isSubsLocked = true,
          createdAtMillis = now - 2000L,
        ),
        OrderEntity(
          id = "ord_swg_7721",
          orderCode = "#SWG-7721",
          channel = OrderChannel.SWIGGY.name,
          slotLabel = "Dinner",
          elapsedText = "09:12",
          isElapsedWarning = false,
          isElapsedDanger = true,
          itemsSummary = "1x Chicken Biryani • 1x Raita",
          note = "Rider arriving in 5 mins",
          status = OrderStatus.QUEUED.name,
          isSubsLocked = false,
          createdAtMillis = now - 3000L,
        ),
        OrderEntity(
          id = "ord_off_118",
          orderCode = "#OFF-118",
          channel = OrderChannel.WHATSAPP_POS.name,
          slotLabel = "Dinner",
          elapsedText = "02:05",
          isElapsedWarning = false,
          isElapsedDanger = false,
          itemsSummary = "3x Aloo Paratha • 2x Masala Chai",
          note = "Walk-in pickup • Paid UPI ₹420",
          status = OrderStatus.QUEUED.name,
          isSubsLocked = false,
          createdAtMillis = now - 4000L,
        ),
        OrderEntity(
          id = "ord_zom_4809",
          orderCode = "#ZOM-4809",
          channel = OrderChannel.ZOMATO.name,
          slotLabel = "Dinner",
          elapsedText = "07:40",
          isElapsedWarning = true,
          isElapsedDanger = false,
          itemsSummary = "1x Paneer Bhurji Sandwich • 1x Poha",
          note = "Kitchen KOT #42 • Chiller Paneer",
          status = OrderStatus.PREPPING.name,
          isSubsLocked = false,
          createdAtMillis = now - 5000L,
        ),
        OrderEntity(
          id = "ord_sub_088",
          orderCode = "#SUB-088",
          channel = OrderChannel.SUBS.name,
          slotLabel = "Dinner",
          elapsedText = "Packed",
          isElapsedWarning = false,
          isElapsedDanger = false,
          itemsSummary = "1x High-Protein Bowl (Extra Paneer)",
          note = "Subscriber: Rohan Deshmukh • Dispatch Ready",
          status = OrderStatus.READY.name,
          isSubsLocked = true,
          createdAtMillis = now - 6000L,
        ),
      )
    )

    dao.insertPosDishes(
      listOf(
        PosDishEntity(
          id = "pos_biryani",
          name = "Chicken Biryani",
          priceInr = 260,
          freePortions = 14,
          isLockedForSubs = false,
          linkedAuto86Id = "biryani",
          sortOrder = 0,
        ),
        PosDishEntity(
          id = "pos_pbm",
          name = "Paneer Butter Masala",
          priceInr = 240,
          freePortions = 2,
          isLockedForSubs = false,
          linkedAuto86Id = "pbm",
          sortOrder = 1,
        ),
        PosDishEntity(
          id = "pos_aloo",
          name = "Aloo Paratha",
          priceInr = 95,
          freePortions = 18,
          isLockedForSubs = false,
          linkedAuto86Id = null,
          sortOrder = 2,
        ),
        PosDishEntity(
          id = "pos_thali",
          name = "Veg Thali",
          priceInr = 180,
          freePortions = 0,
          isLockedForSubs = true,
          linkedAuto86Id = null,
          sortOrder = 3,
        ),
      )
    )

    dao.insertBomYields(
      listOf(
        BomYieldEntity(id = "bom_pbm", yieldLossPercent = 6),
        BomYieldEntity(id = "bom_biryani", yieldLossPercent = 4),
        BomYieldEntity(id = "bom_aloo", yieldLossPercent = 8),
      )
    )

    dao.insertCarryoverItems(
      listOf(
        CarryoverEntity(
          id = "carry_potatoes",
          title = "2.2 kg Boiled Potatoes",
          subtitle = "Prepped Cut • Promote Aloo Paratha in Breakfast",
          expiryBadge = "18h Left",
          isExpiredBlocked = false,
          isCarriedOver = false,
          isFlashSent = false,
          sortOrder = 0,
        ),
        CarryoverEntity(
          id = "carry_paneer_makhani",
          title = "1.5 kg Paneer & 3L Makhani",
          subtitle = "Promote Paneer Butter Masala in Lunch",
          expiryBadge = "24h Left",
          isExpiredBlocked = false,
          isCarriedOver = false,
          isFlashSent = false,
          sortOrder = 1,
        ),
        CarryoverEntity(
          id = "carry_poha",
          title = "0.8 kg Cooked Poha",
          subtitle = "Cooked Base expires before Morning Breakfast",
          expiryBadge = "Expires 2h",
          isExpiredBlocked = true,
          isCarriedOver = false,
          isFlashSent = false,
          sortOrder = 2,
        ),
      )
    )

    dao.insertAuditItems(
      listOf(
        AuditItemEntity(
          id = "audit_paneer",
          name = "Paneer (kg)",
          expectedQty = 8.87,
          physicalQty = 8.5,
          unit = "kg",
          isWithinParNote = false,
          sortOrder = 0,
        ),
        AuditItemEntity(
          id = "audit_milk",
          name = "Chicken / Oil / Milk / Cream",
          expectedQty = 14.15,
          physicalQty = 14.0,
          unit = "L",
          isWithinParNote = true,
          sortOrder = 1,
        ),
      )
    )
  }

  suspend fun cycleMealSlot() {
    val state = dao.getOpsStateOnce() ?: return
    val entries = MealSlot.entries
    val current = entries.indexOfFirst { it.name == state.currentSlot }.coerceAtLeast(0)
    val next = entries[(current + 1) % entries.size]
    dao.upsertOpsState(state.copy(currentSlot = next.name))
  }

  suspend fun cycleHandoverTargetSlot() {
    val state = dao.getOpsStateOnce() ?: return
    val entries = HandoverTargetSlot.entries
    val current = entries.indexOfFirst { it.name == state.handoverTargetSlot }.coerceAtLeast(0)
    val next = entries[(current + 1) % entries.size]
    dao.upsertOpsState(state.copy(handoverTargetSlot = next.name))
  }

  suspend fun toggleBatchCooking(id: String) {
    val current = dao.observeBatchPreps().first().firstOrNull { it.id == id } ?: return
    dao.updateBatchCooking(id, !current.isCooking)
  }

  suspend fun toggleAuto86(id: String) {
    val current = dao.observeAuto86Items().first().firstOrNull { it.id == id } ?: return
    dao.updateAuto86Enabled(id, !current.auto86Enabled)
  }

  suspend fun advanceOrderStatus(orderId: String) {
    val current = dao.observeOrders().first().firstOrNull { it.id == orderId } ?: return
    val nextStatus =
      when (current.status) {
        OrderStatus.QUEUED.name -> OrderStatus.PREPPING.name
        OrderStatus.PREPPING.name -> OrderStatus.READY.name
        else -> OrderStatus.READY.name
      }
    dao.updateOrderStatus(orderId, nextStatus)
  }

  suspend fun fireOfflineOrder(quantities: Map<String, Int>, note: String): String? {
    val dishes = dao.observePosDishes().first()
    val selected = dishes.mapNotNull { dish ->
      val qty = quantities[dish.id] ?: 0
      if (qty > 0 && !dish.isLockedForSubs && dish.freePortions > 0) {
        dish to qty.coerceAtMost(dish.freePortions)
      } else {
        null
      }
    }
    if (selected.isEmpty()) return null

    val state = dao.getOpsStateOnce() ?: return null
    val seq = state.nextOfflineSeq
    val orderCode = "#OFF-$seq"
    val totalAmount = selected.sumOf { (dish, qty) -> dish.priceInr * qty }
    val summary = selected.joinToString(" • ") { (dish, qty) -> "${qty}x ${dish.name}" }
    val slotName =
      MealSlot.entries.firstOrNull { it.name == state.currentSlot }?.displayName ?: "Dinner"
    val finalNote =
      if (note.isBlank()) "Walk-in pickup • Paid UPI ₹$totalAmount"
      else "${note.trim()} • ₹$totalAmount"

    dao.insertOrder(
      OrderEntity(
        id = "ord_off_${seq}_${System.currentTimeMillis()}",
        orderCode = orderCode,
        channel = OrderChannel.WHATSAPP_POS.name,
        slotLabel = slotName,
        elapsedText = "00:05",
        isElapsedWarning = false,
        isElapsedDanger = false,
        itemsSummary = summary,
        note = finalNote,
        status = OrderStatus.QUEUED.name,
        isSubsLocked = false,
        createdAtMillis = System.currentTimeMillis(),
      )
    )

    // Deduct Free-to-Sell stock in POS dishes and linked Auto-86 items
    for ((dish, qty) in selected) {
      val updatedFree = max(0, dish.freePortions - qty)
      dao.updatePosDishFreePortions(dish.id, updatedFree)
      val linkedId = dish.linkedAuto86Id
      if (linkedId != null) {
        dao.updateAuto86FreePortions(linkedId, updatedFree)
        if (updatedFree < 3) {
          dao.updateAuto86Enabled(linkedId, true)
        }
      }
    }

    dao.upsertOpsState(state.copy(nextOfflineSeq = seq + 1))
    return orderCode
  }

  suspend fun togglePrepLocked() {
    val state = dao.getOpsStateOnce() ?: return
    dao.upsertOpsState(state.copy(isPrepLocked = !state.isPrepLocked))
  }

  suspend fun updateBomYieldLoss(bomId: String, yieldLossPercent: Int) {
    dao.updateBomYield(bomId, yieldLossPercent.coerceIn(0, 50))
  }

  suspend fun toggleCarryover(id: String) {
    val item = dao.observeCarryoverItems().first().firstOrNull { it.id == id } ?: return
    if (item.isExpiredBlocked) return
    dao.updateCarryoverStatus(id, !item.isCarriedOver)
  }

  suspend fun toggleFlashCombo(id: String) {
    val item = dao.observeCarryoverItems().first().firstOrNull { it.id == id } ?: return
    if (item.isExpiredBlocked) return
    dao.updateFlashSentStatus(id, !item.isFlashSent)
  }

  suspend fun stepAuditCount(id: String, delta: Double) {
    val item = dao.observeAuditItems().first().firstOrNull { it.id == id } ?: return
    val next = max(0.0, ((item.physicalQty + delta) * 10.0).roundToInt() / 10.0)
    dao.updateAuditPhysicalQty(id, next)
  }

  suspend fun selectWasteReason(reason: WasteReason) {
    val state = dao.getOpsStateOnce() ?: return
    val next = if (state.selectedWasteReason == reason.name) null else reason.name
    dao.upsertOpsState(state.copy(selectedWasteReason = next))
  }

  fun getSubscribers(): List<SubscriberItem> =
    listOf(
      SubscriberItem(
        id = "sub_ananya",
        name = "Ananya Sharma",
        planAndSlot = "Standard Veg Thali • Dinner",
        statusLabel = "Confirmed",
        statusType = SubscriberStatusType.CONFIRMED,
        isCutoffLocked = true,
        note = "Note: No Onion/Garlic",
      ),
      SubscriberItem(
        id = "sub_rohan",
        name = "Rohan Deshmukh",
        planAndSlot = "High-Protein Bowl • Lunch",
        statusLabel = "Swapped",
        statusType = SubscriberStatusType.SWAPPED,
        isCutoffLocked = true,
        note = "Swapped Veg Thali → Paneer Bhurji Bowl",
      ),
      SubscriberItem(
        id = "sub_priya",
        name = "Priya Nair",
        planAndSlot = "Standard Veg Thali • Dinner",
        statusLabel = "Paused",
        statusType = SubscriberStatusType.PAUSED,
        isCutoffLocked = false,
        note = "Paused before 4:00 PM cutoff • 250g stock freed",
      ),
    )

  fun buildRawStockItems(auto86List: List<Auto86Item>): List<RawStockItem> {
    val pbmFree = auto86List.firstOrNull { it.id == "pbm" }?.freeToSellPortions ?: 2
    val paneerFreeKg = String.format(Locale.US, "%.1f kg", pbmFree * 0.2)
    return listOf(
      RawStockItem(
        id = "raw_paneer",
        name = "Fresh Paneer",
        sourceBadge = "From Last Dinner",
        subtitle = "Tap to inspect 3-tier BOM & shared slots",
        shelfLifeBadge = "Safe till Dinner",
        isShelfLifeOptimal = true,
        physicalText = "8.5 kg",
        subReservedText = "8.1 kg",
        freeToSellText = paneerFreeKg,
        isFreeDanger = pbmFree < 3,
        parStatusText =
          if (pbmFree < 3) "Par: Below Min (Auto-86 Armed)" else "Par: Above Threshold",
        isParOptimal = pbmFree >= 3,
        bomId = "bom_pbm",
      ),
      RawStockItem(
        id = "raw_milk",
        name = "Full-Cream Milk",
        sourceBadge = "Morning PO",
        subtitle = "Shared: Chai, Poha, Makhani, Kheer",
        shelfLifeBadge = "Use by Lunch",
        isShelfLifeOptimal = false,
        physicalText = "14.0 L",
        subReservedText = "9.5 L",
        freeToSellText = "4.5 L",
        isFreeDanger = false,
        parStatusText = "Par: Optimal",
        isParOptimal = true,
        bomId = null,
      ),
    )
  }

  fun getPrepBatchStockItems(): List<PrepBatchStockItem> =
    listOf(
      PrepBatchStockItem(
        id = "batch_makhani",
        name = "Makhani Gravy (Chilled Base)",
        shelfLifeBadge = "Safe till Dinner",
        breakdownText = "3.0 L Carryover + 12.0 L Batch 1",
      ),
      PrepBatchStockItem(
        id = "batch_potatoes",
        name = "Boiled Potatoes (Prepped Cut)",
        shelfLifeBadge = "Safe till Lunch",
        breakdownText = "2.2 kg Carryover + 5.5 kg Batch 1",
      ),
    )

  fun buildRecipeBomItems(
    yields: Map<String, Int>,
    auto86List: List<Auto86Item>,
  ): List<RecipeBomItem> {
    val pbmFree = auto86List.firstOrNull { it.id == "pbm" }?.freeToSellPortions ?: 2
    val biryaniFree = auto86List.firstOrNull { it.id == "biryani" }?.freeToSellPortions ?: 14
    return listOf(
      RecipeBomItem(
        id = "bom_pbm",
        dishName = "Paneer Butter Masala",
        summaryText = "150g Paneer + 180ml Makhani + 15g Butter",
        ingredients =
          listOf(
            BomIngredient("Fresh Paneer (Raw)", "150 g"),
            BomIngredient("Makhani Gravy (Semi-Finished Base)", "180 ml"),
            BomIngredient("Butter & Fresh Cream", "35 g"),
          ),
        yieldLossPercent = yields["bom_pbm"] ?: 6,
        maxFreePortions = pbmFree,
        auto86LinkedDishId = "pbm",
        sharedSlots =
          listOf(
            "Breakfast: Paneer Bhurji Sandwich",
            "Lunch: Veg Thali",
            "Dinner: Paneer Butter Masala",
          ),
      ),
      RecipeBomItem(
        id = "bom_biryani",
        dishName = "Chicken Biryani",
        summaryText = "220g Marinated Chicken + 180g Basmati + 40ml Ghee",
        ingredients =
          listOf(
            BomIngredient("Marinated Chicken (Prep Batch)", "220 g"),
            BomIngredient("Aged Basmati Rice (Raw)", "180 g"),
            BomIngredient("Desi Ghee & Saffron Milk", "40 ml"),
          ),
        yieldLossPercent = yields["bom_biryani"] ?: 4,
        maxFreePortions = biryaniFree,
        auto86LinkedDishId = "biryani",
        sharedSlots = listOf("Lunch: Chicken Biryani Bowl", "Dinner: Chicken Biryani"),
      ),
      RecipeBomItem(
        id = "bom_aloo",
        dishName = "Aloo Paratha",
        summaryText = "140g Boiled Potato + 90g Atta + 15g Butter",
        ingredients =
          listOf(
            BomIngredient("Boiled Potatoes (Carryover Batch)", "140 g"),
            BomIngredient("Whole Wheat Atta (Raw)", "90 g"),
            BomIngredient("White Butter & Spices", "15 g"),
          ),
        yieldLossPercent = yields["bom_aloo"] ?: 8,
        maxFreePortions = 18,
        auto86LinkedDishId = null,
        sharedSlots = listOf("Breakfast: Aloo Paratha Combo", "Dinner: Stuffed Thali Side"),
      ),
    )
  }

  fun getVendorPurchaseList(): List<VendorPurchaseItem> =
    listOf(
      VendorPurchaseItem("Fresh Paneer", "10.0 kg - 1.5 kg = ", "8.5 kg"),
      VendorPurchaseItem("Potatoes", "12.0 kg - 2.2 kg = ", "9.8 kg"),
      VendorPurchaseItem("Onions & Tomatoes", "15.0 kg - 3.5 kg = ", "11.5 kg"),
    )

  fun getRepurposeIdeas(): List<RepurposeIdea> =
    listOf(
      RepurposeIdea(
        title = "Aloo Paratha Combo (Breakfast)",
        detail = "Uses 2.2 kg Boiled Potatoes • Saves ₹540",
        yieldBadge = "+18 Bowls",
      ),
      RepurposeIdea(
        title = "Paneer Bhurji Sandwich (Breakfast)",
        detail = "Uses 1.5 kg Fresh Paneer • Saves ₹860",
        yieldBadge = "+15 Orders",
      ),
      RepurposeIdea(
        title = "Makhani Penne & Garlic Bread (Lunch)",
        detail = "Uses 1.8 L Chilled Makhani Base • Saves ₹620",
        yieldBadge = "+12 Boxes",
      ),
      RepurposeIdea(
        title = "Masala Potato & Cheese Toastie",
        detail = "Uses 0.8 kg Boiled Potatoes • Saves ₹380",
        yieldBadge = "+10 Combos",
      ),
    )
}
