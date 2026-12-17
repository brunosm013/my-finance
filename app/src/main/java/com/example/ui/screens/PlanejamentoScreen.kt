package com.example.ui.screens

import com.example.ui.components.brl
import com.example.ui.components.WealthForecast
import com.example.ui.Brasil
import com.example.ui.theme.Manrope
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FinanceUiState
import com.example.ui.MonthProjection
import com.example.ui.theme.SecondaryFixed
import java.util.Calendar

@Composable
fun PlanejamentoScreen(
  uiState: FinanceUiState,
  onSetHorizon: (Int) -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier
) {
  val currentCal = remember { Calendar.getInstance() }
  val yr1 = currentCal.get(Calendar.YEAR) % 100
  val yr2 = (currentCal.get(Calendar.YEAR) + 1) % 100
  val horizons = listOf(
    6 to "6 Meses",
    12 to "12 Meses ($yr1/$yr2)",
    24 to "24 Meses",
    60 to "60 Meses (5 anos)"
  )

  // Track expanded state of month cards. Expand current/selected month by default
  var expandedMonthKey by remember(uiState.planningProjections) {
    mutableStateOf<String?>(uiState.planningProjections.firstOrNull()?.monthKey)
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surface)
      .testTag("planejamento_screen"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item { WealthForecast(uiState) }

    // 2. Horizon Selector & Navigation Pill
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Horizonte de Análise", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text("${uiState.activeHorizonMonths} Meses Ativos", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(horizons) { (count, label) ->
            val isSelected = uiState.activeHorizonMonths == count
            Surface(
              modifier = Modifier
                .clip(RoundedCornerShape(9999.dp))
                .clickable { onSetHorizon(count) },
              shape = RoundedCornerShape(9999.dp),
              color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
              )
            }
          }

          item {
            Surface(
              modifier = Modifier
                .clip(RoundedCornerShape(9999.dp))
                .clickable(onClick = onOpenSettings),
              shape = RoundedCornerShape(9999.dp),
              color = MaterialTheme.colorScheme.surfaceContainer
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text("Personalizado", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Outlined.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
              }
            }
          }
        }
      }
    }

    // 3. Month Timeline Navigator
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {

          val timelineRange = remember(uiState.planningProjections, uiState.activeHorizonMonths) {
            val start = uiState.planningProjections.firstOrNull()
            val end = uiState.planningProjections.getOrNull(uiState.activeHorizonMonths - 1) ?: uiState.planningProjections.lastOrNull()
            if (start != null && end != null) {
              "${start.monthDisplayName} — ${end.monthDisplayName}"
            } else {
              uiState.selectedMonthDisplayName
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(timelineRange, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
          }

        }
      }
    }

    // 4. Projection Cards List
    items(uiState.planningProjections.take(uiState.activeHorizonMonths), key = { it.monthKey }) { proj ->
      val isExpanded = expandedMonthKey == proj.monthKey
      MonthProjectionCard(
        projection = proj,
        isExpanded = isExpanded,
        onToggle = {
          expandedMonthKey = if (isExpanded) null else proj.monthKey
        }
      )
    }

    // 5. Total Summary Card (Horizon Overview)
    item {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier
          .fillMaxWidth()
          .shadow(8.dp, ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.AutoMirrored.Outlined.TrendingUp, contentDescription = null, tint = SecondaryFixed, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Total Acumulado Estimado", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f))
            }
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(9999.dp))
                .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
              Text("${uiState.activeHorizonMonths} Meses", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(verticalAlignment = Alignment.Bottom) {
            Text(
              text = String.format(Brasil, "R$ %,.2f", uiState.horizonMetrics.totalEstimatedAccumulated),
              fontFamily = Manrope,
              style = MaterialTheme.typography.displayLarge.copy(fontFamily = Manrope, fontSize = 38.sp),
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "+${uiState.horizonMetrics.percentGrowth}%",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onPrimaryContainer
            )
          }

          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Projeção consolidada de economia líquida e fortalecimento de reservas para o ciclo atual.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
          )

          Spacer(modifier = Modifier.height(16.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f))
                .padding(12.dp)
            ) {
              Column {
                Text("Previsão Reserva Final", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = String.format(Brasil, "R$ %,.2f", uiState.horizonMetrics.finalReserveProjected),
                  fontFamily = Manrope,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer
                )
              }
            }

            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f))
                .padding(12.dp)
            ) {
              Column {
                Text("Média de Sobra Mensal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = uiState.horizonMetrics.averageMonthlySurplus.brl(),
                  fontFamily = Manrope,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MonthProjectionCard(
  projection: MonthProjection,
  isExpanded: Boolean,
  onToggle: () -> Unit
) {
  val isDeficit = projection.monthSurplus < 0

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    modifier = Modifier
      .fillMaxWidth()
      .shadow(2.dp, RoundedCornerShape(20.dp))
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Clickable Header
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clickable(onClick = onToggle)
          .padding(16.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (isDeficit) MaterialTheme.colorScheme.error else if (projection.isCurrentMonth) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = projection.monthDisplayName,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
            if (projection.badgeText != null && !isDeficit) {
              Spacer(modifier = Modifier.width(8.dp))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(9999.dp))
                  .background(if (projection.isCurrentMonth) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer)
                  .padding(horizontal = 8.dp, vertical = 2.dp)
              ) {
                Text(
                  text = projection.badgeText,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = if (projection.isCurrentMonth) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.primary
                )
              }
            }
          }

          Icon(
            imageVector = Icons.Outlined.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.rotate(if (isExpanded) 180f else 0f)
          )
        }

        if (!isExpanded) {
          Text("Sobra: ${projection.monthSurplus.brl()}", fontFamily = Manrope,
            color = if (isDeficit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary)
        }
        if (isDeficit) {
          Text(
            if (projection.availableBalanceEnd >= 0) "Déficit absorvido pelo saldo" else "Saldo final negativo",
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
          )
        }
        if (isExpanded) {
          Spacer(Modifier.height(12.dp))
          val colors = MaterialTheme.colorScheme
          listOf(
            Triple("Entradas", projection.totalInflow, colors.secondary),
            Triple("Custos", projection.totalCosts, colors.error),
            Triple("Sobra", projection.monthSurplus, if (isDeficit) colors.error else colors.secondary),
            Triple("Saldo disponível", projection.availableBalanceEnd, colors.onSurface),
            Triple("Reserva total", projection.totalReserveEnd, colors.primary)
          ).forEach { (label, value, color) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
              Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
              Text(value.brl(), fontFamily = Manrope, color = color)
            }
          }
        }
      }

      // Expanded Daily Steps Drawer
      AnimatedVisibility(visible = isExpanded) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
          HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHigh)
          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Outlined.Timeline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Evolução do Saldo Diário", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            Text("${projection.dailySteps.size} lançamentos chave", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }

          Spacer(modifier = Modifier.height(10.dp))

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            projection.dailySteps.forEach { step ->
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                      modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (step.isPositive) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer),
                      contentAlignment = Alignment.Center
                    ) {
                      Text(
                        text = step.dayString,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (step.isPositive) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.error
                      )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(step.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                      Text(
                        text = String.format(Brasil, "%sR$ %,.2f", if (step.isPositive) "+" else "-", step.amount),
                        fontFamily = Manrope,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (step.isPositive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                      )
                    }
                  }

                  Column(horizontalAlignment = Alignment.End) {
                    Text("Saldo no dia", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                      text = String.format(Brasil, "R$ %,.2f", step.balanceAfter),
                      fontFamily = Manrope,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.SemiBold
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
