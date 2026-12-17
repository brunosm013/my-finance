package com.example.ui.screens

import com.example.ui.components.TagIcon
import com.example.ui.MascaraReais
import com.example.ui.centavos
import com.example.ui.editarCentavos
import com.example.ui.emReais
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettingsEntity
import com.example.data.model.TagEntity

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConfiguracoesScreen(
  settings: AppSettingsEntity,
  tags: List<TagEntity>,
  onBack: () -> Unit,
  onSaveSettings: (Double, Double, Int, String) -> Unit,
  onAddTag: (String, String) -> Unit,
  onRemoveTag: (TagEntity) -> Unit,
  modifier: Modifier = Modifier
) {
  var availableBalanceString by remember(settings.initialAvailableBalance) {
    mutableStateOf(settings.initialAvailableBalance.centavos())
  }
  var reserveBalanceString by remember(settings.initialReserveBalance) {
    mutableStateOf(settings.initialReserveBalance.centavos())
  }
  var horizonSlider by remember(settings.horizonMonths) {
    mutableFloatStateOf(settings.horizonMonths.toFloat())
  }
  var themeChoice by remember(settings.themeChoice) {
    mutableStateOf(settings.themeChoice)
  }

  var showNewTagDialog by remember { mutableStateOf(false) }
  var newTagName by remember { mutableStateOf("") }
  var showToast by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surface)
      .testTag("configuracoes_screen")
  ) {
    // 1. Header with back button
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding(),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
      tonalElevation = 2.dp
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(64.dp)
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onBack, modifier = Modifier.size(42.dp)) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Voltar", tint = MaterialTheme.colorScheme.onSurface)
          }
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Ajustes",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }

        androidx.compose.foundation.Image(
          androidx.compose.ui.res.painterResource(com.example.R.drawable.mare_logo),
          null, Modifier.size(34.dp)
        )
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 48.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // 3. Section: Saldos Iniciais
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          var open by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
          Row(
            modifier = Modifier.fillMaxWidth().clickable { open = !open }.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(androidx.compose.ui.res.painterResource(com.example.R.drawable.mare_wallet), null,
              tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text("Saldos iniciais", Modifier.weight(1f).padding(horizontal = 12.dp),
              style = MaterialTheme.typography.titleMedium)
            Text(if (open) "−" else "+", style = MaterialTheme.typography.titleLarge)
          }
          if (!open) return@Column
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              // Saldo Disponível Inicial
              Column {
                Text("Saldo Disponível Inicial", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = MaterialTheme.colorScheme.surfaceContainerLow,
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text("R$", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                      value = availableBalanceString,
                      trailingIcon = {
                        IconButton(onClick = {
                          availableBalanceString = if (availableBalanceString.startsWith("-")) availableBalanceString.drop(1) else "-" + availableBalanceString
                        }) { Text("±") }
                      },
                      onValueChange = { availableBalanceString = availableBalanceString.editarCentavos(it, signed = true) },
                      visualTransformation = MascaraReais,
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                      textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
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

              // Saldo Inicial da Reserva
              Column {
                Text("Saldo Inicial da Reserva", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = MaterialTheme.colorScheme.surfaceContainerLow,
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text("R$", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                      value = reserveBalanceString,
                      trailingIcon = {
                        IconButton(onClick = {
                          reserveBalanceString = if (reserveBalanceString.startsWith("-")) reserveBalanceString.drop(1) else "-" + reserveBalanceString
                        }) { Text("±") }
                      },
                      onValueChange = { reserveBalanceString = reserveBalanceString.editarCentavos(it, signed = true) },
                      visualTransformation = MascaraReais,
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                      textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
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

              // Info box
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                  Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Estes valores representam seu saldo antes do primeiro lançamento cadastrado. Alterá-los recalcula automaticamente toda a projeção.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }
          }
        }
      }

      // 4. Section: Projeção e Horizonte
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          var open by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
          Row(
            modifier = Modifier.fillMaxWidth().clickable { open = !open }.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(androidx.compose.ui.res.painterResource(com.example.R.drawable.mare_plano), null,
              tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text("Projeção · ${horizonSlider.toInt()} meses", Modifier.weight(1f).padding(horizontal = 12.dp),
              style = MaterialTheme.typography.titleMedium)
            Text(if (open) "−" else "+", style = MaterialTheme.typography.titleLarge)
          }
          if (!open) return@Column
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text("Horizonte de Projeção", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(9999.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                  Text(
                    text = "${horizonSlider.toInt()} meses",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                  )
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              Slider(
                value = horizonSlider,
                onValueChange = { horizonSlider = it },
                valueRange = 1f..60f,
                steps = 59,
                colors = SliderDefaults.colors(
                  thumbColor = MaterialTheme.colorScheme.primary,
                  activeTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth()
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text("1 mês", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                Text("24 meses", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                Text("60 meses (5 anos)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
              }

              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Define a quantidade de meses futuros analisados no dashboard inicial.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      // 5. Section: Aparência e Tema
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          var open by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
          Row(
            modifier = Modifier.fillMaxWidth().clickable { open = !open }.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(androidx.compose.ui.res.painterResource(com.example.R.drawable.mare_moon), null,
              tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text("Aparência e tema", Modifier.weight(1f).padding(horizontal = 12.dp),
              style = MaterialTheme.typography.titleMedium)
            Text(if (open) "−" else "+", style = MaterialTheme.typography.titleLarge)
          }
          if (!open) return@Column
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(4.dp),
              horizontalArrangement = Arrangement.SpaceEvenly
            ) {
              listOf(
                Triple("system", "Sistema", Icons.Outlined.BrightnessAuto),
                Triple("light", "Claro", Icons.Outlined.LightMode),
                Triple("dark", "Escuro", Icons.Outlined.DarkMode)
              ).forEach { (choice, label, icon) ->
                val isSelected = themeChoice == choice
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent)
                    .clickable { themeChoice = choice }
                    .padding(vertical = 10.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                      imageVector = icon,
                      contentDescription = label,
                      tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                      color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 6. Section: Gerenciador de Tags
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          var open by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(true) }
          Row(
            modifier = Modifier.fillMaxWidth().clickable { open = !open }.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(androidx.compose.ui.res.painterResource(com.example.R.drawable.mare_tag), null,
              tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text("Tags e categorias · ${tags.size}", Modifier.weight(1f).padding(horizontal = 12.dp),
              style = MaterialTheme.typography.titleMedium)
            Text(if (open) "−" else "+", style = MaterialTheme.typography.titleLarge)
          }
          if (!open) return@Column
          androidx.compose.material3.TextButton(onClick = { showNewTagDialog = true }) {
            Text("+ Nova tag")
          }
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                tags.forEach { tag ->
                  Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                  ) {
                    Row(
                      modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      TagIcon(tag.name, MaterialTheme.colorScheme.onSurfaceVariant)
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(tag.name, style = MaterialTheme.typography.labelMedium)
                      Spacer(modifier = Modifier.width(6.dp))
                      Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Remover ${tag.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                          .size(16.dp)
                          .clickable { onRemoveTag(tag) }
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "Tags ajudam você a categorizar entradas e saídas livremente sem travas de planos de contas rígidos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      // 7. Section: 100% Local e Offline
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLowest,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Outlined.Security, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
              Text(
                text = "100% Local e Offline",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Seus dados financeiros ficam gravados apenas na memória deste dispositivo. Sem contas, logins ou integração bancária.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      // 8. Botão de Salvar Configurações
      item {
        Button(
          onClick = {
            val avail = availableBalanceString.emReais() ?: settings.initialAvailableBalance
            val res = reserveBalanceString.emReais() ?: settings.initialReserveBalance
            onSaveSettings(avail, res, horizonSlider.toInt(), themeChoice)
            showToast = true
          },
          shape = RoundedCornerShape(9999.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .testTag("btn_salvar_configuracoes")
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Salvar Configurações", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
          }
        }
      }

      // Confirmation Toast Banner
      item {
        AnimatedVisibility(visible = showToast) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.inverseSurface,
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(22.dp))
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = "Configurações salvas e projeções atualizadas!",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.inverseOnSurface
              )
            }
          }
        }
      }
    }
  }

  // Add Tag Dialog
  if (showNewTagDialog) {
    AlertDialog(
      onDismissRequest = { showNewTagDialog = false },
      title = { Text("Nova Tag") },
      text = {
        OutlinedTextField(
          value = newTagName,
          onValueChange = { newTagName = it },
          placeholder = { Text("Nome da tag") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (newTagName.isNotBlank()) {
              onAddTag(newTagName.trim(), "#99BAFF")
              newTagName = ""
              showNewTagDialog = false
            }
          }
        ) {
          Text("Adicionar")
        }
      },
      dismissButton = {
        TextButton(onClick = { showNewTagDialog = false }) {
          Text("Cancelar")
        }
      }
    )
  }
}
