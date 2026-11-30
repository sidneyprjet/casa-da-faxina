package com.example.myapplication.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.R

@Composable
fun ProdutoPlaceholderImage(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    categoria: String = "Limpeza"
) {
    val cat = categoria.lowercase().trim()

    val drawableRes = when {
        cat.contains("laminado") ->
            R.drawable.produto_laminado

        cat.contains("porcelanato") ->
            R.drawable.produto_porcelanato

        cat.contains("piso") || cat.contains("cera") ->
            R.drawable.cat_pisos

        cat.contains("tapete") ->
            R.drawable.produto_tapetes

        cat.contains("tecido") || cat.contains("estofado") || cat.contains("mancha") ->
            R.drawable.cat_tecidos

        cat.contains("acess") || cat.contains("mop") || cat.contains("rodo") || cat.contains("microfibra") ->
            R.drawable.cat_acessorios

        else ->
            R.drawable.modelo_ultraluxuoso
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color(0xFFF7F9FC)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = "Produto Casa da Faxina",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProdutoPlaceholderImagePreview() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
        ProdutoPlaceholderImage(categoria = "Pisos", modifier = Modifier.size(90.dp))
        ProdutoPlaceholderImage(categoria = "Tecidos", modifier = Modifier.size(90.dp))
        ProdutoPlaceholderImage(categoria = "Acessórios", modifier = Modifier.size(90.dp))
    }
}
