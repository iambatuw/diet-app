package com.sofraplan.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.sofraplan.app.data.model.UserPreferences
import com.sofraplan.app.ui.components.EditorialRuledBand
import com.sofraplan.app.ui.components.MetricPill
import com.sofraplan.app.ui.components.SofraBrandMark
import com.sofraplan.app.ui.motion.LocalMotionConfig
import com.sofraplan.app.ui.theme.LocalSofraPalette
import com.sofraplan.app.ui.theme.monoFigure

@Composable
fun AiPreparingScreen(
    preferences: UserPreferences,
    stage: Int
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current

    // Pil tasarrufu veya arka plan durumunda sonsuz döngü tamamen durur
    val angle = if (motion.allowAmbientLoops) {
        val infiniteTransition = rememberInfiniteTransition(label = "PrepOrbit")
        val animatedAngle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "OrbitAngle"
        )
        animatedAngle
    } else {
        45f
    }

    val enabledMealsCount = preferences.mealSlots.count { it.enabled }
    val stepsList = listOf(
        "Hedef & Protein Alt Limiti" to "${preferences.dailyCalorieTarget} kcal, en az ${preferences.dailyProteinMinGrams} g protein",
        "Öğün & Sıcak/Soğuk Dengesi" to "$enabledMealsCount öğün, ${preferences.personCount} kişilik porsiyonlama",
        "Market & Haftalık Bütçe" to "${preferences.market.displayName}, ${preferences.weeklyBudgetTl} ₺ bütçe sınırı",
        "Mutfak Ekipmanları & Alerjenler" to "${preferences.kitchenEquipment.size} ekipman, ${preferences.excludedTags.size + preferences.dislikedOrAllergies.size} filtre",
        "Hafta #${preferences.weekCounter + 1} Özgün Menü" to "Önceki haftadan farklı tariflerle plan tamamlanıyor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(132.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = palette.primarySoft,
                    radius = size.minDimension * 0.45f
                )
                drawArc(
                    color = palette.primary,
                    startAngle = angle,
                    sweepAngle = 110f,
                    useCenter = false,
                    style = Stroke(width = 10f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = palette.sage,
                    startAngle = angle + 180f,
                    sweepAngle = 70f,
                    useCenter = false,
                    style = Stroke(width = 8f, cap = StrokeCap.Round)
                )
            }
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(palette.surface),
                contentAlignment = Alignment.Center
            ) {
                SofraBrandMark(size = 44.dp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Yapay Zeka Haftanı Hazırlıyor",
            style = MaterialTheme.typography.headlineMedium,
            color = palette.inkPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Her hafta farklı tariflerle bütçene ve protein hedefine göre dengeleniyor.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.inkSecondary
        )

        if (motion.reduceMotion) {
            Spacer(modifier = Modifier.height(10.dp))
            MetricPill(
                label = "Pil Dostu Animasyon Aktif",
                containerColor = palette.sageSoft,
                contentColor = palette.sage
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        LinearProgressIndicator(
            progress = { (stage.coerceIn(0, 5) / 5f) },
            color = palette.primary,
            trackColor = palette.borderSubtle,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.height(22.dp))

        EditorialRuledBand(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = palette.surface
        ) {
            stepsList.forEachIndexed { idx, (label, detail) ->
                if (idx > 0) {
                    HorizontalDivider(color = palette.borderSubtle)
                }
                val done = stage > idx
                val active = stage == idx
                val rowBg by animateColorAsState(
                    targetValue = when {
                        done -> palette.sageSoft.copy(alpha = 0.45f)
                        active -> palette.primarySoft.copy(alpha = 0.65f)
                        else -> Color.Transparent
                    },
                    animationSpec = motion.softTween(),
                    label = "PrepItemBg"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    done -> palette.sage
                                    active -> palette.primary
                                    else -> palette.surfaceWell
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (done) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelSmall.monoFigure(),
                                color = if (active) Color.White else palette.inkMuted
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.bodySmall.monoFigure(),
                            color = palette.inkSecondary
                        )
                    }
                }
            }
        }
    }
}
