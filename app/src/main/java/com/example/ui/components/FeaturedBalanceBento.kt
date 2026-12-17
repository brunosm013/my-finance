package com.example.ui.components

import com.example.ui.Brasil
import com.example.ui.theme.Manrope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SecondaryFixed

@Composable
fun FeaturedBalanceBento(
  savedReserve: Double,
  onViewReserve: () -> Unit,
  modifier: Modifier = Modifier
) {
  val formattedReserve = String.format(Brasil, "R$ %,.2f", savedReserve)

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Saldo Guardado Card
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .shadow(
          elevation = 6.dp,
          shape = RoundedCornerShape(24.dp),
          ambientColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)
        )
        .testTag("card_saldo_guardado"),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.tertiaryContainer
    ) {
      Box(modifier = Modifier.padding(20.dp)) {
        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
          ) {
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Outlined.Savings,
                  contentDescription = "Saldo Guardado",
                  tint = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Saldo Guardado",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f)
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = formattedReserve,
                fontFamily = Manrope,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 28.sp),
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                fontWeight = FontWeight.SemiBold
              )
              Text(
                text = "Total acumulado e protegido",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
              )
            }

            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                tint = SecondaryFixed,
                modifier = Modifier.size(24.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(7.dp)
                  .clip(CircleShape)
                  .background(SecondaryFixed)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Reserva protegida",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
              )
            }

            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(9999.dp))
                .background(MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.18f))
                .clickable(onClick = onViewReserve)
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .testTag("btn_ver_reserva")
            ) {
              Text(
                text = "Ver Reserva",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                fontWeight = FontWeight.SemiBold
              )
            }
          }
        }
      }
    }
  }
}
