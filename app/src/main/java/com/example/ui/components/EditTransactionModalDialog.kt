package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MovementType
import com.example.data.model.RecurrenceType
import com.example.data.model.TagEntity
import com.example.data.model.TransactionEntity
import com.example.ui.FinanceViewModel
import com.example.ui.centavos
import com.example.ui.emReais

private fun labels(category: String, tags: String) =
  (listOf(category) + tags.split(',')).map { it.trim() }.filter { it.isNotEmpty() }.toSet()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTransactionModalDialog(
  transaction: TransactionEntity,
  availableTags: List<TagEntity>,
  onDismiss: () -> Unit,
  onApplySingle: (TransactionEntity) -> Unit,
  onApplySeries: (TransactionEntity) -> Unit,
  onDeleteSingle: () -> Unit,
  onDeleteSeries: () -> Unit
) {
  val id = transaction.id
  val originalAmount = transaction.amount.centavos()
  var amount by rememberSaveable(id) { mutableStateOf(originalAmount) }
  var title by rememberSaveable(id) { mutableStateOf(transaction.title) }
  var category by rememberSaveable(id) { mutableStateOf(transaction.category) }
  var tags by rememberSaveable(id) { mutableStateOf(transaction.tags) }
  var manual by rememberSaveable(id) { mutableStateOf(false) }
  var series by rememberSaveable(id) { mutableStateOf(false) }
  var confirmDelete by remember(id) { mutableStateOf(false) }
  val hasSeries = !transaction.seriesId.isNullOrBlank()
  val applySeries = hasSeries && series
  val selected = labels(category, tags)
  val options = (availableTags.map { it.name } + labels(transaction.category, transaction.tags) + selected).distinct()
  val value = if (amount == originalAmount) transaction.amount else amount.emReais()
  val type = MovementType.values().firstOrNull { it.code == transaction.type }?.label ?: transaction.type
  val frequency = RecurrenceType.values().firstOrNull { it.code == transaction.recurrence }?.label ?: transaction.recurrence
  val month = FinanceViewModel.formatMonthKey(transaction.monthYear).lowercase()
  val date = "${transaction.dayOfMonth} de ${month.replace(" ", " de ")}"
  val colors = MaterialTheme.colorScheme

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = colors.surface,
    modifier = Modifier.testTag("edit_transaction_modal")
  ) {
    Column(Modifier.fillMaxWidth().imePadding().padding(horizontal = 20.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Editar lançamento", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        IconButton(onClick = onDismiss) { Icon(painterResource(R.drawable.mare_close), "Fechar") }
      }
      Row(
        Modifier.fillMaxWidth().padding(bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(painterResource(R.drawable.mare_calendar), null, Modifier.size(20.dp), tint = colors.primary)
        Text(
          if (applySeries) "$type · A partir de $date" else "$type · $date",
          style = MaterialTheme.typography.titleMedium,
          color = colors.primary
        )
      }
      Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
        TransactionAmountField(amount) { amount = it }
        if (value == null || value <= 0) {
          Text("Informe um valor maior que zero.", color = colors.error)
        }
        TransactionDescriptionField(title) { title = it }
        Spacer(Modifier.height(12.dp))
        TransactionInfo(R.drawable.mare_repeat, "Periodicidade",
          if (transaction.installmentIndex != null && transaction.totalInstallments != null)
            "Parcela ${transaction.installmentIndex}/${transaction.totalInstallments}" else frequency)
        TransactionInfo(R.drawable.mare_wallet, "Conta", transaction.account)
        HorizontalDivider(Modifier.padding(vertical = 14.dp), color = colors.outlineVariant)
        if (manual) {
          OutlinedTextField(category, { category = it }, label = { Text("Categoria") },
            singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(tags, { tags = it }, label = { Text("Tags separadas por vírgula") },
            modifier = Modifier.fillMaxWidth())
        } else {
          TransactionTags(options, selected, null) { next ->
            category = next.firstOrNull().orEmpty()
            tags = next.joinToString(",")
          }
        }
        TextButton(onClick = { manual = !manual }) {
          Text(if (manual) "Escolher etiquetas" else "Editar categoria e tags por texto")
        }
        if (hasSeries) {
          Text("Aplicar alterações", style = MaterialTheme.typography.titleMedium)
          Column(Modifier.selectableGroup()) {
            listOf("Somente este lançamento", "Este e os próximos da série").forEachIndexed { index, label ->
              val choice = index == 1
              Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp)
                  .selectable(series == choice, role = Role.RadioButton, onClick = { series = choice }),
                verticalAlignment = Alignment.CenterVertically
              ) {
                RadioButton(selected = series == choice, onClick = null)
                Spacer(Modifier.width(10.dp))
                Text(label, style = MaterialTheme.typography.bodyMedium)
              }
            }
          }
        }
        TextButton(onClick = { confirmDelete = true }, colors = ButtonDefaults.textButtonColors(contentColor = colors.error)) {
          Icon(Icons.Outlined.Delete, null, Modifier.size(19.dp))
          Spacer(Modifier.width(6.dp))
          Text(if (applySeries) "Excluir este e os próximos" else "Excluir lançamento")
        }
      }
      Button(
        enabled = value != null && value > 0,
        onClick = {
          val edited = transaction.copy(title = title, amount = value ?: return@Button, category = category, tags = tags)
          if (applySeries) onApplySeries(edited) else onApplySingle(edited)
        },
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp).heightIn(min = 52.dp),
        shape = RoundedCornerShape(16.dp)
      ) {
        Text(if (applySeries) "Salvar neste e nos próximos" else "Salvar alterações")
      }
    }
  }
  if (confirmDelete) {
    AlertDialog(
      onDismissRequest = { confirmDelete = false },
      title = { Text(if (applySeries) "Excluir este e os próximos?" else "Excluir este lançamento?") },
      text = {
        Text(if (applySeries) "“${transaction.title}” de $date e os lançamentos seguintes desta série serão excluídos."
          else "Apenas “${transaction.title}” de $date será excluído.")
      },
      dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } },
      confirmButton = {
        TextButton(onClick = {
          confirmDelete = false
          if (applySeries) onDeleteSeries() else onDeleteSingle()
        }) { Text("Excluir", color = colors.error) }
      }
    )
  }
}

@Composable
private fun TransactionInfo(icon: Int, label: String, value: String) {
  Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
    Icon(painterResource(icon), null, Modifier.size(19.dp), tint = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.width(10.dp))
    Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
    Text(value, Modifier.weight(1.4f), style = MaterialTheme.typography.labelLarge,
      textAlign = androidx.compose.ui.text.style.TextAlign.End)
  }
}
