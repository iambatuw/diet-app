package com.sofraplan.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sofraplan.app.SofraPlanApplication
import com.sofraplan.app.data.model.CarbBase
import com.sofraplan.app.data.model.CuisineVibe
import com.sofraplan.app.data.model.DietPreference
import com.sofraplan.app.data.model.ExclusionTag
import com.sofraplan.app.data.model.KitchenEquipment
import com.sofraplan.app.data.model.MealSlot
import com.sofraplan.app.data.model.PlannedMeal
import com.sofraplan.app.data.model.Recipe
import com.sofraplan.app.data.model.SwipeDecision
import com.sofraplan.app.data.model.TemperaturePref
import com.sofraplan.app.data.model.TurkishMarket
import com.sofraplan.app.data.model.UserAccount
import com.sofraplan.app.data.model.UserPreferences
import com.sofraplan.app.data.model.WeeklyMealPlan
import com.sofraplan.app.data.model.normalizeMainMealSlots
import com.sofraplan.app.data.planner.MealPlannerEngine
import com.sofraplan.app.data.store.AuthResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.security.SecureRandom
import java.time.LocalDate
import kotlin.math.abs

data class SwapPickerState(
    val dayIndex: Int,
    val plannedMeal: PlannedMeal,
    val candidates: List<Recipe>
)

data class SofraUiState(
    val isLoading: Boolean = true,
    val activeAccount: UserAccount? = null,
    val preferences: UserPreferences = UserPreferences(),
    val currentPlan: WeeklyMealPlan? = null,
    val onboardingStep: Int = 1,
    val authError: String? = null,
    val authLoading: Boolean = false,
    val swipeHistory: List<CuisineVibe> = emptyList(),
    val isGeneratingPlan: Boolean = false,
    val generationStage: Int = 0,
    val selectedDayIndex: Int = 0,
    val swapPicker: SwapPickerState? = null
)

class SofraViewModel(application: Application) : AndroidViewModel(application) {

    private val store = (application as SofraPlanApplication).store

    private val _uiState = MutableStateFlow(SofraUiState())
    val uiState: StateFlow<SofraUiState> = _uiState.asStateFlow()

    private var pendingPrefsWrites = 0
    private val prefsSaveMutex = Mutex()

    init {
        viewModelScope.launch {
            store.sessionFlow.collect { snapshot ->
                _uiState.update { state ->
                    val acceptRemotePrefs = pendingPrefsWrites == 0 && !state.isGeneratingPlan
                    state.copy(
                        isLoading = false,
                        activeAccount = snapshot.activeAccount,
                        preferences = if (acceptRemotePrefs) snapshot.preferences else state.preferences,
                        currentPlan = snapshot.currentPlan
                    )
                }
            }
        }
    }

    // ==================== AUTH ====================
    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun register(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null) }
            when (val res = store.register(email, password)) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(authLoading = false, onboardingStep = 1)
                }
                is AuthResult.Error -> _uiState.update {
                    it.copy(authLoading = false, authError = res.message)
                }
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null) }
            when (val res = store.login(email, password)) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(authLoading = false, onboardingStep = 1)
                }
                is AuthResult.Error -> _uiState.update {
                    it.copy(authLoading = false, authError = res.message)
                }
            }
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null) }
            store.continueAsGuest()
            _uiState.update { it.copy(authLoading = false, onboardingStep = 1) }
        }
    }

    fun logout() {
        viewModelScope.launch {
            store.logout()
            _uiState.update { it.copy(onboardingStep = 1, selectedDayIndex = 0, swapPicker = null) }
        }
    }

    // ==================== ONBOARDING ====================
    fun goToStep(step: Int) {
        _uiState.update { it.copy(onboardingStep = step.coerceIn(1, 10)) }
    }

    fun nextStep() {
        val current = _uiState.value.onboardingStep
        if (current == 9) {
            goToStep(10)
            startPlanGeneration(reduceMotion = _uiState.value.preferences.batteryFriendlyMode)
        } else {
            goToStep(current + 1)
        }
    }

    fun previousStep() {
        val current = _uiState.value.onboardingStep
        if (current > 1 && !_uiState.value.isGeneratingPlan) {
            goToStep(current - 1)
        }
    }

    private fun updatePrefs(transform: (UserPreferences) -> UserPreferences) {
        lateinit var updated: UserPreferences
        _uiState.update { state ->
            updated = transform(state.preferences)
            state.copy(preferences = updated)
        }
        pendingPrefsWrites += 1
        viewModelScope.launch {
            prefsSaveMutex.withLock {
                try {
                    store.savePreferences(updated)
                } finally {
                    pendingPrefsWrites = (pendingPrefsWrites - 1).coerceAtLeast(0)
                }
            }
        }
    }

    fun selectMarket(market: TurkishMarket) = updatePrefs { it.copy(market = market) }

    fun updatePersonCount(count: Int) = updatePrefs { prefs ->
        val safeCount = count.coerceIn(1, 10)
        val prevSuggested = (prefs.personCount * 1650 * prefs.market.priceMultiplier).toInt()
            .coerceIn(1200, 10000)
        val newSuggested = (safeCount * 1650 * prefs.market.priceMultiplier).toInt()
            .coerceIn(1200, 10000)
        val keepCustomBudget = prefs.weeklyBudgetTl != 3500 && abs(prefs.weeklyBudgetTl - prevSuggested) > 150
        prefs.copy(
            personCount = safeCount,
            weeklyBudgetTl = if (keepCustomBudget) prefs.weeklyBudgetTl else newSuggested
        )
    }

    fun updateHasKids(hasKids: Boolean) = updatePrefs { it.copy(hasKids = hasKids) }

    fun updateWeeklyBudget(budgetTl: Int) = updatePrefs {
        it.copy(weeklyBudgetTl = budgetTl.coerceIn(500, 50000))
    }

    fun toggleMealSlot(slot: MealSlot) = updatePrefs { prefs ->
        val currentSlots = normalizeMainMealSlots(prefs.mealSlots)
        val enabledCount = currentSlots.count { it.enabled }
        val updated = currentSlots.map { cfg ->
            if (cfg.slot == slot) {
                if (cfg.enabled && enabledCount <= 1) cfg else cfg.copy(enabled = !cfg.enabled)
            } else cfg
        }
        prefs.copy(mealSlots = updated)
    }

    fun applyMealSlotPreset(enabledSlots: Set<MealSlot>) = updatePrefs { prefs ->
        val currentSlots = normalizeMainMealSlots(prefs.mealSlots)
        val updated = currentSlots.map { cfg ->
            cfg.copy(enabled = cfg.slot in enabledSlots)
        }
        prefs.copy(mealSlots = if (updated.any { it.enabled }) updated else currentSlots)
    }

    fun updateSlotTemperature(slot: MealSlot, temp: TemperaturePref) = updatePrefs { prefs ->
        prefs.copy(
            mealSlots = normalizeMainMealSlots(prefs.mealSlots).map {
                if (it.slot == slot) it.copy(temperature = temp) else it
            }
        )
    }

    fun updateCalorieTarget(calories: Int) = updatePrefs {
        it.copy(dailyCalorieTarget = calories.coerceIn(1200, 4200))
    }

    fun updateProteinMin(proteinGrams: Int) = updatePrefs {
        it.copy(dailyProteinMinGrams = proteinGrams.coerceIn(40, 250))
    }

    private fun autoTagsForDiet(diet: DietPreference): Set<ExclusionTag> = when (diet) {
        DietPreference.VEJETARYEN -> setOf(
            ExclusionTag.KIRMIZI_ET,
            ExclusionTag.KUMES,
            ExclusionTag.DENIZ_URUNLERI
        )
        DietPreference.VEGAN -> setOf(
            ExclusionTag.KIRMIZI_ET,
            ExclusionTag.KUMES,
            ExclusionTag.DENIZ_URUNLERI,
            ExclusionTag.SUT_URUNU,
            ExclusionTag.YUMURTA
        )
        DietPreference.PESKETARYEN -> setOf(
            ExclusionTag.KIRMIZI_ET,
            ExclusionTag.KUMES
        )
        else -> emptySet()
    }

    fun selectDiet(diet: DietPreference) = updatePrefs { prefs ->
        val previousAuto = autoTagsForDiet(prefs.dietPreference)
        val nextExclusions = (prefs.excludedTags - previousAuto) + autoTagsForDiet(diet)
        prefs.copy(dietPreference = diet, excludedTags = nextExclusions)
    }

    fun toggleCarbBase(carbBase: CarbBase) = updatePrefs { prefs ->
        val next = prefs.preferredCarbs.toMutableSet()
        if (carbBase in next) {
            if (next.size > 1) next.remove(carbBase)
        } else {
            next.add(carbBase)
        }
        prefs.copy(preferredCarbs = next)
    }

    fun toggleExclusion(tag: ExclusionTag) = updatePrefs { prefs ->
        val next = prefs.excludedTags.toMutableSet()
        if (tag in next) next.remove(tag) else next.add(tag)
        prefs.copy(excludedTags = next)
    }

    fun toggleAllergy(item: String) = updatePrefs { prefs ->
        val next = prefs.dislikedOrAllergies.toMutableSet()
        if (item in next) next.remove(item) else next.add(item)
        prefs.copy(dislikedOrAllergies = next)
    }

    fun addCustomAllergy(raw: String) {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return
        updatePrefs { prefs ->
            prefs.copy(dislikedOrAllergies = prefs.dislikedOrAllergies + trimmed)
        }
    }

    fun recordSwipeDecision(vibe: CuisineVibe, decision: SwipeDecision) {
        _uiState.update { it.copy(swipeHistory = it.swipeHistory + vibe) }
        updatePrefs { prefs ->
            val next = prefs.cuisineDecisions.toMutableMap()
            next[vibe] = decision
            prefs.copy(cuisineDecisions = next)
        }
    }

    fun skipRemainingSwipes(remaining: List<CuisineVibe>) {
        if (remaining.isEmpty()) return
        _uiState.update { it.copy(swipeHistory = it.swipeHistory + remaining) }
        updatePrefs { prefs ->
            val next = prefs.cuisineDecisions.toMutableMap()
            remaining.forEach { vibe -> next[vibe] = SwipeDecision.LESS }
            prefs.copy(cuisineDecisions = next)
        }
    }

    fun updateCuisineDecisionFromSummary(vibe: CuisineVibe, decision: SwipeDecision) {
        updatePrefs { prefs ->
            val next = prefs.cuisineDecisions.toMutableMap()
            next[vibe] = decision
            prefs.copy(cuisineDecisions = next)
        }
    }

    fun undoLastSwipe() {
        val last = _uiState.value.swipeHistory.lastOrNull() ?: return
        _uiState.update { it.copy(swipeHistory = it.swipeHistory.dropLast(1)) }
        updatePrefs { prefs ->
            val next = prefs.cuisineDecisions.toMutableMap()
            next.remove(last)
            prefs.copy(cuisineDecisions = next)
        }
    }

    fun resetSwipeDeck() {
        _uiState.update { it.copy(swipeHistory = emptyList()) }
        updatePrefs { it.copy(cuisineDecisions = emptyMap()) }
    }

    fun toggleEquipment(equipment: KitchenEquipment) = updatePrefs { prefs ->
        val next = prefs.kitchenEquipment.toMutableSet()
        if (equipment in next) next.remove(equipment) else next.add(equipment)
        prefs.copy(kitchenEquipment = next)
    }

    // ==================== AI PLAN GENERATION ====================
    fun startPlanGeneration(reduceMotion: Boolean = false) {
        if (_uiState.value.isGeneratingPlan) return
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPlan = true, generationStage = 0) }
            val stepDelay = if (reduceMotion) 180L else 520L

            for (stage in 1..4) {
                delay(stepDelay)
                _uiState.update { it.copy(generationStage = stage) }
            }

            val rawPrefs = _uiState.value.preferences
            val normalizedSlots = normalizeMainMealSlots(rawPrefs.mealSlots)
            val prefs = rawPrefs.copy(
                mealSlots = normalizedSlots,
                plannerSeed = if (rawPrefs.plannerSeed == 0L) {
                    SecureRandom().nextLong().let { if (it == 0L) 1L else it }
                } else {
                    rawPrefs.plannerSeed
                }
            )
            val nextWeekNumber = prefs.weekCounter + 1
            val plan = MealPlannerEngine.generateWeeklyPlan(
                prefs = prefs,
                startDate = LocalDate.now(),
                weekNumber = nextWeekNumber
            )

            val usedIds = plan.days.flatMap { d -> d.meals.map { it.recipeId } }.distinct()
            val updatedHistory = (prefs.recentRecipeHistory + usedIds).takeLast(160)
            val updatedPrefs = prefs.copy(
                onboardingCompleted = true,
                weekCounter = nextWeekNumber,
                recentRecipeHistory = updatedHistory
            )

            prefsSaveMutex.withLock {
                store.savePreferences(updatedPrefs)
                store.saveWeeklyPlan(plan)
            }

            delay(if (reduceMotion) 120L else 380L)
            _uiState.update {
                it.copy(
                    isGeneratingPlan = false,
                    generationStage = 5,
                    preferences = updatedPrefs,
                    currentPlan = plan,
                    selectedDayIndex = 0
                )
            }
        }
    }

    fun generateFreshNewWeek(reduceMotion: Boolean) {
        viewModelScope.launch {
            val prefs = _uiState.value.preferences.copy(onboardingCompleted = false)
            _uiState.update { it.copy(preferences = prefs, onboardingStep = 10) }
            startPlanGeneration(reduceMotion = reduceMotion)
        }
    }

    fun restartOnboarding() {
        updatePrefs { it.copy(onboardingCompleted = false) }
        _uiState.update { it.copy(onboardingStep = 1) }
    }

    fun cancelOnboardingEdit() {
        if (_uiState.value.currentPlan != null && !_uiState.value.isGeneratingPlan) {
            updatePrefs { it.copy(onboardingCompleted = true) }
        }
    }

    // ==================== MAIN APP ACTIONS ====================
    fun selectDay(index: Int) {
        _uiState.update { it.copy(selectedDayIndex = index.coerceIn(0, 6)) }
    }

    fun openSwapPicker(dayIndex: Int, plannedMeal: PlannedMeal) {
        val plan = _uiState.value.currentPlan ?: return
        val day = plan.days.firstOrNull { it.dayIndex == dayIndex } ?: return
        if (day.swapsUsed >= day.maxSwapsPerDay) return

        val candidates = MealPlannerEngine.getSwapCandidates(
            currentRecipeId = plannedMeal.recipeId,
            slot = plannedMeal.slot,
            prefs = _uiState.value.preferences
        )
        _uiState.update {
            it.copy(
                swapPicker = SwapPickerState(
                    dayIndex = dayIndex,
                    plannedMeal = plannedMeal,
                    candidates = candidates
                )
            )
        }
    }

    fun dismissSwapPicker() {
        _uiState.update { it.copy(swapPicker = null) }
    }

    fun confirmMealSwap(newRecipeId: String) {
        val picker = _uiState.value.swapPicker ?: return
        val plan = _uiState.value.currentPlan ?: return
        val updated = MealPlannerEngine.swapMealInPlan(
            plan = plan,
            dayIndex = picker.dayIndex,
            mealId = picker.plannedMeal.id,
            newRecipeId = newRecipeId,
            prefs = _uiState.value.preferences
        )
        _uiState.update { it.copy(currentPlan = updated, swapPicker = null) }
        if (updated != plan) {
            updatePrefs { p ->
                p.copy(recentRecipeHistory = (p.recentRecipeHistory + newRecipeId).takeLast(160))
            }
        }
        viewModelScope.launch {
            store.saveWeeklyPlan(updated)
        }
    }

    fun toggleShoppingItem(key: String) {
        val plan = _uiState.value.currentPlan ?: return
        val nextChecked = plan.checkedShoppingKeys.toMutableSet()
        if (key in nextChecked) nextChecked.remove(key) else nextChecked.add(key)
        val updated = plan.copy(checkedShoppingKeys = nextChecked)
        _uiState.update { it.copy(currentPlan = updated) }
        viewModelScope.launch {
            store.saveWeeklyPlan(updated)
        }
    }

    fun toggleHomeInventoryItem(key: String) = updatePrefs { prefs ->
        val next = prefs.homeInventoryKeys.toMutableSet()
        if (key in next) next.remove(key) else next.add(key)
        prefs.copy(homeInventoryKeys = next)
    }

    fun clearHomeInventory() = updatePrefs { prefs ->
        if (prefs.homeInventoryKeys.isEmpty()) prefs else prefs.copy(homeInventoryKeys = emptySet())
    }

    fun toggleBatteryFriendlyMode(enabled: Boolean) {
        updatePrefs { it.copy(batteryFriendlyMode = enabled) }
    }

    fun updateGeminiApiKey(key: String) = Unit
}
