package com.example.ui

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Test

class ReaisTest {
  @Test fun digitacaoEExclusao() {
    var raw = ""
    val steps = listOf("0,01", "0,12", "1,23", "12,34", "123,45", "1.234,56")
    "123456".forEachIndexed { index, digit ->
      raw = raw.editarCentavos(raw + digit)
      val result = MascaraReais.filter(AnnotatedString(raw))
      assertEquals(steps[index], result.text.text)
      for (i in 0..raw.length) {
        val map = result.offsetMapping
        assertEquals(i, map.transformedToOriginal(map.originalToTransformed(i)))
      }
    }
    assertEquals(1234.56, raw.emReais()!!, 0.0)
    assertEquals("123,45", MascaraReais.filter(AnnotatedString(raw.dropLast(1))).text.text)
    assertEquals("", raw.editarCentavos(""))
  }

  @Test fun colagemESaldos() {
    assertEquals("123456", "".editarCentavos("R$ 1.234,56"))
    assertEquals("120", "".editarCentavos("1,2"))
    assertEquals("100", "100".editarCentavos("abc"))
    assertEquals("1", "".editarCentavos("0001"))
    assertEquals("-150000", "".editarCentavos("-1.500,00", signed = true))
    assertEquals("-1.500,00", MascaraReais.filter(AnnotatedString("-150000")).text.text)
    listOf(0.0, 0.01, 12.34, -450.98, 350000.75).forEach {
      assertEquals(it, it.centavos().emReais()!!, 0.0)
    }
  }
}
