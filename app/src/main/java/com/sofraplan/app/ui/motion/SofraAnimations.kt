package com.sofraplan.app.ui.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sofraplan.app.ui.theme.LocalSofraPalette
import kotlinx.coroutines.delay

/**
 * Seçim ve onay anlarında yay sıçramasıyla çizilen vektörel tik rozeti.
 */
@Composable
fun AnimatedStrokeCheck(
    checked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp,
    checkedContainerColor: Color? = null,
    uncheckedContainerColor: Color? = null,
    uncheckedBorderColor: Color? = null,
    checkmarkColor: Color = Color.White
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current

    val activeBg = checkedContainerColor ?: palette.primary
    val inactiveBg = uncheckedContainerColor ?: palette.surfaceWell
    val inactiveBorder = uncheckedBorderColor ?: palette.borderSubtle

    val containerBg by animateColorAsState(
        targetValue = if (checked) activeBg else inactiveBg,
        animationSpec = motion.softTween(180),
        label = "CheckBg"
    )
    val strokeProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (motion.reduceMotion) {
            tween(90)
        } else {
            tween(durationMillis = 280, easing = FastOutSlowInEasing)
        },
        label = "CheckPathProgress"
    )
    val popScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.92f,
        animationSpec = if (motion.reduceMotion) {
            tween(80)
        } else {
            spring(dampingRatio = 0.56f, stiffness = 420f)
        },
        label = "CheckScale"
    )

    val fullPath = remember { Path() }
    val drawnPath = remember { Path() }
    val pathMeasure = remember { PathMeasure() }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = popScale
                scaleY = popScale
            }
            .clip(CircleShape)
            .background(containerBg)
            .then(
                if (!checked) Modifier.border(1.5.dp, inactiveBorder, CircleShape) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        if (strokeProgress > 0.01f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                fullPath.reset()
                fullPath.moveTo(w * 0.27f, h * 0.52f)
                fullPath.lineTo(w * 0.44f, h * 0.69f)
                fullPath.lineTo(w * 0.74f, h * 0.34f)

                pathMeasure.setPath(fullPath, false)
                drawnPath.reset()
                pathMeasure.getSegment(
                    startDistance = 0f,
                    stopDistance = pathMeasure.length * strokeProgress,
                    destination = drawnPath,
                    startWithMoveTo = true
                )

                drawPath(
                    path = drawnPath,
                    color = checkmarkColor,
                    style = Stroke(
                        width = w * 0.115f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}

/**
 * Sayısal değerler değiştiğinde dikey kayma + saydamlık geçişiyle güncellenen sayaç metni.
 */
@Composable
fun AnimatedCounterText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    val motion = LocalMotionConfig.current
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            if (motion.reduceMotion) {
                fadeIn(tween(80)) togetherWith fadeOut(tween(80))
            } else {
                (slideInVertically(tween(200)) { it / 2 } + fadeIn(tween(180))) togetherWith
                    (slideOutVertically(tween(160)) { -it / 2 } + fadeOut(tween(140)))
            }
        },
        modifier = modifier,
        label = "CounterFlip"
    ) { target ->
        Text(text = target, style = style, color = color)
    }
}

/**
 * İlk görünümde kartları hafifçe yukarı taşıyıp görünür kılan tek seferlik sahne girişi.
 */
fun Modifier.staggeredReveal(
    index: Int,
    key: Any = Unit
): Modifier = composed {
    val motion = LocalMotionConfig.current
    val alphaAnim = remember(key) { Animatable(if (motion.reduceMotion) 1f else 0f) }
    val offsetAnim = remember(key) { Animatable(if (motion.reduceMotion) 0f else 18f) }

    LaunchedEffect(key, motion.reduceMotion) {
        if (motion.reduceMotion) {
            alphaAnim.snapTo(1f)
            offsetAnim.snapTo(0f)
        } else {
            val cappedDelay = (index.coerceIn(0, 8) * 32).toLong()
            if (cappedDelay > 0L) delay(cappedDelay)
            alphaAnim.animateTo(1f, tween(240))
        }
    }
    LaunchedEffect(key, motion.reduceMotion) {
        if (!motion.reduceMotion) {
            val cappedDelay = (index.coerceIn(0, 8) * 32).toLong()
            if (cappedDelay > 0L) delay(cappedDelay)
            offsetAnim.animateTo(0f, spring(dampingRatio = 0.84f, stiffness = 380f))
        }
    }

    this.graphicsLayer {
        alpha = alphaAnim.value
        translationY = offsetAnim.value
    }
}

/**
 * Dokunma anında yumuşak ölçek tepkisi veren buton/kart etkileşimi.
 */
fun Modifier.rememberBouncyInteraction(
    interactionSource: MutableInteractionSource
): Modifier = composed {
    val motion = LocalMotionConfig.current
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !motion.reduceMotion) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
        label = "PressScale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Kayar aktif gösterge haplı yatay çoklu seçenek anahtarı.
 */
@Composable
fun <T> AnimatedSegmentedBar(
    options: List<T>,
    selectedIndex: Int,
    labelProvider: (T) -> String,
    onSelect: (Int, T) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color? = null,
    activeTextColor: Color = Color.White
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current
    val pillColor = activeColor ?: palette.primary

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(palette.surfaceWell)
            .padding(3.dp)
    ) {
        val segmentWidth = if (options.isNotEmpty()) maxWidth / options.size else maxWidth
        val safeIdx = selectedIndex.coerceIn(0, (options.size - 1).coerceAtLeast(0))
        val targetOffset = segmentWidth * safeIdx
        val animatedOffset by animateDpAsState(
            targetValue = targetOffset,
            animationSpec = motion.snappySpring(),
            label = "SegmentedIndicatorOffset"
        )

        Box(
            modifier = Modifier
                .offset(x = animatedOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(pillColor)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { idx, opt ->
                val isSelected = idx == safeIdx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelect(idx, opt) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelProvider(opt),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSelected) activeTextColor else palette.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Günlük makro hedef veya pişirme ilerlemesi için dairesel yay göstergesi.
 */
@Composable
fun AnimatedArcRing(
    progress: Float,
    ringColor: Color,
    trackColor: Color,
    size: Dp = 44.dp,
    strokeWidth: Dp = 4.5.dp,
    modifier: Modifier = Modifier,
    centerContent: @Composable () -> Unit = {}
) {
    val motion = LocalMotionConfig.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1.25f),
        animationSpec = if (motion.reduceMotion) tween(100) else tween(520, easing = FastOutSlowInEasing),
        label = "ArcProgress"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = (animatedProgress.coerceAtMost(1f) * 360f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        centerContent()
    }
}
