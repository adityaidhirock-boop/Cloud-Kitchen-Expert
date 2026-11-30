package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Auto86Item
import com.example.data.model.BatchPrepItem
import com.example.data.model.RepurposeIdea
import com.example.ui.KitchenUiState
import com.example.ui.components.KitchenAuto86Switch
import com.example.ui.components.KitchenCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.KitchenSyncTheme
import com.example.ui.theme.KitchenTextStyles

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommandScreen(
  uiState: KitchenUiState,
  onCycleSlot: () -> Unit,
  onOpenRepurposeSheet: () -> Unit,
  onCloseRepurposeSheet: () -> Unit,
  onNavigateToHandover: () -> Unit,
  onToggleBatchCook: (String) -> Unit,
  onToggleAuto86: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = KitchenSyncTheme.colors

  Column(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    // Sticky Top App Bar
    Surface(
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            // Slot Cycle Button
            Surface(
              onClick = onCycleSlot,
              shape = RoundedCornerShape(8.dp),
              color = ext.surfaceContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("slot_cycle_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = uiState.currentSlot.displayName,
                  style = KitchenTextStyles.HeadlineMd,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Icon(
                  imageVector = Icons.Filled.ExpandMore,
                  contentDescription = "Switch meal slot",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
            }

            // Locks Countdown Pill
            StatusPill(
              text = uiState.locksMinutesLabel,
              containerColor = ext.warningContainer,
              contentColor = ext.onWarningContainer,
              leadingIcon = Icons.Filled.Schedule,
            )
          }

          // Channel Sync Status Dots
          Surface(
            shape = CircleShape,
            color = ext.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              ChannelStatusDot("Zom", ext.optimalAccent)
              ChannelStatusDot("Swg", ext.optimalAccent)
              ChannelStatusDot("POS", ext.optimalAccent)
            }
          }
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
      }
    }

    // Main Scrollable Feed
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Cross-Slot Carryover Banner
        item(key = "carryover_banner") {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = ext.optimalContainer,
            border = BorderStroke(1.dp, ext.optimalAccent),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(
                  imageVector = Icons.Filled.Eco,
                  contentDescription = "Carryover savings",
                  tint = ext.optimal,
                  modifier = Modifier.padding(top = 2.dp).size(20.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = "From Last Dinner → Breakfast",
                    style = KitchenTextStyles.TitleMd,
                    color = ext.onOptimalContainer,
                  )
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = "14.5 kg usable stock & 2 chilled bases saved ",
                      style = KitchenTextStyles.BodySm,
                      color = ext.onOptimalContainer,
                    )
                    Text(
                      text = "₹2,400",
                      style = KitchenTextStyles.MonoMd,
                      color = ext.onOptimalContainer,
                    )
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Verified Chiller Carryover",
                  style = KitchenTextStyles.LabelSm,
                  color = ext.onOptimalContainer,
                )
                OutlinedButton(
                  onClick = onOpenRepurposeSheet,
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("open_repurpose_button"),
                  shape = CircleShape,
                  border = BorderStroke(1.dp, ext.optimal),
                  colors =
                    ButtonDefaults.outlinedButtonColors(
                      containerColor = MaterialTheme.colorScheme.surface,
                      contentColor = ext.optimal,
                    ),
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(Modifier.width(6.dp))
                  Text(
                    text = "Repurpose Ideas (4)",
                    style = KitchenTextStyles.LabelMd,
                  )
                }
              }
            }
          }
        }

        // Horizontal Scrollable KPI Strip
        item(key = "kpi_strip") {
          val kpiItems =
            listOf(
              KpiData(
                label = "Locked Subs",
                value = "142",
                valueColor = ext.optimal,
                subtitle = "100% BOM reserved",
                minWidth = 132.dp,
              ),
              KpiData(
                label = "Live Orders",
                value = uiState.totalLiveOrdersCount.toString(),
                valueColor = MaterialTheme.colorScheme.primary,
                subtitle =
                  "${uiState.queuedBadgeCount} Queued • ${uiState.preppingBadgeCount} Prep",
                minWidth = 140.dp,
              ),
              KpiData(
                label = "Stock Variance",
                value = uiState.kpiVarianceFormatted,
                valueColor = ext.warning,
                subtitle = "Paneer & Cream",
                minWidth = 132.dp,
              ),
              KpiData(
                label = "Par Alerts",
                value = "${uiState.lowParCount} Low / 2 Surp",
                valueColor = ext.danger,
                subtitle = "Auto-86 armed",
                minWidth = 148.dp,
              ),
            )
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(kpiItems) { kpi ->
              KitchenCard(
                modifier = Modifier.widthIn(min = kpi.minWidth),
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = kpi.label,
                    style = KitchenTextStyles.LabelSm,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = kpi.value,
                    style = KitchenTextStyles.MonoHeadlineMd,
                    color = kpi.valueColor,
                  )
                  Text(
                    text = kpi.subtitle,
                    style = KitchenTextStyles.BodySm,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }

        // Staged Batch Prep Header
        item(key = "staged_header") {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Staged Batch Prep",
              style = KitchenTextStyles.HeadlineMd,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Yield-Adjusted BOM",
              style = KitchenTextStyles.LabelSm,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // Staged Batch Prep Cards
        items(uiState.batchPreps, key = { it.id }) { batch ->
          BatchPrepCard(
            batch = batch,
            onToggleCook = { onToggleBatchCook(batch.id) },
          )
        }

        // Auto-86 Stock Reserve Header
        item(key = "auto86_header") {
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Auto-86 Stock Reserve",
              style = KitchenTextStyles.HeadlineMd,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Trigger < 3 Free",
              style = KitchenTextStyles.LabelSm,
              color = ext.danger,
            )
          }
        }

        // Auto-86 Reserve Cards
        items(uiState.auto86Items, key = { it.id }) { item ->
          Auto86Card(
            item = item,
            onToggleSwitch = { onToggleAuto86(item.id) },
          )
        }
      }
    }
  }

  // Modal Bottom Sheet: Repurpose Ideas
  if (uiState.isRepurposeSheetOpen) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = onCloseRepurposeSheet,
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
      RepurposeIdeasSheetContent(
        ideas = uiState.repurposeIdeas,
        onClose = onCloseRepurposeSheet,
        onOpenHandover = {
          onCloseRepurposeSheet()
          onNavigateToHandover()
        },
      )
    }
  }
}

private data class KpiData(
  val label: String,
  val value: String,
  val valueColor: Color,
  val subtitle: String,
  val minWidth: androidx.compose.ui.unit.Dp,
)

@Composable
private fun ChannelStatusDot(label: String, dotColor: Color) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
    Text(
      text = label,
      style = KitchenTextStyles.LabelSm,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun BatchPrepCard(
  batch: BatchPrepItem,
  onToggleCook: () -> Unit,
) {
  val ext = KitchenSyncTheme.colors
  val buttonColor by
    animateColorAsState(
      targetValue = if (batch.isCooking) ext.optimal else MaterialTheme.colorScheme.primary,
      label = "cook_btn_color",
    )

  KitchenCard {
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
          Text(
            text = batch.title,
            style = KitchenTextStyles.TitleLg,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = batch.subtitle,
            style = KitchenTextStyles.BodySm,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(Modifier.width(8.dp))
        StatusPill(
          text = batch.badgeLabel,
          containerColor = ext.warningContainer,
          contentColor = ext.onWarningContainer,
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
          MetricColumn(batch.metric1Label, batch.metric1Value, MaterialTheme.colorScheme.onSurface)
          MetricColumn(batch.metric2Label, batch.metric2Value, ext.optimal)
          MetricColumn(batch.metric3Label, batch.metric3Value, MaterialTheme.colorScheme.onSurface)
        }
      }

      Button(
        onClick = onToggleCook,
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("cook_now_button_${batch.id}"),
        shape = RoundedCornerShape(8.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.SoupKitchen,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text =
            if (batch.isCooking) "Batch 1 Cooking • KOT Fired" else "Cook Now (Batch 1)",
          style = KitchenTextStyles.LabelLg,
        )
      }
    }
  }
}

@Composable
private fun MetricColumn(label: String, value: String, valueColor: Color) {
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
private fun Auto86Card(
  item: Auto86Item,
  onToggleSwitch: () -> Unit,
) {
  val ext = KitchenSyncTheme.colors
  val isLow = item.isLowStock
  val borderColor = if (isLow) ext.dangerAccent else MaterialTheme.colorScheme.outlineVariant

  KitchenCard(borderColor = borderColor) {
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
          Text(
            text = item.dishName,
            style = KitchenTextStyles.TitleLg,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = item.subtitle,
            style = KitchenTextStyles.BodySm,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(Modifier.width(8.dp))
        StatusPill(
          text = if (isLow) "Low Free Stock" else "Optimal",
          containerColor = if (isLow) ext.dangerContainer else ext.optimalContainer,
          contentColor = if (isLow) ext.onDangerContainer else ext.onOptimalContainer,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (isLow) ext.optimalContainer else ext.surfaceContainerLow,
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "Reserved (Subs)",
              style = KitchenTextStyles.LabelSm,
              color =
                if (isLow) ext.onOptimalContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "${item.reservedSubsPortions} portions",
              style = KitchenTextStyles.MonoTitleLg,
              color = if (isLow) ext.optimal else MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (isLow) ext.dangerContainer else ext.optimalContainer,
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "Free-to-Sell",
              style = KitchenTextStyles.LabelSm,
              color = if (isLow) ext.onDangerContainer else ext.onOptimalContainer,
            )
            Text(
              text = "${item.freeToSellPortions} portions",
              style = KitchenTextStyles.MonoTitleLg,
              color = if (isLow) ext.onDangerContainer else ext.optimal,
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(8.dp),
        color = ext.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onToggleSwitch)
            .testTag("auto86_switch_${item.id}"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Auto-86 Online Menu (Zomato/Swiggy)",
            style = KitchenTextStyles.TitleMd,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(Modifier.width(8.dp))
          KitchenAuto86Switch(
            checked = item.auto86Enabled,
            onCheckedChange = onToggleSwitch,
          )
        }
      }
    }
  }
}

@Composable
private fun RepurposeIdeasSheetContent(
  ideas: List<RepurposeIdea>,
  onClose: () -> Unit,
  onOpenHandover: () -> Unit,
) {
  val ext = KitchenSyncTheme.colors
  Column(
    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(
          text = "Repurpose Ideas (4)",
          style = KitchenTextStyles.HeadlineMd,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "From Last Dinner Chiller Surplus",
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
            .testTag("close_repurpose_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = "Close Repurpose Ideas",
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }
    }

    ideas.forEach { idea ->
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = ext.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = idea.title,
              style = KitchenTextStyles.TitleMd,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = idea.detail,
              style = KitchenTextStyles.BodySm,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(Modifier.width(8.dp))
          StatusPill(
            text = idea.yieldBadge,
            containerColor = ext.optimalContainer,
            contentColor = ext.onOptimalContainer,
          )
        }
      }
    }

    Button(
      onClick = onOpenHandover,
      modifier =
        Modifier.fillMaxWidth()
          .minimumInteractiveComponentSize()
          .testTag("open_handover_from_sheet_button"),
      shape = RoundedCornerShape(8.dp),
      contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp),
    ) {
      Text(
        text = "Open Handover & Flash Combos",
        style = KitchenTextStyles.LabelLg.copy(fontWeight = FontWeight.SemiBold),
      )
    }
  }
}
