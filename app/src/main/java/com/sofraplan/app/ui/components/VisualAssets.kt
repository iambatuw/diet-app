package com.sofraplan.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sofraplan.app.R
import com.sofraplan.app.data.model.CuisineVibe
import com.sofraplan.app.data.model.KitchenEquipment
import com.sofraplan.app.data.model.ShoppingCategory
import com.sofraplan.app.data.model.TurkishMarket
import com.sofraplan.app.ui.motion.LocalMotionConfig
import com.sofraplan.app.ui.theme.LocalSofraPalette

/**
 * SofraPlan özgün mimari marka arması:
 * Alt kısımda espresso seramik sofra çanağı, üstte güneş/ocak kubbesi
 * ve tepede taze adaçayı yaprağı formu.
 */
@Composable
fun SofraBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        drawCircle(color = Color(0xFFFFEFE3), radius = w * 0.48f, center = Offset(w * 0.5f, h * 0.5f))
        drawCircle(
            color = Color(0xFFE6DACB),
            radius = w * 0.48f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = w * 0.03f)
        )

        drawArc(
            color = Color(0xFFF26419),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.25f, h * 0.23f),
            size = Size(w * 0.50f, h * 0.46f)
        )

        val leaf = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            cubicTo(w * 0.56f, h * 0.20f, w * 0.56f, h * 0.27f, w * 0.50f, h * 0.31f)
            cubicTo(w * 0.44f, h * 0.27f, w * 0.44f, h * 0.20f, w * 0.50f, h * 0.14f)
            close()
        }
        drawPath(leaf, color = Color(0xFF236E4E))

        val bowl = Path().apply {
            moveTo(w * 0.18f, h * 0.53f)
            lineTo(w * 0.82f, h * 0.53f)
            cubicTo(w * 0.80f, h * 0.72f, w * 0.68f, h * 0.82f, w * 0.50f, h * 0.82f)
            cubicTo(w * 0.32f, h * 0.82f, w * 0.20f, h * 0.72f, w * 0.18f, h * 0.53f)
            close()
        }
        drawPath(bowl, color = Color(0xFF1C1917))

        val rimHighlight = Path().apply {
            moveTo(w * 0.31f, h * 0.63f)
            quadraticTo(w * 0.41f, h * 0.73f, w * 0.56f, h * 0.73f)
        }
        drawPath(
            rimHighlight,
            color = Color(0xFFFFFBF5),
            style = Stroke(width = w * 0.042f, cap = StrokeCap.Round)
        )
    }
}

@DrawableRes
fun marketLogoRes(market: TurkishMarket): Int = when (market) {
    TurkishMarket.MIGROS -> R.drawable.market_migros
    TurkishMarket.BIM -> R.drawable.market_bim
    TurkishMarket.A101 -> R.drawable.market_a101
    TurkishMarket.SOK -> R.drawable.market_sok
    TurkishMarket.CARREFOURSA -> R.drawable.market_carrefoursa
    TurkishMarket.FILE -> R.drawable.market_file
    TurkishMarket.MACROCENTER -> R.drawable.market_macrocenter
    TurkishMarket.TARIM_KREDI -> R.drawable.market_tarimkredi
}

/**
 * Resmî Türk market logolarını orijinal oranlarında yüksek kontrastlı plaket içinde sunar.
 */
@Composable
fun MarketEmblem(
    market: TurkishMarket,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val palette = LocalSofraPalette.current
    val logoBg = if (market == TurkishMarket.SOK) Color(0xFFFFF200) else Color.White
    val plaqueWidth = size * 1.48f
    val plaqueShape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .size(width = plaqueWidth, height = size)
            .clip(plaqueShape)
            .background(logoBg)
            .border(1.dp, palette.borderSubtle, plaqueShape)
            .padding(if (market == TurkishMarket.SOK) 3.dp else 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = marketLogoRes(market)),
            contentDescription = "${market.displayName} logosu",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@DrawableRes
fun equipmentPhotoRes(equipment: KitchenEquipment): Int = when (equipment) {
    KitchenEquipment.OCAK -> R.drawable.eq_ocak
    KitchenEquipment.FIRIN -> R.drawable.eq_firin
    KitchenEquipment.IZGARA -> R.drawable.eq_izgara
    KitchenEquipment.RONDO -> R.drawable.eq_rondo
    KitchenEquipment.MIKRODALGA -> R.drawable.eq_mikrodalga
    KitchenEquipment.AIRFRYER -> R.drawable.eq_airfryer
    KitchenEquipment.TOST_MAKINESI -> R.drawable.eq_tost
    KitchenEquipment.DUDUKLU -> R.drawable.eq_duduklu
}

@Composable
fun EquipmentIllustration(
    equipment: KitchenEquipment,
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 86.dp
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current

    val borderColor by animateColorAsState(
        targetValue = if (selected) palette.primary else palette.borderSubtle,
        animationSpec = motion.softTween(180),
        label = "EquipBorder"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected && !motion.reduceMotion) 1.03f else 1f,
        animationSpec = motion.snappySpring(),
        label = "EquipScale"
    )
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(palette.canvas)
            .border(if (selected) 1.5.dp else 1.dp, borderColor, shape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = equipmentPhotoRes(equipment)),
            contentDescription = equipment.displayName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@DrawableRes
fun recipePhotoRes(recipeId: String): Int = when (recipeId) {
    "kah_simit_labne_yumurta" -> R.drawable.dish_kah_simit_labne_yumurta
    "kah_chia_puding_sutlu" -> R.drawable.dish_kah_chia_puding_sutlu
    "ara_muzlu_pankek_fit" -> R.drawable.dish_ara_muzlu_pankek_fit
    "ara_sutlac_fit_tatli" -> R.drawable.dish_ara_sutlac_fit_tatli
    "ana_latin_tavuklu_kinoa_taco" -> R.drawable.dish_ana_latin_tavuklu_kinoa_taco
    "ana_meksika_acili_kiymali_taco" -> R.drawable.dish_ana_meksika_acili_kiymali_taco
    "ana_anadolu_kuru_fasulye_pilav" -> R.drawable.dish_ana_anadolu_kuru_fasulye_pilav
    "ana_firin_mucver_yogurt" -> R.drawable.dish_ana_firin_mucver_yogurt
    "ana_asya_kirmizi_kori_nohut" -> R.drawable.dish_ana_asya_kirmizi_kori_nohut
    "ana_izgara_hindi_patates_salata" -> R.drawable.dish_ana_izgara_hindi_patates_salata
    "ana_kremali_mantar_tavuk_makarna" -> R.drawable.dish_ana_kremali_mantar_tavuk_makarna
    "ana_soguk_pesto_makarna_salatasi" -> R.drawable.dish_ana_soguk_pesto_makarna_salatasi
    "kah_menemen_lor" -> R.drawable.dish_kah_menemen_lor
    "kah_yulaf_tahini_kase" -> R.drawable.dish_kah_yulaf_tahini_kase
    "kah_avokado_tost_yumurta" -> R.drawable.dish_kah_avokado_tost_yumurta
    "kah_serpme_fit_tabak" -> R.drawable.dish_kah_serpme_fit_tabak
    "kah_tofu_scramble_vegan" -> R.drawable.dish_kah_tofu_scramble_vegan
    "kah_airfryer_borek_omlet" -> R.drawable.dish_kah_airfryer_borek_omlet
    "ara_kefir_badem_meyve" -> R.drawable.dish_ara_kefir_badem_meyve
    "ara_hurma_kakao_truff" -> R.drawable.dish_ara_hurma_kakao_truff
    "ara_suzme_yogurt_granola" -> R.drawable.dish_ara_suzme_yogurt_granola
    "ara_kasarli_tost_yarim" -> R.drawable.dish_ara_kasarli_tost_yarim
    "ara_mercimek_corbasi_kupa" -> R.drawable.dish_ara_mercimek_corbasi_kupa
    "ana_asya_teriyaki_tavuk_pilav" -> R.drawable.dish_ana_asya_teriyaki_tavuk_pilav
    "ana_meksika_tavuk_fajita_lavas" -> R.drawable.dish_ana_meksika_tavuk_fajita_lavas
    "ana_airfryer_baharatli_tavuk_patates" -> R.drawable.dish_ana_airfryer_baharatli_tavuk_patates
    "ana_salcali_tavuklu_makarna" -> R.drawable.dish_ana_salcali_tavuklu_makarna
    "ana_tavuk_sezar_soguk_salata" -> R.drawable.dish_ana_tavuk_sezar_soguk_salata
    "ana_firin_izmir_kofte_patates" -> R.drawable.dish_ana_firin_izmir_kofte_patates
    "ana_duduklu_etli_nohut_pilav" -> R.drawable.dish_ana_duduklu_etli_nohut_pilav
    "ana_latin_chimichurri_biftek_kase" -> R.drawable.dish_ana_latin_chimichurri_biftek_kase
    "ana_acili_tantuni_durum" -> R.drawable.dish_ana_acili_tantuni_durum
    "ana_firin_somon_sebze_patates" -> R.drawable.dish_ana_firin_somon_sebze_patates
    "ana_ton_balikli_meksika_salatasi" -> R.drawable.dish_ana_ton_balikli_meksika_salatasi
    "ana_ton_makarna_akdeniz" -> R.drawable.dish_ana_ton_makarna_akdeniz
    "ana_vegan_asya_tofu_noodle" -> R.drawable.dish_ana_vegan_asya_tofu_noodle
    "ana_vegan_mercimek_bolonez_makarna" -> R.drawable.dish_ana_vegan_mercimek_bolonez_makarna
    "ana_vegan_meksika_burrito_kasesi" -> R.drawable.dish_ana_vegan_meksika_burrito_kasesi
    "ana_vejetaryen_airfryer_halloumi_patates" -> R.drawable.dish_ana_vejetaryen_airfryer_halloumi_patates
    "ana_anadolu_yogurtlu_bulgur_koftesi" -> R.drawable.dish_ana_anadolu_yogurtlu_bulgur_koftesi
    "ana_vegan_karnabahar_nohut_firin" -> R.drawable.dish_ana_vegan_karnabahar_nohut_firin
    "ana_dusuk_karb_tavuk_guvec" -> R.drawable.dish_ana_dusuk_karb_tavuk_guvec
    "ana_ekmek_arasi_tost_tavuk_pesto" -> R.drawable.dish_ana_ekmek_arasi_tost_tavuk_pesto
    "ana_mikrodalga_pratik_patates_kumpir" -> R.drawable.dish_ana_mikrodalga_pratik_patates_kumpir
    "ana_vegan_humus_nohut_salata" -> R.drawable.dish_ana_vegan_humus_nohut_salata
    "ana_asya_izgara_somon_yasemin" -> R.drawable.dish_ana_asya_izgara_somon_yasemin
    "ana_acili_patlican_kofte_guvec" -> R.drawable.dish_ana_acili_patlican_kofte_guvec
    "kah_ocak_ispanakli_peynirli_omlet" -> R.drawable.dish_kah_ocak_ispanakli_peynirli_omlet
    "kah_soguk_avokado_lor_kase" -> R.drawable.dish_kah_soguk_avokado_lor_kase
    "ara_zeytinli_kabak_tahin_cubuk" -> R.drawable.dish_ara_zeytinli_kabak_tahin_cubuk
    "ana_soguk_zeytinyagli_nohut_avokado_salata" -> R.drawable.dish_ana_soguk_zeytinyagli_nohut_avokado_salata
    "ana_soguk_tofu_avokado_yesil_salata" -> R.drawable.dish_ana_soguk_tofu_avokado_yesil_salata
    else -> R.drawable.dish_kah_menemen_lor
}

fun cuisineVibeGallery(vibe: CuisineVibe): List<Int> = when (vibe) {
    CuisineVibe.ASYA -> listOf(
        R.drawable.dish_ana_asya_teriyaki_tavuk_pilav,
        R.drawable.dish_ana_vegan_asya_tofu_noodle,
        R.drawable.dish_ana_asya_izgara_somon_yasemin,
        R.drawable.dish_ana_asya_kirmizi_kori_nohut
    )
    CuisineVibe.MEKSIKA -> listOf(
        R.drawable.dish_ana_meksika_tavuk_fajita_lavas,
        R.drawable.dish_ana_meksika_acili_kiymali_taco,
        R.drawable.dish_ana_vegan_meksika_burrito_kasesi
    )
    CuisineVibe.ACILI -> listOf(
        R.drawable.dish_ana_acili_tantuni_durum,
        R.drawable.dish_ana_acili_patlican_kofte_guvec,
        R.drawable.dish_ana_meksika_acili_kiymali_taco
    )
    CuisineVibe.LATIN -> listOf(
        R.drawable.dish_ana_latin_chimichurri_biftek_kase,
        R.drawable.dish_ana_latin_tavuklu_kinoa_taco,
        R.drawable.dish_ana_ton_balikli_meksika_salatasi
    )
    CuisineVibe.AILEYE_UYGUN -> listOf(
        R.drawable.dish_ana_firin_izmir_kofte_patates,
        R.drawable.dish_ana_salcali_tavuklu_makarna,
        R.drawable.dish_ana_anadolu_kuru_fasulye_pilav
    )
    CuisineVibe.AKDENIZ_ZEYTINYAGLI -> listOf(
        R.drawable.dish_ana_firin_somon_sebze_patates,
        R.drawable.dish_ana_firin_mucver_yogurt,
        R.drawable.dish_ana_soguk_pesto_makarna_salatasi
    )
    CuisineVibe.HIZLI_PRATIK -> listOf(
        R.drawable.dish_kah_ocak_ispanakli_peynirli_omlet,
        R.drawable.dish_ana_salcali_tavuklu_makarna,
        R.drawable.dish_ana_ekmek_arasi_tost_tavuk_pesto
    )
    CuisineVibe.ANADOLU_KLASIK -> listOf(
        R.drawable.dish_kah_menemen_lor,
        R.drawable.dish_ana_anadolu_yogurtlu_bulgur_koftesi,
        R.drawable.dish_ana_duduklu_etli_nohut_pilav
    )
    CuisineVibe.FIT_HAFIF -> listOf(
        R.drawable.dish_ana_soguk_tofu_avokado_yesil_salata,
        R.drawable.dish_kah_soguk_avokado_lor_kase,
        R.drawable.dish_ana_vegan_karnabahar_nohut_firin
    )
    CuisineVibe.SOKAK_LEZZETLERI -> listOf(
        R.drawable.dish_ana_mikrodalga_pratik_patates_kumpir,
        R.drawable.dish_ana_acili_tantuni_durum,
        R.drawable.dish_ana_ekmek_arasi_tost_tavuk_pesto
    )
}

@Composable
fun DishArtwork(
    recipeId: String,
    title: String,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    cornerRadius: Dp = 14.dp
) {
    val palette = LocalSofraPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(palette.surfaceWell)
            .border(1.dp, palette.borderSubtle, shape)
    ) {
        Image(
            painter = painterResource(id = recipePhotoRes(recipeId)),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@DrawableRes
fun ingredientPhotoRes(name: String, category: ShoppingCategory): Int {
    val n = name.lowercase()
    return when {
        "yumurta" in n -> R.drawable.ing_egg
        "mozzarella" in n || "hellim" in n -> R.drawable.ing_mozzarella
        "peynir" in n || "lor" in n || "kaşar" in n || "labne" in n || "cheddar" in n -> R.drawable.ing_cheese
        "yoğurt" in n -> R.drawable.ing_yogurt
        "süt" in n || "kefir" in n -> R.drawable.ing_milk
        "tereyağ" in n -> R.drawable.ing_butter
        "salça" in n -> R.drawable.ing_tomato_paste
        "domates" in n -> R.drawable.ing_tomato
        "biber" in n -> R.drawable.ing_pepper
        "patlıcan" in n -> R.drawable.ing_eggplant
        "ceviz" in n -> R.drawable.ing_walnut
        "kabak çekirdeği" in n || "fındık" in n || "badem" in n || "hurma" in n -> R.drawable.ing_nuts
        "sarımsak" in n && "soğan" !in n -> R.drawable.ing_garlic
        "soğan" in n -> R.drawable.ing_onion
        "kabak" in n || "salatalık" in n -> R.drawable.ing_zucchini
        "patates" in n -> R.drawable.ing_potato
        "brokoli" in n -> R.drawable.ing_broccoli
        "karnabahar" in n -> R.drawable.ing_cauliflower
        "ıspanak" in n -> R.drawable.ing_spinach
        "mantar" in n -> R.drawable.ing_mushroom
        "avokado" in n -> R.drawable.ing_avocado
        "limon" in n -> R.drawable.ing_lemon
        "muz" in n -> R.drawable.ing_banana
        "zeytin" in n && "zeytinyağ" !in n -> R.drawable.ing_olives
        "marul" in n || "roka" in n || "maydanoz" in n || "dereotu" in n || "yeşil" in n || "kişniş" in n -> R.drawable.ing_greens
        "zeytinyağ" in n || "ayçiçek" in n -> R.drawable.ing_olive_oil
        "ekmek" in n || "simit" in n || "lavaş" in n || "tortilla" in n || "panini" in n || "kruton" in n || "un" in n -> R.drawable.ing_bread
        "bulgur" in n || "kinoa" in n || "irmik" in n -> R.drawable.ing_bulgur
        "makarna" in n || "spagetti" in n || "penne" in n || "noodle" in n || "fettuccine" in n -> R.drawable.ing_pasta
        "yulaf" in n || "granola" in n || "chia" in n -> R.drawable.ing_oats
        "pirinç" in n -> R.drawable.ing_rice
        "nohut" in n -> R.drawable.ing_chickpea
        "mercimek" in n -> R.drawable.ing_lentil
        "fasulye" in n -> R.drawable.ing_beans
        "mısır" in n -> R.drawable.ing_corn
        "tavuk" in n || "hindi" in n -> R.drawable.ing_chicken
        "kıyma" in n || "dana" in n || "biftek" in n || "antrikot" in n -> R.drawable.ing_beef
        "somon" in n -> R.drawable.ing_salmon
        "ton balığ" in n || "balık" in n -> R.drawable.ing_tuna
        "tofu" in n -> R.drawable.ing_tofu
        "susam" in n || "tahin" in n -> R.drawable.ing_sesame
        "fıstık" in n || "fıstığ" in n -> R.drawable.ing_peanut_butter
        "bal" in n || "pekmez" in n -> R.drawable.ing_honey
        "çikolata" in n || "kakao" in n -> R.drawable.ing_chocolate
        "soya" in n || "pesto" in n || "hardal" in n || "kimyon" in n || "kekik" in n || "tuz" in n || "köri" in n || "tarçın" in n || "zerdeçal" in n || "isot" in n -> R.drawable.ing_spices
        else -> when (category) {
            ShoppingCategory.SUT_URUNLERI -> R.drawable.ing_milk
            ShoppingCategory.EKMEK_UNLU -> R.drawable.ing_bread
            ShoppingCategory.TATLILAR_ATISTIRMALIK -> R.drawable.ing_honey
            ShoppingCategory.SEBZE_MEYVE -> R.drawable.ing_greens
            ShoppingCategory.ET_PROTEIN -> R.drawable.ing_chicken
            ShoppingCategory.BAKLIYAT_MAKARNA -> R.drawable.ing_chickpea
            ShoppingCategory.BAHARAT_SOS -> R.drawable.ing_spices
        }
    }
}

@Composable
fun IngredientThumbnail(
    name: String,
    category: ShoppingCategory,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val palette = LocalSofraPalette.current
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(palette.canvas)
            .border(1.dp, palette.borderSubtle, shape)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = ingredientPhotoRes(name, category)),
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
        )
    }
}
