package com.lemefamilia.mercado.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lemefamilia.mercado.domain.MercadoCalculo
import com.lemefamilia.mercado.domain.PriceBadge
import com.lemefamilia.mercado.ui.MercadoUiState
import com.lemefamilia.mercado.ui.MercadoViewModel
import com.lemefamilia.mercado.ui.components.GlossyItemIcon
import com.lemefamilia.mercado.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FrequentesScreen(state: MercadoUiState, vm: MercadoViewModel, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Frequentes", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Graphite)
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = { vm.repeatLastPurchase() },
                colors = ButtonDefaults.buttonColors(containerColor = IosGreen),
                shape = RoundedCornerShape(14.dp),
                enabled = state.purchases.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.Replay, null)
                Spacer(Modifier.width(8.dp))
                Text("Repetir última compra", fontWeight = FontWeight.Bold)
            }
        }
        if (state.favorites.isEmpty()) {
            item {
                GlassInfoCard("Nenhum favorito ainda. Toque na estrela de um item na Lista para favoritar.")
            }
        } else {
            items(state.favorites, key = { it.id }) { fav ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassSurfaceStrong)
                        .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlossyItemIcon(fav.name, fav.category)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(fav.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        val meta = listOfNotNull(fav.brand, fav.sizeText).joinToString(" · ")
                        if (meta.isNotEmpty()) Text(meta, fontSize = 12.sp, color = MutedText)
                    }
                    IconButton(onClick = { vm.addFromFavorite(fav) }) {
                        Icon(Icons.Rounded.AddCircle, contentDescription = "Adicionar", tint = IosGreen)
                    }
                }
            }
        }
    }
}

@Composable
fun PrecosScreen(state: MercadoUiState, modifier: Modifier = Modifier) {
    val grouped = remember(state.purchaseItems) {
        state.purchaseItems.groupBy { it.nameKey }.entries.toList()
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Preços", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Graphite)
            Text("Comparação normalizada (R$/kg, R$/L ou R$/un)", fontSize = 13.sp, color = MutedText)
        }
        if (grouped.isEmpty()) {
            item {
                GlassInfoCard("Nenhum preço registrado ainda. Feche uma compra no Modo Mercado para começar sua referência.")
            }
        } else {
            items(grouped, key = { it.key }) { (_, records) ->
                val latest = records.last()
                val historyPrices = records.map { it.normalizedPriceCents }
                val eval = MercadoCalculo.evaluatePrice(latest.normalizedPriceCents, historyPrices)
                val (badgeBg, badgeFg) = when (eval.badge) {
                    PriceBadge.BARATO -> IosGreenSoft to IosGreen
                    PriceBadge.CARO -> AlertRoseBg to AlertRoseText
                    PriceBadge.NORMAL -> AlertAmberBg to AlertAmberText
                    PriceBadge.MONTANDO -> Color(0xFFF3F4F6) to MutedText
                }
                val minPrice = historyPrices.minOrNull() ?: latest.normalizedPriceCents
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(GlassSurfaceStrong)
                        .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(latest.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(badgeBg)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(eval.badge.label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = badgeFg)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Último: ${MercadoCalculo.formatCents(latest.normalizedPriceCents)}/${latest.normalizedUnit} · Menor: ${MercadoCalculo.formatCents(minPrice)}/${latest.normalizedUnit}",
                        fontSize = 13.sp,
                        color = Graphite
                    )
                    Text("${records.size} ${if (records.size == 1) "registro" else "registros"}", fontSize = 12.sp, color = MutedText)
                }
            }
        }
    }
}

@Composable
fun HistoricoScreen(state: MercadoUiState, vm: MercadoViewModel, modifier: Modifier = Modifier) {
    val dateFmt = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")) }
    var deleteId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Histórico", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Graphite)
            Text("Compras fechadas", fontSize = 13.sp, color = MutedText)
        }
        if (state.purchases.isEmpty()) {
            item { GlassInfoCard("Nenhuma compra fechada ainda.") }
        } else {
            items(state.purchases, key = { it.id }) { p ->
                val (_, diffText) = MercadoCalculo.closingDifference(p.cartTotalCents, p.receiptTotalCents)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(GlassSurfaceStrong)
                        .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(p.marketName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(dateFmt.format(Date(p.purchasedAt)), fontSize = 12.sp, color = MutedText)
                        }
                        IconButton(onClick = { deleteId = p.id }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Excluir compra", tint = AlertRed)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Nota: ${MercadoCalculo.formatCents(p.receiptTotalCents)} · Carrinho: ${MercadoCalculo.formatCents(p.cartTotalCents)}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(diffText, fontSize = 12.sp, color = MutedText)
                }
            }
        }
    }

    deleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text("Excluir compra?") },
            text = { Text("Os registros de preço gerados por ela também serão removidos.") },
            confirmButton = {
                TextButton(onClick = { vm.deletePurchase(id); deleteId = null }) {
                    Text("Excluir", color = AlertRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteId = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun GlassInfoCard(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(GlassSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Text(text, color = MutedText, fontSize = 14.sp)
    }
}
