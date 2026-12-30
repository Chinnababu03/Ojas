package app.ojas.planner.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.domain.model.MoneyRangeFilter
import app.ojas.planner.domain.util.IndianFormat
import app.ojas.planner.ui.components.OjasIcon
import app.ojas.planner.ui.components.OjasLiquidIcon
import app.ojas.planner.ui.state.OjasUiState
import app.ojas.planner.ui.state.OjasViewModel
import app.ojas.planner.ui.theme.LiquidGlassCard
import app.ojas.planner.ui.theme.LocalOjasColors
import app.ojas.planner.ui.theme.OjasGlassButton
import app.ojas.planner.ui.theme.OjasGlassTextField
import java.time.YearMonth

@Composable
fun MoneyScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    val range = state.moneyRange
    val finora = state.finoraKpis
    val useFinora = finora != null && finora.linked && finora.range == range.rpcKey

    // Auto-pull Finora KPIs once when signed in and not yet fetched for active filter
    LaunchedEffect(state.session?.userId, range) {
        if (state.session != null && (finora == null || finora.range != range.rpcKey)) {
            vm.syncFinoraKpis(range)
        }
    }

    var editLocalOpen by remember { mutableStateOf(false) }
    var incomeDraft by remember(state.settings.monthlyIncomeInr) {
        mutableStateOf(if (state.settings.monthlyIncomeInr > 0) state.settings.monthlyIncomeInr.toLong().toString() else "")
    }
    var assetsDraft by remember(state.settings.manualAssetsInr) {
        mutableStateOf(if (state.settings.manualAssetsInr > 0) state.settings.manualAssetsInr.toLong().toString() else "")
    }
    var liabDraft by remember(state.settings.manualLiabilitiesInr) {
        mutableStateOf(if (state.settings.manualLiabilitiesInr > 0) state.settings.manualLiabilitiesInr.toLong().toString() else "")
    }
    var creditDraft by remember(state.settings.manualCreditSpendInr) {
        mutableStateOf(if (state.settings.manualCreditSpendInr > 0) state.settings.manualCreditSpendInr.toLong().toString() else "")
    }

    // Compute local fallback across selected period if Finora is offline/unlinked
    val nowYm = YearMonth.now()
    val rangeStartYm = when (range) {
        MoneyRangeFilter.CURRENT_MONTH -> nowYm
        MoneyRangeFilter.LAST_MONTH -> nowYm.minusMonths(1)
        MoneyRangeFilter.SIX_MONTHS -> nowYm.minusMonths(5)
        MoneyRangeFilter.TWELVE_MONTHS -> nowYm.minusMonths(11)
        MoneyRangeFilter.ALL -> YearMonth.of(2000, 1)
    }
    val rangeEndYm = if (range == MoneyRangeFilter.LAST_MONTH) nowYm.minusMonths(1) else nowYm
    val rangeMonths = when (range) {
        MoneyRangeFilter.CURRENT_MONTH, MoneyRangeFilter.LAST_MONTH -> 1
        MoneyRangeFilter.SIX_MONTHS -> 6
        MoneyRangeFilter.TWELVE_MONTHS -> 12
        MoneyRangeFilter.ALL -> 12
    }

    val rangeEntries = state.finance.filter { f ->
        val ym = f.date.take(7)
        ym >= rangeStartYm.toString() && ym <= rangeEndYm.toString()
    }
    val localExpense = rangeEntries.filter { !it.isSaving }.sumOf { it.amountInr }
    val localIncome = state.settings.monthlyIncomeInr * rangeMonths
    val localSavings = (localIncome - localExpense).coerceAtLeast(0.0) + rangeEntries.filter { it.isSaving }.sumOf { it.amountInr }
    val localAssets = state.settings.manualAssetsInr
    val localLiab = state.settings.manualLiabilitiesInr
    val localNetWorth = localAssets - localLiab
    val localCredit = state.settings.manualCreditSpendInr

    val netWorth = if (useFinora) finora!!.netWorthInr else localNetWorth
    val assets = if (useFinora) finora!!.assetsInr else localAssets
    val liabilities = if (useFinora) finora!!.liabilitiesInr else localLiab
    val income = if (useFinora) finora!!.incomeInr else localIncome
    val totalExpense = if (useFinora) finora!!.totalExpenseInr else localExpense
    val savings = if (useFinora) finora!!.savingsInr else localSavings
    val savingsRate = if (useFinora) finora!!.savingsRatePct else if (income > 0) (savings / income) * 100.0 else 0.0
    val creditSpends = if (useFinora) finora!!.creditSpendsInr else localCredit
    val creditUtil = if (useFinora) finora!!.creditUtilizationPct else 0.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header + Finora Sync action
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
                        if (useFinora) "Synced with Finora · ₹ INR" else "Key Money KPIs · ₹ INR",
                        fontSize = 12.sp,
                        color = if (useFinora) c.successFg else c.inkMuted,
                    )
                }
                OjasGlassButton(
                    onClick = {
                        if (state.session == null) vm.openSignInScreen() else vm.syncFinoraKpis(range)
                    },
                    loading = state.finoraLoading,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                ) {
                    OjasLiquidIcon(icon = OjasIcon.BALANCE_SYNC, size = 18.dp)
                    Spacer(Modifier.size(5.dp))
                    Text(
                        if (state.session == null) "Connect Finora" else "Sync Finora",
                        color = c.onAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // Date Range Filter Strip (This Month | Last Month | 6M | 12M | All)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MoneyRangeFilter.entries.forEach { f ->
                    val active = range == f
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) c.accent else c.chromeGlass)
                            .border(1.dp, if (active) c.accent else c.specularTop, CircleShape)
                            .clickable { vm.selectMoneyRange(f) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = f.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active) c.onAccent else c.ink,
                        )
                    }
                }
            }
        }

        // Sync status note (compact)
        state.finoraMessage?.let { msg ->
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.insetWell)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(msg, fontSize = 11.5.sp, color = c.inkMuted)
                }
            }
        }

        // 1. NET WORTH HERO CARD
        item {
            LiquidGlassCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OjasLiquidIcon(icon = OjasIcon.WALLET, size = 26.dp)
                        Text("Net Worth", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.inkMuted)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (useFinora) c.successBg else c.insetWell)
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                    ) {
                        Text(
                            if (useFinora) "Finora Live" else "Local",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (useFinora) c.successFg else c.inkMuted,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = IndianFormat.formatInr(netWorth),
                    fontFamily = FontFamily.Serif,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (netWorth < 0) c.dangerFg else c.ink,
                )
                Spacer(Modifier.height(10.dp))
                val denom = (assets + liabilities).coerceAtLeast(1.0)
                val assetFrac = (assets / denom).toFloat().coerceIn(0f, 1f)
                Row(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(c.insetWell)) {
                    if (assetFrac > 0.01f) {
                        Box(Modifier.weight(assetFrac).height(8.dp).background(c.successFg))
                    }
                    val liabFrac = (1f - assetFrac)
                    if (liabFrac > 0.01f && liabilities > 0.0) {
                        Box(Modifier.weight(liabFrac).height(8.dp).background(c.dangerFg))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Assets ${IndianFormat.formatInr(assets)}", fontSize = 11.sp, color = c.successFg, fontWeight = FontWeight.Medium)
                    Text("Liabilities ${IndianFormat.formatInr(liabilities)}", fontSize = 11.sp, color = c.dangerFg, fontWeight = FontWeight.Medium)
                }
            }
        }

        // 2. INCOME & 3. TOTAL EXPENSE
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiGlassCard(
                    title = "Income",
                    value = IndianFormat.formatInr(income),
                    subtitle = range.label,
                    icon = OjasIcon.CASHFLOW_PACE,
                    valueColor = c.successFg,
                    modifier = Modifier.weight(1f),
                )
                KpiGlassCard(
                    title = "Total Expense",
                    value = IndianFormat.formatInr(totalExpense),
                    subtitle = range.label,
                    icon = OjasIcon.QUICK_EXPENSE,
                    valueColor = c.ink,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 4. SAVINGS & 5. CREDIT SPENDS
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiGlassCard(
                    title = "Savings",
                    value = IndianFormat.formatInr(savings),
                    subtitle = "${"%.1f".format(savingsRate)}% rate",
                    icon = OjasIcon.SAVINGS_TARGET,
                    valueColor = if (savings >= 0) c.accent else c.dangerFg,
                    modifier = Modifier.weight(1f),
                )
                KpiGlassCard(
                    title = "Credit Spends",
                    value = IndianFormat.formatInr(creditSpends),
                    subtitle = if (creditUtil > 0) "${"%.1f".format(creditUtil)}% limit used" else range.label,
                    icon = OjasIcon.CATEGORY_SPEND,
                    valueColor = if (creditUtil > 30) c.warnFg else c.ink,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 6. ASSETS & 7. LIABILITIES
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiGlassCard(
                    title = "Assets",
                    value = IndianFormat.formatInr(assets),
                    subtitle = "Investments & liquid",
                    icon = OjasIcon.EMERGENCY_FUND,
                    valueColor = c.successFg,
                    modifier = Modifier.weight(1f),
                )
                KpiGlassCard(
                    title = "Liabilities",
                    value = IndianFormat.formatInr(liabilities),
                    subtitle = "Loans & card dues",
                    icon = OjasIcon.PASTE_RECEIPT,
                    valueColor = if (liabilities > 0) c.dangerFg else c.ink,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Optional compact offline manual editor (only if not synced with Finora or user wants to edit local figures)
        if (!useFinora) {
            item {
                LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { editLocalOpen = !editLocalOpen },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Offline KPI values", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                            Text("Edit local figures if Finora isn't synced yet", fontSize = 11.sp, color = c.inkMuted)
                        }
                        SmallPillButton(if (editLocalOpen) "Close" else "Edit", highlighted = false) {
                            editLocalOpen = !editLocalOpen
                        }
                    }

                    AnimatedVisibility(visible = editLocalOpen) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OjasGlassTextField(
                                    value = incomeDraft,
                                    onValueChange = { incomeDraft = it.filter(Char::isDigit).take(10) },
                                    label = "Monthly Income ₹",
                                    placeholder = "0",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                )
                                OjasGlassTextField(
                                    value = creditDraft,
                                    onValueChange = { creditDraft = it.filter(Char::isDigit).take(10) },
                                    label = "Credit Spends ₹",
                                    placeholder = "0",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OjasGlassTextField(
                                    value = assetsDraft,
                                    onValueChange = { assetsDraft = it.filter(Char::isDigit).take(11) },
                                    label = "Total Assets ₹",
                                    placeholder = "0",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                )
                                OjasGlassTextField(
                                    value = liabDraft,
                                    onValueChange = { liabDraft = it.filter(Char::isDigit).take(11) },
                                    label = "Total Liabilities ₹",
                                    placeholder = "0",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            OjasGlassButton(
                                onClick = {
                                    vm.updateManualMoneyKpis(
                                        incomeInr = incomeDraft.toDoubleOrNull() ?: 0.0,
                                        assetsInr = assetsDraft.toDoubleOrNull() ?: 0.0,
                                        liabilitiesInr = liabDraft.toDoubleOrNull() ?: 0.0,
                                        creditSpendInr = creditDraft.toDoubleOrNull() ?: 0.0,
                                    )
                                    editLocalOpen = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Save local KPIs", color = c.onAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiGlassCard(
    title: String,
    value: String,
    subtitle: String,
    icon: OjasIcon,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val c = LocalOjasColors.current
    LiquidGlassCard(
        modifier = modifier,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(15.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            OjasLiquidIcon(icon = icon, size = 22.dp)
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.inkMuted, maxLines = 1)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = value,
            fontFamily = FontFamily.Serif,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(subtitle, fontSize = 10.5.sp, color = c.inkMuted, maxLines = 1)
    }
}
