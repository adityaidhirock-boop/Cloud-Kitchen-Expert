package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.OrderChannel
import com.example.ui.theme.KitchenSyncTheme
import com.example.ui.theme.KitchenTextStyles

enum class KitchenDestination(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  COMMAND("command", "Command", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_command"),
  ORDERS("orders", "Orders", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_orders"),
  SUBS("subs", "Subs", Icons.Filled.EventRepeat, Icons.Outlined.EventRepeat, "nav_subs"),
  STOCK("stock", "Stock", Icons.Filled.Inventory2, Icons.Outlined.Inventory2, "nav_stock"),
  HANDOVER("handover", "Handover", Icons.Filled.SwapHoriz, Icons.Outlined.SwapHoriz, "nav_handover"),
}

@Composable
fun KitchenBottomBar(
  currentRoute: String?,
  onNavigate: (KitchenDestination) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    NavigationBar(
      containerColor = MaterialTheme.colorScheme.surface,
      tonalElevation = 0.dp,
      windowInsets = WindowInsets.navigationBars,
    ) {
      KitchenDestination.entries.forEach { dest ->
        val selected = currentRoute == dest.route
        NavigationBarItem(
          selected = selected,
          onClick = { onNavigate(dest) },
          modifier = Modifier.testTag(dest.testTag),
          icon = {
            Icon(
              imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
              contentDescription = dest.label,
              modifier = Modifier.size(22.dp),
            )
          },
          label = {
            Text(
              text = dest.label,
              style = KitchenTextStyles.LabelSm,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          colors =
            NavigationBarItemDefaults.colors(
              selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
              selectedTextColor = MaterialTheme.colorScheme.primary,
              indicatorColor = MaterialTheme.colorScheme.primaryContainer,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
      }
    }
  }
}

@Composable
fun KitchenNavRail(
  currentRoute: String?,
  onNavigate: (KitchenDestination) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    modifier = modifier,
  ) {
    Row {
      NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        header = { Spacer(Modifier.height(12.dp)) },
      ) {
        KitchenDestination.entries.forEach { dest ->
          val selected = currentRoute == dest.route
          NavigationRailItem(
            selected = selected,
            onClick = { onNavigate(dest) },
            modifier = Modifier.testTag(dest.testTag),
            icon = {
              Icon(
                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                contentDescription = dest.label,
              )
            },
            label = {
              Text(
                text = dest.label,
                style = KitchenTextStyles.LabelSm,
                maxLines = 1,
              )
            },
            colors =
              NavigationRailItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
              ),
          )
        }
      }
      Box(
        modifier =
          Modifier.width(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
      )
    }
  }
}

@Composable
fun OfflineOrderFab(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  ExtendedFloatingActionButton(
    onClick = onClick,
    modifier = modifier.minimumInteractiveComponentSize().testTag("offline_order_fab"),
    shape = RoundedCornerShape(16.dp),
    containerColor = MaterialTheme.colorScheme.primary,
    contentColor = MaterialTheme.colorScheme.onPrimary,
    icon = {
      Icon(
        imageVector = Icons.Filled.Add,
        contentDescription = "New Offline Order",
        modifier = Modifier.size(20.dp),
      )
    },
    text = {
      Text(
        text = "Offline Order",
        style = KitchenTextStyles.LabelLg,
      )
    },
  )
}

@Composable
fun StatusPill(
  text: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
) {
  Surface(
    color = containerColor,
    contentColor = contentColor,
    shape = CircleShape,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          modifier = Modifier.size(14.dp),
        )
      }
      Text(
        text = text,
        style = KitchenTextStyles.LabelSm,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun ChannelBadge(channel: OrderChannel, modifier: Modifier = Modifier) {
  val ext = KitchenSyncTheme.colors
  val (bg, fg) =
    when (channel) {
      OrderChannel.ZOMATO -> ext.zomato to ext.onZomato
      OrderChannel.SWIGGY -> ext.swiggy to ext.onSwiggy
      OrderChannel.SUBS -> ext.optimal to ext.onOptimal
      OrderChannel.WHATSAPP_POS ->
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }
  Surface(
    color = bg,
    contentColor = fg,
    shape = RoundedCornerShape(8.dp),
    modifier = modifier,
  ) {
    Text(
      text = channel.label,
      style = KitchenTextStyles.LabelSm,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      maxLines = 1,
    )
  }
}

@Composable
fun KitchenAuto86Switch(
  checked: Boolean,
  onCheckedChange: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = KitchenSyncTheme.colors
  val trackColor by
    animateColorAsState(
      targetValue = if (checked) ext.danger else ext.surfaceContainerHigh,
      label = "switch_track",
    )
  val thumbOffset by
    animateDpAsState(
      targetValue = if (checked) 22.dp else 2.dp,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "switch_thumb",
    )
  val borderColor = if (checked) Color.Transparent else MaterialTheme.colorScheme.outline
  val thumbColor = if (checked) ext.onDanger else MaterialTheme.colorScheme.secondary

  Box(
    modifier =
      modifier
        .size(width = 48.dp, height = 28.dp)
        .clip(CircleShape)
        .background(trackColor)
        .then(
          if (!checked) Modifier.border(1.dp, borderColor, CircleShape) else Modifier
        )
        .clickable(
          role = Role.Switch,
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onCheckedChange,
        ),
    contentAlignment = Alignment.CenterStart,
  ) {
    Box(
      modifier =
        Modifier.offset(x = thumbOffset)
          .size(22.dp)
          .clip(CircleShape)
          .background(thumbColor)
    )
  }
}

@Composable
fun KitchenCard(
  modifier: Modifier = Modifier,
  borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  onClick: (() -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    shape = RoundedCornerShape(12.dp),
    color = containerColor,
    border = BorderStroke(1.dp, borderColor),
    shadowElevation = 1.dp,
  ) {
    content()
  }
}
