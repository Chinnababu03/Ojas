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
import app.ojas.planner.domain.model.CareGroup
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

private enum class CareTab { ROUTINE, PRODUCTS }

@Composable
fun CareScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    var tab by remember { mutableStateOf(CareTab.ROUTINE) }
    var newStepTitle by remember { mutableStateOf("") }
    var stepGroup by remember { mutableStateOf(CareGroup.MORNING) }

    var prodName by remember { mutableStateOf("") }
    var prodCategory by remember { mutableStateOf("Skincare") }
    var prodExpiry by remember { mutableStateOf("") }
    var prodStock by remember { mutableStateOf("") }

    val today = state.todayIso

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Care", fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Medium, color = c.ink)
                Text("Skin, hair routines & medicine shelf", fontSize = 12.sp, color = c.inkMuted)
            }
        }

        item {
            OjasSegmentedPill(
                options = listOf(
                    CareTab.ROUTINE to "Routine",
                    CareTab.PRODUCTS to "Products (${state.careProducts.size})",
                ),
                selected = tab,
                onSelect = { tab = it },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (tab == CareTab.ROUTINE) {
            CareGroup.entries.forEach { group ->
                item {
                    val steps = state.careSteps.filter { it.group == group }
                    val groupIcon = when (group) {
                        CareGroup.MORNING -> OjasIcon.MORNING_SKIN
                        CareGroup.NIGHT -> OjasIcon.NIGHT_SERUM
                        CareGroup.HAIR -> OjasIcon.HAIR_SCALP
                    }
                    LiquidGlassCard {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OjasLiquidIcon(icon = groupIcon, size = 26.dp)
                                Text(group.label, fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                            }
                            Text("${steps.count { it.completedDate == today }}/${steps.size}", fontSize = 12.sp, color = c.inkMuted)
                        }
                        Spacer(Modifier.height(8.dp))
                        if (steps.isEmpty()) {
                            Text("No steps added yet.", fontSize = 12.sp, color = c.inkMuted)
                        }
                        steps.forEach { step ->
                            val done = step.completedDate == today
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { vm.toggleCareStep(step, today) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CheckCircle(checked = done)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    step.title,
                                    fontSize = 14.sp,
                                    color = if (done) c.inkMuted else c.ink,
                                    textDecoration = if (done) TextDecoration.LineThrough else null,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(onClick = { vm.deleteCareStep(step.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                LiquidGlassCard {
                    Text("Add routine step", fontFamily = FontFamily.Serif, fontSize = 17.sp, color = c.ink)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CareGroup.entries.forEach { g ->
                            SmallPillButton(g.label, highlighted = stepGroup == g) { stepGroup = g }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OjasGlassTextField(
                            value = newStepTitle,
                            onValueChange = { newStepTitle = it },
                            placeholder = "e.g. Broad-Spectrum SPF 50",
                            modifier = Modifier.weight(1f),
                        )
                        OjasGlassButton(
                            onClick = {
                                if (newStepTitle.isNotBlank()) {
                                    vm.addCareStep(stepGroup, newStepTitle)
                                    newStepTitle = ""
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        ) { Icon(Icons.Rounded.Add, "Add", tint = c.onAccent, modifier = Modifier.size(18.dp)) }
                    }
                }
            }
        } else {
            item {
                LiquidGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.MEDICINE_PILL, size = 26.dp)
                        Text("Add product or medicine", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Skincare", "Haircare", "Supplement", "Medicine").forEach { cat ->
                            SmallPillButton(cat, highlighted = prodCategory == cat) { prodCategory = cat }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OjasGlassTextField(
                        value = prodName,
                        onValueChange = { prodName = it },
                        placeholder = "e.g. Vitamin D3 · 2000 IU",
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasGlassTextField(
                            value = prodExpiry,
                            onValueChange = { prodExpiry = it.take(10) },
                            placeholder = "Expiry YYYY-MM-DD",
                            modifier = Modifier.weight(1f),
                        )
                        OjasGlassTextField(
                            value = prodStock,
                            onValueChange = { prodStock = it.filter(Char::isDigit).take(4) },
                            placeholder = "Stock qty",
                            modifier = Modifier.width(102.dp),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    OjasGlassButton(
                        onClick = {
                            if (prodName.isNotBlank()) {
                                val isMed = prodCategory == "Medicine" || prodCategory == "Supplement"
                                vm.addCareProduct(
                                    name = prodName,
                                    category = prodCategory,
                                    expiryDate = prodExpiry,
                                    dosePerDay = if (isMed) 1 else 0,
                                    stockCount = prodStock.toIntOrNull(),
                                )
                                prodName = ""
                                prodExpiry = ""
                                prodStock = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Save to shelf", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold) }
                }
            }

            state.careProducts.forEach { prod ->
                item {
                    LiquidGlassCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                val pIcon = when (prod.category) {
                                    "Skincare" -> OjasIcon.MORNING_SKIN
                                    "Haircare" -> OjasIcon.HAIR_SCALP
                                    "Medicine", "Supplement" -> OjasIcon.MEDICINE_PILL
                                    else -> OjasIcon.DOSE_LOGGED
                                }
                                OjasLiquidIcon(icon = pIcon, size = 28.dp)
                                Column(Modifier.weight(1f)) {
                                    Text(prod.category, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = c.accent)
                                    Text(prod.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                                    if (prod.expiryDate.isNotBlank()) {
                                        Text("Exp ${IndianFormat.formatDdMmYyyy(prod.expiryDate)}", fontSize = 11.sp, color = c.inkMuted)
                                    }
                                    prod.stockCount?.let { stock ->
                                        Text(
                                            "$stock left in stock",
                                            fontSize = 11.sp,
                                            color = if (stock <= prod.refillThreshold) c.warnFg else c.inkMuted,
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = { vm.deleteCareProduct(prod.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, "Remove", tint = c.inkMuted)
                            }
                        }
                        if (prod.dosePerDay > 0 || prod.stockCount != null) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SmallPillButton("Log dose (${prod.dosesTakenToday}/${maxOf(1, prod.dosePerDay)})", highlighted = true) {
                                    vm.logDose(prod)
                                }
                                SmallPillButton("+30 refill", highlighted = false) {
                                    vm.refillProduct(prod, 30)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
