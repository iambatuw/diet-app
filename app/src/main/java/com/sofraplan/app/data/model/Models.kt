package com.sofraplan.app.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
enum class TurkishMarket(
    val displayName: String,
    val tagline: String,
    val priceMultiplier: Double,
    val badgeCode: String,
    val accentHex: Long,
    val secondaryHex: Long
) {
    MIGROS(
        displayName = "Migros",
        tagline = "Geniş ürün çeşitliliği, taze reyon & Money fırsatları",
        priceMultiplier = 1.00,
        badgeCode = "M",
        accentHex = 0xFFFF6B00,
        secondaryHex = 0xFFFFF0E5
    ),
    BIM(
        displayName = "BİM",
        tagline = "Yüksek fiyat-performans, haftalık aktüel ve temel gıda",
        priceMultiplier = 0.84,
        badgeCode = "BİM",
        accentHex = 0xFFD9381E,
        secondaryHex = 0xFFFDECE8
    ),
    A101(
        displayName = "A101",
        tagline = "Ekonomik günlük sepet, bakliyat ve süt ürünleri",
        priceMultiplier = 0.86,
        badgeCode = "101",
        accentHex = 0xFF00A8B5,
        secondaryHex = 0xFFE6F8FA
    ),
    SOK(
        displayName = "ŞOK",
        tagline = "Mahalle erişimi, hızlı taze sebze ve uygun fiyat",
        priceMultiplier = 0.87,
        badgeCode = "ŞOK",
        accentHex = 0xFFE6A100,
        secondaryHex = 0xFFFFF8E1
    ),
    CARREFOURSA(
        displayName = "CarrefourSA",
        tagline = "Kasap, balık ve dünya mutfağı özel sos seçenekleri",
        priceMultiplier = 1.04,
        badgeCode = "CF",
        accentHex = 0xFF1E5AA8,
        secondaryHex = 0xFFEBF2FC
    ),
    FILE(
        displayName = "File Market",
        tagline = "Harras özel markalar, glutensiz ve yüksek protein ürünleri",
        priceMultiplier = 0.96,
        badgeCode = "FİLE",
        accentHex = 0xFF4A7C59,
        secondaryHex = 0xFFECF4EE
    ),
    MACROCENTER(
        displayName = "Macrocenter",
        tagline = "Gurme soslar, Asya/Latin özel malzemeleri ve organik",
        priceMultiplier = 1.24,
        badgeCode = "MC",
        accentHex = 0xFF2D2A26,
        secondaryHex = 0xFFF3EFEA
    ),
    TARIM_KREDI(
        displayName = "Tarım Kredi",
        tagline = "Kooperatif üretimi doğal bakliyat, peynir ve salça",
        priceMultiplier = 0.90,
        badgeCode = "TK",
        accentHex = 0xFF2E7D5B,
        secondaryHex = 0xFFEAF6F0
    )
}

@Immutable
@Serializable
enum class MealSlot(
    val displayName: String,
    val defaultCalorieShare: Double,
    val defaultProteinShare: Double,
    val timeHint: String
) {
    KAHVALTI("Kahvaltı", 0.25, 0.22, "08:00"),
    SABAH_ARA("Sabah Ara Öğün", 0.10, 0.10, "11:00"),
    OGLE("Öğle Yemeği", 0.30, 0.32, "13:30"),
    IKINDI_ARA("İkindi Ara Öğün", 0.10, 0.10, "16:30"),
    AKSAM("Akşam Yemeği", 0.35, 0.36, "19:30")
}

@Immutable
@Serializable
enum class TemperaturePref(val displayName: String) {
    SICAK("Sıcak"),
    SOGUK("Soğuk"),
    KARISIK("Karışık")
}

@Immutable
@Serializable
data class MealSlotConfig(
    val slot: MealSlot,
    val enabled: Boolean,
    val temperature: TemperaturePref = TemperaturePref.KARISIK
)

@Immutable
@Serializable
enum class DietPreference(val displayName: String, val subtitle: String) {
    STANDART("Dengeli / Hepsi", "Tüm besin gruplarından esnek ve lezzetli"),
    YUKSEK_PROTEIN("Yüksek Protein", "Spor ve kas koruması odaklı protein ağırlıklı"),
    AKDENIZ("Akdeniz Tipi", "Zeytinyağlı, sebze, balık ve tam tahıl dengesi"),
    VEJETARYEN("Vejetaryen", "Et ve balık yok; süt ürünleri ve yumurta var"),
    VEGAN("Vegan", "Tamamen bitkisel; hayvansal ürün içermez"),
    PESKETARYEN("Pesketaryen", "Kırmızı et ve kümes yok; balık ve sebze var"),
    DUSUK_KARBONHIDRAT("Düşük Karbonhidrat", "Tahıl ve şekeri azaltılmış tok tutan öğünler")
}

@Immutable
@Serializable
enum class CarbBase(val displayName: String) {
    PIRINC("Pirinç & Pilav"),
    MAKARNA("Makarna & Erişte"),
    PATATES("Patates"),
    EKMEK("Ekmek & Lavaş"),
    BULGUR_KINOA("Bulgur & Kinoa"),
    KARBONHIDRATSIZ("Sebze / Hafif")
}

@Immutable
@Serializable
enum class ExclusionTag(val displayName: String, val defaultExcluded: Boolean = false) {
    DOMUZ_ETI("Domuz Eti", defaultExcluded = true),
    KIRMIZI_ET("Kırmızı Et"),
    KUMES("Tavuk & Hindi"),
    DENIZ_URUNLERI("Balık & Deniz Ürünü"),
    GLUTEN("Glütensiz (Gluten Yok)"),
    SUT_URUNU("Süt Ürünsüz (Laktozsuz)"),
    YUMURTA("Yumurtasız"),
    RAFINE_SEKER("Şeker İlavesiz")
}

@Immutable
@Serializable
enum class CuisineVibe(
    val displayName: String,
    val subtitle: String,
    val highlights: String,
    val cardTintHex: Long
) {
    ASYA(
        displayName = "Asya Usulü",
        subtitle = "Wok tavalar, susam, soya sosu, zencefil ve noodle kaseleri",
        highlights = "Susam, Soya, Zencefil, Tavuk veya Tofu",
        cardTintHex = 0xFFFFEFE6
    ),
    MEKSIKA(
        displayName = "Meksika Usulü",
        subtitle = "Mısır, siyah fasulye, avokado, misket limonu ve fajita dokunuşları",
        highlights = "Kimyon, Mısır, Fajita, Avokado",
        cardTintHex = 0xFFFDF3E1
    ),
    ACILI(
        displayName = "Acılı & Baharatlı",
        subtitle = "İsot, pul biber, jalapeno, sarımsak ve yoğun aromalı tencere yemekleri",
        highlights = "Pul Biber, Acı Sos, İsot, Köz Biber",
        cardTintHex = 0xFFFEECE9
    ),
    LATIN(
        displayName = "Latin Mutfağı",
        subtitle = "Kişniş, limonlu marine etler, renkli kaseler ve ızgara lezzetler",
        highlights = "Kişniş, Limon, Pirinç Kasesi, Izgara",
        cardTintHex = 0xFFECF6F0
    ),
    AILEYE_UYGUN(
        displayName = "Aileye Uygun",
        subtitle = "Herkesin sevdiği, yumuşak baharatlı, doyurucu ve pratik ev yemekleri",
        highlights = "Fırın Tepsisi, Sulu Yemek, Köfte, Pilav",
        cardTintHex = 0xFFFFF5EB
    ),
    AKDENIZ_ZEYTINYAGLI(
        displayName = "Akdeniz & Zeytinyağlı",
        subtitle = "Sızma zeytinyağı, taze otlar, yoğurtlu mezeler ve fırın sebzeler",
        highlights = "Zeytinyağı, Kekik, Limon, Taze Sebze",
        cardTintHex = 0xFFEEF6F1
    ),
    HIZLI_PRATIK(
        displayName = "Hızlı & Pratik (15 Dk)",
        subtitle = "Yoğun günlerde tek tava veya az bulaşıkla dakikalar içinde hazır",
        highlights = "Tek Tava, Az Bulaşık, 15 Dakika",
        cardTintHex = 0xFFFFF1E6
    ),
    ANADOLU_KLASIK(
        displayName = "Anadolu Klasikleri",
        subtitle = "Domates salçalı tencere yemekleri, mercimek, bulgur ve ev sıcaklığı",
        highlights = "Domates Salçası, Nane, Sumak, Yoğurt",
        cardTintHex = 0xFFFBF0E4
    ),
    FIT_HAFIF(
        displayName = "Fit & Hafif",
        subtitle = "Temiz protein, yüksek lif ve dengeli makro değerleriyle hafif tabaklar",
        highlights = "Yüksek Protein, Düşük Yağ, Lifli",
        cardTintHex = 0xFFEAF5F0
    ),
    SOKAK_LEZZETLERI(
        displayName = "Ev Yapımı Sokak Lezzeti",
        subtitle = "Dürüm, ev burgeri, fırınlanmış baharatlı patates ve bol soslu tabaklar",
        highlights = "Lavaş, Baharatlı Sos, Izgara",
        cardTintHex = 0xFFFFF3E0
    )
}

@Immutable
@Serializable
enum class SwipeDecision(val displayName: String) {
    LOVE("İstiyorum"),
    LESS("Ara Sıra"),
    SKIP("İstemiyorum")
}

@Immutable
@Serializable
enum class KitchenEquipment(
    val displayName: String,
    val subtitle: String
) {
    OCAK("Ocak", "Tencere & tava yemekleri"),
    FIRIN("Fırın", "Tepsi, güveç ve fırın tarifleri"),
    IZGARA("Izgara / Döküm", "Közleme, mühürleme ve ızgara"),
    RONDO("Rondo / Blender", "Çorba, sos, smoothie ve ezme"),
    MIKRODALGA("Mikrodalga", "Hızlı ısıtma ve pratik kaseler"),
    AIRFRYER("Airfryer", "Az yağlı çıtır kızartma ve sebzeler"),
    TOST_MAKINESI("Tost Makinesi", "Izgara sandviç ve tostlar"),
    DUDUKLU("Düdüklü Tencere", "Hızlı bakliyat ve et pişirme")
}

@Immutable
@Serializable
enum class ShoppingCategory(val displayName: String) {
    SUT_URUNLERI("Süt Ürünleri"),
    EKMEK_UNLU("Ekmek & Unlu Mamuller"),
    TATLILAR_ATISTIRMALIK("Tatlılar & Atıştırmalıklar"),
    SEBZE_MEYVE("Sebze & Meyve"),
    ET_PROTEIN("Et, Tavuk & Protein"),
    BAKLIYAT_MAKARNA("Bakliyat, Makarna & Pirinç"),
    BAHARAT_SOS("Baharat, Salça & Yağlar")
}

@Immutable
@Serializable
enum class DishVisualStyle {
    BOWL_PROTEIN,
    PASTA_SAUCE,
    STIR_FRY_WOK,
    BREAKFAST_PLATE,
    OMELET_PAN,
    SOUP_STEW,
    GRILL_AIRFRYER,
    WRAP_TACOS,
    SALAD_FRESH,
    DESSERT_SNACK
}

@Immutable
@Serializable
data class IngredientItem(
    val name: String,
    val amountPerPerson: Double,
    val unit: String,
    val householdMeasurePerPerson: String,
    val category: ShoppingCategory,
    val estimatedBasePriceTl: Double,
    val isPantryStaple: Boolean = false
)

@Immutable
@Serializable
data class Recipe(
    val id: String,
    val title: String,
    val subtitle: String,
    val suitableSlots: List<MealSlot>,
    val temperature: TemperaturePref,
    val prepMinutes: Int,
    val calories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val dietCompatibility: List<DietPreference>,
    val carbBases: List<CarbBase>,
    val containsTags: List<ExclusionTag>,
    val allergenKeywords: List<String>,
    val cuisineVibes: List<CuisineVibe>,
    val requiredEquipment: List<KitchenEquipment>,
    val dishVisualStyle: DishVisualStyle,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val ingredients: List<IngredientItem>,
    val steps: List<String>,
    val estimatedCostPerPersonTl: Double
)

@Immutable
@Serializable
data class PlannedMeal(
    val id: String,
    val slot: MealSlot,
    val recipeId: String,
    val swapped: Boolean = false
)

@Immutable
@Serializable
data class DayPlan(
    val dateIso: String,
    val dayIndex: Int,
    val meals: List<PlannedMeal>,
    val swapsUsed: Int = 0,
    val maxSwapsPerDay: Int = 1
)

@Immutable
@Serializable
data class WeeklyMealPlan(
    val id: String,
    val weekNumber: Int,
    val startDateIso: String,
    val market: TurkishMarket,
    val personCount: Int,
    val days: List<DayPlan>,
    val checkedShoppingKeys: Set<String> = emptySet(),
    val generatedByGemini: Boolean = false
)

@Immutable
@Serializable
data class UserAccount(
    val email: String,
    val passwordHash: String,
    val salt: String,
    val isGuest: Boolean = false
)

@Immutable
@Serializable
data class UserPreferences(
    val market: TurkishMarket = TurkishMarket.MIGROS,
    val personCount: Int = 2,
    val hasKids: Boolean = false,
    val weeklyBudgetTl: Int = 3500,
    val mealSlots: List<MealSlotConfig> = listOf(
        MealSlotConfig(MealSlot.KAHVALTI, enabled = true, temperature = TemperaturePref.KARISIK),
        MealSlotConfig(MealSlot.OGLE, enabled = true, temperature = TemperaturePref.KARISIK),
        MealSlotConfig(MealSlot.AKSAM, enabled = true, temperature = TemperaturePref.SICAK)
    ),
    val dailyCalorieTarget: Int = 2100,
    val dailyProteinMinGrams: Int = 110,
    val dietPreference: DietPreference = DietPreference.STANDART,
    val preferredCarbs: Set<CarbBase> = setOf(CarbBase.PIRINC, CarbBase.MAKARNA, CarbBase.PATATES, CarbBase.EKMEK),
    val excludedTags: Set<ExclusionTag> = setOf(ExclusionTag.DOMUZ_ETI),
    val dislikedOrAllergies: Set<String> = emptySet(),
    val cuisineDecisions: Map<CuisineVibe, SwipeDecision> = emptyMap(),
    val kitchenEquipment: Set<KitchenEquipment> = setOf(
        KitchenEquipment.OCAK,
        KitchenEquipment.FIRIN,
        KitchenEquipment.AIRFRYER,
        KitchenEquipment.RONDO
    ),
    val onboardingCompleted: Boolean = false,
    val batteryFriendlyMode: Boolean = false,
    val geminiApiKey: String = "",
    val recentRecipeHistory: List<String> = emptyList(),
    val weekCounter: Int = 0,
    val plannerSeed: Long = 0L,
    val homeInventoryKeys: Set<String> = emptySet()
)

fun normalizeMainMealSlots(slots: List<MealSlotConfig>): List<MealSlotConfig> {
    val bySlot = slots.associateBy { it.slot }
    val mains = listOf(
        bySlot[MealSlot.KAHVALTI] ?: MealSlotConfig(MealSlot.KAHVALTI, enabled = true, temperature = TemperaturePref.KARISIK),
        bySlot[MealSlot.OGLE] ?: MealSlotConfig(MealSlot.OGLE, enabled = true, temperature = TemperaturePref.KARISIK),
        bySlot[MealSlot.AKSAM] ?: MealSlotConfig(MealSlot.AKSAM, enabled = true, temperature = TemperaturePref.SICAK)
    )
    return if (mains.any { it.enabled }) {
        mains
    } else {
        mains.map {
            if (it.slot == MealSlot.OGLE || it.slot == MealSlot.AKSAM) it.copy(enabled = true) else it
        }
    }
}

@Immutable
data class MarketBasketQuote(
    val market: TurkishMarket,
    val estimatedTotalTl: Double
)

@Immutable
data class ShoppingLineItem(
    val key: String,
    val name: String,
    val category: ShoppingCategory,
    val totalAmount: Double,
    val unit: String,
    val displayAmount: String,
    val estimatedCostTl: Double,
    val unitPriceTl: Double = 0.0,
    val unitPriceLabel: String = "",
    val cheapestMarket: TurkishMarket = TurkishMarket.MIGROS,
    val cheapestCostTl: Double = estimatedCostTl,
    val cheapestUnitPriceLabel: String = "",
    val isChecked: Boolean,
    val isPantryStaple: Boolean,
    val isInHomeInventory: Boolean = false
)
