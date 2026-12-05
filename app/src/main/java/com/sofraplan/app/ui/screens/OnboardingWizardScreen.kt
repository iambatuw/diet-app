package com.sofraplan.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EggAlt
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.NoMeals
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sofraplan.app.data.catalog.RecipeCatalog
import com.sofraplan.app.data.model.CarbBase
import com.sofraplan.app.data.model.CuisineVibe
import com.sofraplan.app.data.model.DietPreference
import com.sofraplan.app.data.model.ExclusionTag
import com.sofraplan.app.data.model.KitchenEquipment
import com.sofraplan.app.data.model.MealSlot
import com.sofraplan.app.data.model.ShoppingCategory
import com.sofraplan.app.data.model.SwipeDecision
import com.sofraplan.app.data.model.TemperaturePref
import com.sofraplan.app.data.model.TurkishMarket
import com.sofraplan.app.data.model.UserPreferences
import com.sofraplan.app.data.model.normalizeMainMealSlots
import com.sofraplan.app.data.planner.MealPlannerEngine
import com.sofraplan.app.ui.components.EditorialCard
import com.sofraplan.app.ui.components.EditorialRuledBand
import com.sofraplan.app.ui.components.EditorialSlider
import com.sofraplan.app.ui.components.EquipmentIllustration
import com.sofraplan.app.ui.components.IngredientThumbnail
import com.sofraplan.app.ui.components.MarketEmblem
import com.sofraplan.app.ui.components.MetricPill
import com.sofraplan.app.ui.components.QuietStepHeader
import com.sofraplan.app.ui.components.SofraPrimaryButton
import com.sofraplan.app.ui.motion.AnimatedArcRing
import com.sofraplan.app.ui.motion.AnimatedCounterText
import com.sofraplan.app.ui.motion.AnimatedSegmentedBar
import com.sofraplan.app.ui.motion.AnimatedStrokeCheck
import com.sofraplan.app.ui.motion.LocalMotionConfig
import com.sofraplan.app.ui.motion.rememberBouncyInteraction
import com.sofraplan.app.ui.motion.staggeredReveal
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
    onApplySlotPreset: (Set<MealSlot>) -> Unit = {},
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
    onToggleEquipment: (KitchenEquipment) -> Unit,
    onReturnToPlan: (() -> Unit)? = null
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
                onNext = onNext,
                onReturnToPlan = onReturnToPlan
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
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        val (title, subtitle) = stepMeta(step)
        QuietStepHeader(
            stepNumber = step,
            totalSteps = 10,
            title = title,
            subtitle = subtitle,
            onBack = if (step > 1) onBack else onReturnToPlan,
            onReturnToPlan = onReturnToPlan
        )

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedContent(
            targetState = step,
            transitionSpec = {
                if (motion.reduceMotion) {
                    fadeIn(motion.softTween()) togetherWith fadeOut(motion.softTween())
                } else {
                    val forward = targetState >= initialState
                    val slideIn = slideInHorizontally(motion.softTween(240)) { if (forward) it / 5 else -it / 5 } + fadeIn(motion.softTween(220))
                    val slideOut = slideOutHorizontally(motion.softTween(180)) { if (forward) -it / 7 else it / 7 } + fadeOut(motion.softTween(150))
                    slideIn togetherWith slideOut
                }
            },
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
                    onApplySlotPreset = onApplySlotPreset,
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

        Spacer(modifier = Modifier.height(12.dp))

        SofraPrimaryButton(
            text = if (step == 9) "Haftalık Planımı Oluştur" else "Devam Et",
            onClick = onNext
        )
    }
}

private fun stepMeta(step: Int): Pair<String, String> = when (step) {
    1 -> "Marketini seç" to "Alışveriş tutarı seçtiğin markete göre hesaplanır."
    2 -> "Kaç kişilik plan?" to "Porsiyon ve ölçüler kişi sayısına göre ayarlanır."
    3 -> "Haftalık bütçen" to "Seçili market ve kişi sayısına uygun tarifler seçilir."
    4 -> "Öğünlerini seç" to "Kahvaltı, öğle ve akşam arasından planına girecek öğünleri belirle."
    5 -> "Kalori ve protein hedefin" to "Günlük hedefin öğünlere otomatik dağılır."
    6 -> "Beslenme ve karbonhidrat" to "Öğün bazlı tercihlerini işaretle."
    7 -> "Hariç tutulanlar" to "İstemediğin içerikler menüye hiç eklenmez."
    9 -> "Mutfağında neler var?" to "Sahip olduğun ekipmanlara uygun tarifler gelir."
    else -> "Hazırlanıyor" to ""
}

@OptIn(ExperimentalLayoutApi::class)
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
        TurkishMarket.entries.forEachIndexed { idx, market ->
            val isSelected = market == selected
            val tierLabel = when {
                market.priceMultiplier <= 0.90 -> "Ekonomik"
                market.priceMultiplier <= 1.05 -> "Dengeli"
                else -> "Gurme"
            }
            EditorialCard(
                selected = isSelected,
                onClick = { onSelect(market) },
                modifier = Modifier.staggeredReveal(idx, key = "market"),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    MarketEmblem(market = market, size = 44.dp)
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
                            color = palette.inkSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    AnimatedStrokeCheck(
                        checked = isSelected,
                        size = 26.dp,
                        checkedContainerColor = palette.primary,
                        uncheckedContainerColor = palette.surfaceWell
                    )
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
                    AnimatedCounterText(
                        text = "$personCount",
                        style = MaterialTheme.typography.displayLarge.tabular(),
                        color = palette.primary
                    )
                    Text(
                        text = if (personCount == 1) "Tek Kişi" else "$personCount Kişilik Sofralar",
                        style = MaterialTheme.typography.bodySmall,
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

            Spacer(modifier = Modifier.height(14.dp))

            // Sofradaki kişi siluetleri görsel göstergesi
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (i in 1..personCount.coerceAtMost(10)) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(palette.primarySoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = palette.primaryPressed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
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

        EditorialCard(onClick = { onHasKidsChange(!hasKids) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Çocuklar da var mı?",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Aileye uygun, yumuşak baharatlı yemekler önceliklenir.",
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
    val motion = LocalMotionConfig.current
    val focusManager = LocalFocusManager.current

    var budgetDraft by remember { mutableStateOf(budgetTl.toString()) }
    LaunchedEffect(budgetTl) {
        if (budgetDraft.toIntOrNull() != budgetTl) {
            budgetDraft = budgetTl.toString()
        }
    }

    val draftInt = budgetDraft.toIntOrNull()
    val isBelowMin = budgetDraft.isNotEmpty() && (draftInt == null || draftInt < 500)
    val perPersonDaily = (budgetTl.toDouble() / 7.0 / personCount.coerceAtLeast(1)).roundToInt()
    val budgetProgress by animateFloatAsState(
        targetValue = ((budgetTl - 1000f) / (12000f - 1000f)).coerceIn(0f, 1f),
        animationSpec = motion.softTween(240),
        label = "BudgetGauge"
    )
    val budgetTierText = when {
        perPersonDaily <= 140 -> "Ekonomik Plan"
        perPersonDaily <= 260 -> "Dengeli Sepet"
        else -> "Geniş Seçenek"
    }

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
                MetricPill(
                    label = budgetTierText,
                    containerColor = palette.sageSoft,
                    contentColor = palette.sage
                )
                MarketEmblem(market = market, size = 34.dp)
            }
            Spacer(modifier = Modifier.height(14.dp))
            AnimatedCounterText(
                text = "${formatTl(budgetTl)} ₺",
                style = MaterialTheme.typography.displayMedium.monoFigure(),
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Kişi başı günlük ~${formatTl(perPersonDaily)} ₺ ($personCount kişi)",
                style = MaterialTheme.typography.bodySmall.monoFigure(),
                color = palette.sage
            )

            Spacer(modifier = Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { budgetProgress },
                color = palette.primary,
                trackColor = palette.surfaceWell,
                drawStopIndicator = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(10.dp))

            EditorialSlider(
                value = budgetTl.toFloat().coerceIn(1000f, 12000f),
                onValueChange = {
                    val snapped = (it / 100f).roundToInt() * 100
                    budgetDraft = snapped.toString()
                    onBudgetChange(snapped)
                },
                valueRange = 1000f..12000f,
                accentColor = palette.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("1.000 ₺", style = MaterialTheme.typography.labelSmall.monoFigure(), color = palette.inkMuted)
                Text("12.000 ₺", style = MaterialTheme.typography.labelSmall.monoFigure(), color = palette.inkMuted)
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = budgetDraft,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(5)
                    budgetDraft = digits
                    val parsed = digits.toIntOrNull()
                    if (parsed != null && parsed >= 500) {
                        onBudgetChange(parsed.coerceAtMost(50000))
                    }
                },
                label = { Text("İstersen bütçeni kendin yaz") },
                placeholder = { Text("Örn. 3250") },
                suffix = {
                    Text(
                        text = "₺",
                        style = MaterialTheme.typography.titleMedium.monoFigure(),
                        color = palette.primaryPressed
                    )
                },
                supportingText = {
                    Text(
                        text = if (isBelowMin) {
                            "En az 500 ₺ girmelisin."
                        } else {
                            "500 ₺ – 50.000 ₺ arasında doğrudan tutar yazabilirsin."
                        },
                        color = if (isBelowMin) palette.danger else palette.inkMuted
                    )
                },
                isError = isBelowMin,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        val parsed = budgetDraft.toIntOrNull()
                        val clamped = (parsed ?: budgetTl).coerceIn(500, 50000)
                        budgetDraft = clamped.toString()
                        onBudgetChange(clamped)
                        focusManager.clearFocus()
                    }
                ),
                textStyle = MaterialTheme.typography.titleMedium.monoFigure(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.primary,
                    unfocusedBorderColor = palette.borderSubtle,
                    focusedContainerColor = palette.canvas,
                    unfocusedContainerColor = palette.canvas
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1500, 2500, 3500, 5000, 7500).forEach { preset ->
                    FilterChip(
                        selected = budgetTl == preset,
                        onClick = {
                            budgetDraft = preset.toString()
                            onBudgetChange(preset)
                        },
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepMealSlots(
    preferences: UserPreferences,
    onToggleSlot: (MealSlot) -> Unit,
    onApplySlotPreset: (Set<MealSlot>) -> Unit,
    onSlotTempChange: (MealSlot, TemperaturePref) -> Unit
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current
    val visibleSlots = remember(preferences.mealSlots) {
        normalizeMainMealSlots(preferences.mealSlots)
    }
    val activeSlotSet = remember(visibleSlots) {
        visibleSlots.filter { it.enabled }.map { it.slot }.toSet()
    }
    val lunchDinnerOnly = setOf(MealSlot.OGLE, MealSlot.AKSAM)
    val allThreeMeals = setOf(MealSlot.KAHVALTI, MealSlot.OGLE, MealSlot.AKSAM)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = activeSlotSet == lunchDinnerOnly,
                onClick = { onApplySlotPreset(lunchDinnerOnly) },
                label = { Text("Sadece Öğle + Akşam") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = palette.primarySoft,
                    selectedLabelColor = palette.primaryPressed
                )
            )
            FilterChip(
                selected = activeSlotSet == allThreeMeals,
                onClick = { onApplySlotPreset(allThreeMeals) },
                label = { Text("3 Ana Öğün") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = palette.primarySoft,
                    selectedLabelColor = palette.primaryPressed
                )
            )
        }

        visibleSlots.forEachIndexed { idx, cfg ->
            EditorialCard(
                selected = cfg.enabled,
                onClick = { onToggleSlot(cfg.slot) },
                modifier = Modifier.staggeredReveal(idx, key = "meals")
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
                            text = cfg.slot.timeHint,
                            style = MaterialTheme.typography.bodySmall.monoFigure(),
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

                AnimatedVisibility(
                    visible = cfg.enabled,
                    enter = fadeIn(motion.softTween()) + expandVertically(motion.snappySpring()),
                    exit = fadeOut(motion.softTween()) + shrinkVertically(motion.snappySpring())
                ) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        AnimatedSegmentedBar(
                            options = TemperaturePref.entries,
                            selectedIndex = TemperaturePref.entries.indexOf(cfg.temperature),
                            labelProvider = { it.displayName },
                            onSelect = { _, picked -> onSlotTempChange(cfg.slot, picked) },
                            activeColor = palette.primary
                        )
                    }
                }
            }
        }

        if (visibleSlots.count { it.enabled } <= 1) {
            Text(
                text = "En az 1 öğün aktif kalmalıdır.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkMuted,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
    val calRatio = ((preferences.dailyCalorieTarget - 1300f) / (3600f - 1300f)).coerceIn(0.1f, 1f)
    val protRatio = ((preferences.dailyProteinMinGrams - 50f) / (220f - 50f)).coerceIn(0.1f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        EditorialCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedArcRing(
                    progress = calRatio,
                    ringColor = palette.primary,
                    trackColor = palette.surfaceWell,
                    size = 42.dp
                ) {
                    Text("kcal", style = MaterialTheme.typography.labelSmall, color = palette.primaryPressed)
                }
                Column(modifier = Modifier.weight(1f)) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kalori Hedefi", style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                        AnimatedCounterText(
                            text = "${preferences.dailyCalorieTarget} kcal",
                            style = MaterialTheme.typography.titleLarge.monoFigure(),
                            color = palette.primary
                        )
                    }
                    EditorialSlider(
                        value = preferences.dailyCalorieTarget.toFloat(),
                        onValueChange = { onCalorieChange((it / 50f).roundToInt() * 50) },
                        valueRange = 1300f..3600f,
                        accentColor = palette.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = palette.borderSubtle)
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedArcRing(
                    progress = protRatio,
                    ringColor = palette.sage,
                    trackColor = palette.surfaceWell,
                    size = 42.dp
                ) {
                    Text("g", style = MaterialTheme.typography.labelSmall, color = palette.sage)
                }
                Column(modifier = Modifier.weight(1f)) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Protein Alt Limiti", style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                        AnimatedCounterText(
                            text = "En az ${preferences.dailyProteinMinGrams} g",
                            style = MaterialTheme.typography.titleLarge.monoFigure(),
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
            }
        }

        EditorialRuledBand(backgroundColor = palette.surface) {
            Text(
                text = "Günlük Öğün Dağılımı",
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            targets.forEachIndexed { idx, t ->
                if (idx > 0) {
                    HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
                }
                val sharePct = (t.targetCalories.toFloat() / preferences.dailyCalorieTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.padding(end = 8.dp)) {
                            Text(t.slot.displayName, style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary)
                            Text("${t.temperature.displayName}, ${t.slot.timeHint}", style = MaterialTheme.typography.bodySmall.monoFigure(), color = palette.inkMuted)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MetricPill(
                                label = "${t.targetCalories} kcal",
                                containerColor = palette.primarySoft,
                                contentColor = palette.primaryPressed,
                                useMono = true
                            )
                            MetricPill(
                                label = "${t.minProteinGrams} g",
                                containerColor = palette.sageSoft,
                                contentColor = palette.sage,
                                useMono = true
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { sharePct },
                        color = palette.primary.copy(alpha = 0.72f),
                        trackColor = palette.surfaceWell,
                        drawStopIndicator = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                    )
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
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Beslenme Modeli",
            style = MaterialTheme.typography.titleMedium,
            color = palette.inkPrimary
        )

        DietPreference.entries.forEachIndexed { idx, diet ->
            val selected = preferences.dietPreference == diet
            EditorialCard(
                selected = selected,
                onClick = { onSelectDiet(diet) },
                modifier = Modifier.staggeredReveal(idx, key = "diet"),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) palette.surface else palette.surfaceWell),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = dietIcon(diet),
                            contentDescription = null,
                            tint = if (selected) palette.primary else palette.inkSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(diet.displayName, style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                        Text(diet.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                    }
                    AnimatedStrokeCheck(
                        checked = selected,
                        size = 24.dp,
                        checkedContainerColor = palette.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        EditorialCard {
            Text(
                text = "Karbonhidrat Tercihin",
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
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
            if (preferences.dietPreference == DietPreference.DUSUK_KARBONHIDRAT) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Düşük karbonhidrat seçili: Düşük karbonhidratlı sebze, yumurta ve et tabakları önceliklenir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.sage
                )
            }
        }
    }
}

private fun dietIcon(diet: DietPreference): ImageVector = when (diet) {
    DietPreference.STANDART -> Icons.Rounded.Restaurant
    DietPreference.YUKSEK_PROTEIN -> Icons.Rounded.FitnessCenter
    DietPreference.AKDENIZ -> Icons.Rounded.WaterDrop
    DietPreference.VEJETARYEN -> Icons.Rounded.Spa
    DietPreference.VEGAN -> Icons.Rounded.Grass
    DietPreference.PESKETARYEN -> Icons.Rounded.SetMeal
    DietPreference.DUSUK_KARBONHIDRAT -> Icons.Rounded.Grain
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
    val motion = LocalMotionConfig.current
    var customInput by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    val totalFilters = preferences.excludedTags.size + preferences.dislikedOrAllergies.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Aktif filtre sayacı şeridi
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Çıkarılan Gruplar",
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
            MetricPill(
                label = if (totalFilters == 0) "Kısıt yok" else "$totalFilters filtre aktif",
                containerColor = if (totalFilters > 0) palette.dangerSoft else palette.surfaceWell,
                contentColor = if (totalFilters > 0) palette.danger else palette.inkSecondary,
                useMono = true
            )
        }

        // 2 sütunlu ikonlu UI kartları
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ExclusionTag.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { tag ->
                        val blocked = tag in preferences.excludedTags
                        val cardBg by animateColorAsState(
                            targetValue = if (blocked) palette.dangerSoft else palette.surface,
                            animationSpec = motion.softTween(160),
                            label = "ExclBg"
                        )
                        val cardBorder by animateColorAsState(
                            targetValue = if (blocked) palette.danger.copy(alpha = 0.55f) else palette.borderSubtle,
                            animationSpec = motion.softTween(160),
                            label = "ExclBorder"
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = cardBg,
                            border = BorderStroke(if (blocked) 1.5.dp else 1.dp, cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onToggleExclusion(tag) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = exclusionIcon(tag),
                                    contentDescription = null,
                                    tint = if (blocked) palette.danger else palette.inkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = tag.displayName,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (blocked) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (blocked) palette.danger else palette.inkPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (blocked) {
                                    Icon(
                                        imageVector = Icons.Rounded.Block,
                                        contentDescription = null,
                                        tint = palette.danger,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Malzeme ve Alerjen Seçici (Arama + Görsel İkonlar + Özel Ekleme)
        EditorialCard {
            Text(
                text = "Sevmediğin Malzeme / Alerjen",
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Ara (ör. Mantar, Patlıcan)") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.inkMuted) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Temizle", tint = palette.inkMuted)
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.primary,
                    unfocusedBorderColor = palette.borderSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            val allOptions = remember(preferences.dislikedOrAllergies, searchQuery) {
                (RecipeCatalog.commonAllergens + preferences.dislikedOrAllergies)
                    .distinct()
                    .filter { searchQuery.isBlank() || it.contains(searchQuery.trim(), ignoreCase = true) }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allOptions.forEach { item ->
                    val blocked = item in preferences.dislikedOrAllergies
                    val bg by animateColorAsState(
                        targetValue = if (blocked) palette.dangerSoft else palette.surfaceWell,
                        animationSpec = motion.softTween(150),
                        label = "AlgBg"
                    )
                    val borderCol = if (blocked) palette.danger else palette.borderSubtle
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = bg,
                        border = BorderStroke(1.dp, borderCol),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggleAllergy(item) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            IngredientThumbnail(
                                name = item,
                                category = ShoppingCategory.SEBZE_MEYVE,
                                size = 24.dp
                            )
                            Text(
                                text = item,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (blocked) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (blocked) palette.danger else palette.inkPrimary
                            )
                            if (blocked) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = palette.danger,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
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
                    placeholder = { Text("Listede yoksa ekle (ör. Kereviz)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (customInput.isNotBlank()) {
                                onAddCustomAllergy(customInput)
                                customInput = ""
                            }
                        }
                    ),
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
                        .clip(RoundedCornerShape(12.dp))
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

private fun exclusionIcon(tag: ExclusionTag): ImageVector = when (tag) {
    ExclusionTag.DOMUZ_ETI -> Icons.Rounded.NoMeals
    ExclusionTag.KIRMIZI_ET -> Icons.Rounded.Fastfood
    ExclusionTag.KUMES -> Icons.Rounded.Restaurant
    ExclusionTag.DENIZ_URUNLERI -> Icons.Rounded.SetMeal
    ExclusionTag.GLUTEN -> Icons.Rounded.Grain
    ExclusionTag.SUT_URUNU -> Icons.Rounded.LocalDrink
    ExclusionTag.YUMURTA -> Icons.Rounded.EggAlt
    ExclusionTag.RAFINE_SEKER -> Icons.Rounded.Spa
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepKitchenEquipment(
    selected: Set<KitchenEquipment>,
    onToggleEquipment: (KitchenEquipment) -> Unit
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EditorialRuledBand(backgroundColor = palette.surface) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.padding(end = 8.dp)) {
                    Text(
                        text = if (selected.isEmpty()) {
                            "Ekipmansız pişirmesiz tarifler"
                        } else {
                            "Mevcut: ${selected.joinToString(", ") { it.displayName }}"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.inkPrimary
                    )
                    Text(
                        text = "İşaretli olmayan cihazlarla yapılan tarifler listelenmez.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                }
                MetricPill(
                    label = "${selected.size}/${KitchenEquipment.entries.size}",
                    containerColor = if (selected.isEmpty()) palette.honeySoft else palette.primarySoft,
                    contentColor = if (selected.isEmpty()) palette.honey else palette.primaryPressed,
                    useMono = true
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(KitchenEquipment.entries, key = { _, it -> it.name }) { idx, equip ->
                val isSelected = equip in selected
                val interactionSource = remember { MutableInteractionSource() }
                val bg by animateColorAsState(
                    targetValue = if (isSelected) palette.primarySoft else palette.surface,
                    animationSpec = motion.softTween(180),
                    label = "EqBg"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) palette.primary else palette.borderSubtle,
                    animationSpec = motion.softTween(180),
                    label = "EqBorder"
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = bg,
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredReveal(idx, key = "eq")
                        .rememberBouncyInteraction(interactionSource)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = { onToggleEquipment(equip) }
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            MetricPill(
                                label = if (isSelected) "Var" else "Yok",
                                containerColor = if (isSelected) palette.primary else palette.surfaceWell,
                                contentColor = if (isSelected) Color.White else palette.inkMuted,
                                modifier = Modifier.align(Alignment.TopStart)
                            )
                            EquipmentIllustration(
                                equipment = equip,
                                selected = isSelected,
                                size = 90.dp,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(top = 18.dp)
                            )
                            AnimatedStrokeCheck(
                                checked = isSelected,
                                size = 24.dp,
                                checkedContainerColor = palette.primary,
                                uncheckedContainerColor = palette.surface.copy(alpha = 0.9f),
                                modifier = Modifier.align(Alignment.TopEnd)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = equip.displayName,
                            style = MaterialTheme.typography.titleMedium,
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
}

fun formatTl(value: Int): String {
    val str = value.toString()
    return if (str.length > 3) {
        str.dropLast(3) + "." + str.takeLast(3)
    } else str
}
