package com.example.myapplication.ui.admin

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.style.TextOverflow
import com.example.myapplication.data.local.SessionManager
import com.example.myapplication.data.model.Produto
import com.example.myapplication.ui.home.produtosExemplo
import com.example.myapplication.ui.theme.AmareloDestaque
import com.example.myapplication.ui.theme.AzulPrimario
import com.example.myapplication.ui.theme.BordaAzulSuave
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.TextoEscuro
import com.example.myapplication.ui.theme.TextoSecundario
import java.text.NumberFormat
import java.util.Locale

private val AzulPainel = AzulPrimario
private val AmareloPainel = AmareloDestaque
private val FundoPainel = Color(0xFFF8FAFC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    products: List<Produto> = produtosExemplo,
    onBack: () -> Unit,
    onAddProduct: () -> Unit = {},
    onDeleteProduct: (Produto) -> Unit = {},
    onEditProduct: (Produto) -> Unit = {},
    onViewMetrics: () -> Unit = {},
    passwordChangeResult: PasswordChangeResult? = null,
    passwordChangeBusy: Boolean = false,
    onChangeMasterPassword: (String, String) -> Unit = { _, _ -> },
    onClearPasswordChangeResult: () -> Unit = {},
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab.coerceIn(0, 2)) } // 0: Produtos, 1: Pedidos, 2: Equipe
    var produtoParaExcluir by remember { mutableStateOf<Produto?>(null) }
    var mostrarConfiguracoesSenha by remember { mutableStateOf(false) }
    var mostrarAdicionarFuncionario by remember { mutableStateOf(false) }

    var nomeFuncionario by remember { mutableStateOf("") }
    var emailFuncionario by remember { mutableStateOf("") }
    var perfilFuncionario by remember { mutableStateOf("Funcionário") }

    var pedidosState by remember { mutableStateOf(SessionManager(context).listarPedidos()) }
    var equipeState by remember { mutableStateOf(SessionManager(context).listarFuncionarios()) }

    val formatoMoeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = FundoPainel,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Painel Administrativo",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        TextButton(onClick = onViewMetrics) {
                            Text("Métricas", color = AmareloPainel, fontWeight = FontWeight.Bold)
                        }
                        IconButton(
                            onClick = {
                                onClearPasswordChangeResult()
                                mostrarConfiguracoesSenha = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Segurança",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AzulPainel,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )

                // Abas de Navegação Admin (Produtos, Pedidos, Equipe)
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = AzulPainel,
                    contentColor = AmareloPainel,
                    edgePadding = 16.dp
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Produtos (${products.size})", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Pedidos (${pedidosState.size})", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Equipe (${equipeState.size})", fontWeight = FontWeight.Bold) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = onAddProduct,
                    containerColor = AmareloPainel,
                    contentColor = AzulPainel
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Adicionar Novo Produto"
                    )
                }
            } else if (selectedTab == 2) {
                FloatingActionButton(
                    onClick = { mostrarAdicionarFuncionario = true },
                    containerColor = AmareloPainel,
                    contentColor = AzulPainel
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Adicionar Funcionário"
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> {
                // ── ABA 0: PRODUTOS ──────────────────────────────────────────
                if (products.isEmpty()) {
                    Text(
                        text = "Nenhum produto cadastrado.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(innerPadding)
                            .padding(24.dp),
                        color = Color.DarkGray,
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(products, key = { it.id }) { product ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, BordaAzulSuave),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = product.nome,
                                        modifier = Modifier.weight(1f),
                                        color = Color(0xFF25232A),
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 16.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (product.precoSobConsulta) {
                                            "Sob consulta"
                                        } else {
                                            formatoMoeda.format(product.preco)
                                        },
                                        modifier = Modifier.padding(start = 12.dp),
                                        color = AzulPainel,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    IconButton(onClick = { onEditProduct(product) }) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Editar ${product.nome}",
                                            tint = AzulPainel
                                        )
                                    }
                                    IconButton(
                                        onClick = { produtoParaExcluir = product }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Excluir ${product.nome}",
                                            tint = Color(0xFFB3261E)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // ── ABA 1: PEDIDOS DOS CLIENTES ──────────────────────────────
                if (pedidosState.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = "📦", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Nenhum pedido recebido ainda.",
                            color = Color.DarkGray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Os pedidos confirmados pelos clientes aparecerão aqui.",
                            color = TextoSecundario,
                            fontSize = 13.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(pedidosState, key = { it.protocolo }) { pedido ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, BordaAzulSuave),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Pedido: ${pedido.protocolo}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = AzulPainel
                                        )
                                        val (corBg, corTxt) = when (pedido.status) {
                                            "Entregue" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
                                            "Cancelado" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
                                            else -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(corBg)
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = pedido.status,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = corTxt
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = "Data: ${pedido.data}", fontSize = 12.sp, color = TextoSecundario)
                                    Text(text = "Endereço: ${pedido.endereco}", fontSize = 12.sp, color = TextoSecundario)
                                    Text(
                                        text = "Total: R$ ${"%.2f".format(pedido.valorTotal).replace('.', ',')}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextoEscuro
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = Color(0xFFF0E5E9), thickness = 1.dp)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Botões para alterar status do pedido
                                    Text(
                                        text = "Atualizar Status:",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextoSecundario
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                SessionManager(context).atualizarStatusPedido(pedido.protocolo, "Em preparação")
                                                pedidosState = SessionManager(context).listarPedidos()
                                                Toast.makeText(context, "Status atualizado para Em preparação", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (pedido.status == "Em preparação") AzulPainel else Color(0xFFE3F2FD),
                                                contentColor = if (pedido.status == "Em preparação") Color.White else AzulPainel
                                            ),
                                            contentPadding = PaddingValues(4.dp)
                                        ) {
                                            Text("Preparando", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = {
                                                SessionManager(context).atualizarStatusPedido(pedido.protocolo, "Entregue")
                                                pedidosState = SessionManager(context).listarPedidos()
                                                Toast.makeText(context, "Status atualizado para Entregue", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (pedido.status == "Entregue") Color(0xFF2E7D32) else Color(0xFFE8F5E9),
                                                contentColor = if (pedido.status == "Entregue") Color.White else Color(0xFF2E7D32)
                                            ),
                                            contentPadding = PaddingValues(4.dp)
                                        ) {
                                            Text("Entregue", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = {
                                                SessionManager(context).atualizarStatusPedido(pedido.protocolo, "Cancelado")
                                                pedidosState = SessionManager(context).listarPedidos()
                                                Toast.makeText(context, "Pedido cancelado", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (pedido.status == "Cancelado") Color(0xFFC62828) else Color(0xFFFFEBEE),
                                                contentColor = if (pedido.status == "Cancelado") Color.White else Color(0xFFC62828)
                                            ),
                                            contentPadding = PaddingValues(4.dp)
                                        ) {
                                            Text("Cancelar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // ── ABA 2: EQUIPE ADMINISTRATIVA ─────────────────────────────
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF3FE)),
                            border = BorderStroke(1.dp, BordaAzulSuave)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Níveis de Permissão da Equipe",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = AzulPainel
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "• Dona / Administradora: Acesso total (produtos, preços, métricas, senha master e equipe).\n• Funcionário: Acesso operacional (cadastro de produtos e atualização de status de pedidos, sem alterar configurações financeiras).",
                                    fontSize = 12.sp,
                                    color = TextoEscuro,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    items(equipeState, key = { it.email }) { membro ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BordaAzulSuave),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = membro.nome,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = TextoEscuro
                                    )
                                    Text(
                                        text = membro.email,
                                        fontSize = 12.sp,
                                        color = TextoSecundario
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (membro.perfil.contains("Dona")) Color(0xFFFFF8E1) else Color(0xFFEFEBE9))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = membro.perfil,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (membro.perfil.contains("Dona")) Color(0xFFF57F17) else Color(0xFF4E342E)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarAdicionarFuncionario) {
        AlertDialog(
            onDismissRequest = { mostrarAdicionarFuncionario = false },
            title = { Text("Adicionar Novo Funcionário") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nomeFuncionario,
                        onValueChange = { nomeFuncionario = it },
                        label = { Text("Nome completo") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = emailFuncionario,
                        onValueChange = { emailFuncionario = it },
                        label = { Text("E-mail de acesso") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Text(
                        text = "Perfil: Funcionário (Acesso operacional a produtos e pedidos)",
                        fontSize = 12.sp,
                        color = TextoSecundario
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nomeFuncionario.isBlank() || emailFuncionario.isBlank()) {
                            Toast.makeText(context, "Preencha todos os campos!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        SessionManager(context).adicionarFuncionario(nomeFuncionario, emailFuncionario, "Funcionário")
                        equipeState = SessionManager(context).listarFuncionarios()
                        nomeFuncionario = ""
                        emailFuncionario = ""
                        mostrarAdicionarFuncionario = false
                        Toast.makeText(context, "Funcionário cadastrado com sucesso!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AzulPainel)
                ) {
                    Text("Adicionar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarAdicionarFuncionario = false }) {
                    Text("Cancelar")
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(18.dp)
        )
    }

    if (mostrarConfiguracoesSenha) {
        AdminPasswordChangeDialog(
            result = passwordChangeResult,
            isBusy = passwordChangeBusy,
            onSubmit = onChangeMasterPassword,
            onDismiss = {
                mostrarConfiguracoesSenha = false
                onClearPasswordChangeResult()
            }
        )
    }

    produtoParaExcluir?.let { produto ->
        AlertDialog(
            onDismissRequest = { produtoParaExcluir = null },
            title = { Text("Excluir produto?") },
            text = { Text("Tem certeza que deseja excluir este produto?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProduct(produto)
                        produtoParaExcluir = null
                    }
                ) {
                    Text("Excluir", color = Color(0xFFB3261E))
                }
            },
            dismissButton = {
                TextButton(onClick = { produtoParaExcluir = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun AdminPasswordChangeDialog(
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
                    color = Color(0xFF475569),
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
                    Text(it.message, color = AzulPainel, style = MaterialTheme.typography.bodySmall)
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
                Text(if (isBusy) "Salvando…" else "Salvar", color = AzulPainel)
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
private fun AdminPanelScreenPreview() {
    MyApplicationTheme {
        AdminPanelScreen(onBack = {})
    }
}
