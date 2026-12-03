package com.sofraplan.app.ui.screens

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
import com.sofraplan.app.ui.theme.LocalSofraPalette
import com.sofraplan.app.ui.theme.monoFigure
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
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
    onGenerateNewWeek: () -> Unit
) {
    val palette = LocalSofraPalette.current
    val activeDay = plan.days.getOrNull(selectedDayIndex) ?: plan.days.firstOrNull() ?: return
    val trLocale = remember { Locale.forLanguageTag("tr-TR") }
    val dayNameFormatter = remember { DateTimeFormatter.ofPattern("EEE", trLocale) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("d MMM", trLocale) }
    val fullDateFormatter = remember { DateTimeFormatter.ofPattern("d MMMM EEEE", trLocale) }

    val dayRecipes = remember(activeDay) {
        activeDay.meals.mapNotNull { meal ->
            RecipeCatalog.byId(meal.recipeId)?.let { recipe -> meal to recipe }
        }
    }
    val dayCalories = dayRecipes.sumOf { it.second.calories }
    val dayProtein = dayRecipes.sumOf { it.second.proteinGrams }
    val dayCostTl = (dayRecipes.sumOf { it.second.estimatedCostPerPersonTl } *
        plan.personCount * plan.market.priceMultiplier).roundToInt()
    val swapsRemaining = (activeDay.maxSwapsPerDay - activeDay.swapsUsed).coerceAtLeast(0)
    val proteinGoalMet = dayProtein >= preferences.dailyProteinMinGrams

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Üst Başlık & Market + Yeni Hafta
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                    MarketEmblem(market = plan.market, size = 42.dp)
                    Column {
                        Text(
                            text = "Hafta #${plan.weekNumber} Menün",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = "${plan.market.displayName}, ${plan.personCount} kişilik plan",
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
        }

        // 7 Günlük Gerçek Tarih Şeridi
        item(key = "date_strip") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(plan.days, key = { it.dateIso }) { day ->
                    val parsedDate = remember(day.dateIso) { LocalDate.parse(day.dateIso) }
                    val isSelected = day.dayIndex == selectedDayIndex
                    val topTag = when (day.dayIndex) {
                        0 -> "Bugün"
                        1 -> "Yarın"
                        else -> parsedDate.format(dayNameFormatter).replaceFirstChar { it.uppercase(trLocale) }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) palette.primary else palette.surface,
                        border = if (isSelected) null else BorderStroke(1.dp, palette.borderSubtle),
                        modifier = Modifier
                            .widthIn(min = 78.dp)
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
                                color = if (isSelected) Color.White.copy(alpha = 0.9f) else palette.inkMuted
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = parsedDate.format(dateFormatter),
                                style = MaterialTheme.typography.labelLarge.monoFigure(),
                                color = if (isSelected) Color.White else palette.inkPrimary
                            )
                        }
                    }
                }
            }
        }

        // Seçili Günün Özeti & Kalan 1 Değiştirme Hakkı (Editorial Ruled Band)
        item(key = "day_summary") {
            val formattedFullDate = remember(activeDay.dateIso) {
                LocalDate.parse(activeDay.dateIso).format(fullDateFormatter)
                    .replaceFirstChar { it.uppercase(trLocale) }
            }
            EditorialRuledBand(backgroundColor = palette.surface) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.padding(end = 8.dp)) {
                        Text(
                            text = if (activeDay.dayIndex == 0) "Bugünün Öğünleri" else "Günün Öğünleri",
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
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(
                        color = palette.borderSubtle,
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 8.dp)
                    )
                    MacroStatColumn(
                        label = "Protein",
                        value = "$dayProtein g",
                        sub = if (proteinGoalMet) "Alt limit aşıldı" else "Min ${preferences.dailyProteinMinGrams} g",
                        accent = palette.sage,
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(
                        color = palette.borderSubtle,
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 8.dp)
                    )
                    MacroStatColumn(
                        label = "Tahmini Tutar",
                        value = "${formatTl(dayCostTl)} ₺",
                        sub = "${plan.personCount} kişi",
                        accent = palette.inkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Öğün Kartları
        items(dayRecipes, key = { it.first.id }) { (plannedMeal, recipe) ->
            val fullDateLabel = remember(activeDay.dateIso) {
                LocalDate.parse(activeDay.dateIso).format(fullDateFormatter)
                    .replaceFirstChar { it.uppercase(trLocale) }
            }
            MealPlanCard(
                plannedMeal = plannedMeal,
                recipe = recipe,
                canSwap = swapsRemaining > 0,
                onViewRecipe = { onOpenRecipe(recipe, fullDateLabel, plannedMeal.slot.displayName) },
                onSwapClick = { onRequestSwap(activeDay.dayIndex, plannedMeal) }
            )
        }
    }

    // Günlük 1 Defalık Yemek Değiştirme Bottom Sheet'i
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
                    text = "Bugün kalan 1 değiştirme hakkınla alerji ve ekipmanına uygun yeni bir tarif seçebilirsin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(380.dp)
                ) {
                    items(swapPicker.candidates.take(10), key = { it.id }) { candidate ->
                        EditorialCard(
                            onClick = { onConfirmSwap(candidate.id) },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                DishArtwork(
                                    style = candidate.dishVisualStyle,
                                    primaryHex = candidate.primaryColorHex,
                                    accentHex = candidate.accentColorHex,
                                    size = 58.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = candidate.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.inkPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("${candidate.prepMinutes} dk", style = MaterialTheme.typography.bodySmall.monoFigure(), color = palette.inkSecondary)
                                        VerticalDivider(color = palette.borderSubtle, modifier = Modifier.height(12.dp))
                                        Text("${candidate.calories} kcal", style = MaterialTheme.typography.bodySmall.monoFigure(), color = palette.inkSecondary)
                                        VerticalDivider(color = palette.borderSubtle, modifier = Modifier.height(12.dp))
                                        Text("${candidate.proteinGrams} g protein", style = MaterialTheme.typography.bodySmall.monoFigure(), color = palette.sage)
                                    }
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

@Composable
private fun MacroStatColumn(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalSofraPalette.current
    Column(
        modifier = modifier.padding(vertical = 2.dp, horizontal = 2.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).monoFigure(),
            color = accent
        )
        Text(text = sub, style = MaterialTheme.typography.labelSmall.monoFigure(), color = palette.inkMuted)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MealPlanCard(
    plannedMeal: PlannedMeal,
    recipe: Recipe,
    canSwap: Boolean,
    onViewRecipe: () -> Unit,
    onSwapClick: () -> Unit
) {
    val palette = LocalSofraPalette.current
    EditorialCard(contentPadding = PaddingValues(16.dp)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
            }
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
                style = recipe.dishVisualStyle,
                primaryHex = recipe.primaryColorHex,
                accentHex = recipe.accentColorHex,
                size = 76.dp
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
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onViewRecipe)
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tarifi Gör",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }

            SofraSecondaryButton(
                text = if (canSwap) "Değiştir" else "Hak Doldu",
                enabled = canSwap,
                onClick = onSwapClick
            )
        }
    }
}
