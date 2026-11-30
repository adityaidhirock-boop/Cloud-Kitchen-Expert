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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.model.AuditCountItem
import com.example.data.model.CarryoverItem
import com.example.data.model.WasteReason
import com.example.ui.KitchenUiState
import com.example.ui.components.KitchenCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.KitchenSyncTheme
import com.example.ui.theme.KitchenTextStyles
import java.util.Locale

@Composable
fun HandoverScreen(
  uiState: KitchenUiState,
  onCycleTargetSlot: () -> Unit,
  onToggleCarryover: (String) -> Unit,
  onToggleFlashCombo: (String) -> Unit,
  onStepAuditCount: (String, Double) -> Unit,
  onSelectWasteReason: (WasteReason) -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = KitchenSyncTheme.colors

  Column(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    // Top App Bar + Handover Selector
    Surface(
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "Shift Handover & Audit",
            style = KitchenTextStyles.HeadlineMd,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = ext.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Closing: Dinner",
                style = KitchenTextStyles.LabelMd,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "to",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Row(
                modifier =
                  Modifier.clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onCycleTargetSlot)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("handover_target_slot_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = uiState.handoverTargetSlot.displayName,
                  style = KitchenTextStyles.LabelMd,
                  color = MaterialTheme.colorScheme.primary,
                )
                Icon(
                  imageVector = Icons.Filled.ExpandMore,
                  contentDescription = "Cycle handover target slot",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
      }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Smart Carryover Header
        item(key = "carryover_header") {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Smart Carryover",
              style = KitchenTextStyles.HeadlineMd,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Chiller Guardrails ON",
              style = KitchenTextStyles.LabelSm,
              color = ext.optimal,
            )
          }
        }

        // Smart Carryover Cards
        items(uiState.carryoverItems, key = { it.id }) { item ->
          CarryoverCard(
            item = item,
            onCarryoverClick = { onToggleCarryover(item.id) },
            onFlashClick = { onToggleFlashCombo(item.id) },
          )
        }

        // Net Vendor Purchase List Card
        item(key = "vendor_list") {
          KitchenCard {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Net Vendor Purchase List",
                  style = KitchenTextStyles.TitleLg,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                StatusPill(
                  text = "Saved ₹2,400",
                  containerColor = ext.optimalContainer,
                  contentColor = ext.onOptimalContainer,
                )
              }

              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                uiState.vendorPurchaseList.forEachIndexed { idx, row ->
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = row.name,
                      style = KitchenTextStyles.BodyMd,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text =
                        buildAnnotatedString {
                          append(row.grossMinusCarryover)
                          withStyle(
                            SpanStyle(
                              color = ext.optimal,
                              fontWeight = FontWeight.Bold,
                            )
                          ) {
                            append(row.netQtyText)
                          }
                        },
                      style = KitchenTextStyles.MonoMd,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                  if (idx < uiState.vendorPurchaseList.lastIndex) {
                    HorizontalDivider(
                      thickness = 1.dp,
                      color = MaterialTheme.colorScheme.outlineVariant,
                    )
                  }
                }
              }
            }
          }
        }

        // 5-Min Audit & Waste Logger Card
        item(key = "audit_waste_logger") {
          KitchenCard {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "5-Min Audit & Waste Logger",
                    style = KitchenTextStyles.TitleLg,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "Top high-cost items physical count",
                    style = KitchenTextStyles.BodySm,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Spacer(Modifier.width(8.dp))
                StatusPill(
                  text = "${uiState.overallVarianceFormatted} Var",
                  containerColor = ext.warningContainer,
                  contentColor = ext.onWarningContainer,
                )
              }

              // Physical Count Steppers
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.auditItems.forEach { audit ->
                  AuditStepperRow(
                    item = audit,
                    onStep = { delta -> onStepAuditCount(audit.id, delta) },
                  )
                }
              }

              // 4-Chip Quick Waste Logger (2x2 Grid)
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = "Quick Waste Reason",
                  style = KitchenTextStyles.LabelMd,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                val rows = WasteReason.entries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  rows.forEach { pair ->
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      pair.forEach { reason ->
                        val selected = uiState.selectedWasteReason == reason
                        Surface(
                          onClick = { onSelectWasteReason(reason) },
                          shape = CircleShape,
                          color =
                            if (selected) ext.danger else MaterialTheme.colorScheme.surface,
                          border =
                            if (selected) null
                            else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                          modifier =
                            Modifier.weight(1f)
                              .minimumInteractiveComponentSize()
                              .testTag("waste_chip_${reason.name}"),
                        ) {
                          Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                          ) {
                            Text(
                              text = reason.label,
                              style = KitchenTextStyles.LabelMd,
                              color =
                                if (selected) ext.onDanger
                                else MaterialTheme.colorScheme.onSurface,
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CarryoverCard(
  item: CarryoverItem,
  onCarryoverClick: () -> Unit,
  onFlashClick: () -> Unit,
) {
  val ext = KitchenSyncTheme.colors
  val cardBg = if (item.isExpiredBlocked) ext.dangerContainer else MaterialTheme.colorScheme.surface
  val borderColor =
    if (item.isExpiredBlocked) ext.dangerAccent else MaterialTheme.colorScheme.outlineVariant
  val titleColor =
    if (item.isExpiredBlocked) ext.onDangerContainer else MaterialTheme.colorScheme.onSurface
  val subtitleColor =
    if (item.isExpiredBlocked) ext.onDangerContainer
    else MaterialTheme.colorScheme.onSurfaceVariant

  val carryoverBtnColor by
    animateColorAsState(
      targetValue =
        if (item.isCarriedOver) ext.optimal else MaterialTheme.colorScheme.primary,
      label = "carryover_btn_color",
    )

  KitchenCard(
    containerColor = cardBg,
    borderColor = borderColor,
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
          Text(
            text = item.title,
            style = KitchenTextStyles.TitleLg,
            color = titleColor,
          )
          Text(
            text = item.subtitle,
            style = KitchenTextStyles.BodySm,
            color = subtitleColor,
          )
        }
        Spacer(Modifier.width(8.dp))
        StatusPill(
          text = item.expiryBadge,
          containerColor = if (item.isExpiredBlocked) ext.danger else ext.optimalContainer,
          contentColor = if (item.isExpiredBlocked) ext.onDanger else ext.onOptimalContainer,
        )
      }

      if (item.isExpiredBlocked) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {},
            enabled = false,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, ext.dangerAccent),
            colors =
              ButtonDefaults.outlinedButtonColors(
                disabledContainerColor = ext.surfaceContainer,
                disabledContentColor = ext.onDangerContainer,
              ),
          ) {
            Text(text = "Blocked (Expired)", style = KitchenTextStyles.LabelMd)
          }
          OutlinedButton(
            onClick = {},
            enabled = false,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors =
              ButtonDefaults.outlinedButtonColors(
                disabledContainerColor = ext.surfaceContainer,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
              ),
          ) {
            Text(text = "Flash Disabled", style = KitchenTextStyles.LabelMd)
          }
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onCarryoverClick,
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("carryover_btn_${item.id}"),
            shape = RoundedCornerShape(8.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = carryoverBtnColor,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
          ) {
            Text(
              text = if (item.isCarriedOver) "Carried Over ✓" else "Carryover to Slot",
              style = KitchenTextStyles.LabelMd,
              maxLines = 1,
            )
          }

          OutlinedButton(
            onClick = onFlashClick,
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("flash_combo_btn_${item.id}"),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
          ) {
            Text(
              text = if (item.isFlashSent) "Flash Sent ✓" else "Push Flash Combo",
              style = KitchenTextStyles.LabelMd,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AuditStepperRow(
  item: AuditCountItem,
  onStep: (Double) -> Unit,
) {
  val ext = KitchenSyncTheme.colors
  val varianceText = String.format(Locale.US, "%+.1f%%", item.variancePercent)
  val isWithinPar = kotlin.math.abs(item.variancePercent) <= 2.0
  val varDescription =
    if (isWithinPar && item.isWithinParNote) "Var: $varianceText (Within Par)"
    else "Var: $varianceText"
  val varColor = if (isWithinPar) ext.optimal else ext.danger

  Surface(
    shape = RoundedCornerShape(8.dp),
    color = ext.surfaceContainerLow,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = item.name,
          style = KitchenTextStyles.TitleMd,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = varDescription,
          style = KitchenTextStyles.BodySm,
          color = varColor,
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          onClick = { onStep(-0.5) },
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.size(48.dp).testTag("audit_minus_${item.id}"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = "−",
              style = KitchenTextStyles.TitleLg,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Text(
          text = String.format(Locale.US, "%.1f", item.physicalQty),
          style = KitchenTextStyles.MonoMd,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          modifier = Modifier.width(44.dp),
        )

        Surface(
          onClick = { onStep(0.5) },
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(48.dp).testTag("audit_plus_${item.id}"),
        ) {
          Box(contentAlignment = Alignment.Center) {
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
