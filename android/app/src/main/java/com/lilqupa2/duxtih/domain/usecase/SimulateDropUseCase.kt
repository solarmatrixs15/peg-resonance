package com.lilqupa2.duxtih.domain.usecase

import com.lilqupa2.duxtih.core.config.GameConfig
import com.lilqupa2.duxtih.domain.model.Contact
import com.lilqupa2.duxtih.domain.model.ContactKind
import com.lilqupa2.duxtih.domain.model.Frame
import com.lilqupa2.duxtih.domain.model.PegGrid
import com.lilqupa2.duxtih.domain.model.PegOscillator
import com.lilqupa2.duxtih.domain.model.Trajectory
import kotlin.math.abs
import kotlin.math.sqrt

class SimulateDropUseCase {

    operator fun invoke(grid: PegGrid, phaseTicks: Int, releaseTick: Int): Trajectory =
        run(grid, phaseTicks, releaseTick, true)

    fun exitIndexOf(grid: PegGrid, phaseTicks: Int, releaseTick: Int): Int =
        run(grid, phaseTicks, releaseTick, false).exitIndex

    private fun run(grid: PegGrid, phaseTicks: Int, releaseTick: Int, record: Boolean): Trajectory {
        val frames = ArrayList<Frame>(if (record) GameConfig.MAX_DROP_TICKS + 1 else 0)
        val contacts = ArrayList<Contact>()
        val minDist = GameConfig.ORB_R + GameConfig.PEG_R
        val rightWall = GameConfig.BOARD_W - GameConfig.ORB_R

        var x = GameConfig.BOARD_W / 2f
        var y = GameConfig.RELEASE_Y
        var vx = 0f
        var vy = 0f
        var rising = 0
        var damper = 0
        var peak = 1f
        val lastContactTick = IntArray(grid.pegs.size) { -GameConfig.CONTACT_COOLDOWN }

        if (record) frames.add(Frame(0, x, y, vx, vy, 1f))

        var tick = 0
        var exitIndex = -1
        while (tick < GameConfig.MAX_DROP_TICKS) {
            tick++
            val worldTick = releaseTick + tick
            vy += GameConfig.GRAVITY
            vx *= GameConfig.AIR_DRAG
            x += vx
            y += vy

            if (x < GameConfig.ORB_R) {
                x = GameConfig.ORB_R
                vx = -vx * GameConfig.WALL_BOUNCE
            } else if (x > rightWall) {
                x = rightWall
                vx = -vx * GameConfig.WALL_BOUNCE
            }
            if (y < GameConfig.ORB_R) {
                y = GameConfig.ORB_R
                vy = abs(vy) * GameConfig.WALL_BOUNCE
            }

            var hitIndex = -1
            var hitDistance = Float.MAX_VALUE
            var hitPegY = 0f
            for (index in grid.pegs.indices) {
                if (tick - lastContactTick[index] < GameConfig.CONTACT_COOLDOWN) continue
                val peg = grid.pegs[index]
                if (abs(peg.baseX - x) > minDist) continue
                val candidateY = PegOscillator.pegY(peg, worldTick, phaseTicks)
                if (abs(candidateY - y) > minDist) continue
                val dx = x - peg.baseX
                val dy = y - candidateY
                val raw = sqrt(dx * dx + dy * dy)
                if (raw >= minDist || raw >= hitDistance) continue
                hitDistance = raw
                hitIndex = index
                hitPegY = candidateY
            }
            if (hitIndex >= 0) {
                val peg = grid.pegs[hitIndex]
                lastContactTick[hitIndex] = tick
                val dist = if (hitDistance < 0.0001f) 0.0001f else hitDistance
                val pegRising = PegOscillator.isRising(peg, worldTick, phaseTicks)
                var normalX = (x - peg.baseX) / dist
                var normalY = (y - hitPegY) / dist
                if (abs(normalX) < 0.22f) {
                    normalX = if (pegRising) 0.22f else -0.22f
                    normalY = if (normalY < 0f) -0.975f else 0.975f
                }
                x = peg.baseX + normalX * minDist
                y = hitPegY + normalY * minDist
                val kind = when {
                    peg.isDamper -> ContactKind.DAMPER
                    pegRising -> ContactKind.RISING
                    else -> ContactKind.FALLING
                }
                val restitution = when (kind) {
                    ContactKind.RISING -> GameConfig.BOUNCE_RISING
                    ContactKind.FALLING -> GameConfig.BOUNCE_FALLING
                    ContactKind.DAMPER -> GameConfig.BOUNCE_DAMPER
                }
                val pegVy = PegOscillator.pegVelocityY(peg, worldTick, phaseTicks)
                val normalSpeed = vx * normalX + (vy - pegVy) * normalY
                if (normalSpeed < 0f) {
                    val impulse = -(1f + restitution) * normalSpeed
                    vx += impulse * normalX
                    vy += impulse * normalY
                }
                when (kind) {
                    ContactKind.RISING -> {
                        vx += normalX * GameConfig.RISING_KICK
                        vy += normalY * GameConfig.RISING_KICK
                        rising++
                    }
                    ContactKind.FALLING -> Unit
                    ContactKind.DAMPER -> {
                        vx *= GameConfig.DAMPER_DRAG
                        damper++
                    }
                }
                if (abs(vx) < GameConfig.MIN_SLIP) {
                    vx = if (normalX >= 0f) GameConfig.MIN_SLIP else -GameConfig.MIN_SLIP
                }
                vy = vy.coerceIn(-GameConfig.VY_CAP, GameConfig.VY_CAP)
                vx = vx.coerceIn(-GameConfig.VX_CAP, GameConfig.VX_CAP)
                if (record) contacts.add(Contact(tick, peg.col, peg.row, kind))
            }

            val resonance = resonanceOf(rising, damper)
            if (resonance > peak) peak = resonance
            if (record) frames.add(Frame(tick, x, y, vx, vy, resonance))

            if (y >= GameConfig.EXIT_TOP) {
                exitIndex = slotOf(x)
                break
            }
        }
        if (exitIndex < 0) exitIndex = slotOf(x)
        return Trajectory(frames, contacts, exitIndex, peak, rising, damper)
    }

    fun resonanceOf(rising: Int, damper: Int): Float {
        val raw = 1f + GameConfig.RESONANCE_STEP * rising - GameConfig.RESONANCE_PENALTY * damper
        return raw.coerceIn(GameConfig.RESONANCE_MIN, GameConfig.RESONANCE_MAX)
    }

    fun slotOf(x: Float): Int =
        (x / GameConfig.SLOT_W).toInt().coerceIn(0, GameConfig.EXITS - 1)
}
