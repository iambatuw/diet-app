package com.sofraplan.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.sofraplan.app.data.model.UserAccount
import com.sofraplan.app.data.model.UserPreferences
import com.sofraplan.app.ui.components.EditorialCard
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
    onToggleBatteryFriendly: (Boolean) -> Unit,
    onUpdateGeminiKey: (String) -> Unit,
    onEditPreferences: () -> Unit,
    onGenerateNewWeek: () -> Unit,
    onLogout: () -> Unit
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current
    var apiKeyDraft by remember(preferences.geminiApiKey) { mutableStateOf(preferences.geminiApiKey) }
    var savedNotice by remember { mutableStateOf(false) }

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
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = if (account?.isGuest == true) "Misafir Oturumu" else (account?.email ?: "Hesap"),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = if (account?.isGuest == true) {
                                "Tercihlerini kalıcı saklamak için e-posta ile giriş yapabilirsin."
                            } else {
                                "Yerel şifreli hesap, planların güvende"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            SofraSecondaryButton(
                text = "Çıkış Yap",
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Pil Optimizasyonu Kartı
        EditorialCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.BatterySaver,
                    contentDescription = null,
                    tint = palette.sage
                )
                Text(
                    text = "Pil Optimizasyonu & Akıllı Hareket",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Sistem pil tasarrufunu otomatik algılar; arka planda çalışan gereksiz döngüleri durdurur ve GPU kare yükünü azaltır.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text("Pil Dostu Animasyon Modu", style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary)
                    Text(
                        text = buildString {
                            append("Sistem Pil Tasarrufu: ")
                            append(if (motion.systemPowerSaveMode) "Açık" else "Kapalı")
                            if (motion.isLowBattery) append(", düşük pil algılandı")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkMuted
                    )
                }
                Switch(
                    checked = preferences.batteryFriendlyMode,
                    onCheckedChange = onToggleBatteryFriendly,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = palette.sage
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            MetricPill(
                label = if (motion.reduceMotion) "Durum: Düşük Güç / Azaltılmış Hareket Aktif" else "Durum: Pürüzsüz Pil Dengeli Motion",
                containerColor = if (motion.reduceMotion) palette.sageSoft else palette.primarySoft,
                contentColor = if (motion.reduceMotion) palette.sage else palette.primaryPressed
            )
        }

        // Aktif Plan Özeti & Düzenleme
        EditorialCard {
            Text("Aktif Plan Tercihlerin", style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            PrefRow("Market", preferences.market.displayName)
            HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            PrefRow("Kişi Sayısı", "${preferences.personCount} kişi")
            HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            PrefRow("Haftalık Bütçe", "${formatTl(preferences.weeklyBudgetTl)} ₺")
            HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            PrefRow("Hedef & Protein", "${preferences.dailyCalorieTarget} kcal / min ${preferences.dailyProteinMinGrams} g")
            HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            PrefRow("Beslenme", preferences.dietPreference.displayName)
            HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            PrefRow("Mutfak Ekipmanı", "${preferences.kitchenEquipment.size} adet seçili")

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

        // İsteğe Bağlı Gemini API Anahtarı
        EditorialCard {
            Text(
                text = "İsteğe Bağlı Gemini API Entegrasyonu",
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Boş bırakıldığında yerel akıllı planlayıcı çevrimdışı çalışır. Anahtar eklerseniz menü seçimi Gemini 2.5 Flash ile desteklenir.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = apiKeyDraft,
                onValueChange = {
                    apiKeyDraft = it
                    savedNotice = false
                },
                placeholder = { Text("AIza... (İsteğe bağlı)") },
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
                    text = "Anahtarı Kaydet",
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

        Spacer(modifier = Modifier.height(16.dp))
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
            color = palette.inkPrimary
        )
    }
}
