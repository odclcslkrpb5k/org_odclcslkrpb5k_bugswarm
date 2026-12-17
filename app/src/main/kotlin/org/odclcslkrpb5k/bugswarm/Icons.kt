package org.odclcslkrpb5k.bugswarm

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/**
 * Pictures drawn smooth: the play arrow, the hints' ghost hand, and the trophy. Each is drawn
 * [size] pixels across, centred on ([cx], [cy]) (the hand by its fingertip).
 */
class Icons {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
    private val path = Path()
    private val box = RectF()

    fun play(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val r = size / 2
        path.reset()
        path.moveTo(cx - r * PLAY_BACK, cy - r)
        path.lineTo(cx + r, cy)
        path.lineTo(cx - r * PLAY_BACK, cy + r)
        path.close()
        fill.color = GREEN
        canvas.drawPath(path, fill)
        line.color = GREEN_DARK
        line.strokeWidth = size * EDGE
        canvas.drawPath(path, line)
    }

    /** A hand pointing up, its fingertip at ([tipX], [tipY]), [size] tall, [alpha] see-through. */
    fun hand(canvas: Canvas, tipX: Float, tipY: Float, size: Float, alpha: Int = OPAQUE) {
        val u = size / HAND_UNITS
        fill.color = (alpha shl ALPHA) or SKIN
        line.color = (alpha shl ALPHA) or OUTLINE
        line.strokeWidth = u * OUTLINE_WIDTH
        // The pointing finger, then the fist below it with three curled fingers and a thumb.
        box.set(tipX - u, tipY, tipX + u, tipY + u * FINGER)
        canvas.drawRoundRect(box, u, u, fill)
        canvas.drawRoundRect(box, u, u, line)
        box.set(tipX - u, tipY + u * FIST_TOP, tipX + u * FIST_W, tipY + u * HAND_UNITS)
        canvas.drawRoundRect(box, u * FIST_ROUND, u * FIST_ROUND, fill)
        canvas.drawRoundRect(box, u * FIST_ROUND, u * FIST_ROUND, line)
        for (k in 1..KNUCKLES) {
            val x = tipX + u * (k * KNUCKLE_STEP - 1)
            canvas.drawLine(x, tipY + u * FIST_TOP, x, tipY + u * KNUCKLE_LONG, line)
        }
        box.set(tipX - u * THUMB_OUT, tipY + u * THUMB_TOP, tipX + u, tipY + u * THUMB_LOW)
        canvas.drawRoundRect(box, u, u, fill)
        canvas.drawRoundRect(box, u, u, line)
    }

    fun trophy(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val r = size / 2
        fill.color = GOLD
        box.set(cx - r * CUP, cy - r, cx + r * CUP, cy + r * CUP_LOW)
        canvas.drawArc(box, 0f, HALF_TURN, true, fill)
        canvas.drawRect(cx - r * CUP, cy - r, cx + r * CUP, cy - r * CUP_RIM, fill)
        line.color = GOLD
        line.strokeWidth = r * HANDLE
        box.set(cx - r, cy - r * HANDLE_TOP, cx - r * CUP, cy)
        canvas.drawArc(box, QUARTER_TURN, HALF_TURN, false, line)
        box.set(cx + r * CUP, cy - r * HANDLE_TOP, cx + r, cy)
        canvas.drawArc(box, -QUARTER_TURN, HALF_TURN, false, line)
        fill.color = GOLD_DARK
        canvas.drawRect(cx - r * STEM, cy, cx + r * STEM, cy + r * STEM_LOW, fill)
        canvas.drawRect(cx - r * BASE, cy + r * STEM_LOW, cx + r * BASE, cy + r, fill)
    }

    private companion object {
        const val OPAQUE = 255
        const val ALPHA = 24
        const val EDGE = 0.04f
        const val PLAY_BACK = 0.7f
        const val GREEN = 0xFF66BB6A.toInt()
        const val GREEN_DARK = 0xFF2E7D32.toInt()
        const val SKIN = 0xFFFFFF
        const val OUTLINE = 0x607D8B
        const val HAND_UNITS = 12f
        const val OUTLINE_WIDTH = 0.35f
        const val FINGER = 6.5f
        const val FIST_TOP = 5f
        const val FIST_W = 6.5f
        const val FIST_ROUND = 2f
        const val KNUCKLES = 2
        const val KNUCKLE_STEP = 2.5f
        const val KNUCKLE_LONG = 7f
        const val THUMB_OUT = 3f
        const val THUMB_TOP = 7f
        const val THUMB_LOW = 9.5f
        const val GOLD = 0xFFFFD54F.toInt()
        const val GOLD_DARK = 0xFFFF8F00.toInt()
        const val CUP = 0.6f
        const val CUP_LOW = 0.3f
        const val CUP_RIM = 0.4f
        const val HANDLE = 0.12f
        const val HANDLE_TOP = 0.8f
        const val STEM = 0.12f
        const val STEM_LOW = 0.6f
        const val BASE = 0.45f
        const val HALF_TURN = 180f
        const val QUARTER_TURN = 90f
    }
}
