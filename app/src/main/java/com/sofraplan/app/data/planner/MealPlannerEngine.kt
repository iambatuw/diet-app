package com.sofraplan.app.data.planner

import com.sofraplan.app.data.catalog.RecipeCatalog
import com.sofraplan.app.data.model.CuisineVibe
import com.sofraplan.app.data.model.DayPlan
import com.sofraplan.app.data.model.DietPreference
import com.sofraplan.app.data.model.MealSlot
import com.sofraplan.app.data.model.MealSlotConfig
import com.sofraplan.app.data.model.PlannedMeal
import com.sofraplan.app.data.model.Recipe
import com.sofraplan.app.data.model.SwipeDecision
import com.sofraplan.app.data.model.TemperaturePref
import com.sofraplan.app.data.model.UserPreferences
import com.sofraplan.app.data.model.WeeklyMealPlan
import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

data class SlotNutritionTarget(
    val slot: MealSlot,
    val temperature: TemperaturePref,
    val targetCalories: Int,
    val minProteinGrams: Int
)

object MealPlannerEngine {

    fun calculateSlotTargets(prefs: UserPreferences): List<SlotNutritionTarget> {
        val enabled = prefs.mealSlots.filter { it.enabled }
        if (enabled.isEmpty()) return emptyList()

        val totalCalWeight = enabled.sumOf { it.slot.defaultCalorieShare }.coerceAtLeast(0.01)
        val totalProtWeight = enabled.sumOf { it.slot.defaultProteinShare }.coerceAtLeast(0.01)

        return enabled.map { config ->
            val cal = ((config.slot.defaultCalorieShare / totalCalWeight) * prefs.dailyCalorieTarget).toInt()
            val prot = ((config.slot.defaultProteinShare / totalProtWeight) * prefs.dailyProteinMinGrams).toInt()
            SlotNutritionTarget(
                slot = config.slot,
                temperature = config.temperature,
                targetCalories = cal,
                minProteinGrams = prot
            )
        }
    }

    fun generateWeeklyPlan(
        prefs: UserPreferences,
        startDate: LocalDate = LocalDate.now(),
        weekNumber: Int = prefs.weekCounter + 1,
        geminiSuggestedIds: Map<Int, Map<MealSlot, String>>? = null
    ): WeeklyMealPlan {
        val slotTargets = calculateSlotTargets(prefs)
        val rng = Random(weekNumber * 7919L + startDate.toEpochDay())

        val weeklyUsageCounts = mutableMapOf<String, Int>()
        val lessCuisineUsage = mutableMapOf<String, Int>()
        val days = mutableListOf<DayPlan>()

        for (dayIdx in 0 until 7) {
            val dateIso = startDate.plusDays(dayIdx.toLong()).toString()
            val plannedMeals = mutableListOf<PlannedMeal>()

            for (target in slotTargets) {
                val suggestedId = geminiSuggestedIds?.get(dayIdx)?.get(target.slot)
                val suggestedValid = suggestedId?.let { id ->
                    RecipeCatalog.byId(id)?.takeIf {
                        passesHardConstraints(it, target.slot, prefs)
                    }
                }

                val chosen = suggestedValid ?: pickBestRecipeForSlot(
                    slotTarget = target,
                    prefs = prefs,
                    weeklyUsageCounts = weeklyUsageCounts,
                    lessCuisineUsage = lessCuisineUsage,
                    recentHistory = prefs.recentRecipeHistory.toSet(),
                    rng = rng
                ) ?: continue

                weeklyUsageCounts[chosen.id] = (weeklyUsageCounts[chosen.id] ?: 0) + 1
                chosen.cuisineVibes.forEach { vibe ->
                    if (prefs.cuisineDecisions[vibe] == SwipeDecision.LESS) {
                        lessCuisineUsage[vibe.name] = (lessCuisineUsage[vibe.name] ?: 0) + 1
                    }
                }

                plannedMeals.add(
                    PlannedMeal(
                        id = "${dateIso}_${target.slot.name}",
                        slot = target.slot,
                        recipeId = chosen.id,
                        swapped = false
                    )
                )
            }

            days.add(
                DayPlan(
                    dateIso = dateIso,
                    dayIndex = dayIdx,
                    meals = plannedMeals,
                    swapsUsed = 0,
                    maxSwapsPerDay = 1
                )
            )
        }

        return WeeklyMealPlan(
            id = "week_${weekNumber}_${startDate}",
            weekNumber = weekNumber,
            startDateIso = startDate.toString(),
            market = prefs.market,
            personCount = prefs.personCount,
            days = days,
            checkedShoppingKeys = emptySet(),
            generatedByGemini = geminiSuggestedIds != null
        )
    }

    fun getSwapCandidates(
        currentRecipeId: String,
        slot: MealSlot,
        prefs: UserPreferences
    ): List<Recipe> {
        val slotConfig = prefs.mealSlots.firstOrNull { it.slot == slot }
            ?: MealSlotConfig(slot, enabled = true, temperature = TemperaturePref.KARISIK)
        val targets = calculateSlotTargets(prefs).firstOrNull { it.slot == slot }
            ?: SlotNutritionTarget(slot, slotConfig.temperature, 550, 30)

        val candidates = filterCandidates(slot, prefs)
            .filter { it.id != currentRecipeId }

        return candidates.sortedByDescending { recipe ->
            scoreRecipe(
                recipe = recipe,
                target = targets,
                prefs = prefs,
                weeklyUsageCount = 0,
                lessCuisinePenalty = false,
                wasRecentWeek = false,
                jitter = 0.0
            )
        }
    }

    fun swapMealInPlan(
        plan: WeeklyMealPlan,
        dayIndex: Int,
        mealId: String,
        newRecipeId: String,
        prefs: UserPreferences? = null
    ): WeeklyMealPlan {
        val day = plan.days.firstOrNull { it.dayIndex == dayIndex } ?: return plan
        if (day.swapsUsed >= day.maxSwapsPerDay) return plan
        val meal = day.meals.firstOrNull { it.id == mealId } ?: return plan
        val recipe = RecipeCatalog.byId(newRecipeId) ?: return plan
        if (meal.slot !in recipe.suitableSlots) return plan
        if (prefs != null && !passesHardConstraints(recipe, meal.slot, prefs)) return plan

        val updatedDays = plan.days.map { currentDay ->
            if (currentDay.dayIndex != dayIndex) {
                currentDay
            } else {
                currentDay.copy(
                    meals = currentDay.meals.map { currentMeal ->
                        if (currentMeal.id == mealId) currentMeal.copy(recipeId = newRecipeId, swapped = true) else currentMeal
                    },
                    swapsUsed = currentDay.swapsUsed + 1
                )
            }
        }
        return plan.copy(days = updatedDays)
    }

    private val trLocale: Locale = Locale.forLanguageTag("tr-TR")

    fun passesHardConstraints(recipe: Recipe, slot: MealSlot, prefs: UserPreferences): Boolean {
        if (slot !in recipe.suitableSlots) return false
        if (prefs.dietPreference != DietPreference.STANDART &&
            prefs.dietPreference !in recipe.dietCompatibility
        ) return false
        if (recipe.containsTags.any { it in prefs.excludedTags }) return false
        if (prefs.dislikedOrAllergies.any { disliked -> isDislikedByRecipe(recipe, disliked) }) {
            return false
        }
        val hasEquipment = recipe.requiredEquipment.all { it in prefs.kitchenEquipment }
        if (!hasEquipment) return false
        return true
    }

    private fun isDislikedByRecipe(recipe: Recipe, rawDisliked: String): Boolean {
        val query = rawDisliked.trim().lowercase(trLocale)
        if (query.isEmpty()) return false

        val matchesAllergen = recipe.allergenKeywords.any { kw ->
            val cleanKw = kw.lowercase(trLocale)
            cleanKw.contains(query) || query.contains(cleanKw)
        }
        if (matchesAllergen) return true

        val textPool = buildList {
            add(recipe.title)
            recipe.ingredients.forEach { add(it.name) }
        }
        return textPool.any { target -> matchesFoodTerm(target, query) }
    }

    private fun matchesFoodTerm(target: String, cleanQuery: String): Boolean {
        val cleanTarget = target.lowercase(trLocale)
        if (cleanQuery.contains(' ')) {
            return cleanTarget.contains(cleanQuery)
        }
        val words = cleanTarget.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }
        return if (cleanQuery.length >= 4) {
            words.any { it == cleanQuery || it.startsWith(cleanQuery) }
        } else {
            words.any { it == cleanQuery }
        }
    }

    private fun filterCandidates(slot: MealSlot, prefs: UserPreferences): List<Recipe> {
        // Mutfak ekipmanı, diyet ve alerjen kuralları her koşulda katı biçimde korunur.
        return RecipeCatalog.allRecipes.filter { passesHardConstraints(it, slot, prefs) }
    }

    private fun pickBestRecipeForSlot(
        slotTarget: SlotNutritionTarget,
        prefs: UserPreferences,
        weeklyUsageCounts: Map<String, Int>,
        lessCuisineUsage: Map<String, Int>,
        recentHistory: Set<String>,
        rng: Random
    ): Recipe? {
        val pool = filterCandidates(slotTarget.slot, prefs)
        if (pool.isEmpty()) return null

        // Sıcak / Soğuk tercihi uyumlu olanları önce değerlendir
        val tempFiltered = when (slotTarget.temperature) {
            TemperaturePref.KARISIK -> pool
            else -> pool.filter { it.temperature == slotTarget.temperature }.ifEmpty { pool }
        }

        // SKIP edilen mutfakları mümkünse dışla
        val withoutSkipped = tempFiltered.filter { recipe ->
            val allSkipped = recipe.cuisineVibes.isNotEmpty() &&
                recipe.cuisineVibes.all { prefs.cuisineDecisions[it] == SwipeDecision.SKIP }
            !allSkipped
        }.ifEmpty { tempFiltered }

        return withoutSkipped.maxByOrNull { recipe ->
            val lessCapped = recipe.cuisineVibes.any { vibe ->
                prefs.cuisineDecisions[vibe] == SwipeDecision.LESS &&
                    (lessCuisineUsage[vibe.name] ?: 0) >= 2
            }
            scoreRecipe(
                recipe = recipe,
                target = slotTarget,
                prefs = prefs,
                weeklyUsageCount = weeklyUsageCounts[recipe.id] ?: 0,
                lessCuisinePenalty = lessCapped,
                wasRecentWeek = recipe.id in recentHistory,
                jitter = rng.nextDouble(0.0, 14.0)
            )
        } ?: pool.first()
    }

    private fun scoreRecipe(
        recipe: Recipe,
        target: SlotNutritionTarget,
        prefs: UserPreferences,
        weeklyUsageCount: Int,
        lessCuisinePenalty: Boolean,
        wasRecentWeek: Boolean,
        jitter: Double
    ): Double {
        var score = 100.0

        // Kalori yakınlığı
        val calDiff = abs(recipe.calories - target.targetCalories)
        score -= (calDiff / 25.0)

        // Protein alt limiti ödülü / cezası
        if (recipe.proteinGrams >= target.minProteinGrams) {
            score += 22.0
        } else {
            score -= (target.minProteinGrams - recipe.proteinGrams) * 1.4
        }

        // Bütçe dostluğu (market çarpanı ile)
        val enabledCount = prefs.mealSlots.count { it.enabled }.coerceAtLeast(1)
        val mealBudgetCapPerPerson = (prefs.weeklyBudgetTl.toDouble() / 7.0 / prefs.personCount.coerceAtLeast(1)) / enabledCount * 1.35
        val estimatedPrice = recipe.estimatedCostPerPersonTl * prefs.market.priceMultiplier
        if (estimatedPrice <= mealBudgetCapPerPerson) {
            score += 14.0
        } else {
            score -= ((estimatedPrice - mealBudgetCapPerPerson) / 4.0)
        }

        // Sıcak / Soğuk uyumu
        if (target.temperature == TemperaturePref.KARISIK || recipe.temperature == target.temperature) {
            score += 12.0
        }

        // Karbonhidrat tercihi (Öğle ve Akşam)
        if ((target.slot == MealSlot.OGLE || target.slot == MealSlot.AKSAM) && prefs.preferredCarbs.isNotEmpty()) {
            if (recipe.carbBases.any { it in prefs.preferredCarbs }) {
                score += 18.0
            }
        }

        // Çocuk dostu aile tercihi
        if (prefs.hasKids) {
            if (CuisineVibe.AILEYE_UYGUN in recipe.cuisineVibes) score += 18.0
            if (CuisineVibe.ACILI in recipe.cuisineVibes) score -= 18.0
        }

        // Sağa / Sola kaydırma mutfak puanları
        recipe.cuisineVibes.forEach { vibe ->
            when (prefs.cuisineDecisions[vibe]) {
                SwipeDecision.LOVE -> score += 26.0
                SwipeDecision.LESS -> score += if (lessCuisinePenalty) -32.0 else 4.0
                SwipeDecision.SKIP -> score -= 45.0
                null -> Unit
            }
        }

        // Aynı hafta içi tekrar cezası + önceki hafta tekrarı cezası (her hafta farklı yemekler!)
        score -= weeklyUsageCount * 38.0
        if (wasRecentWeek) score -= 28.0

        return score + jitter
    }
}
