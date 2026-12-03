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

    private fun normalizeGroceryKeyAndName(rawName: String, unit: String): Pair<String, String> {
        val clean = rawName
            .replace(Regex("\\s*\\(Sos İçin\\)", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s*\\(Önceden Islatılmış\\)", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s*\\(Islatılmış\\)", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s*\\(Kırılmış\\)", RegexOption.IGNORE_CASE), "")
            .trim()
        val display = when (clean.lowercase()) {
            "olgun muz" -> "Muz"
            "haşlanmış patates", "büyük boy kumpir patates" -> "Patates"
            "rendelenmiş kaşar peyniri", "cheddar veya kaşar peyniri" -> "Kaşar Peyniri"
            "taze kaşar veya mozzarella", "mini mozzarella veya beyaz peynir" -> "Mozzarella Peyniri"
            "süzme yoğurt (veya bitkisel yoğurt)" -> "Süzme Yoğurt"
            "penne veya burgu makarna", "burgu makarna" -> "Makarna (Penne / Burgu)"
            "spagetti veya fusilli makarna" -> "Spagetti Makarna"
            "tagliatelle veya fettuccine makarna" -> "Fettuccine Makarna"
            "yasemin pirinç", "yasemin veya baldo pirinç", "kırık pirinç" -> "Yasemin / Baldo Pirinç"
            "küçük tortilla / lavaş", "ince lavaş ekmeği" -> "Tam Buğday Lavaş"
            else -> clean
        }
        val key = "${display.lowercase()}::${unit.trim().lowercase()}"
        return key to display
    }

    fun buildCategorizedList(plan: WeeklyMealPlan): Map<ShoppingCategory, List<ShoppingLineItem>> {
        val accumulator = mutableMapOf<String, MutableAggregate>()
        val people = plan.personCount.coerceAtLeast(1)
        val priceMult = plan.market.priceMultiplier

        for (day in plan.days) {
            for (planned in day.meals) {
                val recipe = RecipeCatalog.byId(planned.recipeId) ?: continue
                for (ing in recipe.ingredients) {
                    val (normKey, normName) = normalizeGroceryKeyAndName(ing.name, ing.unit)
                    val key = "${ing.category.name}::$normKey"
                    val existing = accumulator[key]
                    val scaledAmount = ing.amountPerPerson * people
                    val scaledCost = ing.estimatedBasePriceTl * people * priceMult

                    if (existing == null) {
                        accumulator[key] = MutableAggregate(
                            key = key,
                            displayName = normName,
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
            ShoppingLineItem(
                key = agg.key,
                name = agg.displayName,
                category = agg.template.category,
                totalAmount = agg.totalAmount,
                unit = agg.template.unit,
                displayAmount = formatAmount(agg.totalAmount, agg.template.unit),
                estimatedCostTl = agg.totalCostTl.roundToInt().toDouble(),
                isChecked = agg.key in plan.checkedShoppingKeys,
                isPantryStaple = agg.template.isPantryStaple
            )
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
        val displayName: String,
        val template: IngredientItem,
        var totalAmount: Double,
        var totalCostTl: Double
    )
}
