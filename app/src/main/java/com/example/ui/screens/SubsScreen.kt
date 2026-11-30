package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.SubscriberItem
import com.example.data.model.SubscriberStatusType
import com.example.ui.KitchenUiState
import com.example.ui.components.KitchenCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.KitchenSyncTheme
import com.example.ui.theme.KitchenTextStyles

@Composable
fun SubsScreen(
  uiState: KitchenUiState,
  onTogglePrepLock: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = KitchenSyncTheme.colors
  val query = uiState.subsSearchQuery.trim().lowercase()
  val filteredSubscribers =
    uiState.subscribers.filter { sub ->
      query.isEmpty() ||
        sub.name.lowercase().contains(query) ||
        sub.planAndSlot.lowercase().contains(query) ||
        sub.note.lowercase().contains(query) ||
        sub.statusLabel.lowercase().contains(query)
    }

  val lockBtnColor by
    animateColorAsState(
      targetValue =
        if (uiState.isPrepLocked) ext.optimal else MaterialTheme.colorScheme.primary,
      label = "lock_prep_btn_color",
    )

  Column(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    // Top App Bar
    Surface(
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Subscriptions & Cutoffs",
            style = KitchenTextStyles.HeadlineMd,
            color = MaterialTheme.colorScheme.onSurface,
          )
          StatusPill(
            text = "BOM Priority",
            containerColor = ext.optimalContainer,
            contentColor = ext.onOptimalContainer,
            leadingIcon = Icons.Filled.Lock,
          )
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
        // Cutoff Control Card
        item(key = "cutoff_control") {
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
                    text = "Slot Cutoff Schedule",
                    style = KitchenTextStyles.TitleLg,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "Lunch locks 9:00 AM • Dinner locks 4:00 PM",
                    style = KitchenTextStyles.BodySm,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = ext.warningContainer,
                ) {
                  Text(
                    text = uiState.cutoffTimerFormatted,
                    style = KitchenTextStyles.MonoMd,
                    color = ext.onWarningContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  )
                }
              }

              Button(
                onClick = onTogglePrepLock,
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("lock_prep_button"),
                shape = RoundedCornerShape(8.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = lockBtnColor,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                  ),
                contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp),
              ) {
                if (!uiState.isPrepLocked) {
                  Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(Modifier.width(8.dp))
                }
                Text(
                  text =
                    if (uiState.isPrepLocked) "Stock Reserved & Prep Locked ✓"
                    else "Lock Prep & Reserve Stock",
                  style = KitchenTextStyles.LabelLg,
                )
              }
            }
          }
        }

        // 3 Compact Summary Chips
        item(key = "summary_chips") {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
              Surface(shape = CircleShape, color = ext.optimalContainer) {
                Text(
                  text = "160 Active",
                  style = KitchenTextStyles.LabelMd,
                  color = ext.onOptimalContainer,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
              }
            }
            item {
              Surface(shape = CircleShape, color = ext.warningContainer) {
                Text(
                  text = "18 Paused (4.5kg freed)",
                  style = KitchenTextStyles.LabelMd,
                  color = ext.onWarningContainer,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
              }
            }
            item {
              Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                  text = "12 Swaps",
                  style = KitchenTextStyles.LabelMd,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
              }
            }
          }
        }

        // Plan Summary Cards (2-Column Grid)
        item(key = "plan_cards") {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            PlanSummaryCard(
              title = "Standard Veg Thali",
              count = "95",
              modifier = Modifier.weight(1f),
            )
            PlanSummaryCard(
              title = "High-Protein Bowl",
              count = "47",
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Search Field
        item(key = "sub_search") {
          OutlinedTextField(
            value = uiState.subsSearchQuery,
            onValueChange = onSearchQueryChange,
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search subscribers",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            },
            placeholder = {
              Text(
                text = "Search subscriber, plan, or note...",
                style = KitchenTextStyles.BodyMd,
                color = MaterialTheme.colorScheme.outline,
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
            modifier = Modifier.fillMaxWidth().testTag("subs_search_input"),
          )
        }

        // Subscriber Cards
        items(filteredSubscribers, key = { it.id }) { subscriber ->
          SubscriberCard(subscriber = subscriber)
        }
      }
    }
  }
}

@Composable
private fun PlanSummaryCard(
  title: String,
  count: String,
  modifier: Modifier = Modifier,
) {
  val ext = KitchenSyncTheme.colors
  KitchenCard(modifier = modifier) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Column {
        Text(
          text = title,
          style = KitchenTextStyles.TitleMd,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = count,
          style = KitchenTextStyles.MonoLg,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(top = 4.dp),
        )
      }
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = ext.optimalContainer,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Verified,
            contentDescription = null,
            tint = ext.onOptimalContainer,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "100% Stock Reserved",
            style = KitchenTextStyles.LabelSm,
            color = ext.onOptimalContainer,
          )
        }
      }
    }
  }
}

@Composable
private fun SubscriberCard(subscriber: SubscriberItem) {
  val ext = KitchenSyncTheme.colors
  val (pillBg, pillFg) =
    when (subscriber.statusType) {
      SubscriberStatusType.CONFIRMED -> ext.optimalContainer to ext.onOptimalContainer
      SubscriberStatusType.SWAPPED ->
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
      SubscriberStatusType.PAUSED -> ext.warningContainer to ext.onWarningContainer
    }

  KitchenCard {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = subscriber.name,
            style = KitchenTextStyles.TitleMd,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = subscriber.planAndSlot,
            style = KitchenTextStyles.BodySm,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          StatusPill(
            text = subscriber.statusLabel,
            containerColor = pillBg,
            contentColor = pillFg,
          )
          Icon(
            imageVector = if (subscriber.isCutoffLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
            contentDescription = if (subscriber.isCutoffLocked) "Cutoff Locked" else "Stock Freed",
            tint =
              if (subscriber.isCutoffLocked) ext.optimal
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(8.dp),
        color = ext.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = subscriber.note,
          style = KitchenTextStyles.BodySm,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }
    }
  }
}
