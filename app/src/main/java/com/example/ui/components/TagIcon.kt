package com.example.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import java.text.Normalizer

private val accents = Regex("\\p{M}+")
private val spaces = Regex("\\s+")

internal fun tagIconResource(name: String): Int {
  val key = Normalizer.normalize(name.trim().lowercase(), Normalizer.Form.NFD)
    .replace(accents, "").replace(spaces, " ")
  return when (key) {
    "agua" -> R.drawable.mare_gota
    "apartamento", "condominio", "predio" -> R.drawable.mare_predio
    "casa" -> R.drawable.mare_inicio
    "energia", "luz", "eletricidade" -> R.drawable.mare_raio
    "banco", "conta corrente" -> R.drawable.mare_banco
    "pagamentos", "carteira" -> R.drawable.mare_wallet
    "moradia", "aluguel" -> R.drawable.mare_chave
    "cartao", "cartao de credito", "fatura" -> R.drawable.mare_card
    "salario", "renda", "pagamento" -> R.drawable.mare_nota
    "saude", "medico", "consulta" -> R.drawable.mare_coracao
    "alimentacao", "restaurante", "comida" -> R.drawable.mare_garfo
    "cafe", "cafeteria" -> R.drawable.mare_cafe
    "trabalho", "emprego" -> R.drawable.mare_maleta
    "educacao", "escola", "faculdade", "curso", "livros" -> R.drawable.mare_livro
    "reserva", "poupanca", "guardar" -> R.drawable.mare_reserva
    "lazer", "diversao" -> R.drawable.mare_lazer
    "investimentos", "investimento", "acoes" -> R.drawable.mare_plano
    "transporte", "carro", "uber", "taxi" -> R.drawable.mare_carro
    "internet", "wifi", "wi-fi" -> R.drawable.mare_wifi
    "celular", "telefone" -> R.drawable.mare_celular
    "compras", "mercado", "supermercado" -> R.drawable.mare_sacola
    "farmacia", "remedios", "medicamentos" -> R.drawable.mare_farmacia
    "viagem", "viagens", "ferias" -> R.drawable.mare_aviao
    "streaming", "cinema", "netflix" -> R.drawable.mare_cinema
    "gasolina", "combustivel" -> R.drawable.mare_gasolina
    "presente", "presentes" -> R.drawable.mare_presente
    "academia", "esportes", "treino" -> R.drawable.mare_academia
    "assinaturas", "assinatura", "recorrente" -> R.drawable.mare_repeat
    "mensalidade", "agenda" -> R.drawable.mare_calendar
    "impostos", "imposto", "taxas", "boleto" -> R.drawable.mare_recibo
    else -> R.drawable.mare_tag
  }
}

@Composable
internal fun TagIcon(name: String, tint: Color, size: Dp = 16.dp) {
  val resource = remember(name) { tagIconResource(name) }
  Icon(painterResource(resource), contentDescription = null, tint = tint, modifier = Modifier.size(size))
}
