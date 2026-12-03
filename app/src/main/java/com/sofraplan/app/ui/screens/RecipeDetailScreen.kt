package com.sofraplan.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sofraplan.app.data.model.IngredientItem
import com.sofraplan.app.data.model.Recipe
import com.sofraplan.app.data.planner.ShoppingListAggregator
import com.sofraplan.app.ui.components.DishArtwork
import com.sofraplan.app.ui.components.EditorialCard
import com.sofraplan.app.ui.components.EditorialRuledBand
import com.sofraplan.app.ui.components.MetricPill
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

        // Yemek Görseli & Makro Bandı
        item(key = "hero") {
            EditorialRuledBand(backgroundColor = palette.surface) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DishArtwork(
                        style = recipe.dishVisualStyle,
                        primaryHex = recipe.primaryColorHex,
                        accentHex = recipe.accentColorHex,
                        size = 96.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        FlowRow(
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
                                containerColor = palette.surfaceWell,
                                contentColor = palette.inkSecondary,
                                useMono = true
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = recipe.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.inkPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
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

        // Kişi Sayısına Göre Ölçeklenmiş Malzeme Listesi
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
                    text = "Salça, baharat ve tüm porsiyon ölçüleri $personCount kişiye göre uyarlanmıştır.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))

                recipe.ingredients.forEachIndexed { idx, item ->
                    if (idx > 0) {
                        HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
                    }
                    IngredientRow(item = item, personCount = personCount)
                }
            }
        }

        // Adım Adım Yapılış
        item(key = "steps_title") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Adım Adım Yapılışı",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = palette.inkMuted, modifier = Modifier.size(16.dp))
                    Text("${recipe.prepMinutes} dakika", style = MaterialTheme.typography.bodySmall.monoFigure(), color = palette.inkSecondary)
                }
            }
        }

        itemsIndexed(recipe.steps, key = { index, _ -> "step_$index" }) { index, stepText ->
            EditorialCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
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
                    Text(
                        text = stepText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.inkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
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
    personCount: Int
) {
    val palette = LocalSofraPalette.current
    val scaledAmount = ShoppingListAggregator.formatAmount(item.amountPerPerson * personCount, item.unit)
    val measureNote = if (personCount == 1) {
        item.householdMeasurePerPerson
    } else {
        "${personCount}x (${item.householdMeasurePerPerson})"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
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
            containerColor = palette.surfaceWell,
            contentColor = palette.inkPrimary,
            useMono = true
        )
    }
}
