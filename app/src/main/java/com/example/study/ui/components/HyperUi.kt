package com.example.study.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.study.ui.theme.DuoBorder
import com.example.study.ui.theme.DuoCard
import com.example.study.ui.theme.DuoGreen
import com.example.study.ui.theme.LocalDuoColors

private val HyperLightTop = Color(0xFFFFFBF3)
private val HyperLightMid = Color(0xFFFBF2E5)
private val HyperLightBottom = Color(0xFFF4E7D8)
private val HyperDarkTop = Color(0xFF211D1A)
private val HyperDarkMid = Color(0xFF292320)
private val HyperDarkBottom = Color(0xFF171412)

/** HyperOS 风格背景渐变（用于所有主页面）。 */
@Composable
fun hyperBackgroundBrush(): Brush {
    val dark = LocalDuoColors.current.isDark
    return Brush.verticalGradient(
        listOf(
            if (dark) HyperDarkTop else HyperLightTop,
            if (dark) HyperDarkMid else HyperLightMid,
            if (dark) HyperDarkBottom else HyperLightBottom
        )
    )
}

/** HyperOS 风格：柔和纵向渐变 + 两处低饱和主题色环境光。 */
@Composable
fun HyperBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val dark = LocalDuoColors.current.isDark
    val accent = DuoGreen
    val brush = hyperBackgroundBrush()
    Box(modifier = modifier.fillMaxSize().background(brush)) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = if (dark) 0.12f else 0.13f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.05f),
                    radius = size.width * 0.62f
                ),
                radius = size.width * 0.62f,
                center = Offset(size.width * 0.92f, size.height * 0.05f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = if (dark) 0.07f else 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.04f, size.height * 0.72f),
                    radius = size.width * 0.5f
                ),
                radius = size.width * 0.5f,
                center = Offset(size.width * 0.04f, size.height * 0.72f)
            )
        }
        content()
    }
}

/** HyperOS 风格卡片：大圆角、低对比细边、柔和悬浮阴影。 */
@Composable
fun Modifier.hyperCard(
    shape: Shape = RoundedCornerShape(24.dp),
    color: Color = DuoCard,
    elevation: Dp = 10.dp
): Modifier {
    val dark = LocalDuoColors.current.isDark
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (dark) 0.32f else 0.08f),
            spotColor = Color.Black.copy(alpha = if (dark) 0.38f else 0.10f)
        )
        .clip(shape)
        .background(color)
        .border(1.dp, DuoBorder.copy(alpha = if (dark) 0.55f else 0.45f), shape)
}
