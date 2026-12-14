package com.example.study.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * 3D 翻转卡片容器：通过 graphicsLayer.rotationY 实现翻转，
 * 正面在 0°~90° 显示，背面旋转 180° 后显示（避免背面文字镜像）。
 */
@Composable
fun FlipCard(
    flipped: Boolean,
    onFlip: () -> Unit,
    modifier: Modifier = Modifier,
    front: @Composable () -> Unit,
    back: @Composable () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "flip-card"
    )
    // 翻转过程中轻微收窄，形成更深的空间层次
    val depthScale = 1f - 0.045f * kotlin.math.abs(
        kotlin.math.sin(Math.toRadians(rotation.toDouble())).toFloat()
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
                scaleX = depthScale
                scaleY = depthScale
            }
            .clickable(onClick = onFlip)
    ) {
        if (rotation <= 90f) {
            Box(modifier = Modifier.fillMaxSize()) { front() }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            ) { back() }
        }
    }
}
