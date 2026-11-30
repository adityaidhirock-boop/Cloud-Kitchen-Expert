package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AuditCountItem
import com.example.data.model.Auto86Item
import com.example.data.model.BatchPrepItem
import com.example.data.model.CarryoverItem
import com.example.data.model.HandoverTargetSlot
import com.example.data.model.KitchenOrder
import com.example.data.model.MealSlot
import com.example.data.model.OrderStatus
import com.example.data.model.PosDishItem
import com.example.data.model.PrepBatchStockItem
import com.example.data.model.RawStockItem
import com.example.data.model.RecipeBomItem
import com.example.data.model.RepurposeIdea
import com.example.data.model.SubscriberItem
import com.example.data.model.VendorPurchaseItem
import com.example.data.model.WasteReason
import com.example.data.repository.KitchenRepository
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KitchenUiState(
  val currentSlot: MealSlot = MealSlot.DINNER,
  val handoverTargetSlot: HandoverTargetSlot = HandoverTargetSlot.MORNING_BREAKFAST,
  val countdownSeconds: Int = 42 * 60 + 18,
  val isPrepLocked: Boolean = false,
  val selectedWasteReason: WasteReason? = null,
  val batchPreps: List<BatchPrepItem> = emptyList(),
  val auto86Items: List<Auto86Item> = emptyList(),
  val orders: List<KitchenOrder> = emptyList(),
  val posDishes: List<PosDishItem> = emptyList(),
  val carryoverItems: List<CarryoverItem> = emptyList(),
  val auditItems: List<AuditCountItem> = emptyList(),
  val subscribers: List<SubscriberItem> = emptyList(),
  val rawStockItems: List<RawStockItem> = emptyList(),
  val prepBatchStockItems: List<PrepBatchStockItem> = emptyList(),
  val recipeBomItems: List<RecipeBomItem> = emptyList(),
  val vendorPurchaseList: List<VendorPurchaseItem> = emptyList(),
  val repurposeIdeas: List<RepurposeIdea> = emptyList(),
  val isRepurposeSheetOpen: Boolean = false,
  val isPosSheetOpen: Boolean = false,
  val posQuantities: Map<String, Int> = mapOf("pos_biryani" to 1, "pos_pbm" to 0, "pos_aloo" to 0),
  val posNote: String = "",
  val selectedChannelFilter: String = "all",
  val selectedOrderStatusTab: OrderStatus = OrderStatus.QUEUED,
  val subsSearchQuery: String = "",
  val selectedStockTab: Int = 0,
  val stockSearchQuery: String = "",
  val activeBomId: String? = null,
  val snackbarMessage: String? = null,
) {
  val cutoffTimerFormatted: String
    get() {
      val hrs = countdownSeconds / 3600
      val mins = (countdownSeconds % 3600) / 60
      val secs = countdownSeconds % 60
      return String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    }

  val locksMinutesLabel: String
    get() = "Locks ${(countdownSeconds / 60).coerceAtLeast(1)}m"

  val totalLiveOrdersCount: Int
    get() = 32 + orders.size

  val queuedBadgeCount: Int
    get() = 8 + orders.count { it.status == OrderStatus.QUEUED }

  val preppingBadgeCount: Int
    get() = 7 + orders.count { it.status == OrderStatus.PREPPING }

  val readyBadgeCount: Int
    get() = 17 + orders.count { it.status == OrderStatus.READY }

  val lowParCount: Int
    get() = 2 + auto86Items.count { it.isLowStock }

  val overallVarianceFormatted: String
    get() {
      if (auditItems.isEmpty()) return "-4.0%"
      val paneer = auditItems.firstOrNull { it.id == "audit_paneer" }
      val milk = auditItems.firstOrNull { it.id == "audit_milk" }
      val avg =
        if (paneer != null && milk != null) {
          (paneer.variancePercent * 0.76 + milk.variancePercent * 0.24)
        } else {
          auditItems.map { it.variancePercent }.average()
        }
      val rounded = (avg * 10.0).roundToInt() / 10.0
      return String.format(Locale.US, "%+.1f%%", rounded).replace("+", "+")
    }

  val kpiVarianceFormatted: String
    get() {
      if (auditItems.isEmpty()) return "-4%"
      val paneer = auditItems.firstOrNull { it.id == "audit_paneer" }
      val v = (paneer?.variancePercent ?: -4.0).roundToInt()
      return if (v > 0) "+$v%" else "$v%"
    }

  val activeBomItem: RecipeBomItem?
    get() = recipeBomItems.firstOrNull { it.id == activeBomId }

  val activeBomAuto86Enabled: Boolean
    get() {
      val linkedId = activeBomItem?.auto86LinkedDishId ?: return false
      return auto86Items.firstOrNull { it.id == linkedId }?.auto86Enabled ?: false
    }
}

private data class LocalTransientState(
  val countdownSeconds: Int = 42 * 60 + 18,
  val isRepurposeSheetOpen: Boolean = false,
  val isPosSheetOpen: Boolean = false,
  val posQuantities: Map<String, Int> = mapOf("pos_biryani" to 1, "pos_pbm" to 0, "pos_aloo" to 0),
  val posNote: String = "",
  val selectedChannelFilter: String = "all",
  val selectedOrderStatusTab: OrderStatus = OrderStatus.QUEUED,
  val subsSearchQuery: String = "",
  val selectedStockTab: Int = 0,
  val stockSearchQuery: String = "",
  val activeBomId: String? = null,
  val snackbarMessage: String? = null,
)

class KitchenViewModel(private val repository: KitchenRepository) : ViewModel() {

  private val transient = MutableStateFlow(LocalTransientState())

  private val staticSubscribers = repository.getSubscribers()
  private val staticPrepBatches = repository.getPrepBatchStockItems()
  private val staticVendorList = repository.getVendorPurchaseList()
  private val staticRepurposeIdeas = repository.getRepurposeIdeas()

  init {
    viewModelScope.launch { repository.ensureSeeded() }
    viewModelScope.launch {
      while (true) {
        delay(1000L)
        transient.update { state ->
          val nextSec = if (state.countdownSeconds > 0) state.countdownSeconds - 1 else 42 * 60 + 18
          state.copy(countdownSeconds = nextSec)
        }
      }
    }
  }

  private val coreDataFlow =
    combine(
      repository.currentSlot,
      repository.handoverTargetSlot,
      repository.isPrepLocked,
      repository.selectedWasteReason,
      repository.batchPreps,
    ) { slot, targetSlot, prepLocked, wasteReason, batches ->
      CoreOpsTuple(slot, targetSlot, prepLocked, wasteReason, batches)
    }

  private val inventoryAndOrdersFlow =
    combine(
      repository.auto86Items,
      repository.orders,
      repository.posDishes,
      repository.bomYields,
      repository.carryoverItems,
      repository.auditItems,
    ) { values ->
      @Suppress("UNCHECKED_CAST")
      InventoryTuple(
        auto86 = values[0] as List<Auto86Item>,
        orders = values[1] as List<KitchenOrder>,
        posDishes = values[2] as List<PosDishItem>,
        bomYields = values[3] as Map<String, Int>,
        carryovers = values[4] as List<CarryoverItem>,
        audits = values[5] as List<AuditCountItem>,
      )
    }

  val uiState: StateFlow<KitchenUiState> =
    combine(coreDataFlow, inventoryAndOrdersFlow, transient) { core, inv, ui ->
        KitchenUiState(
          currentSlot = core.slot,
          handoverTargetSlot = core.targetSlot,
          countdownSeconds = ui.countdownSeconds,
          isPrepLocked = core.prepLocked,
          selectedWasteReason = core.wasteReason,
          batchPreps = core.batches,
          auto86Items = inv.auto86,
          orders = inv.orders,
          posDishes = inv.posDishes,
          carryoverItems = inv.carryovers,
          auditItems = inv.audits,
          subscribers = staticSubscribers,
          rawStockItems = repository.buildRawStockItems(inv.auto86),
          prepBatchStockItems = staticPrepBatches,
          recipeBomItems = repository.buildRecipeBomItems(inv.bomYields, inv.auto86),
          vendorPurchaseList = staticVendorList,
          repurposeIdeas = staticRepurposeIdeas,
          isRepurposeSheetOpen = ui.isRepurposeSheetOpen,
          isPosSheetOpen = ui.isPosSheetOpen,
          posQuantities = ui.posQuantities,
          posNote = ui.posNote,
          selectedChannelFilter = ui.selectedChannelFilter,
          selectedOrderStatusTab = ui.selectedOrderStatusTab,
          subsSearchQuery = ui.subsSearchQuery,
          selectedStockTab = ui.selectedStockTab,
          stockSearchQuery = ui.stockSearchQuery,
          activeBomId = ui.activeBomId,
          snackbarMessage = ui.snackbarMessage,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue =
          KitchenUiState(
            subscribers = staticSubscribers,
            prepBatchStockItems = staticPrepBatches,
            vendorPurchaseList = staticVendorList,
            repurposeIdeas = staticRepurposeIdeas,
          ),
      )

  fun cycleMealSlot() {
    viewModelScope.launch { repository.cycleMealSlot() }
  }

  fun cycleHandoverTargetSlot() {
    viewModelScope.launch { repository.cycleHandoverTargetSlot() }
  }

  fun toggleBatchCooking(id: String) {
    viewModelScope.launch { repository.toggleBatchCooking(id) }
  }

  fun toggleAuto86(id: String) {
    viewModelScope.launch { repository.toggleAuto86(id) }
  }

  fun openRepurposeSheet() {
    transient.update { it.copy(isRepurposeSheetOpen = true) }
  }

  fun closeRepurposeSheet() {
    transient.update { it.copy(isRepurposeSheetOpen = false) }
  }

  fun openPosSheet() {
    transient.update { it.copy(isPosSheetOpen = true) }
  }

  fun closePosSheet() {
    transient.update { it.copy(isPosSheetOpen = false) }
  }

  fun stepPosDish(dishId: String, delta: Int, maxFree: Int) {
    transient.update { state ->
      val current = state.posQuantities[dishId] ?: 0
      val next = (current + delta).coerceIn(0, maxFree)
      state.copy(posQuantities = state.posQuantities + (dishId to next))
    }
  }

  fun updatePosNote(note: String) {
    transient.update { it.copy(posNote = note) }
  }

  fun fireOfflineOrder() {
    val snapshot = transient.value
    viewModelScope.launch {
      val code = repository.fireOfflineOrder(snapshot.posQuantities, snapshot.posNote)
      if (code != null) {
        transient.update {
          it.copy(
            isPosSheetOpen = false,
            posQuantities = mapOf("pos_biryani" to 0, "pos_pbm" to 0, "pos_aloo" to 0),
            posNote = "",
            selectedOrderStatusTab = OrderStatus.QUEUED,
            selectedChannelFilter = "all",
            snackbarMessage = "KOT $code fired & Free-to-Sell stock deducted",
          )
        }
      } else {
        transient.update { it.copy(snackbarMessage = "Select at least 1 available dish") }
      }
    }
  }

  fun selectChannelFilter(filter: String) {
    transient.update { it.copy(selectedChannelFilter = filter) }
  }

  fun selectOrderStatusTab(status: OrderStatus) {
    transient.update { it.copy(selectedOrderStatusTab = status) }
  }

  fun advanceOrderStatus(orderId: String) {
    viewModelScope.launch { repository.advanceOrderStatus(orderId) }
  }

  fun togglePrepLocked() {
    viewModelScope.launch { repository.togglePrepLocked() }
  }

  fun updateSubsSearch(query: String) {
    transient.update { it.copy(subsSearchQuery = query) }
  }

  fun selectStockTab(tabIndex: Int) {
    transient.update { it.copy(selectedStockTab = tabIndex) }
  }

  fun updateStockSearch(query: String) {
    transient.update { it.copy(stockSearchQuery = query) }
  }

  fun openBomSheet(bomId: String) {
    transient.update { it.copy(activeBomId = bomId) }
  }

  fun closeBomSheet() {
    transient.update { it.copy(activeBomId = null) }
  }

  fun updateBomYieldLoss(bomId: String, yieldLossPercent: Int) {
    viewModelScope.launch { repository.updateBomYieldLoss(bomId, yieldLossPercent) }
  }

  fun toggleCarryover(id: String) {
    viewModelScope.launch { repository.toggleCarryover(id) }
  }

  fun toggleFlashCombo(id: String) {
    viewModelScope.launch { repository.toggleFlashCombo(id) }
  }

  fun stepAuditCount(id: String, delta: Double) {
    viewModelScope.launch { repository.stepAuditCount(id, delta) }
  }

  fun selectWasteReason(reason: WasteReason) {
    viewModelScope.launch { repository.selectWasteReason(reason) }
  }

  fun clearSnackbar() {
    transient.update { it.copy(snackbarMessage = null) }
  }

  private data class CoreOpsTuple(
    val slot: MealSlot,
    val targetSlot: HandoverTargetSlot,
    val prepLocked: Boolean,
    val wasteReason: WasteReason?,
    val batches: List<BatchPrepItem>,
  )

  private data class InventoryTuple(
    val auto86: List<Auto86Item>,
    val orders: List<KitchenOrder>,
    val posDishes: List<PosDishItem>,
    val bomYields: Map<String, Int>,
    val carryovers: List<CarryoverItem>,
    val audits: List<AuditCountItem>,
  )

  class Factory(private val repository: KitchenRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = KitchenViewModel(repository) as T
  }
}
