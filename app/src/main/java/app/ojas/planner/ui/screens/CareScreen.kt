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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.domain.model.CareGroup
import app.ojas.planner.domain.model.CareProduct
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

private enum class CareTab { ROUTINE, PRODUCTS }

@Composable
fun CareScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    val context = LocalContext.current
    var tab by remember { mutableStateOf(CareTab.ROUTINE) }

    // Routine step inputs
    var newStepTitle by remember { mutableStateOf("") }
    var newStepNote by remember { mutableStateOf("") }
    var stepGroup by remember { mutableStateOf(CareGroup.MORNING) }
    var pickedForMe by remember { mutableStateOf<String?>(null) }

    // Rich Product / Medicine Shelf inputs (ml/L/g/tablets/caps/drops/pcs!)
    var prodName by remember { mutableStateOf("") }
    var prodBrand by remember { mutableStateOf("") }
    var prodCategory by remember { mutableStateOf("Skincare") }
    var prodUnit by remember { mutableStateOf("ml") }
    var prodTotalDraft by remember { mutableStateOf("50") }
    var prodUsageDraft by remember { mutableStateOf("1.5") }
    var prodSchedule by remember { mutableStateOf("AM") }
    var prodExpiry by remember { mutableStateOf("") }
    var prodPaoMonths by remember { mutableIntStateOf(12) }

    val today = state.todayIso
    val totalStepsDone = state.careSteps.count { it.completedDate == today }

    fun pickExpiryDate() {
        val base = IndianFormat.parseIso(prodExpiry) ?: LocalDate.now().plusMonths(6)
        DatePickerDialog(context, { _, y, m, d ->
            prodExpiry = LocalDate.of(y, m + 1, d).toString()
        }, base.year, base.monthValue - 1, base.dayOfMonth).show()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Care", fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Medium, color = c.ink)
                    Text("Skin, hair routines & ml/dose product shelf", fontSize = 12.sp, color = c.inkMuted)
                }
                if (tab == CareTab.ROUTINE && state.careSteps.isNotEmpty()) {
                    SmallPillButton("Pick one for me", highlighted = false) {
                        val remaining = state.careSteps.filter { it.completedDate != today }
                        pickedForMe = remaining.randomOrNull()?.let { "Gentle pick: ${it.title} (${it.group.label})" }
                            ?: "All routines complete today!"
                    }
                }
            }
        }

        pickedForMe?.let { suggestion ->
            item {
                LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(suggestion, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = c.accent, modifier = Modifier.weight(1f))
                        SmallPillButton("Dismiss", highlighted = false) { pickedForMe = null }
                    }
                }
            }
        }

        item {
            OjasSegmentedPill(
                options = listOf(
                    CareTab.ROUTINE to "Routines ($totalStepsDone/${state.careSteps.size})",
                    CareTab.PRODUCTS to "Shelf (${state.careProducts.size})",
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
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(c.insetWell),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    OjasLiquidIcon(icon = groupIcon, size = 26.dp)
                                }
                                Text(group.label, fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                            }
                            Text("${steps.count { it.completedDate == today }}/${steps.size}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.accent)
                        }
                        Spacer(Modifier.height(10.dp))
                        if (steps.isEmpty()) {
                            Text("No steps added yet.", fontSize = 12.sp, color = c.inkMuted)
                        }
                        steps.forEach { step ->
                            val done = step.completedDate == today
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.insetWell)
                                    .clickable { vm.toggleCareStep(step, today) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CheckCircle(checked = done)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        step.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (done) c.inkMuted else c.ink,
                                        textDecoration = if (done) TextDecoration.LineThrough else null,
                                    )
                                    if (step.note.isNotBlank()) {
                                        Text(step.note, fontSize = 11.sp, color = c.inkMuted)
                                    }
                                }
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
                    Text("Add routine step", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CareGroup.entries.forEach { g ->
                            SmallPillButton(g.label.substringBefore(" "), highlighted = stepGroup == g) { stepGroup = g }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OjasGlassTextField(
                        value = newStepTitle,
                        onValueChange = { newStepTitle = it },
                        placeholder = "Step (e.g. Broad-Spectrum SPF 50)",
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OjasGlassTextField(
                            value = newStepNote,
                            onValueChange = { newStepNote = it },
                            placeholder = "Tip / amount (e.g. 2 fingers · 1.5 ml)",
                            modifier = Modifier.weight(1f),
                        )
                        OjasGlassButton(
                            onClick = {
                                if (newStepTitle.isNotBlank()) {
                                    vm.addCareStep(stepGroup, newStepTitle, newStepNote)
                                    newStepTitle = ""
                                    newStepNote = ""
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        ) { Icon(Icons.Rounded.Add, "Add", tint = c.onAccent, modifier = Modifier.size(18.dp)) }
                    }
                }
            }
        } else {
            // Add Product / Medicine with real ml / L / g / tablets units!
            item {
                LiquidGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.MEDICINE_PILL, size = 26.dp)
                        Column {
                            Text("Add product or medicine", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                            Text("Tracks ml, L, g, tablets, or drops — deducts exact usage per log", fontSize = 11.sp, color = c.inkMuted)
                        }
                    }
                    Spacer(Modifier.height(10.dp))

                    // Category
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf("Skincare", "Haircare", "Supplement", "Medicine").forEach { cat ->
                            SmallPillButton(cat, highlighted = prodCategory == cat) {
                                prodCategory = cat
                                val suggestedUnit = if (cat == "Medicine" || cat == "Supplement") "tablets" else "ml"
                                prodUnit = suggestedUnit
                                prodTotalDraft = CareProduct.defaultTotalFor(suggestedUnit).let {
                                    if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
                                }
                                prodUsageDraft = CareProduct.defaultUsageFor(suggestedUnit).let {
                                    if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))

                    OjasGlassTextField(
                        value = prodName,
                        onValueChange = { prodName = it },
                        label = "Product name",
                        placeholder = "e.g. Invisible Sunscreen SPF 50 / Shampoo / Vitamin D3",
                    )
                    Spacer(Modifier.height(8.dp))
                    OjasGlassTextField(
                        value = prodBrand,
                        onValueChange = { prodBrand = it },
                        label = "Brand (optional)",
                        placeholder = "e.g. Minimalist / CeraVe / Cipla",
                    )
                    Spacer(Modifier.height(10.dp))

                    // Unit Selector (ml / L / g / tablets / caps / drops / pcs)
                    Text("Unit", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = c.inkMuted)
                    Spacer(Modifier.height(5.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CareProduct.UNITS.forEach { u ->
                            SmallPillButton(u, highlighted = prodUnit == u) {
                                prodUnit = u
                                val defTotal = CareProduct.defaultTotalFor(u)
                                val defUse = CareProduct.defaultUsageFor(u)
                                prodTotalDraft = if (defTotal % 1.0 == 0.0) defTotal.toLong().toString() else defTotal.toString()
                                prodUsageDraft = if (defUse % 1.0 == 0.0) defUse.toLong().toString() else defUse.toString()
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))

                    // Pack Volume & Usage per log
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasGlassTextField(
                            value = prodTotalDraft,
                            onValueChange = { prodTotalDraft = it.filter { ch -> ch.isDigit() || ch == '.' }.take(7) },
                            label = "Pack size ($prodUnit)",
                            placeholder = "50",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                        OjasGlassTextField(
                            value = prodUsageDraft,
                            onValueChange = { prodUsageDraft = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) },
                            label = "Per use ($prodUnit)",
                            placeholder = "1.5",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    // Schedule Slot & Expiry Date Picker
                    Text("When you use it", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = c.inkMuted)
                    Spacer(Modifier.height(5.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CareProduct.SCHEDULES.forEach { slot ->
                            SmallPillButton(slot, highlighted = prodSchedule == slot) { prodSchedule = slot }
                        }
                    }
                    Spacer(Modifier.height(10.dp))

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Expiry date", fontSize = 11.5.sp, color = c.inkMuted)
                            SmallPillButton(
                                label = if (prodExpiry.isNotBlank()) "Exp ${IndianFormat.formatDdMmYyyy(prodExpiry)}" else "Pick expiry date",
                                highlighted = prodExpiry.isNotBlank(),
                                onClick = ::pickExpiryDate,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("PAO (after opening)", fontSize = 11.5.sp, color = c.inkMuted)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(6, 12, 24).forEach { m ->
                                    SmallPillButton("${m}M", highlighted = prodPaoMonths == m) { prodPaoMonths = m }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    OjasGlassButton(
                        onClick = {
                            if (prodName.isNotBlank()) {
                                val total = prodTotalDraft.toDoubleOrNull() ?: CareProduct.defaultTotalFor(prodUnit)
                                val use = prodUsageDraft.toDoubleOrNull() ?: CareProduct.defaultUsageFor(prodUnit)
                                val doses = if (prodSchedule == "AM & PM") 2 else 1
                                vm.addCareProduct(
                                    name = prodName,
                                    brand = prodBrand,
                                    category = prodCategory,
                                    unit = prodUnit,
                                    totalAmount = total,
                                    usagePerLog = use,
                                    scheduleSlot = prodSchedule,
                                    expiryDate = prodExpiry,
                                    paoMonths = prodPaoMonths,
                                    dosePerDay = doses,
                                )
                                prodName = ""
                                prodBrand = ""
                                prodExpiry = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Add to Care Shelf", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold) }
                }
            }

            if (state.careProducts.isEmpty()) {
                item {
                    LiquidGlassCard {
                        Text("Your shelf is clean — add sunscreen (50 ml), shampoo (200 ml), or supplements (60 tablets) above.", fontSize = 12.sp, color = c.inkMuted)
                    }
                }
            }

            state.careProducts.forEach { prod ->
                item {
                    val pIcon = when (prod.category) {
                        "Skincare" -> OjasIcon.MORNING_SKIN
                        "Haircare" -> OjasIcon.HAIR_SCALP
                        "Medicine", "Supplement" -> OjasIcon.MEDICINE_PILL
                        else -> OjasIcon.DOSE_LOGGED
                    }
                    val pct = (prod.remainingFraction * 100f).toInt()
                    val expDays = if (prod.expiryDate.isNotBlank()) IndianFormat.daysUntil(today, prod.expiryDate) else null
                    val estUsesLeft = if (prod.usagePerLog > 0.0) (prod.remainingAmount / prod.usagePerLog).toInt() else 0

                    LiquidGlassCard {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.insetWell)
                                    .border(1.dp, c.specularTop.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                OjasLiquidIcon(icon = pIcon, size = 28.dp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(prod.category, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = c.accent)
                                    Text("· ${prod.scheduleSlot}", fontSize = 10.5.sp, color = c.inkMuted)
                                    if (prod.paoMonths > 0) {
                                        Text("· PAO ${prod.paoMonths}M", fontSize = 10.5.sp, color = c.inkMuted)
                                    }
                                }
                                Text(prod.name, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                                if (prod.brand.isNotBlank()) {
                                    Text(prod.brand, fontSize = 11.5.sp, color = c.inkMuted)
                                }
                                if (expDays != null) {
                                    val expColor = when {
                                        expDays < 0 -> c.dangerFg
                                        expDays <= 14 -> c.warnFg
                                        else -> c.inkMuted
                                    }
                                    val expLabel = when {
                                        expDays < 0L -> "Expired ${-expDays}d ago"
                                        expDays == 0L -> "Expires today"
                                        else -> "Exp ${IndianFormat.formatDdMmYyyy(prod.expiryDate)} (${expDays}d left)"
                                    }
                                    Text(expLabel, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = expColor)
                                }
                            }
                            IconButton(onClick = { vm.deleteCareProduct(prod.id) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, "Remove", tint = c.inkMuted, modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Volume / Stock Remaining Progress Bar
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "${CareProduct.formatAmount(prod.remainingAmount, prod.unit)} / ${CareProduct.formatAmount(prod.totalAmount, prod.unit)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (prod.isLowStock) c.warnFg else c.ink,
                            )
                            Text(
                                "$pct% · ~$estUsesLeft uses left",
                                fontSize = 11.sp,
                                color = if (prod.isLowStock) c.warnFg else c.inkMuted,
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(c.insetWell)) {
                            Box(
                                Modifier
                                    .fillMaxWidth(prod.remainingFraction)
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(if (prod.isLowStock) c.warnFg else c.accent),
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasGlassButton(
                                onClick = { vm.logProductUse(prod) },
                                enabled = prod.remainingAmount > 0.0,
                                modifier = Modifier.weight(1.3f),
                                contentPadding = PaddingValues(vertical = 9.dp),
                            ) {
                                Text(
                                    "Log use (−${CareProduct.formatAmount(prod.usagePerLog, prod.unit)})",
                                    color = c.onAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            OjasGlassButton(
                                onClick = { vm.refillProduct(prod) },
                                primary = false,
                                modifier = Modifier.weight(0.9f),
                                contentPadding = PaddingValues(vertical = 9.dp),
                            ) {
                                Text("Refill full", color = c.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
