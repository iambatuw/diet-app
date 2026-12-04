package com.sofraplan.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sofraplan.app.data.catalog.RecipeCatalog
import com.sofraplan.app.data.model.PlannedMeal
import com.sofraplan.app.data.model.Recipe
import com.sofraplan.app.data.model.UserPreferences
import com.sofraplan.app.data.model.WeeklyMealPlan
import com.sofraplan.app.ui.SwapPickerState
import com.sofraplan.app.ui.components.DishArtwork
import com.sofraplan.app.ui.components.EditorialCard
import com.sofraplan.app.ui.components.EditorialRuledBand
import com.sofraplan.app.ui.components.MarketEmblem
import com.sofraplan.app.ui.components.MetricPill
import com.sofraplan.app.ui.components.SofraSecondaryButton
import com.sofraplan.app.ui.motion.AnimatedArcRing
import com.sofraplan.app.ui.motion.AnimatedCounterText
import com.sofraplan.app.ui.motion.LocalMotionConfig
import com.sofraplan.app.ui.motion.staggeredReveal
import com.sofraplan.app.ui.theme.LocalSofraPalette
import com.sofraplan.app.ui.theme.monoFigure
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WeeklyPlanScreen(
    plan: WeeklyMealPlan,
    preferences: UserPreferences,
    selectedDayIndex: Int,
    swapPicker: SwapPickerState?,
    onSelectDay: (Int) -> Unit,
    onOpenRecipe: (Recipe, String, String) -> Unit,
    onRequestSwap: (Int, PlannedMeal) -> Unit,
    onConfirmSwap: (String) -> Unit,
    onDismissSwap: () -> Unit,
    onGenerateNewWeek: () -> Unit,
    onEditPreferences: (() -> Unit)? = null
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current
    val activeDay = plan.days.getOrNull(selectedDayIndex) ?: plan.days.firstOrNull() ?: return
    val trLocale = remember { Locale.forLanguageTag("tr-TR") }
    val dayNameFormatter = remember { DateTimeFormatter.ofPattern("EEE", trLocale) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("d MMM", trLocale) }
    val fullDateFormatter = remember { DateTimeFormatter.ofPattern("d MMMM EEEE", trLocale) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .padding(top = 14.dp)
    ) {
        // Üst Sabit Başlık & 7 Günlük Tarih Şeridi
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MarketEmblem(market = plan.market, size = 38.dp)
                Column {
                    Text(
                        text = "Hafta #${plan.weekNumber} Menün",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = "${plan.market.displayName}, ${plan.personCount} kişi",
                        style = MaterialTheme.typography.bodySmall.monoFigure(),
                        color = palette.inkSecondary
                    )
                }
            }

            Surface(
                color = palette.primarySoft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onGenerateNewWeek)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DateRange,
                        contentDescription = null,
                        tint = palette.primaryPressed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Yeni Hafta",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.primaryPressed
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(plan.days, key = { it.dateIso }) { day ->
                val parsedDate = remember(day.dateIso) { LocalDate.parse(day.dateIso) }
                val isSelected = day.dayIndex == selectedDayIndex
                val chipBg by animateColorAsState(
                    targetValue = if (isSelected) palette.primary else palette.surface,
                    animationSpec = motion.softTween(180),
                    label = "DayChipBg"
                )
                val chipTopColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White.copy(alpha = 0.9f) else palette.inkMuted,
                    animationSpec = motion.softTween(180),
                    label = "DayChipTopColor"
                )
                val chipDateColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else palette.inkPrimary,
                    animationSpec = motion.softTween(180),
                    label = "DayChipDateColor"
                )
                val topTag = when (day.dayIndex) {
                    0 -> "Bugün"
                    1 -> "Yarın"
                    else -> parsedDate.format(dayNameFormatter).replaceFirstChar { it.uppercase(trLocale) }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = chipBg,
                    border = if (isSelected) null else BorderStroke(1.dp, palette.borderSubtle),
                    modifier = Modifier
                        .widthIn(min = 76.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectDay(day.dayIndex) }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = topTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = chipTopColor
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = parsedDate.format(dateFormatter),
                            style = MaterialTheme.typography.labelLarge.monoFigure(),
                            color = chipDateColor
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Gün Değiştiğinde Yumuşak Yatay/Saydam İçerik Geçişi
        AnimatedContent(
            targetState = activeDay.dayIndex,
            transitionSpec = {
                if (motion.reduceMotion) {
                    fadeIn(motion.softTween()) togetherWith fadeOut(motion.softTween())
                } else {
                    val forward = targetState >= initialState
                    val slideIn = slideInHorizontally(motion.softTween(220)) { if (forward) it / 8 else -it / 8 } + fadeIn(motion.softTween(200))
                    val slideOut = slideOutHorizontally(motion.softTween(160)) { if (forward) -it / 10 else it / 10 } + fadeOut(motion.softTween(140))
                    slideIn togetherWith slideOut
                }
            },
            modifier = Modifier.weight(1f),
            label = "DayMealsTransition"
        ) { displayedDayIdx ->
            val displayedDay = plan.days.getOrNull(displayedDayIdx) ?: activeDay
            val dayRecipes = remember(displayedDay) {
                displayedDay.meals.mapNotNull { meal ->
                    RecipeCatalog.byId(meal.recipeId)?.let { recipe -> meal to recipe }
                }
            }
            val dayCalories = dayRecipes.sumOf { it.second.calories }
            val dayProtein = dayRecipes.sumOf { it.second.proteinGrams }
            val dayCostTl = (dayRecipes.sumOf { it.second.estimatedCostPerPersonTl } *
                plan.personCount * plan.market.priceMultiplier).roundToInt()
            val swapsRemaining = (displayedDay.maxSwapsPerDay - displayedDay.swapsUsed).coerceAtLeast(0)
            val proteinGoalMet = dayProtein >= preferences.dailyProteinMinGrams

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "day_summary") {
                    val formattedFullDate = remember(displayedDay.dateIso) {
                        LocalDate.parse(displayedDay.dateIso).format(fullDateFormatter)
                            .replaceFirstChar { it.uppercase(trLocale) }
                    }
                    val calProgress = (dayCalories.toFloat() / preferences.dailyCalorieTarget.coerceAtLeast(1))
                    val protProgress = (dayProtein.toFloat() / preferences.dailyProteinMinGrams.coerceAtLeast(1))

                    EditorialRuledBand(backgroundColor = palette.surface) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            itemVerticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.padding(end = 8.dp)) {
                                Text(
                                    text = if (displayedDay.dayIndex == 0) "Bugünün Öğünleri" else "Günün Öğünleri",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.inkPrimary
                                )
                                Text(
                                    text = formattedFullDate,
                                    style = MaterialTheme.typography.bodySmall.monoFigure(),
                                    color = palette.inkSecondary
                                )
                            }
                            MetricPill(
                                label = if (swapsRemaining > 0) "Değiştirme $swapsRemaining/1" else "Değiştirme kullanıldı",
                                containerColor = if (swapsRemaining > 0) palette.primarySoft else palette.surfaceWell,
                                contentColor = if (swapsRemaining > 0) palette.primaryPressed else palette.inkMuted,
                                useMono = true
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = palette.borderSubtle)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MacroStatColumn(
                                label = "Günlük Kalori",
                                value = "$dayCalories kcal",
                                sub = "Hedef ${preferences.dailyCalorieTarget}",
                                accent = palette.primary,
                                progress = calProgress,
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(
                                color = palette.borderSubtle,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(horizontal = 6.dp)
                            )
                            MacroStatColumn(
                                label = "Protein",
                                value = "$dayProtein g",
                                sub = if (proteinGoalMet) "Hedef tamam" else "Min ${preferences.dailyProteinMinGrams} g",
                                accent = palette.sage,
                                progress = protProgress,
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(
                                color = palette.borderSubtle,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(horizontal = 6.dp)
                            )
                            Column(
                                modifier = Modifier
                                    .weight(0.9f)
                                    .padding(vertical = 2.dp, horizontal = 2.dp)
                            ) {
                                Text(text = "Tahmini Tutar", style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                AnimatedCounterText(
                                    text = "${formatTl(dayCostTl)} ₺",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).monoFigure(),
                                    color = palette.inkPrimary
                                )
                                Text(text = "${plan.personCount} kişi", style = MaterialTheme.typography.labelSmall.monoFigure(), color = palette.inkMuted)
                            }
                        }
                    }
                }

                if (dayRecipes.isEmpty()) {
                    item(key = "empty_day") {
                        EditorialCard {
                            Text(
                                text = "Bu tercihlere uygun öğün bulunamadı",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Diyet, alerjen veya mutfak ekipmanı filtrelerin tüm tarifleri elemiş olabilir.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                            if (onEditPreferences != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                SofraSecondaryButton(
                                    text = "Tercihleri Güncelle",
                                    onClick = onEditPreferences,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                } else {
                    items(dayRecipes, key = { it.first.id }) { (plannedMeal, recipe) ->
                        val fullDateLabel = remember(displayedDay.dateIso) {
                            LocalDate.parse(displayedDay.dateIso).format(fullDateFormatter)
                                .replaceFirstChar { it.uppercase(trLocale) }
                        }
                        MealPlanCard(
                            plannedMeal = plannedMeal,
                            recipe = recipe,
                            canSwap = swapsRemaining > 0,
                            onViewRecipe = { onOpenRecipe(recipe, fullDateLabel, plannedMeal.slot.displayName) },
                            onSwapClick = { onRequestSwap(displayedDay.dayIndex, plannedMeal) }
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    // Günlük 1 Defalık Yemek Değiştirme Bottom Sheet'i (gerçek yemek görselleriyle)
    if (swapPicker != null) {
        ModalBottomSheet(
            onDismissRequest = onDismissSwap,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.canvas
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = "${swapPicker.plannedMeal.slot.displayName} İçin Alternatif Seç",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Seçimin sonrası alışveriş listesi otomatik güncellenir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))

                if (swapPicker.candidates.isEmpty()) {
                    EditorialCard(containerColor = palette.surfaceWell) {
                        Text(
                            text = "Alternatif bulunamadı",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Seçili diyet, alerjen ve mutfak ekipmanı kurallarına uyan başka bir tarif kalmadı.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.height(400.dp)
                    ) {
                        itemsIndexed(swapPicker.candidates.take(12), key = { _, it -> it.id }) { idx, candidate ->
                            val equipText = if (candidate.requiredEquipment.isEmpty()) {
                                "Pişirmesiz"
                            } else {
                                candidate.requiredEquipment.joinToString(", ") { it.displayName }
                            }
                            EditorialCard(
                                onClick = { onConfirmSwap(candidate.id) },
                                modifier = Modifier.staggeredReveal(idx, key = candidate.id),
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    DishArtwork(
                                        recipeId = candidate.id,
                                        title = candidate.title,
                                        size = 64.dp,
                                        cornerRadius = 12.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = candidate.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = palette.inkPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                            itemVerticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${candidate.prepMinutes} dk", style = MaterialTheme.typography.bodySmall.monoFigure(), color = palette.inkSecondary)
                                            VerticalDivider(color = palette.borderSubtle, modifier = Modifier.height(12.dp))
                                            Text("${candidate.calories} kcal", style = MaterialTheme.typography.bodySmall.monoFigure(), color = palette.inkSecondary)
                                            VerticalDivider(color = palette.borderSubtle, modifier = Modifier.height(12.dp))
                                            Text("${candidate.proteinGrams} g", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold).monoFigure(), color = palette.sage)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = equipText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.inkMuted
                                        )
                                    }
                                    MetricPill(
                                        label = "Seç",
                                        containerColor = palette.primarySoft,
                                        contentColor = palette.primaryPressed
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroStatColumn(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val palette = LocalSofraPalette.current
    Row(
        modifier = modifier.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedArcRing(
            progress = progress,
            ringColor = accent,
            trackColor = palette.surfaceWell,
            size = 32.dp,
            strokeWidth = 3.5.dp
        )
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
            AnimatedCounterText(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).monoFigure(),
                color = accent
            )
            Text(text = sub, style = MaterialTheme.typography.labelSmall.monoFigure(), color = palette.inkMuted)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MealPlanCard(
    plannedMeal: PlannedMeal,
    recipe: Recipe,
    canSwap: Boolean,
    onViewRecipe: () -> Unit,
    onSwapClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSofraPalette.current
    EditorialCard(
        onClick = onViewRecipe,
        modifier = modifier,
        contentPadding = PaddingValues(16.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            MetricPill(
                label = plannedMeal.slot.displayName,
                containerColor = palette.primarySoft,
                contentColor = palette.primaryPressed
            )
            Text(
                text = plannedMeal.slot.timeHint,
                style = MaterialTheme.typography.labelMedium.monoFigure(),
                color = palette.inkMuted
            )
            MetricPill(
                label = recipe.temperature.displayName,
                containerColor = palette.surfaceWell,
                contentColor = palette.inkSecondary
            )
            MetricPill(
                label = if (recipe.requiredEquipment.isEmpty()) {
                    "Pişirmesiz"
                } else {
                    recipe.requiredEquipment.joinToString(", ") { it.displayName }
                },
                containerColor = palette.surfaceWell,
                contentColor = palette.inkSecondary
            )
            if (plannedMeal.swapped) {
                MetricPill(
                    label = "Değiştirildi",
                    containerColor = palette.sageSoft,
                    contentColor = palette.sage
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DishArtwork(
                recipeId = recipe.id,
                title = recipe.title,
                size = 86.dp,
                cornerRadius = 14.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recipe.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = recipe.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = palette.inkMuted, modifier = Modifier.size(14.dp))
                        Text("${recipe.prepMinutes} dk", style = MaterialTheme.typography.labelSmall.monoFigure(), color = palette.inkSecondary)
                    }
                    VerticalDivider(color = palette.borderSubtle, modifier = Modifier.height(12.dp))
                    Text("${recipe.calories} kcal", style = MaterialTheme.typography.labelSmall.monoFigure(), color = palette.inkPrimary)
                    VerticalDivider(color = palette.borderSubtle, modifier = Modifier.height(12.dp))
                    Text(
                        text = "${recipe.proteinGrams} g protein",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).monoFigure(),
                        color = palette.sage
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = palette.primary,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onViewRecipe)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Tarifi Gör",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            SofraSecondaryButton(
                text = if (canSwap) "Değiştir" else "Hak Doldu",
                enabled = canSwap,
                onClick = onSwapClick,
                modifier = Modifier.widthIn(min = 104.dp)
            )
        }
    }
}
