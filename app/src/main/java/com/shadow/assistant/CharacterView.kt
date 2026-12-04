package com.shadow.assistant

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.Choreographer
import android.view.View
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * SHADOW 3D-style female spirit ("New Bhoot" look).
 *
 * Rendered with hardware-accelerated Canvas: sphere-shaded head, depth gradients,
 * head yaw (parallax of facial features), floating body + ground shadow.
 * Idle: slow hover, breathing sway, blinking.
 * Speaking ([speaking] = true): arm/hand gestures + lip-sync mouth + head nod.
 * No native libs or assets: works on arm64-v8a out of the box.
 */
class CharacterView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs), Choreographer.FrameCallback {

    /** Set from MainActivity (UI thread) whenever TTS starts / stops. */
    var speaking: Boolean = false

    private var running = false
    private var lastNanos = 0L
    private var time = 0f
    private var speakAmt = 0f // 0 = idle, 1 = fully speaking (smoothed)

    private companion object {
        const val DW = 300f // design-space width
        const val DH = 340f // design-space height
        const val UPPER = 50f
        const val FORE = 46f
    }

    private fun c(a: Int, r: Int, g: Int, b: Int) = Color.argb(a, r, g, b)

    private val skin = c(255, 242, 218, 218)
    private val skinDark = c(255, 222, 190, 196)
    private val sleeve = c(255, 217, 200, 255)
    private val hairDark = c(255, 20, 16, 46)
    private val lip = c(255, 192, 80, 122)

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gownPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val hairPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val facePaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val path = Path()
    private val rect = RectF()

    init {
        auraPaint.shader = RadialGradient(
            150f, 165f, 160f,
            intArrayOf(c(110, 160, 110, 255), c(40, 96, 60, 200), c(0, 0, 0, 0)),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        haloPaint.shader = RadialGradient(
            150f, 92f, 64f,
            intArrayOf(c(120, 190, 150, 255), c(0, 120, 80, 200)),
            null, Shader.TileMode.CLAMP
        )
        gownPaint.shader = LinearGradient(
            0f, 148f, 0f, 328f,
            intArrayOf(c(245, 240, 230, 255), c(215, 175, 145, 240), c(0, 110, 70, 190)),
            floatArrayOf(0f, 0.6f, 1f), Shader.TileMode.CLAMP
        )
        hairPaint.shader = LinearGradient(
            0f, 50f, 0f, 292f,
            intArrayOf(c(255, 14, 10, 36), c(240, 38, 24, 78), c(0, 70, 45, 130)),
            floatArrayOf(0f, 0.65f, 1f), Shader.TileMode.CLAMP
        )
        // sphere shading: light from upper-left
        facePaint.shader = RadialGradient(
            138f, 78f, 62f,
            intArrayOf(c(255, 255, 244, 240), skin, skinDark),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
    }

    // ---- animation driver ------------------------------------------------

    private fun start() {
        if (running) return
        running = true
        lastNanos = 0L
        Choreographer.getInstance().postFrameCallback(this)
    }

    private fun stop() {
        running = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        start()
    }

    override fun onDetachedFromWindow() {
        stop()
        super.onDetachedFromWindow()
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE && isAttachedToWindow) start() else stop()
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return
        if (lastNanos != 0L) {
            val dt = ((frameTimeNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            time += dt
            val target = if (speaking) 1f else 0f
            speakAmt += (target - speakAmt) * min(1f, dt * 7f)
        }
        lastNanos = frameTimeNanos
        invalidate()
        Choreographer.getInstance().postFrameCallback(this)
    }

    // ---- drawing ---------------------------------------------------------

    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

    override fun onDraw(canvas: Canvas) {
        val s = min(width / DW, height / DH)
        if (s <= 0f) return
        val sp = speakAmt
        val t = time

        canvas.save()
        canvas.translate((width - DW * s) / 2f, (height - DH * s) / 2f)
        canvas.scale(s, s)

        // aura (pulses a little more while speaking)
        val pulse = 1f + 0.04f * sin(t * 1.6f) + 0.05f * sp * sin(t * 7f)
        canvas.save()
        canvas.scale(pulse, pulse, 150f, 165f)
        canvas.drawCircle(150f, 165f, 160f, auraPaint)
        canvas.restore()

        // floating motion
        val floatY = sin(t * 1.4f) * 6f

        // ground shadow shrinks as she floats up
        fill.shader = null
        fill.color = c((46 - floatY * 1.5f).toInt().coerceIn(20, 70), 0, 0, 0)
        val sw = 56f - floatY * 1.2f
        rect.set(150f - sw, 326f, 150f + sw, 338f)
        canvas.drawOval(rect, fill)

        canvas.save()
        canvas.translate(0f, floatY)

        drawHairBack(canvas, t, sp)
        drawGown(canvas, t)

        // neck
        fill.color = skinDark
        rect.set(140f, 116f, 160f, 154f)
        canvas.drawRoundRect(rect, 7f, 7f, fill)

        drawArms(canvas, t, sp)
        drawHead(canvas, t, sp)
        drawParticles(canvas, t)

        canvas.restore()
        canvas.restore()
    }

    private fun drawHairBack(canvas: Canvas, t: Float, sp: Float) {
        val sway = sin(t * 1.3f) * 6f + sp * sin(t * 3.2f) * 3f
        path.reset()
        path.moveTo(150f, 54f)
        path.cubicTo(108f, 52f, 102f, 100f, 104f, 150f)
        path.cubicTo(104f, 200f, 100f + sway, 240f, 112f + sway, 284f)
        path.quadTo(130f + sway, 262f, 138f, 200f)
        path.lineTo(162f, 200f)
        path.quadTo(170f - sway, 262f, 188f - sway, 284f)
        path.cubicTo(200f - sway, 240f, 196f, 200f, 196f, 150f)
        path.cubicTo(198f, 100f, 192f, 52f, 150f, 54f)
        path.close()
        canvas.drawPath(path, hairPaint)
    }

    private fun drawGown(canvas: Canvas, t: Float) {
        path.reset()
        path.moveTo(118f, 150f)
        path.quadTo(150f, 138f, 182f, 150f)
        path.cubicTo(190f, 200f, 215f, 250f, 228f, 306f)
        // wispy ghost tails
        val n = 6
        for (i in 0..n) {
            val x = 228f - i * (156f / n)
            val tail = if (i % 2 == 0) 26f else 0f
            val y = 302f + tail + sin(t * 2.2f + i) * 6f
            path.lineTo(x, y)
        }
        path.cubicTo(85f, 250f, 110f, 200f, 118f, 150f)
        path.close()
        canvas.drawPath(path, gownPaint)

        // soft waist fold for depth
        stroke.shader = null
        stroke.color = c(60, 140, 100, 200)
        stroke.strokeWidth = 3f
        path.reset()
        path.moveTo(130f, 190f)
        path.quadTo(150f, 200f + sin(t * 1.4f) * 2f, 170f, 190f)
        canvas.drawPath(path, stroke)
    }

    private fun drawArms(canvas: Canvas, t: Float, sp: Float) {
        // viewer-right arm: main gesturing arm
        val rA1 = lerp(14f + sin(t * 1.1f) * 3f, 38f + sin(t * 3.1f) * 8f, sp)
        val rA2 = lerp(10f + sin(t * 1.1f + 0.6f) * 4f, 125f + sin(t * 5.3f) * 26f, sp)
        // viewer-left arm: calmer explanatory gesture
        val lA1 = lerp(14f + sin(t * 1.0f + 1f) * 3f, 28f + sin(t * 2.7f + 1f) * 6f, sp)
        val lA2 = lerp(10f + sin(t * 1.0f + 1.6f) * 4f, 95f + sin(t * 4.1f + 1.3f) * 20f, sp)

        drawArm(canvas, 120f, 158f, -1f, lA1, lA2, t, sp, 0.6f)
        drawArm(canvas, 180f, 158f, 1f, rA1, rA2, t, sp, 0f)
    }

    private fun drawArm(
        canvas: Canvas, sx: Float, sy: Float, dir: Float,
        a1Deg: Float, a2Deg: Float, t: Float, sp: Float, phase: Float
    ) {
        val r1 = Math.toRadians(a1Deg.toDouble())
        val ex = sx + dir * sin(r1).toFloat() * UPPER
        val ey = sy + cos(r1).toFloat() * UPPER
        val r2 = Math.toRadians(a2Deg.toDouble())
        val fdx = dir * sin(r2).toFloat() * FORE
        val fdy = cos(r2).toFloat() * FORE
        val hx = ex + fdx
        val hy = ey + fdy

        stroke.shader = null
        // upper arm (sleeve)
        stroke.color = sleeve
        stroke.strokeWidth = 15f
        canvas.drawLine(sx, sy, ex, ey, stroke)
        // forearm skin
        stroke.color = skin
        stroke.strokeWidth = 10f
        canvas.drawLine(ex, ey, hx, hy, stroke)
        // sleeve flare over first third of forearm
        stroke.color = sleeve
        stroke.strokeWidth = 13f
        canvas.drawLine(ex, ey, ex + fdx * 0.35f, ey + fdy * 0.35f, stroke)

        // hand: local +Y points along the forearm
        canvas.save()
        canvas.translate(hx, hy)
        canvas.rotate(Math.toDegrees(atan2((-fdx).toDouble(), fdy.toDouble())).toFloat())
        fill.shader = null
        fill.color = skin
        rect.set(-5.5f, -3f, 5.5f, 9f)
        canvas.drawOval(rect, fill)
        // fingers fan out while speaking
        val spread = 5f + sp * 11f * (0.5f + 0.5f * sin(t * 6f + phase))
        stroke.color = skin
        stroke.strokeWidth = 2.6f
        for (k in 0..3) {
            val off = k - 1.5f
            val ang = Math.toRadians((off * spread).toDouble())
            val fx = off * 2.4f
            canvas.drawLine(
                fx, 7f,
                fx + sin(ang).toFloat() * 10f, 7f + cos(ang).toFloat() * 10f,
                stroke
            )
        }
        // thumb
        canvas.drawLine(-dir * 4.5f, 1f, -dir * 10f, 7f + sp * 1.5f, stroke)
        canvas.restore()
    }

    private fun drawHead(canvas: Canvas, t: Float, sp: Float) {
        val yaw = sin(t * 0.8f) * 0.10f + sp * sin(t * 2.3f) * 0.10f
        val nod = sp * sin(t * 4f) * 1.6f
        val fx = yaw * 22f // facial-feature parallax -> reads as head turning in 3D

        canvas.save()
        canvas.translate(0f, nod)
        canvas.rotate(sin(t * 0.7f) * 1.6f + sp * sin(t * 2.3f) * 1.2f, 150f, 125f)

        // spirit halo behind head
        canvas.drawCircle(150f, 92f, 64f, haloPaint)

        // face sphere
        rect.set(119f, 56f, 181f, 128f)
        canvas.drawOval(rect, facePaint)

        // cheeks
        fill.shader = null
        fill.color = c(70, 255, 120, 150)
        canvas.drawCircle(150f + fx - 17f, 107f, 7f, fill)
        canvas.drawCircle(150f + fx + 17f, 107f, 7f, fill)

        drawEyes(canvas, t, fx)

        // brows
        stroke.shader = null
        stroke.color = hairDark
        stroke.strokeWidth = 2f
        for (sgn in intArrayOf(-1, 1)) {
            val bx = 150f + fx + sgn * 13f
            path.reset()
            path.moveTo(bx - 7f, 82f + sgn * 0.5f)
            path.quadTo(bx, 78f - sp * 1.5f, bx + 7f, 82f)
            canvas.drawPath(path, stroke)
        }

        // nose
        stroke.color = c(110, 170, 120, 140)
        stroke.strokeWidth = 1.6f
        path.reset()
        path.moveTo(150f + fx, 96f)
        path.quadTo(150f + fx * 1.3f - 2f, 104f, 150f + fx * 1.2f, 105f)
        canvas.drawPath(path, stroke)

        drawMouth(canvas, t, sp, 150f + fx * 0.9f, 115f)

        // front hair: bangs + side locks
        fill.shader = hairPaint.shader
        path.reset()
        path.moveTo(117f, 92f)
        path.cubicTo(112f, 48f, 188f, 48f, 183f, 92f)
        path.cubicTo(176f, 76f, 168f, 64f, 150f + fx * 0.6f, 60f)
        path.cubicTo(132f, 64f, 124f, 76f, 117f, 92f)
        path.close()
        canvas.drawPath(path, fill)
        fill.shader = null

        stroke.color = hairDark
        stroke.strokeWidth = 7f
        path.reset()
        path.moveTo(119f, 84f)
        path.quadTo(112f, 112f, 116f, 146f)
        canvas.drawPath(path, stroke)
        path.reset()
        path.moveTo(181f, 84f)
        path.quadTo(188f, 112f, 184f, 146f)
        canvas.drawPath(path, stroke)

        canvas.restore()
    }

    private fun drawEyes(canvas: Canvas, t: Float, fx: Float) {
        val blinkPhase = t % 3.8f
        val open = if (blinkPhase < 0.13f) 0.12f else 1f
        fill.shader = null
        for (sgn in intArrayOf(-1, 1)) {
            val cx = 150f + fx + sgn * 13f
            val cy = 94f
            // glow
            fill.color = c(70, 160, 110, 255)
            canvas.drawCircle(cx, cy, 10f, fill)
            // sclera
            fill.color = c(255, 250, 246, 255)
            rect.set(cx - 7.5f, cy - 5.5f * open, cx + 7.5f, cy + 5.5f * open)
            canvas.drawOval(rect, fill)
            // iris (glowing purple)
            fill.color = c(255, 150, 90, 240)
            rect.set(cx - 4.6f + fx * 0.15f, cy - 5.2f * open, cx + 4.6f + fx * 0.15f, cy + 5.2f * open)
            canvas.drawOval(rect, fill)
            // pupil
            fill.color = c(255, 30, 14, 60)
            rect.set(cx - 2f + fx * 0.15f, cy - 2.6f * open, cx + 2f + fx * 0.15f, cy + 2.6f * open)
            canvas.drawOval(rect, fill)
            // highlight
            if (open > 0.5f) {
                fill.color = Color.WHITE
                canvas.drawCircle(cx - 1.5f + fx * 0.15f, cy - 2f, 1.4f, fill)
            }
            // upper lash line
            stroke.shader = null
            stroke.color = hairDark
            stroke.strokeWidth = 2.2f
            path.reset()
            path.moveTo(cx - 8f, cy - 1f)
            path.quadTo(cx, cy - 8f * open - 1f, cx + 8f, cy - 1f)
            canvas.drawPath(path, stroke)
        }
    }

    private fun drawMouth(canvas: Canvas, t: Float, sp: Float, cx: Float, cy: Float) {
        // pseudo lip-sync: syllable rhythm with small pauses between "words"
        val syllable = abs(sin(t * 9.5f)) * (0.55f + 0.45f * sin(t * 2.9f + 1f))
        val pause = if (sin(t * 1.7f) > 0.85f) 0.15f else 1f
        val m = (sp * syllable * pause).coerceIn(0f, 1f)

        stroke.shader = null
        if (m < 0.07f) {
            // closed, gentle smile
            stroke.color = lip
            stroke.strokeWidth = 2.4f
            path.reset()
            path.moveTo(cx - 7f, cy)
            path.quadTo(cx, cy + 3f + (1f - sp) * 1f, cx + 7f, cy)
            canvas.drawPath(path, stroke)
        } else {
            val rx = 6.8f - m * 1.2f
            val ry = 1.6f + m * 6.2f
            fill.shader = null
            fill.color = c(255, 78, 22, 44)
            rect.set(cx - rx, cy - ry * 0.35f, cx + rx, cy + ry)
            canvas.drawOval(rect, fill)
            if (m > 0.5f) {
                fill.color = c(255, 214, 96, 120)
                rect.set(cx - rx * 0.55f, cy + ry * 0.35f, cx + rx * 0.55f, cy + ry * 0.95f)
                canvas.drawOval(rect, fill)
            }
            stroke.color = lip
            stroke.strokeWidth = 2f
            canvas.drawOval(rect.apply { set(cx - rx, cy - ry * 0.35f, cx + rx, cy + ry) }, stroke)
        }
    }

    private fun drawParticles(canvas: Canvas, t: Float) {
        fill.shader = null
        for (i in 0 until 8) {
            val seed = i * 1.7f
            val x = 150f + cos(seed * 2.4f + t * 0.35f) * (96f + i * 5f)
            val y = 170f + sin(seed * 1.9f + t * 0.5f) * 112f
            val a = (90 + 80 * sin(t * 1.8f + seed)).toInt().coerceIn(20, 190)
            fill.color = c(a, 200, 170, 255)
            canvas.drawCircle(x, y, 2.2f, fill)
        }
    }
}
