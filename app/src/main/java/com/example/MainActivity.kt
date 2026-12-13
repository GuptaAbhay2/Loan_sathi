package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppLanguage
import com.example.data.MainDestination
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.LoanSaathiTopBar
import com.example.ui.screens.AiSaathiScreen
import com.example.ui.screens.CalculatorsScreen
import com.example.ui.screens.LoanGyaanScreen
import com.example.ui.screens.LoansAndDocsScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.theme.LoanSaathiTheme
import com.example.viewmodel.LoanSaathiUiState
import com.example.viewmodel.LoanSaathiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE Compose UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            LoanSaathiTheme {
                LoanSaathiApp()
            }
        }
    }
}

private data class NavSpec(
    val destination: MainDestination,
    val labelHi: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_ITEMS = listOf(
    NavSpec(
        destination = MainDestination.CALCULATORS,
        labelHi = "Calc",
        labelEn = "Calc",
        selectedIcon = Icons.Filled.Calculate,
        unselectedIcon = Icons.Outlined.Calculate
    ),
    NavSpec(
        destination = MainDestination.LOANS,
        labelHi = "Loans",
        labelEn = "Loans",
        selectedIcon = Icons.Filled.AccountBalance,
        unselectedIcon = Icons.Outlined.AccountBalance
    ),
    NavSpec(
        destination = MainDestination.GYAAN,
        labelHi = "Gyaan",
        labelEn = "Guide",
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook
    ),
    NavSpec(
        destination = MainDestination.CHATBOT,
        labelHi = "AI Chat",
        labelEn = "AI Chat",
        selectedIcon = Icons.Filled.SmartToy,
        unselectedIcon = Icons.Outlined.SmartToy
    ),
    NavSpec(
        destination = MainDestination.PRIVACY,
        labelHi = "Privacy",
        labelEn = "Privacy",
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield
    )
)

@Composable
fun LoanSaathiApp(
    viewModel: LoanSaathiViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isHi = uiState.language == AppLanguage.HINGLISH

    // Return to primary Calculators tab when pressing system back from secondary tabs
    BackHandler(enabled = uiState.selectedDestination != MainDestination.CALCULATORS) {
        viewModel.selectDestination(MainDestination.CALCULATORS)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Column {
                    LoanSaathiTopBar(
                        language = uiState.language,
                        onToggleLanguage = { viewModel.toggleLanguage() }
                    )
                    DisclaimerBanner(language = uiState.language)
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = uiState.selectedDestination == item.destination
                            val label = if (isHi) item.labelHi else item.labelEn
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("nav_${item.destination.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = uiState.selectedDestination == item.destination
                            val label = if (isHi) item.labelHi else item.labelEn
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("nav_rail_${item.destination.route}")
                            )
                        }
                    }
                }

                // Centered responsive container for tablets/foldables
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        DestinationContent(
                            uiState = uiState,
                            viewModel = viewModel,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 840.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DestinationContent(
    uiState: LoanSaathiUiState,
    viewModel: LoanSaathiViewModel,
    modifier: Modifier = Modifier
) {
    when (uiState.selectedDestination) {
        MainDestination.CALCULATORS -> CalculatorsScreen(
            uiState = uiState,
            viewModel = viewModel,
            modifier = modifier
        )
        MainDestination.LOANS -> LoansAndDocsScreen(
            uiState = uiState,
            viewModel = viewModel,
            modifier = modifier
        )
        MainDestination.GYAAN -> LoanGyaanScreen(
            uiState = uiState,
            modifier = modifier
        )
        MainDestination.CHATBOT -> AiSaathiScreen(
            uiState = uiState,
            viewModel = viewModel,
            modifier = modifier
        )
        MainDestination.PRIVACY -> PrivacyScreen(
            uiState = uiState,
            viewModel = viewModel,
            modifier = modifier
        )
    }
}
