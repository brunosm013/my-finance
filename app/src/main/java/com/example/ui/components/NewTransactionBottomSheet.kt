package com.example.ui.components

import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.editarCentavos
import com.example.ui.emReais
import com.example.ui.Brasil
import com.example.ui.theme.Manrope
import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Paid
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.SyncAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TagEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NewTransactionBottomSheet(
  currentBalance: Double,
  availableTags: List<TagEntity>,
  effectiveDate: Long,
  onDismiss: () -> Unit,
  onSave: (
    title: String,
    amount: Double,
    type: String,
    category: String,
    account: String,
    recurrence: String,
    installments: Int?,
    note: String?,
    effectiveDate: Long,
    tags: String
  ) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var selectedType by remember { mutableStateOf("GUARDAR") } // ENTRADA, DESPESA, CARTAO, GUARDAR, RESGATAR
  var amountString by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var selectedAccount by remember { mutableStateOf("Conta Principal") }
  var selectedRecurrence by remember { mutableStateOf("MENSAL") } // UNICA, MENSAL, PARCELADO
  var installmentsCount by remember { mutableIntStateOf(3) }
  val tagOptions = remember(availableTags) { availableTags.map { it.name }.distinct() }
  var selectedTags by remember(tagOptions) { mutableStateOf(setOfNotNull(tagOptions.firstOrNull())) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var showDatePicker by remember { mutableStateOf(false) }
  var selectedDateMillis by remember { mutableStateOf(effectiveDate) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    modifier = Modifier.testTag("novo_lancamento_sheet")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 32.dp)
        .imePadding()
        .verticalScroll(rememberScrollState())
    ) {
      // Top Bar in Modal
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
            Icon(painterResource(R.drawable.mare_close), contentDescription = "Fechar")
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Novo Lançamento",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }

        Column(horizontalAlignment = Alignment.End) {
          Text("Saldo atual", style = MaterialTheme.typography.labelSmall)
          Text(currentBalance.brl(), fontFamily = Manrope, style = MaterialTheme.typography.labelMedium)
        }
      }
      // 2. Hero Value Display & Quick Toggles
      Spacer(modifier = Modifier.height(16.dp))
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          TransactionAmountField(amountString) { amountString = it }

          // Quick Chips
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(100, 250, 500).forEach { quick ->
              Surface(
                modifier = Modifier
                  .clip(RoundedCornerShape(9999.dp))
                  .clickable {
                    val sum = (amountString.toLongOrNull() ?: 0L) + quick * 100L
                    amountString = amountString.editarCentavos(sum.toString())
                  },
                shape = RoundedCornerShape(9999.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
              ) {
                Text(
                  text = "+ R$ $quick",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
              }
            }
          }
        }
      }


      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val types = listOf(
          Triple("ENTRADA", "Entrada", R.drawable.mare_down),
          Triple("DESPESA", "Despesa", R.drawable.mare_up),
          Triple("CARTAO", "Cartão", R.drawable.mare_card),
          Triple("GUARDAR", "Guardar", R.drawable.mare_wallet),
          Triple("RESGATAR", "Resgatar", R.drawable.mare_repeat)
        )

        types.chunked(3).forEach { group ->
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            group.forEach { (typeKey, label, icon) ->
              val chosen = selectedType == typeKey
              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                onClick = {
                  selectedType = typeKey
                  if (typeKey == "ENTRADA") description = "Salário ou Receita"
                  else if (typeKey == "CARTAO") selectedAccount = "Cartão principal"
                  else if (typeKey == "GUARDAR") {
                    description = "Aporte Reserva de Oportunidades"
                    selectedTags = setOfNotNull(tagOptions.firstOrNull { it.equals("Reserva", true) } ?: tagOptions.firstOrNull())
                  }
                }
              ) {
                Column(Modifier.padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                  Icon(painterResource(icon), null, modifier = Modifier.size(20.dp))
                  Text(label, style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }

      // Dynamic Impact Financial Banner
      Spacer(modifier = Modifier.height(10.dp))
      val (impactIcon, impactText, impactColor) = when (selectedType) {
        "ENTRADA" -> Triple(Icons.Outlined.ArrowDownward, "Incrementa seu Saldo Disponível imediatamente.", MaterialTheme.colorScheme.secondary)
        "DESPESA" -> Triple(Icons.Outlined.ArrowUpward, "Subtrai diretamente do seu Saldo Disponível no momento do débito.", MaterialTheme.colorScheme.error)
        "CARTAO" -> Triple(Icons.Outlined.CreditCard, "Acumula na Fatura do Cartão e impacta a previsão de fechamento.", MaterialTheme.colorScheme.primary)
        "GUARDAR" -> Triple(Icons.Outlined.Savings, "Transfere do Saldo Disponível diretamente para sua Reserva Financeira sem gerar despesa corrente.", MaterialTheme.colorScheme.tertiary)
        else -> Triple(Icons.Outlined.Paid, "Retira da Reserva Financeira e disponibiliza no Saldo Líquido para uso imediato.", MaterialTheme.colorScheme.tertiary)
      }

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
          Icon(impactIcon, contentDescription = null, tint = impactColor, modifier = Modifier.size(20.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = impactText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }

      // 3. Form Input Fields
      Spacer(modifier = Modifier.height(14.dp))
      TransactionDescriptionField(description) { description = it }

      // Date & Account Grid
      Spacer(modifier = Modifier.height(10.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLowest,
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Text("Data Efetiva", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(6.dp))
            val selectedDateFormatted = remember(selectedDateMillis) {
              SimpleDateFormat("d 'de' MMM yyyy", Brasil).format(Date(selectedDateMillis))
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { showDatePicker = true }
                .padding(vertical = 4.dp)
            ) {
              Icon(painterResource(R.drawable.mare_calendar), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(selectedDateFormatted, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLowest,
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Text("Origem / Destino", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Outlined.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(selectedAccount, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            }
          }
        }
      }

      if (showDatePicker) {
        val initialCalendar = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
        DatePickerDialog(
          androidx.compose.ui.platform.LocalContext.current,
          { _, year, month, day ->
            selectedDateMillis = Calendar.getInstance().apply {
              set(year, month, day, 12, 0, 0)
              set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            showDatePicker = false
          },
          initialCalendar.get(Calendar.YEAR),
          initialCalendar.get(Calendar.MONTH),
          initialCalendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
          setOnCancelListener { showDatePicker = false }
        }.show()
      }

      // Credit card info banner if CARTAO
      if (selectedType == "CARTAO") {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.mare_card), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cartão principal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
              }
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(9999.dp))
                  .background(MaterialTheme.colorScheme.primary)
                  .padding(horizontal = 8.dp, vertical = 2.dp)
              ) {
                Text("Crédito", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary)
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Lançamento na fatura do cartão.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }

      // 4. Recurrence & Schedule Rules (PRD Key Feature)
      Spacer(modifier = Modifier.height(16.dp))
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(painterResource(R.drawable.mare_repeat), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Periodicidade", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Text("Projeção ativa", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Recurrence Pill Toggles
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(MaterialTheme.colorScheme.surfaceContainer)
              .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
          ) {
            listOf(
              "UNICA" to "Única vez",
              "MENSAL" to "Mensal fixo",
              "PARCELADO" to "Parcelado"
            ).forEach { (code, label) ->
              val isSelected = selectedRecurrence == code
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (isSelected) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent)
                  .clickable { selectedRecurrence = code }
                  .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                  color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
              }
            }
          }

          // Stepper for installments if PARCELADO
          if (selectedRecurrence == "PARCELADO") {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text("Número de Parcelas", style = MaterialTheme.typography.bodyMedium)
              Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                  modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable { if (installmentsCount > 2) installmentsCount-- },
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                  Box(contentAlignment = Alignment.Center) { Text("-", fontWeight = FontWeight.SemiBold) }
                }
                Text(
                  text = "$installmentsCount",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(horizontal = 14.dp)
                )
                Surface(
                  modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable { if (installmentsCount < 48) installmentsCount++ },
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                  Box(contentAlignment = Alignment.Center) { Text("+", fontWeight = FontWeight.SemiBold) }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.SyncAlt, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Mantém o dia original e alimenta automaticamente as projeções dos próximos 12 meses.",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      // 5. Tags & Categories
      Spacer(modifier = Modifier.height(16.dp))
      TransactionTags(tagOptions, selectedTags, tagOptions.firstOrNull()) { selectedTags = it }

      if (errorMessage != null) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = errorMessage ?: "",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error
        )
      }

      // 6. Action Submit Button
      Spacer(modifier = Modifier.height(24.dp))
      Button(
        onClick = {
          val cleanAmount = amountString.emReais()
          if (cleanAmount == null || cleanAmount <= 0.0) {
            errorMessage = "Digite um valor numérico válido"
            return@Button
          }
          if (description.isBlank()) {
            errorMessage = "Digite uma descrição"
            return@Button
          }

          onSave(
            description,
            cleanAmount,
            selectedType,
            selectedTags.firstOrNull() ?: tagOptions.firstOrNull().orEmpty(),
            selectedAccount,
            selectedRecurrence,
            if (selectedRecurrence == "PARCELADO") installmentsCount else null,
            null,
            selectedDateMillis,
            selectedTags.joinToString(",")
          )
        },
        shape = RoundedCornerShape(9999.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(56.dp)
          .testTag("btn_confirmar_lancamento")
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Confirmar Lançamento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "100% Local • Cálculo automático no Dashboard e Planejamento",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}
