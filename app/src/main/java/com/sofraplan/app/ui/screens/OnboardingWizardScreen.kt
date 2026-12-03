package com.sofraplan.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sofraplan.app.data.catalog.RecipeCatalog
import com.sofraplan.app.data.model.CarbBase
import com.sofraplan.app.data.model.CuisineVibe
import com.sofraplan.app.data.model.DietPreference
import com.sofraplan.app.data.model.ExclusionTag
import com.sofraplan.app.data.model.KitchenEquipment
import com.sofraplan.app.data.model.MealSlot
import com.sofraplan.app.data.model.SwipeDecision
import com.sofraplan.app.data.model.TemperaturePref
import com.sofraplan.app.data.model.TurkishMarket
import com.sofraplan.app.data.model.UserPreferences
import com.sofraplan.app.data.planner.MealPlannerEngine
import com.sofraplan.app.ui.components.EditorialCard
import com.sofraplan.app.ui.components.EditorialRuledBand
import com.sofraplan.app.ui.components.EditorialSlider
import com.sofraplan.app.ui.components.EquipmentIllustration
import com.sofraplan.app.ui.components.MarketEmblem
import com.sofraplan.app.ui.components.MetricPill
import com.sofraplan.app.ui.components.QuietStepHeader
import com.sofraplan.app.ui.components.SofraPrimaryButton
import com.sofraplan.app.ui.motion.LocalMotionConfig
import com.sofraplan.app.ui.theme.LocalSofraPalette
import com.sofraplan.app.ui.theme.monoFigure
import com.sofraplan.app.ui.theme.tabular
import kotlin.math.roundToInt

@Composable
fun OnboardingFlowHost(
    step: Int,
    preferences: UserPreferences,
    canUndoSwipe: Boolean,
    generationStage: Int,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSelectMarket: (TurkishMarket) -> Unit,
    onPersonCountChange: (Int) -> Unit,
    onHasKidsChange: (Boolean) -> Unit,
    onBudgetChange: (Int) -> Unit,
    onToggleSlot: (MealSlot) -> Unit,
    onSlotTempChange: (MealSlot, TemperaturePref) -> Unit,
    onCalorieChange: (Int) -> Unit,
    onProteinMinChange: (Int) -> Unit,
    onSelectDiet: (DietPreference) -> Unit,
    onToggleCarb: (CarbBase) -> Unit,
    onToggleExclusion: (ExclusionTag) -> Unit,
    onToggleAllergy: (String) -> Unit,
    onAddCustomAllergy: (String) -> Unit,
    onSwipeCuisine: (CuisineVibe, SwipeDecision) -> Unit,
    onSkipRemainingSwipes: (List<CuisineVibe>) -> Unit,
    onUpdateSwipeFromSummary: (CuisineVibe, SwipeDecision) -> Unit,
    onUndoSwipe: () -> Unit,
    onResetSwipeDeck: () -> Unit,
    onToggleEquipment: (KitchenEquipment) -> Unit
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current

    if (step == 10) {
        AiPreparingScreen(preferences = preferences, stage = generationStage)
        return
    }

    if (step == 8) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.canvas)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            CuisineSwipeScreen(
                stepNumber = 8,
                totalSteps = 10,
                decisions = preferences.cuisineDecisions,
                canUndo = canUndoSwipe,
                onSwipe = onSwipeCuisine,
                onSkipRemaining = onSkipRemainingSwipes,
                onUpdateFromSummary = onUpdateSwipeFromSummary,
                onUndo = onUndoSwipe,
                onResetDeck = onResetSwipeDeck,
                onBack = onBack,
                onNext = onNext
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        val (title, subtitle) = stepMeta(step)
        QuietStepHeader(
            stepNumber = step,
            totalSteps = 10,
            title = title,
            subtitle = subtitle,
            onBack = if (step > 1) onBack else null
        )

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn(motion.softTween()) togetherWith fadeOut(motion.softTween()) },
            modifier = Modifier.weight(1f),
            label = "OnboardingStepBody"
        ) { activeStep ->
            when (activeStep) {
                1 -> StepMarketSelection(preferences.market, onSelectMarket)
                2 -> StepHousehold(
                    personCount = preferences.personCount,
                    hasKids = preferences.hasKids,
                    onPersonCountChange = onPersonCountChange,
                    onHasKidsChange = onHasKidsChange
                )
                3 -> StepWeeklyBudget(
                    market = preferences.market,
                    personCount = preferences.personCount,
                    budgetTl = preferences.weeklyBudgetTl,
                    onBudgetChange = onBudgetChange
                )
                4 -> StepMealSlots(
                    preferences = preferences,
                    onToggleSlot = onToggleSlot,
                    onSlotTempChange = onSlotTempChange
                )
                5 -> StepDailyTargets(
                    preferences = preferences,
                    onCalorieChange = onCalorieChange,
                    onProteinMinChange = onProteinMinChange
                )
                6 -> StepDietAndCarbs(
                    preferences = preferences,
                    onSelectDiet = onSelectDiet,
                    onToggleCarb = onToggleCarb
                )
                7 -> StepExclusionsAndAllergies(
                    preferences = preferences,
                    onToggleExclusion = onToggleExclusion,
                    onToggleAllergy = onToggleAllergy,
                    onAddCustomAllergy = onAddCustomAllergy
                )
                9 -> StepKitchenEquipment(
                    selected = preferences.kitchenEquipment,
                    onToggleEquipment = onToggleEquipment
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        SofraPrimaryButton(
            text = if (step == 9) "Yapay Zeka ile Planımı Hazırla" else "Devam Et",
            onClick = onNext
        )
    }
}

private fun stepMeta(step: Int): Pair<String, String> = when (step) {
    1 -> "Hangi marketten alışveriş yapacaksın?" to "Türkiye market fiyat endeksine göre haftalık sepet tutarını otomatik hesaplayacağız."
    2 -> "Kimler yiyecek?" to "Malzeme gramajları, salça ve baharat ölçüleri kişi sayısına göre otomatik ölçeklenir."
    3 -> "Haftalık mutfak bütçen ne kadar?" to "Seçtiğin markete ve kişi sayısına uygun en dengeli tarifleri öne çıkaracağız."
    4 -> "Hangi öğünleri planlayalım?" to "Her öğün için sıcak, soğuk veya karışık tercih belirleyebilirsin."
    5 -> "Günlük kalori ve protein hedefin" to "1 gün içindeki her öğünün kaç kcal ve kaç gram protein olacağını otomatik ayarlıyoruz."
    6 -> "Beslenme tercihin ve karbonhidratlar" to "Öğle ve akşam yemeklerinde ağırlıklı olarak görmek istediğin karbonhidratları seç."
    7 -> "Çıkarılanlar ve hiç görmek istemediklerin" to "Alerjilerini ve kesinlikle tüketmediğin ürünleri buradan tamamen kapat."
    9 -> "Mutfağında neler var?" to "Yalnızca sahip olduğun mutfak ekipmanlarıyla hazırlanabilen tarifleri seçeceğiz."
    else -> "Planın hazırlanıyor" to ""
}

@Composable
private fun StepMarketSelection(
    selected: TurkishMarket,
    onSelect: (TurkishMarket) -> Unit
) {
    val palette = LocalSofraPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TurkishMarket.entries.forEach { market ->
            val isSelected = market == selected
            val tierLabel = when {
                market.priceMultiplier <= 0.90 -> "Ekonomik Sepet"
                market.priceMultiplier <= 1.05 -> "Dengeli Sepet"
                else -> "Gurme Çeşit"
            }
            EditorialCard(
                selected = isSelected,
                onClick = { onSelect(market) },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    MarketEmblem(market = market)
                    Column(modifier = Modifier.weight(1f)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            itemVerticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = market.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary
                            )
                            MetricPill(
                                label = tierLabel,
                                containerColor = if (isSelected) palette.surface else palette.surfaceWell,
                                contentColor = palette.inkSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = market.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(palette.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepHousehold(
    personCount: Int,
    hasKids: Boolean,
    onPersonCountChange: (Int) -> Unit,
    onHasKidsChange: (Boolean) -> Unit
) {
    val palette = LocalSofraPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        EditorialCard(contentPadding = PaddingValues(20.dp)) {
            Text(
                text = "Kaç kişilik yemek hazırlanacak?",
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onPersonCountChange(personCount - 1) },
                    enabled = personCount > 1,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surfaceWell)
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Azalt", tint = palette.inkPrimary)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$personCount",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold).tabular(),
                        color = palette.primary
                    )
                    Text(
                        text = if (personCount == 1) "Kişi (Tek)" else "Kişi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary
                    )
                }

                IconButton(
                    onClick = { onPersonCountChange(personCount + 1) },
                    enabled = personCount < 10,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.primarySoft)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Artır", tint = palette.primaryPressed)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1 to "1 Kişi", 2 to "2 Kişi", 3 to "3 Kişi", 4 to "4 Kişi (Aile)", 6 to "6 Kişi").forEach { (num, label) ->
                    FilterChip(
                        selected = personCount == num,
                        onClick = { onPersonCountChange(num) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primarySoft,
                            selectedLabelColor = palette.primaryPressed
                        )
                    )
                }
            }
        }

        EditorialCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Çocuklar da sofrada olacak mı?",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Açık olduğunda aile dostu, dengeli baharatlı tariflere öncelik verilir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                }
                Switch(
                    checked = hasKids,
                    onCheckedChange = onHasKidsChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = palette.primary
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepWeeklyBudget(
    market: TurkishMarket,
    personCount: Int,
    budgetTl: Int,
    onBudgetChange: (Int) -> Unit
) {
    val palette = LocalSofraPalette.current
    val perPersonDaily = (budgetTl.toDouble() / 7.0 / personCount.coerceAtLeast(1)).roundToInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        EditorialCard(contentPadding = PaddingValues(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Haftalık Bütçe",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkSecondary
                )
                MetricPill(
                    label = market.displayName,
                    containerColor = palette.primarySoft,
                    contentColor = palette.primaryPressed
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${formatTl(budgetTl)} ₺",
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold).monoFigure(),
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Kişi başı günlük yaklaşık ${formatTl(perPersonDaily)} ₺ (${personCount} kişi için)",
                style = MaterialTheme.typography.bodySmall.monoFigure(),
                color = palette.sage
            )

            Spacer(modifier = Modifier.height(16.dp))

            EditorialSlider(
                value = budgetTl.toFloat(),
                onValueChange = { onBudgetChange((it / 100f).roundToInt() * 100) },
                valueRange = 1200f..10000f,
                accentColor = palette.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("1.200 ₺", style = MaterialTheme.typography.labelSmall.monoFigure(), color = palette.inkMuted)
                Text("10.000 ₺", style = MaterialTheme.typography.labelSmall.monoFigure(), color = palette.inkMuted)
            }

            Spacer(modifier = Modifier.height(14.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(2000, 3000, 4500, 6000, 8000).forEach { preset ->
                    FilterChip(
                        selected = budgetTl == preset,
                        onClick = { onBudgetChange(preset) },
                        label = { Text("${formatTl(preset)} ₺") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primarySoft,
                            selectedLabelColor = palette.primaryPressed
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun StepMealSlots(
    preferences: UserPreferences,
    onToggleSlot: (MealSlot) -> Unit,
    onSlotTempChange: (MealSlot, TemperaturePref) -> Unit
) {
    val palette = LocalSofraPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        preferences.mealSlots.forEach { cfg ->
            EditorialCard(
                selected = cfg.enabled,
                onClick = { onToggleSlot(cfg.slot) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = cfg.slot.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = "Önerilen saat ${cfg.slot.timeHint}",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = palette.inkSecondary
                        )
                    }
                    Switch(
                        checked = cfg.enabled,
                        onCheckedChange = { onToggleSlot(cfg.slot) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = palette.primary
                        )
                    )
                }

                AnimatedVisibility(visible = cfg.enabled) {
                    Column {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surface)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TemperaturePref.entries.forEach { temp ->
                                val tempSelected = cfg.temperature == temp
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (tempSelected) palette.primary else Color.Transparent)
                                        .clickable { onSlotTempChange(cfg.slot, temp) }
                                        .padding(vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = temp.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (tempSelected) Color.White else palette.inkSecondary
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
private fun StepDailyTargets(
    preferences: UserPreferences,
    onCalorieChange: (Int) -> Unit,
    onProteinMinChange: (Int) -> Unit
) {
    val palette = LocalSofraPalette.current
    val targets = remember(preferences.mealSlots, preferences.dailyCalorieTarget, preferences.dailyProteinMinGrams) {
        MealPlannerEngine.calculateSlotTargets(preferences)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        EditorialCard {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Günlük Kalori Hedefi",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = "${preferences.dailyCalorieTarget} kcal",
                    style = MaterialTheme.typography.headlineSmall.monoFigure(),
                    color = palette.primary
                )
            }
            EditorialSlider(
                value = preferences.dailyCalorieTarget.toFloat(),
                onValueChange = { onCalorieChange((it / 50f).roundToInt() * 50) },
                valueRange = 1300f..3600f,
                accentColor = palette.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Günlük Protein Alt Limiti",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = "En az ${preferences.dailyProteinMinGrams} g",
                    style = MaterialTheme.typography.headlineSmall.monoFigure(),
                    color = palette.sage
                )
            }
            EditorialSlider(
                value = preferences.dailyProteinMinGrams.toFloat(),
                onValueChange = { onProteinMinChange((it / 5f).roundToInt() * 5) },
                valueRange = 50f..220f,
                accentColor = palette.sage
            )
        }

        // Kullanıcının özellikle istediği "1 günde her öğün kaç kalori ve g protein" tablosu
        EditorialRuledBand(backgroundColor = palette.surface) {
            Text(
                text = "1 Gün İçin Öğün Başına Hedef Dağılım",
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Seçtiğin ${targets.size} öğüne göre kalori ve minimum protein dağılımı:",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))

            targets.forEachIndexed { idx, t ->
                if (idx > 0) {
                    HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = t.slot.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = "${t.temperature.displayName}, ${t.slot.timeHint}",
                            style = MaterialTheme.typography.bodySmall.monoFigure(),
                            color = palette.inkMuted
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricPill(
                            label = "${t.targetCalories} kcal",
                            containerColor = palette.primarySoft,
                            contentColor = palette.primaryPressed,
                            useMono = true
                        )
                        MetricPill(
                            label = "${t.minProteinGrams} g protein",
                            containerColor = palette.sageSoft,
                            contentColor = palette.sage,
                            useMono = true
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepDietAndCarbs(
    preferences: UserPreferences,
    onSelectDiet: (DietPreference) -> Unit,
    onToggleCarb: (CarbBase) -> Unit
) {
    val palette = LocalSofraPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Beslenme Modeli",
            style = MaterialTheme.typography.titleMedium,
            color = palette.inkPrimary
        )

        DietPreference.entries.forEach { diet ->
            val selected = preferences.dietPreference == diet
            EditorialCard(
                selected = selected,
                onClick = { onSelectDiet(diet) },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(diet.displayName, style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary)
                        Text(diet.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                    }
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = palette.primary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        EditorialCard {
            Text(
                text = "Öğle & Akşam Karbonhidrat Tercihin",
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Yemeklerinde görmek istediğin bazları seç (en az 1 tane).",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CarbBase.entries.forEach { carb ->
                    val chosen = carb in preferences.preferredCarbs
                    FilterChip(
                        selected = chosen,
                        onClick = { onToggleCarb(carb) },
                        label = { Text(carb.displayName) },
                        leadingIcon = if (chosen) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primarySoft,
                            selectedLabelColor = palette.primaryPressed,
                            selectedLeadingIconColor = palette.primaryPressed
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepExclusionsAndAllergies(
    preferences: UserPreferences,
    onToggleExclusion: (ExclusionTag) -> Unit,
    onToggleAllergy: (String) -> Unit,
    onAddCustomAllergy: (String) -> Unit
) {
    val palette = LocalSofraPalette.current
    var customInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        EditorialCard {
            Text(
                text = "Çıkarılan Besin Grupları",
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tüketmediğin veya menüden çıkarmak istediğin grupları işaretle.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExclusionTag.entries.forEach { tag ->
                    val active = tag in preferences.excludedTags
                    FilterChip(
                        selected = active,
                        onClick = { onToggleExclusion(tag) },
                        label = { Text(tag.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.dangerSoft,
                            selectedLabelColor = palette.danger
                        )
                    )
                }
            }
        }

        EditorialCard {
            Text(
                text = "Hiç Görmek İstemediğin Malzeme veya Alerjen Var mı?",
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Alerjin olan veya sevmediğin malzemeler asla menüye eklenmez.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            val allOptions = remember(preferences.dislikedOrAllergies) {
                (RecipeCatalog.commonAllergens + preferences.dislikedOrAllergies).distinct()
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allOptions.forEach { item ->
                    val blocked = item in preferences.dislikedOrAllergies
                    FilterChip(
                        selected = blocked,
                        onClick = { onToggleAllergy(item) },
                        label = { Text(item) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.dangerSoft,
                            selectedLabelColor = palette.danger
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { customInput = it },
                    placeholder = { Text("Örn. Kereviz, Brüksel lahanası...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.primary,
                        unfocusedBorderColor = palette.borderSubtle
                    ),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = palette.primary,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .clickable {
                            if (customInput.isNotBlank()) {
                                onAddCustomAllergy(customInput)
                                customInput = ""
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Ekle", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun StepKitchenEquipment(
    selected: Set<KitchenEquipment>,
    onToggleEquipment: (KitchenEquipment) -> Unit
) {
    val palette = LocalSofraPalette.current
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(KitchenEquipment.entries, key = { it.name }) { equip ->
            val isSelected = equip in selected
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isSelected) palette.primarySoft else palette.surface,
                border = if (isSelected) BorderStroke(1.5.dp, palette.primary) else BorderStroke(1.dp, palette.borderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onToggleEquipment(equip) }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) palette.primary else palette.surfaceWell),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    EquipmentIllustration(equipment = equip, selected = isSelected, size = 68.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = equip.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.inkPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = equip.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary,
                        textAlign = TextAlign.Center,
                        minLines = 2
                    )
                }
            }
        }
    }
}

fun formatTl(value: Int): String {
    val str = value.toString()
    return if (str.length > 3) {
        str.dropLast(3) + "." + str.takeLast(3)
    } else str
}
