package com.example.ui.screens

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.TextButton
import com.example.ui.components.MareSummary
import com.example.ui.components.WealthForecast
import com.example.ui.components.brl
import com.example.ui.Brasil
import com.example.ui.theme.Manrope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.TransactionEntity
import com.example.ui.AppTab
import com.example.ui.FinanceUiState
import com.example.ui.components.FeaturedBalanceBento
import com.example.ui.components.MonthSummarySection
import com.example.ui.components.PredictiveTrajectoryHero

@Composable
fun DashboardScreen(
  uiState: FinanceUiState,
  onNavigateTab: (AppTab) -> Unit,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onTransactionClick: (TransactionEntity) -> Unit,
  modifier: Modifier = Modifier
) {
  var hidden by rememberSaveable { mutableStateOf(false) }
  var details by rememberSaveable { mutableStateOf(false) }
  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surface)
      .testTag("dashboard_screen"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevMonth) { Icon(Icons.Outlined.ChevronLeft, "Mês anterior") }
        Text(uiState.selectedMonthDisplayName, style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = onNextMonth) { Icon(Icons.Outlined.ChevronRight, "Próximo mês") }
      }
      MareSummary(uiState, hidden) { hidden = !hidden }
    }
    if (hidden) return@LazyColumn
    item {
      Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Próximos lançamentos", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { onNavigateTab(AppTab.MOVIMENTACOES) }) { Text("Ver todos ›") }
          }
          if (uiState.upcomingTransactions.isEmpty()) {
            Text("Nenhum lançamento previsto. Toque em + para adicionar.", style = MaterialTheme.typography.bodyMedium)
          }
          uiState.upcomingTransactions.take(3).forEach { entry ->
            val positive = entry.type == "ENTRADA" || entry.type == "RESGATAR"
            Row(Modifier.fillMaxWidth().clickable { onTransactionClick(entry) },
              verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(entry.dayOfMonth.toString(), fontFamily = Manrope)
                  Text(uiState.selectedMonthDisplayName.take(3).uppercase(Brasil), style = MaterialTheme.typography.labelSmall)
                }
              }
              Column(Modifier.weight(1f)) {
                Text(entry.title, maxLines = 2)
                Text(entry.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Text((if (positive) "+ " else "− ") + entry.amount.brl(), fontFamily = Manrope)
            }
          }
        }
      }
    }
    item { WealthForecast(uiState) { onNavigateTab(AppTab.PLANEJAMENTO) } }
    item {
      TextButton(onClick = { details = !details }, modifier = Modifier.fillMaxWidth()) {
        Text(if (details) "Recolher detalhes" else "Detalhes da projeção e do mês")
      }
    }
    if (details) {
      // 2. HERO: Projeção 12 Meses & Acumulado Futuro Card
      item {
        PredictiveTrajectoryHero(
          metrics = uiState.horizonMetrics,
          horizonMonths = uiState.activeHorizonMonths,
          onNavigatePlanning = { onNavigateTab(AppTab.PLANEJAMENTO) }
        )
      }

      // 3. Featured Balance Bento (Saldo Disponível & Saldo Guardado)
      item {
        FeaturedBalanceBento(
          savedReserve = uiState.savedReserveBalance,
          onViewReserve = { onNavigateTab(AppTab.PLANEJAMENTO) }
        )
      }

      // 4. Transparent Disclaimer Notice
      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Valores calculados estritamente por lançamentos locais, sem conciliação bancária.",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      // 5. Resumo do Mês (Distribuição e Bento Cards)
      item {
        MonthSummarySection(
          monthName = uiState.selectedMonthDisplayName,
          inflow = uiState.monthInflow,
          costs = uiState.monthCosts,
          surplus = uiState.monthSurplus,
          reserveAllocated = uiState.monthReserveAllocated,
          distribution = uiState.incomeDistribution
        )
      }

    }
  }
}
