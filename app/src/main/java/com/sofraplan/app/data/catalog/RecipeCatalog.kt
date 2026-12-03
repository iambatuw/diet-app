package com.sofraplan.app.data.catalog

import com.sofraplan.app.data.model.CarbBase
import com.sofraplan.app.data.model.CuisineVibe
import com.sofraplan.app.data.model.DietPreference
import com.sofraplan.app.data.model.DishVisualStyle
import com.sofraplan.app.data.model.ExclusionTag
import com.sofraplan.app.data.model.IngredientItem
import com.sofraplan.app.data.model.KitchenEquipment
import com.sofraplan.app.data.model.MealSlot
import com.sofraplan.app.data.model.Recipe
import com.sofraplan.app.data.model.ShoppingCategory
import com.sofraplan.app.data.model.TemperaturePref

object RecipeCatalog {

    val commonAllergens: List<String> = listOf(
        "Yer Fıstığı",
        "Fındık / Ceviz",
        "Süt / Yoğurt",
        "Yumurta",
        "Soğan",
        "Sarımsak",
        "Mantar",
        "Patlıcan",
        "Bamya",
        "Brokoli",
        "Acı Biber",
        "Susam",
        "Balık / Deniz Ürünü",
        "Gluten"
    )

    private fun ing(
        name: String,
        amountPerPerson: Double,
        unit: String,
        measure: String,
        category: ShoppingCategory,
        priceTl: Double,
        pantry: Boolean = false
    ) = IngredientItem(
        name = name,
        amountPerPerson = amountPerPerson,
        unit = unit,
        householdMeasurePerPerson = measure,
        category = category,
        estimatedBasePriceTl = priceTl,
        isPantryStaple = pantry
    )

    private val coreRecipes: List<Recipe> = listOf(
        // ==================== KAHVALTI (SICAK & SOĞUK) ====================
        Recipe(
            id = "kah_menemen_lor",
            title = "Lor Peynirli Bol Domatesli Menemen",
            subtitle = "Sıcak tavada köz biber dokunuşlu klasik yüksek proteinli kahvaltı",
            suitableSlots = listOf(MealSlot.KAHVALTI),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 14,
            calories = 460,
            proteinGrams = 28,
            carbsGrams = 34,
            fatGrams = 22,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN, DietPreference.VEJETARYEN, DietPreference.AKDENIZ),
            carbBases = listOf(CarbBase.EKMEK, CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.YUMURTA, ExclusionTag.SUT_URUNU, ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Yumurta", "Süt / Yoğurt", "Gluten"),
            cuisineVibes = listOf(CuisineVibe.ANADOLU_KLASIK, CuisineVibe.AILEYE_UYGUN, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.OMELET_PAN,
            primaryColorHex = 0xFFE85D2A,
            accentColorHex = 0xFFF5B700,
            estimatedCostPerPersonTl = 58.0,
            ingredients = listOf(
                ing("Yumurta", 2.0, "adet", "2 adet orta boy", ShoppingCategory.ET_PROTEIN, 12.0),
                ing("Lor Peyniri", 60.0, "g", "3 yemek kaşığı", ShoppingCategory.SUT_URUNLERI, 14.0),
                ing("Domates", 160.0, "g", "2 adet olgun domates", ShoppingCategory.SEBZE_MEYVE, 12.0),
                ing("Çarliston Biber", 50.0, "g", "1 adet ince doğranmış", ShoppingCategory.SEBZE_MEYVE, 5.0),
                ing("Domates Salçası", 10.0, "g", "1 tatlı kaşığı", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true),
                ing("Tam Buğday Ekmeği", 50.0, "g", "2 dilim kızarmış", ShoppingCategory.EKMEK_UNLU, 7.0),
                ing("Zeytinyağı", 10.0, "ml", "1 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true),
                ing("Tuz & Toz Kırmızı Biber", 3.0, "g", "1/2 çay kaşığı tuz, 1/2 çay kaşığı toz biber", ShoppingCategory.BAHARAT_SOS, 1.0, pantry = true)
            ),
            steps = listOf(
                "Tavada zeytinyağını orta ateşte ısıtıp ince doğranmış çarliston biberleri 3 dakika soteleyin.",
                "Domates salçasını ekleyip kokusu çıkana kadar 1 dakika kavurun, ardından kabuğu soyulmuş küp domatesleri ilave edin.",
                "Tuz ve toz kırmızı biberi ekleyerek domatesler suyunu hafif çekene kadar 5 dakika pişirin.",
                "Çırpılmış yumurtaları ve lor peynirini tavaya ekleyin, spatula ile hafifçe karıştırarak yumuşak kıvamda pişirin.",
                "Kızarmış tam buğday ekmeği dilimleriyle sıcak servis edin."
            )
        ),
        Recipe(
            id = "kah_yulaf_tahini_kase",
            title = "Fıstık Ezmeli & Chia'lı Fit Yulaf Kasesi",
            subtitle = "Soğuk veya ılık hazırlanabilen, yüksek lif ve protein destekli tatlı kahvaltı",
            suitableSlots = listOf(MealSlot.KAHVALTI, MealSlot.SABAH_ARA),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 8,
            calories = 430,
            proteinGrams = 22,
            carbsGrams = 52,
            fatGrams = 15,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.VEGAN, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.BULGUR_KINOA, CarbBase.EKMEK),
            containsTags = listOf(ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Süt / Yoğurt", "Yer Fıstığı", "Fındık / Ceviz"),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = emptyList(),
            dishVisualStyle = DishVisualStyle.BOWL_PROTEIN,
            primaryColorHex = 0xFFD97706,
            accentColorHex = 0xFF7C4D25,
            estimatedCostPerPersonTl = 46.0,
            ingredients = listOf(
                ing("Yulaf Ezmesi", 60.0, "g", "6 yemek kaşığı", ShoppingCategory.BAKLIYAT_MAKARNA, 8.0),
                ing("Süzme Yoğurt (veya Bitkisel Yoğurt)", 150.0, "g", "5 yemek kaşığı", ShoppingCategory.SUT_URUNLERI, 18.0),
                ing("Muz", 100.0, "g", "1 adet orta boy dilimli", ShoppingCategory.SEBZE_MEYVE, 10.0),
                ing("Şekersiz Fıstık Ezmesi", 20.0, "g", "1 yemek kaşığı", ShoppingCategory.TATLILAR_ATISTIRMALIK, 9.0),
                ing("Tarçın", 2.0, "g", "1/2 çay kaşığı", ShoppingCategory.BAHARAT_SOS, 1.0, pantry = true)
            ),
            steps = listOf(
                "Kaseye süzme yoğurdu ve yulaf ezmesini alıp tarçınla pürüzsüz olana kadar karıştırın.",
                "Üzerine dilimlenmiş taze muzları yerleştirin.",
                "Fıstık ezmesini kaşık ucuyla gezdirerek soğuk olarak servis edin."
            )
        ),
        Recipe(
            id = "kah_avokado_tost_yumurta",
            title = "Avokado Ezmeli Çıtır Yumurta Tost",
            subtitle = "Tost makinesi veya tavada hazırlanan kremamsı Akdeniz kahvaltısı",
            suitableSlots = listOf(MealSlot.KAHVALTI),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 12,
            calories = 480,
            proteinGrams = 25,
            carbsGrams = 38,
            fatGrams = 25,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.AKDENIZ, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.EKMEK),
            containsTags = listOf(ExclusionTag.YUMURTA, ExclusionTag.GLUTEN, ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Yumurta", "Gluten", "Süt / Yoğurt"),
            cuisineVibes = listOf(CuisineVibe.AKDENIZ_ZEYTINYAGLI, CuisineVibe.FIT_HAFIF, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.TOST_MAKINESI),
            dishVisualStyle = DishVisualStyle.BREAKFAST_PLATE,
            primaryColorHex = 0xFF4F8A4B,
            accentColorHex = 0xFFF29F05,
            estimatedCostPerPersonTl = 64.0,
            ingredients = listOf(
                ing("Ekşi Mayalı Ekmek", 70.0, "g", "2 kalın dilim", ShoppingCategory.EKMEK_UNLU, 12.0),
                ing("Avokado", 80.0, "g", "1/2 adet olgun", ShoppingCategory.SEBZE_MEYVE, 24.0),
                ing("Yumurta", 2.0, "adet", "2 adet haşlanmış veya göz", ShoppingCategory.ET_PROTEIN, 12.0),
                ing("Beyaz Peynir", 40.0, "g", "1 kibrit kutusu", ShoppingCategory.SUT_URUNLERI, 12.0),
                ing("Limon Suyu & Pul Biber", 5.0, "ml", "1 tatlı kaşığı limon, 1 çay kaşığı pul biber", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true)
            ),
            steps = listOf(
                "Ekşi mayalı ekmek dilimlerini tost makinesinde 3 dakika çıtırlaşana kadar kızartın.",
                "Olgun avokadoyu çatalla ezip limon suyu, tuz ve pul biberle karıştırın.",
                "Kızarmış ekmeklerin üzerine avokado püresini sürün, ufalanmış beyaz peyniri serpin.",
                "Tost makinesinin ızgarasında veya ayrı ufak tavada pişirdiğiniz yumurtayı üzerine ekleyip sıcak servis yapın."
            )
        ),
        Recipe(
            id = "kah_serpme_fit_tabak",
            title = "Ezine Peynirli Zeytinli Soğuk Kahvaltı Tabağı",
            subtitle = "Pişirme gerektirmeyen, taze yeşillik ve cevizli hızlı kahvaltı",
            suitableSlots = listOf(MealSlot.KAHVALTI),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 7,
            calories = 440,
            proteinGrams = 23,
            carbsGrams = 32,
            fatGrams = 24,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.AKDENIZ, DietPreference.PESKETARYEN),
            carbBases = listOf(CarbBase.EKMEK, CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.SUT_URUNU, ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Süt / Yoğurt", "Gluten", "Fındık / Ceviz"),
            cuisineVibes = listOf(CuisineVibe.ANADOLU_KLASIK, CuisineVibe.AKDENIZ_ZEYTINYAGLI, CuisineVibe.HIZLI_PRATIK, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = emptyList(),
            dishVisualStyle = DishVisualStyle.BREAKFAST_PLATE,
            primaryColorHex = 0xFF2E7D5B,
            accentColorHex = 0xFFE55934,
            estimatedCostPerPersonTl = 55.0,
            ingredients = listOf(
                ing("Ezine Beyaz Peynir", 80.0, "g", "2 kibrit kutusu", ShoppingCategory.SUT_URUNLERI, 24.0),
                ing("Siyah Zeytin", 30.0, "g", "10-12 adet", ShoppingCategory.SEBZE_MEYVE, 9.0),
                ing("Salatalık & Domates", 160.0, "g", "1 salatalık + 1 domates", ShoppingCategory.SEBZE_MEYVE, 10.0),
                ing("Ceviz İçi", 15.0, "g", "3 tam ceviz", ShoppingCategory.TATLILAR_ATISTIRMALIK, 7.0),
                ing("Çavdar Ekmeği", 50.0, "g", "2 dilim", ShoppingCategory.EKMEK_UNLU, 5.0)
            ),
            steps = listOf(
                "Salatalık ve domatesleri iri dilimler halinde doğrayıp servis tabağına alın.",
                "Ezine peynirini, siyah zeytini ve ceviz içlerini tabağa yerleştirin.",
                "Üzerine hafif kekik ve zeytinyağı gezdirip çavdar ekmeğiyle servis edin."
            )
        ),
        Recipe(
            id = "kah_tofu_scramble_vegan",
            title = "Zerdeçallı Sebzeli Vegan Tofu Tava",
            subtitle = "Bitkisel yüksek proteinli, biberli ve mantarlı sıcak kahvaltı",
            suitableSlots = listOf(MealSlot.KAHVALTI),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 15,
            calories = 410,
            proteinGrams = 24,
            carbsGrams = 34,
            fatGrams = 19,
            dietCompatibility = listOf(DietPreference.VEGAN, DietPreference.VEJETARYEN, DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.EKMEK, CarbBase.KARBONHIDRATSIZ),
            containsTags = emptyList(),
            allergenKeywords = listOf("Mantar", "Sarımsak", "Gluten"),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.OMELET_PAN,
            primaryColorHex = 0xFFE5A93B,
            accentColorHex = 0xFF4F8A4B,
            estimatedCostPerPersonTl = 62.0,
            ingredients = listOf(
                ing("Sert Tofu", 140.0, "g", "1/2 paket ufalanmış", ShoppingCategory.ET_PROTEIN, 32.0),
                ing("Kapya Biber", 60.0, "g", "1/2 adet küp doğranmış", ShoppingCategory.SEBZE_MEYVE, 7.0),
                ing("Kültür Mantarı", 60.0, "g", "3 adet dilimli", ShoppingCategory.SEBZE_MEYVE, 9.0),
                ing("Zerdeçal & Toz Biber", 4.0, "g", "1/2 çay kaşığı zerdeçal, 1/2 çay kaşığı toz biber", ShoppingCategory.BAHARAT_SOS, 2.0, pantry = true),
                ing("Tam Tahıllı Ekmek", 50.0, "g", "2 dilim", ShoppingCategory.EKMEK_UNLU, 8.0),
                ing("Zeytinyağı", 10.0, "ml", "1 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true)
            ),
            steps = listOf(
                "Zeytinyağında kapya biber ve dilimlenmiş mantarları 4 dakika soteleyin.",
                "Ufalanmış tofuyu tavaya alıp zerdeçal, toz biber ve tuzla karıştırarak 5 dakika pişirin.",
                "Tam tahıllı kızarmış ekmek dilimleriyle sıcak servis edin."
            )
        ),
        Recipe(
            id = "kah_airfryer_borek_omlet",
            title = "Airfryer'da Ispanaklı Yufkasız Peynirli Fırın Omlet",
            subtitle = "Hafif kabaran, altın sarısı kabuklu pratik protein kahvaltısı",
            suitableSlots = listOf(MealSlot.KAHVALTI),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 15,
            calories = 450,
            proteinGrams = 30,
            carbsGrams = 24,
            fatGrams = 25,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN, DietPreference.VEJETARYEN, DietPreference.DUSUK_KARBONHIDRAT),
            carbBases = listOf(CarbBase.EKMEK, CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.YUMURTA, ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Yumurta", "Süt / Yoğurt"),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.AILEYE_UYGUN, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.AIRFRYER),
            dishVisualStyle = DishVisualStyle.OMELET_PAN,
            primaryColorHex = 0xFF3E7B48,
            accentColorHex = 0xFFF29F05,
            estimatedCostPerPersonTl = 56.0,
            ingredients = listOf(
                ing("Yumurta", 3.0, "adet", "3 adet çırpılmış", ShoppingCategory.ET_PROTEIN, 18.0),
                ing("Kaşar Peyniri", 40.0, "g", "2 yemek kaşığı rendelenmiş", ShoppingCategory.SUT_URUNLERI, 16.0),
                ing("Ispanak", 80.0, "g", "1 büyük avuç doğranmış", ShoppingCategory.SEBZE_MEYVE, 10.0),
                ing("Tam Buğday Ekmeği", 40.0, "g", "1.5 dilim", ShoppingCategory.EKMEK_UNLU, 6.0),
                ing("Tuz & Karabiber", 2.0, "g", "1/2 çay kaşığı tuz, 1 tutam karabiber", ShoppingCategory.BAHARAT_SOS, 1.0, pantry = true)
            ),
            steps = listOf(
                "Küçük fırın kabını yağlayıp doğranmış ıspanakları tabana yayın.",
                "Çırpılmış yumurtayı tuz ve karabiberle tatlandırıp ıspanakların üzerine dökün.",
                "Rendelenmiş kaşar peynirini ekleyip Airfryer'da 175°C'de 10 dakika pişirin."
            )
        ),

        // ==================== SABAH / İKİNDİ ARA ÖĞÜN ====================
        Recipe(
            id = "ara_kefir_badem_meyve",
            title = "Orman Meyveli Kefir & Kavrulmuş Badem",
            subtitle = "Probiyotik destekli, serinletici ve tok tutan soğuk ara öğün",
            suitableSlots = listOf(MealSlot.SABAH_ARA, MealSlot.IKINDI_ARA),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 3,
            calories = 230,
            proteinGrams = 12,
            carbsGrams = 22,
            fatGrams = 10,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.AKDENIZ, DietPreference.YUKSEK_PROTEIN, DietPreference.PESKETARYEN),
            carbBases = listOf(CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Süt / Yoğurt", "Fındık / Ceviz"),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.HIZLI_PRATIK, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = emptyList(),
            dishVisualStyle = DishVisualStyle.DESSERT_SNACK,
            primaryColorHex = 0xFFB83B5E,
            accentColorHex = 0xFFF3E5AB,
            estimatedCostPerPersonTl = 32.0,
            ingredients = listOf(
                ing("Sade Kefir", 200.0, "ml", "1 su bardağı", ShoppingCategory.SUT_URUNLERI, 16.0),
                ing("Çiğ Badem", 15.0, "g", "12-14 adet", ShoppingCategory.TATLILAR_ATISTIRMALIK, 9.0),
                ing("Çilek veya Elma", 80.0, "g", "1 küçük porsiyon", ShoppingCategory.SEBZE_MEYVE, 7.0)
            ),
            steps = listOf(
                "Soğuk sade kefiri bardağa alın.",
                "Yanında taze meyve ve çiğ badem ile soğuk tüketin."
            )
        ),
        Recipe(
            id = "ara_hurma_kakao_truff",
            title = "Kakaolu Hurma & Fındık Enerji Topları",
            subtitle = "Rafine şekersiz, kahvenin yanına yakışan fit tatlı atıştırmalık",
            suitableSlots = listOf(MealSlot.SABAH_ARA, MealSlot.IKINDI_ARA),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 10,
            calories = 240,
            proteinGrams = 8,
            carbsGrams = 30,
            fatGrams = 11,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.VEGAN, DietPreference.AKDENIZ, DietPreference.PESKETARYEN),
            carbBases = listOf(CarbBase.KARBONHIDRATSIZ),
            containsTags = emptyList(),
            allergenKeywords = listOf("Fındık / Ceviz"),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.AILEYE_UYGUN, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.RONDO),
            dishVisualStyle = DishVisualStyle.DESSERT_SNACK,
            primaryColorHex = 0xFF6B3E26,
            accentColorHex = 0xFFD99B52,
            estimatedCostPerPersonTl = 28.0,
            ingredients = listOf(
                ing("Medine Hurması", 45.0, "g", "3 adet çekirdeksiz", ShoppingCategory.TATLILAR_ATISTIRMALIK, 14.0),
                ing("Kavrulmuş Fındık", 18.0, "g", "1 yemek kaşığı", ShoppingCategory.TATLILAR_ATISTIRMALIK, 10.0),
                ing("Ham Kakao", 5.0, "g", "1 tatlı kaşığı", ShoppingCategory.TATLILAR_ATISTIRMALIK, 4.0)
            ),
            steps = listOf(
                "Sıcak suda 5 dakika yumuşatılmış hurmaları, fındığı ve kakaoyu rondodan geçirin.",
                "Elde ettiğiniz hamuru 3 küçük top haline getirip soğuk servis edin."
            )
        ),
        Recipe(
            id = "ara_suzme_yogurt_granola",
            title = "Ballı Çıtır Granola & Süzme Yoğurt Kupu",
            subtitle = "İkindi saatinde tatlı isteğini dengeleyen kremamsı kase",
            suitableSlots = listOf(MealSlot.SABAH_ARA, MealSlot.IKINDI_ARA),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 4,
            calories = 260,
            proteinGrams = 14,
            carbsGrams = 29,
            fatGrams = 9,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.YUKSEK_PROTEIN, DietPreference.AKDENIZ),
            carbBases = listOf(CarbBase.EKMEK, CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.SUT_URUNU, ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Süt / Yoğurt", "Gluten", "Fındık / Ceviz"),
            cuisineVibes = listOf(CuisineVibe.AILEYE_UYGUN, CuisineVibe.FIT_HAFIF, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = emptyList(),
            dishVisualStyle = DishVisualStyle.DESSERT_SNACK,
            primaryColorHex = 0xFFF29F05,
            accentColorHex = 0xFFFFF8E7,
            estimatedCostPerPersonTl = 35.0,
            ingredients = listOf(
                ing("Süzme Yoğurt", 140.0, "g", "4 yemek kaşığı", ShoppingCategory.SUT_URUNLERI, 16.0),
                ing("Yulaflı Granola", 30.0, "g", "3 yemek kaşığı", ShoppingCategory.TATLILAR_ATISTIRMALIK, 12.0),
                ing("Çiçek Balı", 10.0, "g", "1 tatlı kaşığı", ShoppingCategory.TATLILAR_ATISTIRMALIK, 7.0)
            ),
            steps = listOf(
                "Süzme yoğurdu küçük kaseye alın.",
                "Üzerine granola ve balı gezdirip hemen tüketin."
            )
        ),
        Recipe(
            id = "ara_kasarli_tost_yarim",
            title = "Fesleğenli Yarım Çıtır Kaşarlı Tost",
            subtitle = "Sıcak ara öğün sevenler için pratik, doyurucu küçük tost",
            suitableSlots = listOf(MealSlot.SABAH_ARA, MealSlot.IKINDI_ARA),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 7,
            calories = 270,
            proteinGrams = 15,
            carbsGrams = 26,
            fatGrams = 12,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN),
            carbBases = listOf(CarbBase.EKMEK),
            containsTags = listOf(ExclusionTag.SUT_URUNU, ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Süt / Yoğurt", "Gluten"),
            cuisineVibes = listOf(CuisineVibe.AILEYE_UYGUN, CuisineVibe.HIZLI_PRATIK, CuisineVibe.SOKAK_LEZZETLERI),
            requiredEquipment = listOf(KitchenEquipment.TOST_MAKINESI),
            dishVisualStyle = DishVisualStyle.WRAP_TACOS,
            primaryColorHex = 0xFFE69F00,
            accentColorHex = 0xFF4F8A4B,
            estimatedCostPerPersonTl = 29.0,
            ingredients = listOf(
                ing("Tam Buğday Tost Ekmeği", 50.0, "g", "2 küçük dilim", ShoppingCategory.EKMEK_UNLU, 7.0),
                ing("Kaşar Peyniri", 45.0, "g", "3 ince dilim", ShoppingCategory.SUT_URUNLERI, 18.0),
                ing("Domates", 40.0, "g", "2 ince dilim", ShoppingCategory.SEBZE_MEYVE, 4.0)
            ),
            steps = listOf(
                "Ekmek arasına kaşar peyniri ve ince domates dilimlerini yerleştirin.",
                "Isınmış tost makinesinde peynir eriyene kadar 4 dakika bastırın."
            )
        ),
        Recipe(
            id = "ara_mercimek_corbasi_kupa",
            title = "Kırmızı Mercimekli Sıcak Kupa Çorba",
            subtitle = "Blenderdan geçmiş pürüzsüz, iç ısıtan hafif öğün arası",
            suitableSlots = listOf(MealSlot.SABAH_ARA, MealSlot.IKINDI_ARA),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 18,
            calories = 220,
            proteinGrams = 13,
            carbsGrams = 32,
            fatGrams = 5,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.VEGAN, DietPreference.AKDENIZ, DietPreference.PESKETARYEN),
            carbBases = listOf(CarbBase.BULGUR_KINOA, CarbBase.KARBONHIDRATSIZ),
            containsTags = emptyList(),
            allergenKeywords = listOf("Soğan"),
            cuisineVibes = listOf(CuisineVibe.ANADOLU_KLASIK, CuisineVibe.AILEYE_UYGUN, CuisineVibe.FIT_HAFIF),
            requiredEquipment = listOf(KitchenEquipment.OCAK, KitchenEquipment.RONDO),
            dishVisualStyle = DishVisualStyle.SOUP_STEW,
            primaryColorHex = 0xFFE67E22,
            accentColorHex = 0xFF2E7D5B,
            estimatedCostPerPersonTl = 19.0,
            ingredients = listOf(
                ing("Kırmızı Mercimek", 50.0, "g", "3 yemek kaşığı", ShoppingCategory.BAKLIYAT_MAKARNA, 6.0),
                ing("Kuru Soğan", 35.0, "g", "1/2 küçük boy", ShoppingCategory.SEBZE_MEYVE, 3.0),
                ing("Domates Salçası", 8.0, "g", "1/2 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true),
                ing("Zeytinyağı", 5.0, "ml", "1 tatlı kaşığı", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true),
                ing("Kuru Nane & Kimyon", 2.0, "g", "1/2 çay kaşığı nane, 1/2 çay kaşığı kimyon", ShoppingCategory.BAHARAT_SOS, 1.0, pantry = true)
            ),
            steps = listOf(
                "Soğanı zeytinyağında kavurup salçayı ekleyin.",
                "Yıkanmış kırmızı mercimeği ve sıcak suyu ekleyip 15 dakika haşlayın.",
                "Rondo/blender ile pürüzsüz hale getirip nane ve kimyon ile sıcak servis edin."
            )
        ),

        // ==================== ÖĞLE & AKŞAM — TAVUK / HİNDİ ====================
        Recipe(
            id = "ana_asya_teriyaki_tavuk_pilav",
            title = "Asya Usulü Susamlı Teriyaki Tavuk & Yasemin Pilavı",
            subtitle = "Wok tavada soya soslu, zencefilli ve çıtır susamlı karamelize kase",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 22,
            calories = 640,
            proteinGrams = 46,
            carbsGrams = 68,
            fatGrams = 18,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.PIRINC),
            containsTags = listOf(ExclusionTag.KUMES, ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Susam", "Sarımsak", "Gluten"),
            cuisineVibes = listOf(CuisineVibe.ASYA, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.STIR_FRY_WOK,
            primaryColorHex = 0xFFD35400,
            accentColorHex = 0xFF27AE60,
            estimatedCostPerPersonTl = 92.0,
            ingredients = listOf(
                ing("Tavuk Göğsü", 180.0, "g", "180 g kuşbaşı", ShoppingCategory.ET_PROTEIN, 48.0),
                ing("Yasemin veya Baldo Pirinç", 80.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 12.0),
                ing("Brokoli", 90.0, "g", "4-5 küçük çiçek", ShoppingCategory.SEBZE_MEYVE, 14.0),
                ing("Soya Sosu", 20.0, "ml", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 9.0),
                ing("Sarımsak & Toz Zencefil", 5.0, "g", "1 diş sarımsak, 1/2 çay kaşığı zencefil", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true),
                ing("Bal & Susam", 10.0, "g", "1 tatlı kaşığı bal, 1 tatlı kaşığı susam", ShoppingCategory.BAHARAT_SOS, 6.0)
            ),
            steps = listOf(
                "Pirinci yıkayıp üzerini 1.5 parmak geçecek sıcak su ve bir tutam tuzla kısık ateşte 12 dakika demleyin.",
                "Kızgın tavada 1 yemek kaşığı yağ ile kuşbaşı tavukları yüksek ateşte mühürleyin.",
                "Brokoli çiçeklerini ve sarımsağı ekleyip 3 dakika çevirin.",
                "Soya sosu, bal ve zencefili ekleyip sos parlaklaşıp tavuğu kaplayana kadar 2 dakika pişirin.",
                "Sıcak pilavın üzerine alıp susam serperek servis edin."
            )
        ),
        Recipe(
            id = "ana_meksika_tavuk_fajita_lavas",
            title = "Meksika Usulü Renkli Tavuk Fajita Dürüm",
            subtitle = "Renkli biberler, kimyon, mısır ve yoğurt soslu sıcak lavaş dürüm",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 20,
            calories = 620,
            proteinGrams = 44,
            carbsGrams = 62,
            fatGrams = 20,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.EKMEK, CarbBase.PIRINC),
            containsTags = listOf(ExclusionTag.KUMES, ExclusionTag.GLUTEN, ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Gluten", "Süt / Yoğurt", "Soğan", "Acı Biber"),
            cuisineVibes = listOf(CuisineVibe.MEKSIKA, CuisineVibe.LATIN, CuisineVibe.ACILI, CuisineVibe.SOKAK_LEZZETLERI),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.WRAP_TACOS,
            primaryColorHex = 0xFFE74C3C,
            accentColorHex = 0xFFF1C40F,
            estimatedCostPerPersonTl = 88.0,
            ingredients = listOf(
                ing("Tavuk Göğsü", 170.0, "g", "170 g jülyen doğranmış", ShoppingCategory.ET_PROTEIN, 45.0),
                ing("Tam Buğday Lavaş", 75.0, "g", "1 büyük adet", ShoppingCategory.EKMEK_UNLU, 10.0),
                ing("Kapya & Yeşil Biber", 100.0, "g", "1/2 kapya + 1 yeşil biber", ShoppingCategory.SEBZE_MEYVE, 12.0),
                ing("Haşlanmış Mısır", 40.0, "g", "2 yemek kaşığı", ShoppingCategory.SEBZE_MEYVE, 6.0),
                ing("Kuru Soğan", 50.0, "g", "1/2 adet piyazlık", ShoppingCategory.SEBZE_MEYVE, 3.0),
                ing("Domates Salçası", 15.0, "g", "1 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true),
                ing("Süzme Yoğurt (Sos İçin)", 40.0, "g", "1.5 yemek kaşığı", ShoppingCategory.SUT_URUNLERI, 5.0),
                ing("Kimyon, Toz Biber & Acı Pul Biber", 4.0, "g", "1 çay kaşığı kimyon, 1 çay kaşığı toz biber, 1/2 çay kaşığı pul biber", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Tavukları kimyon, toz biber, pul biber ve 1 tatlı kaşığı zeytinyağı ile harmanlayın.",
                "Kızgın döküm veya normal tavada tavukları 5 dakika soteleyip doğranmış soğan ve renkli biberleri ekleyin.",
                "Domates salçası ve 2 yemek kaşığı su ekleyerek 4 dakika sosun özdeşleşmesini sağlayın, mısırları katın.",
                "Isıtılmış lavaşa süzme yoğurt sürüp fajita harcını doldurarak dürüm yapın."
            )
        ),
        Recipe(
            id = "ana_airfryer_baharatli_tavuk_patates",
            title = "Airfryer'da Çıtır Kekikli Tavuk & Baharatlı Patates",
            subtitle = "Az yağla altın çıtırlığında, aile boyu sevilen pratik akşam klasiği",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 24,
            calories = 630,
            proteinGrams = 43,
            carbsGrams = 64,
            fatGrams = 20,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.PATATES),
            containsTags = listOf(ExclusionTag.KUMES),
            allergenKeywords = listOf("Sarımsak"),
            cuisineVibes = listOf(CuisineVibe.AILEYE_UYGUN, CuisineVibe.SOKAK_LEZZETLERI, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.AIRFRYER),
            dishVisualStyle = DishVisualStyle.GRILL_AIRFRYER,
            primaryColorHex = 0xFFE67E22,
            accentColorHex = 0xFF2E7D5B,
            estimatedCostPerPersonTl = 82.0,
            ingredients = listOf(
                ing("Tavuk Pirzola / Kalça", 190.0, "g", "2 adet kemiksiz", ShoppingCategory.ET_PROTEIN, 50.0),
                ing("Patates", 220.0, "g", "1 büyük boy elma dilim", ShoppingCategory.SEBZE_MEYVE, 12.0),
                ing("Domates Salçası", 12.0, "g", "1 tatlı kaşığı", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true),
                ing("Zeytinyağı", 12.0, "ml", "1 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 5.0, pantry = true),
                ing("Kekik, Toz Kırmızı Biber & Tuz", 5.0, "g", "1 çay kaşığı kekik, 1 çay kaşığı toz biber, 1 çay kaşığı tuz", ShoppingCategory.BAHARAT_SOS, 2.0, pantry = true),
                ing("Roka & Domates", 80.0, "g", "Yan salata için", ShoppingCategory.SEBZE_MEYVE, 10.0)
            ),
            steps = listOf(
                "Elma dilim patatesleri ve tavukları ayrı kaplarda zeytinyağı, salça, kekik, toz kırmızı biber ve tuzla harmanlayın.",
                "Airfryer sepetine önce patatesleri alıp 195°C'de 10 dakika pişirin.",
                "Tavukları da ekleyip 12 dakika daha birlikte kızartın, arada sepeti sallayın.",
                "Yanında taze roka-domates salatası ile sıcak servis edin."
            )
        ),
        Recipe(
            id = "ana_salcali_tavuklu_makarna",
            title = "Domates Salçalı & Fesleğenli Tavuklu Penne Makarna",
            subtitle = "Anne usulü salça sosuyla yüksek proteinli, her yaştan favori tabak",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 22,
            calories = 660,
            proteinGrams = 42,
            carbsGrams = 76,
            fatGrams = 18,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.MAKARNA),
            containsTags = listOf(ExclusionTag.KUMES, ExclusionTag.GLUTEN, ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Gluten", "Sarımsak", "Süt / Yoğurt"),
            cuisineVibes = listOf(CuisineVibe.AILEYE_UYGUN, CuisineVibe.ANADOLU_KLASIK, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.PASTA_SAUCE,
            primaryColorHex = 0xFFD9381E,
            accentColorHex = 0xFF3E8914,
            estimatedCostPerPersonTl = 79.0,
            ingredients = listOf(
                ing("Penne veya Burgu Makarna", 90.0, "g", "1 su bardağı çiğ", ShoppingCategory.BAKLIYAT_MAKARNA, 10.0),
                ing("Tavuk Göğsü", 160.0, "g", "160 g küp doğranmış", ShoppingCategory.ET_PROTEIN, 43.0),
                ing("Domates Salçası", 25.0, "g", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 5.0, pantry = true),
                ing("Domates", 100.0, "g", "1 adet rendelenmiş", ShoppingCategory.SEBZE_MEYVE, 6.0),
                ing("Rendelenmiş Kaşar Peyniri", 20.0, "g", "1 yemek kaşığı", ShoppingCategory.SUT_URUNLERI, 8.0),
                ing("Sarımsak, Tuz, Toz Biber & Kuru Fesleğen", 5.0, "g", "1 diş sarımsak, 1 çay kaşığı tuz, 1 çay kaşığı toz biber", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true),
                ing("Zeytinyağı", 10.0, "ml", "1 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true)
            ),
            steps = listOf(
                "Tuzlu kaynar suda makarnayı 9 dakika haşlayıp suyundan yarım çay bardağı ayırarak süzün.",
                "Geniş tavada zeytinyağı ve sarımsağı ısıtıp tavuk küplerini suyunu salıp çekene kadar soteleyin.",
                "1.5 yemek kaşığı domates salçası, rendelenmiş domates, tuz ve toz kırmızı biberi ekleyip 4 dakika pişirin.",
                "Ayırdığınız makarna suyunu sosa ekleyip makarnayla harmanlayın, üzerine kaşar serperek sıcak servis edin."
            )
        ),
        Recipe(
            id = "ana_tavuk_sezar_soguk_salata",
            title = "Izgara Tavuklu & Krutonlu Soğuk Akdeniz Salata Kasesi",
            subtitle = "Öğle sıcağında ferahlatan, yüksek proteinli doyurucu soğuk kase",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 16,
            calories = 520,
            proteinGrams = 44,
            carbsGrams = 34,
            fatGrams = 22,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN, DietPreference.AKDENIZ, DietPreference.DUSUK_KARBONHIDRAT),
            carbBases = listOf(CarbBase.EKMEK, CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.KUMES, ExclusionTag.GLUTEN, ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Gluten", "Süt / Yoğurt"),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.AKDENIZ_ZEYTINYAGLI, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.IZGARA),
            dishVisualStyle = DishVisualStyle.SALAD_FRESH,
            primaryColorHex = 0xFF2E7D5B,
            accentColorHex = 0xFFF26419,
            estimatedCostPerPersonTl = 84.0,
            ingredients = listOf(
                ing("Tavuk Göğsü", 180.0, "g", "180 g ince dilimli", ShoppingCategory.ET_PROTEIN, 48.0),
                ing("Marul & Akdeniz Yeşilliği", 120.0, "g", "1 büyük kase", ShoppingCategory.SEBZE_MEYVE, 12.0),
                ing("Çeri Domates", 80.0, "g", "6-7 adet", ShoppingCategory.SEBZE_MEYVE, 8.0),
                ing("Süzme Yoğurt & Limon Sosu", 50.0, "g", "2 yemek kaşığı", ShoppingCategory.SUT_URUNLERI, 6.0),
                ing("Tam Buğday Kruton", 30.0, "g", "1 avuç", ShoppingCategory.EKMEK_UNLU, 6.0),
                ing("Zeytinyağı & Kekik", 10.0, "ml", "1 yemek kaşığı yağ, 1 çay kaşığı kekik", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true)
            ),
            steps = listOf(
                "Tavuk göğsünü kekik ve tuzla ovup ızgara tavada her iki yüzünü 4 dakika pişirin, soğumaya bırakın.",
                "Marul ve çeri domatesleri büyük kaseye alın.",
                "Süzme yoğurt, limon suyu ve zeytinyağını çırpıp yeşilliklerle karıştırın.",
                "Dilimlenmiş tavuk ve krutonları üzerine ekleyerek soğuk servis yapın."
            )
        ),

        // ==================== ÖĞLE & AKŞAM — KIRMIZI ET / KÖFTE ====================
        Recipe(
            id = "ana_firin_izmir_kofte_patates",
            title = "Fırında Domates Salçalı İzmir Köfte & Patates",
            subtitle = "Biberli, salçalı suyuyla ekmek bandıran klasik aile fırın yemeği",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 35,
            calories = 690,
            proteinGrams = 38,
            carbsGrams = 58,
            fatGrams = 33,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.PATATES, CarbBase.EKMEK),
            containsTags = listOf(ExclusionTag.KIRMIZI_ET, ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Gluten", "Soğan", "Sarımsak"),
            cuisineVibes = listOf(CuisineVibe.ANADOLU_KLASIK, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = listOf(KitchenEquipment.FIRIN),
            dishVisualStyle = DishVisualStyle.GRILL_AIRFRYER,
            primaryColorHex = 0xFFC0392B,
            accentColorHex = 0xFFF39C12,
            estimatedCostPerPersonTl = 122.0,
            ingredients = listOf(
                ing("Orta Yağlı Dana Kıyma", 160.0, "g", "160 g", ShoppingCategory.ET_PROTEIN, 86.0),
                ing("Patates", 180.0, "g", "1 büyük boy elma dilim", ShoppingCategory.SEBZE_MEYVE, 10.0),
                ing("Domates Salçası", 25.0, "g", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 5.0, pantry = true),
                ing("Yeşil Biber & Domates", 100.0, "g", "1 biber + 1 domates", ShoppingCategory.SEBZE_MEYVE, 10.0),
                ing("Galeta Unu", 15.0, "g", "1 yemek kaşığı", ShoppingCategory.EKMEK_UNLU, 4.0),
                ing("Soğan, Kimyon, Tuz & Toz Biber", 25.0, "g", "1/2 soğan, 1 çay kaşığı tuz, 1 çay kaşığı kimyon", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true),
                ing("Zeytinyağı", 10.0, "ml", "1 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Kıymayı rendelenmiş soğan, galeta unu, kimyon, tuz ve karabiberle 5 dakika yoğurup parmak köfteler şekillendirin.",
                "Fırın kabına elma dilim patatesleri ve köfteleri sırayla dizin, üzerine biber ve domates dilimleri koyun.",
                "1.5 yemek kaşığı domates salçasını 1 çay bardağı sıcak suda çözdürüp tuz ve toz biber ekleyerek tepsiye gezdirin.",
                "Önceden ısıtılmış 195°C fırında 30 dakika üzeri kızarana kadar pişirin."
            )
        ),
        Recipe(
            id = "ana_duduklu_etli_nohut_pilav",
            title = "Düdüklüde Kemikli Dana Etli Nohut & Tereyağlı Pirinç Pilavı",
            subtitle = "30 dakikada lokum gibi pişen bol proteinli Anadolu sofrası",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 32,
            calories = 710,
            proteinGrams = 43,
            carbsGrams = 72,
            fatGrams = 24,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.PIRINC),
            containsTags = listOf(ExclusionTag.KIRMIZI_ET, ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Soğan", "Süt / Yoğurt"),
            cuisineVibes = listOf(CuisineVibe.ANADOLU_KLASIK, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = listOf(KitchenEquipment.OCAK, KitchenEquipment.DUDUKLU),
            dishVisualStyle = DishVisualStyle.SOUP_STEW,
            primaryColorHex = 0xFFD35400,
            accentColorHex = 0xFFF5E6CA,
            estimatedCostPerPersonTl = 114.0,
            ingredients = listOf(
                ing("Kuşbaşı Dana Eti", 120.0, "g", "120 g", ShoppingCategory.ET_PROTEIN, 72.0),
                ing("Nohut (Önceden Islatılmış)", 70.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 10.0),
                ing("Baldo Pirinç", 75.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 11.0),
                ing("Domates Salçası", 20.0, "g", "1 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true),
                ing("Kuru Soğan", 50.0, "g", "1/2 orta boy", ShoppingCategory.SEBZE_MEYVE, 3.0),
                ing("Tereyağı", 15.0, "g", "1 yemek kaşığı", ShoppingCategory.SUT_URUNLERI, 10.0),
                ing("Tuz & Toz Kırmızı Biber", 4.0, "g", "1 çay kaşığı tuz, 1 çay kaşığı toz biber", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true)
            ),
            steps = listOf(
                "Düdüklü tencerede soğan ve kuşbaşı eti 4 dakika kavurun, 1 yemek kaşığı domates salçası ve toz biberi ekleyin.",
                "Nohutları ve üzerini 2 parmak geçecek sıcak suyu ekleyip kapağını kapatın, düdük öttükten sonra 20 dakika pişirin.",
                "Ayrı tavada tereyağında pirinci kavurup sıcak su ve tuzla 12 dakika demlendirerek pilavı hazırlayın."
            )
        ),
        Recipe(
            id = "ana_latin_chimichurri_biftek_kase",
            title = "Latin Usulü Chimichurri Soslu Izgara Et & Bulgur Kasesi",
            subtitle = "Taze maydanoz, sarımsak, limon ve köz biberli aromatik Latin tabağı",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 25,
            calories = 640,
            proteinGrams = 45,
            carbsGrams = 54,
            fatGrams = 25,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.BULGUR_KINOA, CarbBase.PIRINC),
            containsTags = listOf(ExclusionTag.KIRMIZI_ET),
            allergenKeywords = listOf("Sarımsak", "Acı Biber"),
            cuisineVibes = listOf(CuisineVibe.LATIN, CuisineVibe.ACILI, CuisineVibe.FIT_HAFIF),
            requiredEquipment = listOf(KitchenEquipment.IZGARA, KitchenEquipment.RONDO),
            dishVisualStyle = DishVisualStyle.BOWL_PROTEIN,
            primaryColorHex = 0xFF2E7D5B,
            accentColorHex = 0xFFC0392B,
            estimatedCostPerPersonTl = 128.0,
            ingredients = listOf(
                ing("Dana Antrikot veya Bonfile", 160.0, "g", "160 g ince dilim", ShoppingCategory.ET_PROTEIN, 98.0),
                ing("Kinoa veya İri Bulgur", 70.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 10.0),
                ing("Taze Maydanoz & Kişniş", 30.0, "g", "1/2 demet", ShoppingCategory.SEBZE_MEYVE, 7.0),
                ing("Sarımsak, Limon & Pul Biber", 10.0, "g", "1 diş sarımsak, 1/2 limon, 1/2 çay kaşığı pul biber", ShoppingCategory.BAHARAT_SOS, 5.0, pantry = true),
                ing("Zeytinyağı", 15.0, "ml", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 8.0, pantry = true)
            ),
            steps = listOf(
                "Maydanoz, sarımsak, limon suyu, pul biber, tuz ve zeytinyağını rondodan geçirerek chimichurri sosu hazırlayın.",
                "Izgara tavada eti her yüzü 3-4 dakika olacak şekilde mühürleyip dinlendirin.",
                "Haşlanmış bulgur/kinoa üzerine dilimlenmiş eti koyup chimichurri sosu gezdirin."
            )
        ),
        Recipe(
            id = "ana_acili_tantuni_durum",
            title = "Acılı Mersin Usulü Ev Tantuni & Sumaklı Soğan Dürümü",
            subtitle = "Pamuk yağlı tavada toz kırmızı biberle sotelenmiş sokak lezzeti",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 18,
            calories = 610,
            proteinGrams = 40,
            carbsGrams = 56,
            fatGrams = 23,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.EKMEK),
            containsTags = listOf(ExclusionTag.KIRMIZI_ET, ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Gluten", "Soğan", "Acı Biber"),
            cuisineVibes = listOf(CuisineVibe.ACILI, CuisineVibe.SOKAK_LEZZETLERI, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.WRAP_TACOS,
            primaryColorHex = 0xFFD35400,
            accentColorHex = 0xFF8E24AA,
            estimatedCostPerPersonTl = 112.0,
            ingredients = listOf(
                ing("İnce Doğranmış Dana Biftek", 150.0, "g", "150 g minik kuşbaşı", ShoppingCategory.ET_PROTEIN, 88.0),
                ing("İnce Lavaş Ekmeği", 80.0, "g", "2 adet", ShoppingCategory.EKMEK_UNLU, 10.0),
                ing("Domates & Kuru Soğan", 120.0, "g", "1 domates + 1/2 soğan", ShoppingCategory.SEBZE_MEYVE, 8.0),
                ing("Toz Kırmızı Biber, Pul Biber & Sumak", 6.0, "g", "1.5 çay kaşığı toz biber, 1/2 çay kaşığı pul biber, 1 çay kaşığı sumak", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true),
                ing("Ayçiçek Yağı", 12.0, "ml", "1 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Tavada etleri suyunu çekene kadar pişirin, ardından yağ, bol toz kırmızı biber, pul biber ve tuz ekleyin.",
                "Azar azar sıcak su serperek etin yumuşak ve soslu kalmasını sağlayın.",
                "Sumaklı piyazlık soğan ve küp domatesi lavaşa ekleyip etlerle dürüm yapın."
            )
        ),

        // ==================== ÖĞLE & AKŞAM — BALIK / PESKETARYEN ====================
        Recipe(
            id = "ana_firin_somon_sebze_patates",
            title = "Fırında Limonlu Somon & Fırınlanmış Bebek Patates",
            subtitle = "Omega-3 zengini, zeytinyağlı dereotlu hafif Akdeniz akşamı",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 25,
            calories = 620,
            proteinGrams = 42,
            carbsGrams = 44,
            fatGrams = 29,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.PESKETARYEN, DietPreference.AKDENIZ, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.PATATES, CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.DENIZ_URUNLERI),
            allergenKeywords = listOf("Balık / Deniz Ürünü", "Sarımsak"),
            cuisineVibes = listOf(CuisineVibe.AKDENIZ_ZEYTINYAGLI, CuisineVibe.FIT_HAFIF, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = listOf(KitchenEquipment.FIRIN),
            dishVisualStyle = DishVisualStyle.GRILL_AIRFRYER,
            primaryColorHex = 0xFFE67E22,
            accentColorHex = 0xFF27AE60,
            estimatedCostPerPersonTl = 148.0,
            ingredients = listOf(
                ing("Somon Fileto", 170.0, "g", "170 g dilim", ShoppingCategory.ET_PROTEIN, 125.0),
                ing("Bebek Patates", 160.0, "g", "4-5 adet ikiye bölünmüş", ShoppingCategory.SEBZE_MEYVE, 10.0),
                ing("Limon & Dereotu", 30.0, "g", "1/2 limon + birkaç dal dereotu", ShoppingCategory.SEBZE_MEYVE, 6.0),
                ing("Zeytinyağı, Tuz & Sarımsak", 12.0, "ml", "1 yemek kaşığı yağ, 1/2 çay kaşığı tuz", ShoppingCategory.BAHARAT_SOS, 7.0, pantry = true)
            ),
            steps = listOf(
                "Bebek patatesleri zeytinyağı ve tuzla ovup 200°C fırında 12 dakika ön pişirme yapın.",
                "Somon filetoyu sarımsak, limon dilimleri ve dereotuyla tepsiye ekleyip 13 dakika daha fırınlayın."
            )
        ),
        Recipe(
            id = "ana_ton_balikli_meksika_salatasi",
            title = "Meksika Mısırlı & Avokadolu Soğuk Ton Balığı Kasesi",
            subtitle = "Pişirme gerektirmeyen, limonlu ve yüksek proteinli soğuk öğle tabağı",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 10,
            calories = 510,
            proteinGrams = 39,
            carbsGrams = 42,
            fatGrams = 20,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.PESKETARYEN, DietPreference.AKDENIZ, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.BULGUR_KINOA, CarbBase.EKMEK, CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.DENIZ_URUNLERI),
            allergenKeywords = listOf("Balık / Deniz Ürünü", "Soğan"),
            cuisineVibes = listOf(CuisineVibe.MEKSIKA, CuisineVibe.LATIN, CuisineVibe.HIZLI_PRATIK, CuisineVibe.FIT_HAFIF),
            requiredEquipment = emptyList(),
            dishVisualStyle = DishVisualStyle.SALAD_FRESH,
            primaryColorHex = 0xFF16A085,
            accentColorHex = 0xFFF39C12,
            estimatedCostPerPersonTl = 86.0,
            ingredients = listOf(
                ing("Zeytinyağlı Ton Balığı Konservesi", 160.0, "g", "1 büyük kutu süzülmüş", ShoppingCategory.ET_PROTEIN, 56.0),
                ing("Haşlanmış Mısır & Siyah Fasulye", 100.0, "g", "4 yemek kaşığı", ShoppingCategory.BAKLIYAT_MAKARNA, 14.0),
                ing("Kırmızı Soğan & Roka", 70.0, "g", "1 avuç roka + 1/4 soğan", ShoppingCategory.SEBZE_MEYVE, 8.0),
                ing("Tam Buğday Kraker / Ekmek", 40.0, "g", "1-2 dilim", ShoppingCategory.EKMEK_UNLU, 5.0),
                ing("Limon Suyu & Kimyon", 10.0, "ml", "1 yemek kaşığı limon, 1/2 çay kaşığı kimyon", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Süzülmüş ton balığını mısır, siyah fasulye, doğranmış kırmızı soğan ve roka ile kasede buluşturun.",
                "Limon suyu, kimyon ve tuzla tatlandırıp tam buğday ekmekle soğuk servis edin."
            )
        ),
        Recipe(
            id = "ana_ton_makarna_akdeniz",
            title = "Kapari & Domates Soslu Ton Balıklı Makarna",
            subtitle = "15 dakikada hazırlanan, öğrenci ve çalışan dostu sıcak deniz tabağı",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 16,
            calories = 610,
            proteinGrams = 38,
            carbsGrams = 74,
            fatGrams = 16,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.PESKETARYEN, DietPreference.AKDENIZ),
            carbBases = listOf(CarbBase.MAKARNA),
            containsTags = listOf(ExclusionTag.DENIZ_URUNLERI, ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Balık / Deniz Ürünü", "Gluten", "Sarımsak"),
            cuisineVibes = listOf(CuisineVibe.AKDENIZ_ZEYTINYAGLI, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.PASTA_SAUCE,
            primaryColorHex = 0xFFE74C3C,
            accentColorHex = 0xFF2E7D5B,
            estimatedCostPerPersonTl = 78.0,
            ingredients = listOf(
                ing("Spagetti veya Fusilli Makarna", 90.0, "g", "1 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 10.0),
                ing("Ton Balığı", 140.0, "g", "1 kutu", ShoppingCategory.ET_PROTEIN, 52.0),
                ing("Domates Salçası", 15.0, "g", "1 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true),
                ing("Çeri Domates & Zeytin", 80.0, "g", "5 çeri domates + 5 zeytin", ShoppingCategory.SEBZE_MEYVE, 9.0),
                ing("Sarımsak, Tuz & Pul Biber", 4.0, "g", "1 diş sarımsak, 1/2 çay kaşığı pul biber", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Makarnayı tuzlu suda haşlayın.",
                "Tavada sarımsak ve domates salçasını 1 dakika kavurup çeri domatesleri ekleyin.",
                "Ton balığı, zeytin ve haşlanmış makarnayı ekleyip karıştırarak sıcak servis edin."
            )
        ),

        // ==================== ÖĞLE & AKŞAM — VEJETARYEN & VEGAN ====================
        Recipe(
            id = "ana_vegan_asya_tofu_noodle",
            title = "Asya Usulü Fıstıklı & Sebzeli Çıtır Tofu Noodle",
            subtitle = "Soya sosu, susam yağı ve renkli sebzelerle bitkisel protein şöleni",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 20,
            calories = 590,
            proteinGrams = 29,
            carbsGrams = 68,
            fatGrams = 21,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.VEGAN, DietPreference.PESKETARYEN),
            carbBases = listOf(CarbBase.MAKARNA),
            containsTags = listOf(ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Gluten", "Yer Fıstığı", "Susam", "Sarımsak"),
            cuisineVibes = listOf(CuisineVibe.ASYA, CuisineVibe.HIZLI_PRATIK, CuisineVibe.ACILI),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.STIR_FRY_WOK,
            primaryColorHex = 0xFFE67E22,
            accentColorHex = 0xFF27AE60,
            estimatedCostPerPersonTl = 76.0,
            ingredients = listOf(
                ing("Sert Tofu", 150.0, "g", "150 g küp kesilmiş", ShoppingCategory.ET_PROTEIN, 34.0),
                ing("Udon veya Yassı Noodle", 85.0, "g", "1 porsiyon", ShoppingCategory.BAKLIYAT_MAKARNA, 16.0),
                ing("Havuç & Kapya Biber", 100.0, "g", "1 havuç + 1/2 kapya jülyen", ShoppingCategory.SEBZE_MEYVE, 10.0),
                ing("Soya Sosu", 20.0, "ml", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 8.0),
                ing("Yer Fıstığı (Kırılmış)", 15.0, "g", "1 yemek kaşığı", ShoppingCategory.TATLILAR_ATISTIRMALIK, 6.0),
                ing("Sarımsak & Pul Biber", 4.0, "g", "1 diş sarımsak, 1/2 çay kaşığı pul biber", ShoppingCategory.BAHARAT_SOS, 2.0, pantry = true)
            ),
            steps = listOf(
                "Tofu küplerini tavada her yüzü altın rengi alana kadar 6 dakika kızartıp kenara alın.",
                "Aynı tavada jülyen havuç ve kapya biberi 3 dakika soteleyin.",
                "Haşlanmış noodle'ı, soya sosunu, sarımsağı ve tofuları tavada harmanlayın.",
                "Üzerine kırılmış yer fıstığı serperek sıcak servis yapın."
            )
        ),
        Recipe(
            id = "ana_vegan_mercimek_bolonez_makarna",
            title = "Kırmızı Mercimek Bolonez Soslu Tam Buğday Spagetti",
            subtitle = "Salçalı, sebzeli ve yüksek lifli bitkisel protein makarnası",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 25,
            calories = 590,
            proteinGrams = 27,
            carbsGrams = 86,
            fatGrams = 13,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.VEGAN, DietPreference.AKDENIZ, DietPreference.PESKETARYEN),
            carbBases = listOf(CarbBase.MAKARNA),
            containsTags = listOf(ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Gluten", "Soğan", "Sarımsak"),
            cuisineVibes = listOf(CuisineVibe.AILEYE_UYGUN, CuisineVibe.AKDENIZ_ZEYTINYAGLI, CuisineVibe.ANADOLU_KLASIK),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.PASTA_SAUCE,
            primaryColorHex = 0xFFC0392B,
            accentColorHex = 0xFF2E7D5B,
            estimatedCostPerPersonTl = 48.0,
            ingredients = listOf(
                ing("Tam Buğday Spagetti", 90.0, "g", "1 porsiyon", ShoppingCategory.BAKLIYAT_MAKARNA, 14.0),
                ing("Kırmızı veya Yeşil Mercimek", 65.0, "g", "4 yemek kaşığı", ShoppingCategory.BAKLIYAT_MAKARNA, 8.0),
                ing("Domates Salçası", 25.0, "g", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 5.0, pantry = true),
                ing("Kuru Soğan & Havuç", 100.0, "g", "1/2 soğan + 1/2 havuç rendesi", ShoppingCategory.SEBZE_MEYVE, 8.0),
                ing("Zeytinyağı", 12.0, "ml", "1 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 6.0, pantry = true),
                ing("Kekik, Tuz & Toz Kırmızı Biber", 5.0, "g", "1 çay kaşığı kekik, 1 çay kaşığı tuz, 1 çay kaşığı toz biber", ShoppingCategory.BAHARAT_SOS, 7.0, pantry = true)
            ),
            steps = listOf(
                "Soğan ve rendelenmiş havucu zeytinyağında 4 dakika kavurun.",
                "1.5 yemek kaşığı domates salçası, toz kırmızı biber ve yıkanmış mercimeği ekleyip 1.5 su bardağı sıcak suyla 14 dakika pişirin.",
                "Bu sırada tam buğday spagettiyi haşlayın, yoğunlaşan mercimek bolonez sosla harmanlayıp sıcak servis edin."
            )
        ),
        Recipe(
            id = "ana_vegan_meksika_burrito_kasesi",
            title = "Meksika Usulü Siyah Fasulyeli & Avokadolu Pirinç Kasesi",
            subtitle = "Acılı salsa, mısır ve limonlu pirinçle tam doyurucu vegan kase",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 18,
            calories = 570,
            proteinGrams = 24,
            carbsGrams = 78,
            fatGrams = 18,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.VEGAN, DietPreference.PESKETARYEN),
            carbBases = listOf(CarbBase.PIRINC),
            containsTags = emptyList(),
            allergenKeywords = listOf("Acı Biber", "Soğan"),
            cuisineVibes = listOf(CuisineVibe.MEKSIKA, CuisineVibe.LATIN, CuisineVibe.ACILI, CuisineVibe.FIT_HAFIF),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.BOWL_PROTEIN,
            primaryColorHex = 0xFF2E7D5B,
            accentColorHex = 0xFFE74C3C,
            estimatedCostPerPersonTl = 64.0,
            ingredients = listOf(
                ing("Haşlanmış Siyah Fasulye / Barbunya", 120.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 14.0),
                ing("Basmati Pirinç", 75.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 12.0),
                ing("Mısır & Domates", 100.0, "g", "3 yemek kaşığı mısır + 1 domates", ShoppingCategory.SEBZE_MEYVE, 12.0),
                ing("Avokado", 60.0, "g", "1/2 adet dilimli", ShoppingCategory.SEBZE_MEYVE, 20.0),
                ing("Kimyon, Pul Biber & Limon", 6.0, "g", "1 çay kaşığı kimyon, 1/2 çay kaşığı pul biber", ShoppingCategory.BAHARAT_SOS, 6.0, pantry = true)
            ),
            steps = listOf(
                "Basmati pirinci haşlayıp soğumaya bırakın, içine limon suyu katın.",
                "Kaseye pirinç, siyah fasulye, mısır, küp domates ve avokado dilimlerini yerleştirin.",
                "Kimyon, pul biber ve zeytinyağı gezdirip ılık veya soğuk tüketin."
            )
        ),
        Recipe(
            id = "ana_vejetaryen_airfryer_halloumi_patates",
            title = "Airfryer'da Izgara Hellim & Kekikli Bebek Patates",
            subtitle = "Çıtır hellim peyniri, renkli biber ve rokalı pratik vejetaryen akşamı",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 18,
            calories = 600,
            proteinGrams = 31,
            carbsGrams = 48,
            fatGrams = 31,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.AKDENIZ, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.PATATES, CarbBase.EKMEK),
            containsTags = listOf(ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Süt / Yoğurt"),
            cuisineVibes = listOf(CuisineVibe.AKDENIZ_ZEYTINYAGLI, CuisineVibe.HIZLI_PRATIK, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = listOf(KitchenEquipment.AIRFRYER),
            dishVisualStyle = DishVisualStyle.GRILL_AIRFRYER,
            primaryColorHex = 0xFFD97706,
            accentColorHex = 0xFF2E7D5B,
            estimatedCostPerPersonTl = 76.0,
            ingredients = listOf(
                ing("Hellim Peyniri", 120.0, "g", "4 kalın dilim", ShoppingCategory.SUT_URUNLERI, 46.0),
                ing("Bebek Patates", 180.0, "g", "5 adet doğranmış", ShoppingCategory.SEBZE_MEYVE, 11.0),
                ing("Kapya Biber & Roka", 90.0, "g", "1/2 kapya + 1 avuç roka", ShoppingCategory.SEBZE_MEYVE, 11.0),
                ing("Zeytinyağı, Kekik & Toz Biber", 12.0, "ml", "1 yemek kaşığı yağ, 1 çay kaşığı kekik", ShoppingCategory.BAHARAT_SOS, 8.0, pantry = true)
            ),
            steps = listOf(
                "Patatesleri zeytinyağı, kekik ve toz biberle harmanlayıp Airfryer'da 195°C'de 12 dakika pişirin.",
                "Dilimlenmiş hellimleri ve kapya biberleri ekleyip 6 dakika daha kızartın.",
                "Taze roka üzerine alıp sıcak servis edin."
            )
        ),
        Recipe(
            id = "ana_anadolu_yogurtlu_bulgur_koftesi",
            title = "Sarımsaklı Yoğurt & Salça Soslu Anadolu Fellah Köftesi",
            subtitle = "Maydanozlu bulgur köftesi üzerinde sıcacık domates salçalı sos",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 28,
            calories = 580,
            proteinGrams = 22,
            carbsGrams = 78,
            fatGrams = 19,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.AKDENIZ),
            carbBases = listOf(CarbBase.BULGUR_KINOA),
            containsTags = listOf(ExclusionTag.GLUTEN, ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Gluten", "Süt / Yoğurt", "Sarımsak"),
            cuisineVibes = listOf(CuisineVibe.ANADOLU_KLASIK, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.BOWL_PROTEIN,
            primaryColorHex = 0xFFD9381E,
            accentColorHex = 0xFFFFF8E7,
            estimatedCostPerPersonTl = 49.0,
            ingredients = listOf(
                ing("İnce Köftelik Bulgur", 90.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 8.0),
                ing("İrmik & Tam Buğday Un", 30.0, "g", "2 yemek kaşığı", ShoppingCategory.EKMEK_UNLU, 4.0),
                ing("Süzme Yoğurt", 140.0, "g", "4 yemek kaşığı", ShoppingCategory.SUT_URUNLERI, 16.0),
                ing("Domates Salçası", 25.0, "g", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 5.0, pantry = true),
                ing("Maydanoz & Sarımsak", 25.0, "g", "1/4 demet maydanoz + 2 diş sarımsak", ShoppingCategory.SEBZE_MEYVE, 6.0),
                ing("Zeytinyağı, Kimyon, Tuz & Nane", 15.0, "ml", "1 yemek kaşığı yağ, 1 çay kaşığı kimyon, 1 çay kaşığı tuz", ShoppingCategory.BAHARAT_SOS, 10.0, pantry = true)
            ),
            steps = listOf(
                "Köftelik bulguru sıcak suyla 10 dakika şişirip irmik, un, kimyon ve tuzla yoğurun, küçük misketler yapın.",
                "Kaynayan tuzlu suda köfteleri 8 dakika haşlayıp süzün.",
                "Tavada zeytinyağı, sarımsak ve 1.5 yemek kaşığı domates salçasını 2 dakika kavurup sosu hazırlayın.",
                "Köfteleri tabağa alıp üzerine sarımsaklı yoğurt, ardından sıcak salçalı sos ve maydanoz gezdirin."
            )
        ),
        Recipe(
            id = "ana_vegan_karnabahar_nohut_firin",
            title = "Fırında Zerdeçallı Nohut & Köz Karnabahar Tahinli Kase",
            subtitle = "Glütensiz, süt ürünsüz ve yüksek lifli sıcak fırın kasesi",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 28,
            calories = 540,
            proteinGrams = 24,
            carbsGrams = 56,
            fatGrams = 23,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.VEGAN, DietPreference.AKDENIZ, DietPreference.PESKETARYEN),
            carbBases = listOf(CarbBase.KARBONHIDRATSIZ, CarbBase.BULGUR_KINOA),
            containsTags = emptyList(),
            allergenKeywords = listOf("Susam", "Sarımsak"),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.AKDENIZ_ZEYTINYAGLI),
            requiredEquipment = listOf(KitchenEquipment.FIRIN),
            dishVisualStyle = DishVisualStyle.BOWL_PROTEIN,
            primaryColorHex = 0xFFE6A100,
            accentColorHex = 0xFF2E7D5B,
            estimatedCostPerPersonTl = 52.0,
            ingredients = listOf(
                ing("Karnabahar", 200.0, "g", "1 küçük kase çiçek", ShoppingCategory.SEBZE_MEYVE, 16.0),
                ing("Haşlanmış Nohut", 130.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 13.0),
                ing("Tahin & Limon Sos", 25.0, "g", "1.5 yemek kaşığı tahin + 1/2 limon", ShoppingCategory.BAHARAT_SOS, 14.0),
                ing("Zerdeçal, Toz Biber & Zeytinyağı", 15.0, "ml", "1 yemek kaşığı yağ, 1 çay kaşığı toz biber", ShoppingCategory.BAHARAT_SOS, 9.0, pantry = true)
            ),
            steps = listOf(
                "Karnabahar ve nohutları zeytinyağı, zerdeçal, toz biber ve tuzla harmanlayıp 200°C fırında 22 dakika közleyin.",
                "Tahini limon suyu ve 2 yemek kaşığı ılık suyla çırparak krema kıvamına getirin.",
                "Köz sebzelerin üzerine tahin sosu gezdirip sıcak servis edin."
            )
        ),
        Recipe(
            id = "ana_dusuk_karb_tavuk_guvec",
            title = "Mikrodalga / Ocak Pratik Kabaklı Tavuk Sote & Yoğurt",
            subtitle = "Karbonhidratı düşük, protein oranı yüksek 15 dakikalık fit akşam",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 15,
            calories = 460,
            proteinGrams = 47,
            carbsGrams = 18,
            fatGrams = 21,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN, DietPreference.DUSUK_KARBONHIDRAT, DietPreference.AKDENIZ),
            carbBases = listOf(CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.KUMES, ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Süt / Yoğurt", "Sarımsak", "Mantar"),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.STIR_FRY_WOK,
            primaryColorHex = 0xFF2E7D5B,
            accentColorHex = 0xFFF26419,
            estimatedCostPerPersonTl = 84.0,
            ingredients = listOf(
                ing("Tavuk Göğsü", 200.0, "g", "200 g şerit doğranmış", ShoppingCategory.ET_PROTEIN, 54.0),
                ing("Yeşil Kabak & Mantar", 180.0, "g", "1 kabak + 4 mantar", ShoppingCategory.SEBZE_MEYVE, 16.0),
                ing("Süzme Yoğurt", 80.0, "g", "3 yemek kaşığı", ShoppingCategory.SUT_URUNLERI, 9.0),
                ing("Zeytinyağı, Kekik & Sarımsak", 10.0, "ml", "1 yemek kaşığı yağ, 1 çay kaşığı kekik", ShoppingCategory.BAHARAT_SOS, 5.0, pantry = true)
            ),
            steps = listOf(
                "Tavukları zeytinyağında yüksek ateşte 5 dakika soteleyin.",
                "Dilimlenmiş kabak, mantar, sarımsak, kekik ve tuzu ekleyip 6 dakika daha pişirin.",
                "Yanında süzme yoğurtla sıcak servis yapın."
            )
        ),
        Recipe(
            id = "ana_ekmek_arasi_tost_tavuk_pesto",
            title = "Tost Makinesinde Fesleğenli Tavuk & Mozzarella Panini",
            subtitle = "Çıtır ekmek içinde eriyen peynirli, dakikalar içinde hazır sıcak öğle",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 14,
            calories = 590,
            proteinGrams = 41,
            carbsGrams = 50,
            fatGrams = 24,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.EKMEK),
            containsTags = listOf(ExclusionTag.KUMES, ExclusionTag.GLUTEN, ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Gluten", "Süt / Yoğurt"),
            cuisineVibes = listOf(CuisineVibe.SOKAK_LEZZETLERI, CuisineVibe.HIZLI_PRATIK, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = listOf(KitchenEquipment.TOST_MAKINESI),
            dishVisualStyle = DishVisualStyle.WRAP_TACOS,
            primaryColorHex = 0xFFE67E22,
            accentColorHex = 0xFF2E7D5B,
            estimatedCostPerPersonTl = 86.0,
            ingredients = listOf(
                ing("Panini veya Ciabatta Ekmeği", 90.0, "g", "1 adet yarım", ShoppingCategory.EKMEK_UNLU, 14.0),
                ing("Izgara Tavuk Dilimleri", 150.0, "g", "150 g ince fileto", ShoppingCategory.ET_PROTEIN, 42.0),
                ing("Taze Kaşar veya Mozzarella", 45.0, "g", "3 dilim", ShoppingCategory.SUT_URUNLERI, 18.0),
                ing("Domates & Pesto/Fesleğen Sos", 60.0, "g", "3 dilim domates + 1 tatlı kaşığı fesleğen sos", ShoppingCategory.SEBZE_MEYVE, 12.0)
            ),
            steps = listOf(
                "Tavuk filetoları tost makinesinin ızgarasında 6 dakika pişirin.",
                "Ekmeğin içine peynir, sıcak tavuk, domates ve fesleğen sosu ekleyip tost makinesinde 4 dakika bastırın."
            )
        ),
        Recipe(
            id = "ana_mikrodalga_pratik_patates_kumpir",
            title = "Mikrodalgada 10 Dk Fit Peynirli & Mısırlı Kumpir",
            subtitle = "Sadece mikrodalga ve çatalla hazırlanan doyurucu sıcak kase",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 12,
            calories = 560,
            proteinGrams = 24,
            carbsGrams = 68,
            fatGrams = 21,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN),
            carbBases = listOf(CarbBase.PATATES),
            containsTags = listOf(ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Süt / Yoğurt"),
            cuisineVibes = listOf(CuisineVibe.HIZLI_PRATIK, CuisineVibe.SOKAK_LEZZETLERI, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = listOf(KitchenEquipment.MIKRODALGA),
            dishVisualStyle = DishVisualStyle.BOWL_PROTEIN,
            primaryColorHex = 0xFFF29F05,
            accentColorHex = 0xFFD9381E,
            estimatedCostPerPersonTl = 52.0,
            ingredients = listOf(
                ing("Büyük Boy Kumpir Patates", 280.0, "g", "1 adet büyük", ShoppingCategory.SEBZE_MEYVE, 14.0),
                ing("Kaşar Peyniri", 50.0, "g", "3 yemek kaşığı rendelenmiş", ShoppingCategory.SUT_URUNLERI, 20.0),
                ing("Haşlanmış Mısır & Siyah Zeytin", 60.0, "g", "2 yemek kaşığı mısır + 6 zeytin", ShoppingCategory.SEBZE_MEYVE, 10.0),
                ing("Tereyağı & Tuz", 10.0, "g", "1 tatlı kaşığı tereyağı, 1/2 çay kaşığı tuz", ShoppingCategory.SUT_URUNLERI, 8.0)
            ),
            steps = listOf(
                "Patatesi yıkayıp birkaç yerinden çatalla delin, mikrodalgada yüksek ayarda 8-9 dakika yumuşayana kadar pişirin.",
                "Ortadan ikiye yarıp içine tereyağı, tuz ve kaşar peynirini ezerek karıştırın.",
                "Üzerine mısır ve dilim zeytin ekleyip sıcak servis edin."
            )
        ),
        Recipe(
            id = "ana_vegan_humus_nohut_salata",
            title = "Rondoda Taze Humus & Köz Biberli Nohut Salata Tabağı",
            subtitle = "Soğuk veya oda sıcaklığında yenebilen proteinli Akdeniz mezesi tabağı",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 12,
            calories = 530,
            proteinGrams = 22,
            carbsGrams = 56,
            fatGrams = 24,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.VEGAN, DietPreference.AKDENIZ, DietPreference.PESKETARYEN),
            carbBases = listOf(CarbBase.EKMEK, CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Susam", "Sarımsak", "Gluten"),
            cuisineVibes = listOf(CuisineVibe.AKDENIZ_ZEYTINYAGLI, CuisineVibe.HIZLI_PRATIK, CuisineVibe.FIT_HAFIF),
            requiredEquipment = listOf(KitchenEquipment.RONDO),
            dishVisualStyle = DishVisualStyle.SALAD_FRESH,
            primaryColorHex = 0xFFE6A100,
            accentColorHex = 0xFF2E7D5B,
            estimatedCostPerPersonTl = 48.0,
            ingredients = listOf(
                ing("Haşlanmış Nohut", 160.0, "g", "1 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 16.0),
                ing("Tahin", 25.0, "g", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 14.0),
                ing("Tam Buğday Lavaş", 60.0, "g", "1 adet", ShoppingCategory.EKMEK_UNLU, 8.0),
                ing("Salatalık, Maydanoz & Limon", 90.0, "g", "1 salatalık + 1/2 limon", ShoppingCategory.SEBZE_MEYVE, 7.0),
                ing("Kimyon, Toz Kırmızı Biber & Sarımsak", 4.0, "g", "1/2 çay kaşığı kimyon, 1/2 çay kaşığı toz biber", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Haşlanmış nohudun dörtte üçünü tahin, limon suyu, sarımsak, kimyon ve 2 yemek kaşığı suyla rondoda pürüzsüz humus yapın.",
                "Tabağa humusu yayıp kalan nohutları, doğranmış salatalık ve maydanozu ekleyin, toz biber serpin.",
                "Tam buğday lavaş dilimleriyle soğuk servis edin."
            )
        ),
        Recipe(
            id = "ana_asya_izgara_somon_yasemin",
            title = "Asya Usulü Susamlı & Ballı Soya Soslu Somon Pirinç Kasesi",
            subtitle = "Döküm tavada çıtır derili, zencefil aromalı şık akşam yemeği",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 22,
            calories = 670,
            proteinGrams = 43,
            carbsGrams = 56,
            fatGrams = 29,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.PESKETARYEN, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.PIRINC),
            containsTags = listOf(ExclusionTag.DENIZ_URUNLERI, ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Balık / Deniz Ürünü", "Susam", "Gluten", "Sarımsak"),
            cuisineVibes = listOf(CuisineVibe.ASYA, CuisineVibe.FIT_HAFIF),
            requiredEquipment = listOf(KitchenEquipment.OCAK, KitchenEquipment.IZGARA),
            dishVisualStyle = DishVisualStyle.BOWL_PROTEIN,
            primaryColorHex = 0xFFF26419,
            accentColorHex = 0xFF2E7D5B,
            estimatedCostPerPersonTl = 149.0,
            ingredients = listOf(
                ing("Somon Fileto", 170.0, "g", "170 g", ShoppingCategory.ET_PROTEIN, 125.0),
                ing("Yasemin Pirinç", 70.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 11.0),
                ing("Salatalık & Yeşil Soğan", 80.0, "g", "1/2 salatalık + 2 dal soğan", ShoppingCategory.SEBZE_MEYVE, 7.0),
                ing("Soya Sosu, Bal & Susam", 20.0, "g", "1 yemek kaşığı soya, 1 tatlı kaşığı bal, 1 tatlı kaşığı susam", ShoppingCategory.BAHARAT_SOS, 6.0)
            ),
            steps = listOf(
                "Pirinci haşlayıp kaseye alın.",
                "Somonu ızgara tavada 4 dakika pişirip son dakika soya ve bal sosunu üzerine gezdirin.",
                "Pirinç üzerine somon, salatalık, yeşil soğan ve susam ekleyip servis edin."
            )
        ),
        Recipe(
            id = "ana_acili_patlican_kofte_guvec",
            title = "Acılı Antep Usulü Salçalı Köfte & Köz Sebze Sote",
            subtitle = "İsot, domates salçası ve sumaklı sıcacık tencere lezzeti",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 28,
            calories = 580,
            proteinGrams = 38,
            carbsGrams = 34,
            fatGrams = 31,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN, DietPreference.DUSUK_KARBONHIDRAT),
            carbBases = listOf(CarbBase.KARBONHIDRATSIZ, CarbBase.EKMEK),
            containsTags = listOf(ExclusionTag.KIRMIZI_ET),
            allergenKeywords = listOf("Patlıcan", "Acı Biber", "Soğan", "Sarımsak"),
            cuisineVibes = listOf(CuisineVibe.ACILI, CuisineVibe.ANADOLU_KLASIK),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.SOUP_STEW,
            primaryColorHex = 0xFFB02E0C,
            accentColorHex = 0xFFE6A100,
            estimatedCostPerPersonTl = 116.0,
            ingredients = listOf(
                ing("Dana Kıyma", 160.0, "g", "160 g", ShoppingCategory.ET_PROTEIN, 86.0),
                ing("Patlıcan & Kapya Biber", 180.0, "g", "1 patlıcan + 1 kapya", ShoppingCategory.SEBZE_MEYVE, 16.0),
                ing("Domates Salçası", 20.0, "g", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true),
                ing("İsot, Pul Biber, Tuz & Sarımsak", 6.0, "g", "1 çay kaşığı isot, 1 çay kaşığı tuz, 1 diş sarımsak", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true),
                ing("Zeytinyağı", 15.0, "ml", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 6.0, pantry = true)
            ),
            steps = listOf(
                "Kıymayı tuz, karabiber ve isotla yoğurup fındık büyüklüğünde köfteler hazırlayın.",
                "Tencerede zeytinyağı ile köfteleri ve küp doğranmış patlıcan-biberi kavurun.",
                "1.5 yemek kaşığı domates salçası ve yarım su bardağı sıcak su ekleyip kısık ateşte 15 dakika pişirin."
            )
        )
    )

    val allRecipes: List<Recipe> = coreRecipes + ExtraRecipes.recipes

    fun byId(id: String): Recipe? = allRecipes.firstOrNull { it.id == id }
}
