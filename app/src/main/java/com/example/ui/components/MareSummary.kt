package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.Brasil
import com.example.ui.FinanceUiState
import com.example.ui.theme.Manrope

internal fun Double.brl() = String.format(Brasil, "R$ %,.2f", this)

@Composable
fun MareSummary(state: FinanceUiState, hidden: Boolean = false, toggle: (() -> Unit)? = null) {
  val colors = MaterialTheme.colorScheme
  fun show(value: Double) = if (hidden) "•••••" else value.brl()
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
      Text("Sobra prevista no mês", Modifier.weight(1f), color = colors.onSurfaceVariant)
      if (toggle != null) {
        IconButton(onClick = toggle) {
          Icon(painterResource(R.drawable.mare_eye), if (hidden) "Mostrar valores" else "Ocultar valores")
        }
      } else {
        Text(show(state.monthSurplus), fontFamily = Manrope,
          color = if (state.monthSurplus < 0) colors.error else colors.onSurface)
      }
    }
    if (toggle != null) {
      val surplusColor = when {
        hidden -> colors.onSurface
        state.monthSurplus >= 0.005 -> colors.secondary
        state.monthSurplus <= -0.005 -> colors.error
        else -> colors.onSurface
      }
      Text(show(state.monthSurplus), fontFamily = Manrope,
        fontSize = if (show(state.monthSurplus).length > 13) 26.sp else 36.sp,
        lineHeight = 42.sp, color = surplusColor)
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Column(Modifier.weight(1f)) {
        Text("Entradas", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        Text(show(state.monthInflow), fontFamily = Manrope, color = colors.secondary)
      }
      Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
        Text("Saídas", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        Text(show(state.monthCosts), fontFamily = Manrope, color = colors.error)
      }
    }
    val d = state.incomeDistribution
    Row(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp)).background(colors.surfaceContainer)) {
      if (!hidden) {
        listOf(d.costPercent to colors.error, d.reservePercent to colors.tertiary,
          d.surplusPercent to colors.secondary).forEach { (percent, color) ->
          if (percent > 0) Spacer(Modifier.weight(percent).fillMaxHeight().background(color))
        }
      }
    }
  }
}

@Composable
fun WealthForecast(state: FinanceUiState, onPlan: (() -> Unit)? = null) {
  val series = state.planningProjections
  val line = MaterialTheme.colorScheme.primary
  Column {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text("Patrimônio projetado", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
      if (onPlan != null) {
        TextButton(onClick = onPlan) { Text("${state.activeHorizonMonths} meses  ›") }
      }
    }
    Text(state.horizonMetrics.projectedWealthAtEnd.brl(), fontFamily = Manrope,
      style = MaterialTheme.typography.headlineMedium)
    val available = series.lastOrNull()?.availableBalanceEnd ?: state.settings.initialAvailableBalance
    ProjectionLine("Disponível ao final", available)
    ProjectionLine("Reserva ao final", state.horizonMetrics.finalReserveProjected)
    if (onPlan == null || series.size < 2) return@Column
    val values = series.map { it.availableBalanceEnd + it.totalReserveEnd }
    val low = values.min()
    val high = values.max()
    Canvas(Modifier.fillMaxWidth().height(94.dp).padding(6.dp)) {
      val points = values.mapIndexed { index, value ->
        val fraction = if (high == low) 0.5f else ((value - low) / (high - low)).toFloat()
        Offset(size.width * index / values.lastIndex, size.height * (0.9f - fraction * 0.8f))
      }
      val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        points.drop(1).forEach { lineTo(it.x, it.y) }
      }
      drawPath(path, line, style = Stroke(2.dp.toPx()))
      path.lineTo(size.width, size.height)
      path.lineTo(0f, size.height)
      path.close()
      drawPath(path, Brush.verticalGradient(listOf(line.copy(alpha = 0.25f), Color.Transparent)))
      drawCircle(line, 4.dp.toPx(), points.last())
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(series.first().monthDisplayName, style = MaterialTheme.typography.labelSmall)
      Text(series.last().monthDisplayName, style = MaterialTheme.typography.labelSmall)
    }
  }
}

@Composable
private fun ProjectionLine(label: String, value: Double) {
  Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
    Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value.brl(), fontFamily = Manrope, style = MaterialTheme.typography.bodyMedium)
  }
}
