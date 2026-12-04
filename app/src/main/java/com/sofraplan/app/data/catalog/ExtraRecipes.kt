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
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.PESKETARYEN, DietPreference.AKDENIZ),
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
                ing("Domates", 80.0, "g", "1 küçük domates", ShoppingCategory.SEBZE_MEYVE, 4.0),
                ing("Salatalık", 70.0, "g", "1 küçük salatalık", ShoppingCategory.SEBZE_MEYVE, 3.0)
            ),
            steps = listOf(
                "Küçük bir tencerede suyu kaynatın, oda sıcaklığındaki yumurtaları kaşıkla bırakıp kayısı kıvamı için tam 6 dakika haşlayın ve soğuk suya alın.",
                "Simidi enlemesine ortadan ikiye bölün; ısıtılmış tava veya tost makinesinde iç yüzeyini 2 dakika hafifçe çıtırlaştırın.",
                "Sıcak simit dilimlerinin tabanına labne peynirini sürün, üzerine çörek otu veya taze nane serpin.",
                "Kabuğunu soyduğunuz yumurtaları halka doğrayıp domates ve salatalık dilimleriyle tabağa dizerek sıcak servis edin."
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
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.VEGAN, DietPreference.PESKETARYEN, DietPreference.AKDENIZ, DietPreference.YUKSEK_PROTEIN),
            carbBases = listOf(CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.RAFINE_SEKER),
            allergenKeywords = emptyList(),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.HIZLI_PRATIK),
            requiredEquipment = emptyList(),
            dishVisualStyle = DishVisualStyle.DESSERT_SNACK,
            primaryColorHex = 0xFF5D4037,
            accentColorHex = 0xFFF29F05,
            estimatedCostPerPersonTl = 36.0,
            ingredients = listOf(
                ing("Badem veya Yulaf Sütü", 200.0, "ml", "1 su bardağı", ShoppingCategory.SUT_URUNLERI, 16.0),
                ing("Chia Tohumu", 25.0, "g", "2 yemek kaşığı", ShoppingCategory.BAKLIYAT_MAKARNA, 10.0),
                ing("Ham Kakao", 5.0, "g", "1 tatlı kaşığı", ShoppingCategory.TATLILAR_ATISTIRMALIK, 4.0),
                ing("Bitter Çikolata", 10.0, "g", "1 kare (ince doğranmış)", ShoppingCategory.TATLILAR_ATISTIRMALIK, 6.0)
            ),
            steps = listOf(
                "Kapaklı bir kavanozda ham kakaoyu 2 yemek kaşığı sütle topaksız kalana kadar çırpın, kalan sütü ilave edin.",
                "Chia tohumlarını ekleyip 30 saniye hızlıca karıştırın ve tohumların dibe çökmemesi için 5 dakika sonra tekrar karıştırın.",
                "Kapağı kapalı şekilde buzdolabında en az 2 saat (tercihen bir gece) jelleşene kadar soğutun.",
                "Servis kasesine alıp üzerine bıçakla kıydığınız bitter çikolatayı serperek soğuk tüketin."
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
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.PESKETARYEN),
            carbBases = listOf(CarbBase.EKMEK),
            containsTags = listOf(ExclusionTag.YUMURTA, ExclusionTag.RAFINE_SEKER),
            allergenKeywords = listOf("Yumurta", "Susam"),
            cuisineVibes = listOf(CuisineVibe.AILEYE_UYGUN, CuisineVibe.FIT_HAFIF),
            requiredEquipment = listOf(KitchenEquipment.OCAK, KitchenEquipment.RONDO),
            dishVisualStyle = DishVisualStyle.DESSERT_SNACK,
            primaryColorHex = 0xFFD97706,
            accentColorHex = 0xFF7C4D25,
            estimatedCostPerPersonTl = 31.0,
            ingredients = listOf(
                ing("Muz", 90.0, "g", "1 küçük boy olgun", ShoppingCategory.SEBZE_MEYVE, 9.0),
                ing("Yumurta", 1.0, "adet", "1 adet", ShoppingCategory.ET_PROTEIN, 6.0),
                ing("Yulaf Unu", 35.0, "g", "3 yemek kaşığı", ShoppingCategory.EKMEK_UNLU, 6.0),
                ing("Tahin", 8.0, "g", "1 tatlı kaşığı", ShoppingCategory.TATLILAR_ATISTIRMALIK, 5.0),
                ing("Üzüm Pekmezi", 8.0, "g", "1 tatlı kaşığı", ShoppingCategory.TATLILAR_ATISTIRMALIK, 5.0)
            ),
            steps = listOf(
                "Soyulmuş olgun muzu, yumurtayı ve yulaf ununu rondo haznesine alıp pürüzsüz, akışkan bir harç olana kadar 20 saniye çekin.",
                "Yapışmaz tavayı orta-kısık ateşte ısıtıp fırça yardımıyla çok hafif yağlayın ve harçtan 2'şer yemek kaşığı dökerek minik daireler oluşturun.",
                "Üzerinde küçük göz göz kabarcıklar çıkınca spatulayla çevirin ve her iki yüzünü yaklaşık 1.5-2 dakika altın sarısı olana kadar pişirin.",
                "Pankekleri üst üste dizip ayrı bir kapta karıştırdığınız tahin-pekmez sosunu gezdirerek sıcak servis edin."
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
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.PESKETARYEN),
            carbBases = listOf(CarbBase.PIRINC),
            containsTags = listOf(ExclusionTag.SUT_URUNU, ExclusionTag.RAFINE_SEKER),
            allergenKeywords = listOf("Süt / Yoğurt", "Fındık / Ceviz"),
            cuisineVibes = listOf(CuisineVibe.ANADOLU_KLASIK, CuisineVibe.AILEYE_UYGUN),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.DESSERT_SNACK,
            primaryColorHex = 0xFFE6A100,
            accentColorHex = 0xFF8D5524,
            estimatedCostPerPersonTl = 26.0,
            ingredients = listOf(
                ing("Yarım Yağlı Süt", 220.0, "ml", "1 su bardağı", ShoppingCategory.SUT_URUNLERI, 12.0),
                ing("Baldo Pirinç", 25.0, "g", "2 yemek kaşığı", ShoppingCategory.BAKLIYAT_MAKARNA, 4.0),
                ing("Çiçek Balı", 12.0, "g", "1 tatlı kaşığı", ShoppingCategory.TATLILAR_ATISTIRMALIK, 5.0),
                ing("Kavrulmuş Fındık", 8.0, "g", "1 tatlı kaşığı kırık", ShoppingCategory.TATLILAR_ATISTIRMALIK, 4.0),
                ing("Tarçın", 1.0, "g", "1 tutam", ShoppingCategory.BAHARAT_SOS, 1.0, pantry = true)
            ),
            steps = listOf(
                "Pirinci yıkayıp küçük sos tenceresine alın, üzerine yarım çay bardağı su ekleyip kısık ateşte suyu çekip yumuşayana kadar 6 dakika haşlayın.",
                "Yarım yağlı sütü ilave edip kaynadıktan sonra ocağı kısın; dibi tutmaması için sık sık karıştırarak 10 dakika krema kıvamı aldırın.",
                "Ocaktan alıp el yakmayacak ılıklığa gelince çiçek balını karıştırın (yüksek ısıda eklemeyin) ve kaselere paylaştırın.",
                "Oda ısısına inince buzdolabında soğutun, servis öncesi tarçın ve kırık fındık serperek sunun."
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
                ing("Meksika Fasulyesi", 60.0, "g", "2 yemek kaşığı haşlanmış", ShoppingCategory.BAKLIYAT_MAKARNA, 8.0),
                ing("Haşlanmış Mısır", 35.0, "g", "1.5 yemek kaşığı", ShoppingCategory.SEBZE_MEYVE, 4.0),
                ing("Avokado", 60.0, "g", "1/2 adet olgun", ShoppingCategory.SEBZE_MEYVE, 12.0),
                ing("Limon", 20.0, "g", "1/2 adet", ShoppingCategory.SEBZE_MEYVE, 2.0),
                ing("Kimyon, Toz Biber & Tuz", 4.0, "g", "1 çay kaşığı kimyon, 1/2 çay kaşığı toz biber", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Basmati pirinci yıkayıp üzerini 1.5 parmak geçecek sıcak suyla kısık ateşte 12 dakika demleyin, ocaktan alınca limon suyu ve ince maydanozla harmanlayın.",
                "Küp doğranmış tavuk göğsünü kimyon, toz biber, tuz ve 1 tatlı kaşığı yağ ile harmanlayıp kızgın tavada yüksek ateşte 7 dakika kızartın.",
                "Siyah fasulye ve mısırı süzüp suyunu alın, avokadoyu ince dilimler halinde hazırlayın.",
                "Geniş bir kaseye önce limonlu pirinci, üzerine renkli fasulye, mısır, avokado ve sıcak tavukları yerleştirip taze limon sıkarak servis edin."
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
                ing("Tam Buğday Lavaş", 80.0, "g", "2 küçük tortilla", ShoppingCategory.EKMEK_UNLU, 11.0),
                ing("Domates Salçası", 20.0, "g", "1 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true),
                ing("Marul & Yeşillik", 50.0, "g", "2-3 yaprak ince doğranmış", ShoppingCategory.SEBZE_MEYVE, 6.0),
                ing("Haşlanmış Mısır", 35.0, "g", "2 yemek kaşığı", ShoppingCategory.SEBZE_MEYVE, 4.0),
                ing("Kaşar Peyniri", 25.0, "g", "1.5 yemek kaşığı rendelenmiş", ShoppingCategory.SUT_URUNLERI, 9.0),
                ing("Acı Pul Biber, Kimyon & Tuz", 4.0, "g", "1 çay kaşığı kimyon, 1/2 çay kaşığı pul biber", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Geniş tavada kıymayı orta-yüksek ateşte suyunu çekip rengi dönene kadar 5 dakika kavurun.",
                "Domates salçası, kimyon, acı pul biber ve tuzu ilave edip 1 dakika kavurduktan sonra 3 yemek kaşığı su ekleyerek 5 dakika soslu pişirin.",
                "Ayrı kuru bir tavada tortilla/lavaş ekmeklerini arkalı önlü 20'şer saniye ısıtıp yumuşatın.",
                "Tortillaların içine kıyılmış marul, sıcak kıymalı harç, mısır ve rendelenmiş peynir yerleştirip katlayarak servis edin."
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
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.VEGAN, DietPreference.PESKETARYEN, DietPreference.AKDENIZ),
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
                ing("Kuru Fasulye", 85.0, "g", "1/2 su bardağı (ıslatılmış)", ShoppingCategory.BAKLIYAT_MAKARNA, 12.0),
                ing("Baldo Pirinç", 75.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 11.0),
                ing("Domates Salçası", 25.0, "g", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 5.0, pantry = true),
                ing("Kuru Soğan", 50.0, "g", "1/2 orta boy yemeklik", ShoppingCategory.SEBZE_MEYVE, 4.0),
                ing("Zeytinyağı", 15.0, "ml", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 7.0, pantry = true),
                ing("Tuz & Toz Kırmızı Biber", 4.0, "g", "1 çay kaşığı tuz, 1 çay kaşığı toz biber", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Düdüklü tencerede yemeklik doğranmış soğanı zeytinyağında pembeleşene kadar 3 dakika kavurun; domates salçası ve toz kırmızı biberi katıp kokusu çıkana dek çevirin.",
                "Süzülmüş fasulyeleri ekleyip 1 dakika karıştırdıktan sonra üzerini 2 parmak geçecek sıcak su ve tuz ilave edip kapağını kapatın.",
                "Basınç çıktıktan sonra orta-kısık ateşte 18 dakika pişirip buharını güvenli şekilde tahliye edin.",
                "Bu sırada pilav tenceresinde pirinci kavurup 1:1.5 sıcak suyla 12 dakika demleyin; fasulye ve pilavı birlikte servis edin."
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
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.PESKETARYEN, DietPreference.AKDENIZ, DietPreference.DUSUK_KARBONHIDRAT),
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
                ing("Beyaz Peynir", 35.0, "g", "1 dilim ufalanmış", ShoppingCategory.SUT_URUNLERI, 8.0),
                ing("Süzme Yoğurt", 80.0, "g", "3 yemek kaşığı (sos için)", ShoppingCategory.SUT_URUNLERI, 9.0),
                ing("Tam Buğday Un", 35.0, "g", "2.5 yemek kaşığı", ShoppingCategory.EKMEK_UNLU, 4.0),
                ing("Dereotu, Tuz & Pul Biber", 15.0, "g", "1/4 demet dereotu, 1 çay kaşığı tuz", ShoppingCategory.SEBZE_MEYVE, 5.0)
            ),
            steps = listOf(
                "Kabakları rendeleyip temiz bir mutfak havlusu veya elinizle suyunu tamamen sıkın (sululuk fırında dağılmayı önler).",
                "Sıkılmış kabaklara yumurta, ufalanmış beyaz peynir, un, ince kıyılmış dereotu, tuz ve pul biberi ekleyip homojen karıştırın.",
                "Yağlı kağıt serili fırın tepsisine kaşık yardımıyla 4-5 yassı köfte formunda paylaştırıp üzerine hafifçe yağ sürün.",
                "Önceden ısıtılmış 190°C fırında 22 dakika kenarları kızarana kadar pişirin; sarımsaklı süzme yoğurtla servis edin."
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
                ing("Hindistan Cevizi Sütü", 100.0, "ml", "1/2 su bardağı", ShoppingCategory.SUT_URUNLERI, 22.0),
                ing("Basmati Pirinç", 75.0, "g", "1/2 su bardağı", ShoppingCategory.BAKLIYAT_MAKARNA, 12.0),
                ing("Domates Salçası", 15.0, "g", "1 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true),
                ing("Ispanak", 60.0, "g", "1 avuç taze yaprak", ShoppingCategory.SEBZE_MEYVE, 5.0),
                ing("Köri, Zerdeçal, Tuz & Pul Biber", 5.0, "g", "1 çay kaşığı köri, 1/2 çay kaşığı tuz", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true)
            ),
            steps = listOf(
                "Basmati pirinci yıkayıp sıcak suyla 12 dakika haşlayın ve demlenmeye bırakın.",
                "Ayrı tavada sarımsak ve soğanı 2 dakika soteleyip domates salçası, köri ve zerdeçalı 1 dakika kavurarak aromayı açın.",
                "Nohut ve hindistan cevizi sütünü ekleyip orta-kısık ateşte sos yoğunlaşana kadar 10 dakika kaynatın.",
                "Ocaktan almadan 2 dakika önce ıspanak yapraklarını ekleyip söndürün, sıcak basmati pirinçle servis edin."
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
                ing("Patates", 200.0, "g", "2 orta boy küp doğranmış", ShoppingCategory.SEBZE_MEYVE, 11.0),
                ing("Maydanoz & Yeşil Soğan", 35.0, "g", "3 dal yeşil soğan + maydanoz", ShoppingCategory.SEBZE_MEYVE, 7.0),
                ing("Zeytinyağı, Hardal & Limon", 15.0, "ml", "1 yk zeytinyağı, 1 tatlı kaşığı hardal", ShoppingCategory.BAHARAT_SOS, 13.0)
            ),
            steps = listOf(
                "Patatesleri soyup eşit küplere bölün, tuzlu suda dağılmayacak dirilikte 12 dakika haşlayıp süzün ve ılıtın.",
                "Hindi filetoları tuz, karabiber, 1 tatlı kaşığı zeytinyağı ve limon suyuyla 2 dakika marine edin.",
                "Kızgın döküm ızgara tavada hindilerin her iki yüzünü 3-4 dakika mühürleyip 2 dakika dinlendirdikten sonra verev dilimleyin.",
                "Hardal, limon suyu ve zeytinyağını çırpıp soğuyan patates, yeşil soğan ve maydanozla harmanlayın; hindi dilimleriyle servis edin."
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
                ing("Fettuccine Makarna", 90.0, "g", "1 porsiyon", ShoppingCategory.BAKLIYAT_MAKARNA, 13.0),
                ing("Tavuk Göğsü", 160.0, "g", "160 g şerit doğranmış", ShoppingCategory.ET_PROTEIN, 43.0),
                ing("Kültür Mantarı", 90.0, "g", "5 adet dilimli", ShoppingCategory.SEBZE_MEYVE, 14.0),
                ing("Yarım Yağlı Süt", 100.0, "ml", "1/2 su bardağı", ShoppingCategory.SUT_URUNLERI, 6.0),
                ing("Kaşar Peyniri", 20.0, "g", "1.5 yemek kaşığı rendelenmiş", ShoppingCategory.SUT_URUNLERI, 8.0),
                ing("Sarımsak, Karabiber & Tuz", 4.0, "g", "1 diş sarımsak, 1 çay kaşığı tuz", ShoppingCategory.BAHARAT_SOS, 4.0, pantry = true)
            ),
            steps = listOf(
                "Geniş tencerede kaynayan tuzlu suda fettuccine makarnayı 9 dakika haşlayın; süzmeden önce yarım çay bardağı haşlama suyu ayırın.",
                "Geniş tavada ince şerit tavukları yüksek ateşte 4 dakika kızartıp dilimlenmiş mantar ve sarımsağı ekleyerek 4 dakika daha soteleyin.",
                "Süt, ayırdığınız nişastalı makarna suyu ve rendelenmiş kaşarı tavaya ekleyin; kısık ateşte 2 dakika sos kıvam alana kadar karıştırın.",
                "Haşlanmış makarnayı tavaya alıp sosla iyice bağlayın, üzerine taze çekilmiş karabiber serpip sıcak servis edin."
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
            dietCompatibility = listOf(DietPreference.STANDART, DietPreference.VEJETARYEN, DietPreference.PESKETARYEN, DietPreference.AKDENIZ),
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
                ing("Mozzarella Peyniri", 70.0, "g", "2 kibrit kutusu", ShoppingCategory.SUT_URUNLERI, 26.0),
                ing("Çeri Domates", 85.0, "g", "6 adet ikiye bölünmüş", ShoppingCategory.SEBZE_MEYVE, 9.0),
                ing("Roka & Yeşillik", 35.0, "g", "1 avuç taze yaprak", ShoppingCategory.SEBZE_MEYVE, 5.0),
                ing("Fesleğen Pesto & Zeytinyağı", 20.0, "g", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 14.0)
            ),
            steps = listOf(
                "Burgu makarnayı tuzlu suda diri kıvamda (9 dk) haşlayın, süzüp hemen soğuk sudan geçirerek soğutun.",
                "Soğumuş makarnayı geniş bir salata kasesine alıp fesleğen pesto ve 1 tatlı kaşığı zeytinyağı ile her tanesi kaplanana kadar karıştırın.",
                "İkiye kesilmiş çeri domatesleri, küp doğranmış mozzarella veya beyaz peyniri ve taze roka yapraklarını ekleyin.",
                "Tuz ve karabiberini kontrol edip nazikçe harmanlayarak soğuk servis yapın."
            )
        ),

        // Ek Düşük Karbonhidrat, Ocak & Pişirmesiz Pratik Tarifler
        Recipe(
            id = "kah_ocak_ispanakli_peynirli_omlet",
            title = "Ispanaklı & Beyaz Peynirli Tavada Omlet",
            subtitle = "Sadece tavada 10 dakikada hazırlanan, düşük karbonhidratlı yüksek protein kahvaltı",
            suitableSlots = listOf(MealSlot.KAHVALTI),
            temperature = TemperaturePref.SICAK,
            prepMinutes = 10,
            calories = 390,
            proteinGrams = 28,
            carbsGrams = 8,
            fatGrams = 27,
            dietCompatibility = listOf(
                DietPreference.STANDART,
                DietPreference.YUKSEK_PROTEIN,
                DietPreference.VEJETARYEN,
                DietPreference.PESKETARYEN,
                DietPreference.AKDENIZ,
                DietPreference.DUSUK_KARBONHIDRAT
            ),
            carbBases = listOf(CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.YUMURTA, ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Yumurta", "Süt / Yoğurt"),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.HIZLI_PRATIK, CuisineVibe.AKDENIZ_ZEYTINYAGLI),
            requiredEquipment = listOf(KitchenEquipment.OCAK),
            dishVisualStyle = DishVisualStyle.OMELET_PAN,
            primaryColorHex = 0xFF236E4E,
            accentColorHex = 0xFFE6A100,
            estimatedCostPerPersonTl = 52.0,
            ingredients = listOf(
                ing("Yumurta", 3.0, "adet", "3 adet çırpılmış", ShoppingCategory.ET_PROTEIN, 18.0),
                ing("Beyaz Peynir", 55.0, "g", "1.5 kibrit kutusu ufalanmış", ShoppingCategory.SUT_URUNLERI, 16.0),
                ing("Ispanak", 80.0, "g", "1 büyük avuç doğranmış", ShoppingCategory.SEBZE_MEYVE, 10.0),
                ing("Çeri Domates", 50.0, "g", "4 adet ikiye bölünmüş", ShoppingCategory.SEBZE_MEYVE, 5.0),
                ing("Zeytinyağı", 8.0, "ml", "1 tatlı kaşığı", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Yapışmaz tavada zeytinyağını orta ateşte ısıtıp yıkanmış doğranmış ıspanakları 2 dakika sönene kadar çevirin.",
                "Bir kasede 3 yumurtayı bir tutam karabiber ve az tuzla çırpın.",
                "Çırpılmış yumurtayı ıspanakların üzerine dökün, yarısına ufalanmış beyaz peyniri serpip kısık ateşte 4 dakika altını pişirin.",
                "Omleti ikiye katlayıp tabağa alın, çeri domates ve taze dereotu ile sıcak servis edin."
            )
        ),
        Recipe(
            id = "kah_soguk_avokado_lor_kase",
            title = "Avokado, Ceviz & Dereotlu Lor Kasesi",
            subtitle = "Pişirme gerektirmeyen, sağlıklı yağ ve lor proteinli hafif kase",
            suitableSlots = listOf(MealSlot.KAHVALTI, MealSlot.SABAH_ARA, MealSlot.IKINDI_ARA),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 5,
            calories = 330,
            proteinGrams = 20,
            carbsGrams = 10,
            fatGrams = 23,
            dietCompatibility = listOf(
                DietPreference.STANDART,
                DietPreference.YUKSEK_PROTEIN,
                DietPreference.VEJETARYEN,
                DietPreference.PESKETARYEN,
                DietPreference.AKDENIZ,
                DietPreference.DUSUK_KARBONHIDRAT
            ),
            carbBases = listOf(CarbBase.KARBONHIDRATSIZ),
            containsTags = listOf(ExclusionTag.SUT_URUNU),
            allergenKeywords = listOf("Süt / Yoğurt", "Fındık / Ceviz"),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.HIZLI_PRATIK, CuisineVibe.AKDENIZ_ZEYTINYAGLI),
            requiredEquipment = emptyList(),
            dishVisualStyle = DishVisualStyle.BREAKFAST_PLATE,
            primaryColorHex = 0xFF4F8A4B,
            accentColorHex = 0xFFD97706,
            estimatedCostPerPersonTl = 49.0,
            ingredients = listOf(
                ing("Lor Peyniri", 100.0, "g", "4 yemek kaşığı", ShoppingCategory.SUT_URUNLERI, 20.0),
                ing("Avokado", 75.0, "g", "1/2 adet dilimlenmiş", ShoppingCategory.SEBZE_MEYVE, 18.0),
                ing("Salatalık", 70.0, "g", "1 küçük doğranmış", ShoppingCategory.SEBZE_MEYVE, 4.0),
                ing("Ceviz İçi", 15.0, "g", "3 tam ceviz", ShoppingCategory.TATLILAR_ATISTIRMALIK, 7.0)
            ),
            steps = listOf(
                "Geniş bir kahvaltı kasesinin yarısına taze lor peynirini alıp üzerine ince kıyılmış dereotu ve pul biber serpin.",
                "Diğer yarısına olgun avokado dilimleri ve yarım ay doğranmış salatalıkları dizin.",
                "Ceviz içlerini ekleyip 1 tatlı kaşığı sızma zeytinyağı ve birkaç damla limon suyu gezdirerek taze tüketin."
            )
        ),
        Recipe(
            id = "ara_zeytinli_kabak_tahin_cubuk",
            title = "Salatalık & Havuç Çubuklu Tahin Limon Sosu",
            subtitle = "Pişirmesiz, glütensiz ve süt ürünsüz çıtır vegan ara öğün",
            suitableSlots = listOf(MealSlot.SABAH_ARA, MealSlot.IKINDI_ARA),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 5,
            calories = 195,
            proteinGrams = 7,
            carbsGrams = 12,
            fatGrams = 13,
            dietCompatibility = listOf(
                DietPreference.STANDART,
                DietPreference.VEJETARYEN,
                DietPreference.VEGAN,
                DietPreference.PESKETARYEN,
                DietPreference.AKDENIZ,
                DietPreference.DUSUK_KARBONHIDRAT
            ),
            carbBases = listOf(CarbBase.KARBONHIDRATSIZ),
            containsTags = emptyList(),
            allergenKeywords = listOf("Susam"),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.HIZLI_PRATIK, CuisineVibe.AKDENIZ_ZEYTINYAGLI),
            requiredEquipment = emptyList(),
            dishVisualStyle = DishVisualStyle.SALAD_FRESH,
            primaryColorHex = 0xFFE67E22,
            accentColorHex = 0xFF236E4E,
            estimatedCostPerPersonTl = 24.0,
            ingredients = listOf(
                ing("Salatalık", 110.0, "g", "1 orta boy çubuk doğranmış", ShoppingCategory.SEBZE_MEYVE, 6.0),
                ing("Havuç", 80.0, "g", "1 küçük boy çubuk", ShoppingCategory.SEBZE_MEYVE, 4.0),
                ing("Tahin", 20.0, "g", "1.5 yemek kaşığı", ShoppingCategory.BAHARAT_SOS, 11.0),
                ing("Limon Suyu & Toz Biber", 10.0, "ml", "2 tatlı kaşığı limon, 1 tutam toz biber", ShoppingCategory.BAHARAT_SOS, 3.0, pantry = true)
            ),
            steps = listOf(
                "Küçük bir kasede tahin, taze sıkılmış limon suyu, 1.5 yemek kaşığı soğuk su ve bir tutam tuzu pürüzsüz krema kıvamına gelene dek çatalla çırpın.",
                "Yıkanmış salatalık ve havuçları parmak kalınlığında çubuklar halinde doğrayın.",
                "Tahin sosunun üzerine hafifçe zeytinyağı ve toz kırmızı biber gezdirip sebze çubuklarıyla soğuk tüketin."
            )
        ),
        Recipe(
            id = "ana_soguk_zeytinyagli_nohut_avokado_salata",
            title = "Avokadolu Nohut & Köz Biberli Soğuk Akdeniz Kasesi",
            subtitle = "Pişirme gerektirmeyen, doyurucu lifli vegan öğle ve akşam kasesi",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 8,
            calories = 510,
            proteinGrams = 21,
            carbsGrams = 48,
            fatGrams = 24,
            dietCompatibility = listOf(
                DietPreference.STANDART,
                DietPreference.VEJETARYEN,
                DietPreference.VEGAN,
                DietPreference.PESKETARYEN,
                DietPreference.AKDENIZ
            ),
            carbBases = listOf(CarbBase.BULGUR_KINOA, CarbBase.KARBONHIDRATSIZ),
            containsTags = emptyList(),
            allergenKeywords = listOf("Sarımsak", "Soğan"),
            cuisineVibes = listOf(CuisineVibe.AKDENIZ_ZEYTINYAGLI, CuisineVibe.HIZLI_PRATIK, CuisineVibe.FIT_HAFIF),
            requiredEquipment = emptyList(),
            dishVisualStyle = DishVisualStyle.BOWL_PROTEIN,
            primaryColorHex = 0xFF2E7D5B,
            accentColorHex = 0xFFE74C3C,
            estimatedCostPerPersonTl = 58.0,
            ingredients = listOf(
                ing("Haşlanmış Nohut", 160.0, "g", "1 su bardağı süzülmüş", ShoppingCategory.BAKLIYAT_MAKARNA, 16.0),
                ing("Avokado", 75.0, "g", "1/2 adet küp doğranmış", ShoppingCategory.SEBZE_MEYVE, 18.0),
                ing("Közlenmiş Kapya Biber", 70.0, "g", "2 adet dilimlenmiş", ShoppingCategory.SEBZE_MEYVE, 12.0),
                ing("Maydanoz & Yeşillik", 35.0, "g", "1/2 demet ince kıyılmış", ShoppingCategory.SEBZE_MEYVE, 6.0),
                ing("Zeytinyağı, Limon & Kimyon", 15.0, "ml", "1 yemek kaşığı yağ, 1/2 limon", ShoppingCategory.BAHARAT_SOS, 6.0, pantry = true)
            ),
            steps = listOf(
                "Haşlanmış nohutları süzüp soğuk sudan geçirdikten sonra geniş bir kaseye alın.",
                "Küp doğranmış avokado, şerit dilimlenmiş köz kapya biber ve ince kıyılmış maydanozu ekleyin.",
                "Zeytinyağı, limon suyu, kimyon ve tuzu bir kapta çırpıp kaseye gezdirin, nazikçe harmanlayarak soğuk servis edin."
            )
        ),
        Recipe(
            id = "ana_soguk_tofu_avokado_yesil_salata",
            title = "Otlu Tofu & Avokadolu Yeşil Salata Kasesi",
            subtitle = "Pişirmesiz, düşük karbonhidratlı ve bitkisel proteinli taze salata",
            suitableSlots = listOf(MealSlot.OGLE, MealSlot.AKSAM),
            temperature = TemperaturePref.SOGUK,
            prepMinutes = 8,
            calories = 460,
            proteinGrams = 26,
            carbsGrams = 14,
            fatGrams = 31,
            dietCompatibility = listOf(
                DietPreference.STANDART,
                DietPreference.VEJETARYEN,
                DietPreference.VEGAN,
                DietPreference.PESKETARYEN,
                DietPreference.AKDENIZ,
                DietPreference.YUKSEK_PROTEIN,
                DietPreference.DUSUK_KARBONHIDRAT
            ),
            carbBases = listOf(CarbBase.KARBONHIDRATSIZ),
            containsTags = emptyList(),
            allergenKeywords = listOf("Fındık / Ceviz"),
            cuisineVibes = listOf(CuisineVibe.FIT_HAFIF, CuisineVibe.HIZLI_PRATIK, CuisineVibe.AKDENIZ_ZEYTINYAGLI),
            requiredEquipment = emptyList(),
            dishVisualStyle = DishVisualStyle.SALAD_FRESH,
            primaryColorHex = 0xFF236E4E,
            accentColorHex = 0xFFA3B18A,
            estimatedCostPerPersonTl = 72.0,
            ingredients = listOf(
                ing("Taze Tofu (Otlu / Füme)", 150.0, "g", "1/2 paket küp", ShoppingCategory.ET_PROTEIN, 36.0),
                ing("Avokado", 80.0, "g", "1/2 adet ince dilimli", ShoppingCategory.SEBZE_MEYVE, 19.0),
                ing("Roka & Bebek Ispanak", 80.0, "g", "2 avuç yıkanmış", ShoppingCategory.SEBZE_MEYVE, 10.0),
                ing("Kabak Çekirdeği", 18.0, "g", "1.5 yemek kaşığı", ShoppingCategory.TATLILAR_ATISTIRMALIK, 7.0)
            ),
            steps = listOf(
                "Taze roka ve ıspanak yapraklarını kurutup geniş salata kasesine yayın.",
                "Küp doğranmış marine veya füme tofuyu limon suyu, zeytinyağı, kuru kekik ve karabiberle harmanlayıp yeşilliklerin üzerine alın.",
                "Dilimlenmiş avokado ve kavrulmuş kabak çekirdeklerini yerleştirip taze limon sıkarak soğuk servis yapın."
            )
        )
    )
}
