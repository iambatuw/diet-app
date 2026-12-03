package com.sofraplan.app.data.planner

import com.sofraplan.app.data.catalog.RecipeCatalog
import com.sofraplan.app.data.model.IngredientItem
import com.sofraplan.app.data.model.ShoppingCategory
import com.sofraplan.app.data.model.ShoppingLineItem
import com.sofraplan.app.data.model.WeeklyMealPlan
import kotlin.math.roundToInt

object ShoppingListAggregator {

    private val categoryOrder = listOf(
        ShoppingCategory.SUT_URUNLERI,
        ShoppingCategory.EKMEK_UNLU,
        ShoppingCategory.TATLILAR_ATISTIRMALIK,
        ShoppingCategory.SEBZE_MEYVE,
        ShoppingCategory.ET_PROTEIN,
        ShoppingCategory.BAKLIYAT_MAKARNA,
        ShoppingCategory.BAHARAT_SOS
    )

    fun buildCategorizedList(plan: WeeklyMealPlan): Map<ShoppingCategory, List<ShoppingLineItem>> {
        val accumulator = mutableMapOf<String, MutableAggregate>()
        val people = plan.personCount.coerceAtLeast(1)
        val priceMult = plan.market.priceMultiplier

        for (day in plan.days) {
            for (planned in day.meals) {
                val recipe = RecipeCatalog.byId(planned.recipeId) ?: continue
                for (ing in recipe.ingredients) {
                    val key = "${ing.category.name}::${ing.name.trim().lowercase()}"
                    val existing = accumulator[key]
                    val scaledAmount = ing.amountPerPerson * people
                    val scaledCost = ing.estimatedBasePriceTl * people * priceMult

                    if (existing == null) {
                        accumulator[key] = MutableAggregate(
                            key = key,
                            template = ing,
                            totalAmount = scaledAmount,
                            totalCostTl = scaledCost
                        )
                    } else {
                        existing.totalAmount += scaledAmount
                        existing.totalCostTl += scaledCost
                    }
                }
            }
        }

        val items = accumulator.values.map { agg ->
            val item = ShoppingLineItem(
                key = agg.key,
                name = agg.template.name,
                category = agg.template.category,
                totalAmount = agg.totalAmount,
                unit = agg.template.unit,
                displayAmount = formatAmount(agg.totalAmount, agg.template.unit),
                estimatedCostTl = agg.totalCostTl.roundToInt().toDouble(),
                isChecked = agg.key in plan.checkedShoppingKeys,
                isPantryStaple = agg.template.isPantryStaple
            )
            item
        }

        val grouped = items.groupBy { it.category }
        return buildMap {
            for (cat in categoryOrder) {
                val list = grouped[cat]
                if (!list.isNullOrEmpty()) {
                    put(cat, list.sortedWith(compareBy<ShoppingLineItem> { it.isChecked }.thenBy { it.name }))
                }
            }
        }
    }

    fun formatAmount(amount: Double, unit: String): String {
        return when (unit.lowercase()) {
            "g" -> if (amount >= 1000.0) {
                val kg = amount / 1000.0
                "${formatDecimal(kg)} kg"
            } else {
                "${amount.roundToInt()} g"
            }
            "ml" -> if (amount >= 1000.0) {
                val liters = amount / 1000.0
                "${formatDecimal(liters)} L"
            } else {
                "${amount.roundToInt()} ml"
            }
            "adet" -> "${amount.roundToInt()} adet"
            else -> "${formatDecimal(amount)} $unit"
        }
    }

    private fun formatDecimal(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString().replace('.', ',')
    }

    private data class MutableAggregate(
        val key: String,
        val template: IngredientItem,
        var totalAmount: Double,
        var totalCostTl: Double
    )
}
