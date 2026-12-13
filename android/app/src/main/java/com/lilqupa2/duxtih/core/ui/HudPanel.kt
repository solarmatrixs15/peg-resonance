package com.lilqupa2.duxtih.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lilqupa2.duxtih.core.theme.AccentCyan
import com.lilqupa2.duxtih.core.theme.BorderCyan
import com.lilqupa2.duxtih.core.theme.GlassLow

fun DrawScope.drawCornerBrackets(
    color: Color,
    armPx: Float,
    inset: Float,
    strokePx: Float
) {
    val left = inset
    val top = inset
    val right = size.width - inset
    val bottom = size.height - inset
    drawLine(color, Offset(left, top + armPx), Offset(left, top), strokeWidth = strokePx)
    drawLine(color, Offset(left, top), Offset(left + armPx, top), strokeWidth = strokePx)
    drawLine(color, Offset(right - armPx, top), Offset(right, top), strokeWidth = strokePx)
    drawLine(color, Offset(right, top), Offset(right, top + armPx), strokeWidth = strokePx)
    drawLine(color, Offset(left, bottom - armPx), Offset(left, bottom), strokeWidth = strokePx)
    drawLine(color, Offset(left, bottom), Offset(left + armPx, bottom), strokeWidth = strokePx)
    drawLine(color, Offset(right - armPx, bottom), Offset(right, bottom), strokeWidth = strokePx)
    drawLine(color, Offset(right, bottom), Offset(right, bottom - armPx), strokeWidth = strokePx)
}

@Composable
fun HudPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    containerColor: Color = GlassLow,
    borderColor: Color = BorderCyan,
    bracketColor: Color = AccentCyan,
    bracketAlpha: Float = 0.55f,
    elevation: Dp = 12.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = elevation
    ) {
        Box {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCornerBrackets(
                    color = bracketColor.copy(alpha = bracketAlpha),
                    armPx = 18.dp.toPx(),
                    inset = 7.dp.toPx(),
                    strokePx = 1.5.dp.toPx()
                )
            }
            Box(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    }
}
