package com.sofraplan.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.sofraplan.app.data.model.IngredientItem
import com.sofraplan.app.data.model.Recipe
import com.sofraplan.app.data.model.TemperaturePref
import com.sofraplan.app.data.planner.ShoppingListAggregator
import com.sofraplan.app.ui.components.EditorialCard
import com.sofraplan.app.ui.components.EditorialRuledBand
import com.sofraplan.app.ui.components.IngredientThumbnail
import com.sofraplan.app.ui.components.MetricPill
import com.sofraplan.app.ui.components.recipePhotoRes
import com.sofraplan.app.ui.motion.AnimatedCounterText
import com.sofraplan.app.ui.motion.AnimatedStrokeCheck
import com.sofraplan.app.ui.motion.LocalMotionConfig
import com.sofraplan.app.ui.theme.LocalSofraPalette
import com.sofraplan.app.ui.theme.monoFigure

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeDetailScreen(
    recipe: Recipe,
    dateLabel: String,
    slotLabel: String,
    personCount: Int,
    onBack: () -> Unit
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current

    val preppedIngredients = remember(recipe.id) { mutableStateMapOf<Int, Boolean>() }
    val completedSteps = remember(recipe.id) { mutableStateMapOf<Int, Boolean>() }
    val doneStepsCount = completedSteps.values.count { it }
    val totalSteps = recipe.steps.size.coerceAtLeast(1)
    val cookingProgress by animateFloatAsState(
        targetValue = doneStepsCount.toFloat() / totalSteps.toFloat(),
        animationSpec = motion.softTween(260),
        label = "CookingStepProgress"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Üst Geri Butonu & Tarih/Öğün Başlığı
        item(key = "top_bar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceWell)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Geri",
                        tint = palette.inkPrimary
                    )
                }
                Column {
                    Text(
                        text = slotLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.primaryPressed
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.bodySmall.monoFigure(),
                        color = palette.inkSecondary
                    )
                }
            }
        }

        // Geniş Yemek Fotoğrafı & Makro Bandı
        item(key = "hero") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.borderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                    ) {
                        Image(
                            painter = painterResource(id = recipePhotoRes(recipe.id)),
                            contentDescription = recipe.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color(0x881C1917))
                                    )
                                )
                        )
                        FlowRow(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MetricPill(
                                label = recipe.temperature.displayName,
                                containerColor = palette.primarySoft,
                                contentColor = palette.primaryPressed
                            )
                            MetricPill(
                                label = "${recipe.prepMinutes} dk",
                                containerColor = Color.White,
                                contentColor = palette.inkPrimary,
                                useMono = true
                            )
                            MetricPill(
                                label = "$personCount kişilik",
                                containerColor = palette.sageSoft,
                                contentColor = palette.sage,
                                useMono = true
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = recipe.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.inkPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = recipe.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.inkSecondary
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = palette.borderSubtle)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NutritionColumn("Kalori", "${recipe.calories} kcal", palette.primary, Modifier.weight(1f))
                            VerticalDivider(color = palette.borderSubtle, modifier = Modifier.fillMaxHeight())
                            NutritionColumn("Protein", "${recipe.proteinGrams} g", palette.sage, Modifier.weight(1f))
                            VerticalDivider(color = palette.borderSubtle, modifier = Modifier.fillMaxHeight())
                            NutritionColumn("Karb", "${recipe.carbsGrams} g", palette.inkPrimary, Modifier.weight(1f))
                            VerticalDivider(color = palette.borderSubtle, modifier = Modifier.fillMaxHeight())
                            NutritionColumn("Yağ", "${recipe.fatGrams} g", palette.honey, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Kişi Sayısına Göre Ölçeklenmiş ve Malzeme Görselli Liste
        item(key = "ingredients") {
            EditorialCard {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Gerekli Malzemeler",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.inkPrimary
                    )
                    MetricPill(
                        label = "$personCount kişilik ölçü",
                        containerColor = palette.primarySoft,
                        contentColor = palette.primaryPressed,
                        useMono = true
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tezgahına çıkardığın malzemeye dokunarak işaretleyebilirsin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                recipe.ingredients.forEachIndexed { idx, item ->
                    if (idx > 0) {
                        HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
                    }
                    val prepped = preppedIngredients[idx] == true
                    IngredientRow(
                        item = item,
                        personCount = personCount,
                        prepped = prepped,
                        onTogglePrepped = { preppedIngredients[idx] = !prepped }
                    )
                }
            }
        }

        // Adım Adım Hazırlık & Pişirme Özeti Bandı
        item(key = "steps_header") {
            EditorialRuledBand(backgroundColor = palette.surface) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Adım Adım Yapılışı",
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = "Tamamladığın adımlara dokunarak ilerlemeni takip et",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                    AnimatedCounterText(
                        text = "$doneStepsCount / ${recipe.steps.size}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).monoFigure(),
                        color = if (doneStepsCount == recipe.steps.size) palette.sage else palette.primary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { cookingProgress },
                    color = palette.sage,
                    trackColor = palette.surfaceWell,
                    drawStopIndicator = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val equipLabel = if (recipe.requiredEquipment.isEmpty()) {
                        "Ekipman: Pişirmesiz"
                    } else {
                        "Ekipman: ${recipe.requiredEquipment.joinToString(", ") { it.displayName }}"
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.surfaceWell)
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Kitchen, contentDescription = null, tint = palette.inkSecondary, modifier = Modifier.size(14.dp))
                        Text(equipLabel, style = MaterialTheme.typography.labelSmall, color = palette.inkPrimary)
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.surfaceWell)
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = palette.primary, modifier = Modifier.size(14.dp))
                        Text("Toplam ${recipe.prepMinutes} dk", style = MaterialTheme.typography.labelSmall.monoFigure(), color = palette.inkPrimary)
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.surfaceWell)
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Whatshot, contentDescription = null, tint = palette.sage, modifier = Modifier.size(14.dp))
                        Text(
                            text = if (recipe.prepMinutes <= 12) "Pratik Hazırlık" else "Orta Detay",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkPrimary
                        )
                    }
                }

                AnimatedVisibility(
                    visible = doneStepsCount == recipe.steps.size && recipe.steps.isNotEmpty(),
                    enter = fadeIn(motion.softTween()) + expandVertically(motion.snappySpring()),
                    exit = fadeOut(motion.softTween()) + shrinkVertically(motion.snappySpring())
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.sageSoft)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.sage, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Tüm adımlar tamamlandı, tabak servise hazır. Afiyet olsun!",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.sage
                        )
                    }
                }
            }
        }

        // Etkileşimli Adım Kartları
        itemsIndexed(recipe.steps, key = { index, _ -> "step_$index" }) { index, stepText ->
            val isDone = completedSteps[index] == true
            val stepDuration = remember(stepText) { extractMinuteHint(stepText) }
            val stepPhase = remember(index, recipe.steps.size) {
                when {
                    index == 0 -> "Hazırlık"
                    index == recipe.steps.lastIndex -> "Son Dokunuş & Servis"
                    else -> "Pişirme"
                }
            }
            val rowBg by animateColorAsState(
                targetValue = if (isDone) palette.sageSoft.copy(alpha = 0.55f) else palette.surface,
                animationSpec = motion.softTween(180),
                label = "StepCardBg$index"
            )

            EditorialCard(
                onClick = { completedSteps[index] = !isDone },
                containerColor = rowBg,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    if (isDone) {
                        AnimatedStrokeCheck(
                            checked = true,
                            size = 30.dp,
                            checkedContainerColor = palette.sage
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(palette.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelLarge.monoFigure(),
                                color = Color.White
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .alpha(if (isDone) 0.65f else 1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stepPhase,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isDone) palette.sage else palette.primaryPressed
                            )
                            if (stepDuration != null) {
                                MetricPill(
                                    label = stepDuration,
                                    containerColor = palette.surfaceWell,
                                    contentColor = palette.inkSecondary,
                                    useMono = true
                                )
                            }
                        }

                        Text(
                            text = stepText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = palette.inkPrimary
                        )
                    }
                }
            }
        }

        // Servis & Püf Noktası Notu
        item(key = "chef_note") {
            EditorialCard(containerColor = palette.surfaceWell, contentPadding = PaddingValues(14.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
                    Column {
                        Text(
                            text = "Servis İpucu",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = if (recipe.temperature == TemperaturePref.SICAK) {
                                "Lezzet ve doku için pişirdikten hemen sonra sıcak servis edin; $personCount kişilik porsiyon ölçüsü tam dengelenmiştir."
                            } else {
                                "Malzemeleri birleştirdikten sonra 5 dakika dinlendirirsen sos ve baharat aromaları daha iyi oturur."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                }
            }
        }
    }
}

private fun extractMinuteHint(stepText: String): String? {
    val match = Regex("(\\d+(?:-\\d+)?)\\s*(?:dakika|dk)", RegexOption.IGNORE_CASE).find(stepText)
        ?: return null
    return "${match.groupValues[1]} dk"
}

@Composable
private fun NutritionColumn(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalSofraPalette.current
    Column(
        modifier = modifier.padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).monoFigure(),
            color = color
        )
    }
}

@Composable
private fun IngredientRow(
    item: IngredientItem,
    personCount: Int,
    prepped: Boolean,
    onTogglePrepped: () -> Unit
) {
    val palette = LocalSofraPalette.current
    val scaledAmount = ShoppingListAggregator.formatAmount(item.amountPerPerson * personCount, item.unit)
    val measureNote = if (personCount == 1) {
        item.householdMeasurePerPerson
    } else {
        "${personCount}x (${item.householdMeasurePerPerson})"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onTogglePrepped)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .alpha(if (prepped) 0.55f else 1f),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IngredientThumbnail(
            name = item.name,
            category = item.category,
            size = 44.dp
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    textDecoration = if (prepped) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = palette.inkPrimary
            )
            Text(
                text = measureNote,
                style = MaterialTheme.typography.bodySmall.monoFigure(),
                color = palette.inkSecondary
            )
        }

        MetricPill(
            label = scaledAmount,
            containerColor = if (prepped) palette.sageSoft else palette.surfaceWell,
            contentColor = if (prepped) palette.sage else palette.inkPrimary,
            useMono = true
        )
    }
}
