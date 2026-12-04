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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sofraplan.app.ui.components.SofraBrandMark
import com.sofraplan.app.ui.components.SofraPrimaryButton
import com.sofraplan.app.ui.components.SofraSecondaryButton
import com.sofraplan.app.ui.motion.LocalMotionConfig
import com.sofraplan.app.ui.theme.DisplayFontFamily
import com.sofraplan.app.ui.theme.LocalSofraPalette

@Composable
fun AuthScreen(
    authError: String?,
    isLoading: Boolean,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String) -> Unit,
    onContinueAsGuest: () -> Unit,
    onClearError: () -> Unit
) {
    val palette = LocalSofraPalette.current
    val motion = LocalMotionConfig.current

    var isRegisterTab by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            // Editoryal Masthead: Özgün SofraBrandMark + Bricolage Grotesque Wordmark + Çizgi
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SofraBrandMark(size = 46.dp)
                Column {
                    Text(
                        text = "SofraPlan",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        letterSpacing = (-0.8).sp,
                        color = palette.inkPrimary
                    )
                    Text(
                        text = "Haftalık Mutfak ve Bütçe Defteri",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(thickness = 1.5.dp, color = palette.ruleStrong)
            Spacer(modifier = Modifier.height(24.dp))

            AnimatedContent(
                targetState = isRegisterTab,
                transitionSpec = {
                    fadeIn(motion.softTween()) togetherWith fadeOut(motion.softTween())
                },
                label = "AuthHeader"
            ) { registerMode ->
                Column {
                    Text(
                        text = if (registerMode) "Yeni hesap oluştur" else "Sofrana tekrar hoş geldin",
                        style = MaterialTheme.typography.displaySmall,
                        color = palette.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (registerMode) {
                            "Yalnızca e-posta adresin ve şifrenle haftalık menünü ve market listeni sakla."
                        } else {
                            "Market seçimin, bütçen ve damak zevkine göre hazırlanan haftalık planına geç."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Kayıt Ol / Giriş Yap Sekmesi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceWell)
                    .padding(4.dp)
            ) {
                AuthTabChip(
                    label = "Giriş Yap",
                    selected = !isRegisterTab,
                    onClick = {
                        isRegisterTab = false
                        onClearError()
                    },
                    modifier = Modifier.weight(1f)
                )
                AuthTabChip(
                    label = "Kayıt Ol",
                    selected = isRegisterTab,
                    onClick = {
                        isRegisterTab = true
                        onClearError()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Doğrudan kağıt zeminde açık form (gereksiz kutu içi kutu yok)
            Text(
                text = "E-posta Adresi",
                style = MaterialTheme.typography.labelMedium,
                color = palette.inkSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    if (authError != null) onClearError()
                },
                placeholder = { Text("ornek@eposta.com") },
                leadingIcon = {
                    Icon(Icons.Rounded.Email, contentDescription = null, tint = palette.inkMuted)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.primary,
                    unfocusedBorderColor = palette.borderSubtle,
                    focusedContainerColor = palette.surface,
                    unfocusedContainerColor = palette.surface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Şifre",
                style = MaterialTheme.typography.labelMedium,
                color = palette.inkSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    if (authError != null) onClearError()
                },
                placeholder = { Text(if (isRegisterTab) "En az 6 karakter" else "Şifrenizi girin") },
                leadingIcon = {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.inkMuted)
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Şifreyi Göster veya Gizle",
                            tint = palette.inkMuted
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (!isLoading) {
                            if (isRegisterTab) onRegister(email, password) else onLogin(email, password)
                        }
                    }
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.primary,
                    unfocusedBorderColor = palette.borderSubtle,
                    focusedContainerColor = palette.surface,
                    unfocusedContainerColor = palette.surface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedVisibility(visible = authError != null) {
                Surface(
                    color = palette.dangerSoft,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                ) {
                    Text(
                        text = authError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.danger,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            SofraPrimaryButton(
                text = if (isRegisterTab) "Hesap Oluştur ve Başla" else "Giriş Yap",
                enabled = !isLoading,
                onClick = {
                    if (isRegisterTab) onRegister(email, password) else onLogin(email, password)
                }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SofraSecondaryButton(
                text = "Kayıt Olmadan Misafir Olarak Devam Et",
                onClick = onContinueAsGuest,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = {
                    isRegisterTab = !isRegisterTab
                    onClearError()
                },
                modifier = Modifier.height(48.dp)
            ) {
                Text(
                    text = if (isRegisterTab) "Zaten hesabın var mı? Giriş Yap" else "Hesabın yok mu? Hemen Kayıt Ol",
                    color = palette.primaryPressed,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun AuthTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSofraPalette.current
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) palette.surface else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) palette.inkPrimary else palette.inkSecondary
        )
    }
}
