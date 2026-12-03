package com.sofraplan.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sofraplan.app.data.model.CuisineVibe
import com.sofraplan.app.data.model.SwipeDecision
import com.sofraplan.app.ui.components.EditorialCard
import com.sofraplan.app.ui.components.MetricPill
import com.sofraplan.app.ui.components.QuietStepHeader
import com.sofraplan.app.ui.components.SofraPrimaryButton
import com.sofraplan.app.ui.components.SofraSecondaryButton
import com.sofraplan.app.ui.motion.LocalMotionConfig
import com.sofraplan.app.ui.theme.LocalSofraPalette
import com.sofraplan.app.ui.theme.monoFigure
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CuisineSwipeScreen(
    stepNumber: Int,
    totalSteps: Int,
    decisions: Map<CuisineVibe, SwipeDecision>,
    canUndo: Boolean,
    onSwipe: (CuisineVibe, SwipeDecision) -> Unit,
    onSkipRemaining: (List<CuisineVibe>) -> Unit,
    onUpdateFromSummary: (CuisineVibe, SwipeDecision) -> Unit,
    onUndo: () -> Unit,
    onResetDeck: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current
    val allVibes = remember { CuisineVibe.entries }
    val remaining = remember(decisions) { allVibes.filter { it !in decisions } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        QuietStepHeader(
            stepNumber = stepNumber,
            totalSteps = totalSteps,
            title = "Nasıl bir hafta istersin?",
            subtitle = "Sevdiklerini sağa, istemediklerini sola, ara sıra istediklerini yukarı kaydır veya butonlara dokun.",
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedContent(
            targetState = remaining.isEmpty(),
            transitionSpec = { fadeIn(motion.softTween()) togetherWith fadeOut(motion.softTween()) },
            modifier = Modifier.weight(1f),
            label = "SwipeVsSummary"
        ) { finished ->
            val topVibe = remaining.firstOrNull()
            if (!finished && topVibe != null) {
                val nextVibe = remaining.getOrNull(1)
                SwipeDeckContent(
                    topVibe = topVibe,
                    nextVibe = nextVibe,
                    doneCount = decisions.size,
                    totalCount = allVibes.size,
                    canUndo = canUndo,
                    onSwipe = onSwipe,
                    onUndo = onUndo
                )
            } else {
                SwipeSummaryContent(
                    decisions = decisions,
                    onChangeDecision = onUpdateFromSummary,
                    onResetDeck = onResetDeck
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (remaining.isEmpty()) {
            SofraPrimaryButton(
                text = "Mutfak Ekipmanlarına Geç",
                onClick = onNext
            )
        } else {
            SofraSecondaryButton(
                text = "Kalanları Varsayılan Geç (${remaining.size})",
                onClick = { onSkipRemaining(remaining) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SwipeDeckContent(
    topVibe: CuisineVibe,
    nextVibe: CuisineVibe?,
    doneCount: Int,
    totalCount: Int,
    canUndo: Boolean,
    onSwipe: (CuisineVibe, SwipeDecision) -> Unit,
    onUndo: () -> Unit
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current
    val scope = rememberCoroutineScope()

    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    var isCommitting by remember { mutableStateOf(false) }

    LaunchedEffect(topVibe) {
        offsetX.snapTo(0f)
        offsetY.snapTo(0f)
        isCommitting = false
    }

    fun commitDecision(decision: SwipeDecision) {
        if (isCommitting) return
        isCommitting = true
        scope.launch {
            val targetX = when (decision) {
                SwipeDecision.LOVE -> 900f
                SwipeDecision.SKIP -> -900f
                SwipeDecision.LESS -> 0f
            }
            val targetY = if (decision == SwipeDecision.LESS) -750f else 80f
            launch { offsetX.animateTo(targetX, motion.softTween(190)) }
            offsetY.animateTo(targetY, motion.softTween(190))
            onSwipe(topVibe, decision)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${doneCount + 1} / $totalCount konsept",
                style = MaterialTheme.typography.labelMedium.monoFigure(),
                color = palette.inkSecondary
            )
            Text(
                text = "Sola Hayır | Yukarı Az | Sağa Evet",
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSecondary
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Alttaki bir sonraki kart (derinlik hissi için sakin önizleme)
            if (nextVibe != null) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(nextVibe.cardTintHex).copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, palette.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(310.dp)
                        .offset(y = 14.dp)
                ) {}
            }

            // Aktif kaydırılabilir kart
            val dragRotation = if (motion.reduceMotion) 0f else (offsetX.value / 35f).coerceIn(-12f, 12f)
            val loveAlpha = ((offsetX.value - 40f) / 180f).coerceIn(0f, 1f)
            val skipAlpha = ((-offsetX.value - 40f) / 180f).coerceIn(0f, 1f)
            val lessAlpha = ((-offsetY.value - 40f) / 150f).coerceIn(0f, 1f)

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(topVibe.cardTintHex),
                border = BorderStroke(1.5.dp, palette.borderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                    .graphicsLayer { rotationZ = dragRotation }
                    .pointerInput(topVibe) {
                        detectDragGestures(
                            onDragEnd = {
                                if (isCommitting) return@detectDragGestures
                                when {
                                    offsetX.value > 220f -> commitDecision(SwipeDecision.LOVE)
                                    offsetX.value < -220f -> commitDecision(SwipeDecision.SKIP)
                                    offsetY.value < -180f && abs(offsetX.value) < 180f -> commitDecision(SwipeDecision.LESS)
                                    else -> scope.launch {
                                        launch { offsetX.animateTo(0f, motion.snappySpring()) }
                                        offsetY.animateTo(0f, motion.snappySpring())
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    launch { offsetX.animateTo(0f, motion.snappySpring()) }
                                    offsetY.animateTo(0f, motion.snappySpring())
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (!isCommitting) {
                                    scope.launch {
                                        offsetX.snapTo(offsetX.value + dragAmount.x)
                                        offsetY.snapTo((offsetY.value + dragAmount.y).coerceAtMost(90f))
                                    }
                                }
                            }
                        )
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    // Damga rozetleri (yalnızca sürüklerken görünür)
                    if (loveAlpha > 0.05f) {
                        SwipeStamp(
                            text = "İSTİYORUM",
                            color = palette.sage,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .alpha(loveAlpha)
                        )
                    }
                    if (skipAlpha > 0.05f) {
                        SwipeStamp(
                            text = "İSTEMİYORUM",
                            color = palette.danger,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .alpha(skipAlpha)
                        )
                    }
                    if (lessAlpha > 0.05f) {
                        SwipeStamp(
                            text = "AZ SEVİYORUM",
                            color = palette.honey,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .alpha(lessAlpha)
                        )
                    }

                    Column(
                        modifier = Modifier.align(Alignment.CenterStart),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = topVibe.displayName,
                            style = MaterialTheme.typography.displaySmall,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = topVibe.subtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.inkSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        HorizontalDivider(color = palette.borderSubtle)
                        Text(
                            text = topVibe.highlights,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.inkPrimary
                        )
                    }
                }
            }
        }

        // Aksiyon Butonları: Geri Al + Sola (Hayır) + Az Seviyorum + Sağa (Evet)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Geri Al
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onUndo,
                    enabled = canUndo && !isCommitting,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (canUndo) palette.surface else palette.surfaceWell)
                        .border(1.dp, palette.borderSubtle, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "Geri Al",
                        tint = if (canUndo) palette.inkPrimary else palette.inkMuted
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Geri Al", style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
            }

            // İstemiyorum
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = { commitDecision(SwipeDecision.SKIP) },
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(palette.dangerSoft)
                        .border(1.dp, palette.danger.copy(alpha = 0.35f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "İstemiyorum",
                        tint = palette.danger,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("İstemem", style = MaterialTheme.typography.labelSmall, color = palette.danger)
            }

            // Az Seviyorum
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = { commitDecision(SwipeDecision.LESS) },
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(palette.honeySoft)
                        .border(1.dp, palette.honey.copy(alpha = 0.4f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ThumbDown,
                        contentDescription = "Az Seviyorum",
                        tint = palette.honey,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Az Severim", style = MaterialTheme.typography.labelSmall, color = palette.honey)
            }

            // İstiyorum
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = { commitDecision(SwipeDecision.LOVE) },
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(palette.sageSoft)
                        .border(1.dp, palette.sage.copy(alpha = 0.4f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ThumbUp,
                        contentDescription = "İstiyorum",
                        tint = palette.sage,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("İsterim", style = MaterialTheme.typography.labelSmall, color = palette.sage)
            }
        }
    }
}

@Composable
private fun SwipeStamp(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(2.dp, color)
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SwipeSummaryContent(
    decisions: Map<CuisineVibe, SwipeDecision>,
    onChangeDecision: (CuisineVibe, SwipeDecision) -> Unit,
    onResetDeck: () -> Unit
) {
    val palette = LocalSofraPalette.current
    val loved = CuisineVibe.entries.filter { decisions[it] == SwipeDecision.LOVE }
    val less = CuisineVibe.entries.filter { decisions[it] == SwipeDecision.LESS }
    val skipped = CuisineVibe.entries.filter { decisions[it] == SwipeDecision.SKIP }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Damak Zevki Özetin",
                style = MaterialTheme.typography.headlineSmall,
                color = palette.inkPrimary
            )
            SofraSecondaryButton(
                text = "Tekrar Kaydır",
                onClick = onResetDeck
            )
        }

        Text(
            text = "Bir etikete dokunarak tercihini (Çok -> Az -> İstemiyorum) hızlıca değiştirebilirsin.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.inkSecondary
        )

        DecisionGroupCard(
            title = "Çok İstiyorum (${loved.size})",
            subtitle = "Haftalık menünün ana ağırlığını bu mutfaklar oluşturacak",
            items = loved,
            chipContainer = palette.sageSoft,
            chipContent = palette.sage,
            onCycle = { vibe -> onChangeDecision(vibe, SwipeDecision.LESS) }
        )

        DecisionGroupCard(
            title = "Az Seviyorum / Ara Sıra (${less.size})",
            subtitle = "En sonda ve haftada en fazla 1-2 kez yer verilecek",
            items = less,
            chipContainer = palette.honeySoft,
            chipContent = palette.honey,
            onCycle = { vibe -> onChangeDecision(vibe, SwipeDecision.SKIP) }
        )

        DecisionGroupCard(
            title = "İstemiyorum (${skipped.size})",
            subtitle = "Bu hafta mümkün olduğunca hariç tutulacak",
            items = skipped,
            chipContainer = palette.dangerSoft,
            chipContent = palette.danger,
            onCycle = { vibe -> onChangeDecision(vibe, SwipeDecision.LOVE) }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DecisionGroupCard(
    title: String,
    subtitle: String,
    items: List<CuisineVibe>,
    chipContainer: Color,
    chipContent: Color,
    onCycle: (CuisineVibe) -> Unit
) {
    val palette = LocalSofraPalette.current
    EditorialCard {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
        Spacer(modifier = Modifier.height(10.dp))
        if (items.isEmpty()) {
            Text(
                text = "Bu grupta seçim yok",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkMuted
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items.forEach { vibe ->
                    FilterChip(
                        selected = true,
                        onClick = { onCycle(vibe) },
                        label = { Text(vibe.displayName) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = chipContainer,
                            selectedLabelColor = chipContent,
                            selectedLeadingIconColor = chipContent
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = true,
                            selectedBorderColor = chipContent.copy(alpha = 0.25f)
                        )
                    )
                }
            }
        }
    }
}
