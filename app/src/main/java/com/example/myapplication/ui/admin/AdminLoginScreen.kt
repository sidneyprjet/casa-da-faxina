package com.example.myapplication.ui.admin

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.AmareloDestaque
import com.example.myapplication.ui.theme.AzulEscuro
import com.example.myapplication.ui.theme.AzulOceano
import com.example.myapplication.ui.theme.AzulPrimario
import com.example.myapplication.ui.theme.AzulSafiraProfundo
import com.example.myapplication.ui.theme.BordaAzulSuave
import com.example.myapplication.ui.theme.FundoBranco
import com.example.myapplication.ui.theme.FundoInput
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.OuroChampanhe
import com.example.myapplication.ui.theme.TextoEscuro
import com.example.myapplication.ui.theme.TextoSecundario

private val AzulMarinhoAdmin = AzulSafiraProfundo
private val OuroAdmin = OuroChampanhe
private val FundoAdmin = Color(0xFFF8FAFC)

@Composable
fun AdminLoginScreen(
    authViewModel: AdminAuthViewModel,
    onLoginSuccess: (AdminAccessProfile) -> Unit,
    onBackToStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by authViewModel.uiState.collectAsState()

    LaunchedEffect(authViewModel) {
        authViewModel.loginSuccess.collect { profile ->
            onLoginSuccess(profile)
        }
    }

    AdminLoginContent(
        state = state,
        onSelectProfile = authViewModel::selectProfile,
        onLogin = authViewModel::login,
        onCreateInitialConfig = authViewModel::createInitialConfig,
        onClearError = authViewModel::clearError,
        onBackToStore = onBackToStore,
        modifier = modifier
    )
}

@Composable
private fun AdminLoginContent(
    state: AdminAuthUiState,
    onSelectProfile: (AdminAccessProfile) -> Unit,
    onLogin: (String) -> Unit,
    onCreateInitialConfig: (String, String, String) -> Unit,
    onClearError: () -> Unit,
    onBackToStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nomeLoja by remember { mutableStateOf("") }
    var whatsappLoja by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }
    val firstAccess = !state.isLoading && !state.hasMasterPassword

    fun submit() {
        if (state.isLoading || state.isBusy) return
        if (firstAccess) {
            if (senha != confirmarSenha) {
                onClearError()
                return
            }
            onCreateInitialConfig(nomeLoja, whatsappLoja, senha)
        } else {
            onLogin(senha)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FundoAdmin)
            .verticalScroll(rememberScrollState())
    ) {
        // Cabeçalho Azul-Marinho com acento em Ouro
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(AzulSafiraProfundo, AzulOceano)
                    ),
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                )
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 22.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ÁREA ADMINISTRATIVA",
                    color = OuroAdmin,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.4.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Seleção de Acesso",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (firstAccess) {
                        "Escolha o perfil e configure a senha master"
                    } else if (state.storeName.isNotBlank()) {
                        "Gerencie ${state.storeName} com acesso protegido"
                    } else {
                        "Escolha seu perfil para continuar"
                    },
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (state.isLoading) {
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "Carregando configuração segura…",
                    color = TextoSecundario,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(20.dp))
                CircularProgressIndicator(color = AzulMarinhoAdmin)
            } else {
                // ── 3 CARDS DE SELEÇÃO DE ACESSO POR PERFIL ──────────────────
                Text(
                    text = "PERFIL DE ACESSO",
                    color = AzulMarinhoAdmin,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminAccessProfile.entries.forEach { profile ->
                        val isSelected = state.selectedProfile == profile
                        val icon = when (profile) {
                            AdminAccessProfile.PROPRIETARIO -> Icons.Default.Star
                            AdminAccessProfile.ADMINISTRADORA -> Icons.Default.Person
                            AdminAccessProfile.SUPORTE_TECNICO -> Icons.Default.Build
                        }
                        AccessProfileSelectionCard(
                            title = profile.cardTitle,
                            badge = profile.badgeLabel,
                            icon = icon,
                            selected = isSelected,
                            onClick = { onSelectProfile(profile) }
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ── FORMULÁRIO DE AUTENTICAÇÃO ───────────────────────────────
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = FundoBranco),
                    border = BorderStroke(1.dp, BordaAzulSuave),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Entrar como ${state.selectedProfile.badgeLabel}",
                            color = AzulMarinhoAdmin,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.selectedProfile.cardTitle,
                            color = TextoSecundario,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(16.dp))

                        val textFieldColors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AzulMarinhoAdmin,
                            unfocusedBorderColor = BordaAzulSuave,
                            focusedLabelColor = AzulMarinhoAdmin,
                            focusedContainerColor = FundoInput.copy(alpha = 0.35f),
                            unfocusedContainerColor = Color.White,
                            focusedTextColor = TextoEscuro,
                            unfocusedTextColor = TextoEscuro
                        )

                        if (firstAccess) {
                            OutlinedTextField(
                                value = nomeLoja,
                                onValueChange = {
                                    nomeLoja = it
                                    onClearError()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Nome da Loja") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = textFieldColors,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next
                                )
                            )
                            Spacer(Modifier.height(12.dp))

                            OutlinedTextField(
                                value = whatsappLoja,
                                onValueChange = {
                                    whatsappLoja = it.filter { char -> char.isDigit() || char in "+ ()-" }
                                        .take(20)
                                    onClearError()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("WhatsApp da Loja") },
                                placeholder = { Text("(11) 99999-9999") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = textFieldColors,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Next
                                )
                            )
                            Spacer(Modifier.height(12.dp))
                        }

                        OutlinedTextField(
                            value = senha,
                            onValueChange = { valor ->
                                if (valor.length <= 12 && valor.all { it in '0'..'9' }) {
                                    senha = valor
                                    onClearError()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (firstAccess) "Criar senha master" else "Senha master") },
                            supportingText = if (firstAccess) {
                                { Text("Use de 8 a 12 dígitos.") }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = textFieldColors,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = if (firstAccess) ImeAction.Next else ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { submit() }
                            )
                        )

                        if (firstAccess) {
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = confirmarSenha,
                                onValueChange = { valor ->
                                    if (valor.length <= 12 && valor.all { it in '0'..'9' }) {
                                        confirmarSenha = valor
                                        onClearError()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Confirmar senha master") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = textFieldColors,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { submit() })
                            )
                        }

                        val validationError = when {
                            firstAccess && confirmarSenha.isNotEmpty() && senha != confirmarSenha ->
                                "As senhas não coincidem."
                            else -> state.error
                        }
                        validationError?.let { error ->
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = error,
                                color = Color(0xFFB3261E),
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = { submit() },
                            enabled = !state.isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmareloDestaque,
                                contentColor = AzulEscuro
                            )
                        ) {
                            Text(
                                text = when {
                                    state.isBusy && firstAccess -> "Salvando configuração…"
                                    state.isBusy -> "Verificando…"
                                    firstAccess -> "Salvar e entrar"
                                    else -> "Entrar como ${state.selectedProfile.badgeLabel}"
                                },
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onBackToStore) {
                Text(
                    text = "Voltar para a Loja",
                    color = AzulPrimario,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AccessProfileSelectionCard(
    title: String,
    badge: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (selected) AzulMarinhoAdmin else FundoBranco
    val borderColor = if (selected) OuroAdmin else BordaAzulSuave
    val borderWidth = if (selected) 2.dp else 1.dp
    val titleColor = if (selected) Color.White else TextoEscuro
    val badgeBg = if (selected) OuroAdmin else Color(0xFFEAF2FB)
    val iconTint = AzulMarinhoAdmin

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(borderWidth, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 4.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = badge,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = titleColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 19.sp
                )
            }

            if (selected) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selecionado",
                    tint = OuroAdmin,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AdminLoginScreenPreview() {
    MyApplicationTheme {
        AdminLoginContent(
            state = AdminAuthUiState(
                isLoading = false,
                hasMasterPassword = true,
                storeName = "Casa da Faxina",
                selectedProfile = AdminAccessProfile.PROPRIETARIO
            ),
            onSelectProfile = {},
            onLogin = {},
            onCreateInitialConfig = { _, _, _ -> },
            onClearError = {},
            onBackToStore = {}
        )
    }
}
