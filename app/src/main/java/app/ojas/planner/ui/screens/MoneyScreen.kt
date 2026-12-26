package app.ojas.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.domain.model.MoneyCategory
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
import java.time.YearMonth

private enum class MoneyTab { OVERVIEW, BILLS }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoneyScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    var tab by remember { mutableStateOf(MoneyTab.OVERVIEW) }

    var amountDraft by remember { mutableStateOf("") }
    var labelDraft by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(MoneyCategory.GROCERIES) }
    var isSaving by remember { mutableStateOf(false) }

    var incomeDraft by remember(state.settings.monthlyIncomeInr) {
        mutableStateOf(if (state.settings.monthlyIncomeInr > 0) state.settings.monthlyIncomeInr.toLong().toString() else "")
    }
    var goalDraft by remember(state.settings.savingsTargetInr) {
        mutableStateOf(if (state.settings.savingsTargetInr > 0) state.settings.savingsTargetInr.toLong().toString() else "")
    }
    var editingGoal by remember { mutableStateOf(false) }

    var billTitleDraft by remember { mutableStateOf("") }
    var billAmountDraft by remember { mutableStateOf("") }
    var billDueDayDraft by remember { mutableStateOf("5") }
    var billCategory by remember { mutableStateOf(MoneyCategory.BILLS) }

    val currentYm = YearMonth.now().toString()
    val monthEntries = state.finance.filter { it.date.startsWith(currentYm) }
    val monthExpenses = monthEntries.filter { !it.isSaving }.sumOf { it.amountInr }
    val allTimeSaved = state.finance.filter { it.isSaving }.sumOf { it.amountInr }
    val paidBills = state.bills.filter { it.paidYearMonth == currentYm }
    val unpaidBillsCount = state.bills.size - paidBills.size
    val paidBillsTotal = paidBills.sumOf { it.amountInr }
    val totalOutflow = monthExpenses + paidBillsTotal
    val income = state.settings.monthlyIncomeInr
    val leftThisMonth = income - totalOutflow
    val dayOfMonth = LocalDate.now().dayOfMonth
    val daysInMonth = YearMonth.now().lengthOfMonth()

    val weeklySpend = remember(monthEntries) {
        val buckets = DoubleArray(5)
        monthEntries.filter { !it.isSaving }.forEach { entry ->
            val day = IndianFormat.parseIso(entry.date)?.dayOfMonth ?: 1
            val idx = ((day - 1) / 7).coerceIn(0, 4)
            buckets[idx] += entry.amountInr
        }
        buckets.toList()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        "Money",
                        fontFamily = FontFamily.Serif,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink,
                    )
                    Text(
                        "${IndianFormat.formatMonthYear(LocalDate.now())} · Indian ₹",
                        fontSize = 12.sp,
                        color = c.inkMuted,
                    )
                }
                SmallPillButton("${state.settings.noSpendStreak}d no-spend +1", highlighted = false) {
                    vm.incrementNoSpend()
                }
            }
        }

        item {
            OjasSegmentedPill(
                options = listOf(
                    MoneyTab.OVERVIEW to "Overview",
                    MoneyTab.BILLS to "Bills (${state.bills.size})",
                ),
                selected = tab,
                onSelect = { tab = it },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (tab == MoneyTab.OVERVIEW) {
            // Hero Balance & Pace Bar
            item {
                LiquidGlassCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.WALLET, size = 22.dp)
                            Text("Left this month", fontSize = 12.sp, color = c.inkMuted)
                        }
                        Text(
                            "Day $dayOfMonth / $daysInMonth",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = c.accent,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = IndianFormat.formatInr(leftThisMonth),
                        fontFamily = FontFamily.Serif,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (leftThisMonth < 0) c.dangerFg else c.ink,
                    )
                    val spentPct = if (income > 0) ((totalOutflow / income) * 100).toInt().coerceIn(0, 999) else 0
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = "of ${IndianFormat.formatInr(income)} · Spent ${IndianFormat.formatInr(totalOutflow)}",
                            fontSize = 12.sp,
                            color = c.inkMuted,
                        )
                        if (income > 0) {
                            Text(
                                text = "$spentPct%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (spentPct > 90) c.warnFg else c.accent,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val ratio = if (income > 0) (totalOutflow / income).toFloat().coerceIn(0f, 1f) else 0f
                    Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(c.insetWell)) {
                        Box(
                            Modifier
                                .fillMaxWidth(ratio)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(if (leftThisMonth < 0) c.dangerFg else c.accent),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OjasGlassTextField(
                            value = incomeDraft,
                            onValueChange = { incomeDraft = it.filter(Char::isDigit).take(9) },
                            placeholder = "Monthly income ₹",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                        OjasGlassButton(
                            onClick = { incomeDraft.toDoubleOrNull()?.let(vm::setMonthlyIncome) },
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        ) {
                            Text("Set", color = c.onAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // 7-Category Split Bar
            item {
                LiquidGlassCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.CATEGORY_SPEND, size = 24.dp)
                            Text("7-Category split", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                        }
                        Text(IndianFormat.formatInr(totalOutflow), fontSize = 12.sp, color = c.inkMuted)
                    }
                    Spacer(Modifier.height(10.dp))
                    val totals = MoneyCategory.entries.associateWith { cat ->
                        monthEntries.filter { !it.isSaving && it.category == cat }.sumOf { it.amountInr } +
                            paidBills.filter { it.category == cat }.sumOf { it.amountInr }
                    }
                    val denom = totalOutflow.coerceAtLeast(1.0)
                    Row(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(c.insetWell)) {
                        MoneyCategory.entries.forEach { cat ->
                            val frac = (totals[cat] ?: 0.0) / denom
                            if (frac > 0.01) {
                                Box(Modifier.weight(frac.toFloat()).height(10.dp).background(Color(cat.colorHex)))
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val activeCats = totals.filter { it.value > 0 }
                    if (activeCats.isEmpty()) {
                        Text("Log an expense below to see your split.", fontSize = 12.sp, color = c.inkMuted)
                    } else {
                        activeCats.forEach { (cat, amt) ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(cat.colorHex)))
                                Spacer(Modifier.width(8.dp))
                                Text(cat.label, fontSize = 12.5.sp, color = c.ink, modifier = Modifier.weight(1f))
                                Text(IndianFormat.formatInr(amt), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                            }
                        }
                    }
                }
            }

            // Savings Target + Emergency Runway
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidGlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { editingGoal = !editingGoal },
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.SAVINGS_TARGET, size = 20.dp)
                            Text("Savings target", fontSize = 11.sp, color = c.inkMuted)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            IndianFormat.formatInr(allTimeSaved),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.successFg,
                        )
                        Text(
                            "Goal: ${IndianFormat.formatInr(state.settings.savingsTargetInr)}",
                            fontSize = 11.sp,
                            color = c.inkMuted,
                        )
                    }
                    LiquidGlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { tab = MoneyTab.BILLS },
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        val runway = if (totalOutflow > 0) allTimeSaved / totalOutflow else 0.0
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.EMERGENCY_FUND, size = 20.dp)
                            Text("Emergency runway", fontSize = 11.sp, color = c.inkMuted)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${"%.1f".format(runway)} mo",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.accent,
                        )
                        Text(
                            if (unpaidBillsCount > 0) "$unpaidBillsCount bills due" else "${state.bills.size} bills settled",
                            fontSize = 11.sp,
                            color = if (unpaidBillsCount > 0) c.warnFg else c.inkMuted,
                        )
                    }
                }
            }

            if (editingGoal) {
                item {
                    LiquidGlassCard {
                        Text("Update savings goal", fontFamily = FontFamily.Serif, fontSize = 16.sp, color = c.ink)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OjasGlassTextField(
                                value = goalDraft,
                                onValueChange = { goalDraft = it.filter(Char::isDigit).take(10) },
                                placeholder = "Savings goal ₹",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                            )
                            OjasGlassButton(
                                onClick = {
                                    goalDraft.toDoubleOrNull()?.takeIf { it > 0 }?.let {
                                        vm.setSavingsTarget(it)
                                        editingGoal = false
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            ) {
                                Text("Save", color = c.onAccent, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // W1–W5 Weekly Spend Rhythm
            item {
                LiquidGlassCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.WEEKLY_BARS, size = 24.dp)
                            Text("W1–W5 Rhythm", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                        }
                        Text("Weekly spend", fontSize = 11.sp, color = c.inkMuted)
                    }
                    Spacer(Modifier.height(14.dp))
                    val maxWeek = (weeklySpend.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(92.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        weeklySpend.forEachIndexed { idx, amt ->
                            val frac = (amt / maxWeek).toFloat().coerceIn(0.08f, 1f)
                            val isCurrentWeek = ((dayOfMonth - 1) / 7).coerceIn(0, 4) == idx
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height((66f * if (amt > 0) frac else 0.12f).dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                amt <= 0 -> c.insetWell
                                                isCurrentWeek -> c.accent
                                                else -> c.accent.copy(alpha = 0.52f)
                                            },
                                        ),
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "W${idx + 1}",
                                    fontSize = 11.sp,
                                    fontWeight = if (isCurrentWeek) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isCurrentWeek) c.accent else c.inkMuted,
                                )
                            }
                        }
                    }
                }
            }

            // Quick Log Expense / Saving
            item {
                LiquidGlassCard {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(
                                icon = if (isSaving) OjasIcon.CASHFLOW_PACE else OjasIcon.QUICK_EXPENSE,
                                size = 24.dp,
                            )
                            Text("Quick log", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SmallPillButton("Expense", highlighted = !isSaving) { isSaving = false }
                            SmallPillButton("Saving", highlighted = isSaving) { isSaving = true }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasGlassTextField(
                            value = amountDraft,
                            onValueChange = { amountDraft = it.filter { ch -> ch.isDigit() || ch == '.' }.take(10) },
                            placeholder = "₹0",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.width(105.dp),
                        )
                        OjasGlassTextField(
                            value = labelDraft,
                            onValueChange = { labelDraft = it },
                            placeholder = "e.g. Auto / Groceries",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        MoneyCategory.entries.forEach { cat ->
                            SmallPillButton(cat.label, highlighted = selectedCategory == cat) {
                                selectedCategory = cat
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OjasGlassButton(
                        onClick = {
                            val amt = amountDraft.toDoubleOrNull()
                            if (amt != null && amt > 0) {
                                vm.addFinance(labelDraft, amt, isSaving, selectedCategory)
                                amountDraft = ""
                                labelDraft = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Add, null, tint = c.onAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (isSaving) "Log saving" else "Log expense",
                            color = c.onAccent,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    if (monthEntries.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        monthEntries.take(10).forEach { entry ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.insetWell)
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(entry.label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.ink)
                                    Text(
                                        "${IndianFormat.formatDdMmYyyy(entry.date)} · ${entry.category.label}",
                                        fontSize = 10.5.sp,
                                        color = c.inkMuted,
                                    )
                                }
                                Text(
                                    (if (entry.isSaving) "+" else "") + IndianFormat.formatInr(entry.amountInr),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (entry.isSaving) c.successFg else c.ink,
                                )
                                IconButton(onClick = { vm.deleteFinance(entry.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Monthly Recurring Bills Tab
            item {
                val totalMonthlyBills = state.bills.sumOf { it.amountInr }
                LiquidGlassCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.PASTE_RECEIPT, size = 24.dp)
                            Text("Monthly bills", fontFamily = FontFamily.Serif, fontSize = 20.sp, color = c.ink)
                        }
                        Text(
                            "${paidBills.size}/${state.bills.size} paid",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = c.accent,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        IndianFormat.formatInr(totalMonthlyBills),
                        fontFamily = FontFamily.Serif,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = c.ink,
                    )
                    Text(
                        "Paid ${IndianFormat.formatInr(paidBillsTotal)} · Remaining ${IndianFormat.formatInr((totalMonthlyBills - paidBillsTotal).coerceAtLeast(0.0))}",
                        fontSize = 12.sp,
                        color = c.inkMuted,
                    )
                }
            }

            item {
                LiquidGlassCard {
                    Text("Add recurring bill", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                    Spacer(Modifier.height(10.dp))
                    OjasGlassTextField(
                        value = billTitleDraft,
                        onValueChange = { billTitleDraft = it },
                        placeholder = "e.g. House rent / Wi-Fi / SIP",
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasGlassTextField(
                            value = billAmountDraft,
                            onValueChange = { billAmountDraft = it.filter { ch -> ch.isDigit() || ch == '.' }.take(10) },
                            placeholder = "Amount ₹",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                        OjasGlassTextField(
                            value = billDueDayDraft,
                            onValueChange = { billDueDayDraft = it.filter(Char::isDigit).take(2) },
                            placeholder = "Due day",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(96.dp),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        MoneyCategory.entries.forEach { cat ->
                            SmallPillButton(cat.label, highlighted = billCategory == cat) {
                                billCategory = cat
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OjasGlassButton(
                        onClick = {
                            val amt = billAmountDraft.toDoubleOrNull()
                            val due = billDueDayDraft.toIntOrNull() ?: 5
                            if (billTitleDraft.isNotBlank() && amt != null && amt > 0) {
                                vm.addBill(billTitleDraft, amt, due, billCategory)
                                billTitleDraft = ""
                                billAmountDraft = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Add, null, tint = c.onAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save recurring bill", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            item {
                LiquidGlassCard {
                    Text("This month’s checklist", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                    Spacer(Modifier.height(8.dp))
                    if (state.bills.isEmpty()) {
                        Text("No recurring bills yet — add rent, utilities, or subscriptions above.", fontSize = 12.sp, color = c.inkMuted)
                    }
                    state.bills.forEach { bill ->
                        val isPaid = bill.paidYearMonth == currentYm
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.insetWell)
                                .border(1.dp, if (isPaid) c.accent.copy(alpha = 0.25f) else Color.Transparent, RoundedCornerShape(14.dp))
                                .clickable { vm.toggleBillPaid(bill, currentYm) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CheckCircle(checked = isPaid)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    bill.title,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isPaid) c.inkMuted else c.ink,
                                    textDecoration = if (isPaid) TextDecoration.LineThrough else null,
                                )
                                Text(
                                    "Due day ${bill.dueDay} · ${bill.category.label}",
                                    fontSize = 11.sp,
                                    color = c.inkMuted,
                                )
                            }
                            Text(
                                IndianFormat.formatInr(bill.amountInr),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isPaid) c.successFg else c.ink,
                            )
                            IconButton(onClick = { vm.deleteBill(bill.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
