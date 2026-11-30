package com.example.myapplication

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import android.media.MediaPlayer
import android.view.HapticFeedbackConstants
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalContext
import com.example.myapplication.ui.theme.AzulSafiraProfundo
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    onNavigateNext: () -> Unit = {}
) {
    val isPreview = LocalInspectionMode.current
    val view = LocalView.current
    var entranceStarted by remember { mutableStateOf(isPreview) }
    var isExiting by remember { mutableStateOf(false) }
    var hasTriggeredNavigation by remember { mutableStateOf(false) }

    val entrance by animateFloatAsState(
        targetValue = if (entranceStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "splashEntrance"
    )

    val exitProgress by animateFloatAsState(
        targetValue = if (isExiting) 1f else 0f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "splashExit"
    )

    LaunchedEffect(Unit) {
        if (!isPreview) {
            entranceStarted = true
            // Sem som por enquanto (adicione R.raw.splash_sound ao diretório res/raw se desejar)
            delay(7000L)
            if (!isExiting && !hasTriggeredNavigation) {
                isExiting = true
            }
        }
    }

    LaunchedEffect(isExiting) {
        if (isExiting && !hasTriggeredNavigation && !isPreview) {
            delay(350L)
            if (!hasTriggeredNavigation) {
                hasTriggeredNavigation = true
                onNavigateNext()
            }
        }
    }

    val layerAlpha = (entrance * (1f - exitProgress)).coerceIn(0f, 1f)

    // Efeito de "respiração" / pulsação sutil e elegante
    val infiniteTransition = rememberInfiniteTransition(label = "splashPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    // Zoom suave de entrada (92% -> 100%) combinado com a pulsação
    val mainImageScale = (0.92f + 0.08f * entrance) * pulseScale * (1f + 0.03f * exitProgress)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF072456),
                        AzulSafiraProfundo,
                        Color(0xFF083275),
                        AzulSafiraProfundo,
                        Color(0xFF05193B)
                    )
                )
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                // Feedback tátil ao tocar na splash
                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                if (!isExiting && !hasTriggeredNavigation && !isPreview) {
                    isExiting = true
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Fundo com brilho suave
            Image(
                painter = painterResource(id = R.drawable.capa_sarinha),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = 0.35f * layerAlpha
                        scaleX = mainImageScale * 1.15f
                        scaleY = mainImageScale * 1.15f
                    },
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center
            )
            // Imagem principal com surgimento e respiração sutil
            Image(
                painter = painterResource(id = R.drawable.capa_sarinha),
                contentDescription = "Mascote e identidade visual Casa da Faxina",
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = layerAlpha
                        scaleX = mainImageScale
                        scaleY = mainImageScale
                    },
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center
            )
        }
    }
}

@Preview(
    name = "Splash - Celular Real",
    showBackground = true,
    showSystemUi = true,
    device = Devices.PIXEL_7
)
@Composable
fun SplashScreenPreview() {
    MyApplicationTheme {
        SplashScreen()
    }
}
