package dev.exequiel.catalog.feature.splash.presentation.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.exequiel.catalog.R
import dev.exequiel.catalog.core.presentation.theme.CatalogTheme

/**
 * La presentación: el logo de Conexa, el challenge y el autor. Los colores son
 * recursos con variante `night`, los mismos del splash del sistema, así el paso de
 * uno a otro no se nota en ningún modo.
 */
@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    val textColor = colorResource(R.color.splash_logo)
    // El texto aparece después del logo, que ya estaba en el splash del sistema.
    val textAlpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) { textAlpha.animateTo(1f, tween(durationMillis = 500, delayMillis = 150)) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorResource(R.color.splash_background)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.ic_conexa_logo),
                contentDescription = stringResource(R.string.splash_logo_description),
                modifier = Modifier.width(207.dp),
            )
            Column(
                modifier = Modifier.alpha(textAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Spacer(Modifier.height(20.dp))
                // El degradé de la marca va como filete: como color de texto sobre blanco no se lee.
                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(colorResource(R.color.conexa_cyan), colorResource(R.color.conexa_purple)),
                            ),
                        ),
                )
                Text(
                    text = stringResource(R.string.splash_challenge),
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.5.sp),
                    color = textColor.copy(alpha = 0.75f),
                )
                Text(
                    text = stringResource(R.string.splash_author),
                    style = MaterialTheme.typography.titleLarge,
                    color = textColor,
                )
            }
        }
    }
}

@Preview
@Composable
private fun SplashScreenPreview() {
    CatalogTheme {
        SplashScreen()
    }
}
