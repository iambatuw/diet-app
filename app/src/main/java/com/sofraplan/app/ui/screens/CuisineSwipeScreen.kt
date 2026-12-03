package com.sofraplan.app.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
            subtitle = if (remaining.isEmpty()) "Menü ağırlığını aşağıdan düzenleyebilirsin." else "Beğendiklerini sağa, istemediklerini sola kaydır.",
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(14.dp))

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

    // Kart üzerindeki yemek fotoğrafı her konseptte ve her döngüde değişebilir
    val gallery = remember(topVibe) { cuisineVibeGallery(topVibe) }
    var photoIndex by remember(topVibe) { mutableIntStateOf(doneCount % gallery.size) }

    LaunchedEffect(topVibe) {
        offsetX.snapTo(0f)
        offsetY.snapTo(0f)
        isCommitting = false
        if (motion.allowAmbientLoops && gallery.size > 1) {
            while (true) {
                delay(2800L)
                photoIndex = (photoIndex + 1) % gallery.size
            }
        }
    }

    fun commitDecision(decision: SwipeDecision) {
        if (isCommitting) return
        isCommitting = true
        scope.launch {
            val targetX = when (decision) {
                SwipeDecision.LOVE -> 920f
                SwipeDecision.SKIP -> -920f
                SwipeDecision.LESS -> 0f
            }
            val targetY = if (decision == SwipeDecision.LESS) -780f else 80f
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
        // Sadece sade ilerleme noktaları + kompakt sayaç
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
        }

        val loveAlpha = ((offsetX.value - 36f) / 180f).coerceIn(0f, 1f)
        val skipAlpha = ((-offsetX.value - 36f) / 180f).coerceIn(0f, 1f)
        val lessAlpha = ((-offsetY.value - 36f) / 150f).coerceIn(0f, 1f)
        val dragFactor = (maxOf(abs(offsetX.value) / 240f, abs(offsetY.value) / 200f)).coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            // Alttaki bir sonraki kart (yemek fotoğrafıyla derinlik ölçeklemesi)
            if (nextVibe != null) {
                val backScale = 0.93f + (0.05f * dragFactor)
                val backY = (14f * (1f - dragFactor)).roundToInt()
                val nextPhoto = remember(nextVibe) { cuisineVibeGallery(nextVibe).first() }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(356.dp)
                        .offset { IntOffset(0, backY.dp.roundToPx()) }
                        .graphicsLayer {
                            scaleX = backScale
                            scaleY = backScale
                            alpha = 0.72f + (0.20f * dragFactor)
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = nextPhoto),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(205.dp)
                                .alpha(0.5f)
                        )
                    }
                }
            }

            // Aktif kaydırılabilir yemek görselli konsept kartı
            val dragRotation = if (motion.reduceMotion) 0f else (offsetX.value / 34f).coerceIn(-12f, 12f)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = palette.surface,
                border = BorderStroke(1.5.dp, palette.borderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
                    .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                    .graphicsLayer { rotationZ = dragRotation }
                    .pointerInput(topVibe) {
                        detectDragGestures(
                            onDragEnd = {
                                if (isCommitting) return@detectDragGestures
                                when {
                                    offsetX.value > 210f -> commitDecision(SwipeDecision.LOVE)
                                    offsetX.value < -210f -> commitDecision(SwipeDecision.SKIP)
                                    offsetY.value < -170f && abs(offsetX.value) < 180f -> commitDecision(SwipeDecision.LESS)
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
                Box(modifier = Modifier.fillMaxSize()) {
                    // Arka/üst bölümde konseptin gerçek yemek fotoğrafı (her yemek döngüsünde değişir)
                    AnimatedContent(
                        targetState = gallery[photoIndex % gallery.size],
                        transitionSpec = { fadeIn(motion.softTween(450)) togetherWith fadeOut(motion.softTween(450)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(235.dp)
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

                    // Fotoğraftan sıcak yüzeye yumuşak editoryal geçiş gradyanı
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(242.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x22000000),
                                        Color.Transparent,
                                        Color(topVibe.cardTintHex).copy(alpha = 0.88f),
                                        Color(topVibe.cardTintHex)
                                    )
                                )
                            )
                    )

                    // Alt bilgi gövdesi
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .padding(top = 185.dp)
                            .background(Color(topVibe.cardTintHex))
                            .padding(horizontal = 22.dp, vertical = 18.dp)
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

                    // Sağ üstte dokunulabilir fotoğraf değiştirme halkası
                    if (gallery.size > 1) {
                        Surface(
                            color = palette.surface.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(14.dp)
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

                    // Sürükleme damgaları
                    if (loveAlpha > 0.05f) {
                        SwipeStamp(
                            text = "İSTİYORUM",
                            color = palette.sage,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(18.dp)
                                .alpha(loveAlpha)
                        )
                    }
                    if (skipAlpha > 0.05f) {
                        SwipeStamp(
                            text = "İSTEMEM",
                            color = palette.danger,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(18.dp)
                                .alpha(skipAlpha)
                        )
                    }
                    if (lessAlpha > 0.05f) {
                        SwipeStamp(
                            text = "ARA SIRA",
                            color = palette.honey,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(18.dp)
                                .alpha(lessAlpha)
                        )
                    }
                }
            }
        }

        // Alt Kontrol Butonları (sürükleme yönüne göre ölçek tepkisi)
        val loveBtnScale by animateFloatAsState(1f + loveAlpha * 0.14f, label = "LoveScale")
        val skipBtnScale by animateFloatAsState(1f + skipAlpha * 0.14f, label = "SkipScale")
        val lessBtnScale by animateFloatAsState(1f + lessAlpha * 0.14f, label = "LessScale")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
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

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = { commitDecision(SwipeDecision.SKIP) },
                    modifier = Modifier
                        .size(58.dp)
                        .graphicsLayer { scaleX = skipBtnScale; scaleY = skipBtnScale }
                        .clip(CircleShape)
                        .background(palette.dangerSoft)
                        .border(1.5.dp, palette.danger.copy(alpha = 0.4f), CircleShape)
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

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = { commitDecision(SwipeDecision.LESS) },
                    modifier = Modifier
                        .size(52.dp)
                        .graphicsLayer { scaleX = lessBtnScale; scaleY = lessBtnScale }
                        .clip(CircleShape)
                        .background(palette.honeySoft)
                        .border(1.5.dp, palette.honey.copy(alpha = 0.45f), CircleShape)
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

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = { commitDecision(SwipeDecision.LOVE) },
                    modifier = Modifier
                        .size(58.dp)
                        .graphicsLayer { scaleX = loveBtnScale; scaleY = loveBtnScale }
                        .clip(CircleShape)
                        .background(palette.sageSoft)
                        .border(1.5.dp, palette.sage.copy(alpha = 0.45f), CircleShape)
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
        color = Color.White.copy(alpha = 0.92f),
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
    val orderedVibes = remember(decisions) {
        val rank = mapOf(SwipeDecision.LOVE to 0, SwipeDecision.LESS to 1, SwipeDecision.SKIP to 2)
        CuisineVibe.entries.sortedBy { rank[decisions[it] ?: SwipeDecision.LESS] ?: 1 }
    }
    val loveCount = orderedVibes.count { (decisions[it] ?: SwipeDecision.LESS) == SwipeDecision.LOVE }
    val lessCount = orderedVibes.count { (decisions[it] ?: SwipeDecision.LESS) == SwipeDecision.LESS }
    val skipCount = orderedVibes.count { decisions[it] == SwipeDecision.SKIP }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Görsel oran çubuğu + Tekrar Kaydır
        EditorialCard(contentPadding = PaddingValues(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Haftalık Dağılımın",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MetricPill("Çok $loveCount", palette.sageSoft, palette.sage, useMono = true)
                        MetricPill("Az $lessCount", palette.honeySoft, palette.honey, useMono = true)
                        if (skipCount > 0) {
                            MetricPill("Yok $skipCount", palette.dangerSoft, palette.danger, useMono = true)
                        }
                    }
                }
                SofraSecondaryButton(
                    text = "Tekrar Kaydır",
                    onClick = onResetDeck
                )
            }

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
                    Box(modifier = Modifier.weight(skipCount.toFloat()).fillMaxHeight().background(palette.danger.copy(alpha = 0.55f)))
                }
            }
        }

        // Her mutfak için yemek görselli & kayar anahtarlı modern satırlar
        orderedVibes.forEachIndexed { idx, vibe ->
            val currentDecision = decisions[vibe] ?: SwipeDecision.LESS
            val photoId = remember(vibe) { cuisineVibeGallery(vibe).first() }
            val decisionOptions = listOf(SwipeDecision.LOVE, SwipeDecision.LESS, SwipeDecision.SKIP)
            val activeAccent = when (currentDecision) {
                SwipeDecision.LOVE -> palette.sage
                SwipeDecision.LESS -> palette.honey
                SwipeDecision.SKIP -> palette.danger
            }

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
                }
                Spacer(modifier = Modifier.height(10.dp))
                AnimatedSegmentedBar(
                    options = decisionOptions,
                    selectedIndex = decisionOptions.indexOf(currentDecision),
                    labelProvider = {
                        when (it) {
                            SwipeDecision.LOVE -> "Çok"
                            SwipeDecision.LESS -> "Az"
                            SwipeDecision.SKIP -> "İstemem"
                        }
                    },
                    onSelect = { _, picked -> onChangeDecision(vibe, picked) },
                    activeColor = activeAccent
                )
            }
        }
    }
}
