package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.KitchenDatabase
import com.example.data.repository.KitchenRepository
import com.example.ui.KitchenViewModel
import com.example.ui.components.KitchenBottomBar
import com.example.ui.components.KitchenDestination
import com.example.ui.components.KitchenNavRail
import com.example.ui.components.OfflineOrderFab
import com.example.ui.screens.CommandScreen
import com.example.ui.screens.HandoverScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.StockScreen
import com.example.ui.screens.SubsScreen
import com.example.ui.theme.KitchenSyncTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = KitchenDatabase.getInstance(applicationContext)
    val repository = KitchenRepository(database.kitchenDao())

    setContent {
      KitchenSyncTheme {
        val viewModel: KitchenViewModel =
          viewModel(factory = KitchenViewModel.Factory(repository))
        KitchenSyncApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun KitchenSyncApp(viewModel: KitchenViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.snackbarMessage) {
    val msg = uiState.snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  val navigateToTab: (KitchenDestination) -> Unit = { dest ->
    navController.navigate(dest.route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  val showOfflineFab =
    currentRoute == KitchenDestination.COMMAND.route ||
      currentRoute == KitchenDestination.ORDERS.route

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavRail) {
        KitchenNavRail(
          currentRoute = currentRoute,
          onNavigate = navigateToTab,
        )
      }

      Scaffold(
        modifier = Modifier.weight(1f).fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
          if (!useNavRail) {
            KitchenBottomBar(
              currentRoute = currentRoute,
              onNavigate = navigateToTab,
            )
          }
        },
        floatingActionButton = {
          if (showOfflineFab) {
            OfflineOrderFab(
              onClick = {
                if (currentRoute != KitchenDestination.ORDERS.route) {
                  navigateToTab(KitchenDestination.ORDERS)
                }
                viewModel.openPosSheet()
              }
            )
          }
        },
      ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          NavHost(
            navController = navController,
            startDestination = KitchenDestination.COMMAND.route,
          ) {
            composable(KitchenDestination.COMMAND.route) {
              CommandScreen(
                uiState = uiState,
                onCycleSlot = viewModel::cycleMealSlot,
                onOpenRepurposeSheet = viewModel::openRepurposeSheet,
                onCloseRepurposeSheet = viewModel::closeRepurposeSheet,
                onNavigateToHandover = { navigateToTab(KitchenDestination.HANDOVER) },
                onToggleBatchCook = viewModel::toggleBatchCooking,
                onToggleAuto86 = viewModel::toggleAuto86,
              )
            }
            composable(KitchenDestination.ORDERS.route) {
              OrdersScreen(
                uiState = uiState,
                onSelectChannelFilter = viewModel::selectChannelFilter,
                onSelectStatusTab = viewModel::selectOrderStatusTab,
                onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                onClosePosSheet = viewModel::closePosSheet,
                onStepPosDish = viewModel::stepPosDish,
                onUpdatePosNote = viewModel::updatePosNote,
                onFireOfflineOrder = viewModel::fireOfflineOrder,
              )
            }
            composable(KitchenDestination.SUBS.route) {
              SubsScreen(
                uiState = uiState,
                onTogglePrepLock = viewModel::togglePrepLocked,
                onSearchQueryChange = viewModel::updateSubsSearch,
              )
            }
            composable(KitchenDestination.STOCK.route) {
              StockScreen(
                uiState = uiState,
                onSelectTab = viewModel::selectStockTab,
                onSearchQueryChange = viewModel::updateStockSearch,
                onOpenBomSheet = viewModel::openBomSheet,
                onCloseBomSheet = viewModel::closeBomSheet,
                onUpdateYieldLoss = viewModel::updateBomYieldLoss,
                onToggleAuto86 = viewModel::toggleAuto86,
              )
            }
            composable(KitchenDestination.HANDOVER.route) {
              HandoverScreen(
                uiState = uiState,
                onCycleTargetSlot = viewModel::cycleHandoverTargetSlot,
                onToggleCarryover = viewModel::toggleCarryover,
                onToggleFlashCombo = viewModel::toggleFlashCombo,
                onStepAuditCount = viewModel::stepAuditCount,
                onSelectWasteReason = viewModel::selectWasteReason,
              )
            }
          }
        }
      }
    }
  }
}
