package com.example.myapplication.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R

@Composable
fun ProdutoPlaceholderImage(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    categoria: String = "Limpeza",
    nomeProduto: String = ""
) {
    val volumeDetectado = extrairVolumeDoNome(nomeProduto)
    val fundoCard = Color(0xFFEEF4FB)
    val corPrincipal = Color(0xFF0D2B52)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(fundoCard),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(8.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_categories),
                contentDescription = "Casa da Faxina",
                tint = corPrincipal,
                modifier = Modifier.size(36.dp)
            )

            if (volumeDetectado.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(corPrincipal)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = volumeDetectado,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun extrairVolumeDoNome(nome: String): String {
    val lower = nome.lowercase()
    return when {
        lower.contains("5l") || lower.contains("5 litros") -> "5L"
        lower.contains("2l") || lower.contains("2 litros") -> "2L"
        lower.contains("1l") || lower.contains("1 litro") -> "1L"
        lower.contains("500ml") || lower.contains("500 ml") -> "500ml"
        lower.contains("250ml") || lower.contains("250 ml") -> "250ml"
        else -> ""
    }
}

@Preview(showBackground = true)
@Composable
fun ProdutoPlaceholderImagePreview() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
        ProdutoPlaceholderImage(categoria = "Pisos", nomeProduto = "Desengraxante 2 Litros", modifier = Modifier.size(90.dp))
        ProdutoPlaceholderImage(categoria = "Tecidos", nomeProduto = "Remove Ultra 1 Litro", modifier = Modifier.size(90.dp))
        ProdutoPlaceholderImage(categoria = "Acessórios", nomeProduto = "Rejunte 500ml", modifier = Modifier.size(90.dp))
    }
}
