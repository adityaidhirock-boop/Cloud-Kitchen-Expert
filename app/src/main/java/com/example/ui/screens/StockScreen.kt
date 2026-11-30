package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PrepBatchStockItem
import com.example.data.model.RawStockItem
import com.example.data.model.RecipeBomItem
import com.example.ui.KitchenUiState
import com.example.ui.components.KitchenAuto86Switch
import com.example.ui.components.KitchenCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.KitchenSyncTheme
import com.example.ui.theme.KitchenTextStyles

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(
  uiState: KitchenUiState,
  onSelectTab: (Int) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onOpenBomSheet: (String) -> Unit,
  onCloseBomSheet: () -> Unit,
  onUpdateYieldLoss: (String, Int) -> Unit,
  onToggleAuto86: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = KitchenSyncTheme.colors
  val query = uiState.stockSearchQuery.trim().lowercase()

  val filteredRaw =
    uiState.rawStockItems.filter {
      query.isEmpty() ||
        it.name.lowercase().contains(query) ||
        it.subtitle.lowercase().contains(query)
    }
  val filteredBatches =
    uiState.prepBatchStockItems.filter {
      query.isEmpty() ||
        it.name.lowercase().contains(query) ||
        it.breakdownText.lowercase().contains(query)
    }
  val filteredBoms =
    uiState.recipeBomItems.filter {
      query.isEmpty() ||
        it.dishName.lowercase().contains(query) ||
        it.summaryText.lowercase().contains(query)
    }

  Column(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    // Top App Bar + Slot-Flow Stepper + 3 Material Tabs
    Surface(
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .statusBarsPadding()
              .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "3-Tier Stock & BOM",
            style = KitchenTextStyles.HeadlineMd,
            color = MaterialTheme.colorScheme.onSurface,
          )
          StatusPill(
            text = "Multi-Slot Lookahead",
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }

        // Slot-Flow Stepper
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val steps =
            listOf(
              "Last Dinner" to false,
              "Breakfast (Now)" to true,
              "Lunch" to false,
              "Dinner" to false,
            )
          items(steps.size) { index ->
            val (label, isActive) = steps[index]
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color =
                  if (isActive) MaterialTheme.colorScheme.primary else ext.surfaceContainer,
              ) {
                Text(
                  text = label,
                  style = KitchenTextStyles.LabelSm,
                  color =
                    if (isActive) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
              if (index < steps.lastIndex) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(14.dp),
                )
              }
            }
          }
        }

        Spacer(Modifier.height(4.dp))
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        val tabs = listOf("Raw & Shared", "Prep Batches", "Recipe BOM")
        val selectedIndex = uiState.selectedStockTab.coerceIn(0, tabs.lastIndex)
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
          tabs.forEachIndexed { index, title ->
            val selected = selectedIndex == index
            Tab(
              selected = selected,
              onClick = { onSelectTab(index) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("stock_tab_$index"),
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

    // Main Content
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item(key = "stock_search") {
          OutlinedTextField(
            value = uiState.stockSearchQuery,
            onValueChange = onSearchQueryChange,
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search stock",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            },
            placeholder = {
              Text(
                text = "Search Paneer, Potatoes, Makhani Gravy...",
                style = KitchenTextStyles.BodyMd,
                color = MaterialTheme.colorScheme.outline,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier = Modifier.fillMaxWidth().testTag("stock_search_input"),
          )
        }

        when (uiState.selectedStockTab) {
          0 -> {
            items(filteredRaw, key = { it.id }) { item ->
              RawStockCard(
                item = item,
                onClick =
                  item.bomId?.let { bomId ->
                    { onOpenBomSheet(bomId) }
                  },
              )
            }
          }
          1 -> {
            items(filteredBatches, key = { it.id }) { batch ->
              PrepBatchStockCard(item = batch)
            }
          }
          else -> {
            items(filteredBoms, key = { it.id }) { bom ->
              RecipeBomSummaryCard(
                bom = bom,
                onClick = { onOpenBomSheet(bom.id) },
              )
            }
          }
        }
      }
    }
  }

  // 3-Tier Recipe BOM Modal Bottom Sheet
  val activeBom = uiState.activeBomItem
  if (activeBom != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = onCloseBomSheet,
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
      BomDetailSheetContent(
        bom = activeBom,
        auto86Enabled = uiState.activeBomAuto86Enabled,
        onClose = onCloseBomSheet,
        onUpdateYieldLoss = { newLoss -> onUpdateYieldLoss(activeBom.id, newLoss) },
        onToggleAuto86 = {
          activeBom.auto86LinkedDishId?.let { dishId -> onToggleAuto86(dishId) }
        },
      )
    }
  }
}

@Composable
private fun RawStockCard(
  item: RawStockItem,
  onClick: (() -> Unit)?,
) {
  val ext = KitchenSyncTheme.colors
  KitchenCard(
    onClick = onClick,
    modifier = Modifier.testTag("raw_stock_card_${item.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = item.name,
              style = KitchenTextStyles.TitleLg,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Surface(
              shape = RoundedCornerShape(6.dp),
              color =
                if (item.isShelfLifeOptimal) ext.surfaceContainer
                else MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = item.sourceBadge,
                style = KitchenTextStyles.LabelSm,
                color =
                  if (item.isShelfLifeOptimal) MaterialTheme.colorScheme.onSurfaceVariant
                  else MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          Text(
            text = item.subtitle,
            style = KitchenTextStyles.BodySm,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp),
          )
        }
        Spacer(Modifier.width(8.dp))
        StatusPill(
          text = item.shelfLifeBadge,
          containerColor =
            if (item.isShelfLifeOptimal) ext.optimalContainer else ext.warningContainer,
          contentColor =
            if (item.isShelfLifeOptimal) ext.onOptimalContainer else ext.onWarningContainer,
        )
      }

      Surface(
        shape = RoundedCornerShape(8.dp),
        color = ext.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          StockMetric("Physical", item.physicalText, MaterialTheme.colorScheme.onSurface)
          StockMetric("Sub-Reserved", item.subReservedText, MaterialTheme.colorScheme.onSurface)
          StockMetric(
            "Free-to-Sell",
            item.freeToSellText,
            if (item.isFreeDanger) ext.danger else ext.optimal,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = item.parStatusText,
          style = KitchenTextStyles.LabelSm,
          color = if (item.isParOptimal) ext.optimal else ext.danger,
        )
        if (onClick != null) {
          Text(
            text = "Inspect BOM →",
            style = KitchenTextStyles.LabelSm,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}

@Composable
private fun StockMetric(label: String, value: String, valueColor: Color) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = KitchenTextStyles.LabelSm,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = KitchenTextStyles.MonoMd,
      color = valueColor,
    )
  }
}

@Composable
private fun PrepBatchStockCard(item: PrepBatchStockItem) {
  val ext = KitchenSyncTheme.colors
  KitchenCard {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = item.name,
          style = KitchenTextStyles.TitleLg,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        StatusPill(
          text = item.shelfLifeBadge,
          containerColor = ext.optimalContainer,
          contentColor = ext.onOptimalContainer,
        )
      }
      Text(
        text = item.breakdownText,
        style = KitchenTextStyles.MonoMd,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun RecipeBomSummaryCard(
  bom: RecipeBomItem,
  onClick: () -> Unit,
) {
  KitchenCard(
    onClick = onClick,
    modifier = Modifier.testTag("bom_card_${bom.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = bom.dishName,
          style = KitchenTextStyles.TitleLg,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = bom.summaryText,
          style = KitchenTextStyles.BodySm,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Icon(
        imageVector = Icons.Filled.ChevronRight,
        contentDescription = "Inspect ${bom.dishName} BOM",
        tint = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BomDetailSheetContent(
  bom: RecipeBomItem,
  auto86Enabled: Boolean,
  onClose: () -> Unit,
  onUpdateYieldLoss: (Int) -> Unit,
  onToggleAuto86: () -> Unit,
) {
  val ext = KitchenSyncTheme.colors
  var yieldInput by remember(bom.id, bom.yieldLossPercent) {
    mutableStateOf(bom.yieldLossPercent.toString())
  }
  val isLowFree = bom.maxFreePortions < 3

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
      verticalAlignment = Alignment.Top,
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = "3-Tier Recipe BOM",
            style = KitchenTextStyles.LabelSm,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        Text(
          text = bom.dishName,
          style = KitchenTextStyles.HeadlineMd,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      IconButton(
        onClick = onClose,
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(ext.surfaceContainer)
            .testTag("close_bom_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = "Close BOM Sheet",
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }
    }

    // 3-Tier BOM Breakdown Card
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = ext.surfaceContainerLow,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        bom.ingredients.forEach { ing ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = ing.label,
              style = KitchenTextStyles.BodySm,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = ing.quantityText,
              style = KitchenTextStyles.MonoMd,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Editable Yield Loss %",
            style = KitchenTextStyles.LabelMd,
            color = MaterialTheme.colorScheme.onSurface,
          )
          OutlinedTextField(
            value = yieldInput,
            onValueChange = { raw ->
              val digits = raw.filter { it.isDigit() }.take(2)
              yieldInput = digits
              val parsed = digits.toIntOrNull()
              if (parsed != null) {
                onUpdateYieldLoss(parsed)
              }
            },
            singleLine = true,
            textStyle = KitchenTextStyles.MonoMd.copy(textAlign = TextAlign.End),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(8.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier = Modifier.width(84.dp).testTag("bom_yield_loss_input"),
          )
        }
      }
    }

    // Max Portions & Auto-86 Toggle
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isLowFree) ext.dangerContainer else ext.optimalContainer,
        modifier = Modifier.weight(1f),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "Max Portions (Free Stock)",
            style = KitchenTextStyles.LabelSm,
            color = if (isLowFree) ext.onDangerContainer else ext.onOptimalContainer,
          )
          Text(
            text = "${bom.maxFreePortions} portions",
            style = KitchenTextStyles.MonoHeadlineMd,
            color = if (isLowFree) ext.onDangerContainer else ext.onOptimalContainer,
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = ext.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier =
          Modifier.weight(1f)
            .minimumInteractiveComponentSize()
            .then(
              if (bom.auto86LinkedDishId != null)
                Modifier.clickable(onClick = onToggleAuto86)
              else Modifier
            )
            .testTag("bom_auto86_toggle"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "Auto-86 Toggle",
            style = KitchenTextStyles.LabelSm,
            color = MaterialTheme.colorScheme.onSurface,
          )
          KitchenAuto86Switch(
            checked = auto86Enabled,
            onCheckedChange = onToggleAuto86,
          )
        }
      }
    }

    // Shared Across Slots
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "Dishes Sharing Fresh Paneer",
        style = KitchenTextStyles.LabelMd,
        color = MaterialTheme.colorScheme.onSurface,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        bom.sharedSlots.forEachIndexed { idx, slotLabel ->
          val highlight = idx == bom.sharedSlots.lastIndex
          Surface(
            shape = CircleShape,
            color =
              if (highlight) MaterialTheme.colorScheme.primaryContainer
              else ext.surfaceContainer,
          ) {
            Text(
              text = slotLabel,
              style = KitchenTextStyles.LabelSm,
              color =
                if (highlight) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
      }
    }
  }
}
