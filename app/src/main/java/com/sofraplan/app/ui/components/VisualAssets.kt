package com.sofraplan.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sofraplan.app.data.model.DishVisualStyle
import com.sofraplan.app.data.model.KitchenEquipment
import com.sofraplan.app.data.model.TurkishMarket
import com.sofraplan.app.ui.theme.DisplayFontFamily

/**
 * SofraPlan özgün mimari marka arması:
 * Alt kısımda espresso seramik sofra çanağı, üstte güneş/ocak kubbesi
 * ve tepede taze adaçayı yaprağı formu (jenerik çatal-kaşık klişesi yok).
 */
@Composable
fun SofraBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Sıcak fildişi daire taban + ince taş çerçeve
        drawCircle(color = Color(0xFFFFEFE3), radius = w * 0.48f, center = Offset(w * 0.5f, h * 0.5f))
        drawCircle(
            color = Color(0xFFE6DACB),
            radius = w * 0.48f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = w * 0.03f)
        )

        // Üst sıcak turuncu güneş/ocak yarım dairesi
        drawArc(
            color = Color(0xFFF26419),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.25f, h * 0.23f),
            size = Size(w * 0.50f, h * 0.46f)
        )

        // Tepede ince adaçayı yeşili yaprak/buhar formu
        val leaf = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            cubicTo(w * 0.56f, h * 0.20f, w * 0.56f, h * 0.27f, w * 0.50f, h * 0.31f)
            cubicTo(w * 0.44f, h * 0.27f, w * 0.44f, h * 0.20f, w * 0.50f, h * 0.14f)
            close()
        }
        drawPath(leaf, color = Color(0xFF236E4E))

        // Alt espresso seramik kase gövdesi
        val bowl = Path().apply {
            moveTo(w * 0.18f, h * 0.53f)
            lineTo(w * 0.82f, h * 0.53f)
            cubicTo(w * 0.80f, h * 0.72f, w * 0.68f, h * 0.82f, w * 0.50f, h * 0.82f)
            cubicTo(w * 0.32f, h * 0.82f, w * 0.20f, h * 0.72f, w * 0.18f, h * 0.53f)
            close()
        }
        drawPath(bowl, color = Color(0xFF1C1917))

        // Kase içi ince porselen ışık çizgisi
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

@Composable
fun MarketEmblem(
    market: TurkishMarket,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp
) {
    val accent = Color(market.accentHex)
    val bg = Color(market.secondaryHex)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = market.badgeCode,
            color = accent,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (market.badgeCode.length >= 4) 11.sp else if (market.badgeCode.length == 3) 13.sp else 16.sp,
            letterSpacing = (-0.5).sp
        )
    }
}

@Composable
fun EquipmentIllustration(
    equipment: KitchenEquipment,
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    val strokeColor = if (selected) Color(0xFF1C1917) else Color(0xFF57534E)
    val accent = if (selected) Color(0xFFF26419) else Color(0xFFD6CEC2)
    val fillSoft = if (selected) Color(0xFFFFE5D4) else Color(0xFFF3ECE2)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.048f, cap = StrokeCap.Round)

        when (equipment) {
            KitchenEquipment.OCAK -> {
                // Ocak tablası + alev tacı
                drawRoundRect(
                    color = fillSoft,
                    topLeft = Offset(w * 0.14f, h * 0.56f),
                    size = Size(w * 0.72f, h * 0.26f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                drawRoundRect(
                    color = strokeColor,
                    topLeft = Offset(w * 0.14f, h * 0.56f),
                    size = Size(w * 0.72f, h * 0.26f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = stroke
                )
                // Izgara çizgisi
                drawLine(strokeColor, Offset(w * 0.20f, h * 0.48f), Offset(w * 0.80f, h * 0.48f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
                // 3 Alev dili
                val flameXs = listOf(0.34f, 0.50f, 0.66f)
                flameXs.forEachIndexed { idx, fx ->
                    val peak = if (idx == 1) 0.20f else 0.26f
                    val path = Path().apply {
                        moveTo(w * (fx - 0.06f), h * 0.45f)
                        quadraticTo(w * fx, h * peak, w * (fx + 0.06f), h * 0.45f)
                        close()
                    }
                    drawPath(path, color = accent)
                }
                // Düğmeler
                drawCircle(strokeColor, radius = w * 0.04f, center = Offset(w * 0.30f, h * 0.69f))
                drawCircle(accent, radius = w * 0.04f, center = Offset(w * 0.50f, h * 0.69f))
                drawCircle(strokeColor, radius = w * 0.04f, center = Offset(w * 0.70f, h * 0.69f))
            }

            KitchenEquipment.FIRIN -> {
                drawRoundRect(
                    color = fillSoft,
                    topLeft = Offset(w * 0.15f, h * 0.16f),
                    size = Size(w * 0.70f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                )
                drawRoundRect(
                    color = strokeColor,
                    topLeft = Offset(w * 0.15f, h * 0.16f),
                    size = Size(w * 0.70f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                    style = stroke
                )
                // Fırın camı
                drawRoundRect(
                    color = accent.copy(alpha = 0.28f),
                    topLeft = Offset(w * 0.24f, h * 0.36f),
                    size = Size(w * 0.52f, h * 0.36f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                drawRoundRect(
                    color = strokeColor,
                    topLeft = Offset(w * 0.24f, h * 0.36f),
                    size = Size(w * 0.52f, h * 0.36f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                    style = Stroke(width = w * 0.036f)
                )
                // Isı dalgası & düğmeler
                drawLine(accent, Offset(w * 0.32f, h * 0.56f), Offset(w * 0.68f, h * 0.56f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
                drawCircle(strokeColor, radius = w * 0.035f, center = Offset(w * 0.30f, h * 0.26f))
                drawCircle(accent, radius = w * 0.035f, center = Offset(w * 0.50f, h * 0.26f))
                drawCircle(strokeColor, radius = w * 0.035f, center = Offset(w * 0.70f, h * 0.26f))
            }

            KitchenEquipment.IZGARA -> {
                // Döküm ızgara tava + sap
                drawRoundRect(
                    color = fillSoft,
                    topLeft = Offset(w * 0.16f, h * 0.24f),
                    size = Size(w * 0.56f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                )
                drawRoundRect(
                    color = strokeColor,
                    topLeft = Offset(w * 0.16f, h * 0.24f),
                    size = Size(w * 0.56f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                    style = stroke
                )
                // Sap
                drawLine(strokeColor, Offset(w * 0.72f, h * 0.50f), Offset(w * 0.90f, h * 0.50f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                // Izgara şeritleri
                listOf(0.33f, 0.44f, 0.55f).forEach { x ->
                    drawLine(accent, Offset(w * x, h * 0.33f), Offset(w * x, h * 0.67f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
                }
            }

            KitchenEquipment.RONDO -> {
                // Blender haznesi + taban
                val jar = Path().apply {
                    moveTo(w * 0.30f, h * 0.20f)
                    lineTo(w * 0.70f, h * 0.20f)
                    lineTo(w * 0.63f, h * 0.60f)
                    lineTo(w * 0.37f, h * 0.60f)
                    close()
                }
                drawPath(jar, color = fillSoft)
                drawPath(jar, color = strokeColor, style = stroke)
                // Kapak
                drawLine(accent, Offset(w * 0.28f, h * 0.20f), Offset(w * 0.72f, h * 0.20f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                // Bıçak simgesi
                drawLine(accent, Offset(w * 0.41f, h * 0.50f), Offset(w * 0.59f, h * 0.44f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
                drawLine(accent, Offset(w * 0.41f, h * 0.44f), Offset(w * 0.59f, h * 0.50f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
                // Gövde tabanı
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(w * 0.31f, h * 0.60f),
                    size = Size(w * 0.38f, h * 0.22f),
                    cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
                )
            }

            KitchenEquipment.MIKRODALGA -> {
                drawRoundRect(
                    color = fillSoft,
                    topLeft = Offset(w * 0.12f, h * 0.25f),
                    size = Size(w * 0.76f, h * 0.50f),
                    cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
                )
                drawRoundRect(
                    color = strokeColor,
                    topLeft = Offset(w * 0.12f, h * 0.25f),
                    size = Size(w * 0.76f, h * 0.50f),
                    cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
                    style = stroke
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.19f, h * 0.34f),
                    size = Size(w * 0.44f, h * 0.32f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )
                drawRoundRect(
                    color = strokeColor,
                    topLeft = Offset(w * 0.19f, h * 0.34f),
                    size = Size(w * 0.44f, h * 0.32f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                    style = Stroke(width = w * 0.032f)
                )
                // Dalga çizgisi
                drawLine(accent, Offset(w * 0.27f, h * 0.50f), Offset(w * 0.55f, h * 0.50f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
                drawCircle(accent, radius = w * 0.045f, center = Offset(w * 0.75f, h * 0.43f))
                drawCircle(strokeColor, radius = w * 0.035f, center = Offset(w * 0.75f, h * 0.58f))
            }

            KitchenEquipment.AIRFRYER -> {
                // Modern yuvarlak gövde + sepet kulpu
                drawRoundRect(
                    color = fillSoft,
                    topLeft = Offset(w * 0.22f, h * 0.15f),
                    size = Size(w * 0.56f, h * 0.70f),
                    cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
                )
                drawRoundRect(
                    color = strokeColor,
                    topLeft = Offset(w * 0.22f, h * 0.15f),
                    size = Size(w * 0.56f, h * 0.70f),
                    cornerRadius = CornerRadius(w * 0.20f, w * 0.20f),
                    style = stroke
                )
                // Sepet çizgisi ve kulp
                drawLine(strokeColor, Offset(w * 0.24f, h * 0.52f), Offset(w * 0.76f, h * 0.52f), strokeWidth = w * 0.04f)
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(w * 0.43f, h * 0.60f),
                    size = Size(w * 0.14f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )
                // Üst sıcak hava halkası
                drawCircle(accent, radius = w * 0.09f, center = Offset(w * 0.50f, h * 0.34f), style = Stroke(width = w * 0.04f))
            }

            KitchenEquipment.TOST_MAKINESI -> {
                drawRoundRect(
                    color = fillSoft,
                    topLeft = Offset(w * 0.16f, h * 0.28f),
                    size = Size(w * 0.68f, h * 0.44f),
                    cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
                )
                drawRoundRect(
                    color = strokeColor,
                    topLeft = Offset(w * 0.16f, h * 0.28f),
                    size = Size(w * 0.68f, h * 0.44f),
                    cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
                    style = stroke
                )
                drawLine(accent, Offset(w * 0.14f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                drawLine(strokeColor, Offset(w * 0.36f, h * 0.72f), Offset(w * 0.64f, h * 0.82f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
            }

            KitchenEquipment.DUDUKLU -> {
                // Tencere gövde
                drawRoundRect(
                    color = fillSoft,
                    topLeft = Offset(w * 0.22f, h * 0.36f),
                    size = Size(w * 0.56f, h * 0.44f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                )
                drawRoundRect(
                    color = strokeColor,
                    topLeft = Offset(w * 0.22f, h * 0.36f),
                    size = Size(w * 0.56f, h * 0.44f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                    style = stroke
                )
                // Kapak & Düdük valf
                drawLine(strokeColor, Offset(w * 0.16f, h * 0.36f), Offset(w * 0.84f, h * 0.36f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(w * 0.44f, h * 0.20f),
                    size = Size(w * 0.12f, h * 0.15f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                // Buhar çizgisi
                drawLine(accent, Offset(w * 0.50f, h * 0.10f), Offset(w * 0.50f, h * 0.16f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
fun DishArtwork(
    style: DishVisualStyle,
    primaryHex: Long,
    accentHex: Long,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp
) {
    val primary = Color(primaryHex)
    val accent = Color(accentHex)
    val plateBg = Color(0xFFFFF8EE)
    val plateRim = Color(0xFFE7DDD0)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w * 0.5f, h * 0.5f)

        // Dış tabak
        drawCircle(color = plateBg, radius = w * 0.46f, center = center)
        drawCircle(color = plateRim, radius = w * 0.46f, center = center, style = Stroke(width = w * 0.03f))
        drawCircle(color = Color.White, radius = w * 0.37f, center = center)

        when (style) {
            DishVisualStyle.BOWL_PROTEIN -> {
                drawArc(
                    color = primary.copy(alpha = 0.85f),
                    startAngle = 140f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.18f, h * 0.18f),
                    size = Size(w * 0.64f, h * 0.64f)
                )
                drawCircle(color = accent, radius = w * 0.12f, center = Offset(w * 0.62f, h * 0.44f))
                drawCircle(color = Color(0xFFF6D58E), radius = w * 0.10f, center = Offset(w * 0.56f, h * 0.62f))
            }

            DishVisualStyle.PASTA_SAUCE -> {
                // Makarna sarmalı + salça sosu
                drawCircle(color = Color(0xFFF3C677), radius = w * 0.28f, center = center)
                drawCircle(color = Color(0xFFD99B26), radius = w * 0.21f, center = center, style = Stroke(width = w * 0.04f))
                drawCircle(color = primary, radius = w * 0.15f, center = Offset(w * 0.48f, h * 0.48f))
                drawCircle(color = accent, radius = w * 0.055f, center = Offset(w * 0.58f, h * 0.39f))
            }

            DishVisualStyle.STIR_FRY_WOK -> {
                drawCircle(color = Color(0xFFF7E5C8), radius = w * 0.29f, center = center)
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(w * 0.30f, h * 0.34f),
                    size = Size(w * 0.18f, h * 0.13f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )
                drawRoundRect(
                    color = primary.copy(alpha = 0.85f),
                    topLeft = Offset(w * 0.52f, h * 0.48f),
                    size = Size(w * 0.18f, h * 0.13f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )
                drawCircle(color = accent, radius = w * 0.07f, center = Offset(w * 0.62f, h * 0.36f))
                drawCircle(color = Color(0xFF1C1917), radius = w * 0.02f, center = Offset(w * 0.46f, h * 0.60f))
            }

            DishVisualStyle.BREAKFAST_PLATE -> {
                // Peynir, zeytin, domates & yeşillik
                drawRoundRect(
                    color = Color(0xFFFDF3D7),
                    topLeft = Offset(w * 0.26f, h * 0.32f),
                    size = Size(w * 0.24f, h * 0.20f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                drawCircle(color = primary, radius = w * 0.10f, center = Offset(w * 0.64f, h * 0.44f))
                drawCircle(color = accent, radius = w * 0.08f, center = Offset(w * 0.46f, h * 0.64f))
                drawCircle(color = Color(0xFF2D2A26), radius = w * 0.045f, center = Offset(w * 0.65f, h * 0.63f))
            }

            DishVisualStyle.OMELET_PAN -> {
                drawCircle(color = Color(0xFF2C2926), radius = w * 0.37f, center = center)
                drawCircle(color = primary.copy(alpha = 0.85f), radius = w * 0.30f, center = center)
                drawCircle(color = accent, radius = w * 0.11f, center = Offset(w * 0.44f, h * 0.46f))
                drawCircle(color = Color.White, radius = w * 0.09f, center = Offset(w * 0.60f, h * 0.56f))
            }

            DishVisualStyle.SOUP_STEW -> {
                drawCircle(color = Color(0xFFEAE0D5), radius = w * 0.35f, center = center)
                drawCircle(color = primary, radius = w * 0.28f, center = center)
                drawCircle(color = accent, radius = w * 0.06f, center = Offset(w * 0.44f, h * 0.45f))
                drawCircle(color = Color(0xFFFFF8E7), radius = w * 0.05f, center = Offset(w * 0.58f, h * 0.53f))
            }

            DishVisualStyle.GRILL_AIRFRYER -> {
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(w * 0.26f, h * 0.30f),
                    size = Size(w * 0.48f, h * 0.24f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                )
                // Izgara çizgileri
                drawLine(Color(0xFF5A250B), Offset(w * 0.36f, h * 0.32f), Offset(w * 0.36f, h * 0.52f), strokeWidth = w * 0.025f)
                drawLine(Color(0xFF5A250B), Offset(w * 0.50f, h * 0.32f), Offset(w * 0.50f, h * 0.52f), strokeWidth = w * 0.025f)
                drawLine(Color(0xFF5A250B), Offset(w * 0.64f, h * 0.32f), Offset(w * 0.64f, h * 0.52f), strokeWidth = w * 0.025f)
                // Yan garnitür
                drawCircle(color = accent, radius = w * 0.09f, center = Offset(w * 0.39f, h * 0.66f))
                drawCircle(color = Color(0xFFF3C677), radius = w * 0.08f, center = Offset(w * 0.60f, h * 0.66f))
            }

            DishVisualStyle.WRAP_TACOS -> {
                drawRoundRect(
                    color = Color(0xFFE6C280),
                    topLeft = Offset(w * 0.22f, h * 0.34f),
                    size = Size(w * 0.56f, h * 0.32f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                )
                drawCircle(color = primary, radius = w * 0.11f, center = Offset(w * 0.34f, h * 0.46f))
                drawCircle(color = accent, radius = w * 0.09f, center = Offset(w * 0.64f, h * 0.52f))
            }

            DishVisualStyle.SALAD_FRESH -> {
                drawCircle(color = Color(0xFF9ED5A8), radius = w * 0.30f, center = center)
                drawCircle(color = primary, radius = w * 0.11f, center = Offset(w * 0.42f, h * 0.42f))
                drawCircle(color = accent, radius = w * 0.09f, center = Offset(w * 0.60f, h * 0.56f))
                drawCircle(color = Color(0xFFFFF8E7), radius = w * 0.07f, center = Offset(w * 0.58f, h * 0.38f))
            }

            DishVisualStyle.DESSERT_SNACK -> {
                drawCircle(color = accent.copy(alpha = 0.85f), radius = w * 0.28f, center = center)
                drawCircle(color = primary, radius = w * 0.18f, center = center)
                drawCircle(color = Color(0xFFFFFBF5), radius = w * 0.06f, center = Offset(w * 0.45f, h * 0.44f))
            }
        }
    }
}
