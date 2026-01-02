package com.nexgo.wayapos.presentation.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nexgo.wayapos.ui.theme.green
import com.nexgo.wayapos.ui.theme.green_300


@Preview
@Composable
fun PulsatingIcon(
    icon: ImageVector = Icons.Filled.Close,
    innerColor: Color = green,
    outerColor: Color = green_300
) {

    val infinitePulseAnimation = rememberInfiniteTransition()
    val sizeAnimationA = infinitePulseAnimation.animateFloat(
        initialValue = 60.dp.value,
        targetValue = 100.dp.value,
        animationSpec = InfiniteRepeatableSpec(
            tween(durationMillis = 1000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ), label = "Pulse animation"
    )

    val sizeAnimationB = infinitePulseAnimation.animateFloat(
        initialValue = 60.dp.value,
        targetValue = 100.dp.value,
        animationSpec = InfiniteRepeatableSpec(
            tween(durationMillis = 1000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ), label = "Pulse animation"
    )

    val colorAnimation = infinitePulseAnimation.animateColor(
        initialValue = innerColor,
        targetValue = MaterialTheme.colorScheme.background,
        animationSpec = InfiniteRepeatableSpec(
            tween(1000),
            repeatMode = RepeatMode.Restart
        ),
        label = "Pulse Animation"
    )

    Box(
        modifier = Modifier
            .size(width = 100.dp, height = 100.dp)
            .clip(shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {

        Spacer (
            modifier = Modifier
                .size(width = sizeAnimationA.value.dp, height = sizeAnimationA.value.dp)
                .clip(shape = CircleShape)
                .background(color = colorAnimation.value)
        )

        Spacer (
            modifier = Modifier
                .size(width = sizeAnimationB.value.dp, height = sizeAnimationB.value.dp)
                .clip(shape = CircleShape)
                .background(color = colorAnimation.value)
        )

        Box(
            modifier = Modifier
                .size(60.dp, 60.dp)
                .padding(10.dp)
                .clip(CircleShape)
                .background(color = innerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                tint = MaterialTheme.colorScheme.background,
                contentDescription = "Status Icon"
            )
        }
    }
}
