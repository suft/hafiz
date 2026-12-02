package suft.android.hafiz.screenshots

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import suft.android.hafiz.R
import suft.android.hafiz.domain.AppLanguage

/**
 * Wraps a device capture in the Play listing frame, in the style of Google's own listings: the app's paper colour, a
 * tagline in the app's text face for the language's script on top (under 20% of the height) and a modern phone below
 * it (black bezel, punch-hole camera, a Pixel-style status bar), shown whole.
 *
 * The emulator's own status bar is painted over: its icons clip and shift on some profiles, and this way every
 * listing shows the same clock, signal and battery.
 */
internal object StoreFrame {
    private const val WIDTH = 1080
    private const val HEIGHT = 1920
    private const val BAND = 340
    private const val MARGIN = 72
    private const val MAX_TEXT_PX = 72
    private const val MIN_TEXT_PX = 48

    // LightScheme.primary in ui/theme/Theme.kt (private there).
    private const val PRIMARY = 0xFF0F6B45.toInt()

    private const val BEZEL_COLOR = 0xFF17181A.toInt()
    private const val RIM_COLOR = 0xFFD3D5CF.toInt()
    private const val BUTTON_COLOR = 0xFF2B2C2E.toInt()
    private const val BAR_INK = 0xFF1F2023.toInt()

    // Phone geometry in output pixels: the bezel is BEZEL thick and the screen is the capture scaled to fill what is left
    // between PHONE_TOP and the bottom margin, so the phone keeps the capture's proportions.
    private const val PHONE_TOP = 352f
    private const val PHONE_BOTTOM_MARGIN = 56f
    private const val BEZEL = 16f
    private const val SCREEN_RADIUS = 58f

    // Status bar in capture pixels (420 dpi, so 2.625 px per dp): the emulator's own bar, painted over, reaches down to about 90 px.
    private const val BAR_HEIGHT = 100f
    private const val BAR_CENTER = 60f
    private const val BAR_SIDE = 64f
    private const val CAMERA_RADIUS = 28f

    fun render(context: Context, screen: Bitmap, tagline: String, language: AppLanguage): Bitmap {
        // UiAutomation can hand back a hardware bitmap, which a software canvas cannot draw.
        val source = screen.copy(Bitmap.Config.ARGB_8888, true)
        paintStatusBar(source)

        val out = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(ContextCompat.getColor(context, R.color.window_background))
        drawTagline(context, canvas, tagline, language)

        val screenTop = PHONE_TOP + BEZEL
        val scale = (HEIGHT - PHONE_BOTTOM_MARGIN - BEZEL - screenTop) / source.height
        val screenWidth = source.width * scale
        val screenRect = RectF(
            (WIDTH - screenWidth) / 2,
            screenTop,
            (WIDTH + screenWidth) / 2,
            screenTop + source.height * scale,
        )
        drawPhone(canvas, screenRect)
        val screenShape = Path().apply { addRoundRect(screenRect, SCREEN_RADIUS, SCREEN_RADIUS, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(screenShape)
        canvas.drawBitmap(source, null, screenRect, Paint(Paint.FILTER_BITMAP_FLAG))
        canvas.restore()

        out.setHasAlpha(false)
        return out
    }

    private fun drawTagline(context: Context, canvas: Canvas, tagline: String, language: AppLanguage) {
        // The app's own text faces (Inter, IBM Plex Sans Arabic): plain and easy to read, unlike the title faces.
        val font = ResourcesCompat.getFont(
            context,
            if (language == AppLanguage.Arabic) R.font.ibm_plex_sans_arabic_bold else R.font.inter_bold,
        )
        val textWidth = WIDTH - 2 * MARGIN
        var size = MAX_TEXT_PX
        lateinit var layout: StaticLayout
        while (true) {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = PRIMARY
                typeface = font
                textSize = size.toFloat()
            }
            layout = StaticLayout.Builder.obtain(tagline, 0, tagline.length, paint, textWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .build()
            if (layout.lineCount <= 2 || size <= MIN_TEXT_PX) break
            size -= 4
        }
        canvas.save()
        canvas.translate(MARGIN.toFloat(), (BAND - layout.height) / 2f)
        layout.draw(canvas)
        canvas.restore()
    }

    /** Light rim, black bezel and side buttons around [screen]. */
    private fun drawPhone(canvas: Canvas, screen: RectF) {
        val body = RectF(screen.left - BEZEL, screen.top - BEZEL, screen.right + BEZEL, screen.bottom + BEZEL)
        val radius = SCREEN_RADIUS + BEZEL
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        fill.color = BUTTON_COLOR
        // Volume rocker and power key on the right edge, half hidden behind the body.
        val h = body.height()
        canvas.drawRoundRect(RectF(body.right - 4, body.top + h * 0.17f, body.right + 6, body.top + h * 0.29f), 4f, 4f, fill)
        canvas.drawRoundRect(RectF(body.right - 4, body.top + h * 0.35f, body.right + 6, body.top + h * 0.43f), 4f, 4f, fill)
        fill.color = RIM_COLOR
        canvas.drawRoundRect(RectF(body.left - 4, body.top - 4, body.right + 4, body.bottom + 4), radius + 4, radius + 4, fill)
        fill.color = BEZEL_COLOR
        canvas.drawRoundRect(body, radius, radius, fill)
    }

    /** Replaces the emulator's status bar (the top [BAR_HEIGHT] px of [bitmap]) with a Pixel-style one. */
    private fun paintStatusBar(bitmap: Bitmap) {
        val canvas = Canvas(bitmap)
        val w = bitmap.width.toFloat()
        // The row just above the content is the bare app background between the bar's clock and icons.
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = bitmap.getPixel(bitmap.width / 2, 4)
        canvas.drawRect(0f, 0f, w, BAR_HEIGHT, paint)
        paint.color = BAR_INK

        // Clock, left.
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        paint.textSize = 40f
        canvas.drawText("9:30", BAR_SIDE, BAR_CENTER + paint.textSize * 0.36f, paint)

        // Battery, signal and Wi-Fi, right to left; round joins soften the corners the way the system icons are.
        val round = 5f
        paint.style = Paint.Style.FILL_AND_STROKE
        paint.strokeJoin = Paint.Join.ROUND
        paint.strokeWidth = round
        var right = w - BAR_SIDE
        val battery = RectF(right - 21f, BAR_CENTER - 16f, right, BAR_CENTER + 18f)
        canvas.drawRoundRect(RectF(battery.centerX() - 3f, battery.top - 3f, battery.centerX() + 3f, battery.top + 2f), 1f, 1f, paint)
        paint.strokeWidth = 0f
        canvas.drawRoundRect(battery, 6f, 6f, paint)
        paint.strokeWidth = round
        right = battery.left - 12f
        val bottom = BAR_CENTER + 18f
        val signal = Path().apply {
            moveTo(right - round / 2, bottom - 34f + round / 2)
            lineTo(right - round / 2, bottom - round / 2)
            lineTo(right - 39f + round / 2, bottom - round / 2)
            close()
        }
        canvas.drawPath(signal, paint)
        right -= 39f + 6f
        // Wi-Fi: a wedge whose point is at the bottom, 86 degrees wide.
        val radius = 38f - round / 2
        val cx = right - 26f
        val apexY = bottom - round / 2
        canvas.drawArc(RectF(cx - radius, apexY - radius, cx + radius, apexY + radius), 227f, 86f, true, paint)

        // Punch-hole camera, centred: black with a faint lens glint.
        paint.style = Paint.Style.FILL
        paint.shader = RadialGradient(
            w / 2 - 7f, BAR_CENTER - 7f, CAMERA_RADIUS * 1.3f,
            intArrayOf(0xFF3B3D44.toInt(), 0xFF0A0A0B.toInt(), 0xFF050506.toInt()), floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(w / 2, BAR_CENTER, CAMERA_RADIUS, paint)
        paint.shader = null
    }
}
