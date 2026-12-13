package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.CalculatorTab
import com.example.data.LoanCalculators
import com.example.ui.components.HeroFintechBanner
import com.example.ui.components.LabeledNumberField
import com.example.ui.components.PrincipalInterestDonutChart
import com.example.ui.components.StatSummaryRow
import com.example.viewmodel.LoanSaathiUiState
import com.example.viewmodel.LoanSaathiViewModel
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@Composable
fun CalculatorsScreen(
    uiState: LoanSaathiUiState,
    viewModel: LoanSaathiViewModel,
    modifier: Modifier = Modifier
) {
    val isHi = uiState.language == AppLanguage.HINGLISH

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HeroFintechBanner(
                title = if (isHi) "Smart Loan Calculators" else "Smart Loan Calculators",
                subtitle = if (isHi) {
                    "EMI, Eligibility, Prepayment savings aur 2 banks ka hisaab ek hi jagah — 100% local & free."
                } else {
                    "Calculate EMI, eligibility, prepayment savings & compare 2 banks side-by-side — 100% private."
                }
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorTab.entries.forEach { tab ->
                    val selected = uiState.selectedCalculatorTab == tab
                    val label = when (tab) {
                        CalculatorTab.EMI -> if (isHi) "EMI Calculator" else "EMI Calculator"
                        CalculatorTab.ELIGIBILITY -> if (isHi) "Eligibility" else "Eligibility"
                        CalculatorTab.PREPAYMENT -> if (isHi) "Prepayment" else "Prepayment"
                        CalculatorTab.COMPARE -> if (isHi) "2 Loans Compare" else "Compare 2 Loans"
                    }
                    val icon = when (tab) {
                        CalculatorTab.EMI -> Icons.Outlined.Calculate
                        CalculatorTab.ELIGIBILITY -> Icons.Outlined.VerifiedUser
                        CalculatorTab.PREPAYMENT -> Icons.Outlined.Savings
                        CalculatorTab.COMPARE -> Icons.Outlined.CompareArrows
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectCalculatorTab(tab) },
                        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                        leadingIcon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("calc_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        item {
            when (uiState.selectedCalculatorTab) {
                CalculatorTab.EMI -> EmiCalculatorCard(uiState, viewModel)
                CalculatorTab.ELIGIBILITY -> EligibilityCalculatorCard(uiState, viewModel)
                CalculatorTab.PREPAYMENT -> PrepaymentCalculatorCard(uiState, viewModel)
                CalculatorTab.COMPARE -> CompareLoansCard(uiState, viewModel)
            }
        }
    }
}

@Composable
private fun EmiCalculatorCard(
    uiState: LoanSaathiUiState,
    viewModel: LoanSaathiViewModel
) {
    val isHi = uiState.language == AppLanguage.HINGLISH

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isHi) "EMI Calculator (Principal vs Interest)" else "EMI Calculator (Principal vs Interest)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            // Monthly EMI Highlight Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 16.dp, horizontal = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isHi) "Mahine ki EMI (Monthly EMI)" else "Monthly EMI",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = LoanCalculators.formatInr(uiState.emiResult.emi),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.testTag("emi_result_value")
                    )
                }
            }

            // Principal vs Interest Donut Chart
            PrincipalInterestDonutChart(
                principal = uiState.emiAmount,
                interest = uiState.emiResult.totalInterest,
                totalPayment = uiState.emiResult.totalPayment,
                language = uiState.language
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            // Loan Amount Slider + Direct Input
            SliderInputBlock(
                label = if (isHi) "Loan Amount (₹)" else "Loan Amount (₹)",
                displayValue = LoanCalculators.formatInr(uiState.emiAmount),
                sliderValue = uiState.emiAmount.toFloat().coerceIn(10_000f, 10_000_000f),
                valueRange = 10_000f..10_000_000f,
                onSliderChange = { v ->
                    val snapped = ((v / 10_000f).roundToLong() * 10_000L).toDouble()
                    viewModel.updateEmiInputs(amount = snapped)
                },
                textValue = uiState.emiAmount.roundToLong().toString(),
                onTextChange = { str ->
                    str.toDoubleOrNull()?.let { viewModel.updateEmiInputs(amount = it) }
                },
                prefix = "₹",
                allowDecimal = false,
                testTag = "emi_amount_input"
            )

            // Interest Rate Slider + Direct Input
            SliderInputBlock(
                label = if (isHi) "Interest Rate (% salana)" else "Interest Rate (% per annum)",
                displayValue = "${String.format("%.1f", uiState.emiRate)}%",
                sliderValue = uiState.emiRate.toFloat().coerceIn(1f, 30f),
                valueRange = 1f..30f,
                onSliderChange = { v ->
                    val snapped = (v * 10f).roundToInt() / 10.0
                    viewModel.updateEmiInputs(rate = snapped)
                },
                textValue = String.format("%.1f", uiState.emiRate),
                onTextChange = { str ->
                    str.toDoubleOrNull()?.let { viewModel.updateEmiInputs(rate = it) }
                },
                suffix = "% p.a.",
                allowDecimal = true,
                testTag = "emi_rate_input"
            )

            // Tenure Slider + Direct Input
            SliderInputBlock(
                label = if (isHi) "Tenure (Saal)" else "Tenure (Years)",
                displayValue = "${uiState.emiTenureYears.roundToInt()} ${if (isHi) "Saal" else "Years"}",
                sliderValue = uiState.emiTenureYears.toFloat().coerceIn(1f, 30f),
                valueRange = 1f..30f,
                onSliderChange = { v ->
                    viewModel.updateEmiInputs(tenureYears = v.roundToInt().toDouble())
                },
                textValue = uiState.emiTenureYears.roundToInt().toString(),
                onTextChange = { str ->
                    str.toDoubleOrNull()?.let { viewModel.updateEmiInputs(tenureYears = it) }
                },
                suffix = if (isHi) "Saal" else "Yrs",
                allowDecimal = false,
                testTag = "emi_tenure_input"
            )
        }
    }
}

@Composable
private fun SliderInputBlock(
    label: String,
    displayValue: String,
    sliderValue: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onSliderChange: (Float) -> Unit,
    textValue: String,
    onTextChange: (String) -> Unit,
    prefix: String? = null,
    suffix: String? = null,
    allowDecimal: Boolean,
    testTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = displayValue,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = sliderValue,
            onValueChange = onSliderChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            )
        )
        LabeledNumberField(
            label = label,
            value = textValue,
            onValueChange = onTextChange,
            prefix = prefix,
            suffix = suffix,
            allowDecimal = allowDecimal,
            testTag = testTag
        )
    }
}

@Composable
private fun EligibilityCalculatorCard(
    uiState: LoanSaathiUiState,
    viewModel: LoanSaathiViewModel
) {
    val isHi = uiState.language == AppLanguage.HINGLISH

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isHi) "Loan Eligibility Calculator" else "Loan Eligibility Calculator",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (isHi) {
                    "Apni monthly income aur chal rahi EMIs ke hisaab se approx loan capacity check karein (FOIR ~50% standard rule)."
                } else {
                    "Estimate your approximate borrowing capacity based on net monthly income and existing EMIs (50% FOIR rule)."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isHi) "Approx Eligible Loan Amount" else "Approx Eligible Loan Amount",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = LoanCalculators.formatInr(uiState.eligResult.maxEligibleLoan),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.testTag("eligibility_result_value")
                    )
                }
            }

            StatSummaryRow(
                label = if (isHi) "Safe Monthly EMI Capacity" else "Safe Monthly EMI Capacity",
                value = LoanCalculators.formatInr(uiState.eligResult.safeMonthlyEmi),
                highlight = true
            )
            StatSummaryRow(
                label = if (isHi) "Assumed FOIR Limit" else "Assumed FOIR Limit",
                value = "50% of Net Income"
            )

            LabeledNumberField(
                label = if (isHi) "Mahine ki Net Income (₹)" else "Net Monthly Income (₹)",
                value = uiState.eligIncome,
                onValueChange = { viewModel.updateEligibilityInputs(income = it) },
                prefix = "₹",
                allowDecimal = false,
                testTag = "elig_income_input"
            )
            LabeledNumberField(
                label = if (isHi) "Pehle se chal rahi EMIs (₹/mahina)" else "Existing Monthly EMIs (₹/month)",
                value = uiState.eligExistingEmi,
                onValueChange = { viewModel.updateEligibilityInputs(existingEmi = it) },
                prefix = "₹",
                allowDecimal = false,
                testTag = "elig_existing_emi_input"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LabeledNumberField(
                    label = if (isHi) "Interest Rate (%)" else "Interest Rate (%)",
                    value = uiState.eligRate,
                    onValueChange = { viewModel.updateEligibilityInputs(rate = it) },
                    suffix = "%",
                    modifier = Modifier.weight(1f),
                    testTag = "elig_rate_input"
                )
                LabeledNumberField(
                    label = if (isHi) "Tenure (Saal)" else "Tenure (Years)",
                    value = uiState.eligTenure,
                    onValueChange = { viewModel.updateEligibilityInputs(tenure = it) },
                    suffix = if (isHi) "Saal" else "Yrs",
                    allowDecimal = false,
                    modifier = Modifier.weight(1f),
                    testTag = "elig_tenure_input"
                )
            }

            InfoTipBox(
                text = if (isHi) {
                    "Asli eligibility bank ki policy, CIBIL score, umra aur job/business profile par depend karti hai. Yeh sirf andaza hai."
                } else {
                    "Actual eligibility depends on bank policies, CIBIL score, age, and job/business profile. This is only an estimate."
                }
            )
        }
    }
}

@Composable
private fun PrepaymentCalculatorCard(
    uiState: LoanSaathiUiState,
    viewModel: LoanSaathiViewModel
) {
    val isHi = uiState.language == AppLanguage.HINGLISH

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isHi) "Prepayment Savings Calculator" else "Prepayment Savings Calculator",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (isHi) {
                    "Extra lump-sum ya har mahine thoda zyada paisa dene se kitna interest aur kitne mahine bachenge, dekhein."
                } else {
                    "See how much interest and loan tenure you can save with a lump-sum or extra monthly payment."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isHi) "Kul Byaaj ki Bachat (Interest Saved)" else "Total Interest Saved",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = LoanCalculators.formatInr(uiState.preResult.interestSaved),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.testTag("prepayment_saved_value")
                    )
                }
            }

            StatSummaryRow(
                label = if (isHi) "Normal Total Interest" else "Normal Total Interest",
                value = LoanCalculators.formatInr(uiState.preResult.normalInterest)
            )
            StatSummaryRow(
                label = if (isHi) "Prepayment ke Baad Interest" else "Interest After Prepayment",
                value = LoanCalculators.formatInr(uiState.preResult.newInterest)
            )
            StatSummaryRow(
                label = if (isHi) "Kitne Mahine Jaldi Khatam Hoga" else "Tenure Reduced By",
                value = "${uiState.preResult.monthsSaved} ${if (isHi) "Mahine" else "Months"} (${String.format("%.1f", uiState.preResult.monthsSaved / 12.0)} yrs)",
                highlight = true
            )

            LabeledNumberField(
                label = if (isHi) "Loan Amount (₹)" else "Loan Amount (₹)",
                value = uiState.preAmount,
                onValueChange = { viewModel.updatePrepaymentInputs(amount = it) },
                prefix = "₹",
                allowDecimal = false,
                testTag = "pre_amount_input"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LabeledNumberField(
                    label = if (isHi) "Interest Rate (%)" else "Interest Rate (%)",
                    value = uiState.preRate,
                    onValueChange = { viewModel.updatePrepaymentInputs(rate = it) },
                    suffix = "%",
                    modifier = Modifier.weight(1f),
                    testTag = "pre_rate_input"
                )
                LabeledNumberField(
                    label = if (isHi) "Tenure (Saal)" else "Tenure (Years)",
                    value = uiState.preTenure,
                    onValueChange = { viewModel.updatePrepaymentInputs(tenure = it) },
                    suffix = if (isHi) "Saal" else "Yrs",
                    allowDecimal = false,
                    modifier = Modifier.weight(1f),
                    testTag = "pre_tenure_input"
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LabeledNumberField(
                    label = if (isHi) "One-Time Prepayment (₹)" else "One-Time Prepayment (₹)",
                    value = uiState.preLumpSum,
                    onValueChange = { viewModel.updatePrepaymentInputs(lumpSum = it) },
                    prefix = "₹",
                    allowDecimal = false,
                    modifier = Modifier.weight(1.3f),
                    testTag = "pre_lumpsum_input"
                )
                LabeledNumberField(
                    label = if (isHi) "Kis Mahine?" else "Month #",
                    value = uiState.preMonth,
                    onValueChange = { viewModel.updatePrepaymentInputs(month = it) },
                    allowDecimal = false,
                    modifier = Modifier.weight(0.7f),
                    testTag = "pre_month_input"
                )
            }
            LabeledNumberField(
                label = if (isHi) "Har Mahine Extra EMI (₹/month)" else "Extra Monthly EMI (₹/month)",
                value = uiState.preExtraMonthly,
                onValueChange = { viewModel.updatePrepaymentInputs(extraMonthly = it) },
                prefix = "₹",
                allowDecimal = false,
                testTag = "pre_extra_monthly_input"
            )

            InfoTipBox(
                text = if (isHi) {
                    "Individual floating-rate home loans par RBI niyam ke tahat prepayment penalty zero hoti hai; fixed-rate loans me bank se confirm karein."
                } else {
                    "Individual floating-rate home loans carry zero prepayment penalty under RBI rules; verify charges with your bank for fixed-rate loans."
                }
            )
        }
    }
}

@Composable
private fun CompareLoansCard(
    uiState: LoanSaathiUiState,
    viewModel: LoanSaathiViewModel
) {
    val isHi = uiState.language == AppLanguage.HINGLISH
    val cmp = uiState.comparisonResult

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isHi) "2 Loans Side-by-Side Comparison" else "Compare 2 Loans Side-by-Side",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            // Winner Banner
            val winnerText = when (cmp.winnerBank) {
                1 -> if (isHi) {
                    "Bank A (Option 1) lagbhag ${LoanCalculators.formatInr(cmp.savingsAmount)} sasta padega (processing fee jodkar)!"
                } else {
                    "Bank A (Option 1) saves approx ${LoanCalculators.formatInr(cmp.savingsAmount)} including processing fees!"
                }
                2 -> if (isHi) {
                    "Bank B (Option 2) lagbhag ${LoanCalculators.formatInr(cmp.savingsAmount)} sasta padega (processing fee jodkar)!"
                } else {
                    "Bank B (Option 2) saves approx ${LoanCalculators.formatInr(cmp.savingsAmount)} including processing fees!"
                }
                else -> if (isHi) "Dono options ki total cost barabar hai." else "Both loan options cost the same."
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EmojiEvents,
                        contentDescription = "Winner",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = winnerText,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.testTag("compare_winner_banner")
                    )
                }
            }

            // Comparison Summary Table
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            ) {
                CompareTableRow(
                    metric = if (isHi) "Detail" else "Metric",
                    valA = "Bank A",
                    valB = "Bank B",
                    isHeader = true
                )
                CompareTableRow(
                    metric = "Monthly EMI",
                    valA = LoanCalculators.formatInr(cmp.emiA),
                    valB = LoanCalculators.formatInr(cmp.emiB)
                )
                CompareTableRow(
                    metric = if (isHi) "Total Interest" else "Total Interest",
                    valA = LoanCalculators.formatInr(cmp.interestA),
                    valB = LoanCalculators.formatInr(cmp.interestB)
                )
                CompareTableRow(
                    metric = "Processing Fee",
                    valA = LoanCalculators.formatInr(cmp.feeA),
                    valB = LoanCalculators.formatInr(cmp.feeB)
                )
                CompareTableRow(
                    metric = if (isHi) "Total Outflow" else "Total Outflow",
                    valA = LoanCalculators.formatInr(cmp.totalOutflowA),
                    valB = LoanCalculators.formatInr(cmp.totalOutflowB),
                    isBold = true
                )
            }

            // Inputs for Bank A and Bank B
            BankOptionInputBox(
                title = "Bank A (Option 1)",
                amount = uiState.cmpAmtA,
                rate = uiState.cmpRateA,
                tenure = uiState.cmpTenA,
                fee = uiState.cmpFeeA,
                isHi = isHi,
                onAmountChange = { viewModel.updateComparisonInputs(amtA = it) },
                onRateChange = { viewModel.updateComparisonInputs(rateA = it) },
                onTenureChange = { viewModel.updateComparisonInputs(tenA = it) },
                onFeeChange = { viewModel.updateComparisonInputs(feeA = it) },
                tagPrefix = "cmp_a"
            )

            BankOptionInputBox(
                title = "Bank B (Option 2)",
                amount = uiState.cmpAmtB,
                rate = uiState.cmpRateB,
                tenure = uiState.cmpTenB,
                fee = uiState.cmpFeeB,
                isHi = isHi,
                onAmountChange = { viewModel.updateComparisonInputs(amtB = it) },
                onRateChange = { viewModel.updateComparisonInputs(rateB = it) },
                onTenureChange = { viewModel.updateComparisonInputs(tenB = it) },
                onFeeChange = { viewModel.updateComparisonInputs(feeB = it) },
                tagPrefix = "cmp_b"
            )
        }
    }
}

@Composable
private fun CompareTableRow(
    metric: String,
    valA: String,
    valB: String,
    isHeader: Boolean = false,
    isBold: Boolean = false
) {
    val bg = when {
        isHeader -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        isBold -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.surface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val weight = if (isHeader || isBold) FontWeight.Bold else FontWeight.Normal
        Text(
            text = metric,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = weight,
            modifier = Modifier.weight(1.1f)
        )
        Text(
            text = valA,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = weight,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valB,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = weight,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun BankOptionInputBox(
    title: String,
    amount: String,
    rate: String,
    tenure: String,
    fee: String,
    isHi: Boolean,
    onAmountChange: (String) -> Unit,
    onRateChange: (String) -> Unit,
    onTenureChange: (String) -> Unit,
    onFeeChange: (String) -> Unit,
    tagPrefix: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AccountBalance,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LabeledNumberField(
                label = if (isHi) "Amount (₹)" else "Amount (₹)",
                value = amount,
                onValueChange = onAmountChange,
                prefix = "₹",
                allowDecimal = false,
                modifier = Modifier.weight(1.2f),
                testTag = "${tagPrefix}_amt"
            )
            LabeledNumberField(
                label = "Rate (%)",
                value = rate,
                onValueChange = onRateChange,
                suffix = "%",
                modifier = Modifier.weight(0.8f),
                testTag = "${tagPrefix}_rate"
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LabeledNumberField(
                label = if (isHi) "Tenure (Saal)" else "Tenure (Yrs)",
                value = tenure,
                onValueChange = onTenureChange,
                allowDecimal = false,
                modifier = Modifier.weight(1f),
                testTag = "${tagPrefix}_tenure"
            )
            LabeledNumberField(
                label = "Proc. Fee (%)",
                value = fee,
                onValueChange = onFeeChange,
                suffix = "%",
                modifier = Modifier.weight(1f),
                testTag = "${tagPrefix}_fee"
            )
        }
    }
}

@Composable
private fun InfoTipBox(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Outlined.Lightbulb,
            contentDescription = "Tip",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
