package com.sofraplan.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sofraplan.app.data.model.UserAccount
import com.sofraplan.app.data.model.UserPreferences
import com.sofraplan.app.ui.components.EditorialCard
import com.sofraplan.app.ui.components.MarketEmblem
import com.sofraplan.app.ui.components.MetricPill
import com.sofraplan.app.ui.components.SofraPrimaryButton
import com.sofraplan.app.ui.components.SofraSecondaryButton
import com.sofraplan.app.ui.motion.LocalMotionConfig
import com.sofraplan.app.ui.theme.LocalSofraPalette
import com.sofraplan.app.ui.theme.monoFigure

@Composable
fun ProfileSettingsScreen(
    account: UserAccount?,
    preferences: UserPreferences,
    onUpdateGeminiKey: (String) -> Unit,
    onEditPreferences: () -> Unit,
    onGenerateNewWeek: () -> Unit,
    onLogout: () -> Unit,
    onUpdateBudget: ((Int) -> Unit)? = null
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current
    val focusManager = LocalFocusManager.current
    var apiKeyDraft by remember(preferences.geminiApiKey) { mutableStateOf(preferences.geminiApiKey) }
    var savedNotice by remember { mutableStateOf(false) }
    var showAdvanced by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var budgetDraft by remember(preferences.weeklyBudgetTl) { mutableStateOf(preferences.weeklyBudgetTl.toString()) }

    val equipSummary = remember(preferences.kitchenEquipment) {
        if (preferences.kitchenEquipment.isEmpty()) {
            "Pişirmesiz"
        } else {
            preferences.kitchenEquipment.joinToString(", ") { it.displayName }
        }
    }
    val filterCount = preferences.excludedTags.size + preferences.dislikedOrAllergies.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Profil & Ayarlar",
            style = MaterialTheme.typography.headlineMedium,
            color = palette.inkPrimary
        )

        // Hesap Kartı
        EditorialCard(contentPadding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(30.dp)
                )
                Column {
                    Text(
                        text = if (account?.isGuest == true) "Misafir Oturumu" else (account?.email ?: "Hesap"),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = if (account?.isGuest == true) {
                            "Tercihlerini saklamak için e-posta ile giriş yap."
                        } else {
                            "Planların cihazında güvenle saklanır"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            SofraSecondaryButton(
                text = "Çıkış Yap",
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Aktif Plan Özeti & Düzenleme
        EditorialCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Aktif Plan Tercihlerin", style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                MarketEmblem(market = preferences.market, size = 34.dp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            PrefRow("Market", preferences.market.displayName)
            HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            PrefRow("Kişi Sayısı", "${preferences.personCount} kişi" + if (preferences.hasKids) " (Çocuklu)" else "")
            HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .then(
                        if (onUpdateBudget != null) {
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    budgetDraft = preferences.weeklyBudgetTl.toString()
                                    showBudgetDialog = true
                                }
                        } else Modifier
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Haftalık Bütçe",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    modifier = Modifier.padding(end = 12.dp)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${formatTl(preferences.weeklyBudgetTl)} ₺",
                        style = MaterialTheme.typography.titleSmall.monoFigure(),
                        color = palette.inkPrimary
                    )
                    if (onUpdateBudget != null) {
                        MetricPill(
                            label = "Yaz",
                            containerColor = palette.primarySoft,
                            contentColor = palette.primaryPressed
                        )
                    }
                }
            }
            HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            PrefRow("Hedef & Protein", "${preferences.dailyCalorieTarget} kcal / min ${preferences.dailyProteinMinGrams} g")
            HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            PrefRow("Beslenme", preferences.dietPreference.displayName)
            HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            PrefRow("Filtre & Alerjen", if (filterCount == 0) "Kısıt yok" else "$filterCount filtre aktif")
            HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            PrefRow("Mutfak Ekipmanı", equipSummary)

            Spacer(modifier = Modifier.height(16.dp))

            SofraPrimaryButton(
                text = "Gelecek Hafta İçin Yeni Menü Oluştur",
                onClick = onGenerateNewWeek
            )
            Spacer(modifier = Modifier.height(10.dp))
            SofraSecondaryButton(
                text = "Kurulum Tercihlerini Düzenle",
                onClick = onEditPreferences,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // İsteğe Bağlı Gelişmiş Ayarlar (varsayılan kapalı, temiz arayüz)
        EditorialCard(contentPadding = PaddingValues(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showAdvanced = !showAdvanced }
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gelişmiş Planlama Ayarları",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = "İsteğe bağlı akıllı öneri anahtarı",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                }
                Icon(
                    imageVector = if (showAdvanced) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = palette.inkSecondary
                )
            }

            AnimatedVisibility(
                visible = showAdvanced,
                enter = fadeIn(motion.softTween()) + expandVertically(motion.snappySpring()),
                exit = fadeOut(motion.softTween()) + shrinkVertically(motion.snappySpring())
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = {
                            apiKeyDraft = it
                            savedNotice = false
                        },
                        label = { Text("Gemini API anahtarı") },
                        placeholder = { Text("İsteğe bağlı API anahtarı") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.primary,
                            unfocusedBorderColor = palette.borderSubtle
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SofraSecondaryButton(
                            text = "Kaydet",
                            onClick = {
                                onUpdateGeminiKey(apiKeyDraft)
                                savedNotice = true
                            }
                        )
                        if (savedNotice) {
                            Text(
                                text = "Kaydedildi",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.sage
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showBudgetDialog && onUpdateBudget != null) {
        val parsed = budgetDraft.toIntOrNull()
        val isValid = parsed != null && parsed in 500..50000
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            containerColor = palette.surface,
            title = {
                Text(
                    text = "Haftalık Bütçeyi Yaz",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Yeni haftalık bütçenizi 500 ₺ – 50.000 ₺ arasında girin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                    OutlinedTextField(
                        value = budgetDraft,
                        onValueChange = { budgetDraft = it.filter { ch -> ch.isDigit() }.take(5) },
                        suffix = { Text("₺", style = MaterialTheme.typography.titleMedium.monoFigure()) },
                        singleLine = true,
                        isError = budgetDraft.isNotEmpty() && !isValid,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (parsed != null && parsed in 500..50000) {
                                    onUpdateBudget(parsed)
                                    focusManager.clearFocus()
                                    showBudgetDialog = false
                                }
                            }
                        ),
                        textStyle = MaterialTheme.typography.titleMedium.monoFigure(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.primary,
                            unfocusedBorderColor = palette.borderSubtle
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = isValid,
                    onClick = {
                        if (parsed != null) {
                            onUpdateBudget(parsed)
                        }
                        showBudgetDialog = false
                    }
                ) {
                    Text("Kaydet", color = if (isValid) palette.primary else palette.inkMuted)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) {
                    Text("İptal", color = palette.inkSecondary)
                }
            }
        )
    }
}

@Composable
private fun PrefRow(label: String, value: String) {
    val palette = LocalSofraPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.inkSecondary,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.monoFigure(),
            color = palette.inkPrimary,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}
