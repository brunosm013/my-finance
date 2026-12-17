package com.example.ui.components

import com.example.ui.Brasil
import com.example.ui.theme.Manrope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.IncomeDistribution
import java.util.Locale

@Composable
fun MonthSummarySection(
  monthName: String,
  inflow: Double,
  costs: Double,
  surplus: Double,
  reserveAllocated: Double,
  distribution: IncomeDistribution,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("month_summary_section"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "Resumo do Mês",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
          Text(
            text = "Visão Mensal",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Text(
        text = monthName.split(" ").firstOrNull() ?: monthName,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    // 1. Distribution Bar Card
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .shadow(
          elevation = 2.dp,
          shape = RoundedCornerShape(20.dp),
          ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)
        )
        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.06f), RoundedCornerShape(20.dp)),
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.PieChart,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Distribuição da Renda (" + String.format(Brasil, "R$ %,.0f", inflow) + ")",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
          Text(
            text = "100% alocado",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3-Segment Proportional Bar
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(9999.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
        ) {
          Row(modifier = Modifier.fillMaxWidth()) {
            val costW = (distribution.costPercent / 100f).coerceIn(0.01f, 0.98f)
            val resW = (distribution.reservePercent / 100f).coerceIn(0.01f, 0.98f)
            val surpW = (distribution.surplusPercent / 100f).coerceIn(0.01f, 0.98f)

            Box(
              modifier = Modifier
                .weight(costW)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.error)
            )
            Box(
              modifier = Modifier
                .weight(resW)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.tertiary)
            )
            Box(
              modifier = Modifier
                .weight(surpW)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.secondary)
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Legend row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          DistributionLegend(
            dotColor = MaterialTheme.colorScheme.error,
            label = "Custos:",
            percent = String.format(Locale.US, "%.1f%%", distribution.costPercent),
            valueColor = MaterialTheme.colorScheme.error
          )
          DistributionLegend(
            dotColor = MaterialTheme.colorScheme.tertiary,
            label = "Reserva:",
            percent = String.format(Locale.US, "%.1f%%", distribution.reservePercent),
            valueColor = MaterialTheme.colorScheme.tertiary
          )
          DistributionLegend(
            dotColor = MaterialTheme.colorScheme.secondary,
            label = "Sobra Livre:",
            percent = String.format(Locale.US, "%.1f%%", distribution.surplusPercent),
            valueColor = MaterialTheme.colorScheme.secondary
          )
        }
      }
    }

    // 2. 2x2 Bento Stat Cards
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      StatBentoCard(
        title = "Entradas",
        amount = String.format(Brasil, "R$ %,.2f", inflow),
        subtitle = "3 recebimentos",
        badge = "100% base",
        badgeBg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
        badgeText = MaterialTheme.colorScheme.onSecondaryContainer,
        icon = Icons.Outlined.ArrowUpward,
        iconColor = MaterialTheme.colorScheme.secondary,
        iconBg = MaterialTheme.colorScheme.secondaryContainer,
        valueColor = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.weight(1f)
      )
      StatBentoCard(
        title = "Custos Totais",
        amount = String.format(Brasil, "R$ %,.2f", costs),
        subtitle = "Despesas + Cartão",
        badge = String.format(Locale.US, "%.1f%% da renda", distribution.costPercent),
        badgeBg = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
        badgeText = MaterialTheme.colorScheme.error,
        icon = Icons.Outlined.ArrowDownward,
        iconColor = MaterialTheme.colorScheme.error,
        iconBg = MaterialTheme.colorScheme.errorContainer,
        valueColor = MaterialTheme.colorScheme.error,
        modifier = Modifier.weight(1f)
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      StatBentoCard(
        title = "Sobra do Mês",
        amount = String.format(Brasil, "%s R$ %,.2f", if (surplus >= 0) "+" else "", surplus),
        subtitle = if (surplus >= 0) "Fluxo Positivo" else "Déficit no ciclo",
        badge = String.format(Locale.US, "%.1f%% livre", distribution.surplusPercent),
        badgeBg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
        badgeText = MaterialTheme.colorScheme.secondary,
        icon = Icons.Outlined.CheckCircle,
        iconColor = MaterialTheme.colorScheme.primary,
        iconBg = MaterialTheme.colorScheme.primaryContainer,
        valueColor = if (surplus >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        modifier = Modifier.weight(1f)
      )
      StatBentoCard(
        title = "Para Reserva",
        amount = String.format(Brasil, "R$ %,.2f", reserveAllocated),
        subtitle = "Programado",
        badge = String.format(Locale.US, "%.1f%% guardado", distribution.reservePercent),
        badgeBg = MaterialTheme.colorScheme.surfaceContainer,
        badgeText = MaterialTheme.colorScheme.tertiary,
        icon = Icons.Outlined.LockClock,
        iconColor = MaterialTheme.colorScheme.tertiary,
        iconBg = MaterialTheme.colorScheme.tertiaryContainer,
        valueColor = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.weight(1f)
      )
    }
  }
}

@Composable
private fun DistributionLegend(
  dotColor: Color,
  label: String,
  percent: String,
  valueColor: Color
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .size(6.dp)
        .clip(CircleShape)
        .background(dotColor)
    )
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.width(3.dp))
    Text(
      text = percent,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = valueColor
    )
  }
}

@Composable
private fun StatBentoCard(
  title: String,
  amount: String,
  subtitle: String,
  badge: String,
  badgeBg: Color,
  badgeText: Color,
  icon: ImageVector,
  iconColor: Color,
  iconBg: Color,
  valueColor: Color,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier
      .shadow(
        elevation = 2.dp,
        shape = RoundedCornerShape(20.dp),
        ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.03f)
      )
      .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), RoundedCornerShape(20.dp)),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(
          modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(iconBg),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(16.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = amount,
        fontFamily = Manrope,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = valueColor
      )

      Spacer(modifier = Modifier.height(6.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          modifier = Modifier.weight(1f, fill = false)
        )
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(badgeBg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
          Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = badgeText,
            maxLines = 1
          )
        }
      }
    }
  }
}
