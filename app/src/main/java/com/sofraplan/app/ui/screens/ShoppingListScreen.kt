package com.sofraplan.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.sofraplan.app.data.model.ShoppingCategory
import com.sofraplan.app.data.model.ShoppingLineItem
import com.sofraplan.app.data.model.UserPreferences
import com.sofraplan.app.data.model.WeeklyMealPlan
import com.sofraplan.app.data.planner.ShoppingListAggregator
import com.sofraplan.app.ui.components.EditorialRuledBand
import com.sofraplan.app.ui.components.MarketEmblem
import com.sofraplan.app.ui.components.MetricPill
import com.sofraplan.app.ui.motion.LocalMotionConfig
import com.sofraplan.app.ui.theme.LocalSofraPalette
import com.sofraplan.app.ui.theme.monoFigure
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShoppingListScreen(
    plan: WeeklyMealPlan,
    preferences: UserPreferences,
    onToggleItem: (String) -> Unit
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current

    var showOnlyRemaining by remember { mutableStateOf(false) }
    var hidePantryStaples by remember { mutableStateOf(false) }
    val collapsedCategories = remember { mutableStateMapOf<ShoppingCategory, Boolean>() }

    val allGrouped = remember(plan) {
        ShoppingListAggregator.buildCategorizedList(plan)
    }

    val allItems = remember(allGrouped) { allGrouped.values.flatten() }
    val checkedCount = allItems.count { it.isChecked }
    val totalCount = allItems.size.coerceAtLeast(1)
    val totalEstimatedTl = allItems.sumOf { it.estimatedCostTl }.roundToInt()
    val remainingTl = allItems.filter { !it.isChecked }.sumOf { it.estimatedCostTl }.roundToInt()

    val animatedProgress by animateFloatAsState(
        targetValue = checkedCount.toFloat() / totalCount.toFloat(),
        animationSpec = motion.snappySpring(),
        label = "ShoppingProgress"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Üst Market & İlerleme Bandı
        item(key = "shopping_header") {
            EditorialRuledBand(backgroundColor = palette.surface) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MarketEmblem(market = plan.market, size = 44.dp)
                        Column {
                            Text(
                                text = "Alışveriş Listesi",
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.inkPrimary
                            )
                            Text(
                                text = "${plan.market.displayName}, Hafta #${plan.weekNumber}",
                                style = MaterialTheme.typography.bodySmall.monoFigure(),
                                color = palette.inkSecondary
                            )
                        }
                    }

                    MetricPill(
                        label = "$checkedCount / ${allItems.size}",
                        containerColor = if (checkedCount == allItems.size && allItems.isNotEmpty()) palette.sageSoft else palette.primarySoft,
                        contentColor = if (checkedCount == allItems.size && allItems.isNotEmpty()) palette.sage else palette.primaryPressed,
                        useMono = true
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = palette.sage,
                    trackColor = palette.surfaceWell,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column {
                        Text("Tahmini Sepet Tutarı", style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
                        Text(
                            text = "${formatTl(totalEstimatedTl)} ₺",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold).monoFigure(),
                            color = palette.inkPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Kalan Sepet", style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
                        Text(
                            text = "${formatTl(remainingTl)} ₺ / Bütçe ${formatTl(preferences.weeklyBudgetTl)} ₺",
                            style = MaterialTheme.typography.labelMedium.monoFigure(),
                            color = if (totalEstimatedTl <= preferences.weeklyBudgetTl) palette.sage else palette.honey
                        )
                    }
                }
            }
        }

        // Hızlı Filtreler
        item(key = "filters") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = showOnlyRemaining,
                    onClick = { showOnlyRemaining = !showOnlyRemaining },
                    label = { Text("Sadece Alınacaklar") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.primarySoft,
                        selectedLabelColor = palette.primaryPressed
                    )
                )
                FilterChip(
                    selected = hidePantryStaples,
                    onClick = { hidePantryStaples = !hidePantryStaples },
                    label = { Text("Evdeki Baharat/Yağı Gizle") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.primarySoft,
                        selectedLabelColor = palette.primaryPressed
                    )
                )
            }
        }

        // Kategorize Edilmiş Çizgili Bölümler (Kart-içi-kart yok)
        allGrouped.forEach { (category, categoryItems) ->
            val filtered = categoryItems.filter { item ->
                (!showOnlyRemaining || !item.isChecked) &&
                    (!hidePantryStaples || !item.isPantryStaple)
            }
            if (filtered.isNotEmpty()) {
                item(key = "cat_${category.name}") {
                    val isCollapsed = collapsedCategories[category] == true
                    val catChecked = filtered.count { it.isChecked }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(thickness = 2.dp, color = palette.ruleStrong)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { collapsedCategories[category] = !isCollapsed }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = category.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.inkPrimary
                                )
                                MetricPill(
                                    label = "$catChecked/${filtered.size}",
                                    containerColor = palette.surfaceWell,
                                    contentColor = palette.inkSecondary,
                                    useMono = true
                                )
                            }
                            Icon(
                                imageVector = if (isCollapsed) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                                contentDescription = null,
                                tint = palette.inkSecondary
                            )
                        }

                        AnimatedVisibility(
                            visible = !isCollapsed,
                            enter = fadeIn(motion.softTween()) + expandVertically(motion.snappySpring()),
                            exit = fadeOut(motion.softTween()) + shrinkVertically(motion.snappySpring())
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.surface)
                            ) {
                                filtered.forEachIndexed { idx, item ->
                                    if (idx > 0) {
                                        HorizontalDivider(color = palette.borderSubtle)
                                    }
                                    ShoppingItemRow(
                                        item = item,
                                        onToggle = { onToggleItem(item.key) }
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
private fun ShoppingItemRow(
    item: ShoppingLineItem,
    onToggle: () -> Unit
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current

    val rowBg by animateColorAsState(
        targetValue = if (item.isChecked) palette.sageSoft.copy(alpha = 0.55f) else Color.Transparent,
        animationSpec = motion.softTween(),
        label = "RowBg"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (item.isChecked) 0.58f else 1f,
        animationSpec = motion.softTween(),
        label = "RowAlpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .background(rowBg)
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .alpha(contentAlpha),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (item.isChecked) palette.sage else palette.canvas)
                .border(
                    width = 1.5.dp,
                    color = if (item.isChecked) palette.sage else palette.inkMuted,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (item.isChecked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = palette.inkPrimary
            )
            Text(
                text = item.displayAmount + if (item.isPantryStaple) " (Evde bulunabilir)" else "",
                style = MaterialTheme.typography.bodySmall.monoFigure(),
                color = palette.inkSecondary
            )
        }

        Text(
            text = "${item.estimatedCostTl.roundToInt()} ₺",
            style = MaterialTheme.typography.labelMedium.monoFigure(),
            color = palette.inkPrimary
        )
    }
}
