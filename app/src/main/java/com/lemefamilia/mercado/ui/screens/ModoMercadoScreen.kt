package com.lemefamilia.mercado.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lemefamilia.mercado.data.ItemEntity
import com.lemefamilia.mercado.domain.CartItemCalc
import com.lemefamilia.mercado.domain.ItemStatus
import com.lemefamilia.mercado.domain.MercadoCalculo
import com.lemefamilia.mercado.domain.PriceBadge
import com.lemefamilia.mercado.ui.MercadoUiState
import com.lemefamilia.mercado.ui.MercadoViewModel
import com.lemefamilia.mercado.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun ModoMercadoScreen(
    state: MercadoUiState,
    vm: MercadoViewModel,
    modifier: Modifier = Modifier
) {
    var priceTarget by remember { mutableStateOf<ItemEntity?>(null) }
    var showCloseSheet by remember { mutableStateOf(false) }
    var showStartDialog by remember { mutableStateOf(false) }

    val cartSummary = remember(state.items) {
        MercadoCalculo.calculateCart(
            state.items.map {
                CartItemCalc(
                    id = it.id,
                    quantity = it.quantity,
                    toWeigh = it.toWeigh,
                    status = ItemStatus.fromKey(it.status),
                    unitPriceCents = it.unitPriceCents,
                    weightKg = it.weightKg
                )
            }
        )
    }

    val enteredNow = state.items.filter { it.addedDuringSession && it.status == "pending" }
    val remaining = state.items.filter { !it.addedDuringSession && it.status != "picked" }
    val picked = state.items.filter { it.status == "picked" }

    Column(modifier = modifier.fillMaxSize()) {
        // Sticky Cart Total Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(GlassSurfaceStrong)
                .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total no carrinho", fontSize = 12.sp, color = MutedText)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                MercadoCalculo.formatCents(cartSummary.totalCents),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Graphite
                            )
                            if (cartSummary.isPartial) {
                                Spacer(Modifier.width(6.dp))
                                Text("(parcial)", fontSize = 12.sp, color = AlertAmberText, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            "${cartSummary.pickedCount} de ${cartSummary.totalCount} pegos",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = IosGreen
                        )
                    }
                    // Progress ring around cart icon
                    val progress = if (cartSummary.totalCount == 0) 0f else cartSummary.pickedCount.toFloat() / cartSummary.totalCount
                    Box(modifier = Modifier.size(58.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = IosGreenSoft,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = IosGreen,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Icon(Icons.Rounded.ShoppingCart, null, tint = IosGreen)
                    }
                }
                Spacer(Modifier.height(8.dp))
                val progressVal = if (cartSummary.totalCount == 0) 0f else cartSummary.pickedCount.toFloat() / cartSummary.totalCount
                LinearProgressIndicator(
                    progress = { progressVal },
                    color = IosGreen,
                    trackColor = IosGreenSoft,
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50))
                )
                if (cartSummary.toWeighPendingCount > 0) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${cartSummary.toWeighPendingCount} a pesar — fora da conta",
                        fontSize = 12.sp,
                        color = AlertAmberText,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.activeSession == null) {
                        Button(
                            onClick = { showStartDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = IosGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Começar compra", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { showCloseSheet = true },
                            colors = ButtonDefaults.buttonColors(containerColor = IosGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Fechar compra", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (enteredNow.isNotEmpty()) {
                item {
                    Text("Entrou agora", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AlertAmberText)
                }
                items(enteredNow, key = { "new_${it.id}" }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(AlertAmberBg)
                            .border(1.dp, AlertAmberText.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Entrou agora · ${item.addedBy}", fontSize = 11.sp, color = AlertAmberText, fontWeight = FontWeight.Bold)
                            Text(item.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                        TextButton(onClick = { vm.markAddedDuringSessionSeen(item) }) {
                            Text("Visto", color = IosGreen, fontWeight = FontWeight.Bold)
                        }
                        Checkbox(checked = false, onCheckedChange = { priceTarget = item })
                    }
                }
            }

            items(remaining, key = { it.id }) { item ->
                MarketRow(item = item, onTap = { priceTarget = item })
            }

            if (picked.isNotEmpty()) {
                item {
                    Text("Pegos (${picked.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MutedText, modifier = Modifier.padding(top = 8.dp))
                }
                items(picked, key = { it.id }) { item ->
                    MarketRow(item = item, onTap = { vm.unpickItem(item) })
                }
            }
        }
    }

    priceTarget?.let { item ->
        val history = state.purchaseItems
            .filter { it.nameKey == item.nameKey }
            .map { it.normalizedPriceCents }
        val lastPaid = history.lastOrNull()
        QuickPriceSheet(
            item = item,
            lastPaidCents = lastPaid,
            historyNormalized = history,
            onDismiss = { priceTarget = null },
            onConfirm = { cents, weightKg ->
                vm.pickItem(item, cents, weightKg)
                priceTarget = null
            },
            onSkip = {
                vm.pickItem(item, null, null)
                priceTarget = null
            },
            onNotFound = {
                vm.markNotFound(item)
                priceTarget = null
            }
        )
    }

    if (showStartDialog) {
        val marketNames = state.markets.map { it.name }.ifEmpty { listOf("Supermercado Sampaio", "Supermercado Piracicaba", "Supermercado Lane") }
        var chosen by remember { mutableStateOf(marketNames.first()) }
        AlertDialog(
            onDismissRequest = { showStartDialog = false },
            title = { Text("Começar compra") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    marketNames.forEach { m ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { chosen = m }.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = chosen == m, onClick = { chosen = m })
                            Text(m)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.startSession(chosen); showStartDialog = false }) {
                    Text("Iniciar", color = IosGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showCloseSheet) {
        ClosePurchaseSheet(
            defaultMarket = state.activeSession?.marketName ?: "Supermercado Sampaio",
            cartTotalCents = cartSummary.totalCents,
            onDismiss = { showCloseSheet = false },
            onConfirm = { market, receiptCents ->
                vm.closePurchase(market, receiptCents)
                showCloseSheet = false
            }
        )
    }
}

@Composable
private fun MarketRow(item: ItemEntity, onTap: () -> Unit) {
    val isPicked = item.status == "picked"
    val sub = item.unitPriceCents?.let { price ->
        if (item.toWeigh && item.weightKg != null) {
            MercadoCalculo.formatCents((item.weightKg * price).roundToInt())
        } else if (!item.toWeigh) {
            MercadoCalculo.formatCents((item.quantity * price).roundToInt())
        } else null
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isPicked) GlassSurface else GlassSurfaceStrong)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .clickable { onTap() }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (isPicked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (isPicked) IosGreen else MutedText
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                item.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                textDecoration = if (isPicked) TextDecoration.LineThrough else TextDecoration.None,
                color = if (isPicked) MutedText else Graphite
            )
            val meta = buildList {
                add("${if (item.quantity % 1.0 == 0.0) item.quantity.toInt() else item.quantity} ${item.unit}")
                if (item.toWeigh) add("a pesar")
                if (item.status == "not_found") add("não achei")
            }.joinToString(" · ")
            Text(meta, fontSize = 12.sp, color = if (item.status == "not_found") AlertRoseText else MutedText)
        }
        Text(
            sub ?: if (isPicked) "sem preço" else "",
            fontWeight = FontWeight.Bold,
            color = if (sub != null) Graphite else AlertAmberText,
            fontSize = 14.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickPriceSheet(
    item: ItemEntity,
    lastPaidCents: Int?,
    historyNormalized: List<Int>,
    onDismiss: () -> Unit,
    onConfirm: (Int?, Double?) -> Unit,
    onSkip: () -> Unit,
    onNotFound: () -> Unit
) {
    var priceText by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var showExpensiveWarning by remember { mutableStateOf<Pair<Double, Pair<Int, Double?>>?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(item.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (lastPaidCents != null) {
                Text("Último preço pago (referência): ${MercadoCalculo.formatCents(lastPaidCents)}", fontSize = 13.sp, color = MutedText)
            }
            if (item.toWeigh) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Peso (kg) — opcional") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text(if (item.toWeigh) "Preço por kg (R$)" else "Preço unitário (R$)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val cents = MercadoCalculo.parseCents(priceText)
                    val wKg = weightText.replace(",", ".").toDoubleOrNull()
                    if (cents == null) {
                        onSkip()
                        return@Button
                    }
                    val norm = MercadoCalculo.normalizedPrice(cents, item.sizeValue, item.sizeUnit, wKg)
                    val eval = MercadoCalculo.evaluatePrice(norm.priceCents, historyNormalized)
                    if (eval.badge == PriceBadge.CARO && eval.diffPercent != null) {
                        showExpensiveWarning = eval.diffPercent to (cents to wKg)
                    } else {
                        onConfirm(cents, wKg)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = IosGreen),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Confirmar", fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onSkip, modifier = Modifier.weight(1f)) {
                    Text("Pular preço")
                }
                OutlinedButton(onClick = onNotFound, modifier = Modifier.weight(1f)) {
                    Text("Não achei", color = AlertRed)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    showExpensiveWarning?.let { (pct, payload) ->
        AlertDialog(
            onDismissRequest = { showExpensiveWarning = null },
            title = { Text("${pct.roundToInt()}% acima da sua média") },
            text = { Text("Esse preço está bem acima do seu histórico. Leva mesmo?") },
            confirmButton = {
                TextButton(onClick = {
                    showExpensiveWarning = null
                    onConfirm(payload.first, payload.second)
                }) { Text("Levar mesmo", color = AlertAmberText, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showExpensiveWarning = null; onNotFound() }) { Text("Não achei", color = AlertRed) }
                    TextButton(onClick = { showExpensiveWarning = null }) { Text("Corrigir preço") }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClosePurchaseSheet(
    defaultMarket: String,
    cartTotalCents: Int,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var market by remember { mutableStateOf(defaultMarket) }
    var receiptText by remember { mutableStateOf("") }
    val parsedReceipt = MercadoCalculo.parseCents(receiptText) ?: cartTotalCents
    val (_, explanation) = MercadoCalculo.closingDifference(cartTotalCents, parsedReceipt)

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Fechar compra", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = market, onValueChange = { market = it }, label = { Text("Mercado") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("Total no carrinho: ${MercadoCalculo.formatCents(cartTotalCents)}", fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = receiptText,
                onValueChange = { receiptText = it },
                label = { Text("Total da nota (R$)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text(explanation, fontSize = 13.sp, color = MutedText)
            Button(
                onClick = { onConfirm(market, parsedReceipt) },
                colors = ButtonDefaults.buttonColors(containerColor = IosGreen),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Confirmar fechamento", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
