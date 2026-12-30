package com.lemefamilia.mercado

import com.lemefamilia.mercado.domain.CartItemCalc
import com.lemefamilia.mercado.domain.ItemStatus
import com.lemefamilia.mercado.domain.MercadoCalculo
import com.lemefamilia.mercado.domain.PriceBadge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MercadoCalculoTest {

    @Test
    fun `formatCents formats pt-BR currency`() {
        assertEquals("R$ 1.234,56", MercadoCalculo.formatCents(123456))
        assertEquals("R$ 0,00", MercadoCalculo.formatCents(0))
    }

    @Test
    fun `normalizedPrice calculates kg, L and un`() {
        // 500 g at R$ 10,00 => R$ 20,00/kg
        val g = MercadoCalculo.normalizedPrice(1000, 500.0, "g")
        assertEquals(2000, g.priceCents)
        assertEquals("kg", g.unit)

        // 1,8 kg at R$ 36,00 => R$ 20,00/kg
        val kg = MercadoCalculo.normalizedPrice(3600, 1.8, "kg")
        assertEquals(2000, kg.priceCents)
        assertEquals("kg", kg.unit)

        // 500 ml at R$ 5,00 => R$ 10,00/L
        val ml = MercadoCalculo.normalizedPrice(500, 500.0, "ml")
        assertEquals(1000, ml.priceCents)
        assertEquals("L", ml.unit)

        // No size => per unit
        val un = MercadoCalculo.normalizedPrice(799, null, null)
        assertEquals(799, un.priceCents)
        assertEquals("un", un.unit)
    }

    @Test
    fun `evaluatePrice requires 3 records and respects 10 percent thresholds`() {
        // 2 records => montando referência
        val two = MercadoCalculo.evaluatePrice(1000, listOf(1000, 1000))
        assertEquals(PriceBadge.MONTANDO, two.badge)
        assertNull(two.diffPercent)

        // 3 records avg = 1000
        val cheap = MercadoCalculo.evaluatePrice(900, listOf(1000, 1000, 1000))
        assertEquals(PriceBadge.BARATO, cheap.badge)

        val normal = MercadoCalculo.evaluatePrice(1050, listOf(1000, 1000, 1000))
        assertEquals(PriceBadge.NORMAL, normal.badge)

        val expensive = MercadoCalculo.evaluatePrice(1100, listOf(1000, 1000, 1000))
        assertEquals(PriceBadge.CARO, expensive.badge)
    }

    @Test
    fun `calculateCart excludes unweighed items and flags partial when skipped`() {
        val items = listOf(
            CartItemCalc("1", quantity = 2.0, toWeigh = false, status = ItemStatus.PICKED, unitPriceCents = 1000, weightKg = null),
            CartItemCalc("2", quantity = 1.0, toWeigh = true, status = ItemStatus.PENDING, unitPriceCents = null, weightKg = null),
            CartItemCalc("3", quantity = 1.0, toWeigh = false, status = ItemStatus.PICKED, unitPriceCents = null, weightKg = null)
        )
        val summary = MercadoCalculo.calculateCart(items)
        assertEquals(2000, summary.totalCents)
        assertEquals(2, summary.pickedCount)
        assertEquals(3, summary.totalCount)
        assertEquals(1, summary.toWeighPendingCount)
        assertTrue(summary.isPartial)
    }

    @Test
    fun `calculateCart includes weighed item once weight and price are set`() {
        val items = listOf(
            CartItemCalc("1", quantity = 1.0, toWeigh = true, status = ItemStatus.PICKED, unitPriceCents = 4000, weightKg = 0.5)
        )
        val summary = MercadoCalculo.calculateCart(items)
        assertEquals(2000, summary.totalCents)
        assertEquals(0, summary.toWeighPendingCount)
        assertFalse(summary.isPartial)
    }

    @Test
    fun `closingDifference explains positive, negative and exact match`() {
        val (d0, l0) = MercadoCalculo.closingDifference(5000, 5000)
        assertEquals(0, d0)
        assertTrue(l0.contains("exato"))

        val (dp, lp) = MercadoCalculo.closingDifference(5000, 6200)
        assertEquals(1200, dp)
        assertTrue(lp.startsWith("+"))

        val (dn, ln) = MercadoCalculo.closingDifference(5000, 4500)
        assertEquals(-500, dn)
        assertTrue(ln.startsWith("-"))
    }
}
