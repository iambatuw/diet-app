package com.sofraplan.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sofraplan.app.data.model.Recipe
import com.sofraplan.app.data.planner.ShoppingListAggregator
import com.sofraplan.app.ui.SofraViewModel
import com.sofraplan.app.ui.motion.LocalMotionConfig
import com.sofraplan.app.ui.motion.rememberBatteryAwareMotionConfig
import com.sofraplan.app.ui.screens.AuthScreen
import com.sofraplan.app.ui.screens.OnboardingFlowHost
import com.sofraplan.app.ui.screens.ProfileSettingsScreen
import com.sofraplan.app.ui.screens.RecipeDetailScreen
import com.sofraplan.app.ui.screens.ShoppingListScreen
import com.sofraplan.app.ui.screens.WeeklyPlanScreen
import com.sofraplan.app.ui.theme.LocalSofraPalette
import com.sofraplan.app.ui.theme.SofraPlanTheme

private enum class MainTab(val label: String) {
    PLAN("Haftalık Plan"),
    SHOPPING("Alışveriş"),
    PROFILE("Profil")
}

private data class RecipeDetailRoute(
    val recipe: Recipe,
    val dateLabel: String,
    val slotLabel: String
)

class MainActivity : ComponentActivity() {

    private val viewModel: SofraViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color(0xFFFFFBF5).toArgb(),
                Color(0xFFFFFBF5).toArgb()
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color(0xFFFFFFFF).toArgb(),
                Color(0xFFFFFFFF).toArgb()
            )
        )

        setContent {
            SofraPlanTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val motionConfig = rememberBatteryAwareMotionConfig(
                    userBatteryFriendlyMode = uiState.preferences.batteryFriendlyMode
                )

                CompositionLocalProvider(LocalMotionConfig provides motionConfig) {
                    SofraRootScreen(
                        viewModel = viewModel,
                        uiState = uiState
                    )
                }
            }
        }
    }
}

@Composable
private fun SofraRootScreen(
    viewModel: SofraViewModel,
    uiState: com.sofraplan.app.ui.SofraUiState
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current

    var selectedTab by remember { mutableStateOf(MainTab.PLAN) }
    var detailRoute by remember { mutableStateOf<RecipeDetailRoute?>(null) }

    when {
        uiState.isLoading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.canvas),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = palette.primary)
            }
        }

        uiState.activeAccount == null -> {
            AuthScreen(
                authError = uiState.authError,
                isLoading = uiState.authLoading,
                onLogin = viewModel::login,
                onRegister = viewModel::register,
                onContinueAsGuest = viewModel::continueAsGuest,
                onClearError = viewModel::clearAuthError
            )
        }

        !uiState.preferences.onboardingCompleted || uiState.currentPlan == null || uiState.isGeneratingPlan -> {
            BackHandler(
                enabled = !uiState.isGeneratingPlan && (uiState.onboardingStep > 1 || uiState.currentPlan != null)
            ) {
                if (uiState.onboardingStep > 1) {
                    viewModel.previousStep()
                } else {
                    viewModel.cancelOnboardingEdit()
                }
            }
            OnboardingFlowHost(
                step = uiState.onboardingStep,
                preferences = uiState.preferences,
                canUndoSwipe = uiState.swipeHistory.isNotEmpty(),
                generationStage = uiState.generationStage,
                onBack = viewModel::previousStep,
                onNext = viewModel::nextStep,
                onSelectMarket = viewModel::selectMarket,
                onPersonCountChange = viewModel::updatePersonCount,
                onHasKidsChange = viewModel::updateHasKids,
                onBudgetChange = viewModel::updateWeeklyBudget,
                onToggleSlot = viewModel::toggleMealSlot,
                onApplySlotPreset = viewModel::applyMealSlotPreset,
                onSlotTempChange = viewModel::updateSlotTemperature,
                onCalorieChange = viewModel::updateCalorieTarget,
                onProteinMinChange = viewModel::updateProteinMin,
                onSelectDiet = viewModel::selectDiet,
                onToggleCarb = viewModel::toggleCarbBase,
                onToggleExclusion = viewModel::toggleExclusion,
                onToggleAllergy = viewModel::toggleAllergy,
                onAddCustomAllergy = viewModel::addCustomAllergy,
                onSwipeCuisine = viewModel::recordSwipeDecision,
                onSkipRemainingSwipes = viewModel::skipRemainingSwipes,
                onUpdateSwipeFromSummary = viewModel::updateCuisineDecisionFromSummary,
                onUndoSwipe = viewModel::undoLastSwipe,
                onResetSwipeDeck = viewModel::resetSwipeDeck,
                onToggleEquipment = viewModel::toggleEquipment,
                onReturnToPlan = if (uiState.currentPlan != null) viewModel::cancelOnboardingEdit else null
            )
        }

        detailRoute != null -> {
            val route = detailRoute!!
            BackHandler { detailRoute = null }
            RecipeDetailScreen(
                recipe = route.recipe,
                dateLabel = route.dateLabel,
                slotLabel = route.slotLabel,
                personCount = uiState.currentPlan.personCount,
                onBack = { detailRoute = null }
            )
        }

        else -> {
            val plan = uiState.currentPlan
            val remainingShoppingCount = remember(plan, uiState.preferences.homeInventoryKeys) {
                ShoppingListAggregator.buildCategorizedList(plan, uiState.preferences.homeInventoryKeys)
                    .values
                    .flatten()
                    .count { !it.isChecked && !it.isInHomeInventory }
            }
            BackHandler(enabled = selectedTab != MainTab.PLAN) {
                selectedTab = MainTab.PLAN
            }
            Scaffold(
                containerColor = palette.canvas,
                bottomBar = {
                    Box {
                        NavigationBar(
                            containerColor = palette.surface,
                            tonalElevation = 0.dp
                        ) {
                            MainTab.entries.forEach { tab ->
                                val icon = when (tab) {
                                    MainTab.PLAN -> Icons.Rounded.CalendarMonth
                                    MainTab.SHOPPING -> Icons.Rounded.ShoppingBag
                                    MainTab.PROFILE -> Icons.Rounded.Person
                                }
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = { selectedTab = tab },
                                    icon = {
                                        if (tab == MainTab.SHOPPING && remainingShoppingCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(
                                                        containerColor = palette.primary,
                                                        contentColor = Color.White
                                                    ) {
                                                        Text(remainingShoppingCount.toString())
                                                    }
                                                }
                                            ) {
                                                Icon(icon, contentDescription = tab.label)
                                            }
                                        } else {
                                            Icon(icon, contentDescription = tab.label)
                                        }
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = palette.primary,
                                        selectedTextColor = palette.primaryPressed,
                                        indicatorColor = palette.primarySoft,
                                        unselectedIconColor = palette.inkMuted,
                                        unselectedTextColor = palette.inkSecondary
                                    )
                                )
                            }
                        }
                        HorizontalDivider(
                            color = palette.borderSubtle,
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (selectedTab) {
                        MainTab.PLAN -> WeeklyPlanScreen(
                            plan = plan,
                            preferences = uiState.preferences,
                            selectedDayIndex = uiState.selectedDayIndex,
                            swapPicker = uiState.swapPicker,
                            onSelectDay = viewModel::selectDay,
                            onOpenRecipe = { recipe, dateLabel, slotLabel ->
                                detailRoute = RecipeDetailRoute(recipe, dateLabel, slotLabel)
                            },
                            onRequestSwap = viewModel::openSwapPicker,
                            onConfirmSwap = viewModel::confirmMealSwap,
                            onDismissSwap = viewModel::dismissSwapPicker,
                            onGenerateNewWeek = { viewModel.generateFreshNewWeek(motion.reduceMotion) },
                            onEditPreferences = {
                                detailRoute = null
                                viewModel.restartOnboarding()
                            }
                        )

                        MainTab.SHOPPING -> ShoppingListScreen(
                            plan = plan,
                            preferences = uiState.preferences,
                            onToggleItem = viewModel::toggleShoppingItem,
                            onToggleHomeInventory = viewModel::toggleHomeInventoryItem,
                            onClearHomeInventory = viewModel::clearHomeInventory
                        )

                        MainTab.PROFILE -> ProfileSettingsScreen(
                            account = uiState.activeAccount,
                            preferences = uiState.preferences,
                            onEditPreferences = {
                                detailRoute = null
                                viewModel.restartOnboarding()
                            },
                            onGenerateNewWeek = {
                                selectedTab = MainTab.PLAN
                                viewModel.generateFreshNewWeek(motion.reduceMotion)
                            },
                            onLogout = {
                                detailRoute = null
                                selectedTab = MainTab.PLAN
                                viewModel.logout()
                            },
                            onUpdateBudget = viewModel::updateWeeklyBudget
                        )
                    }
                }
            }
        }
    }
}
