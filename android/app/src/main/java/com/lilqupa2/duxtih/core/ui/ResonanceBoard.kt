package com.lilqupa2.duxtih.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.lilqupa2.duxtih.R
import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.core.theme.AccentCyan
import com.lilqupa2.duxtih.core.theme.AccentDanger
import com.lilqupa2.duxtih.core.theme.AccentSuccess
import com.lilqupa2.duxtih.core.theme.AccentViolet
import com.lilqupa2.duxtih.core.theme.BorderViolet
import com.lilqupa2.duxtih.core.theme.GlassDeep
import com.lilqupa2.duxtih.core.theme.HairLine
import com.lilqupa2.duxtih.core.theme.SurfaceHigh
import com.lilqupa2.duxtih.core.theme.TextMuted
import com.lilqupa2.duxtih.domain.model.Contact
import com.lilqupa2.duxtih.domain.model.ContactKind
import com.lilqupa2.duxtih.domain.model.Frame
import com.lilqupa2.duxtih.domain.model.PegGrid
import com.lilqupa2.duxtih.domain.model.PegOscillator
import kotlin.math.abs
import kotlin.math.roundToInt

val BOARD_FRAME = 10.dp

data class BoardRender(
    val grid: PegGrid,
    val tick: Int,
    val phaseTicks: Int,
    val orb: Frame? = null,
    val trail: List<Frame> = emptyList(),
    val ghost: List<Frame> = emptyList(),
    val path: List<Frame> = emptyList(),
    val playedUpTo: Int = -1,
    val claimed: List<Int> = emptyList(),
    val flashExit: Int = -1,
    val flashClaimed: Boolean = false,
    val contacts: List<Contact> = emptyList(),
    val overdrive: Boolean = false
)

fun boardWidthFor(availableWidth: Dp, availableHeight: Dp, maxWidth: Dp): Dp {
    val ratio = GameConfig.BOARD_H / GameConfig.BOARD_W
    val byHeight = (availableHeight - BOARD_FRAME * 2) / ratio + BOARD_FRAME * 2
    val byWidth = minOf(availableWidth, maxWidth)
    val chosen = minOf(byWidth, byHeight)
    return if (chosen < 160.dp) 160.dp else chosen
}

private fun DrawScope.drawSprite(
    image: ImageBitmap,
    centerX: Float,
    centerY: Float,
    sidePx: Float,
    alpha: Float = 1f
) {
    val side = sidePx.roundToInt().coerceAtLeast(1)
    drawImage(
        image = image,
        dstOffset = IntOffset(
            (centerX - side / 2f).roundToInt(),
            (centerY - side / 2f).roundToInt()
        ),
        dstSize = IntSize(side, side),
        alpha = alpha
    )
}

@Composable
fun ResonanceBoard(
    render: BoardRender,
    boardWidth: Dp,
    modifier: Modifier = Modifier,
    onContactTap: ((Int) -> Unit)? = null
) {
    val pegImage = ImageBitmap.imageResource(R.drawable.sprite_2)
    val damperImage = ImageBitmap.imageResource(R.drawable.sprite_4)
    val orbImage = ImageBitmap.imageResource(R.drawable.sprite_1)
    val gateImage = ImageBitmap.imageResource(R.drawable.sprite_3)

    val frameInset = BOARD_FRAME
    val innerWidth = boardWidth - frameInset * 2
    val innerHeight = innerWidth * (GameConfig.BOARD_H / GameConfig.BOARD_W)

    Surface(
        modifier = modifier.size(width = boardWidth, height = innerHeight + frameInset * 2),
        shape = RoundedCornerShape(18.dp),
        color = GlassDeep,
        border = BorderStroke(2.dp, BorderViolet),
        shadowElevation = 10.dp
    ) {
        Box(modifier = Modifier.padding(frameInset)) {
            val tapModifier = if (onContactTap != null) {
                Modifier.pointerInput(render.contacts, render.path) {
                    detectTapGestures { position ->
                        val scale = size.width / GameConfig.BOARD_W
                        var bestTick = -1
                        var bestDistance = Float.MAX_VALUE
                        render.contacts.forEach { contact ->
                            val frame = render.path.getOrNull(contact.tick)
                            if (frame != null) {
                                val distance = abs(frame.x * scale - position.x) +
                                    abs(frame.y * scale - position.y)
                                if (distance < bestDistance) {
                                    bestDistance = distance
                                    bestTick = contact.tick
                                }
                            }
                        }
                        if (bestTick >= 0) onContactTap(bestTick)
                    }
                }
            } else {
                Modifier
            }
            Canvas(
                modifier = Modifier
                    .size(width = innerWidth, height = innerHeight)
                    .then(tapModifier)
            ) {
                val scale = size.width / GameConfig.BOARD_W
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            SurfaceHigh.copy(alpha = 0.55f),
                            Color(0xFF0A0014).copy(alpha = 0.80f)
                        )
                    )
                )
                drawExitRow(gateImage, render, scale)
                drawGhost(render, scale)
                drawRecordedPath(render, scale)
                drawPegs(pegImage, damperImage, render, scale)
                drawTrail(render, scale)
                drawContactMarkers(render, scale)
                val orb = render.orb
                if (orb != null) {
                    if (render.overdrive) {
                        drawCircle(
                            color = AccentCyan.copy(alpha = 0.25f),
                            radius = GameConfig.ORB_R * 2.2f * scale,
                            center = Offset(orb.x * scale, orb.y * scale)
                        )
                    }
                    drawSprite(orbImage, orb.x * scale, orb.y * scale, GameConfig.ORB_R * 2f * scale)
                }
                drawCornerBrackets(
                    color = AccentCyan.copy(alpha = 0.55f),
                    armPx = 20.dp.toPx(),
                    inset = 4.dp.toPx(),
                    strokePx = 1.5.dp.toPx()
                )
            }
        }
    }
}

private fun DrawScope.drawExitRow(gateImage: ImageBitmap, render: BoardRender, scale: Float) {
    val top = GameConfig.EXIT_TOP * scale
    val height = GameConfig.EXIT_H * scale
    val width = GameConfig.SLOT_W * scale
    for (index in 0 until GameConfig.EXITS) {
        val left = index * width
        val marked = render.grid.markedExits.contains(index)
        val claimed = render.claimed.contains(index)
        val flashing = render.flashExit == index
        val fill = when {
            claimed -> AccentSuccess.copy(alpha = 0.26f)
            flashing && render.flashClaimed -> AccentSuccess.copy(alpha = 0.34f)
            flashing -> AccentDanger.copy(alpha = 0.34f)
            marked -> AccentCyan.copy(alpha = 0.16f)
            else -> SurfaceHigh.copy(alpha = 0.70f)
        }
        val border = when {
            claimed -> AccentSuccess
            flashing -> AccentDanger
            marked -> AccentCyan
            else -> HairLine
        }
        drawRect(
            color = fill,
            topLeft = Offset(left + 1.5f, top),
            size = Size(width - 3f, height)
        )
        drawRect(
            color = border.copy(alpha = if (marked || claimed || flashing) 0.9f else 0.5f),
            topLeft = Offset(left + 1.5f, top),
            size = Size(width - 3f, height),
            style = Stroke(width = 1.4f)
        )
        if (marked) {
            drawSprite(
                image = gateImage,
                centerX = left + width / 2f,
                centerY = top + height / 2f,
                sidePx = height * 0.76f,
                alpha = if (claimed) 1f else 0.74f
            )
        }
    }
}

private fun DrawScope.drawPegs(
    pegImage: ImageBitmap,
    damperImage: ImageBitmap,
    render: BoardRender,
    scale: Float
) {
    val side = 18f * scale
    render.grid.pegs.forEach { peg ->
        val y = PegOscillator.pegY(peg, render.tick, render.phaseTicks)
        val rising = PegOscillator.isRising(peg, render.tick, render.phaseTicks)
        val ring = when {
            peg.isDamper -> AccentDanger
            rising -> AccentCyan
            else -> TextMuted
        }
        val centerX = peg.baseX * scale
        val centerY = y * scale
        drawCircle(
            color = ring.copy(alpha = 0.16f),
            radius = side * 0.74f,
            center = Offset(centerX, centerY)
        )
        drawSprite(
            image = if (peg.isDamper) damperImage else pegImage,
            centerX = centerX,
            centerY = centerY,
            sidePx = side
        )
        drawCircle(
            color = ring.copy(alpha = if (rising || peg.isDamper) 0.95f else 0.5f),
            radius = side * 0.62f,
            center = Offset(centerX, centerY),
            style = Stroke(width = 1.4f)
        )
    }
}

private fun DrawScope.drawTrail(render: BoardRender, scale: Float) {
    val total = render.trail.size
    render.trail.forEachIndexed { index, frame ->
        val fade = (index + 1f) / (total + 1f)
        drawCircle(
            color = AccentViolet.copy(alpha = 0.45f * fade),
            radius = GameConfig.ORB_R * scale * (0.4f + 0.5f * fade),
            center = Offset(frame.x * scale, frame.y * scale)
        )
    }
}

private fun DrawScope.drawGhost(render: BoardRender, scale: Float) {
    if (render.ghost.size < 2) return
    val path = Path()
    render.ghost.forEachIndexed { index, frame ->
        val x = frame.x * scale
        val y = frame.y * scale
        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(
        path = path,
        color = AccentCyan.copy(alpha = 0.35f),
        style = Stroke(
            width = 1.4f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 9f))
        )
    )
}

private fun DrawScope.drawRecordedPath(render: BoardRender, scale: Float) {
    if (render.path.size < 2) return
    val past = Path()
    val whole = Path()
    render.path.forEachIndexed { index, frame ->
        val x = frame.x * scale
        val y = frame.y * scale
        if (index == 0) whole.moveTo(x, y) else whole.lineTo(x, y)
        if (index <= render.playedUpTo) {
            if (index == 0) past.moveTo(x, y) else past.lineTo(x, y)
        }
    }
    drawPath(
        path = whole,
        color = AccentViolet.copy(alpha = 0.45f),
        style = Stroke(width = 1.6f, cap = StrokeCap.Round)
    )
    if (render.playedUpTo > 0) {
        drawPath(
            path = past,
            color = AccentCyan.copy(alpha = 0.9f),
            style = Stroke(width = 2f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawContactMarkers(render: BoardRender, scale: Float) {
    if (render.contacts.isEmpty() || render.path.isEmpty()) return
    val arm = 6f * scale
    render.contacts.forEach { contact ->
        val frame = render.path.getOrNull(contact.tick)
        if (frame != null) {
            val x = frame.x * scale
            val y = frame.y * scale
            when (contact.kind) {
                ContactKind.RISING -> {
                    drawLine(AccentCyan, Offset(x - arm, y + arm * 0.6f), Offset(x, y - arm * 0.6f), 2f)
                    drawLine(AccentCyan, Offset(x, y - arm * 0.6f), Offset(x + arm, y + arm * 0.6f), 2f)
                }
                ContactKind.FALLING -> {
                    drawLine(TextMuted, Offset(x - arm, y), Offset(x + arm, y), 2f)
                }
                ContactKind.DAMPER -> {
                    drawLine(AccentDanger, Offset(x - arm, y - arm), Offset(x + arm, y + arm), 2f)
                    drawLine(AccentDanger, Offset(x - arm, y + arm), Offset(x + arm, y - arm), 2f)
                }
            }
        }
    }
}
