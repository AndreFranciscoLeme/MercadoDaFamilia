package com.lemefamilia.mercado.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.lemefamilia.mercado.data.ItemEntity
import com.lemefamilia.mercado.domain.AisleOrder
import com.lemefamilia.mercado.domain.MercadoCalculo
import com.lemefamilia.mercado.ui.MercadoUiState
import com.lemefamilia.mercado.ui.MercadoViewModel
import com.lemefamilia.mercado.ui.components.GlossyItemIcon
import com.lemefamilia.mercado.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaScreen(
    state: MercadoUiState,
    vm: MercadoViewModel,
    modifier: Modifier = Modifier
) {
    var showAddSheet by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ItemEntity?>(null) }
    var deletingItem by remember { mutableStateOf<ItemEntity?>(null) }

    val dupPrompt by vm.duplicatePrompt.collectAsState()

    val pendingItems = state.items.filter { it.status == "pending" || it.status == "not_found" }
    val acabouCount = pendingItems.count { it.priority == "acabou" }
    val acabandoCount = pendingItems.count { it.priority == "acabando" }
    val comprarCount = pendingItems.count { it.priority == "comprar" }

    val summaryParts = buildList {
        add("${pendingItems.size} ${if (pendingItems.size == 1) "item" else "itens"}")
        if (acabandoCount > 0) add("$acabandoCount acabando")
        if (acabouCount > 0) add("$acabouCount acabou")
    }

    val filtered = pendingItems.filter { item ->
        val matchesSearch = state.searchQuery.isBlank() ||
            MercadoCalculo.normalizeKey(item.name).contains(MercadoCalculo.normalizeKey(state.searchQuery))
        val matchesPriority = state.selectedPriorityFilter == null || item.priority == state.selectedPriorityFilter
        matchesSearch && matchesPriority
    }

    val favKeys = remember(state.favorites) { state.favorites.map { it.nameKey }.toSet() }

    val grouped = remember(filtered) {
        AisleOrder.ALL.mapNotNull { aisle ->
            val list = filtered.filter { it.category == aisle }
            if (list.isEmpty()) null else aisle to list
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Mercado", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Graphite)
                        Text("Mercado da Família", fontSize = 14.sp, color = MutedText)
                        Spacer(Modifier.height(4.dp))
                        Text(summaryParts.joinToString(" · "), fontSize = 13.sp, color = IosGreen, fontWeight = FontWeight.SemiBold)
                    }
                    // Overlapping A/F avatars — tap switches active user
                    Row(
                        modifier = Modifier.clickable { vm.switchUser() },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarChip("A", AndreGreen, active = state.activeUser == "André")
                        Spacer(Modifier.width(2.dp))
                        AvatarChip("F", FranciellyOrange, active = state.activeUser == "Francielly")
                    }
                }
            }

            // Search
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { vm.setSearch(it) },
                    placeholder = { Text("Buscar item na lista...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MutedText) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = GlassSurfaceStrong,
                        unfocusedContainerColor = GlassSurface,
                        focusedBorderColor = IosGreen,
                        unfocusedBorderColor = GlassBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Priority chips
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PriorityChip("Acabou ($acabouCount)", state.selectedPriorityFilter == "acabou", AlertRoseBg, AlertRoseText) {
                        vm.setPriorityFilter("acabou")
                    }
                    PriorityChip("Acabando ($acabandoCount)", state.selectedPriorityFilter == "acabando", AlertAmberBg, AlertAmberText) {
                        vm.setPriorityFilter("acabando")
                    }
                    PriorityChip("Comprar ($comprarCount)", state.selectedPriorityFilter == "comprar", IosGreenSoft, IosGreen) {
                        vm.setPriorityFilter("comprar")
                    }
                }
            }

            // Add button
            item {
                Button(
                    onClick = { showAddSheet = true },
                    colors = ButtonDefaults.buttonColors(containerColor = IosGreen),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Rounded.Add, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Adicionar item", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (grouped.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(GlassSurface)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Nenhum item pendente.", color = MutedText)
                    }
                }
            }

            grouped.forEach { (aisle, itemsInAisle) ->
                item(key = "hdr_$aisle") {
                    Text(
                        aisle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MutedText,
                        modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                    )
                }
                items(itemsInAisle, key = { it.id }) { item ->
                    ItemRowCard(
                        item = item,
                        isFavorite = favKeys.contains(item.nameKey),
                        onMinus = { vm.changeQuantity(item, -1.0) },
                        onPlus = { vm.changeQuantity(item, 1.0) },
                        onToggleFav = { vm.toggleFavorite(item) },
                        onEdit = { editingItem = item },
                        onDelete = { deletingItem = item }
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        AddOrEditItemSheet(
            initial = null,
            onDismiss = { showAddSheet = false },
            onSave = { name, qty, unit, brand, size, prio, cat, toWeigh ->
                vm.addItem(name, qty, unit, brand, size, prio, cat, toWeigh)
                showAddSheet = false
            }
        )
    }

    editingItem?.let { item ->
        AddOrEditItemSheet(
            initial = item,
            onDismiss = { editingItem = null },
            onSave = { name, qty, unit, brand, size, prio, cat, toWeigh ->
                vm.updateItem(
                    item.copy(
                        name = name,
                        quantity = qty,
                        unit = unit,
                        brand = brand,
                        sizeText = size,
                        priority = prio,
                        category = cat,
                        toWeigh = toWeigh
                    )
                )
                editingItem = null
            }
        )
    }

    deletingItem?.let { item ->
        AlertDialog(
            onDismissRequest = { deletingItem = null },
            title = { Text("Excluir ${item.name} da lista?") },
            text = { Text("Os favoritos e o histórico de preços não serão apagados.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteItem(item); deletingItem = null }) {
                    Text("Excluir", color = AlertRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingItem = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    dupPrompt?.let { prompt ->
        AlertDialog(
            onDismissRequest = { vm.dismissDuplicate() },
            title = { Text("Item já está na lista") },
            text = { Text("\"${prompt.existing.name}\" já está pendente. Deseja somar a quantidade?") },
            confirmButton = {
                TextButton(onClick = { vm.confirmSumDuplicate() }) {
                    Text("Somar", color = IosGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { vm.dismissDuplicate() }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun AvatarChip(initial: String, color: Color, active: Boolean) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(color)
            .border(if (active) 2.5.dp else 1.dp, if (active) Color.White else Color.Transparent, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(initial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
private fun PriorityChip(label: String, selected: Boolean, bg: Color, fg: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) fg else bg)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (selected) Color.White else fg)
    }
}

@Composable
private fun ItemRowCard(
    item: ItemEntity,
    isFavorite: Boolean,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onToggleFav: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val bgColor = when (item.priority) {
        "acabou" -> AlertRoseBg
        "acabando" -> AlertAmberBg
        else -> GlassSurfaceStrong
    }
    val badgeText = when (item.priority) {
        "acabou" -> "Acabou"
        "acabando" -> "Acabando"
        else -> "Comprar"
    }
    val badgeColor = when (item.priority) {
        "acabou" -> AlertRoseText
        "acabando" -> AlertAmberText
        else -> IosGreen
    }
    val subtitle = buildList {
        item.brand?.let { add(it) }
        item.sizeText?.let { add(it) }
        if (item.toWeigh) add("a pesar")
    }.joinToString(" · ")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlossyItemIcon(item.name, item.category)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Graphite)
                if (subtitle.isNotEmpty()) {
                    Text(subtitle, fontSize = 12.sp, color = MutedText)
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(badgeText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = badgeColor)
                    if (item.status == "not_found") {
                        Text("· não achei", fontSize = 11.sp, color = AlertRoseText, fontWeight = FontWeight.Bold)
                    }
                    Text("· ${item.addedBy}", fontSize = 11.sp, color = MutedText)
                }
            }
            IconButton(onClick = onToggleFav) {
                Icon(
                    if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Favorito",
                    tint = if (isFavorite) Color(0xFFF59E0B) else MutedText
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.85f))
            ) {
                IconButton(onClick = onMinus, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.Remove, null, modifier = Modifier.size(18.dp))
                }
                val qtyTxt = if (item.quantity % 1.0 == 0.0) item.quantity.toInt().toString() else item.quantity.toString()
                Text("$qtyTxt ${item.unit}", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 8.dp))
                IconButton(onClick = onPlus, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                }
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Editar", tint = Graphite)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Excluir", tint = AlertRed)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddOrEditItemSheet(
    initial: ItemEntity?,
    onDismiss: () -> Unit,
    onSave: (String, Double, String, String?, String?, String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var qtyText by remember { mutableStateOf((initial?.quantity ?: 1.0).let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }) }
    var unit by remember { mutableStateOf(initial?.unit ?: "un") }
    var brand by remember { mutableStateOf(initial?.brand ?: "") }
    var sizeText by remember { mutableStateOf(initial?.sizeText ?: "") }
    var priority by remember { mutableStateOf(initial?.priority ?: "comprar") }
    var category by remember { mutableStateOf(initial?.category ?: "") }
    var toWeigh by remember { mutableStateOf(initial?.toWeigh ?: false) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(if (initial == null) "Novo item" else "Editar item", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (initial == null && category.isBlank()) {
                        category = AisleOrder.suggestAisle(it)
                    }
                },
                label = { Text("Nome *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = { Text("Qtd") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unidade") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Marca") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sizeText,
                    onValueChange = { sizeText = it },
                    label = { Text("Tamanho (ex: 1,8 kg)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("acabou" to "Acabou", "acabando" to "Acabando", "comprar" to "Comprar").forEach { (k, lbl) ->
                    FilterChip(
                        selected = priority == k,
                        onClick = { priority = k },
                        label = { Text(lbl) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("A pesar (hortifruti / açougue)")
                Switch(checked = toWeigh, onCheckedChange = { toWeigh = it })
            }
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val qty = qtyText.replace(",", ".").toDoubleOrNull() ?: 1.0
                        onSave(name, qty, unit, brand.ifBlank { null }, sizeText.ifBlank { null }, priority, category.ifBlank { AisleOrder.suggestAisle(name) }, toWeigh)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = IosGreen),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Salvar", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
