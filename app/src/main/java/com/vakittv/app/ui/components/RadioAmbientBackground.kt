package com.vakittv.app.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.vakittv.app.data.model.RadioAmbientTheme
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class Particle(
    var x: Float,
    var y: Float,
    val radius: Float,
    val speedY: Float,
    val driftX: Float,
    val alpha: Float
)

/**
 * Radyo çalarken arka planda dönen, düşük RAM dostu manzara slaytı ve hafif parçacık efekti.
 */
@Composable
fun RadioAmbientBackground(
    theme: RadioAmbientTheme,
    isLowRam: Boolean,
    modifier: Modifier = Modifier
) {
    val imageUrls = remember(theme) {
        when (theme) {
            RadioAmbientTheme.WINTER_SNOW -> listOf(
                "https://images.unsplash.com/photo-1483921020237-2ff51e8e4b22?w=1280&q=75",
                "https://images.unsplash.com/photo-1517299321609-52687d1bc55a?w=1280&q=75",
                "https://images.unsplash.com/photo-1457269449834-928af64c684d?w=1280&q=75"
            )
            RadioAmbientTheme.SPRING_BLOOM -> listOf(
                "https://images.unsplash.com/photo-1462275646964-a0e3386b89fa?w=1280&q=75",
                "https://images.unsplash.com/photo-1490750967868-88aa4486c946?w=1280&q=75",
                "https://images.unsplash.com/photo-1501854140801-50d01698950b?w=1280&q=75"
            )
            RadioAmbientTheme.FIREPLACE -> listOf(
                "https://images.unsplash.com/photo-1542728928-1413d1894ed1?w=1280&q=75",
                "https://images.unsplash.com/photo-1513694203232-719a280e022f?w=1280&q=75"
            )
            RadioAmbientTheme.AUTUMN_FOREST -> listOf(
                "https://images.unsplash.com/photo-1507783548227-544c3b8fc065?w=1280&q=75",
                "https://images.unsplash.com/photo-1476820865390-c52aeebb9891?w=1280&q=75"
            )
        }
    }

    var currentIdx by remember(theme) { mutableIntStateOf(0) }

    LaunchedEffect(theme, imageUrls.size) {
        while (true) {
            delay(18_000L)
            currentIdx = (currentIdx + 1) % imageUrls.size
        }
    }

    val context = LocalContext.current

    Box(modifier = modifier.fillMaxSize()) {
        Crossfade(
            targetState = imageUrls[currentIdx],
            animationSpec = tween(durationMillis = if (isLowRam) 400 else 1400),
            label = "ambient_bg"
        ) { url ->
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(url)
                    .size(if (isLowRam) 640 else 1280, if (isLowRam) 360 else 720)
                    .build(),
                contentDescription = theme.titleTr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Okunabilirlik için karartma gradyanı
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.45f),
                            Color.Black.copy(alpha = 0.25f),
                            Color.Black.copy(alpha = 0.78f)
                        )
                    )
                )
        )

        // Düşük RAM cihazlarda bile akıcı çalışan hafif parçacık animasyonu
        if (!isLowRam) {
            val particleCount = if (theme == RadioAmbientTheme.FIREPLACE) 28 else 36
            val particles = remember(theme) {
                List(particleCount) {
                    Particle(
                        x = Random.nextFloat(),
                        y = Random.nextFloat(),
                        radius = Random.nextFloat() * 4f + 2f,
                        speedY = if (theme == RadioAmbientTheme.FIREPLACE) {
                            -(Random.nextFloat() * 0.0025f + 0.001f)
                        } else {
                            Random.nextFloat() * 0.002f + 0.0008f
                        },
                        driftX = (Random.nextFloat() - 0.5f) * 0.0008f,
                        alpha = Random.nextFloat() * 0.55f + 0.25f
                    )
                }
            }

            var frameTick by remember { mutableIntStateOf(0) }
            LaunchedEffect(theme) {
                while (true) {
                    withFrameNanos {
                        particles.forEach { p ->
                            p.y += p.speedY
                            p.x += p.driftX
                            if (p.y > 1.05f) p.y = -0.05f
                            if (p.y < -0.05f) p.y = 1.05f
                            if (p.x > 1.05f) p.x = -0.05f
                            if (p.x < -0.05f) p.x = 1.05f
                        }
                        frameTick++
                    }
                }
            }

            val particleColor = when (theme) {
                RadioAmbientTheme.WINTER_SNOW -> Color.White
                RadioAmbientTheme.SPRING_BLOOM -> Color(0xFFFFC1E3)
                RadioAmbientTheme.FIREPLACE -> Color(0xFFFF8A00)
                RadioAmbientTheme.AUTUMN_FOREST -> Color(0xFFF59E0B)
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                // frameTick okunarak hafif yeniden çizim tetiklenir
                if (frameTick >= 0) {
                    particles.forEach { p ->
                        drawCircle(
                            color = particleColor.copy(alpha = p.alpha),
                            radius = p.radius,
                            center = Offset(p.x * size.width, p.y * size.height)
                        )
                    }
                }
            }
        }
    }
}
