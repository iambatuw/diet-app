package com.sofraplan.app

import com.sofraplan.app.data.catalog.RecipeCatalog
import com.sofraplan.app.data.model.CuisineVibe
import com.sofraplan.app.data.model.DietPreference
import com.sofraplan.app.data.model.ExclusionTag
import com.sofraplan.app.data.model.KitchenEquipment
import com.sofraplan.app.data.model.MealSlot
import com.sofraplan.app.data.model.MealSlotConfig
import com.sofraplan.app.data.model.SwipeDecision
import com.sofraplan.app.data.model.TemperaturePref
import com.sofraplan.app.data.model.TurkishMarket
import com.sofraplan.app.data.model.UserPreferences
import com.sofraplan.app.data.model.normalizeMainMealSlots
import com.sofraplan.app.data.planner.MealPlannerEngine
import com.sofraplan.app.data.planner.ShoppingListAggregator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MealPlannerEngineTest {

    @Test
    fun `slot nutrition targets distribute calories and protein across enabled slots`() {
        val prefs = UserPreferences(
            dailyCalorieTarget = 2200,
            dailyProteinMinGrams = 120,
            mealSlots = listOf(
                MealSlotConfig(MealSlot.KAHVALTI, enabled = true, temperature = TemperaturePref.SICAK),
                MealSlotConfig(MealSlot.OGLE, enabled = true, temperature = TemperaturePref.SICAK),
                MealSlotConfig(MealSlot.AKSAM, enabled = true, temperature = TemperaturePref.SICAK)
            )
        )

        val targets = MealPlannerEngine.calculateSlotTargets(prefs)
        assertEquals(3, targets.size)
        val calSum = targets.sumOf { it.targetCalories }
        val protSum = targets.sumOf { it.minProteinGrams }
        assertTrue(calSum in 2195..2205)
        assertTrue(protSum in 117..123)
    }

    @Test
    fun `vegan and allergy exclusions are strictly respected`() {
        val prefs = UserPreferences(
            dietPreference = DietPreference.VEGAN,
            excludedTags = setOf(
                ExclusionTag.DOMUZ_ETI,
                ExclusionTag.KIRMIZI_ET,
                ExclusionTag.KUMES,
                ExclusionTag.DENIZ_URUNLERI,
                ExclusionTag.SUT_URUNU,
                ExclusionTag.YUMURTA
            ),
            dislikedOrAllergies = setOf("Yer Fıstığı"),
            kitchenEquipment = setOf(KitchenEquipment.OCAK, KitchenEquipment.FIRIN, KitchenEquipment.RONDO)
        )

        val plan = MealPlannerEngine.generateWeeklyPlan(prefs, startDate = LocalDate.of(2026, 12, 3))
        assertEquals(7, plan.days.size)

        plan.days.flatMap { it.meals }.forEach { planned ->
            val recipe = RecipeCatalog.byId(planned.recipeId)!!
            assertTrue("Recipe ${recipe.id} must be VEGAN", DietPreference.VEGAN in recipe.dietCompatibility)
            assertFalse("Recipe ${recipe.id} must not contain peanut", recipe.allergenKeywords.any { it.contains("Yer Fıstığı", ignoreCase = true) })
        }
    }

    @Test
    fun `daily swap limit enforces at most 1 swap per day`() {
        val prefs = UserPreferences(market = TurkishMarket.MIGROS)
        val plan = MealPlannerEngine.generateWeeklyPlan(prefs, startDate = LocalDate.of(2026, 12, 3))
        val day0 = plan.days.first()
        val firstMeal = day0.meals.first()
        val candidates = MealPlannerEngine.getSwapCandidates(firstMeal.recipeId, firstMeal.slot, prefs)
        assertTrue(candidates.isNotEmpty())

        val swappedOnce = MealPlannerEngine.swapMealInPlan(plan, dayIndex = 0, mealId = firstMeal.id, newRecipeId = candidates.first().id)
        assertEquals(1, swappedOnce.days.first().swapsUsed)
        assertEquals(candidates.first().id, swappedOnce.days.first().meals.first().recipeId)
        assertTrue(swappedOnce.days.first().meals.first().swapped)

        // İkinci değişim denemesi aynı gün için engellenmeli
        val secondMeal = swappedOnce.days.first().meals.last()
        val swappedTwice = MealPlannerEngine.swapMealInPlan(swappedOnce, dayIndex = 0, mealId = secondMeal.id, newRecipeId = candidates.last().id)
        assertEquals(1, swappedTwice.days.first().swapsUsed)
        assertEquals(secondMeal.recipeId, swappedTwice.days.first().meals.last().recipeId)
    }

    @Test
    fun `swap candidates keep vegan constraints`() {
        val prefs = UserPreferences(
            dietPreference = DietPreference.VEGAN,
            excludedTags = setOf(
                ExclusionTag.DOMUZ_ETI,
                ExclusionTag.KIRMIZI_ET,
                ExclusionTag.KUMES,
                ExclusionTag.DENIZ_URUNLERI,
                ExclusionTag.SUT_URUNU,
                ExclusionTag.YUMURTA
            )
        )
        val current = MealPlannerEngine.generateWeeklyPlan(prefs, startDate = LocalDate.of(2026, 12, 3))
            .days.first().meals.first()

        MealPlannerEngine.getSwapCandidates(current.recipeId, current.slot, prefs).forEach { candidate ->
            assertTrue(MealPlannerEngine.passesHardConstraints(candidate, current.slot, prefs))
        }
    }

    @Test
    fun `invalid swap leaves plan and swap count unchanged`() {
        val prefs = UserPreferences()
        val plan = MealPlannerEngine.generateWeeklyPlan(prefs, startDate = LocalDate.of(2026, 12, 3))
        val meal = plan.days.first().meals.first()

        val unchanged = MealPlannerEngine.swapMealInPlan(
            plan = plan,
            dayIndex = 0,
            mealId = meal.id,
            newRecipeId = "missing-recipe",
            prefs = prefs
        )

        assertEquals(plan, unchanged)
    }

    @Test
    fun `subsequent week rotates recipes using history`() {
        val basePrefs = UserPreferences(
            cuisineDecisions = mapOf(
                CuisineVibe.ASYA to SwipeDecision.LOVE,
                CuisineVibe.AILEYE_UYGUN to SwipeDecision.LOVE
            )
        )
        val week1 = MealPlannerEngine.generateWeeklyPlan(basePrefs, startDate = LocalDate.of(2026, 12, 3), weekNumber = 1)
        val week1Ids = week1.days.flatMap { d -> d.meals.map { it.recipeId } }

        val week2Prefs = basePrefs.copy(weekCounter = 1, recentRecipeHistory = week1Ids.distinct())
        val week2 = MealPlannerEngine.generateWeeklyPlan(week2Prefs, startDate = LocalDate.of(2026, 12, 10), weekNumber = 2)
        val week2Ids = week2.days.flatMap { d -> d.meals.map { it.recipeId } }

        assertNotEquals(week1Ids, week2Ids)
    }

    @Test
    fun `shopping list aggregates quantities by person count and categorizes`() {
        val prefs1 = UserPreferences(personCount = 1, market = TurkishMarket.BIM)
        val prefs3 = UserPreferences(personCount = 3, market = TurkishMarket.MIGROS)

        val plan1 = MealPlannerEngine.generateWeeklyPlan(prefs1, startDate = LocalDate.of(2026, 12, 3))
        val plan3 = plan1.copy(personCount = 3, market = TurkishMarket.MIGROS)

        val list1 = ShoppingListAggregator.buildCategorizedList(plan1)
        val list3 = ShoppingListAggregator.buildCategorizedList(plan3)

        assertTrue(list1.isNotEmpty())
        val total1 = list1.values.flatten().sumOf { it.totalAmount }
        val total3 = list3.values.flatten().sumOf { it.totalAmount }
        assertEquals(total1 * 3.0, total3, 0.01)
    }

    @Test
    fun `shopping list updates immediately when a meal is swapped and merges dairy ingredients`() {
        val prefs = UserPreferences(personCount = 2, market = TurkishMarket.MIGROS)
        val initialPlan = MealPlannerEngine.generateWeeklyPlan(prefs, startDate = LocalDate.of(2026, 12, 3))
        val day0 = initialPlan.days.first()
        val breakfast = day0.meals.first { it.slot == MealSlot.KAHVALTI }

        // Sütlü chia/sütlaç vs başka bir tarif takasında alışveriş listesi tepki vermeli
        val candidates = MealPlannerEngine.getSwapCandidates(breakfast.recipeId, MealSlot.KAHVALTI, prefs)
        val differentCandidate = candidates.first { it.id != breakfast.recipeId }
        val updatedPlan = MealPlannerEngine.swapMealInPlan(
            plan = initialPlan,
            dayIndex = 0,
            mealId = breakfast.id,
            newRecipeId = differentCandidate.id
        )

        val beforeList = ShoppingListAggregator.buildCategorizedList(initialPlan).values.flatten()
        val afterList = ShoppingListAggregator.buildCategorizedList(updatedPlan).values.flatten()

        // Her gün ve her öğündeki malzemeler toplamda eksiksiz yansımalı ve değişim sonrası listeler farklılaşmalı
        val beforeTotals = beforeList.associate { it.key to it.totalAmount }
        val afterTotals = afterList.associate { it.key to it.totalAmount }
        assertNotEquals(beforeTotals, afterTotals)
    }

    @Test
    fun `unchecking airfryer never schedules or suggests airfryer recipes across all diets`() {
        val equipmentWithoutAirfryer = setOf(
            KitchenEquipment.OCAK,
            KitchenEquipment.FIRIN,
            KitchenEquipment.RONDO
        )
        DietPreference.entries.forEach { diet ->
            val prefs = UserPreferences(
                dietPreference = diet,
                kitchenEquipment = equipmentWithoutAirfryer
            )
            val plan = MealPlannerEngine.generateWeeklyPlan(prefs, startDate = LocalDate.of(2026, 12, 4))
            val meals = plan.days.flatMap { it.meals }
            assertTrue("Plan for $diet should not be empty", meals.isNotEmpty())
            meals.forEach { planned ->
                val recipe = RecipeCatalog.byId(planned.recipeId)!!
                assertFalse(
                    "Airfryer recipe ${recipe.id} must not be planned for $diet when AIRFRYER is unchecked",
                    KitchenEquipment.AIRFRYER in recipe.requiredEquipment
                )
                assertFalse(
                    "Recipe ${recipe.id} title must not require Airfryer when AIRFRYER is unchecked",
                    recipe.title.contains("airfryer", ignoreCase = true)
                )
                MealPlannerEngine.getSwapCandidates(planned.recipeId, planned.slot, prefs).forEach { alt ->
                    assertFalse(
                        "Swap candidate ${alt.id} must not require AIRFRYER",
                        KitchenEquipment.AIRFRYER in alt.requiredEquipment
                    )
                }
            }
        }
    }

    @Test
    fun `equipment constraint stays strict even with no cooking equipment`() {
        val prefs = UserPreferences(
            kitchenEquipment = emptySet(),
            dietPreference = DietPreference.VEGAN
        )
        val plan = MealPlannerEngine.generateWeeklyPlan(prefs, startDate = LocalDate.of(2026, 12, 4))
        plan.days.flatMap { it.meals }.forEach { planned ->
            val recipe = RecipeCatalog.byId(planned.recipeId)!!
            assertTrue(
                "Zero-equipment plan must only pick no-cook recipes, got ${recipe.id}",
                recipe.requiredEquipment.isEmpty()
            )
        }
    }

    @Test
    fun `custom disliked ingredient excludes matching dishes without false positives`() {
        val prefs = UserPreferences(
            dislikedOrAllergies = setOf("Avokado", "Bal"),
            kitchenEquipment = KitchenEquipment.entries.toSet()
        )
        val plan = MealPlannerEngine.generateWeeklyPlan(prefs, startDate = LocalDate.of(2026, 12, 4))
        plan.days.flatMap { it.meals }.forEach { planned ->
            val recipe = RecipeCatalog.byId(planned.recipeId)!!
            assertFalse(
                "Recipe ${recipe.id} should exclude Avokado",
                recipe.ingredients.any { it.name.contains("Avokado", ignoreCase = true) }
            )
            assertFalse(
                "Recipe ${recipe.id} should exclude Bal",
                recipe.ingredients.any { it.name.split(Regex("[^\\p{L}]+")).any { w -> w.equals("bal", ignoreCase = true) } }
            )
        }
        // Baldo pirinç içeren klasik tarif "Bal" yasağından yanlışlıkla elenmemeli
        val kuruFasulye = RecipeCatalog.byId("ana_anadolu_kuru_fasulye_pilav")!!
        assertTrue(MealPlannerEngine.passesHardConstraints(kuruFasulye, MealSlot.AKSAM, prefs))
    }

    @Test
    fun `kids mode avoids spicy dishes when milder family dishes exist`() {
        val prefs = UserPreferences(
            hasKids = true,
            kitchenEquipment = setOf(KitchenEquipment.OCAK, KitchenEquipment.FIRIN, KitchenEquipment.RONDO)
        )
        val plan = MealPlannerEngine.generateWeeklyPlan(prefs, startDate = LocalDate.of(2026, 12, 4))
        val spicyCount = plan.days.flatMap { it.meals }.count { planned ->
            val recipe = RecipeCatalog.byId(planned.recipeId)!!
            CuisineVibe.ACILI in recipe.cuisineVibes
        }
        assertTrue("Expected few or no spicy dishes when hasKids is enabled, got $spicyCount", spicyCount <= 2)
    }

    @Test
    fun `sugar free exclusion filters out added sweetener recipes`() {
        val prefs = UserPreferences(
            excludedTags = setOf(ExclusionTag.DOMUZ_ETI, ExclusionTag.RAFINE_SEKER),
            kitchenEquipment = KitchenEquipment.entries.toSet()
        )
        val plan = MealPlannerEngine.generateWeeklyPlan(prefs, startDate = LocalDate.of(2026, 12, 4))
        plan.days.flatMap { it.meals }.forEach { planned ->
            val recipe = RecipeCatalog.byId(planned.recipeId)!!
            assertFalse(ExclusionTag.RAFINE_SEKER in recipe.containsTags)
        }
    }

    @Test
    fun `different users with identical preferences receive distinct week 1 menus`() {
        val date = LocalDate.of(2026, 12, 5)
        val userAPrefs = UserPreferences(
            plannerSeed = 111_222_333L,
            cuisineDecisions = mapOf(
                CuisineVibe.ASYA to SwipeDecision.LOVE,
                CuisineVibe.MEKSIKA to SwipeDecision.LOVE,
                CuisineVibe.ANADOLU_KLASIK to SwipeDecision.LOVE,
                CuisineVibe.AKDENIZ_ZEYTINYAGLI to SwipeDecision.LOVE
            )
        )
        val userBPrefs = userAPrefs.copy(plannerSeed = 999_888_777L)

        val planA = MealPlannerEngine.generateWeeklyPlan(userAPrefs, startDate = date, weekNumber = 1)
        val planB = MealPlannerEngine.generateWeeklyPlan(userBPrefs, startDate = date, weekNumber = 1)

        val seqA = planA.days.flatMap { d -> d.meals.map { it.recipeId } }
        val seqB = planB.days.flatMap { d -> d.meals.map { it.recipeId } }

        assertNotEquals("Different user seeds should not produce identical meal order", seqA, seqB)
        assertNotEquals("Different user seeds should vary weekly recipe sets", seqA.toSet(), seqB.toSet())
    }

    @Test
    fun `all eligible recipes in selected cuisines appear before repeating across weeks`() {
        val loved = setOf(
            CuisineVibe.ASYA,
            CuisineVibe.MEKSIKA,
            CuisineVibe.ANADOLU_KLASIK,
            CuisineVibe.AKDENIZ_ZEYTINYAGLI
        )
        val decisions = CuisineVibe.entries.associateWith { vibe ->
            if (vibe in loved) SwipeDecision.LOVE else SwipeDecision.LESS
        }
        var prefs = UserPreferences(
            plannerSeed = 424_242L,
            cuisineDecisions = decisions
        )

        val eligibleLovedMains = RecipeCatalog.allRecipes.filter { recipe ->
            (MealSlot.OGLE in recipe.suitableSlots || MealSlot.AKSAM in recipe.suitableSlots) &&
                MealPlannerEngine.passesHardConstraints(recipe, MealSlot.OGLE, prefs) &&
                recipe.cuisineVibes.any { it in loved }
        }.map { it.id }.toSet()

        val seenMains = mutableSetOf<String>()
        for (week in 1..2) {
            val plan = MealPlannerEngine.generateWeeklyPlan(
                prefs = prefs,
                startDate = LocalDate.of(2026, 12, 5).plusWeeks((week - 1).toLong()),
                weekNumber = week
            )
            val weekMains = plan.days.flatMap { d ->
                d.meals.filter { it.slot == MealSlot.OGLE || it.slot == MealSlot.AKSAM }.map { it.recipeId }
            }
            // Hafta içinde yeterli havuz varken aynı ana yemek tekrarlanmamalı
            assertEquals("No main meal should repeat within week $week", weekMains.size, weekMains.toSet().size)
            seenMains.addAll(weekMains)
            val allUsed = plan.days.flatMap { d -> d.meals.map { it.recipeId } }.distinct()
            prefs = prefs.copy(
                weekCounter = week,
                recentRecipeHistory = (prefs.recentRecipeHistory + allUsed).takeLast(160)
            )
        }

        assertTrue(
            "Missing eligible regional recipes across 2 weeks: ${eligibleLovedMains - seenMains}",
            seenMains.containsAll(eligibleLovedMains)
        )
    }

    @Test
    fun `default meal slots only include three main meals without snacks`() {
        val defaultSlots = UserPreferences().mealSlots.map { it.slot }
        assertEquals(listOf(MealSlot.KAHVALTI, MealSlot.OGLE, MealSlot.AKSAM), defaultSlots)

        val legacyFiveSlots = listOf(
            MealSlotConfig(MealSlot.KAHVALTI, enabled = false, temperature = TemperaturePref.SOGUK),
            MealSlotConfig(MealSlot.SABAH_ARA, enabled = true, temperature = TemperaturePref.SOGUK),
            MealSlotConfig(MealSlot.OGLE, enabled = true, temperature = TemperaturePref.SICAK),
            MealSlotConfig(MealSlot.IKINDI_ARA, enabled = true, temperature = TemperaturePref.KARISIK),
            MealSlotConfig(MealSlot.AKSAM, enabled = true, temperature = TemperaturePref.SICAK)
        )
        val normalized = normalizeMainMealSlots(legacyFiveSlots)
        assertEquals(listOf(MealSlot.KAHVALTI, MealSlot.OGLE, MealSlot.AKSAM), normalized.map { it.slot })
        assertFalse(normalized.first { it.slot == MealSlot.KAHVALTI }.enabled)
        assertEquals(TemperaturePref.SOGUK, normalized.first { it.slot == MealSlot.KAHVALTI }.temperature)
        assertTrue(normalized.first { it.slot == MealSlot.OGLE }.enabled)
        assertTrue(normalized.first { it.slot == MealSlot.AKSAM }.enabled)
    }

    @Test
    fun `lunch and dinner only plan distributes targets across two slots`() {
        val prefs = UserPreferences(
            dailyCalorieTarget = 2000,
            dailyProteinMinGrams = 100,
            mealSlots = listOf(
                MealSlotConfig(MealSlot.KAHVALTI, enabled = false, temperature = TemperaturePref.KARISIK),
                MealSlotConfig(MealSlot.OGLE, enabled = true, temperature = TemperaturePref.KARISIK),
                MealSlotConfig(MealSlot.AKSAM, enabled = true, temperature = TemperaturePref.SICAK)
            )
        )

        val targets = MealPlannerEngine.calculateSlotTargets(prefs)
        assertEquals(listOf(MealSlot.OGLE, MealSlot.AKSAM), targets.map { it.slot })
        assertTrue(targets.sumOf { it.targetCalories } in 1995..2005)

        val plan = MealPlannerEngine.generateWeeklyPlan(prefs, startDate = LocalDate.of(2026, 12, 5))
        assertEquals(7, plan.days.size)
        plan.days.forEach { day ->
            assertEquals(listOf(MealSlot.OGLE, MealSlot.AKSAM), day.meals.map { it.slot })
        }
    }

    @Test
    fun `shopping list calculates market unit prices, cheapest market, and excludes home inventory`() {
        val prefs = UserPreferences(personCount = 2, market = TurkishMarket.MIGROS)
        val plan = MealPlannerEngine.generateWeeklyPlan(prefs, startDate = LocalDate.of(2026, 12, 5))

        val fullList = ShoppingListAggregator.buildCategorizedList(plan).values.flatten()
        assertTrue(fullList.isNotEmpty())
        fullList.forEach { item ->
            assertTrue("Missing unit price label for ${item.name}", item.unitPriceLabel.isNotBlank())
            assertTrue("Cheapest cost must not exceed selected cost for ${item.name}", item.cheapestCostTl <= item.estimatedCostTl)
            assertFalse(item.isInHomeInventory)
        }

        val quotes = ShoppingListAggregator.compareMarketBaskets(plan)
        assertEquals(TurkishMarket.entries.size, quotes.size)
        assertTrue(quotes.zipWithNext().all { (a, b) -> a.estimatedTotalTl <= b.estimatedTotalTl })

        val excludedItem = fullList.first()
        val withHome = ShoppingListAggregator.buildCategorizedList(plan, homeInventoryKeys = setOf(excludedItem.key))
            .values.flatten()
        assertTrue(withHome.first { it.key == excludedItem.key }.isInHomeInventory)

        val quotesAfterHome = ShoppingListAggregator.compareMarketBaskets(plan, homeInventoryKeys = setOf(excludedItem.key))
        val migrosBefore = quotes.first { it.market == TurkishMarket.MIGROS }.estimatedTotalTl
        val migrosAfter = quotesAfterHome.first { it.market == TurkishMarket.MIGROS }.estimatedTotalTl
        assertEquals(migrosBefore - excludedItem.estimatedCostTl, migrosAfter, 0.01)
    }
}
