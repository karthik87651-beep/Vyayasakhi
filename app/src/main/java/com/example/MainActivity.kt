package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppScreen
import com.example.data.model.ThemeMode
import com.example.ui.VyayaUiState
import com.example.ui.VyayaViewModel
import com.example.ui.components.AddCategoryDialog
import com.example.ui.components.MonthSwitcher
import com.example.ui.components.ThemeToggleButton
import com.example.ui.components.TransactionModalSheet
import com.example.ui.components.VyayaLogo
import com.example.ui.screens.BudgetsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.VyayaTheme
import com.example.ui.theme.VyayaThemeTokens
import com.example.ui.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VyayaAppRoot()
        }
    }
}

private data class NavItem(
    val screen: AppScreen,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val vyayaNavItems = listOf(
    NavItem(AppScreen.DASHBOARD, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavItem(AppScreen.TRANSACTIONS, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    NavItem(AppScreen.BUDGETS, Icons.Filled.PieChart, Icons.Outlined.PieChartOutline),
    NavItem(AppScreen.INSIGHTS, Icons.Filled.Insights, Icons.Outlined.Insights),
    NavItem(AppScreen.SETTINGS, Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
private fun VyayaAppRoot(vm: VyayaViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDark = when (state.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val csvExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    try {
                        val csv = vm.buildCsvContent()
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(csv.toByteArray(Charsets.UTF_8))
                        }
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
                vm.showMessage(if (ok) "CSV exported successfully" else "Couldn't export CSV")
            }
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbarMessage()
        }
    }

    // Back gesture from secondary tabs returns to Dashboard
    if (state.currentScreen != AppScreen.DASHBOARD) {
        BackHandler {
            vm.navigateTo(AppScreen.DASHBOARD)
        }
    }

    VyayaTheme(darkTheme = isDark) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val isWide = maxWidth >= 760.dp

            if (isWide) {
                DesktopSidebarShell(
                    state = state,
                    isDark = isDark,
                    snackbarHostState = snackbarHostState,
                    onNavigate = vm::navigateTo,
                    onPrevMonth = vm::previousMonth,
                    onNextMonth = vm::nextMonth,
                    onToggleTheme = { vm.toggleDarkMode(isDark) },
                    onAddTransaction = vm::openAddTransactionModal,
                    onExportCsv = {
                        csvExportLauncher.launch("vyaya-export-${Formatters.todayIso()}.csv")
                    },
                    vm = vm
                )
            } else {
                MobileBottomNavShell(
                    state = state,
                    isDark = isDark,
                    snackbarHostState = snackbarHostState,
                    onNavigate = vm::navigateTo,
                    onPrevMonth = vm::previousMonth,
                    onNextMonth = vm::nextMonth,
                    onToggleTheme = { vm.toggleDarkMode(isDark) },
                    onAddTransaction = vm::openAddTransactionModal,
                    onExportCsv = {
                        csvExportLauncher.launch("vyaya-export-${Formatters.todayIso()}.csv")
                    },
                    vm = vm
                )
            }

            // Add / Edit Transaction Modal
            if (state.isTransactionModalOpen) {
                TransactionModalSheet(
                    editing = state.editingTransaction,
                    categories = state.categories,
                    currency = state.currency,
                    onDismiss = vm::closeTransactionModal,
                    onSave = vm::saveTransaction,
                    onAddNewCategory = vm::openAddCategoryDialog,
                    onEditCategoryStyle = vm::openEditCategoryDialog
                )
            }

            // Add / Customize Category Dialog
            if (state.isAddCategoryDialogOpen) {
                AddCategoryDialog(
                    editingCategory = state.editingCategory,
                    onDismiss = vm::closeAddCategoryDialog,
                    onCreate = vm::saveCategory
                )
            }
        }
    }
}

@Composable
private fun MobileBottomNavShell(
    state: VyayaUiState,
    isDark: Boolean,
    snackbarHostState: SnackbarHostState,
    onNavigate: (AppScreen) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToggleTheme: () -> Unit,
    onAddTransaction: () -> Unit,
    onExportCsv: () -> Unit,
    vm: VyayaViewModel
) {
    val vyaya = VyayaThemeTokens.colors
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTransaction,
                shape = RoundedCornerShape(18.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp),
                modifier = Modifier.testTag("fab_add_transaction")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = stringResource(R.string.cd_add_transaction),
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = vyaya.cardBorder, thickness = 0.8.dp)
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    vyayaNavItems.forEach { item ->
                        val selected = state.currentScreen == item.screen
                        NavigationBarItem(
                            selected = selected,
                            onClick = { onNavigate(item.screen) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.screen.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = item.screen.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = vyaya.accent,
                                selectedTextColor = vyaya.accent,
                                unselectedIconColor = vyaya.mutedText,
                                unselectedTextColor = vyaya.mutedText,
                                indicatorColor = vyaya.accentSoft
                            ),
                            modifier = Modifier.testTag("nav_${item.screen.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Clean minimal header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.currentScreen == AppScreen.DASHBOARD) {
                    VyayaLogo(compact = true)
                } else {
                    Text(
                        text = state.currentScreen.label,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = PlayfairDisplayFontFamily
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                ThemeToggleButton(isDark = isDark, onToggle = onToggleTheme)
            }

            if (state.currentScreen != AppScreen.SETTINGS) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    MonthSwitcher(
                        selectedMonth = state.selectedMonth,
                        onPrevious = onPrevMonth,
                        onNext = onNextMonth
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                ScreenHost(
                    state = state,
                    vm = vm,
                    onExportCsv = onExportCsv,
                    contentPadding = innerPadding
                )
            }
        }
    }
}

@Composable
private fun DesktopSidebarShell(
    state: VyayaUiState,
    isDark: Boolean,
    snackbarHostState: SnackbarHostState,
    onNavigate: (AppScreen) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToggleTheme: () -> Unit,
    onAddTransaction: () -> Unit,
    onExportCsv: () -> Unit,
    vm: VyayaViewModel
) {
    val vyaya = VyayaThemeTokens.colors
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // Slim calm left sidebar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.dp, Color.Transparent),
                modifier = Modifier
                    .width(232.dp)
                    .fillMaxHeight()
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 18.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VyayaLogo(modifier = Modifier.padding(horizontal = 4.dp))
                        Spacer(modifier = Modifier.height(22.dp))

                        Button(
                            onClick = onAddTransaction,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sidebar_add_transaction")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Entry")
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        vyayaNavItems.forEach { item ->
                            val selected = state.currentScreen == item.screen
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) vyaya.accentSoft else Color.Transparent)
                                    .clickable { onNavigate(item.screen) }
                                    .padding(horizontal = 14.dp)
                                    .testTag("sidebar_nav_${item.screen.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = null,
                                    tint = if (selected) vyaya.accent else vyaya.mutedText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = item.screen.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (selected) vyaya.accent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isDark) "Dark mode" else "Light mode",
                                style = MaterialTheme.typography.labelMedium,
                                color = vyaya.mutedText
                            )
                            ThemeToggleButton(isDark = isDark, onToggle = onToggleTheme)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(vyaya.cardBorder)
                    )
                }
            }

            // Main content area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1080.dp)
                        .padding(horizontal = 28.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.currentScreen.label,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = PlayfairDisplayFontFamily
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (state.currentScreen != AppScreen.SETTINGS) {
                        MonthSwitcher(
                            selectedMonth = state.selectedMonth,
                            onPrevious = onPrevMonth,
                            onNext = onNextMonth
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 1080.dp)
                ) {
                    ScreenHost(
                        state = state,
                        vm = vm,
                        onExportCsv = onExportCsv,
                        contentPadding = innerPadding
                    )
                }
            }
        }
    }
}

@Composable
private fun ScreenHost(
    state: VyayaUiState,
    vm: VyayaViewModel,
    onExportCsv: () -> Unit,
    contentPadding: PaddingValues
) {
    Crossfade(
        targetState = state.currentScreen,
        animationSpec = tween(durationMillis = 200),
        label = "screen_crossfade"
    ) { screen ->
        when (screen) {
            AppScreen.DASHBOARD -> DashboardScreen(
                state = state,
                onAddTransaction = vm::openAddTransactionModal,
                onEditTransaction = vm::openEditTransactionModal,
                onViewAllTransactions = { vm.navigateTo(AppScreen.TRANSACTIONS) },
                onRemoveSampleData = vm::removeSampleData,
                onDismissSampleBanner = vm::dismissSampleBanner,
                contentPadding = contentPadding
            )
            AppScreen.TRANSACTIONS -> TransactionsScreen(
                state = state,
                onSearchChange = vm::updateSearchQuery,
                onFilterType = vm::setFilterType,
                onFilterCategory = vm::setFilterCategory,
                onFilterDateRange = vm::setFilterDateRange,
                onClearFilters = vm::clearTransactionFilters,
                onSortChange = vm::setSortOrder,
                onAddTransaction = vm::openAddTransactionModal,
                onEditTransaction = vm::openEditTransactionModal,
                onDeleteTransaction = vm::deleteTransaction,
                contentPadding = contentPadding
            )
            AppScreen.BUDGETS -> BudgetsScreen(
                state = state,
                onSetBudget = vm::setBudget,
                onRemoveBudget = vm::removeBudget,
                contentPadding = contentPadding
            )
            AppScreen.INSIGHTS -> InsightsScreen(
                state = state,
                onAddTransaction = vm::openAddTransactionModal,
                contentPadding = contentPadding
            )
            AppScreen.SETTINGS -> SettingsScreen(
                state = state,
                onCurrencyChange = vm::setCurrency,
                onThemeModeChange = vm::setThemeMode,
                onAddCategory = vm::openAddCategoryDialog,
                onDeleteCustomCategory = vm::deleteCustomCategory,
                onExportCsv = onExportCsv,
                onRemoveSampleData = vm::removeSampleData,
                onClearAllData = vm::clearAllData,
                contentPadding = contentPadding
            )
        }
    }
}
