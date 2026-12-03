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

internal object ExtraRecipes {

    private fun ing(
        name: String,
        amountPerPerson: Double,
        unit: String,
        measure: String,
        category: ShoppingCategory,
        priceTl: Double,
        pantry: Boolean = false
    ) = IngredientItem(name, amountPerPerson, unit, measure, category, priceTl, pantry)

    val recipes: List<Recipe> = listOf(
        // Ek Kahvaltılar
        Recipe(
            id = "kah_simit_labne_yumurta",
            title = "Fırınlanmış Susamlı Simit & Labneli Haşlanmış Yumurta",
            subtitle = "Sıcak çıtır simit, taze nane ve zeytinyağlı çörekotlu labne",
            suitableSlots = listOf(MealSlot.KAHVALTI),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 11,
            calories = 490,
            proteinGrams = 22,
            carbsGrams = 54,
            fatGrams = 21,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.AKDENIZ),
            carbBases = listOf(CarbBase.EKMEK),
            containsTags = listOf(ExclusionTag.YUMURTA, ExclusionTag.SUT_URUNU, ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Yumurta", "Süt / Yoğurt", "Gluten", "Susam"),
            cuisineVibes = listOf(CuisineVibe.ANADOLU_KLASIK, CuisineVibe.AILEYE_UYGUN, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.BREAKFAST_PLATE,
            primaryColorHex = 0xFFD97706,
            accentColorHex = 0xFF2E7D5B,
            estimatedCostPerPersonTl = 48.0,
            ingredients = listOf(
                ing("Tam Buğday Simit", 100.0, "g", "1 adet orta boy", ShoppingCategory.EKMEK_UNLU, 15.0),
                ing("Yumurta", 2.0, "adet", "2 adet kayısı kıvam", ShoppingCategory.ET_PROTEIN, 12.0),
                ing("Labne Peyniri", 50.0, "g", "2 yemek kaşığı", ShoppingCategory.SUT_URUNLERI, 14.0),
                ing("Salatalık & Domates", 100.0, "g", "1 küçük domates + 1 salatalık", ShoppingCategory.SEBZE_MEYVE, 7.0)
            ),
            steps = listOf(
                "Yumurtaları kaynar suda 6 dakika haşlayıp soyun.",
                "Simidi ikiye bölüp hafifçe ısıtın, labne sürüp dilimlenmiş yumurta ve yeşilliklerle servis edin."
            )
        ),
        Recipe(
            id = "kah_chia_puding_sutlu",
            title = "Kakaolu Chia Puding & Bitter Damla Çikolata",
            subtitle = "Geceden hazırlanan, tatlı krizini kesen soğuk fit kahvaltı",
            suitableSlots = listOf(MealSlot.KAHVALTI, MealSlot.SABAH_ARA, MealSlot.IKINDI_ARA),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 5,
            calories = 320,
            proteinGrams = 14,
            carbsGrams = 34,
            fatGrams = 14,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.VEGAN, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.KARBONHIDRATSIZ),
            containsTags = emptyList(),
            allergenKeywords = listOf("Süt / Yoğurt"),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = emptyList(),
            dishVisualStyle = DishVisualStyle.DESSERT_SNACK,
            primaryColorHex = 0xFF5D4037,
            accentColorHex = 0xFFF29F05,
            estimatedCostPerPersonTl = 36.0,
            ingredients = listOf(
                ing("Badem veya Yulaf Sütü", 200.0, "ml", "1 su bardağı", ShoppingCategory.SUT_URUNLERI, 16.0),
                ing("Chia Tohumu", 25.0, "g", "2 yemek kaşığı", ShoppingCategory.BAKLIYAT_MAKARNA, 10.0),
                ing("Bitter Çikolata & Kakao", 12.0, "g", "1 tatlı kaşığı kakao + 1 kare bitter", ShoppingCategory.TATLILAR_ATISTIRMALIK, 10.0)
            ),
            steps = listOf(
                "Süt, chia tohumu ve kakaoyu kavanozda çırpıp buzdolabında en az 2 saat bekletin.",
                "Servis ederken üzerine rendelenmiş bitter çikolata ekleyin."
            )
        ),

        // Ek Ara Öğünler (Tatlı & Tuzlu)
        Recipe(
            id = "ara_muzlu_pankek_fit",
            title = "Yulaflı Muzlu Fit Pankek & Tahin Pekmez",
            subtitle = "Rafine şekersiz, kahvaltı veya ikindi ara öğünü için yumuşak tatlı tabak",
            suitableSlots = listOf(MealSlot.IKINDI_ARA, MealSlot.SABAH_ARA, MealSlot.KAHVALTI),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 14,
            calories = 285,
            proteinGrams = 14,
            carbsGrams = 38,
            fatGrams = 9,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN),
            carbBases = listOf(CarbBase.EKMEK),
            containsTags = listOf(ExclusionTag.YUMURTA),
            allergenKeywords = listOf("Yumurta", "Susam"),
            cuisineVibes = listOf(CuisineVibe.AILEYE_UYGUN, CuisineVibe.FIT_HAFIF),
            requiredEquipment = listOf(KitchenEquipment.OCAK, KitchenEquipment.RONDO),
            dishVisualStyle = DishVisualStyle.DESSERT_SNACK,
            primaryColorHex = 0xFFD97706,
            accentColorHex = 0xFF7C4D25,
            estimatedCostPerPersonTl = 31.0,
            ingredients = listOf(
                ing("Olgun Muz", 90.0, "g", "1 küçük boy", ShoppingCategory.SEBZE_MEYVE, 9.0),
                ing("Yumurta", 1.0, "adet", "1 adet", ShoppingCategory.ET_PROTEIN, 6.0),
                ing("Yulaf Unu", 35.0, "g", "3 yemek kaşığı", ShoppingCategory.EKMEK_UNLU, 6.0),
                ing("Tahin & Üzüm Pekmezi", 15.0, "g", "1 tatlı kaşığı tahin + 1 tatlı kaşığı pekmez", ShoppingCategory.TATLILAR_ATISTIRMALIK, 10.0)
            ),
            steps = listOf(
                "Muz, yumurta ve yulaf ununu rondoda pürüzsüz hamur olana dek çekin.",
                "Yapışmaz tavada arkalı önlü 2'şer dakika pişirip üzerine tahin-pekmez gezdirin."
            )
        ),
        Recipe(
            id = "ara_sutlac_fit_tatli",
            title = "Tarçınlı Az Şekerli Ev Sütlacı & Fındık",
            subtitle = "Tatlı ihtiyacını porsiyon kontrollü karşılayan hafif sütlü tatlı",
            suitableSlots = listOf(MealSlot.IKINDI_ARA, MealSlot.SABAH_ARA),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 18,
            calories = 245,
            proteinGrams = 10,
            carbsGrams = 36,
            fatGrams = 7,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN),
            carbBases = listOf(CarbBase.PIRINC),
            containsTags = listOf(ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Süt / Yoğurt", "Fındık / Ceviz"),
            cuisineVibes = listOf(CuisineVibe.ANADOLU_KLASIK, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.DESSERT_SNACK,
            primaryColorHex = 0xFFE6A100,
            accentColorHex = 0xFF8D5524,
            estimatedCostPerPersonTl = 26.0,
            ingredients = listOf(
                ing("Yarım Yağlı Süt", 220.0, "ml", "1 su bardağı", ShoppingCategory.SUT_URUNLERI, 12.0),
                ing("Kırık Pirinç", 25.0, "g", "2 yemek kaşığı", ShoppingCategory.BAKLIYAT_MAKARNA, 4.0),
                ing("Bal veya Hindistan Cevizi Şekeri", 12.0, "g", "1 tatlı kaşığı", ShoppingCategory.TATLILAR_ATISTIRMALIK, 5.0),
                ing("Fındık İçi & Tarçın", 10.0, "g", "1 tatlı kaşığı kırık fındık", ShoppingCategory.TATLILAR_ATISTIRMALIK, 5.0)
            ),
            steps = listOf(
                "Pirinci yarım çay bardağı suyla yumuşayana dek haşlayıp sütü ekleyin.",
                "Kısık ateşte 10 dakika koyulaşana kadar karıştırın, ılındıktan sonra bal katıp buzdolabında soğutun.",
                "Üzerine tarçın ve kırık fındık serperek servis edin."
            )
        ),

        // Ek Ana Öğünler — Latin, Asya, Meksika, Anadolu & Sokak Lezzetleri
        Recipe(
            id = "ana_latin_tavuklu_kinoa_taco",
            title = "Latin Usulü Limonlu Kişnişli Tavuk & Pirinç Kasesi",
            subtitle = "Avokado, mısır ve kırmızı fasulyeli renkli Latin Amerika kasesi",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 22,
            calories = 630,
            proteinGrams = 46,
            carbsGrams = 62,
            fatGrams = 21,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN, DietPreference.AKDENIZ),
            carbBases = listOf(CarbBase.PIRINC, CarbBase.BULGUR_KINOA),
            containsTags = listOf(ExclusionTag.KUMES),
            allergenKeywords = listOf("Sarımsak", "Acı Biber"),
            cuisineVibes = listOf(CuisineVibe.LATIN, CuisineVibe.MEKSIKA, CuisineVibe.FIT_HAFIF),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.BOWL_PROTEIN,
            primaryColorHex = 0xFF2E7D5B,
            accentColorHex = 0xFFF26419,
            estimatedCostPerPersonTl = 89.0,
            ingredients = listOf(
                ing("Tavuk Göğsü", 180.0, "g", "180 g küp", ShoppingCategory.ET_PROTEIN, 48.0),
                ing("Basmati Pirinç", 75.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 12.0),
                ing("Meksika Fasulyesi & Mısır", 90.0, "g", "3 yemek kaşığı", ShoppingCategory.BAKLIYAT_MAKARNA, 12.0),
                ing("Avokado & Limon", 70.0, "g", "1/2 avokado + 1/2 limon", ShoppingCategory.SEBZE_MEYVE, 14.0),
                ing("Kimyon, Toz Biber & Tuz", 4.0, "g", "1 çay kaşığı kimyon, 1/2 çay kaşığı toz biber", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Basmati pirinci haşlayıp limon suyu ve ince kıyılmış maydanozla harmanlayın.",
                "Tavada tavukları kimyon, toz biber ve tuzla yüksek ateşte 7 dakika pişirin.",
                "Kaseye pirinç, fasulye, mısır, avokado ve sıcak tavukları yerleştirip servis edin."
            )
        ),
        Recipe(
            id = "ana_meksika_acili_kiymali_taco",
            title = "Acılı Meksika Usulü Kıymalı & Jalapenolu Taco Dürüm",
            subtitle = "Domates salçalı baharatlı kıyma harcı ve çıtır marullu taco",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 20,
            calories = 640,
            proteinGrams = 39,
            carbsGrams = 54,
            fatGrams = 29,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.EKMEK),
            containsTags = listOf(ExclusionTag.KIRMIZI_ET, ExclusionTag.GLUTEN, ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Gluten", "Süt / Yoğurt", "Acı Biber", "Soğan"),
            cuisineVibes = listOf(CuisineVibe.MEKSIKA, CuisineVibe.ACILI, CuisineVibe.SOKAK_LEZZETLERI),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.WRAP_TACOS,
            primaryColorHex = 0xFFC0392B,
            accentColorHex = 0xFFF39C12,
            estimatedCostPerPersonTl = 114.0,
            ingredients = listOf(
                ing("Dana Kıyma", 150.0, "g", "150 g", ShoppingCategory.ET_PROTEIN, 82.0),
                ing("Küçük Tortilla / Lavaş", 80.0, "g", "2 adet", ShoppingCategory.EKMEK_UNLU, 11.0),
                ing("Domates Salçası", 20.0, "g", "1 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true),
                ing("Marul, Mısır & Jalapeno", 80.0, "g", "2 yaprak marul + 2 yk mısır", ShoppingCategory.SEBZE_MEYVE, 10.0),
                ing("Cheddar veya Kaşar Peyniri", 25.0, "g", "1.5 yemek kaşığı", ShoppingCategory.SUT_URUNLERI, 9.0),
                ing("Acı Pul Biber, Kimyon & Tuz", 4.0, "g", "1 çay kaşığı kimyon, 1/2 çay kaşığı pul biber", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Tavada kıymayı kavurup domates salçası, kimyon, acı pul biber, tuz ve 3 yemek kaşığı su ekleyin.",
                "Sosu çekip lezzetler bütünleşene kadar 5 dakika pişirin.",
                "Isıtılmış tortillalara marul, sıcak kıymalı harç, mısır ve peynir ekleyip servis edin."
            )
        ),
        Recipe(
            id = "ana_anadolu_kuru_fasulye_pilav",
            title = "Düdüklüde Salçalı Kuru Fasulye & Şehriyeli Pirinç Pilavı",
            subtitle = "Türk mutfağının vazgeçilmez ikilisi, bitkisel/etli esnek klasik",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 30,
            calories = 640,
            proteinGrams = 25,
            carbsGrams = 94,
            fatGrams = 16,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.VEGAN, DietPreference.AKDENIZ),
            carbBases = listOf(CarbBase.PIRINC),
            containsTags = emptyList(),
            allergenKeywords = listOf("Soğan"),
            cuisineVibes = listOf(CuisineVibe.ANADOLU_KLASIK, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = listOf(KitchenEquipment.OCAK, KitchenEquipment.DUDUKLU),
            dishVisualStyle = DishVisualStyle.SOUP_STEW,
            primaryColorHex = 0xFFC0392B,
            accentColorHex = 0xFFF5E6CA,
            estimatedCostPerPersonTl = 42.0,
            ingredients = listOf(
                ing("Kuru Fasulye (Islatılmış)", 85.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 12.0),
                ing("Baldo Pirinç", 75.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 11.0),
                ing("Domates Salçası", 25.0, "g", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 5.0, pantry = true),
                ing("Kuru Soğan", 50.0, "g", "1/2 orta boy", ShoppingCategory.SEBZE_MEYVE, 4.0),
                ing("Zeytinyağı", 15.0, "ml", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 7.0, pantry = true),
                ing("Tuz & Toz Kırmızı Biber", 4.0, "g", "1 çay kaşığı tuz, 1 çay kaşığı toz biber", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Düdüklü tencerede soğanı zeytinyağında kavurup 1.5 yemek kaşığı domates salçası ve toz kırmızı biber ekleyin.",
                "Islatılmış fasulyeleri ve sıcak suyu ekleyip kapağını kapatın, düdük sonrası 18 dakika pişirin.",
                "Yanında pirinç pilavıyla sıcak servis edin."
            )
        ),
        Recipe(
            id = "ana_firin_mucver_yogurt",
            title = "Fırında Dereotlu Kabak Mücver & Sarımsaklı Süzme Yoğurt",
            subtitle = "Yağ çekmeden fırında pişen, hafif ve doyurucu vejetaryen akşam",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 26,
            calories = 460,
            proteinGrams = 23,
            carbsGrams = 42,
            fatGrams = 22,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.AKDENIZ, DietPreference.DUSUK_KARBONHIDRAT),
            carbBases = listOf(CarbBase.EKMEK, CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.YUMURTA, ExclusionTag.SUT_URUNU, ExclusionTag.GLUTEN),
            allergenKeywords = listOf("Yumurta", "Süt / Yoğurt", "Gluten", "Sarımsak"),
            cuisineVibes = listOf(CuisineVibe.AKDENIZ_ZEYTINYAGLI, CuisineVibe.AILEYE_UYGUN, CuisineVibe.ANADOLU_KLASIK),
            requiredEquipment = listOf(KitchenEquipment.FIRIN),
            dishVisualStyle = DishVisualStyle.BREAKFAST_PLATE,
            primaryColorHex = 0xFF2E7D5B,
            accentColorHex = 0xFFE6A100,
            estimatedCostPerPersonTl = 46.0,
            ingredients = listOf(
                ing("Yeşil Kabak", 220.0, "g", "1.5 orta boy rendelenmiş", ShoppingCategory.SEBZE_MEYVE, 14.0),
                ing("Yumurta", 1.0, "adet", "1 adet", ShoppingCategory.ET_PROTEIN, 6.0),
                ing("Beyaz Peynir & Süzme Yoğurt", 110.0, "g", "30g peynir + 80g yoğurt", ShoppingCategory.SUT_URUNLERI, 17.0),
                ing("Tam Buğday Un", 35.0, "g", "2.5 yemek kaşığı", ShoppingCategory.EKMEK_UNLU, 4.0),
                ing("Dereotu, Tuz & Pul Biber", 15.0, "g", "1/4 demet dereotu, 1 çay kaşığı tuz", ShoppingCategory.SEBZE_MEYVE, 5.0)
            ),
            steps = listOf(
                "Rendelenmiş kabakların suyunu iyice sıkıp yumurta, peynir, un, dereotu ve baharatlarla karıştırın.",
                "Yağlı kağıt serili tepsiye kaşıkla paylaştırıp 190°C fırında 22 dakika kızartın.",
                "Sarımsaklı süzme yoğurtla sıcak veya ılık servis edin."
            )
        ),
        Recipe(
            id = "ana_asya_kirmizi_kori_nohut",
            title = "Asya Usulü Hindistan Cevizi Sütlü Baharatlı Nohut & Pirinç",
            subtitle = "Zencefil, köri ve ıspanaklı kremamsı vegan sıcak kase",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 20,
            calories = 610,
            proteinGrams = 22,
            carbsGrams = 78,
            fatGrams = 22,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.VEGAN, DietPreference.PESKETARYEN),
            carbBases = listOf(CarbBase.PIRINC),
            containsTags = emptyList(),
            allergenKeywords = listOf("Sarımsak", "Soğan", "Acı Biber"),
            cuisineVibes = listOf(CuisineVibe.ASYA, CuisineVibe.ACILI, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.SOUP_STEW,
            primaryColorHex = 0xFFD97706,
            accentColorHex = 0xFF2E7D5B,
            estimatedCostPerPersonTl = 62.0,
            ingredients = listOf(
                ing("Haşlanmış Nohut", 150.0, "g", "1 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 15.0),
                ing("Hindistan Cevizi Sütü (Konserve)", 100.0, "ml", "1/2 su bardağı", ShoppingCategory.SUT_URUNLERI, 22.0),
                ing("Basmati Pirinç", 75.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 12.0),
                ing("Domates Salçası & Ispanak", 80.0, "g", "1 yk salça + 1 avuç ıspanak", ShoppingCategory.SEBZE_MEYVE, 9.0),
                ing("Köri, Zerdeçal, Tuz & Pul Biber", 5.0, "g", "1 çay kaşığı köri, 1/2 çay kaşığı tuz", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true)
            ),
            steps = listOf(
                "Soğan ve sarımsağı soteleyip 1 yemek kaşığı domates salçası ve köri baharatını kokusu çıkana kadar kavurun.",
                "Nohut ve hindistan cevizi sütünü ekleyip 10 dakika kıvam aldırın, son dakika ıspanakları ekleyin.",
                "Haşlanmış basmati pirinçle sıcak servis yapın."
            )
        ),
        Recipe(
            id = "ana_izgara_hindi_patates_salata",
            title = "Izgara Limonlu Hindi Göğsü & Hardallı Patates Salatası",
            subtitle = "Ekonomik yüksek proteinli hindi fileto ve taze otlu patates salatası",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 22,
            calories = 560,
            proteinGrams = 48,
            carbsGrams = 50,
            fatGrams = 17,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN, DietPreference.AKDENIZ),
            carbBases = listOf(CarbBase.PATATES),
            containsTags = listOf(ExclusionTag.KUMES),
            allergenKeywords = emptyList(),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = listOf(KitchenEquipment.OCAK, KitchenEquipment.IZGARA),
            dishVisualStyle = DishVisualStyle.SALAD_FRESH,
            primaryColorHex = 0xFF2E7D5B,
            accentColorHex = 0xFFE6A100,
            estimatedCostPerPersonTl = 79.0,
            ingredients = listOf(
                ing("Hindi Göğüs Fileto", 180.0, "g", "180 g ince dilim", ShoppingCategory.ET_PROTEIN, 48.0),
                ing("Haşlanmış Patates", 200.0, "g", "2 orta boy küp", ShoppingCategory.SEBZE_MEYVE, 11.0),
                ing("Taze Yeşil Soğan & Maydanoz", 35.0, "g", "3 dal soğan + maydanoz", ShoppingCategory.SEBZE_MEYVE, 7.0),
                ing("Zeytinyağı, Hardal & Limon", 15.0, "ml", "1 yk zeytinyağı, 1 tatlı kaşığı hardal", ShoppingCategory.BAHARAT_SOS, 13.0)
            ),
            steps = listOf(
                "Patatesleri küp doğrayıp haşlayın ve soğutun.",
                "Hindi filetoları tuz, karabiber ve limonla ızgara tavada 6 dakika pişirip dilimleyin.",
                "Patatesleri yeşil soğan, maydanoz, hardal ve zeytinyağı ile harmanlayıp hindi dilimleriyle servis edin."
            )
        ),
        Recipe(
            id = "ana_kremali_mantar_tavuk_makarna",
            title = "Süt & Yoğurt Bazlı Hafif Kremalı Mantarlı Tavuk Makarna",
            subtitle = "Ağır krema yerine süt-un bağlamalı hafif, çocukların da sevdiği tabak",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 20,
            calories = 650,
            proteinGrams = 43,
            carbsGrams = 72,
            fatGrams = 19,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.MAKARNA),
            containsTags = listOf(ExclusionTag.KUMES, ExclusionTag.GLUTEN, ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Gluten", "Süt / Yoğurt", "Mantar", "Sarımsak"),
            cuisineVibes = listOf(CuisineVibe.AILEYE_UYGUN, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.PASTA_SAUCE,
            primaryColorHex = 0xFFE5C185,
            accentColorHex = 0xFF4F8A4B,
            estimatedCostPerPersonTl = 84.0,
            ingredients = listOf(
                ing("Tagliatelle veya Fettuccine Makarna", 90.0, "g", "1 porsiyon", ShoppingCategory.BAKLIYAT_MAKARNA, 13.0),
                ing("Tavuk Göğsü", 160.0, "g", "160 g şerit", ShoppingCategory.ET_PROTEIN, 43.0),
                ing("Kültür Mantarı", 90.0, "g", "5 adet dilimli", ShoppingCategory.SEBZE_MEYVE, 14.0),
                ing("Süt & Kaşar Peyniri", 115.0, "g", "1/2 çay bardağı süt + 1 yk kaşar", ShoppingCategory.SUT_URUNLERI, 10.0),
                ing("Sarımsak, Karabiber & Tuz", 4.0, "g", "1 diş sarımsak, 1 çay kaşığı tuz", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true)
            ),
            steps = listOf(
                "Makarnayı haşlayın.",
                "Tavada tavuk ve dilim mantarları sarımsakla yüksek ateşte 7 dakika soteleyin.",
                "Süt, 1 yemek kaşığı makarna suyu ve kaşar peynirini ekleyip kıvam alınca makarnayla karıştırın."
            )
        ),
        Recipe(
            id = "ana_soguk_pesto_makarna_salatasi",
            title = "Mozzarella & Çeri Domatesli Soğuk Akdeniz Makarna Salatası",
            subtitle = "Sıcak günlerde ferahlık veren, ön hazırlığa uygun soğuk makarna",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 15,
            calories = 560,
            proteinGrams = 24,
            carbsGrams = 68,
            fatGrams = 21,
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.AKDENIZ),
            carbBases = listOf(CarbBase.MAKARNA),
            containsTags = listOf(ExclusionTag.GLUTEN, ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Gluten", "Süt / Yoğurt", "Fındık / Ceviz"),
            cuisineVibes = listOf(CuisineVibe.AKDENIZ_ZEYTINYAGLI, CuisineVibe.HIZLI_PRATIK, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.SALAD_FRESH,
            primaryColorHex = 0xFF2E7D5B,
            accentColorHex = 0xFFE74C3C,
            estimatedCostPerPersonTl = 64.0,
            ingredients = listOf(
                ing("Burgu Makarna", 85.0, "g", "1 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 10.0),
                ing("Mini Mozzarella veya Beyaz Peynir", 70.0, "g", "2 kibrit kutusu", ShoppingCategory.SUT_URUNLERI, 26.0),
                ing("Çeri Domates & Roka", 120.0, "g", "6 çeri domates + 1 avuç roka", ShoppingCategory.SEBZE_MEYVE, 14.0),
                ing("Fesleğen Pesto & Zeytinyağı", 20.0, "g", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 14.0)
            ),
            steps = listOf(
                "Burgu makarnayı haşlayıp soğuk sudan geçirin.",
                "Pesto sosu, ikiye bölünmüş çeri domatesleri, peyniri ve taze rokayı makarnayla karıştırıp soğuk servis edin."
            )
        )
    )
}
