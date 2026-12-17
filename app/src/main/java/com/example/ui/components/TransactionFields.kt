package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MascaraReais
import com.example.ui.editarCentavos
import com.example.ui.theme.Manrope

@Composable
internal fun TransactionAmountField(amountString: String, onChange: (String) -> Unit) {
  Text(
    text = "VALOR DO LANÇAMENTO",
    style = MaterialTheme.typography.labelSmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant
  )
  Spacer(modifier = Modifier.height(4.dp))
  Row(verticalAlignment = Alignment.CenterVertically) {
    Text(
      text = "R$",
      style = MaterialTheme.typography.headlineLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.width(6.dp))
    OutlinedTextField(
      value = amountString,
      onValueChange = { onChange(amountString.editarCentavos(it)) },
      visualTransformation = MascaraReais,
      placeholder = {
        Text(
          text = "0,00",
          style = MaterialTheme.typography.displayLarge.copy(fontFamily = Manrope, fontSize = 32.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.outline)
        )
      },
      textStyle = MaterialTheme.typography.displayLarge.copy(fontFamily = Manrope, fontSize = if (amountString.length > 8) 23.sp else 32.sp, fontWeight = FontWeight.SemiBold),
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedBorderColor = Color.Transparent,
        unfocusedBorderColor = Color.Transparent
      ),
      modifier = Modifier.weight(1f)
    )
  }
}

@Composable
internal fun TransactionDescriptionField(description: String, onChange: (String) -> Unit) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
      Text("Descrição", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(modifier = Modifier.height(4.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedTextField(
          value = description,
          onValueChange = onChange,
          placeholder = { Text("Ex: Supermercado, Salário...") },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent
          ),
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TransactionTags(
  tagOptions: List<String>,
  selectedTags: Set<String>,
  fallbackCategory: String?,
  onChange: (Set<String>) -> Unit
) {
  Text(
    text = "Tags  ·  Categoria: ${selectedTags.firstOrNull() ?: fallbackCategory ?: "—"}",
    style = MaterialTheme.typography.labelSmall,
    fontWeight = FontWeight.SemiBold,
    color = MaterialTheme.colorScheme.onSurfaceVariant
  )
  Spacer(modifier = Modifier.height(8.dp))

  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    tagOptions.forEach { tag ->
      val isSelected = tag in selectedTags

      Surface(
        modifier = Modifier
          .clip(RoundedCornerShape(9999.dp))
          .clickable {
            onChange(if (isSelected) selectedTags - tag else selectedTags + tag)
          },
        shape = RoundedCornerShape(9999.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          TagIcon(tag, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = tag,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
          )
          if (isSelected) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
          }
        }
      }
    }
  }
}
