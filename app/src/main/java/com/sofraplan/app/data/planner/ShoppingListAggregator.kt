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

    fun buildCategorizedList(
        plan: WeeklyMealPlan,
        homeInventoryKeys: Set<String> = emptySet()
    ): Map<ShoppingCategory, List<ShoppingLineItem>> {
        val rawItems = aggregateRawItems(plan)

        val items = rawItems.map { agg ->
            val selectedMult = effectivePriceMultiplier(plan.market, agg.template.category, agg.displayName)
            val selectedCost = (agg.totalCostTl * selectedMult).roundToInt().toDouble()
            val (unitPrice, unitLabel) = computeUnitPrice(
                totalAmount = agg.totalAmount,
                unit = agg.template.unit,
                costTl = agg.totalCostTl * selectedMult,
                category = agg.template.category,
                isPantryStaple = agg.template.isPantryStaple,
                itemName = agg.displayName
            )

            val marketQuotes = com.sofraplan.app.data.model.TurkishMarket.entries.map { m ->
                val mult = effectivePriceMultiplier(m, agg.template.category, agg.displayName)
                val cost = agg.totalCostTl * mult
                m to cost
            }
            val bestQuote = marketQuotes.minWith(
                compareBy<Pair<com.sofraplan.app.data.model.TurkishMarket, Double>> { it.second.roundToInt() }
                    .thenBy { it.first != plan.market }
                    .thenBy { it.second }
            )
            val bestMarket = bestQuote.first
            val bestCost = bestQuote.second.roundToInt().toDouble()
            val (_, bestUnitLabel) = computeUnitPrice(
                totalAmount = agg.totalAmount,
                unit = agg.template.unit,
                costTl = bestQuote.second,
                category = agg.template.category,
                isPantryStaple = agg.template.isPantryStaple,
                itemName = agg.displayName
            )

            ShoppingLineItem(
                key = agg.key,
                name = agg.displayName,
                category = agg.template.category,
                totalAmount = agg.totalAmount,
                unit = agg.template.unit,
                displayAmount = formatAmount(agg.totalAmount, agg.template.unit),
                estimatedCostTl = selectedCost,
                unitPriceTl = unitPrice,
                unitPriceLabel = unitLabel,
                cheapestMarket = bestMarket,
                cheapestCostTl = bestCost,
                cheapestUnitPriceLabel = bestUnitLabel,
                isChecked = agg.key in plan.checkedShoppingKeys,
                isPantryStaple = agg.template.isPantryStaple,
                isInHomeInventory = agg.key in homeInventoryKeys
            )
        }

        val grouped = items.groupBy { it.category }
        return buildMap {
            for (cat in categoryOrder) {
                val list = grouped[cat]
                if (!list.isNullOrEmpty()) {
                    put(
                        cat,
                        list.sortedWith(
                            compareBy<ShoppingLineItem> { it.isInHomeInventory }
                                .thenBy { it.isChecked }
                                .thenBy { it.name }
                        )
                    )
                }
            }
        }
    }

    fun compareMarketBaskets(
        plan: WeeklyMealPlan,
        homeInventoryKeys: Set<String> = emptySet()
    ): List<com.sofraplan.app.data.model.MarketBasketQuote> {
        val neededItems = aggregateRawItems(plan).filterNot { it.key in homeInventoryKeys }
        if (neededItems.isEmpty()) {
            return com.sofraplan.app.data.model.TurkishMarket.entries.map { market ->
                com.sofraplan.app.data.model.MarketBasketQuote(market = market, estimatedTotalTl = 0.0)
            }
        }
        return com.sofraplan.app.data.model.TurkishMarket.entries.map { market ->
            val total = neededItems.sumOf { agg ->
                val mult = effectivePriceMultiplier(market, agg.template.category, agg.displayName)
                (agg.totalCostTl * mult).roundToInt().toDouble()
            }
            com.sofraplan.app.data.model.MarketBasketQuote(market = market, estimatedTotalTl = total)
        }.sortedWith(
            compareBy<com.sofraplan.app.data.model.MarketBasketQuote> { it.estimatedTotalTl }
                .thenBy { it.market != plan.market }
        )
    }

    private fun aggregateRawItems(plan: WeeklyMealPlan): Collection<MutableAggregate> {
        val accumulator = mutableMapOf<String, MutableAggregate>()
        val people = plan.personCount.coerceAtLeast(1)

        for (day in plan.days) {
            for (planned in day.meals) {
                val recipe = RecipeCatalog.byId(planned.recipeId) ?: continue
                for (ing in recipe.ingredients) {
                    val (normKey, normName) = normalizeGroceryKeyAndName(ing.name, ing.unit)
                    val key = "${ing.category.name}::$normKey"
                    val existing = accumulator[key]
                    val scaledAmount = ing.amountPerPerson * people
                    val scaledBaseCost = ing.estimatedBasePriceTl * people

                    if (existing == null) {
                        accumulator[key] = MutableAggregate(
                            key = key,
                            displayName = normName,
                            template = ing,
                            totalAmount = scaledAmount,
                            totalCostTl = scaledBaseCost
                        )
                    } else {
                        existing.totalAmount += scaledAmount
                        existing.totalCostTl += scaledBaseCost
                    }
                }
            }
        }
        return accumulator.values
    }

    fun effectivePriceMultiplier(
        market: com.sofraplan.app.data.model.TurkishMarket,
        category: ShoppingCategory,
        itemName: String
    ): Double {
        val low = itemName.lowercase()
        // Balık ürünlerinde CarrefourSA ve Migros taze reyon avantajı
        if (low.contains("somon") || low.contains("ton bal") || low.contains("levrek") ||
            low.contains("çipura") || low.contains("hamsi")
        ) {
            return when (market) {
                com.sofraplan.app.data.model.TurkishMarket.CARREFOURSA -> 0.84
                com.sofraplan.app.data.model.TurkishMarket.BIM -> 0.89
                com.sofraplan.app.data.model.TurkishMarket.A101 -> 0.91
                com.sofraplan.app.data.model.TurkishMarket.SOK -> 0.93
                com.sofraplan.app.data.model.TurkishMarket.FILE -> 0.90
                com.sofraplan.app.data.model.TurkishMarket.MIGROS -> 0.94
                com.sofraplan.app.data.model.TurkishMarket.TARIM_KREDI -> 0.95
                com.sofraplan.app.data.model.TurkishMarket.MACROCENTER -> 1.18
            }
        }
        // Özel fit / bitkisel / glutensiz ürünlerde File Market avantajı
        if (low.contains("avokado") || low.contains("kinoa") || low.contains("chia") ||
            low.contains("tofu") || low.contains("yulaf süt") || low.contains("badem")
        ) {
            return when (market) {
                com.sofraplan.app.data.model.TurkishMarket.FILE -> 0.82
                com.sofraplan.app.data.model.TurkishMarket.BIM -> 0.86
                com.sofraplan.app.data.model.TurkishMarket.A101 -> 0.88
                com.sofraplan.app.data.model.TurkishMarket.SOK -> 0.90
                com.sofraplan.app.data.model.TurkishMarket.TARIM_KREDI -> 0.92
                com.sofraplan.app.data.model.TurkishMarket.MIGROS -> 0.97
                com.sofraplan.app.data.model.TurkishMarket.CARREFOURSA -> 1.00
                com.sofraplan.app.data.model.TurkishMarket.MACROCENTER -> 1.16
            }
        }
        return when (category) {
            ShoppingCategory.SEBZE_MEYVE -> when (market) {
                com.sofraplan.app.data.model.TurkishMarket.SOK -> 0.78
                com.sofraplan.app.data.model.TurkishMarket.BIM -> 0.82
                com.sofraplan.app.data.model.TurkishMarket.A101 -> 0.84
                com.sofraplan.app.data.model.TurkishMarket.TARIM_KREDI -> 0.87
                com.sofraplan.app.data.model.TurkishMarket.FILE -> 0.96
                com.sofraplan.app.data.model.TurkishMarket.MIGROS -> 0.99
                com.sofraplan.app.data.model.TurkishMarket.CARREFOURSA -> 1.04
                com.sofraplan.app.data.model.TurkishMarket.MACROCENTER -> 1.26
            }
            ShoppingCategory.SUT_URUNLERI -> when (market) {
                com.sofraplan.app.data.model.TurkishMarket.A101 -> 0.80
                com.sofraplan.app.data.model.TurkishMarket.BIM -> 0.83
                com.sofraplan.app.data.model.TurkishMarket.TARIM_KREDI -> 0.85
                com.sofraplan.app.data.model.TurkishMarket.SOK -> 0.87
                com.sofraplan.app.data.model.TurkishMarket.FILE -> 0.93
                com.sofraplan.app.data.model.TurkishMarket.MIGROS -> 1.00
                com.sofraplan.app.data.model.TurkishMarket.CARREFOURSA -> 1.03
                com.sofraplan.app.data.model.TurkishMarket.MACROCENTER -> 1.22
            }
            ShoppingCategory.BAKLIYAT_MAKARNA -> when (market) {
                com.sofraplan.app.data.model.TurkishMarket.TARIM_KREDI -> 0.79
                com.sofraplan.app.data.model.TurkishMarket.BIM -> 0.82
                com.sofraplan.app.data.model.TurkishMarket.A101 -> 0.84
                com.sofraplan.app.data.model.TurkishMarket.SOK -> 0.87
                com.sofraplan.app.data.model.TurkishMarket.FILE -> 0.94
                com.sofraplan.app.data.model.TurkishMarket.MIGROS -> 1.00
                com.sofraplan.app.data.model.TurkishMarket.CARREFOURSA -> 1.03
                com.sofraplan.app.data.model.TurkishMarket.MACROCENTER -> 1.20
            }
            ShoppingCategory.ET_PROTEIN -> when (market) {
                com.sofraplan.app.data.model.TurkishMarket.BIM -> 0.85
                com.sofraplan.app.data.model.TurkishMarket.FILE -> 0.88
                com.sofraplan.app.data.model.TurkishMarket.A101 -> 0.89
                com.sofraplan.app.data.model.TurkishMarket.SOK -> 0.91
                com.sofraplan.app.data.model.TurkishMarket.TARIM_KREDI -> 0.92
                com.sofraplan.app.data.model.TurkishMarket.MIGROS -> 0.99
                com.sofraplan.app.data.model.TurkishMarket.CARREFOURSA -> 1.01
                com.sofraplan.app.data.model.TurkishMarket.MACROCENTER -> 1.22
            }
            ShoppingCategory.EKMEK_UNLU -> when (market) {
                com.sofraplan.app.data.model.TurkishMarket.FILE -> 0.82
                com.sofraplan.app.data.model.TurkishMarket.SOK -> 0.84
                com.sofraplan.app.data.model.TurkishMarket.BIM -> 0.85
                com.sofraplan.app.data.model.TurkishMarket.A101 -> 0.87
                com.sofraplan.app.data.model.TurkishMarket.TARIM_KREDI -> 0.91
                com.sofraplan.app.data.model.TurkishMarket.MIGROS -> 0.99
                com.sofraplan.app.data.model.TurkishMarket.CARREFOURSA -> 1.03
                com.sofraplan.app.data.model.TurkishMarket.MACROCENTER -> 1.24
            }
            ShoppingCategory.BAHARAT_SOS -> when (market) {
                com.sofraplan.app.data.model.TurkishMarket.TARIM_KREDI -> 0.81
                com.sofraplan.app.data.model.TurkishMarket.BIM -> 0.84
                com.sofraplan.app.data.model.TurkishMarket.A101 -> 0.86
                com.sofraplan.app.data.model.TurkishMarket.SOK -> 0.89
                com.sofraplan.app.data.model.TurkishMarket.FILE -> 0.93
                com.sofraplan.app.data.model.TurkishMarket.MIGROS -> 1.00
                com.sofraplan.app.data.model.TurkishMarket.CARREFOURSA -> 1.03
                com.sofraplan.app.data.model.TurkishMarket.MACROCENTER -> 1.20
            }
            ShoppingCategory.TATLILAR_ATISTIRMALIK -> when (market) {
                com.sofraplan.app.data.model.TurkishMarket.BIM -> 0.80
                com.sofraplan.app.data.model.TurkishMarket.A101 -> 0.84
                com.sofraplan.app.data.model.TurkishMarket.SOK -> 0.86
                com.sofraplan.app.data.model.TurkishMarket.TARIM_KREDI -> 0.91
                com.sofraplan.app.data.model.TurkishMarket.FILE -> 0.94
                com.sofraplan.app.data.model.TurkishMarket.MIGROS -> 1.02
                com.sofraplan.app.data.model.TurkishMarket.CARREFOURSA -> 1.05
                com.sofraplan.app.data.model.TurkishMarket.MACROCENTER -> 1.25
            }
        }
    }

    private fun computeUnitPrice(
        totalAmount: Double,
        unit: String,
        costTl: Double,
        category: ShoppingCategory,
        isPantryStaple: Boolean,
        itemName: String
    ): Pair<Double, String> {
        if (totalAmount <= 0.0) return 0.0 to ""
        val low = itemName.lowercase()
        val isTinySpiceMix = isPantryStaple &&
            category == ShoppingCategory.BAHARAT_SOS &&
            !low.contains("zeytinyağ") &&
            !low.contains("salça") &&
            !low.contains("tahin") &&
            !low.contains("nar ekşi")

        return when (unit.lowercase()) {
            "g" -> {
                if (isTinySpiceMix) {
                    costTl to "kiler · paket"
                } else {
                    val perKg = (costTl / totalAmount) * 1000.0
                    perKg to "~${perKg.roundToInt()} ₺/kg"
                }
            }
            "ml" -> {
                if (isTinySpiceMix) {
                    costTl to "kiler · sos"
                } else {
                    val perL = (costTl / totalAmount) * 1000.0
                    if (perL > 650.0 && !low.contains("zeytinyağ")) {
                        costTl to "~${costTl.roundToInt()} ₺/sos"
                    } else {
                        perL to "~${perL.roundToInt()} ₺/L"
                    }
                }
            }
            else -> {
                val perUnit = costTl / totalAmount
                perUnit to "~${perUnit.roundToInt()} ₺/$unit"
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
