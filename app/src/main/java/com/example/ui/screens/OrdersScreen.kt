package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.KitchenOrder
import com.example.data.model.OrderStatus
import com.example.data.model.PosDishItem
import com.example.ui.KitchenUiState
import com.example.ui.components.ChannelBadge
import com.example.ui.components.KitchenCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.KitchenSyncTheme
import com.example.ui.theme.KitchenTextStyles

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
  uiState: KitchenUiState,
  onSelectChannelFilter: (String) -> Unit,
  onSelectStatusTab: (OrderStatus) -> Unit,
  onAdvanceOrderStatus: (String) -> Unit,
  onClosePosSheet: () -> Unit,
  onStepPosDish: (String, Int, Int) -> Unit,
  onUpdatePosNote: (String) -> Unit,
  onFireOfflineOrder: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = KitchenSyncTheme.colors
  val filterOptions =
    listOf(
      "all" to "All",
      "subs" to "Subs",
      "online" to "Zomato/Swiggy",
      "offline" to "Offline",
    )

  val filteredOrders =
    uiState.orders.filter { order ->
      order.status == uiState.selectedOrderStatusTab &&
        (uiState.selectedChannelFilter == "all" ||
          order.channel.filterGroup == uiState.selectedChannelFilter)
    }

  Column(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    // Sticky Header + Channel Filter Chips + Status Tabs
    Surface(
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .statusBarsPadding()
              .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Live Orders & POS",
            style = KitchenTextStyles.HeadlineMd,
            color = MaterialTheme.colorScheme.onSurface,
          )
          StatusPill(
            text = "BOM Auto-Deduct ON",
            containerColor = ext.optimalContainer,
            contentColor = ext.onOptimalContainer,
            leadingIcon = Icons.Filled.CheckCircle,
          )
        }

        // Segmented Channel Filter Chips
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(filterOptions) { (key, label) ->
            val active = uiState.selectedChannelFilter == key
            Surface(
              onClick = { onSelectChannelFilter(key) },
              shape = CircleShape,
              color =
                if (active) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface,
              border =
                if (active) null
                else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("channel_filter_$key"),
            ) {
              Text(
                text = label,
                style = KitchenTextStyles.LabelMd,
                color =
                  if (active) MaterialTheme.colorScheme.onPrimary
                  else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              )
            }
          }
        }

        Spacer(Modifier.height(6.dp))
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        // 3 Status Tabs
        val tabs =
          listOf(
            OrderStatus.QUEUED to "Queued (${uiState.queuedBadgeCount})",
            OrderStatus.PREPPING to "Prepping (${uiState.preppingBadgeCount})",
            OrderStatus.READY to "Ready (${uiState.readyBadgeCount})",
          )
        val selectedIndex = tabs.indexOfFirst { it.first == uiState.selectedOrderStatusTab }.coerceAtLeast(0)

        TabRow(
          selectedTabIndex = selectedIndex,
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = MaterialTheme.colorScheme.primary,
          indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
              modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
              height = 2.dp,
              color = MaterialTheme.colorScheme.primary,
            )
          },
        ) {
          tabs.forEach { (status, title) ->
            val selected = status == uiState.selectedOrderStatusTab
            Tab(
              selected = selected,
              onClick = { onSelectStatusTab(status) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("order_tab_${status.name}"),
              text = {
                Text(
                  text = title,
                  style = KitchenTextStyles.LabelMd,
                  color =
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              },
            )
          }
        }
      }
    }

    // Order Cards List
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      if (filteredOrders.isEmpty()) {
        Column(
          modifier = Modifier.fillMaxSize().padding(32.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.ReceiptLong,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(44.dp),
          )
          Spacer(Modifier.height(8.dp))
          Text(
            text = "No ${uiState.selectedOrderStatusTab.label.lowercase()} orders in this channel",
            style = KitchenTextStyles.TitleMd,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "Tap + Offline Order to fire a walk-in or WhatsApp KOT",
            style = KitchenTextStyles.BodySm,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 108.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(filteredOrders, key = { it.id }) { order ->
            OrderCard(
              order = order,
              onActionClick = { onAdvanceOrderStatus(order.id) },
            )
          }
        }
      }
    }
  }

  // Modal Bottom Sheet: + Offline Order POS
  if (uiState.isPosSheetOpen) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = onClosePosSheet,
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
      OfflinePosSheetContent(
        dishes = uiState.posDishes,
        quantities = uiState.posQuantities,
        note = uiState.posNote,
        onClose = onClosePosSheet,
        onStepDish = onStepPosDish,
        onUpdateNote = onUpdatePosNote,
        onFireKot = onFireOfflineOrder,
      )
    }
  }
}

@Composable
private fun OrderCard(
  order: KitchenOrder,
  onActionClick: () -> Unit,
) {
  val ext = KitchenSyncTheme.colors
  val elapsedColor =
    when {
      order.status == OrderStatus.READY -> ext.optimal
      order.isElapsedDanger -> ext.danger
      order.isElapsedWarning -> ext.warning
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  KitchenCard {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ChannelBadge(channel = order.channel)
          Text(
            text = order.orderCode,
            style = KitchenTextStyles.MonoMd,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = ext.surfaceContainer,
          ) {
            Text(
              text = order.slotLabel,
              style = KitchenTextStyles.LabelSm,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }

        Text(
          text = order.elapsedText,
          style =
            if (order.status == OrderStatus.READY) KitchenTextStyles.LabelSm
            else KitchenTextStyles.MonoMd,
          color = elapsedColor,
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = order.itemsSummary,
          style = KitchenTextStyles.TitleMd,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (order.note.isNotBlank()) {
          Text(
            text = order.note,
            style = KitchenTextStyles.BodySm,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (order.status != OrderStatus.READY) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          StatusPill(
            text = "Stock Deducted ✓",
            containerColor = ext.optimalContainer,
            contentColor = ext.onOptimalContainer,
            leadingIcon = if (order.isSubsLocked) Icons.Filled.Lock else Icons.Filled.Check,
          )

          Button(
            onClick = onActionClick,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .testTag("order_action_button_${order.id}"),
            shape = RoundedCornerShape(8.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor =
                  if (order.status == OrderStatus.QUEUED) MaterialTheme.colorScheme.primary
                  else ext.optimal,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
          ) {
            Text(
              text = if (order.status == OrderStatus.QUEUED) "Start Prep" else "Ready",
              style = KitchenTextStyles.LabelLg,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OfflinePosSheetContent(
  dishes: List<PosDishItem>,
  quantities: Map<String, Int>,
  note: String,
  onClose: () -> Unit,
  onStepDish: (String, Int, Int) -> Unit,
  onUpdateNote: (String) -> Unit,
  onFireKot: () -> Unit,
) {
  val ext = KitchenSyncTheme.colors
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "New Offline Order",
          style = KitchenTextStyles.HeadlineMd,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Walk-in / Phone / WhatsApp • Locks Free-to-Sell",
          style = KitchenTextStyles.BodySm,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      IconButton(
        onClick = onClose,
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(ext.surfaceContainer)
            .testTag("close_pos_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = "Close Offline Order",
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }
    }

    // 2-Column Quick-Tap Dish Grid
    val rows = dishes.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      rows.forEach { pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          pair.forEach { dish ->
            PosDishTile(
              dish = dish,
              qty = quantities[dish.id] ?: 0,
              onStep = { delta -> onStepDish(dish.id, delta, dish.freePortions) },
              modifier = Modifier.weight(1f),
            )
          }
          if (pair.size == 1) {
            Spacer(Modifier.weight(1f))
          }
        }
      }
    }

    // Customer Note Field
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "Customer / Kitchen Note",
        style = KitchenTextStyles.LabelMd,
        color = MaterialTheme.colorScheme.onSurface,
      )
      OutlinedTextField(
        value = note,
        onValueChange = onUpdateNote,
        placeholder = {
          Text(
            text = "e.g., WhatsApp pickup at 8:15 PM, less oil",
            style = KitchenTextStyles.BodyMd,
            color = MaterialTheme.colorScheme.outline,
          )
        },
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = ext.surfaceContainerLow,
            unfocusedContainerColor = ext.surfaceContainerLow,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          ),
        modifier = Modifier.fillMaxWidth().testTag("pos_note_input"),
      )
    }

    Button(
      onClick = onFireKot,
      modifier =
        Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("fire_kot_button"),
      shape = RoundedCornerShape(8.dp),
      contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.LocalFireDepartment,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = "Fire KOT & Deduct Stock",
        style = KitchenTextStyles.LabelLg,
      )
    }
  }
}

@Composable
private fun PosDishTile(
  dish: PosDishItem,
  qty: Int,
  onStep: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = KitchenSyncTheme.colors
  val isSelected = qty > 0
  val isBlocked = dish.isLockedForSubs || dish.freePortions == 0

  val cardBg =
    when {
      isBlocked -> ext.surfaceContainer
      isSelected -> MaterialTheme.colorScheme.primaryContainer
      else -> ext.surfaceContainerLow
    }
  val borderColor =
    if (isSelected && !isBlocked) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outlineVariant

  val (badgeBg, badgeFg, badgeText) =
    when {
      isBlocked -> Triple(ext.dangerContainer, ext.onDangerContainer, "0 Free (Subs Locked)")
      dish.freePortions < 3 ->
        Triple(ext.warningContainer, ext.onWarningContainer, "${dish.freePortions} Free")
      else -> Triple(ext.optimalContainer, ext.onOptimalContainer, "${dish.freePortions} Free")
    }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = cardBg,
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier.then(if (isBlocked) Modifier.alpha(0.65f) else Modifier),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        StatusPill(text = badgeText, containerColor = badgeBg, contentColor = badgeFg)
        Text(
          text = dish.name,
          style = KitchenTextStyles.TitleMd,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "₹${dish.priceInr}",
          style = KitchenTextStyles.MonoSm,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (isBlocked) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = ext.surfaceContainerHigh,
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
            Text(
              text = "Reserved for Subs",
              style = KitchenTextStyles.LabelSm,
              color = MaterialTheme.colorScheme.outline,
            )
          }
        }
      } else {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(ext.surfaceContainer)
                  .clickable { onStep(-1) }
                  .testTag("pos_minus_${dish.id}"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "−",
                style = KitchenTextStyles.TitleLg,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Text(
              text = qty.toString(),
              style = KitchenTextStyles.MonoMd,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(MaterialTheme.colorScheme.primary)
                  .clickable { onStep(1) }
                  .testTag("pos_plus_${dish.id}"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "+",
                style = KitchenTextStyles.TitleLg,
                color = MaterialTheme.colorScheme.onPrimary,
              )
            }
          }
        }
      }
    }
  }
}
