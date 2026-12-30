package com.lemefamilia.mercado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lemefamilia.mercado.ui.MercadoViewModel
import com.lemefamilia.mercado.ui.screens.*
import com.lemefamilia.mercado.ui.theme.*

enum class MercadoTab(val label: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    LISTA("Lista", Icons.Outlined.Checklist, Icons.Rounded.Checklist),
    MERCADO("Mercado", Icons.Outlined.ShoppingCart, Icons.Rounded.ShoppingCart),
    FREQUENTES("Frequentes", Icons.Outlined.StarBorder, Icons.Rounded.Star),
    PRECOS("Preços", Icons.Outlined.LocalOffer, Icons.Rounded.LocalOffer),
    HISTORICO("Histórico", Icons.Outlined.History, Icons.Rounded.History)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as MercadoApp
        setContent {
            MercadoTheme {
                val vm: MercadoViewModel = viewModel(factory = MercadoViewModel.Factory(app.database.dao()))
                val state by vm.uiState.collectAsState()
                var currentTab by remember { mutableStateOf(MercadoTab.LISTA) }

                Box(modifier = Modifier.fillMaxSize().background(GlassBg)) {
                    // Pastel soft-glass background glows (mint, peach, baby blue)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(color = PastelMint, radius = size.width * 0.55f, center = Offset(size.width * 0.1f, size.height * 0.08f))
                        drawCircle(color = PastelPeach, radius = size.width * 0.45f, center = Offset(size.width * 0.92f, size.height * 0.22f))
                        drawCircle(color = PastelBlue, radius = size.width * 0.55f, center = Offset(size.width * 0.5f, size.height * 0.88f))
                    }

                    // Active Tab Content
                    when (currentTab) {
                        MercadoTab.LISTA -> ListaScreen(state, vm, Modifier.fillMaxSize().statusBarsPadding())
                        MercadoTab.MERCADO -> ModoMercadoScreen(state, vm, Modifier.fillMaxSize().statusBarsPadding())
                        MercadoTab.FREQUENTES -> FrequentesScreen(state, vm, Modifier.fillMaxSize().statusBarsPadding())
                        MercadoTab.PRECOS -> PrecosScreen(state, Modifier.fillMaxSize().statusBarsPadding())
                        MercadoTab.HISTORICO -> HistoricoScreen(state, vm, Modifier.fillMaxSize().statusBarsPadding())
                    }

                    // Floating Glass Pill Bottom Bar (5 equal icons, green-mint pill on selected)
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .fillMaxWidth()
                            .shadow(16.dp, RoundedCornerShape(32.dp), ambientColor = Color.Black.copy(alpha = 0.08f))
                            .clip(RoundedCornerShape(32.dp))
                            .background(GlassSurfaceStrong)
                            .border(1.dp, GlassBorder, RoundedCornerShape(32.dp))
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MercadoTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(if (selected) IosGreenSoft else Color.Transparent)
                                    .clickable { currentTab = tab }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (selected) IosGreen else Graphite.copy(alpha = 0.7f),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    tab.label,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) IosGreen else Graphite.copy(alpha = 0.7f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
