package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.viewmodel.LoanSaathiUiState
import com.example.viewmodel.LoanSaathiViewModel

@Composable
fun PrivacyScreen(
    uiState: LoanSaathiUiState,
    viewModel: LoanSaathiViewModel,
    modifier: Modifier = Modifier
) {
    val isHi = uiState.language == AppLanguage.HINGLISH
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(if (isHi) "Local Data Clear Karein?" else "Clear Local App Data?")
            },
            text = {
                Text(
                    if (isHi) {
                        "Isse aapki language setting, document checklist ticks aur aaj ka local AI quota reset ho jaayega."
                    } else {
                        "This will erase your saved language preference, document checklist ticks, and local AI quota counter."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        viewModel.clearAllLocalData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_clear_data_button")
                ) {
                    Text(if (isHi) "Haan, Clear Karein" else "Yes, Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(if (isHi) "Cancel" else "Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (uiState.dataClearedMessage) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = if (isHi) "Aapka saara local app data clear ho gaya hai." else "All local app data has been cleared.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        TextButton(onClick = { viewModel.dismissDataClearedBanner() }) {
                            Text("OK")
                        }
                    }
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Text(
                        text = if (isHi) "Privacy Policy & Disclaimer" else "Privacy Policy & Disclaimer",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "India DPDP Act, 2023 Compliant",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        item {
            PolicySectionCard(
                icon = Icons.Outlined.Gavel,
                title = if (isHi) "1. Important Disclaimer" else "1. Important Disclaimer",
                bullets = if (isHi) {
                    listOf(
                        "Yeh sirf jaankari aur calculator hai, financial advice nahi. Rates approximate hain, bank se confirm karein.",
                        "LoanSaathi koi bank, NBFC ya loan broker nahi hai. Hum loan approve ya disburse nahi karte aur kabhi bhi approval guarantee nahi dete.",
                        "Final interest rate, processing fee, APR aur shartein hamesha bank dwara diye jaane wale Key Fact Statement (KFS) me confirm karein."
                    )
                } else {
                    listOf(
                        "This app is strictly for general information and calculation, not financial advice. Rates are approximate; always confirm with your bank.",
                        "LoanSaathi is not a bank, NBFC, or loan broker. We never guarantee loan approval or disburse loans.",
                        "Always verify final interest rates, APR, fees, and terms in your bank's RBI-mandated Key Fact Statement (KFS)."
                    )
                }
            )
        }

        item {
            PolicySectionCard(
                icon = Icons.Outlined.PrivacyTip,
                title = if (isHi) "2. Data Privacy (DPDP Act, 2023 - India)" else "2. Data Privacy (DPDP Act, 2023 - India)",
                bullets = if (isHi) {
                    listOf(
                        "No Sensitive Personal Data Stored: LoanSaathi aapka PAN, Aadhaar, Bank Account Number, Mobile Number, Salary Slip ya OTP store nahi karta.",
                        "Calculators 100% Local Hain: EMI, Eligibility, Prepayment aur Comparison me daale gaye numbers sirf aapke phone par calculate hote hain, kisi server par nahi bheje jaate.",
                        "Hybrid AI Privacy: 100 FAQs aapke device par offline match hote hain. Naye sawal Firebase AI Logic (Gemini) ko bheje jaate hain; PAN/Aadhaar pattern automatically block kiya jaata hai.",
                        "Minimal Device Preferences: Sirf aapki language choice, document checklist ticks aur daily AI limit count locally device me save hote hain.",
                        "External Portals: Official government websites (JanSamarth, Udyam, RBI CMS, DigiLocker) open karne par unki apni privacy policy lagu hoti hai."
                    )
                } else {
                    listOf(
                        "Zero Sensitive PII Stored: LoanSaathi never collects or stores your PAN, Aadhaar, Bank Account Number, Salary Slips, or OTP.",
                        "100% On-Device Calculators: All calculator inputs stay on your phone and are never uploaded to any server.",
                        "Hybrid AI Privacy: Common questions resolve locally via 100 bundled FAQs. New queries use Firebase AI Logic (Gemini), with an on-device privacy guard blocking PAN/Aadhaar patterns.",
                        "Minimal Local Storage: Only your language preference, document checklist ticks, and daily AI message counter are stored locally via DataStore.",
                        "External Portals: Official government portals open in your browser under their own privacy policies."
                    )
                }
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isHi) "3. Aapke Adhikar & Local Data Reset" else "3. Your Rights & Data Erasure",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isHi) {
                            "DPDP Act ke tahat aapko apne device me save kiye gaye local preferences (checklist ticks, language, quota) ko kabhi bhi turant delete karne ka poora adhikar hai."
                        } else {
                            "Under India's DPDP Act, you have full control to erase your local app preferences (checklist ticks, language, and daily counter) anytime."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { showResetDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("clear_local_data_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteForever,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHi) "Clear All Local App Data" else "Clear All Local App Data",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PolicySectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    bullets: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            bullets.forEach { bullet ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = bullet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
