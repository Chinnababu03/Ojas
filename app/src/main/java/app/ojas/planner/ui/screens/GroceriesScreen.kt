package app.ojas.planner.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.domain.model.GroceryCategory
import app.ojas.planner.domain.util.IndianFormat
import app.ojas.planner.ui.components.OjasIcon
import app.ojas.planner.ui.components.OjasLiquidIcon
import app.ojas.planner.ui.state.OjasUiState
import app.ojas.planner.ui.state.OjasViewModel
import app.ojas.planner.ui.theme.LiquidGlassCard
import app.ojas.planner.ui.theme.LocalOjasColors
import app.ojas.planner.ui.theme.OjasGlassButton
import app.ojas.planner.ui.theme.OjasGlassTextField
import app.ojas.planner.ui.theme.OjasSegmentedPill

private enum class GroceryTab { SHOPPING, PANTRY }

@Composable
fun GroceriesScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    var tab by remember { mutableStateOf(GroceryTab.SHOPPING) }
    var itemDraft by remember { mutableStateOf("") }
    var qtyDraft by remember { mutableStateOf("") }

    val shopping = state.groceries.filter { !it.inPantry }
    val pantry = state.groceries.filter { it.inPantry }
    val activeList = if (tab == GroceryTab.SHOPPING) shopping else pantry

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OjasLiquidIcon(
                    icon = if (tab == GroceryTab.SHOPPING) OjasIcon.SHOPPING_BASKET else OjasIcon.MOVE_TO_PANTRY,
                    size = 34.dp,
                )
                Column {
                    Text("Groceries & Pantry", fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Medium, color = c.ink)
                    Text("Auto-tracks Indian shelf-life expiry (Milk +3d · Paneer +5d · Greens +4d)", fontSize = 11.sp, color = c.inkMuted)
                }
            }
        }

        item {
            OjasSegmentedPill(
                options = listOf(
                    GroceryTab.SHOPPING to "Shopping (${shopping.size})",
                    GroceryTab.PANTRY to "Pantry (${pantry.size})",
                ),
                selected = tab,
                onSelect = { tab = it },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            LiquidGlassCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OjasGlassTextField(
                        value = itemDraft,
                        onValueChange = { itemDraft = it },
                        placeholder = "Add item (e.g. Amul Curd)…",
                        modifier = Modifier.weight(1f),
                    )
                    OjasGlassTextField(
                        value = qtyDraft,
                        onValueChange = { qtyDraft = it.take(16) },
                        placeholder = "Qty",
                        modifier = Modifier.width(74.dp),
                    )
                    OjasGlassButton(
                        onClick = {
                            if (itemDraft.isNotBlank()) {
                                vm.addGrocery(itemDraft, qtyDraft, GroceryCategory.STAPLES, tab == GroceryTab.PANTRY, "")
                                itemDraft = ""
                                qtyDraft = ""
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 12.dp),
                    ) { Icon(Icons.Rounded.Add, "Add", tint = c.onAccent, modifier = Modifier.size(18.dp)) }
                }
            }
        }

        item {
            LiquidGlassCard {
                if (activeList.isEmpty()) {
                    Text(
                        if (tab == GroceryTab.SHOPPING) "Shopping list is clear." else "Pantry is empty — move bought items here to track expiry.",
                        fontSize = 12.sp,
                        color = c.inkMuted,
                    )
                }
                activeList.forEach { g ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { vm.toggleGrocery(g) }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (tab == GroceryTab.SHOPPING) {
                            CheckCircle(checked = g.checked)
                            Spacer(Modifier.width(10.dp))
                        } else {
                            val catIcon = when (g.category) {
                                GroceryCategory.DAIRY -> OjasIcon.DAIRY_COLD
                                GroceryCategory.VEGETABLES -> OjasIcon.FRESH_PRODUCE
                                else -> OjasIcon.MOVE_TO_PANTRY
                            }
                            OjasLiquidIcon(icon = catIcon, size = 24.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = if (g.quantity.isNotBlank()) "${g.label} · ${g.quantity}" else g.label,
                                fontSize = 14.sp,
                                color = if (g.checked) c.inkMuted else c.ink,
                                textDecoration = if (g.checked) TextDecoration.LineThrough else null,
                            )
                            val expText = if (g.expiryDate.isNotBlank()) " · Exp ${IndianFormat.formatDdMmYyyy(g.expiryDate)}" else ""
                            Text("${g.category.label}$expText", fontSize = 11.sp, color = c.inkMuted)
                        }
                        if (tab == GroceryTab.SHOPPING) {
                            SmallPillButton("To Pantry", highlighted = false) { vm.moveGroceryToPantry(g) }
                        }
                        IconButton(onClick = { vm.deleteGrocery(g.id) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
