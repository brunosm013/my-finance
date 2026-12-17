package com.example.ui.screens

import androidx.compose.runtime.*
import com.example.ui.components.MareSummary
import com.example.ui.components.brl
import com.example.ui.Brasil
import com.example.ui.theme.Manrope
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TransactionEntity
import com.example.ui.FinanceUiState
import com.example.ui.components.TransactionItemCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun MovimentacoesScreen(
  uiState: FinanceUiState,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onTypeFilterChange: (String) -> Unit,
  onSearchChange: (String) -> Unit,
  onTransactionClick: (TransactionEntity) -> Unit,
  modifier: Modifier = Modifier
) {
  var showDistribution by remember { mutableStateOf(false) }
  val filters = listOf(
    "Todos", "Entradas", "Despesas", "Cartão de Crédito", "Guardar", "Resgatar",
    "Alimentação", "Moradia", "Trabalho"
  )

  // Group transactions by dynamic date string
  val groupedTransactions = remember(uiState.filteredTransactions, uiState.selectedMonthKey) {
    val now = Calendar.getInstance()
    val curYear = now.get(Calendar.YEAR)
    val curMonth = now.get(Calendar.MONTH) // 0-based
    val curDay = now.get(Calendar.DAY_OF_MONTH)
    val curMonthKey = String.format(Locale.US, "%04d-%02d", curYear, curMonth + 1)

    uiState.filteredTransactions
      .sortedWith(compareByDescending<TransactionEntity> { it.dayOfMonth }.thenByDescending { it.timestamp })
      .groupBy { item ->
        val cal = Calendar.getInstance().apply {
          val parts = item.monthYear.split("-")
          val year = parts.getOrNull(0)?.toIntOrNull() ?: curYear
          val month = (parts.getOrNull(1)?.toIntOrNull() ?: (curMonth + 1)) - 1
          set(Calendar.YEAR, year)
          set(Calendar.MONTH, month)
          set(Calendar.DAY_OF_MONTH, item.dayOfMonth)
        }
        val isCurMonth = item.monthYear == curMonthKey
        val isToday = isCurMonth && item.dayOfMonth == curDay
        val isYesterday = isCurMonth && item.dayOfMonth == curDay - 1

        val monthShort = SimpleDateFormat("MMM", Brasil).format(cal.time).replace(".", "").replaceFirstChar { it.uppercase() }
        val dayOfWeek = SimpleDateFormat("EEEE", Brasil).format(cal.time).replaceFirstChar { it.uppercase() }

        when {
          isToday -> "Hoje — ${item.dayOfMonth} $monthShort"
          isYesterday -> "Ontem — ${item.dayOfMonth} $monthShort"
          else -> "${item.dayOfMonth} $monthShort — $dayOfWeek"
        }
      }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surface)
      .testTag("movimentacoes_screen"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // 1. Month Selector
    item {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .shadow(2.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(onClick = onPrevMonth, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Outlined.ChevronLeft, contentDescription = "Mês anterior", tint = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = uiState.selectedMonthDisplayName,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
          IconButton(onClick = onNextMonth, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Outlined.ChevronRight, contentDescription = "Próximo mês", tint = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }

    item {
      MareSummary(uiState)
      androidx.compose.material3.TextButton(onClick = { showDistribution = !showDistribution }) {
        Text("Acumulado: ${uiState.accumulatedThroughSelectedMonth.brl()}  ·  Distribuição")
      }
    }
    if (showDistribution) {
    // 3. Monthly income distribution
    item {
      val distribution = uiState.incomeDistribution
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text("Distribuição da renda no mês", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(10.dp)
              .clip(RoundedCornerShape(9999.dp))
              .background(MaterialTheme.colorScheme.surfaceContainer)
          ) {
            val cost = distribution.costPercent.coerceAtLeast(0.01f)
            val reserve = distribution.reservePercent.coerceAtLeast(0.01f)
            val surplus = distribution.surplusPercent.coerceAtLeast(0.01f)
            Box(Modifier.weight(cost).fillMaxHeight().background(MaterialTheme.colorScheme.error))
            Box(Modifier.weight(reserve).fillMaxHeight().background(MaterialTheme.colorScheme.tertiary))
            Box(Modifier.weight(surplus).fillMaxHeight().background(MaterialTheme.colorScheme.secondary))
          }
          Spacer(modifier = Modifier.height(8.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Custos ${String.format(Locale.US, "%.0f%%", distribution.costPercent)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
            Text("Economia ${String.format(Locale.US, "%.0f%%", distribution.reservePercent)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
            Text("Sobra ${String.format(Locale.US, "%.0f%%", distribution.surplusPercent)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
          }
        }
      }
    }

    }
    // 3. Search Bar
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Outlined.Search, contentDescription = "Buscar", tint = MaterialTheme.colorScheme.onSurfaceVariant)
          Spacer(modifier = Modifier.width(8.dp))
          OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Buscar por descrição, tag ou valor...", style = MaterialTheme.typography.bodyMedium) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = Color.Transparent,
              unfocusedContainerColor = Color.Transparent,
              focusedBorderColor = Color.Transparent,
              unfocusedBorderColor = Color.Transparent
            ),
            modifier = Modifier.weight(1f)
          )
          Icon(Icons.Outlined.Tune, contentDescription = "Filtro", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
      }
    }

    // 4. Filter Chips Horizontal Carousel
    item {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        items(filters) { f ->
          val isSelected = uiState.activeTypeFilter == f
          Surface(
            modifier = Modifier
              .clip(RoundedCornerShape(9999.dp))
              .clickable { onTypeFilterChange(f) },
            shape = RoundedCornerShape(9999.dp),
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
            shadowElevation = if (isSelected) 2.dp else 1.dp
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              if (f == "Entradas") {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondary))
                Spacer(modifier = Modifier.width(6.dp))
              } else if (f == "Despesas") {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.error))
                Spacer(modifier = Modifier.width(6.dp))
              } else if (f == "Cartão de Crédito") {
                Icon(Icons.Outlined.CreditCard, contentDescription = null, tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
              } else if (f == "Guardar") {
                Icon(Icons.Outlined.Savings, contentDescription = null, tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
              }

              Text(
                text = f,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
              )

              if (f == "Todos") {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(9999.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                  Text(
                    text = "${uiState.monthTransactions.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }
            }
          }
        }
      }
    }

    // 5. Grouped Transactions by Day
    if (groupedTransactions.isEmpty()) {
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.FilterList, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(44.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text("Nenhum lançamento encontrado", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Tente ajustar os filtros ou a busca.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    } else {
      groupedTransactions.forEach { (dayHeader, items) ->
        val dayTotal = items.sumOf {
          if (it.type == "ENTRADA" || it.type == "RESGATAR") it.amount else -it.amount
        }
        val isDayPositive = dayTotal >= 0

        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 6.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = dayHeader,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )

            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(9999.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
              Text(
                text = String.format(Brasil, "%sR$ %,.2f", if (isDayPositive) "+" else "", dayTotal),
                fontFamily = Manrope,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isDayPositive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
              )
            }
          }
        }

        items(items, key = { it.id }) { item ->
          TransactionItemCard(
            transaction = item,
            onClick = { onTransactionClick(item) }
          )
        }
      }
    }
  }
}
