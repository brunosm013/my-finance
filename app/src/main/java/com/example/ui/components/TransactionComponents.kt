package com.example.ui.components

import com.example.ui.Brasil
import com.example.ui.theme.Manrope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TransactionEntity

@Composable
fun TransactionItemCard(
  transaction: TransactionEntity,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isPositive = transaction.type == "ENTRADA" || transaction.type == "RESGATAR"
  val isReserve = transaction.type == "GUARDAR"

  val formattedAmount = when {
    isPositive -> String.format(Brasil, "+R$ %,.2f", transaction.amount)
    isReserve -> String.format(Brasil, "-R$ %,.2f", transaction.amount)
    else -> String.format(Brasil, "-R$ %,.2f", transaction.amount)
  }

  val amountColor = when {
    isPositive -> MaterialTheme.colorScheme.secondary
    isReserve -> MaterialTheme.colorScheme.tertiary
    else -> MaterialTheme.colorScheme.error
  }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("transaction_item_${transaction.id}"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface
  ) {
    Column(
      Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 4.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
      val recurrence = when {
        transaction.recurrence == "PARCELADO" && transaction.installmentIndex != null ->
          "Parcela ${transaction.installmentIndex}/${transaction.totalInstallments}"
        transaction.recurrence == "MENSAL" -> "Mensal recorrente"
        isReserve -> "Reserva financeira"
        else -> null
      }
      val status = when (transaction.status) {
        "PAGO" -> "Pago"
        "PREVISTO" -> "Previsto"
        else -> "Concluído"
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          transaction.title,
          modifier = Modifier.weight(1f),
          style = MaterialTheme.typography.titleMedium,
          maxLines = 2,
          overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
        Text(formattedAmount, fontFamily = Manrope, style = MaterialTheme.typography.titleMedium,
          color = amountColor)
      }
      TransactionLabels(transaction.category, transaction.tags)
      Text(listOfNotNull(recurrence, status).joinToString("  ·  "),
        style = MaterialTheme.typography.labelSmall,
        color = if (transaction.status == "PAGO") MaterialTheme.colorScheme.secondary
          else MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TransactionLabels(category: String, tags: String) {
  val labels = remember(category, tags) {
    (listOf(category) + tags.split(','))
      .map { it.trim() }
      .filter { it.isNotEmpty() }
      .distinctBy { it.lowercase() }
  }
  if (labels.isEmpty()) return

  val scheme = MaterialTheme.colorScheme
  FlowRow(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    labels.forEach { name ->
      val primary = name.equals(category.trim(), ignoreCase = true)
      val description = if (primary) "Categoria: $name" else "Tag: $name"
      Row(
        modifier = Modifier
          .semantics { contentDescription = description }
          .background(
            if (primary) scheme.primaryContainer else scheme.surfaceContainerHigh,
            RoundedCornerShape(8.dp)
          )
          .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
      ) {
        TagIcon(name, if (primary) scheme.onPrimaryContainer else scheme.onSurfaceVariant, 14.dp)
        Text(
          text = name,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = if (primary) FontWeight.SemiBold else FontWeight.Normal,
          color = if (primary) scheme.onPrimaryContainer else scheme.onSurface
        )
      }
    }
  }
}
