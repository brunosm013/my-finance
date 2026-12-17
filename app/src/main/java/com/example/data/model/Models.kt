package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MovementType(val code: String, val label: String) {
  ENTRADA("ENTRADA", "Entrada"),
  DESPESA("DESPESA", "Despesa"),
  CARTAO("CARTAO", "Cartão"),
  GUARDAR("GUARDAR", "Guardar"),
  RESGATAR("RESGATAR", "Resgatar")
}

enum class RecurrenceType(val code: String, val label: String) {
  UNICA("UNICA", "Única vez"),
  MENSAL("MENSAL", "Mensal fixo"),
  PARCELADO("PARCELADO", "Parcelado")
}

@Entity(tableName = "transactions")
data class TransactionEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  val title: String,
  val amount: Double,
  val type: String, // "ENTRADA", "DESPESA", "CARTAO", "GUARDAR", "RESGATAR"
  val category: String, // "Alimentação", "Moradia", "Trabalho", "Lazer", "Saúde", "Reserva", "Cartão"
  val account: String = "Conta Principal",
  val timestamp: Long = System.currentTimeMillis(),
  val monthYear: String, // e.g., "2024-11", "2024-12"
  val dayOfMonth: Int,
  val recurrence: String = "UNICA", // "UNICA", "MENSAL", "PARCELADO"
  val seriesId: String? = null,
  val installmentIndex: Int? = null,
  val totalInstallments: Int? = null,
  val status: String = "CONCLUIDO", // "CONCLUIDO", "PREVISTO", "PAGO"
  val note: String? = null,
  val tags: String = ""
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
  @PrimaryKey
  val id: Int = 1,
  val initialAvailableBalance: Double = 0.00,
  val initialReserveBalance: Double = 0.00,
  val horizonMonths: Int = 12,
  val themeChoice: String = "system" // "system", "light", "dark"
)

@Entity(tableName = "tags")
data class TagEntity(
  @PrimaryKey
  val name: String,
  val colorHex: String,
  val isCustom: Boolean = false
)
