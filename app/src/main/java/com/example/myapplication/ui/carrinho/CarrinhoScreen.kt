package com.example.myapplication.ui.carrinho

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import com.example.myapplication.R
import com.example.myapplication.components.CircularCartBadge
import com.example.myapplication.data.model.Produto
import com.example.myapplication.ui.home.HomeTab
import com.example.myapplication.ui.home.produtosExemplo
import com.example.myapplication.ui.theme.AmareloDestaque
import com.example.myapplication.ui.theme.AzulEscuro
import com.example.myapplication.ui.theme.AzulSafiraProfundo
import com.example.myapplication.ui.theme.AzulOceano
import com.example.myapplication.ui.theme.AzulPrimario
import com.example.myapplication.ui.theme.BordaAzulSuave
import com.example.myapplication.ui.theme.FundoBranco
import com.example.myapplication.ui.theme.OuroChampanhe
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.TextoEscuro
import com.example.myapplication.ui.theme.TextoSecundario
import com.example.myapplication.util.WhatsAppHelper

data class ItemCarrinho(
    val produto: Produto,
    val quantidade: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarrinhoScreen(
    modifier: Modifier = Modifier,
    itens: List<ItemCarrinho> = listOf(
        ItemCarrinho(produtosExemplo[0], 1),
        ItemCarrinho(produtosExemplo[1], 1)
    ),
    onIncrementItem: (ItemCarrinho) -> Unit = {},
    onDecrementItem: (ItemCarrinho) -> Unit = {},
    onRemoverItem: (ItemCarrinho) -> Unit = {},
    onLimparCarrinho: () -> Unit = {},
    onVoltar: () -> Unit = {},
    onConfirmarPedidoWhatsApp: (List<ItemCarrinho>) -> Unit = {},
    onNavigateTab: (HomeTab) -> Unit = {}
) {
    val context = LocalContext.current
    var etapaCarrinho by remember { mutableStateOf("CARRINHO") } // "CARRINHO", "CHECKOUT", "SUCESSO"
    var ruaNumero by remember { mutableStateOf("") }
    var cep by remember { mutableStateOf("") }
    var cidadeUf by remember { mutableStateOf("") }
    var protocoloGerado by remember { mutableStateOf("") }
    var enderecoConfirmado by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val bodyGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFF8FAFC),
            Color.White
        )
    )

    val subtotal = itens.sumOf { it.produto.preco * it.quantidade }
    val totalItens = itens.sumOf { it.quantidade }

    val infiniteTransition = rememberInfiniteTransition(label = "PulseRevisar")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (itens.isNotEmpty()) 1.02f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color(0xFFF8FAFC),
        topBar = {
            val headerShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            val headerGradient = Brush.verticalGradient(
                colors = listOf(AzulSafiraProfundo, AzulOceano)
            )

            CenterAlignedTopAppBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, headerShape)
                    .clip(headerShape)
                    .background(headerGradient)
                    .drawBehind {
                        val lineHeight = 1.5.dp.toPx()
                        val lineY = size.height - lineHeight / 2f
                        drawLine(
                            color = OuroChampanhe,
                            start = androidx.compose.ui.geometry.Offset(0f, lineY),
                            end = androidx.compose.ui.geometry.Offset(size.width, lineY),
                            strokeWidth = lineHeight
                        )
                    },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = when (etapaCarrinho) {
                                "CHECKOUT" -> "FINALIZAR COMPRA"
                                "SUCESSO" -> "PEDIDO CONFIRMADO"
                                else -> "CARRINHO"
                            },
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Text(
                            text = "CASA DA FAXINA",
                            color = OuroChampanhe,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.1.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (etapaCarrinho == "CHECKOUT") {
                                etapaCarrinho = "CARRINHO"
                            } else {
                                onVoltar()
                            }
                        },
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "Voltar",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { WhatsAppHelper.abrirSuporte(context) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_whatsapp),
                            contentDescription = "WhatsApp",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            )
        },
        bottomBar = {
            CarrinhoBottomBar(
                selectedTab = HomeTab.CARRINHO,
                cartBadgeCount = totalItens,
                onTabSelected = onNavigateTab
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bodyGradient)
                .padding(innerPadding)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            when (etapaCarrinho) {
                "CARRINHO" -> {
                    // ── ETAPA 1: LISTA DO CARRINHO & RESUMO ──────────────────
                    if (itens.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 60.dp, horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "🛒", fontSize = 56.sp)
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Seu carrinho está vazio",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AzulEscuro
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Adicione produtos incríveis da Casa da Faxina!",
                                    fontSize = 13.sp,
                                    color = TextoSecundario
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { onNavigateTab(HomeTab.INICIO) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                                ) {
                                    Text(
                                        "Explorar produtos",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itens.forEach { item ->
                                ItemCarrinhoCard(
                                    item = item,
                                    onIncrement = { onIncrementItem(item) },
                                    onDecrement = { onDecrementItem(item) },
                                    onRemover = { onRemoverItem(item) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Resumo de Valores
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = FundoBranco),
                            border = BorderStroke(1.dp, BordaAzulSuave),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 18.dp)
                            ) {
                                Text(
                                    text = "Resumo do pedido",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextoSecundario,
                                    letterSpacing = 0.3.sp
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                itens.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${item.quantidade}× ${item.produto.nome}",
                                            fontSize = 13.sp,
                                            color = TextoEscuro,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "R$ ${"%.2f".format(item.produto.preco * item.quantidade).replace('.', ',')}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextoEscuro
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = Color(0xFFF0E5E9), thickness = 1.dp)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Subtotal",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextoEscuro
                                    )
                                    Text(
                                        text = "R$ ${"%.2f".format(subtotal).replace('.', ',')}",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AzulPrimario
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Botão Revisar Pedido
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (itens.isEmpty()) {
                                        Toast.makeText(context, "Seu carrinho está vazio!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        etapaCarrinho = "CHECKOUT"
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .scale(pulseScale)
                                    .shadow(
                                        elevation = 14.dp,
                                        shape = RoundedCornerShape(29.dp),
                                        ambientColor = AmareloDestaque.copy(alpha = 0.6f),
                                        spotColor = AmareloDestaque.copy(alpha = 0.9f)
                                    ),
                                shape = RoundedCornerShape(29.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmareloDestaque,
                                    contentColor = TextoEscuro
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_whatsapp),
                                        contentDescription = null,
                                        tint = Color(0xFF1A1A1A),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Revisar pedido",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextoEscuro
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = ">",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AzulEscuro
                                    )
                                }
                            }
                        }
                    }
                }

                "CHECKOUT" -> {
                    // ── ETAPA 2: CHECKOUT RÁPIDO (ENDEREÇO DE ENTREGA) ─────────
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Endereço de Entrega",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulEscuro
                        )
                        Text(
                            text = "Informe onde deseja receber seus produtos de limpeza da Casa da Faxina.",
                            fontSize = 13.sp,
                            color = TextoSecundario,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        OutlinedTextField(
                            value = ruaNumero,
                            onValueChange = { ruaNumero = it },
                            label = { Text("Rua e Número (ex: Rua das Flores, 123)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next)
                        )

                        OutlinedTextField(
                            value = cep,
                            onValueChange = { cep = it },
                            label = { Text("CEP (ex: 13000-000)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
                        )

                        OutlinedTextField(
                            value = cidadeUf,
                            onValueChange = { cidadeUf = it },
                            label = { Text("Cidade / UF (ex: Campinas / SP)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Resumo rápido no checkout
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = FundoBranco),
                            border = BorderStroke(1.dp, BordaAzulSuave)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Total a pagar: R$ ${"%.2f".format(subtotal).replace('.', ',')}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AzulPrimario
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Pagamento combinado diretamente no WhatsApp oficial.",
                                    fontSize = 12.sp,
                                    color = TextoSecundario
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                if (ruaNumero.isBlank() || cep.isBlank() || cidadeUf.isBlank()) {
                                    Toast.makeText(context, "Preencha todos os campos do endereço!", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                val protocolo = "#CF" + (10000..99999).random()
                                protocoloGerado = protocolo
                                val enderecoCompleto = "$ruaNumero, CEP: $cep - $cidadeUf"
                                enderecoConfirmado = enderecoCompleto

                                // Salva o pedido no histórico local (SessionManager)
                                try {
                                    com.example.myapplication.data.local.SessionManager(context)
                                        .salvarPedido(protocolo, subtotal, enderecoCompleto)
                                } catch (_: Exception) {}

                                val usuarioLogado = com.example.myapplication.data.local.SessionManager(context).obterUsuario()

                                WhatsAppHelper.enviarPedido(
                                    context = context,
                                    itens = itens,
                                    usuario = usuarioLogado,
                                    enderecoEntrega = enderecoCompleto,
                                    protocoloPedido = protocolo
                                )
                                etapaCarrinho = "SUCESSO"
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(8.dp, RoundedCornerShape(28.dp)),
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_whatsapp),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Confirmar Pedido",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                "SUCESSO" -> {
                    // ── ETAPA 3: PEDIDO REALIZADO! ────────────────────────────
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE8F5E9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "✅", fontSize = 48.sp)
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "Pedido Realizado!",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulEscuro
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Seu pedido foi encaminhado! Conclua o envio no WhatsApp oficial e a equipe Casa da Faxina entrará em contato para confirmar entrega e pagamento.",
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = TextoSecundario,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = FundoBranco),
                            border = BorderStroke(1.dp, BordaAzulSuave)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Nº do pedido:",
                                    fontSize = 13.sp,
                                    color = TextoSecundario
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = protocoloGerado.ifBlank { "#CF26578" },
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AzulPrimario
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider(color = BordaAzulSuave)
                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF1F5F9))
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "🔒 Segurança: a Casa da Faxina nunca pede códigos ou senhas por mensagem.",
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextoSecundario,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { onNavigateTab(HomeTab.INICIO) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario)
                        ) {
                            Text(
                                text = "Continuar Comprando",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = {
                                val usuarioLogado = com.example.myapplication.data.local.SessionManager(context).obterUsuario()
                                WhatsAppHelper.enviarPedido(
                                    context = context,
                                    itens = itens,
                                    usuario = usuarioLogado,
                                    enderecoEntrega = enderecoConfirmado,
                                    protocoloPedido = protocoloGerado.ifBlank { "#CF26578" }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFF1E8E3E).copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFF1E8E3E)
                            )
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_whatsapp),
                                contentDescription = null,
                                tint = Color(0xFF1E8E3E),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Reenviar no WhatsApp Oficial",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// ── CARD DE ITEM DO CARRINHO — Premium ────────────────────────────────────────
@Composable
fun ItemCarrinhoCard(
    item: ItemCarrinho,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemover: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = FundoBranco),
        border = BorderStroke(1.dp, BordaAzulSuave),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (item.produto.imagemRes != 0) {
                    Image(
                        painter = painterResource(id = item.produto.imagemRes),
                        contentDescription = item.produto.nome,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    com.example.myapplication.components.ProdutoPlaceholderImage(
                        categoria = item.produto.categoria,
                        cornerRadius = 16.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = item.produto.nome,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextoEscuro,
                        maxLines = 2,
                        lineHeight = 19.sp,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onRemover,
                        modifier = Modifier
                            .size(32.dp)
                            .offset(x = 6.dp, y = (-4).dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Remover item",
                            tint = Color(0xFFB0BEC5),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "R$ ${"%.2f".format(item.produto.preco).replace('.', ',')}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AzulPrimario
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .shadow(2.dp, CircleShape)
                            .clip(CircleShape)
                            .background(AzulPrimario)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true, color = Color.White),
                                onClick = onDecrement
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "−",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    AnimatedContent(
                        targetState = item.quantidade,
                        transitionSpec = {
                            (scaleIn(initialScale = 0.7f) + fadeIn())
                                .togetherWith(scaleOut(targetScale = 0.7f) + fadeOut())
                        },
                        label = "Qtd"
                    ) { qtd ->
                        Text(
                            text = qtd.toString(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AzulEscuro,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .shadow(3.dp, CircleShape)
                            .clip(CircleShape)
                            .background(AmareloDestaque)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true, color = AzulEscuro),
                                onClick = onIncrement
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulEscuro
                        )
                    }
                }
            }
        }
    }
}

// ── BOTTOM BAR ────────────────────────────────────────────────────────────────
@Composable
fun CarrinhoBottomBar(
    selectedTab: HomeTab,
    cartBadgeCount: Int = 0,
    onTabSelected: (HomeTab) -> Unit
) {
    NavigationBar(
        containerColor = FundoBranco,
        tonalElevation = 8.dp,
        modifier = Modifier.shadow(8.dp)
    ) {
        HomeTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab

            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    if (tab == HomeTab.CARRINHO && cartBadgeCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = AmareloDestaque,
                                    contentColor = AzulEscuro
                                ) {
                                    Text(
                                        text = cartBadgeCount.toString(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        ) {
                            Icon(
                                painter = painterResource(id = tab.iconRes),
                                contentDescription = tab.label,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    } else {
                        Icon(
                            painter = painterResource(id = tab.iconRes),
                            contentDescription = tab.label,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = tab.label,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AzulPrimario,
                    selectedTextColor = AzulPrimario,
                    indicatorColor = Color(0xFFF3E8CB),
                    unselectedIconColor = TextoSecundario,
                    unselectedTextColor = TextoSecundario
                )
            )
        }
    }
}

// ── PREVIEW ───────────────────────────────────────────────────────────────────
@Preview(
    name = "Carrinho - Celular Real",
    showBackground = true,
    showSystemUi = true,
    device = Devices.PIXEL_7
)
@Composable
fun CarrinhoScreenPreview() {
    MyApplicationTheme {
        CarrinhoScreen()
    }
}
