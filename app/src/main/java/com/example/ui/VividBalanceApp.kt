package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.R
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.EditTransactionModalDialog
import com.example.ui.components.NewTransactionBottomSheet
import com.example.ui.components.TopAppHeader
import com.example.ui.screens.ConfiguracoesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MovimentacoesScreen
import com.example.ui.screens.PlanejamentoScreen
import android.app.Activity
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.ui.theme.MyFinanceTheme

@Composable
fun VividBalanceApp(
  viewModel: FinanceViewModel = viewModel()
) {
  val uiState by viewModel.uiState.collectAsState()

  // Apply dynamic theme (Light / Dark)
  MyFinanceTheme(darkTheme = uiState.isDarkMode) {
    val view = LocalView.current
    val window = (view.context as? Activity)?.window
    if (window != null) {
      SideEffect {
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = !uiState.isDarkMode
          isAppearanceLightNavigationBars = !uiState.isDarkMode
        }
      }
    }
    // Back navigation logic
    if (uiState.currentTab != AppTab.INICIO) {
      BackHandler {
        viewModel.selectTab(AppTab.INICIO)
      }
    }

    Scaffold(
      modifier = Modifier
        .fillMaxSize()
        .testTag("my_finance_root"),
      containerColor = MaterialTheme.colorScheme.surface,
      topBar = {
        if (uiState.currentTab != AppTab.CONFIGURACOES) {
          TopAppHeader(
            title = when (uiState.currentTab) {
              AppTab.MOVIMENTACOES -> "Extrato"
              AppTab.PLANEJAMENTO -> "Plano"
              else -> "My Finance"
            },
            isDarkMode = uiState.isDarkMode,
            onToggleTheme = { viewModel.toggleTheme() },
            onOpenSettings = { viewModel.selectTab(AppTab.CONFIGURACOES) }
          )
        }
      },
      bottomBar = {
        NavigationBar(
          containerColor = MaterialTheme.colorScheme.surface,
          modifier = Modifier.testTag("bottom_nav_bar")
        ) {
          val tabs = listOf(
            Triple(AppTab.INICIO, "Início", R.drawable.mare_inicio),
            Triple(AppTab.MOVIMENTACOES, "Extrato", R.drawable.mare_mov),
            Triple(AppTab.PLANEJAMENTO, "Plano", R.drawable.mare_plano),
            Triple(AppTab.CONFIGURACOES, "Ajustes", R.drawable.mare_config)
          )
          tabs.forEach { (tab, label, icon) ->
            if (tab == AppTab.PLANEJAMENTO) {
              FloatingActionButton(
                onClick = { viewModel.openNewTransactionModal() },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp),
                modifier = Modifier.size(52.dp).testTag("fab_novo_lancamento")
              ) {
                Icon(painterResource(R.drawable.mare_novo), "Novo Lançamento")
              }
            }
            NavigationBarItem(
              selected = uiState.currentTab == tab,
              onClick = { viewModel.selectTab(tab) },
              icon = { Icon(painterResource(icon), null) },
              label = { Text(label, style = MaterialTheme.typography.labelSmall) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = Color.Transparent
              ),
              modifier = Modifier.testTag("nav_item_${tab.name.lowercase()}")
            )
          }
        }
      }
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {
        when (uiState.currentTab) {
          AppTab.INICIO -> DashboardScreen(
            uiState = uiState,
            onNavigateTab = { viewModel.selectTab(it) },
            onPrevMonth = { viewModel.prevMonth() },
            onNextMonth = { viewModel.nextMonth() },
            onTransactionClick = { viewModel.openEditModal(it) }
          )

          AppTab.MOVIMENTACOES -> MovimentacoesScreen(
            uiState = uiState,
            onPrevMonth = { viewModel.prevMonth() },
            onNextMonth = { viewModel.nextMonth() },
            onTypeFilterChange = { viewModel.setTypeFilter(it) },
            onSearchChange = { viewModel.setSearchQuery(it) },
            onTransactionClick = { viewModel.openEditModal(it) }
          )

          AppTab.PLANEJAMENTO -> PlanejamentoScreen(
            uiState = uiState,
            onSetHorizon = { viewModel.setHorizon(it) },
            onOpenSettings = { viewModel.selectTab(AppTab.CONFIGURACOES) }
          )

          AppTab.CONFIGURACOES -> ConfiguracoesScreen(
            settings = uiState.settings,
            tags = uiState.tags,
            onBack = { viewModel.selectTab(AppTab.INICIO) },
            onSaveSettings = { avail, res, horizon, theme ->
              viewModel.saveSettings(avail, res, horizon, theme)
            },
            onAddTag = { name, color -> viewModel.addTag(name, color) },
            onRemoveTag = { tag -> viewModel.removeTag(tag) }
          )
        }
      }
    }

    // Modal Sheet: Novo Lançamento
    if (uiState.showNewTransactionModal) {
      NewTransactionBottomSheet(
        currentBalance = uiState.availableBalance,
        availableTags = uiState.tags,
        effectiveDate = System.currentTimeMillis(),
        onDismiss = { viewModel.closeNewTransactionModal() },
        onSave = { title, amount, type, category, account, recurrence, installments, note, effectiveDate, tags ->
          viewModel.saveTransaction(title, amount, type, category, account, recurrence, installments, note, effectiveDate, tags)
        }
      )
    }

    // Modal Sheet: Editar Lançamento & Gestão de Recorrência
    uiState.editingTransaction?.let { tx ->
      EditTransactionModalDialog(
        transaction = tx,
        availableTags = uiState.tags,
        onDismiss = { viewModel.closeEditModal() },
        onApplySingle = { viewModel.updateTransactionSingle(it) },
        onApplySeries = { viewModel.updateTransactionSeries(it) },
        onDeleteSingle = { viewModel.deleteTransactionSingle(tx) },
        onDeleteSeries = { viewModel.deleteTransactionSeries(tx) }
      )
    }
  }
}
