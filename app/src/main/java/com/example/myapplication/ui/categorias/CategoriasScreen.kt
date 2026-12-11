package com.example.myapplication.ui.categorias

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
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
import com.example.myapplication.ui.home.ProdutoCard
import com.example.myapplication.ui.theme.AmareloDestaque
import com.example.myapplication.ui.theme.AzulEscuro
import com.example.myapplication.ui.theme.AzulPrimario
import com.example.myapplication.ui.theme.BordaAzulSuave
import com.example.myapplication.ui.theme.BordaCinza
import com.example.myapplication.ui.theme.FundoBranco
import com.example.myapplication.ui.theme.FundoPrincipal
import com.example.myapplication.ui.theme.FundoRosaMascote
import com.example.myapplication.ui.theme.FundoRosaBochechaSuave
import com.example.myapplication.ui.theme.FundoNevoaAzul
import com.example.myapplication.ui.theme.FundoSoproVerde
import com.example.myapplication.ui.theme.AzulSafiraProfundo
import com.example.myapplication.ui.theme.AzulOceano
import com.example.myapplication.ui.theme.OuroChampanhe
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.TextoEscuro
import com.example.myapplication.ui.theme.TextoSecundario
import com.example.myapplication.ui.theme.VermelhoFaixa
import com.example.myapplication.util.WhatsAppHelper

// ─── Dados ───────────────────────────────────────────────────────────────────

val todosProdutosCategorias = listOf(
    Produto(
        id = "1",
        nome = "Desengraxante 2 Litros",
        preco = 29.99,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Ação profunda na remoção de óleos, graxas e sujeiras pesadas.",
        emPromocao = true,
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "2",
        nome = "Sabão de Querosene",
        preco = 39.99,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Limpeza pesada e brilho com o poder do querosene tradicional.",
        maisVendido = true,
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "3",
        nome = "Remove Ultra 1 Litro",
        preco = 48.99,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Removedor concentrado para ceras antigas e incrustações difíceis.",
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "4",
        nome = "Rejunte 500ml",
        preco = 32.90,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Limpador especializado para clarear e renovar rejuntes encardidos.",
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "5",
        nome = "Lavador com Cera 2 Litros",
        preco = 54.99,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Lava, limpa e deixa uma película protetora de brilho no piso.",
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "6",
        nome = "Spray de Querosene",
        preco = 27.99,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Aplicação prática em spray para desengraxar superfícies diversas.",
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "7",
        nome = "Thunder Cerâmica 1 Litro",
        preco = 39.99,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Limpador desincrustante de alta performance para cerâmicas.",
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "8",
        nome = "Peroxilim 1 Litro",
        preco = 39.99,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Limpador multiuso à base de peróxido de hidrogênio ativo.",
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "9",
        nome = "MDF Power",
        preco = 28.99,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Limpeza segura sem danificar ou estufar móveis de MDF e laminados.",
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "10",
        nome = "Porcelanex",
        preco = 42.90,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Detergente neutro especial para brilho espelhado em porcelanatos.",
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "11",
        nome = "Super Fortão Desincrustante 2L",
        preco = 42.90,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Desincrustante ácido de ação rápida para pós-obra e sujeira pesada.",
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "12",
        nome = "Super Fortão Desincrustante 5L",
        preco = 79.99,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Versão econômica de 5 Litros para grandes áreas e pós-obra.",
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "13",
        nome = "Flash Flotador Duratto",
        preco = 25.99,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Flotador instantâneo que arrasta a sujeira sem necessidade de enxágue.",
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "14",
        nome = "Clean By Peroxy 2 Litros",
        preco = 64.99,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Limpador e desinfetante profissional com poder oxidante do peróxido.",
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "15",
        nome = "Floor Cleaner - Limpa Pisos 500ml",
        preco = 29.99,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Limpeza diária prática e cheirosa para todos os tipos de pisos.",
        fotosGaleria = emptyList()
    ),
    Produto(
        id = "16",
        nome = "Limpa Box",
        preco = 29.99,
        categoria = "Limpadores",
        imagemRes = 0,
        descricao = "Remove gordura, manchas de água e calcário de vidros e boxes de banheiro.",
        fotosGaleria = emptyList()
    )
)

// ─── Filtros da aba Categorias ────────────────────────────────────────────────

private val filtrosCategorias = listOf("Todos", "Pisos", "Tecidos", "Acessórios", "Promoções", "Mais Vendidos")

private fun String.removerAcentosCat(): String {
    val nfd = java.text.Normalizer.normalize(this, java.text.Normalizer.Form.NFD)
    return Regex("\\p{InCombiningDiacriticalMarks}+").replace(nfd, "")
}

// ─── Tela Principal ───────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriasScreen(
    modifier: Modifier = Modifier,
    products: List<Produto> = todosProdutosCategorias,
    cartItemCount: Int = 0,
    onProdutoClick: (Produto) -> Unit = {},
    onAdicionarAoCarrinho: (Produto) -> Unit = {},
    onNavigateTab: (HomeTab) -> Unit = {},
    onSearchClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    var searchQuery by remember { mutableStateOf("") }
    var filtroAtivo by remember { mutableStateOf("Todos") }

    // Limpa busca ao pressionar Voltar
    BackHandler(enabled = searchQuery.isNotEmpty()) {
        searchQuery = ""
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    // Filtragem reativa — busca tem prioridade sobre filtro rápido
    val (produtosExibidos, tituloSecao) = remember(products, filtroAtivo, searchQuery) {
        val query = searchQuery.trim()
        if (query.isNotBlank()) {
            val queryLimpa = query.removerAcentosCat()
            val resultado = products.filter {
                it.nome.removerAcentosCat().contains(queryLimpa, ignoreCase = true) ||
                it.categoria.removerAcentosCat().contains(queryLimpa, ignoreCase = true) ||
                it.descricao.removerAcentosCat().contains(queryLimpa, ignoreCase = true)
            }
            val contagem = if (resultado.size == 1) "1 produto encontrado" else "${resultado.size} produtos encontrados"
            Pair(resultado, "Resultados para \"$query\" ($contagem)")
        } else {
            val lista = when (filtroAtivo) {
                "Pisos"        -> products.filter { it.categoria.contains("Piso", ignoreCase = true) || it.categoria == "Limpadores" || it.id in listOf("1", "2", "3", "4", "5", "7", "10", "11", "12", "15") }
                "Tecidos"      -> products.filter { it.categoria.contains("Tecido", ignoreCase = true) || it.id in listOf("8", "13", "14") }
                "Acessórios"   -> products.filter { it.categoria.contains("Acessóri", ignoreCase = true) || it.id in listOf("6", "9", "16") }
                "Promoções"    -> products.filter { it.emPromocao || it.preco <= 30.0 }
                "Mais Vendidos"-> products.filter { it.maisVendido || it.id in listOf("1", "2", "3", "5", "6", "9") }
                else           -> products
            }
            val titulo = when (filtroAtivo) {
                "Todos"        -> "Todos os Produtos"
                "Promoções"    -> "Promoções em Destaque"
                "Mais Vendidos"-> "Mais Vendidos"
                else           -> "Categoria: $filtroAtivo"
            }
            Pair(lista, titulo)
        }
    }

    val bodyGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFF8FAFC),
            Color(0xFFF1F5F9),
            Color.White
        )
    )

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        topBar = {
            val colors = MaterialTheme.colorScheme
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
                            start = Offset(0f, lineY),
                            end = Offset(size.width, lineY),
                            strokeWidth = lineHeight
                        )
                    },
                scrollBehavior = scrollBehavior,
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "CASA DA FAXINA",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.24f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 4f
                                )
                            )
                        )
                        Text(
                            text = "PRODUTOS DE LIMPEZA",
                            color = OuroChampanhe,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.1.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (searchQuery.isNotEmpty()) {
                                searchQuery = ""
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            } else {
                                WhatsAppHelper.abrirSuporte(context)
                            }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (searchQuery.isNotEmpty()) {
                                    R.drawable.ic_arrow_back
                                } else {
                                    R.drawable.ic_whatsapp
                                }
                            ),
                            contentDescription = if (searchQuery.isNotEmpty()) {
                                "Sair da busca"
                            } else {
                                "WhatsApp"
                            },
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                actions = {
                    if (searchQuery.isNotEmpty()) {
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
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = { onNavigateTab(HomeTab.CARRINHO) },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_cart),
                                contentDescription = "Carrinho",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        CircularCartBadge(
                            count = cartItemCount,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-1).dp, y = 2.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            CategoriasBottomBar(
                selectedTab = HomeTab.CATEGORIAS,
                cartBadgeCount = cartItemCount,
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
            Spacer(modifier = Modifier.height(14.dp))

            // ── 1. Barra de Pesquisa ──────────────────────────────────────────
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = {
                    Text(
                        text = "Buscar em Categorias...",
                        color = TextoSecundario,
                        fontSize = 14.sp
                    )
                },
                leadingIcon = {
                    IconButton(onClick = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = "Buscar",
                            tint = AzulPrimario,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_close),
                                contentDescription = "Limpar busca",
                                tint = TextoSecundario,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(26.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = FundoBranco,
                    unfocusedContainerColor = FundoBranco,
                    focusedBorderColor = AzulPrimario,
                    unfocusedBorderColor = BordaAzulSuave,
                    focusedTextColor = TextoEscuro,
                    unfocusedTextColor = TextoEscuro
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // ── 2. Filtros rápidos em pílulas (só aparece quando não está buscando) ──
            if (searchQuery.isBlank()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
                ) {
                    items(filtrosCategorias) { filtro ->
                        val isAtivo = filtro == filtroAtivo
                        val isPromo = filtro == "Promoções"
                        val containerBg = when {
                            isAtivo && isPromo -> AmareloDestaque
                            isAtivo -> AzulPrimario
                            else -> FundoBranco
                        }
                        val borderColor = when {
                            isAtivo && isPromo -> AmareloDestaque
                            isAtivo -> AzulPrimario
                            else -> BordaAzulSuave
                        }
                        val textColor = when {
                            isAtivo && isPromo -> AzulEscuro
                            isAtivo -> Color.White
                            else -> TextoEscuro
                        }

                        Box(
                            modifier = Modifier
                                .shadow(if (isAtivo) 2.dp else 0.dp, RoundedCornerShape(20.dp))
                                .clip(RoundedCornerShape(20.dp))
                                .background(containerBg)
                                .border(
                                    width = 1.dp,
                                    color = borderColor,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true, color = if (isAtivo) Color.White else AzulPrimario),
                                    onClick = { filtroAtivo = filtro }
                                )
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filtro,
                                fontSize = 13.sp,
                                fontWeight = if (isAtivo) FontWeight.Bold else FontWeight.Medium,
                                color = textColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // ── 3. Título da seção + "Ver todos >" ───────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tituloSecao,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoEscuro
                )
                Text(
                    text = "Ver todos >",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AzulPrimario,
                    modifier = Modifier.clickable { filtroAtivo = "Todos" }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ── 4. Grade 2 colunas de produtos ───────────────────────────────
            if (produtosExibidos.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = FundoBranco),
                    border = BorderStroke(1.dp, BordaAzulSuave),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🔍", fontSize = 40.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Nenhum produto encontrado para \"$searchQuery\"",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoEscuro,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tente 'laminado', 'tapete', 'porcelanato' ou 'mop'.",
                            fontSize = 12.sp,
                            color = TextoSecundario,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                val rows = produtosExibidos.chunked(2)
                rows.forEach { par ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProdutoCard(
                            produto = par[0],
                            modifier = Modifier.weight(1f),
                            onClick = { onProdutoClick(par[0]) },
                            onAdicionarClick = { onAdicionarAoCarrinho(par[0]) }
                        )
                        if (par.size > 1) {
                            ProdutoCard(
                                produto = par[1],
                                modifier = Modifier.weight(1f),
                                onClick = { onProdutoClick(par[1]) },
                                onAdicionarClick = { onAdicionarAoCarrinho(par[1]) }
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── 5. Card da Sarinha (atendimento WhatsApp) ─────────────────────
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { WhatsAppHelper.abrirSuporte(context) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = FundoBranco),
                border = BorderStroke(1.dp, BordaAzulSuave),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color(0xFF25D366).copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_whatsapp),
                            contentDescription = "WhatsApp Sarinha",
                            tint = Color(0xFF25D366),
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dúvidas? Fale com a Casa da Faxina!",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoEscuro
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Ajuda personalizada para escolher o produto ideal para o seu piso ou tecido.",
                            fontSize = 12.sp,
                            color = TextoSecundario,
                            lineHeight = 16.sp
                        )
                    }

                    Text(
                        text = "Chamar >",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulPrimario
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// ─── Bottom Bar ───────────────────────────────────────────────────────────────

@Composable
fun CategoriasBottomBar(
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
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AzulPrimario,
                    selectedTextColor = AzulPrimario,
                    unselectedIconColor = TextoSecundario,
                    unselectedTextColor = TextoSecundario,
                    indicatorColor = Color(0xFFF3E8CB)
                )
            )
        }
    }
}

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(
    name = "Categorias - Celular Real",
    showBackground = true,
    showSystemUi = true,
    device = Devices.PIXEL_7
)
@Composable
fun CategoriasScreenPreview() {
    MyApplicationTheme {
        CategoriasScreen()
    }
}
