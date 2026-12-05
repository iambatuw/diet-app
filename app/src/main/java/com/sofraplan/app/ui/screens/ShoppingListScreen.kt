package com.sofraplan.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.sofraplan.app.data.model.MarketBasketQuote
import com.sofraplan.app.data.model.ShoppingCategory
import com.sofraplan.app.data.model.ShoppingLineItem
import com.sofraplan.app.data.model.UserPreferences
import com.sofraplan.app.data.model.WeeklyMealPlan
import com.sofraplan.app.data.planner.ShoppingListAggregator
import com.sofraplan.app.ui.components.EditorialCard
import com.sofraplan.app.ui.components.EditorialRuledBand
import com.sofraplan.app.ui.components.IngredientThumbnail
import com.sofraplan.app.ui.components.MarketEmblem
import com.sofraplan.app.ui.components.MetricPill
import com.sofraplan.app.ui.components.SofraSecondaryButton
import com.sofraplan.app.ui.motion.AnimatedCounterText
import com.sofraplan.app.ui.motion.AnimatedStrokeCheck
import com.sofraplan.app.ui.motion.LocalMotionConfig
import com.sofraplan.app.ui.theme.LocalSofraPalette
import com.sofraplan.app.ui.theme.monoFigure
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun ShoppingListScreen(
    plan: WeeklyMealPlan,
    preferences: UserPreferences,
    onToggleItem: (String) -> Unit,
    onToggleHomeInventory: (String) -> Unit = {},
    onClearHomeInventory: () -> Unit = {}
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current

    var showOnlyRemaining by remember { mutableStateOf(false) }
    var hidePantryStaples by remember { mutableStateOf(false) }
    var showMarketCompare by remember { mutableStateOf(false) }
    var showHomeInventory by remember { mutableStateOf(true) }
    val collapsedCategories = remember { mutableStateMapOf<ShoppingCategory, Boolean>() }

    // Plan, seçili market veya evde bulunanlar değiştiğinde liste ve market kıyaslaması anında güncellenir
    val allGrouped = remember(plan, preferences.homeInventoryKeys) {
        ShoppingListAggregator.buildCategorizedList(plan, preferences.homeInventoryKeys)
    }
    val marketQuotes = remember(plan, preferences.homeInventoryKeys) {
        ShoppingListAggregator.compareMarketBaskets(plan, preferences.homeInventoryKeys)
    }

    val allItems = remember(allGrouped) { allGrouped.values.flatten() }
    val activeItems = remember(allItems) { allItems.filter { !it.isInHomeInventory } }
    val homeItems = remember(allItems) { allItems.filter { it.isInHomeInventory } }

    val checkedCount = activeItems.count { it.isChecked }
    val totalCount = activeItems.size.coerceAtLeast(1)
    val totalEstimatedTl = activeItems.sumOf { it.estimatedCostTl }.roundToInt()
    val remainingTl = activeItems.filter { !it.isChecked }.sumOf { it.estimatedCostTl }.roundToInt()
    val homeSavingsTl = homeItems.sumOf { it.estimatedCostTl }.roundToInt()
    val withinBudget = totalEstimatedTl <= preferences.weeklyBudgetTl

    val cheapestQuote = marketQuotes.firstOrNull()
    val currentQuote = marketQuotes.firstOrNull { it.market == plan.market }

    val hasVisibleItems = remember(allGrouped, showOnlyRemaining, hidePantryStaples) {
        allGrouped.values.any { list ->
            list.any { item ->
                !item.isInHomeInventory &&
                    (!showOnlyRemaining || !item.isChecked) &&
                    (!hidePantryStaples || !item.isPantryStaple)
            }
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = if (activeItems.isEmpty()) 1f else checkedCount.toFloat() / totalCount.toFloat(),
        animationSpec = motion.snappySpring(),
        label = "ShoppingProgress"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Üst Market & Canlı Sepet Özeti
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
                        MarketEmblem(market = plan.market, size = 38.dp)
                        Column {
                            Text(
                                text = "Alışveriş Listesi",
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.inkPrimary
                            )
                            Text(
                                text = "${plan.market.displayName} · ${plan.days.size} günlük menü",
                                style = MaterialTheme.typography.bodySmall.monoFigure(),
                                color = palette.inkSecondary
                            )
                        }
                    }

                    MetricPill(
                        label = "$checkedCount / ${activeItems.size}",
                        containerColor = if (checkedCount == activeItems.size && activeItems.isNotEmpty()) palette.sageSoft else palette.primarySoft,
                        contentColor = if (checkedCount == activeItems.size && activeItems.isNotEmpty()) palette.sage else palette.primaryPressed,
                        useMono = true
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = palette.sage,
                    trackColor = palette.surfaceWell,
                    drawStopIndicator = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.padding(end = 12.dp)) {
                        Text("Tahmini Sepet Tutarı", style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
                        AnimatedCounterText(
                            text = "${formatTl(totalEstimatedTl)} ₺",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold).monoFigure(),
                            color = palette.inkPrimary
                        )
                    }
                    Column {
                        Text(
                            text = "Bütçe: ${formatTl(preferences.weeklyBudgetTl)} ₺",
                            style = MaterialTheme.typography.labelSmall.monoFigure(),
                            color = palette.inkSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AnimatedCounterText(
                                text = "Kalan ${formatTl(remainingTl)} ₺",
                                style = MaterialTheme.typography.labelLarge.monoFigure(),
                                color = if (withinBudget) palette.sage else palette.honey
                            )
                            MetricPill(
                                label = if (withinBudget) "Bütçeye Uygun" else "Bütçe Üstü",
                                containerColor = if (withinBudget) palette.sageSoft else palette.honeySoft,
                                contentColor = if (withinBudget) palette.sage else palette.honey
                            )
                        }
                    }
                }

                if (homeItems.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    MetricPill(
                        label = "Evde olan ${homeItems.size} ürün çıkarıldı (~${formatTl(homeSavingsTl)} ₺ düşüldü)",
                        containerColor = palette.sageSoft,
                        contentColor = palette.sage,
                        useMono = true
                    )
                }
            }
        }

        // Market Sepeti Fiyat Karşılaştırması
        if (activeItems.isNotEmpty() && cheapestQuote != null) {
            item(key = "market_comparison") {
                MarketComparisonCard(
                    selectedMarket = plan.market,
                    cheapestQuote = cheapestQuote,
                    currentQuote = currentQuote,
                    quotes = marketQuotes,
                    expanded = showMarketCompare,
                    onToggleExpand = { showMarketCompare = !showMarketCompare }
                )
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
                    label = { Text("Kiler Baharatını Gizle") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.primarySoft,
                        selectedLabelColor = palette.primaryPressed
                    )
                )
            }
        }

        // Kategorize Edilmiş Alışveriş Bölümleri (AnimateItem + Malzeme Görselleri)
        if (!hasVisibleItems) {
            item(key = "empty_shopping") {
                EditorialCard {
                    Text(
                        text = when {
                            allItems.isEmpty() -> "Listelenecek malzeme bulunamadı"
                            activeItems.isEmpty() -> "Tüm ürünler evde işaretlendi"
                            else -> "Filtrelere uygun kalan ürün yok"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when {
                            allItems.isEmpty() -> "Haftalık menüde tarif seçili olduğunda malzemeler burada toplanır."
                            activeItems.isEmpty() -> "Evde olanları çıkardığın için bu hafta alman gereken ürün kalmadı."
                            else -> "Tüm ürünleri işaretlemiş ya da filtrelerle gizlemiş olabilirsin."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                    if (showOnlyRemaining || hidePantryStaples) {
                        Spacer(modifier = Modifier.height(12.dp))
                        SofraSecondaryButton(
                            text = "Filtreleri Temizle",
                            onClick = {
                                showOnlyRemaining = false
                                hidePantryStaples = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            allGrouped.forEach { (category, categoryItems) ->
                val filtered = categoryItems.filter { item ->
                    !item.isInHomeInventory &&
                        (!showOnlyRemaining || !item.isChecked) &&
                        (!hidePantryStaples || !item.isPantryStaple)
                }
                if (filtered.isNotEmpty()) {
                    val isCollapsed = collapsedCategories[category] == true
                    val catChecked = filtered.count { it.isChecked }

                    item(key = "header_${category.name}") {
                        Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            HorizontalDivider(thickness = 2.dp, color = palette.ruleStrong)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { collapsedCategories[category] = !isCollapsed }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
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
                        }
                    }

                    if (!isCollapsed) {
                        itemsIndexed(filtered, key = { _, item -> item.key }) { idx, item ->
                            val shape = when {
                                filtered.size == 1 -> RoundedCornerShape(12.dp)
                                idx == 0 -> RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                                idx == filtered.lastIndex -> RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
                                else -> RoundedCornerShape(0.dp)
                            }
                            Column(
                                modifier = Modifier
                                    .animateItem(
                                        fadeInSpec = motion.softTween(180),
                                        fadeOutSpec = motion.softTween(160),
                                        placementSpec = motion.snappySpring()
                                    )
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(palette.surface)
                            ) {
                                if (idx > 0) {
                                    HorizontalDivider(color = palette.borderSubtle)
                                }
                                ShoppingItemRow(
                                    item = item,
                                    selectedMarket = plan.market,
                                    onToggle = { onToggleItem(item.key) },
                                    onMarkAtHome = { onToggleHomeInventory(item.key) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Evde Olduğu İçin Listeden Çıkarılan Ürünler
        if (homeItems.isNotEmpty()) {
            item(key = "home_inventory_section") {
                EditorialCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showHomeInventory = !showHomeInventory }
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Evde Olanlar (Listeden Çıkarıldı)",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary
                            )
                            Text(
                                text = "${homeItems.size} ürün evde · ~${formatTl(homeSavingsTl)} ₺ sepetten düşüldü",
                                style = MaterialTheme.typography.bodySmall.monoFigure(),
                                color = palette.sage
                            )
                        }
                        Icon(
                            imageVector = if (showHomeInventory) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = palette.inkSecondary
                        )
                    }

                    AnimatedVisibility(
                        visible = showHomeInventory,
                        enter = fadeIn(motion.softTween()) + expandVertically(motion.snappySpring()),
                        exit = fadeOut(motion.softTween()) + shrinkVertically(motion.snappySpring())
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            homeItems.forEachIndexed { idx, item ->
                                if (idx > 0) {
                                    HorizontalDivider(color = palette.borderSubtle)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.LineThrough),
                                            color = palette.inkSecondary
                                        )
                                        Text(
                                            text = "${item.displayAmount} · ~${item.estimatedCostTl.roundToInt()} ₺",
                                            style = MaterialTheme.typography.labelSmall.monoFigure(),
                                            color = palette.inkMuted
                                        )
                                    }
                                    Surface(
                                        onClick = { onToggleHomeInventory(item.key) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = palette.surfaceWell,
                                        border = BorderStroke(1.dp, palette.borderSubtle)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = null,
                                                tint = palette.primaryPressed,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Listeye Ekle",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.primaryPressed
                                            )
                                        }
                                    }
                                }
                            }

                            SofraSecondaryButton(
                                text = "Tümünü Alışveriş Listesine Geri Al",
                                onClick = onClearHomeInventory,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        item(key = "bottom_space") {
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun MarketComparisonCard(
    selectedMarket: com.sofraplan.app.data.model.TurkishMarket,
    cheapestQuote: MarketBasketQuote,
    currentQuote: MarketBasketQuote?,
    quotes: List<MarketBasketQuote>,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current
    val currentTotal = (currentQuote?.estimatedTotalTl ?: cheapestQuote.estimatedTotalTl).roundToInt()
    val bestTotal = cheapestQuote.estimatedTotalTl.roundToInt()
    val diffTl = (currentTotal - bestTotal).coerceAtLeast(0)

    EditorialCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onToggleExpand)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MarketEmblem(market = cheapestQuote.market, size = 34.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (cheapestQuote.market == selectedMarket) {
                        "En uygun sepet seçili marketinde (${selectedMarket.displayName})"
                    } else {
                        "Bu sepette en ucuz: ${cheapestQuote.market.displayName} (~${formatTl(bestTotal)} ₺)"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.inkPrimary
                )
                Text(
                    text = if (cheapestQuote.market != selectedMarket && diffTl > 0) {
                        "${selectedMarket.displayName} sepetine göre ~${formatTl(diffTl)} ₺ daha hesaplı · Tüm marketleri gör"
                    } else {
                        "Tüm marketlerin tahmini sepet fiyatlarını kıyasla"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.sage
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = palette.inkSecondary
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(motion.softTween()) + expandVertically(motion.snappySpring()),
            exit = fadeOut(motion.softTween()) + shrinkVertically(motion.snappySpring())
        ) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(color = palette.borderSubtle)
                quotes.forEachIndexed { idx, quote ->
                    val quoteTl = quote.estimatedTotalTl.roundToInt()
                    val delta = quoteTl - currentTotal
                    val isSelected = quote.market == selectedMarket
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) palette.primarySoft.copy(alpha = 0.45f) else Color.Transparent)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MarketEmblem(market = quote.market, size = 28.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = quote.market.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.inkPrimary
                            )
                            Text(
                                text = when {
                                    idx == 0 && isSelected -> "Seçili & En Ucuz"
                                    idx == 0 -> "En Uygun Sepet"
                                    isSelected -> "Seçili Market"
                                    delta < 0 -> "${formatTl(-delta)} ₺ daha ucuz"
                                    delta > 0 -> "+${formatTl(delta)} ₺"
                                    else -> "Aynı fiyat"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (idx == 0 || delta < 0) palette.sage else palette.inkMuted
                            )
                        }
                        Text(
                            text = "~${formatTl(quoteTl)} ₺",
                            style = MaterialTheme.typography.labelLarge.monoFigure(),
                            color = palette.inkPrimary
                        )
                    }
                }
                Text(
                    text = "Not: Birim ve sepet fiyatları marketlerin kategori ortalamalarına dayalı tahmini referanslardır.",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkMuted
                )
            }
        }
    }
}

@Composable
private fun ShoppingItemRow(
    item: ShoppingLineItem,
    selectedMarket: com.sofraplan.app.data.model.TurkishMarket,
    onToggle: () -> Unit,
    onMarkAtHome: () -> Unit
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
    val cheaperSavings = (item.estimatedCostTl - item.cheapestCostTl).roundToInt()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .background(rowBg)
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .alpha(contentAlpha),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AnimatedStrokeCheck(
            checked = item.isChecked,
            size = 24.dp,
            checkedContainerColor = palette.sage,
            uncheckedContainerColor = palette.canvas,
            uncheckedBorderColor = palette.inkMuted
        )

        IngredientThumbnail(
            name = item.name,
            category = item.category,
            size = 40.dp
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = palette.inkPrimary
            )
            Text(
                text = buildString {
                    append(item.displayAmount)
                    if (item.unitPriceLabel.isNotBlank()) {
                        append(" · ")
                        append(item.unitPriceLabel)
                    }
                },
                style = MaterialTheme.typography.bodySmall.monoFigure(),
                color = palette.inkSecondary
            )
            if (item.cheapestMarket != selectedMarket && cheaperSavings >= 1) {
                Text(
                    text = "En ucuz: ${item.cheapestMarket.displayName} (${item.cheapestUnitPriceLabel})",
                    style = MaterialTheme.typography.labelSmall.monoFigure(),
                    color = palette.sage
                )
            } else if (item.cheapestMarket == selectedMarket && item.unitPriceLabel.contains("₺/")) {
                Text(
                    text = "${selectedMarket.displayName} bu üründe en uygun",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.sage
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${item.estimatedCostTl.roundToInt()} ₺",
                style = MaterialTheme.typography.labelLarge.monoFigure(),
                color = palette.inkPrimary
            )
            Surface(
                onClick = onMarkAtHome,
                shape = RoundedCornerShape(8.dp),
                color = palette.surfaceWell,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = "Evde var, listeden çıkar",
                        tint = palette.inkSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Evde Var",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkSecondary
                    )
                }
            }
        }
    }
}
