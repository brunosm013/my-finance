package com.example

import com.example.data.model.TransactionEntity
import com.example.ui.FinanceViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectionTest {
  private fun entry(type: String, amount: Double, month: String = "2027-01") =
    TransactionEntity(title = "Exemplo", type = type, amount = amount, category = "Teste",
      monthYear = month, dayOfMonth = 5, timestamp = 0L)

  @Test fun guardarEResgatarPreservamPatrimonio() {
    val months = FinanceViewModel.buildProjections("2027-01", 2, listOf(
      entry("GUARDAR", 120.05), entry("RESGATAR", 40.25, "2027-02")
    ), 500.0, 100.0)
    assertEquals(379.95, months.first().availableBalanceEnd, 0.001)
    assertEquals(179.80, months.last().totalReserveEnd, 0.001)
    months.forEach { assertEquals(600.0, it.availableBalanceEnd + it.totalReserveEnd, 0.001) }
  }

  @Test fun saldoAnteriorEntraUmaVezNaViradaDoAno() {
    val month = FinanceViewModel.buildProjections("2027-01", 1, listOf(
      entry("ENTRADA", 200.50, "2026-12"), entry("DESPESA", 35.25),
      entry("CARTAO", 70.10), entry("ENTRADA", 999.0, "2027-02")
    ), 0.0, 0.0).single()
    assertEquals(-105.35, month.monthSurplus, 0.001)
    assertEquals(95.15, month.availableBalanceEnd, 0.001)
  }
}
