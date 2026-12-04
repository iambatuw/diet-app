package com.sofraplan.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sofraplan.app.data.model.CuisineVibe
import com.sofraplan.app.data.model.SwipeDecision
import com.sofraplan.app.ui.components.EditorialCard
import com.sofraplan.app.ui.components.MetricPill
import com.sofraplan.app.ui.components.QuietStepHeader
import com.sofraplan.app.ui.components.SofraPrimaryButton
import com.sofraplan.app.ui.components.SofraSecondaryButton
import com.sofraplan.app.ui.components.cuisineVibeGallery
import com.sofraplan.app.ui.motion.AnimatedSegmentedBar
import com.sofraplan.app.ui.motion.LocalMotionConfig
import com.sofraplan.app.ui.motion.staggeredReveal
import com.sofraplan.app.ui.theme.LocalSofraPalette
import com.sofraplan.app.ui.theme.monoFigure
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class CuisinePickerMode(val label: String) {
    CARDS("Kartlarla Seç"),
    LIST("Tüm Liste")
}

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
    onNext: () -> Unit,
    onReturnToPlan: (() -> Unit)? = null
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current
    val allVibes = remember { CuisineVibe.entries }
    val remaining = remember(decisions) { allVibes.filter { it !in decisions } }
    var pickerMode by rememberSaveable { mutableStateOf(CuisinePickerMode.CARDS) }

    val showSummary = remaining.isEmpty() || pickerMode == CuisinePickerMode.LIST

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        QuietStepHeader(
            stepNumber = stepNumber,
            totalSteps = totalSteps,
            title = "Mutfak ve lezzet tercihlerin",
            subtitle = if (showSummary) {
                "Menünde görmek istediğin mutfakları doğrudan seçebilirsin."
            } else {
                "İstemediğini sola, beğendiğini sağa kaydır."
            },
            onBack = onBack,
            onReturnToPlan = onReturnToPlan
        )

        if (remaining.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            AnimatedSegmentedBar(
                options = CuisinePickerMode.entries,
                selectedIndex = CuisinePickerMode.entries.indexOf(pickerMode),
                labelProvider = { it.label },
                onSelect = { _, picked -> pickerMode = picked },
                activeColor = palette.primary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        AnimatedContent(
            targetState = showSummary,
            transitionSpec = { fadeIn(motion.softTween()) togetherWith fadeOut(motion.softTween()) },
            modifier = Modifier.weight(1f),
            label = "SwipeVsSummary"
        ) { inSummary ->
            val topVibe = remaining.firstOrNull()
            if (!inSummary && topVibe != null) {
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
                    allCompleted = remaining.isEmpty(),
                    onChangeDecision = onUpdateFromSummary,
                    onResetDeck = {
                        onResetDeck()
                        pickerMode = CuisinePickerMode.CARDS
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (remaining.isEmpty()) {
            SofraPrimaryButton(
                text = "Mutfak Ekipmanlarına Geç",
                onClick = onNext
            )
        } else if (pickerMode == CuisinePickerMode.LIST) {
            SofraPrimaryButton(
                text = "Seçilenlerle Devam Et (${remaining.size} mutfak 'Ara Sıra')",
                onClick = {
                    onSkipRemaining(remaining)
                    onNext()
                }
            )
        } else {
            SofraSecondaryButton(
                text = "Atla — Kalan ${remaining.size} Mutfağı 'Ara Sıra' Yap",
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
    var isCommitting by remember { mutableStateOf(false) }

    val gallery = remember(topVibe) { cuisineVibeGallery(topVibe) }
    var photoIndex by remember(topVibe) { mutableIntStateOf(doneCount % gallery.size) }

    LaunchedEffect(topVibe) {
        offsetX.snapTo(0f)
        isCommitting = false
        if (motion.allowAmbientLoops && gallery.size > 1) {
            while (true) {
                delay(3200L)
                photoIndex = (photoIndex + 1) % gallery.size
            }
        }
    }

    fun commitDecision(decision: SwipeDecision) {
        if (isCommitting) return
        isCommitting = true
        scope.launch {
            val targetX = when (decision) {
                SwipeDecision.LOVE -> 960f
                SwipeDecision.SKIP -> -960f
                SwipeDecision.LESS -> 960f
            }
            offsetX.animateTo(targetX, motion.softTween(190))
            onSwipe(topVibe, decision)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Üst ilerleme şeridi + sayaç + Geri Al
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (i in 0 until totalCount) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                when {
                                    i < doneCount -> palette.sage
                                    i == doneCount -> palette.primary
                                    else -> palette.borderSubtle
                                }
                            )
                    )
                }
            }
            Text(
                text = "${doneCount + 1}/$totalCount",
                style = MaterialTheme.typography.labelMedium.monoFigure(),
                color = palette.inkSecondary
            )
            if (canUndo) {
                Surface(
                    color = palette.surface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, palette.borderSubtle),
                    modifier = Modifier
                        .heightIn(min = 36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !isCommitting, onClick = onUndo)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Geri Al",
                            tint = palette.inkPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Geri Al",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Açık yön ipucu şeridi (sadece 2 yön: Sola İstemiyorum / Sağa İstiyorum)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = palette.danger,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Sola: İstemiyorum",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.danger
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Sağa: İstiyorum",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.sage
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = palette.sage,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        val loveAlpha = ((offsetX.value - 32f) / 170f).coerceIn(0f, 1f)
        val skipAlpha = ((-offsetX.value - 32f) / 170f).coerceIn(0f, 1f)
        val dragFactor = (abs(offsetX.value) / 240f).coerceIn(0f, 1f)

        val activeBorderColor by animateColorAsState(
            targetValue = when {
                loveAlpha > 0.15f -> palette.sage
                skipAlpha > 0.15f -> palette.danger
                else -> palette.borderSubtle
            },
            animationSpec = motion.softTween(120),
            label = "SwipeCardBorder"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            if (nextVibe != null) {
                val backScale = 0.94f + (0.05f * dragFactor)
                val backY = (12f * (1f - dragFactor)).roundToInt()
                val nextPhoto = remember(nextVibe) { cuisineVibeGallery(nextVibe).first() }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(344.dp)
                        .offset { IntOffset(0, backY.dp.roundToPx()) }
                        .graphicsLayer {
                            scaleX = backScale
                            scaleY = backScale
                            alpha = 0.70f + (0.22f * dragFactor)
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = nextPhoto),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .alpha(0.45f)
                        )
                    }
                }
            }

            val dragRotation = if (motion.reduceMotion) 0f else (offsetX.value / 32f).coerceIn(-11f, 11f)
            val subtleDropY = (abs(offsetX.value) * 0.08f).coerceAtMost(28f)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = palette.surface,
                border = BorderStroke(if (dragFactor > 0.15f) 2.dp else 1.5.dp, activeBorderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(348.dp)
                    .offset { IntOffset(offsetX.value.roundToInt(), subtleDropY.roundToInt()) }
                    .graphicsLayer { rotationZ = dragRotation }
                    .pointerInput(topVibe) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (isCommitting) return@detectHorizontalDragGestures
                                when {
                                    offsetX.value > 190f -> commitDecision(SwipeDecision.LOVE)
                                    offsetX.value < -190f -> commitDecision(SwipeDecision.SKIP)
                                    else -> scope.launch {
                                        offsetX.animateTo(0f, motion.snappySpring())
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    offsetX.animateTo(0f, motion.snappySpring())
                                }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                if (!isCommitting) {
                                    scope.launch {
                                        offsetX.snapTo(offsetX.value + dragAmount)
                                    }
                                }
                            }
                        )
                    }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = gallery[photoIndex % gallery.size],
                        transitionSpec = { fadeIn(motion.softTween(400)) togetherWith fadeOut(motion.softTween(400)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(225.dp)
                            .align(Alignment.TopCenter),
                        label = "CuisineCardPhoto"
                    ) { drawableId ->
                        Image(
                            painter = painterResource(id = drawableId),
                            contentDescription = topVibe.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(232.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x18000000),
                                        Color.Transparent,
                                        Color(topVibe.cardTintHex).copy(alpha = 0.88f),
                                        Color(topVibe.cardTintHex)
                                    )
                                )
                            )
                    )

                    if (loveAlpha > 0.02f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(palette.sage.copy(alpha = 0.14f * loveAlpha))
                        )
                    }
                    if (skipAlpha > 0.02f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(palette.danger.copy(alpha = 0.14f * skipAlpha))
                        )
                    }

                    // Alt bilgi gövdesi
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .padding(top = 180.dp)
                            .background(Color(topVibe.cardTintHex))
                            .padding(horizontal = 22.dp, vertical = 16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = topVibe.displayName,
                                style = MaterialTheme.typography.displaySmall,
                                color = palette.inkPrimary
                            )
                            Text(
                                text = topVibe.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.inkSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = topVibe.highlights,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.primaryPressed,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Sağ alt foto değiştirici (damgalarla çakışmaz)
                    if (gallery.size > 1) {
                        Surface(
                            color = palette.surface.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 138.dp, end = 14.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { photoIndex = (photoIndex + 1) % gallery.size }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Farklı tabak gör",
                                    tint = palette.inkPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${(photoIndex % gallery.size) + 1}/${gallery.size}",
                                    style = MaterialTheme.typography.labelSmall.monoFigure(),
                                    color = palette.inkPrimary
                                )
                            }
                        }
                    }

                    // Net sürükleme damgaları (Sağa = İSTİYORUM sol üstte, Sola = İSTEMİYORUM sağ üstte)
                    if (loveAlpha > 0.05f) {
                        SwipeStamp(
                            text = "İSTİYORUM",
                            color = palette.sage,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(18.dp)
                                .graphicsLayer { rotationZ = -8f }
                                .alpha(loveAlpha)
                        )
                    }
                    if (skipAlpha > 0.05f) {
                        SwipeStamp(
                            text = "İSTEMİYORUM",
                            color = palette.danger,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(18.dp)
                                .graphicsLayer { rotationZ = 8f }
                                .alpha(skipAlpha)
                        )
                    }
                }
            }
        }

        // Alt Kontrol Butonları: Yalnızca İKİ açık, etiketli seçim butonu (kafa karıştıran orta buton yok)
        val loveBtnScale by animateFloatAsState(1f + loveAlpha * 0.06f, label = "LoveScale")
        val skipBtnScale by animateFloatAsState(1f + skipAlpha * 0.06f, label = "SkipScale")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.dangerSoft,
                border = BorderStroke(1.5.dp, palette.danger.copy(alpha = 0.45f)),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .graphicsLayer { scaleX = skipBtnScale; scaleY = skipBtnScale }
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = !isCommitting) { commitDecision(SwipeDecision.SKIP) }
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = palette.danger,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "İstemiyorum",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.danger
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.sageSoft,
                border = BorderStroke(1.5.dp, palette.sage.copy(alpha = 0.50f)),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .graphicsLayer { scaleX = loveBtnScale; scaleY = loveBtnScale }
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = !isCommitting) { commitDecision(SwipeDecision.LOVE) }
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = palette.sage,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "İstiyorum",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.sage
                    )
                }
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
        color = Color.White.copy(alpha = 0.94f),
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
    allCompleted: Boolean,
    onChangeDecision: (CuisineVibe, SwipeDecision) -> Unit,
    onResetDeck: () -> Unit
) {
    val palette = LocalSofraPalette.current
    val orderedVibes = remember(decisions, allCompleted) {
        if (!allCompleted) {
            CuisineVibe.entries
        } else {
            val rank = mapOf(SwipeDecision.LOVE to 0, SwipeDecision.LESS to 1, SwipeDecision.SKIP to 2)
            CuisineVibe.entries.sortedBy { rank[decisions[it] ?: SwipeDecision.LESS] ?: 1 }
        }
    }
    val loveCount = orderedVibes.count { decisions[it] == SwipeDecision.LOVE }
    val lessCount = orderedVibes.count { decisions[it] == SwipeDecision.LESS }
    val skipCount = orderedVibes.count { decisions[it] == SwipeDecision.SKIP }
    val pendingCount = orderedVibes.count { decisions[it] == null }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EditorialCard(contentPadding = PaddingValues(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "Haftalık Dağılımın",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MetricPill("İstiyorum $loveCount", palette.sageSoft, palette.sage, useMono = true)
                        MetricPill("Ara Sıra $lessCount", palette.honeySoft, palette.honey, useMono = true)
                        if (skipCount > 0) {
                            MetricPill("İstemiyorum $skipCount", palette.dangerSoft, palette.danger, useMono = true)
                        }
                        if (pendingCount > 0) {
                            MetricPill("Seçilmedi $pendingCount", palette.surfaceWell, palette.inkSecondary, useMono = true)
                        }
                    }
                }
                if (decisions.isNotEmpty()) {
                    SofraSecondaryButton(
                        text = "Sıfırla",
                        onClick = onResetDeck
                    )
                }
            }

            if (loveCount + lessCount + skipCount > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceWell),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (loveCount > 0) {
                        Box(modifier = Modifier.weight(loveCount.toFloat()).fillMaxHeight().background(palette.sage))
                    }
                    if (lessCount > 0) {
                        Box(modifier = Modifier.weight(lessCount.toFloat()).fillMaxHeight().background(palette.honey))
                    }
                    if (skipCount > 0) {
                        Box(modifier = Modifier.weight(skipCount.toFloat()).fillMaxHeight().background(palette.danger.copy(alpha = 0.65f)))
                    }
                }
            }
        }

        orderedVibes.forEachIndexed { idx, vibe ->
            val currentDecision = decisions[vibe]
            val photoId = remember(vibe) { cuisineVibeGallery(vibe).first() }
            val decisionOptions = listOf(SwipeDecision.LOVE, SwipeDecision.LESS, SwipeDecision.SKIP)

            EditorialCard(
                modifier = Modifier.staggeredReveal(idx, key = vibe),
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = photoId),
                        contentDescription = vibe.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, palette.borderSubtle, RoundedCornerShape(12.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = vibe.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = vibe.highlights,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (currentDecision == null) {
                        MetricPill(
                            label = "Seçilmedi",
                            containerColor = palette.surfaceWell,
                            contentColor = palette.inkMuted
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    decisionOptions.forEach { option ->
                        val isPicked = currentDecision == option
                        val optionColor = when (option) {
                            SwipeDecision.LOVE -> palette.sage
                            SwipeDecision.LESS -> palette.honey
                            SwipeDecision.SKIP -> palette.danger
                        }
                        val optionSoft = when (option) {
                            SwipeDecision.LOVE -> palette.sageSoft
                            SwipeDecision.LESS -> palette.honeySoft
                            SwipeDecision.SKIP -> palette.dangerSoft
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isPicked) optionSoft else palette.surfaceWell,
                            border = BorderStroke(
                                width = if (isPicked) 1.5.dp else 1.dp,
                                color = if (isPicked) optionColor else palette.borderSubtle
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onChangeDecision(vibe, option) }
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = option.displayName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isPicked) optionColor else palette.inkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
