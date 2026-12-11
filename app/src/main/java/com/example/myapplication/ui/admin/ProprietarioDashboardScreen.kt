package com.example.myapplication.ui.admin

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.local.DatabaseHelper
import com.example.myapplication.data.local.SessionManager
import com.example.myapplication.data.model.Produto
import com.example.myapplication.ui.home.produtosExemplo
import com.example.myapplication.ui.theme.AmareloDestaque
import com.example.myapplication.ui.theme.AzulOceano
import com.example.myapplication.ui.theme.AzulPrimario
import com.example.myapplication.ui.theme.AzulSafiraProfundo
import com.example.myapplication.ui.theme.BordaAzulSuave
import com.example.myapplication.ui.theme.FundoBranco
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.OuroChampanhe
import com.example.myapplication.ui.theme.TextoEscuro
import com.example.myapplication.ui.theme.TextoSecundario
import java.text.NumberFormat
import java.util.Locale

private val AzulMarinhoOwner = AzulSafiraProfundo
private val OuroOwner = OuroChampanhe
private val FundoOwner = Color(0xFFF8FAFC)

@Composable
fun ProprietarioDashboardScreen(
    products: List<Produto> = produtosExemplo,
    storeName: String = "Casa da Faxina",
    onBackToStore: () -> Unit = {},
    onOpenGestaoLoja: () -> Unit = {},
    onOpenGerenciarAdmins: () -> Unit = {},
    onOpenMetricas: () -> Unit = {},
    onOpenSuporteTecnico: () -> Unit = {},
    onOpenSegurancaSessoes: () -> Unit = {},
    passwordChangeResult: PasswordChangeResult? = null,
    passwordChangeBusy: Boolean = false,
    onChangeMasterPassword: (String, String) -> Unit = { _, _ -> },
    onClearPasswordChangeResult: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionManager = remember(context) { SessionManager(context) }
    val pedidos = remember(context) { sessionManager.listarPedidos() }
    val clientesAtivos = remember(context) {
        val cadastrados = runCatching {
            DatabaseHelper(context).listarUsuarios().count { !it.isVisitante }
        }.getOrDefault(0)
        if (cadastrados == 0 && sessionManager.existeContaCliente()) 1 else cadastrados
    }
    val funcionariosCount = remember(context) { sessionManager.listarFuncionarios().size }

    val vendasDoMes = remember(pedidos) {
        pedidos.filter { it.status != "Cancelado" }.sumOf { it.valorTotal }
    }
    val formatoMoeda = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }

    var showSuporteDialog by remember { mutableStateOf(false) }
    var showSegurancaDialog by remember { mutableStateOf(false) }
    var showAlterarSenhaDialog by remember { mutableStateOf(false) }
    var suporteTemporarioAtivo by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = FundoOwner,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(AzulMarinhoOwner, AzulOceano)
                        ),
                        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackToStore,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar para a Loja",
                            tint = Color.White
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PAINEL EXCLUSIVO • ${storeName.uppercase()}",
                            color = OuroOwner,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Painel do Proprietário — Olá, Proprietário!",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── 4 CARDS DE RESUMO ────────────────────────────────────────────
            item {
                Text(
                    text = "RESUMO EXECUTIVO",
                    color = AzulMarinhoOwner,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OwnerSummaryCard(
                        title = "Vendas do Mês",
                        value = formatoMoeda.format(vendasDoMes),
                        subtitle = "${pedidos.count { it.status != "Cancelado" }} vendas válidas",
                        icon = Icons.Default.Star,
                        highlightGold = true,
                        modifier = Modifier.weight(1f)
                    )
                    OwnerSummaryCard(
                        title = "Pedidos",
                        value = pedidos.size.toString(),
                        subtitle = "${pedidos.count { it.status == "Em preparação" }} em andamento",
                        icon = Icons.Default.ShoppingCart,
                        highlightGold = false,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OwnerSummaryCard(
                        title = "Clientes Ativos",
                        value = clientesAtivos.toString(),
                        subtitle = "Cadastrados no app",
                        icon = Icons.Default.Person,
                        highlightGold = false,
                        modifier = Modifier.weight(1f)
                    )
                    OwnerSummaryCard(
                        title = "Produtos",
                        value = products.size.toString(),
                        subtitle = "${products.count { it.emPromocao }} em promoção",
                        icon = Icons.Default.Info,
                        highlightGold = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ── BOTÃO PRINCIPAL DE ACESSO RÁPIDO À GESTÃO DA LOJA ────────────
            item {
                Button(
                    onClick = onOpenGestaoLoja,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmareloDestaque,
                        contentColor = AzulMarinhoOwner
                    )
                ) {
                    Text(
                        text = "Entrar na Gestão da Loja",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }

            // ── LISTA DE NAVEGAÇÃO DE GOVERNANÇA ─────────────────────────────
            item {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "GOVERNANÇA E MÓDULOS",
                    color = AzulMarinhoOwner,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OwnerNavCard(
                        title = "Gestão da Loja (Produtos e Pedidos)",
                        subtitle = "Catálogo, preços, promoções e status de pedidos",
                        icon = Icons.Default.ShoppingCart,
                        onClick = onOpenGestaoLoja
                    )
                    OwnerNavCard(
                        title = "Gerenciar Administradores",
                        subtitle = "$funcionariosCount membro(s) cadastrado(s) na equipe",
                        icon = Icons.Default.Person,
                        onClick = onOpenGerenciarAdmins
                    )
                    OwnerNavCard(
                        title = "Suporte Técnico (Acesso Temporário)",
                        subtitle = if (suporteTemporarioAtivo) {
                            "Acesso temporário ativo para diagnóstico"
                        } else {
                            "Liberar ou revogar acesso técnico sob demanda"
                        },
                        icon = Icons.Default.Build,
                        onClick = onOpenSuporteTecnico
                    )
                    OwnerNavCard(
                        title = "Segurança e Sessões",
                        subtitle = "Senha master PBKDF2 e sessão ativa do proprietário",
                        icon = Icons.Default.Lock,
                        onClick = onOpenSegurancaSessoes
                    )
                    OwnerNavCard(
                        title = "Relatórios e Métricas",
                        subtitle = "Acessos por tela, conversão e produtos em destaque",
                        icon = Icons.Default.Info,
                        onClick = onOpenMetricas
                    )
                }
            }
        }
    }

    if (showSuporteDialog) {
        AlertDialog(
            onDismissRequest = { showSuporteDialog = false },
            containerColor = FundoBranco,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = "Suporte Técnico (Acesso Temporário)",
                    color = AzulMarinhoOwner,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (suporteTemporarioAtivo) {
                            "Status atual: ATIVO. O suporte técnico pode acessar a gestão operacional enquanto esta liberação estiver ativa."
                        } else {
                            "Status atual: BLOQUEADO. Ative o acesso temporário apenas quando solicitar atendimento técnico."
                        },
                        color = TextoEscuro,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "O proprietário mantém controle total para revogar o acesso a qualquer momento.",
                        color = TextoSecundario,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        suporteTemporarioAtivo = !suporteTemporarioAtivo
                        Toast.makeText(
                            context,
                            if (suporteTemporarioAtivo) {
                                "Acesso temporário do Suporte Técnico ativado."
                            } else {
                                "Acesso temporário do Suporte Técnico revogado."
                            },
                            Toast.LENGTH_SHORT
                        ).show()
                        showSuporteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (suporteTemporarioAtivo) Color(0xFFB3261E) else AzulMarinhoOwner
                    )
                ) {
                    Text(
                        text = if (suporteTemporarioAtivo) "Revogar Acesso" else "Liberar Acesso",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showSuporteDialog = false }) {
                    Text("Fechar", color = AzulPrimario)
                }
            }
        )
    }

    if (showSegurancaDialog) {
        AlertDialog(
            onDismissRequest = { showSegurancaDialog = false },
            containerColor = FundoBranco,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = "Segurança e Sessões",
                    color = AzulMarinhoOwner,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "• Perfil conectado: Proprietário do Aplicativo\n• Proteção de senha: Hash PBKDF2 com salt aleatório\n• Banco local: loja_config (Room)",
                        color = TextoEscuro,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    HorizontalDivider(color = BordaAzulSuave)
                    OutlinedButton(
                        onClick = {
                            showSegurancaDialog = false
                            onClearPasswordChangeResult()
                            showAlterarSenhaDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AzulMarinhoOwner)
                    ) {
                        Text(
                            text = "Alterar Senha Master",
                            color = AzulMarinhoOwner,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSegurancaDialog = false }) {
                    Text("Fechar", color = AzulPrimario, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showAlterarSenhaDialog) {
        OwnerPasswordChangeDialog(
            result = passwordChangeResult,
            isBusy = passwordChangeBusy,
            onSubmit = onChangeMasterPassword,
            onDismiss = {
                showAlterarSenhaDialog = false
                onClearPasswordChangeResult()
            }
        )
    }
}

@Composable
private fun OwnerSummaryCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    highlightGold: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (highlightGold) AzulMarinhoOwner else FundoBranco
    val borderColor = if (highlightGold) OuroOwner else BordaAzulSuave
    val titleColor = if (highlightGold) Color.White.copy(alpha = 0.85f) else TextoSecundario
    val valueColor = if (highlightGold) OuroOwner else AzulMarinhoOwner
    val subtitleColor = if (highlightGold) Color.White.copy(alpha = 0.78f) else TextoSecundario
    val iconContainer = if (highlightGold) OuroOwner else Color(0xFFEAF2FB)

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(iconContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = AzulMarinhoOwner,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                color = titleColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                color = valueColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = subtitleColor,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OwnerNavCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = FundoBranco),
        border = BorderStroke(1.dp, BordaAzulSuave),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEAF2FB)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = AzulMarinhoOwner,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = TextoEscuro,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = TextoSecundario,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = AzulMarinhoOwner
            )
        }
    }
}

@Composable
private fun OwnerPasswordChangeDialog(
    result: PasswordChangeResult?,
    isBusy: Boolean,
    onSubmit: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Alterar senha master") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "A nova senha deve conter de 8 a 12 dígitos.",
                    color = TextoSecundario,
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { value ->
                        if (value.length <= 12 && value.all { it in '0'..'9' }) {
                            currentPassword = value
                            validationError = null
                        }
                    },
                    label = { Text("Senha atual") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { value ->
                        if (value.length <= 12 && value.all { it in '0'..'9' }) {
                            newPassword = value
                            validationError = null
                        }
                    },
                    label = { Text("Nova senha") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { value ->
                        if (value.length <= 12 && value.all { it in '0'..'9' }) {
                            confirmPassword = value
                            validationError = null
                        }
                    },
                    label = { Text("Confirmar nova senha") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                val visibleError = validationError ?: result?.takeIf { !it.success }?.message
                visibleError?.let {
                    Text(it, color = Color(0xFFB3261E), style = MaterialTheme.typography.bodySmall)
                }
                result?.takeIf { it.success }?.let {
                    Text(it.message, color = AzulMarinhoOwner, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isBusy,
                onClick = {
                    when {
                        currentPassword.isBlank() -> validationError = "Informe a senha atual."
                        newPassword.length !in 8..12 -> validationError = "A nova senha deve ter de 8 a 12 dígitos."
                        newPassword != confirmPassword -> validationError = "A confirmação da nova senha não coincide."
                        else -> {
                            validationError = null
                            onSubmit(currentPassword, newPassword)
                        }
                    }
                }
            ) {
                Text(if (isBusy) "Salvando…" else "Salvar", color = AzulMarinhoOwner)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (result?.success == true) "Concluir" else "Cancelar")
            }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ProprietarioDashboardScreenPreview() {
    MyApplicationTheme {
        ProprietarioDashboardScreen()
    }
}
