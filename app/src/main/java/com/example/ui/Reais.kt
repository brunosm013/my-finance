package com.example.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

internal val Brasil = Locale.forLanguageTag("pt-BR")

// O campo guarda centavos sem pontuação. A máscara nunca participa do cálculo.
internal fun Double.centavos() = BigDecimal.valueOf(this).setScale(2, RoundingMode.HALF_UP)
  .unscaledValue().toString()

internal fun String.emReais() = toLongOrNull()?.let { BigDecimal.valueOf(it, 2).toDouble() }

internal fun String.editarCentavos(input: String, signed: Boolean = false): String {
  val raw = input.trim().removePrefix("R$").trim()
  val sign = if (signed && raw.startsWith("-")) "-" else ""
  val number = raw.removePrefix(sign)
  if (number.isEmpty()) return sign
  val digits = when {
    number.all { it in '0'..'9' } -> number
    // Colagem de um valor já formatado, inclusive com separadores de milhar.
    number.matches(Regex("""(?:[0-9]+|[0-9]{1,3}(?:\.[0-9]{3})+)(?:,[0-9]{1,2})?""")) ->
      number.substringBefore(',').replace(".", "") + number.substringAfter(',', "").padEnd(2, '0')
    number.matches(Regex("""[0-9]+\.[0-9]{1,2}""")) ->
      number.substringBefore('.') + number.substringAfter('.').padEnd(2, '0')
    else -> return this
  }
  val normalized = digits.trimStart('0').ifEmpty { "0" }
  return if (normalized.length <= 15) sign + normalized else this
}

internal object MascaraReais : VisualTransformation {
  override fun filter(text: AnnotatedString): TransformedText {
    val raw = text.text
    if (raw.isEmpty() || raw == "-") return TransformedText(text, OffsetMapping.Identity)
    val sign = raw.takeWhile { it == '-' }
    val digits = raw.drop(sign.length).padStart(3, '0')
    val whole = digits.dropLast(2).reversed().chunked(3).joinToString(".").reversed()
    val display = sign + whole + "," + digits.takeLast(2)
    // Alinha os dígitos da direita para a esquerda, ignorando os zeros de preenchimento.
    val ends = display.indices.filter { display[it].isDigit() }.takeLast(raw.length - sign.length)
    val offsets = listOf(0) + (if (sign.isEmpty()) emptyList() else listOf(1)) + ends.map { it + 1 }
    return TransformedText(AnnotatedString(display), object : OffsetMapping {
      override fun originalToTransformed(offset: Int) = offsets[offset]
      override fun transformedToOriginal(offset: Int) = offsets.indexOfLast { it <= offset }
    })
  }
}
