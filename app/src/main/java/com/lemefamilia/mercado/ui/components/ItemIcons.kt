package com.lemefamilia.mercado.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BabyChangingStation
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.Soap
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.lemefamilia.mercado.domain.MercadoCalculo

data class ItemIconSpec(val icon: ImageVector, val topColor: Color, val bottomColor: Color)

fun resolveItemIcon(name: String, category: String): ItemIconSpec {
    val k = MercadoCalculo.normalizeKey(name)
    return when {
        k.contains("toddy") || k.contains("nescau") || k.contains("achocolatado") ->
            ItemIconSpec(Icons.Rounded.LocalCafe, Color(0xFFB45309), Color(0xFF78350F))
        k.contains("cafe") ->
            ItemIconSpec(Icons.Rounded.Coffee, Color(0xFF78350F), Color(0xFF451A03))
        k.contains("leite") ->
            ItemIconSpec(Icons.Rounded.LocalDrink, Color(0xFF38BDF8), Color(0xFF0284C7))
        k.contains("ovo") ->
            ItemIconSpec(Icons.Rounded.Egg, Color(0xFFFBBF24), Color(0xFFD97706))
        k.contains("banana") || k.contains("fruta") || k.contains("maca") ->
            ItemIconSpec(Icons.Rounded.Eco, Color(0xFFFACC15), Color(0xFFCA8A04))
        k.contains("carne") || k.contains("frango") || k.contains("bife") ->
            ItemIconSpec(Icons.Rounded.SetMeal, Color(0xFFF87171), Color(0xFFDC2626))
        k.contains("pao") || k.contains("bolo") ->
            ItemIconSpec(Icons.Rounded.BakeryDining, Color(0xFFFBBF24), Color(0xFFB45309))
        k.contains("detergente") || k.contains("sabao") ->
            ItemIconSpec(Icons.Rounded.CleaningServices, Color(0xFF2DD4BF), Color(0xFF0D9488))
        k.contains("papel higienico") || k.contains("sabonete") || k.contains("shampoo") ->
            ItemIconSpec(Icons.Rounded.Soap, Color(0xFF60A5FA), Color(0xFF2563EB))
        k.contains("fralda") ->
            ItemIconSpec(Icons.Rounded.BabyChangingStation, Color(0xFFF472B6), Color(0xFFDB2777))
        k.contains("arroz") || k.contains("feijao") ->
            ItemIconSpec(Icons.Rounded.Inventory2, Color(0xFF34D399), Color(0xFF059669))
        else -> when (category) {
            "Hortifruti" -> ItemIconSpec(Icons.Rounded.Eco, Color(0xFF4ADE80), Color(0xFF16A34A))
            "Açougue" -> ItemIconSpec(Icons.Rounded.SetMeal, Color(0xFFF87171), Color(0xFFDC2626))
            "Frios e Laticínios" -> ItemIconSpec(Icons.Rounded.Kitchen, Color(0xFF38BDF8), Color(0xFF0284C7))
            "Padaria" -> ItemIconSpec(Icons.Rounded.BakeryDining, Color(0xFFFBBF24), Color(0xFFD97706))
            "Bebidas" -> ItemIconSpec(Icons.Rounded.LocalDrink, Color(0xFF60A5FA), Color(0xFF2563EB))
            "Congelados" -> ItemIconSpec(Icons.Rounded.Icecream, Color(0xFF67E8F9), Color(0xFF0891B2))
            "Limpeza" -> ItemIconSpec(Icons.Rounded.CleaningServices, Color(0xFF2DD4BF), Color(0xFF0D9488))
            "Higiene" -> ItemIconSpec(Icons.Rounded.Soap, Color(0xFF818CF8), Color(0xFF4F46E5))
            "Crianças" -> ItemIconSpec(Icons.Rounded.BabyChangingStation, Color(0xFFF472B6), Color(0xFFDB2777))
            else -> ItemIconSpec(Icons.Rounded.Restaurant, Color(0xFFFB923C), Color(0xFFEA580C))
        }
    }
}

@Composable
fun GlossyItemIcon(name: String, category: String, modifier: Modifier = Modifier) {
    val spec = resolveItemIcon(name, category)
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(spec.topColor, spec.bottomColor)))
            .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = spec.icon,
            contentDescription = name,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}
