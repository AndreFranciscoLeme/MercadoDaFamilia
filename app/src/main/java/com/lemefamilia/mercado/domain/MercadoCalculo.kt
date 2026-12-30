package com.lemefamilia.mercado.domain

import java.text.Normalizer
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class Priority(val key: String, val label: String) {
    ACABOU("acabou", "Acabou"),
    ACABANDO("acabando", "Acabando"),
    COMPRAR("comprar", "Comprar");

    companion object {
        fun fromKey(key: String): Priority = entries.firstOrNull { it.key == key } ?: COMPRAR
    }
}

enum class ItemStatus(val key: String) {
    PENDING("pending"),
    PICKED("picked"),
    NOT_FOUND("not_found");

    companion object {
        fun fromKey(key: String): ItemStatus = entries.firstOrNull { it.key == key } ?: PENDING
    }
}

enum class PriceBadge(val label: String) {
    MONTANDO("Montando referência"),
    BARATO("Barato"),
    NORMAL("Normal"),
    CARO("Caro")
}

object AisleOrder {
    val ALL = listOf(
        "Hortifruti",
        "Açougue",
        "Frios e Laticínios",
        "Padaria",
        "Mercearia",
        "Bebidas",
        "Congelados",
        "Limpeza",
        "Higiene",
        "Crianças",
        "Outros"
    )

    fun suggestAisle(name: String): String {
        val k = MercadoCalculo.normalizeKey(name)
        return when {
            listOf("banana", "maca", "laranja", "tomate", "batata", "cebola", "alho", "alface", "cenoura", "limao", "uva", "mamao", "abacate", "cheiro", "verdura", "fruta").any { k.contains(it) } -> "Hortifruti"
            listOf("carne", "frango", "bife", "picanha", "acem", "patinho", "costela", "linguica", "porco", "peixe", "file").any { k.contains(it) } -> "Açougue"
            listOf("leite", "queijo", "mussarela", "presunto", "manteiga", "requeijao", "iogurte", "danone", "margarina", "creme de leite").any { k.contains(it) } -> "Frios e Laticínios"
            listOf("pao", "bolo", "biscoito", "torrada", "croissant", "sonho", "rosca").any { k.contains(it) } -> "Padaria"
            listOf("toddy", "nescau", "arroz", "feijao", "macarrao", "oleo", "azeite", "acucar", "sal", "farinha", "cafe", "molho", "extrato", "aveia", "milho", "ervilha", "ovo", "achocolatado").any { k.contains(it) } -> "Mercearia"
            listOf("agua", "refrigerante", "suco", "cerveja", "coca", "guarana", "energetico", "cha", "vinho").any { k.contains(it) } -> "Bebidas"
            listOf("sorvete", "nuggets", "hamburguer", "pizza", "lasanha", "polpa", "batata frita", "acai").any { k.contains(it) } -> "Congelados"
            listOf("detergente", "sabao", "amaciante", "agua sanitaria", "candida", "desinfetante", "esponja", "bombril", "veja", "alcool", "saco de lixo").any { k.contains(it) } -> "Limpeza"
            listOf("papel higienico", "shampoo", "condicionador", "sabonete", "pasta de dente", "creme dental", "escova", "desodorante", "absorvente", "cotonete").any { k.contains(it) } -> "Higiene"
            listOf("fralda", "lenco umedecido", "pomada", "formula", "mamadeira", "papinha", "leite ninho").any { k.contains(it) } -> "Crianças"
            else -> "Outros"
        }
    }
}

data class CartItemCalc(
    val id: String,
    val quantity: Double,
    val toWeigh: Boolean,
    val status: ItemStatus,
    val unitPriceCents: Int?,
    val weightKg: Double?
)

data class CartSummary(
    val totalCents: Int,
    val pickedCount: Int,
    val totalCount: Int,
    val toWeighPendingCount: Int,
    val isPartial: Boolean
)

data class NormalizedPrice(
    val priceCents: Int,
    val unit: String // "kg", "L", or "un"
)

data class PriceEvaluation(
    val badge: PriceBadge,
    val diffPercent: Double? // null when < 3 records
)

object MercadoCalculo {
    private val ptBr = Locale("pt", "BR")
    private val currencyFormat: NumberFormat
        get() = NumberFormat.getCurrencyInstance(ptBr)

    fun formatCents(cents: Int): String = currencyFormat.format(cents / 100.0)

    fun normalizeKey(text: String): String {
        val noAccents = Normalizer.normalize(text.trim().lowercase(ptBr), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return noAccents.replace(Regex("\\s+"), " ").trim()
    }

    /** Parses user input like "12,90" or "1.234,56" into integer cents. */
    fun parseCents(input: String): Int? {
        val cleaned = input.trim()
            .replace("R$", "")
            .replace(" ", "")
            .replace(".", "")
            .replace(",", ".")
        if (cleaned.isEmpty()) return null
        val value = cleaned.toDoubleOrNull() ?: return null
        if (value < 0.0) return null
        return (value * 100.0).roundToInt()
    }

    /** Calculates normalized price per kg, L, or un. */
    fun normalizedPrice(
        unitPriceCents: Int,
        sizeValue: Double?,
        sizeUnit: String?,
        weightKg: Double? = null
    ): NormalizedPrice {
        // If weighed item with explicit weightKg, unitPriceCents is price per kg.
        if (weightKg != null && weightKg > 0.0) {
            return NormalizedPrice(unitPriceCents, "kg")
        }
        val value = sizeValue ?: return NormalizedPrice(unitPriceCents, "un")
        if (value <= 0.0) return NormalizedPrice(unitPriceCents, "un")
        val u = sizeUnit?.trim()?.lowercase(ptBr) ?: return NormalizedPrice(unitPriceCents, "un")
        return when (u) {
            "kg" -> NormalizedPrice((unitPriceCents / value).roundToInt(), "kg")
            "g" -> NormalizedPrice((unitPriceCents / (value / 1000.0)).roundToInt(), "kg")
            "l" -> NormalizedPrice((unitPriceCents / value).roundToInt(), "L")
            "ml" -> NormalizedPrice((unitPriceCents / (value / 1000.0)).roundToInt(), "L")
            else -> NormalizedPrice(unitPriceCents, "un")
        }
    }

    /**
     * Evaluates a candidate normalized price against historical normalized prices.
     * - < 3 historical records => MONTANDO ("montando referência")
     * - <= -10% vs average   => BARATO
     * - >= +10% vs average   => CARO
     * - between -10% & +10%  => NORMAL
     */
    fun evaluatePrice(candidateCents: Int, historyNormalizedCents: List<Int>): PriceEvaluation {
        if (historyNormalizedCents.size < 3) {
            return PriceEvaluation(PriceBadge.MONTANDO, null)
        }
        val avg = historyNormalizedCents.average()
        if (avg <= 0.0) return PriceEvaluation(PriceBadge.NORMAL, 0.0)
        val diffPct = ((candidateCents - avg) / avg) * 100.0
        val badge = when {
            diffPct <= -10.0 -> PriceBadge.BARATO
            diffPct >= 10.0 -> PriceBadge.CARO
            else -> PriceBadge.NORMAL
        }
        return PriceEvaluation(badge, diffPct)
    }

    /** Calculates item subtotal in cents. Returns null if price is missing or unweighed. */
    fun itemTotalCents(item: CartItemCalc): Int? {
        if (item.status != ItemStatus.PICKED) return null
        val unitPrice = item.unitPriceCents ?: return null
        if (item.toWeigh) {
            val w = item.weightKg ?: return null
            return (w * unitPrice).roundToInt()
        }
        return (item.quantity * unitPrice).roundToInt()
    }

    /** Calculates the live cart summary for Modo Mercado. */
    fun calculateCart(items: List<CartItemCalc>): CartSummary {
        var total = 0
        var picked = 0
        var toWeighPending = 0
        var isPartial = false

        for (item in items) {
            if (item.status == ItemStatus.PICKED) {
                picked++
                val sub = itemTotalCents(item)
                if (sub != null) {
                    total += sub
                } else {
                    isPartial = true
                }
            } else if (item.toWeigh) {
                toWeighPending++
            }
        }
        return CartSummary(
            totalCents = total,
            pickedCount = picked,
            totalCount = items.size,
            toWeighPendingCount = toWeighPending,
            isPartial = isPartial
        )
    }

    /** Explains difference between receipt total and cart total. */
    fun closingDifference(cartTotalCents: Int, receiptTotalCents: Int): Pair<Int, String> {
        val diff = receiptTotalCents - cartTotalCents
        val label = when {
            diff == 0 -> "Valor bateu exato com o carrinho."
            diff > 0 -> "+${formatCents(diff)} (itens a pesar, sacola ou ajuste no caixa)"
            else -> "-${formatCents(abs(diff))} (desconto no caixa ou ajuste)"
        }
        return diff to label
    }
}
