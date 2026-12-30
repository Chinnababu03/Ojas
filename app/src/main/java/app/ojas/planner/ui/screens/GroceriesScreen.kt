package app.ojas.planner.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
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
import java.time.LocalDate

private enum class GroceryTab { SHOPPING, PANTRY }

private fun groceryCategoryIcon(cat: GroceryCategory): OjasIcon = when (cat) {
    GroceryCategory.VEGETABLES -> OjasIcon.FRESH_PRODUCE
    GroceryCategory.DAIRY -> OjasIcon.DAIRY_COLD
    GroceryCategory.STAPLES -> OjasIcon.MOVE_TO_PANTRY
    GroceryCategory.SNACKS -> OjasIcon.SHOPPING_BASKET
    GroceryCategory.HOUSEHOLD -> OjasIcon.MORNING_SKIN
}

@Composable
fun GroceriesScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    val context = LocalContext.current

    var tab by remember { mutableStateOf(GroceryTab.SHOPPING) }
    var itemDraft by remember { mutableStateOf("") }
    var qtyDraft by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(GroceryCategory.STAPLES) }
    var userPickedCat by remember { mutableStateOf(false) }
    var expiryDraft by remember { mutableStateOf("") }
    var filterCat by remember { mutableStateOf<GroceryCategory?>(null) }
    var onlyExpiring by remember { mutableStateOf(false) }

    val today = state.todayIso
    val shopping = state.groceries.filter { !it.inPantry }
    val pantry = state.groceries.filter { it.inPantry }
    val baseList = if (tab == GroceryTab.SHOPPING) shopping else pantry

    val filteredList = baseList.filter { item ->
        val matchesCat = filterCat == null || item.category == filterCat
        val matchesExp = !onlyExpiring || (
            item.expiryDate.isNotBlank() && IndianFormat.daysUntil(today, item.expiryDate) <= 5
        )
        matchesCat && matchesExp
    }

    val expiringSoonCount = state.groceries.count {
        it.expiryDate.isNotBlank() && IndianFormat.daysUntil(today, it.expiryDate) <= 3
    }

    fun pickDate(initialIso: String, onPicked: (String) -> Unit) {
        val d = IndianFormat.parseIso(initialIso) ?: LocalDate.now().plusDays(7)
        DatePickerDialog(context, { _, y, m, day ->
            onPicked(LocalDate.of(y, m + 1, day).toString())
        }, d.year, d.monthValue - 1, d.dayOfMonth).show()
    }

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
                    Text(
                        if (expiringSoonCount > 0) "$expiringSoonCount items expiring within 3 days" else "Categories, icons & custom expiry tracking",
                        fontSize = 11.5.sp,
                        color = if (expiringSoonCount > 0) c.warnFg else c.inkMuted,
                    )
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

        // Rich Add Grocery Card (Category Chips with Icons + Custom Expiry Date Picker!)
        item {
            LiquidGlassCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OjasGlassTextField(
                        value = itemDraft,
                        onValueChange = { raw ->
                            itemDraft = raw
                            if (!userPickedCat) {
                                IndianFormat.suggestGroceryDefaults(raw)?.let { (days, cat) ->
                                    selectedCategory = cat
                                    if (expiryDraft.isBlank()) {
                                        expiryDraft = LocalDate.now().plusDays(days.toLong()).toString()
                                    }
                                }
                            }
                        },
                        placeholder = "Item (e.g. Honey, Curd, Paneer)…",
                        modifier = Modifier.weight(1f),
                    )
                    OjasGlassTextField(
                        value = qtyDraft,
                        onValueChange = { qtyDraft = it.take(16) },
                        placeholder = "Qty",
                        modifier = Modifier.width(74.dp),
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text("Category", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = c.inkMuted)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GroceryCategory.entries.forEach { cat ->
                        val active = selectedCategory == cat
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) c.accent else c.insetWell)
                                .border(1.dp, if (active) c.accent else c.border, CircleShape)
                                .clickable {
                                    selectedCategory = cat
                                    userPickedCat = true
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            OjasLiquidIcon(icon = groceryCategoryIcon(cat), size = 18.dp)
                            Text(
                                cat.label.substringBefore(" "),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (active) c.onAccent else c.ink,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("Expiry date (for any item)", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = c.inkMuted)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SmallPillButton(
                        label = if (expiryDraft.isNotBlank()) "Exp ${IndianFormat.formatDdMmYyyy(expiryDraft)}" else "Pick date",
                        highlighted = expiryDraft.isNotBlank(),
                    ) { pickDate(expiryDraft) { expiryDraft = it } }
                    SmallPillButton("+3d", highlighted = false) { expiryDraft = LocalDate.now().plusDays(3).toString() }
                    SmallPillButton("+7d", highlighted = false) { expiryDraft = LocalDate.now().plusDays(7).toString() }
                    SmallPillButton("+30d", highlighted = false) { expiryDraft = LocalDate.now().plusDays(30).toString() }
                    SmallPillButton("+6m", highlighted = false) { expiryDraft = LocalDate.now().plusMonths(6).toString() }
                    SmallPillButton("+1y", highlighted = false) { expiryDraft = LocalDate.now().plusYears(1).toString() }
                    if (expiryDraft.isNotBlank()) {
                        SmallPillButton("Clear", highlighted = false) { expiryDraft = "" }
                    }
                }

                Spacer(Modifier.height(12.dp))
                OjasGlassButton(
                    onClick = {
                        if (itemDraft.isNotBlank()) {
                            vm.addGrocery(
                                label = itemDraft,
                                quantity = qtyDraft,
                                category = selectedCategory,
                                inPantry = tab == GroceryTab.PANTRY,
                                expiryDate = expiryDraft,
                                useAutoCategory = !userPickedCat,
                            )
                            itemDraft = ""
                            qtyDraft = ""
                            expiryDraft = ""
                            userPickedCat = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Add, null, tint = c.onAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        if (tab == GroceryTab.SHOPPING) "Add to Shopping" else "Add to Pantry",
                        color = c.onAccent,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // Filter Strip (All · Expiring Soon · By Category)
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SmallPillButton("All (${baseList.size})", highlighted = filterCat == null && !onlyExpiring) {
                    filterCat = null
                    onlyExpiring = false
                }
                SmallPillButton("Expiring soon", highlighted = onlyExpiring) {
                    onlyExpiring = !onlyExpiring
                }
                GroceryCategory.entries.forEach { cat ->
                    val count = baseList.count { it.category == cat }
                    if (count > 0) {
                        SmallPillButton("${cat.label.substringBefore(" ")} ($count)", highlighted = filterCat == cat) {
                            filterCat = if (filterCat == cat) null else cat
                        }
                    }
                }
            }
        }

        // Grouped / Categorized Items Card
        item {
            LiquidGlassCard {
                if (filteredList.isEmpty()) {
                    Text(
                        if (tab == GroceryTab.SHOPPING) "Shopping list is clear." else "Pantry is empty — add items or tap 'To Pantry' on bought items.",
                        fontSize = 12.sp,
                        color = c.inkMuted,
                    )
                }
                filteredList.forEach { g ->
                    val expDays = if (g.expiryDate.isNotBlank()) IndianFormat.daysUntil(today, g.expiryDate) else null
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(c.insetWell)
                            .clickable { vm.toggleGrocery(g) }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (tab == GroceryTab.SHOPPING) {
                            CheckCircle(checked = g.checked)
                            Spacer(Modifier.width(8.dp))
                        }
                        OjasLiquidIcon(icon = groceryCategoryIcon(g.category), size = 26.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (g.quantity.isNotBlank()) "${g.label} · ${g.quantity}" else g.label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (g.checked) c.inkMuted else c.ink,
                                textDecoration = if (g.checked) TextDecoration.LineThrough else null,
                            )
                            Text(g.category.label, fontSize = 11.sp, color = c.inkMuted)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.clickable {
                                    pickDate(g.expiryDate) { newExp -> vm.updateGroceryExpiry(g, newExp) }
                                },
                            ) {
                                when {
                                    expDays == null -> {
                                        Text("+ Set expiry date", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = c.accent)
                                    }
                                    expDays < 0 -> {
                                        OjasLiquidIcon(icon = OjasIcon.EXPIRED, size = 14.dp)
                                        Text("Expired ${-expDays}d ago · tap to edit", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = c.dangerFg)
                                    }
                                    expDays <= 3 -> {
                                        OjasLiquidIcon(icon = OjasIcon.EXPIRY_ALERT, size = 14.dp)
                                        Text("Expires in ${expDays}d (${IndianFormat.formatDdMmYyyy(g.expiryDate)})", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = c.warnFg)
                                    }
                                    else -> {
                                        Text("Exp ${IndianFormat.formatDdMmYyyy(g.expiryDate)} (${expDays}d)", fontSize = 10.5.sp, color = c.successFg)
                                    }
                                }
                            }
                        }
                        if (tab == GroceryTab.SHOPPING) {
                            SmallPillButton("Pantry", highlighted = false) { vm.moveGroceryToPantry(g) }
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
