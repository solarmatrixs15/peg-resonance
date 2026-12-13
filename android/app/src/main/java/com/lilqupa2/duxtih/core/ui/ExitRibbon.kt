package com.lilqupa2.duxtih.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lilqupa2.duxtih.R
import com.lilqupa2.duxtih.core.theme.AccentCyan
import com.lilqupa2.duxtih.core.theme.AccentSuccess

@Composable
fun ExitRibbon(
    marked: List<Int>,
    claimed: List<Int>,
    modifier: Modifier = Modifier,
    gateSize: Dp = 26.dp,
    gap: Dp = 8.dp,
    contentDescription: String? = null
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        marked.forEachIndexed { position, exit ->
            val isClaimed = claimed.contains(exit)
            val accent = if (isClaimed) AccentSuccess else AccentCyan
            Box(
                modifier = Modifier
                    .size(gateSize + 10.dp)
                    .background(color = accent.copy(alpha = if (isClaimed) 0.22f else 0.08f), shape = CircleShape)
                    .border(width = 1.dp, color = accent.copy(alpha = if (isClaimed) 0.9f else 0.4f), shape = CircleShape)
                    .padding(5.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_3),
                    contentDescription = if (position == 0) contentDescription else null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(gateSize)
                        .alpha(if (isClaimed) 1f else 0.42f)
                )
            }
        }
    }
}
