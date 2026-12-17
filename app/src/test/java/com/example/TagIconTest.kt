package com.example

import com.example.ui.components.tagIconResource
import org.junit.Assert.assertEquals
import org.junit.Test

class TagIconTest {
  @Test fun aceitaVariacoesDoNome() {
    assertEquals(R.drawable.mare_gota, tagIconResource(" ÁGUA "))
    assertEquals(R.drawable.mare_gota, tagIconResource("agua"))
    assertEquals(R.drawable.mare_banco, tagIconResource("Conta   Corrente"))
    assertEquals(R.drawable.mare_coracao, tagIconResource("Saúde"))
  }

  @Test fun usaEtiquetaParaNomesDesconhecidos() {
    assertEquals(R.drawable.mare_tag, tagIconResource("Minha categoria"))
    assertEquals(R.drawable.mare_tag, tagIconResource("Casa de praia"))
  }
}
