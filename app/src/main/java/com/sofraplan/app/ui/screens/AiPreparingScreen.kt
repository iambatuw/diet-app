package com.sofraplan.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sofraplan.app.data.model.UserPreferences
import com.sofraplan.app.ui.components.EditorialRuledBand
import com.sofraplan.app.ui.components.SofraBrandMark
import com.sofraplan.app.ui.motion.AnimatedStrokeCheck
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

    val angle = if (motion.allowAmbientLoops) {
        val infiniteTransition = rememberInfiniteTransition(label = "PrepOrbit")
        val animatedAngle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "OrbitAngle"
        )
        animatedAngle
    } else {
        45f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (stage.coerceIn(0, 5) / 5f),
        animationSpec = motion.softTween(420),
        label = "PrepLinearProgress"
    )

    val enabledMealsCount = preferences.mealSlots.count { it.enabled }
    val stepsList = listOf(
        "Kalori ve Protein Hedefi" to "${preferences.dailyCalorieTarget} kcal, en az ${preferences.dailyProteinMinGrams} g",
        "Öğün Dengesi" to "$enabledMealsCount öğün, ${preferences.personCount} kişilik",
        "Market ve Bütçe" to "${preferences.market.displayName}, ${formatTl(preferences.weeklyBudgetTl)} ₺",
        "Ekipman ve Filtreler" to "${preferences.kitchenEquipment.size} ekipman, ${preferences.excludedTags.size + preferences.dislikedOrAllergies.size} kısıt",
        "Hafta #${preferences.weekCounter + 1} Menüsü" to "Haftalık tarifler ve alışveriş listesi"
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
                    sweepAngle = 120f,
                    useCenter = false,
                    style = Stroke(width = 10f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = palette.sage,
                    startAngle = angle + 180f,
                    sweepAngle = 80f,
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

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "SofraPlan Haftanı Hazırlıyor",
            style = MaterialTheme.typography.headlineMedium,
            color = palette.inkPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Sana özel haftalık menün uygulama tarafından hazırlanıyor.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.inkSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        LinearProgressIndicator(
            progress = { animatedProgress },
            color = palette.primary,
            trackColor = palette.borderSubtle,
            drawStopIndicator = {},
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
                        done -> palette.sageSoft.copy(alpha = 0.48f)
                        active -> palette.primarySoft.copy(alpha = 0.65f)
                        else -> Color.Transparent
                    },
                    animationSpec = motion.softTween(),
                    label = "PrepItemBg$idx"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (done) {
                        AnimatedStrokeCheck(
                            checked = true,
                            size = 28.dp,
                            checkedContainerColor = palette.sage
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (active) palette.primary else palette.surfaceWell),
                            contentAlignment = Alignment.Center
                        ) {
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
                            style = MaterialTheme.typography.titleMedium,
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
