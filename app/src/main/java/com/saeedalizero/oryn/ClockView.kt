package com.saeedalizero.oryn

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.text.format.DateFormat
import android.view.MotionEvent
import android.view.View
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * Native Canvas renderer for every composition in clock-screensaver.html.
 * All geometry and custom digit paths come from the supplied reference; no WebView is used.
 */
class ClockView(context: Context) : View(context) {
    companion object {
        private const val PAGE_COUNT = ClockFaceCatalog.WATCH_FACE_COUNT
        private const val THEME_COUNT = 3
        private val STYLES = arrayOf("black", "round", "thin", "script", "seg", "dot")
        private val GAPS = floatArrayOf(.80f, .83f, .80f, .72f, .66f, .78f)
        private val SEGMENTS = arrayOf("abcdef", "bc", "abged", "abgcd", "fgbc",
            "afgcd", "afgedc", "abc", "abcdefg", "abcdfg")
        private val DOTS = arrayOf("75557", "26227", "71747", "71717", "55711",
            "74717", "74757", "71111", "75757", "75717")
        private val WEEKDAYS = arrayOf("Sunday", "Monday", "Tuesday", "Wednesday",
            "Thursday", "Friday", "Saturday")
        private val MONTHS = arrayOf("January", "February", "March", "April", "May",
            "June", "July", "August", "September", "October", "November", "December")
        private val PALETTES = arrayOf(
            arrayOf("#1d1033", "#d0bcff", "#381e72", "#ffb0c8", "#f3edff", "#5b37b7", "#ffffff", "#a8325f"),
            arrayOf("#0b1f10", "#b6f36a", "#163800", "#7ee0c3", "#eefadf", "#356a00", "#ffffff", "#00695c"),
            arrayOf("#2b140a", "#ffb695", "#561f00", "#ffdf8e", "#ffede5", "#9c3d10", "#ffffff", "#735c00"),
            arrayOf("#001d36", "#9ecaff", "#003258", "#ffdf8e", "#e8f2ff", "#00639b", "#ffffff", "#8a5a00"),
            arrayOf("#000000", "#e6e0e9", "#1d1b20", "#d0bcff", "#fffbfe", "#1d1b20", "#ffffff", "#6750a4"),
            arrayOf("#11132b", "#bac3ff", "#1b2478", "#ffb4a1", "#eef0ff", "#3a47a8", "#ffffff", "#a43e28"),
            arrayOf("#071a1c", "#4fd8eb", "#00363d", "#9fbfc4", "#c9e4d8", "#10261f", "#c9e4d8", "#3d5c50"),
            arrayOf("#14120a", "#ffd54a", "#3a2f00", "#ff8a65", "#fff8e1", "#6d5200", "#ffffff", "#b3361b"),
            arrayOf("#1a1022", "#f2b8ff", "#4a1459", "#80e5c0", "#fdefff", "#8b2fa3", "#ffffff", "#006c4f"),
            arrayOf("#201a17", "#f5ded3", "#3b2d25", "#ff8f70", "#faf3ea", "#2e211a", "#ffffff", "#b23a18"),
            arrayOf("#101418", "#a8c8ff", "#0a305f", "#ffb4ab", "#f2f3fa", "#2f5da8", "#ffffff", "#b3261e"),
            arrayOf("#3b0a1e", "#ffd9e2", "#3b0a1e", "#ff6f9c", "#ffd9e2", "#8e1f49", "#ffd9e2", "#b4235c")
        )
    }

    private data class DigitSlot(var current: Char, var old: Char, var changedAt: Long)
    private val handler = Handler(Looper.getMainLooper())
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val prefs = context.getSharedPreferences("oryn-clock", Context.MODE_PRIVATE)
    private val digitSlots = Array(4) { DigitSlot('0', '0', 0L) }
    private val pathCache = HashMap<String, Path>()
    private var glyphData = JSONObject()
    private var page = ((prefs.getInt("page", 0) % PAGE_COUNT) + PAGE_COUNT) % PAGE_COUNT
    private var theme = ((prefs.getInt("theme", 0) % THEME_COUNT) + THEME_COUNT) % THEME_COUNT
    private var lastDigits = ""
    private var is24Hour = DateFormat.is24HourFormat(context)
    private var dateLabel = ""
    private var digitalLabel = "00:00"
    private var attached = false
    private var receiverRegistered = false
    private var toastUntil = 0L

    private var downX = 0f
    private var downY = 0f
    private var downAt = 0L
    private var swipeDragging = false
    private var swipeAnimating = false
    private var swipeOffset = 0f
    private var swipeFrom = 0f
    private var swipeTo = 0f
    private var swipeStart = 0L
    private var swipeDirection = 0
    private var currentBitmap: Bitmap? = null
    private var previousBitmap: Bitmap? = null
    private var nextBitmap: Bitmap? = null

    private val ticker = object : Runnable {
        override fun run() {
            if (!attached) return
            updateClock()
            invalidate()
            handler.postDelayed(this, if (hasDigitAnimation()) 33L else 250L)
        }
    }

    private val swipeFrame = object : Runnable {
        override fun run() {
            if (!swipeAnimating) return
            val progress = ((System.currentTimeMillis() - swipeStart) / 320f).coerceIn(0f, 1f)
            val eased = 1f - (1f - progress).pow(3)
            swipeOffset = swipeFrom + (swipeTo - swipeFrom) * eased
            invalidate()
            if (progress < 1f) {
                handler.postDelayed(this, 16L)
            } else {
                finishSwipe()
            }
        }
    }

    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            updateClock()
            invalidate()
            handler.removeCallbacks(ticker)
            handler.post(ticker)
        }
    }

    init {
        isFocusable = true
        isClickable = true
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        loadDigitPaths()
        updateClock()
    }

    private fun loadDigitPaths() {
        try {
            val json = context.assets.open("digit-paths.json").bufferedReader().use { it.readText() }
            glyphData = JSONObject(json)
        } catch (_: Exception) {
            glyphData = JSONObject()
        }
    }

    private fun updateClock() {
        val now = Calendar.getInstance()
        is24Hour = DateFormat.is24HourFormat(context)
        var hour = now.get(Calendar.HOUR_OF_DAY)
        if (!is24Hour) {
            hour %= 12
            if (hour == 0) hour = 12
        }
        val digits = String.format(Locale.US, "%02d%02d", hour, now.get(Calendar.MINUTE))
        val timeNow = System.currentTimeMillis()
        if (lastDigits.isEmpty()) {
            for (i in 0 until 4) {
                digitSlots[i].current = digits[i]
                digitSlots[i].old = digits[i]
                digitSlots[i].changedAt = 0L
            }
        } else if (digits != lastDigits) {
            for (i in 0 until 4) {
                if (digits[i] != lastDigits[i]) {
                    digitSlots[i].old = digitSlots[i].current
                    digitSlots[i].current = digits[i]
                    digitSlots[i].changedAt = timeNow
                }
            }
        }
        lastDigits = digits
        digitalLabel = digits.substring(0, 2) + ":" + digits.substring(2, 4) +
            if (is24Hour) "" else if (now.get(Calendar.HOUR_OF_DAY) < 12) " AM" else " PM"

        val faceLayout = ClockFaceCatalog.layoutIndex(page)
        dateLabel = WEEKDAYS[now.get(Calendar.DAY_OF_WEEK) - 1].substring(0, 3) + ", " +
            MONTHS[now.get(Calendar.MONTH)].substring(0, 3) + " " +
            now.get(Calendar.DAY_OF_MONTH)
        if (!is24Hour && !ClockFaceCatalog.isAnalog(page) && faceLayout != 5) {
            dateLabel += if (now.get(Calendar.HOUR_OF_DAY) < 12) "  AM" else "  PM"
        }
        contentDescription = digitalLabel + ", " + dateLabel
    }

    private fun hasDigitAnimation(): Boolean {
        val now = System.currentTimeMillis()
        return digitSlots.any { it.changedAt > 0L && now - it.changedAt < 900L }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
                addAction(Intent.ACTION_DATE_CHANGED)
            }
            context.registerReceiver(timeReceiver, filter)
            receiverRegistered = true
        }
        attached = true
        updateClock()
        handler.removeCallbacks(ticker)
        handler.post(ticker)
    }

    override fun onDetachedFromWindow() {
        attached = false
        handler.removeCallbacks(ticker)
        handler.removeCallbacks(swipeFrame)
        if (receiverRegistered) {
            try {
                context.unregisterReceiver(timeReceiver)
            } catch (_: IllegalArgumentException) {
            }
            receiverRegistered = false
        }
        clearTransitionBitmaps()
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        clearTransitionBitmaps()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val density = resources.displayMetrics.density.coerceAtLeast(1f)
        canvas.save()
        canvas.scale(1f / density, 1f / density)
        if (swipeDragging || swipeAnimating) {
            drawTransition(canvas, width / density)
        } else {
            drawFace(canvas, page)
        }
        canvas.restore()
    }

    private fun drawTransition(canvas: Canvas, logicalWidth: Float) {
        val current = currentBitmap ?: renderFaceBitmap(page).also { currentBitmap = it }
        if (previousBitmap == null) previousBitmap = renderFaceBitmap((page - 1 + PAGE_COUNT) % PAGE_COUNT)
        if (nextBitmap == null) nextBitmap = renderFaceBitmap((page + 1) % PAGE_COUNT)
        val offset = swipeOffset
        if (offset > 0f) {
            canvas.drawBitmap(current, offset, 0f, bitmapPaint)
            previousBitmap?.let { canvas.drawBitmap(it, offset - logicalWidth, 0f, bitmapPaint) }
        } else {
            canvas.drawBitmap(current, offset, 0f, bitmapPaint)
            nextBitmap?.let { canvas.drawBitmap(it, offset + logicalWidth, 0f, bitmapPaint) }
        }
    }

    private fun renderFaceBitmap(targetPage: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), Bitmap.Config.RGB_565)
        val target = Canvas(bitmap)
        val density = resources.displayMetrics.density.coerceAtLeast(1f)
        target.scale(1f / density, 1f / density)
        drawFace(target, targetPage, false)
        return bitmap
    }

    private fun clearTransitionBitmaps() {
        currentBitmap?.recycle()
        previousBitmap?.recycle()
        nextBitmap?.recycle()
        currentBitmap = null
        previousBitmap = null
        nextBitmap = null
    }

    private fun startSwipeAnimation(direction: Int) {
        swipeDirection = direction
        swipeFrom = swipeOffset
        val logicalWidth = width / resources.displayMetrics.density.coerceAtLeast(1f)
        swipeTo = if (direction == 0) 0f else direction * logicalWidth
        swipeStart = System.currentTimeMillis()
        swipeAnimating = true
        handler.removeCallbacks(swipeFrame)
        handler.post(swipeFrame)
    }

    private fun finishSwipe() {
        handler.removeCallbacks(swipeFrame)
        val completedDirection = swipeDirection
        if (completedDirection != 0) {
            page = (page - completedDirection + PAGE_COUNT) % PAGE_COUNT
            prefs.edit().putInt("page", page).apply()
        }
        swipeDragging = false
        swipeAnimating = false
        swipeOffset = 0f
        swipeDirection = 0
        clearTransitionBitmaps()
        if (page != prefs.getInt("page", page)) prefs.edit().putInt("page", page).apply()
        if (completedDirection != 0) showToast()
        updateClock()
        invalidate()
    }

    private fun showToast() {
        toastUntil = System.currentTimeMillis() + 1500L
        invalidate()
        handler.postDelayed({ invalidate() }, 1600L)
    }

    private fun toggleTheme() {
        theme = (theme + 1) % THEME_COUNT
        prefs.edit().putInt("theme", theme).apply()
        showToast()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (swipeAnimating) return true
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x / resources.displayMetrics.density
                downY = event.y / resources.displayMetrics.density
                downAt = System.currentTimeMillis()
                swipeOffset = 0f
                swipeDragging = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val density = resources.displayMetrics.density.coerceAtLeast(1f)
                val x = event.x / density
                val y = event.y / density
                val dx = x - downX
                val dy = y - downY
                if (!swipeDragging && abs(dx) > 8f && abs(dx) > abs(dy) &&
                    !(downX > width / density - 64f && downY < 64f)) {
                    swipeDragging = true
                    currentBitmap = renderFaceBitmap(page)
                    previousBitmap = renderFaceBitmap((page - 1 + PAGE_COUNT) % PAGE_COUNT)
                    nextBitmap = renderFaceBitmap((page + 1) % PAGE_COUNT)
                }
                if (swipeDragging) {
                    swipeOffset = dx
                    invalidate()
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (!swipeDragging) {
                    val density = resources.displayMetrics.density.coerceAtLeast(1f)
                    if (event.actionMasked == MotionEvent.ACTION_UP &&
                        downX > width / density - 64f && downY < 64f) {
                        toggleTheme()
                    }
                    return true
                }
                val elapsed = System.currentTimeMillis() - downAt
                val logicalWidth = width / resources.displayMetrics.density.coerceAtLeast(1f)
                val direction = if (abs(swipeOffset) > logicalWidth * .25f ||
                    (abs(swipeOffset) > 30f && elapsed < 300L)) {
                    if (swipeOffset > 0f) 1 else -1
                } else 0
                startSwipeAnimation(direction)
                return true
            }
        }
        return true
    }

    private fun drawFace(canvas: Canvas, index: Int, showOverlay: Boolean = true) {
        val previousCanvas = currentCanvas
        val previousShapeCanvas = canvasForShape
        currentCanvas = canvas
        canvasForShape = canvas
        val density = resources.displayMetrics.density.coerceAtLeast(1f)
        val w = width / density
        val h = height / density
        val landscape = w > h
        val unit = min(w / 100f, h / (if (landscape) 100f else 140f))
        val centerX = w / 2f
        val centerY = h / 2f - 5f * unit
        val now = Calendar.getInstance()
        val minute = now.get(Calendar.MINUTE)
        val analog = ClockFaceCatalog.isAnalog(index)
        val layout = ClockFaceCatalog.layoutIndex(index)
        val styleIndex = ClockFaceCatalog.styleIndex(index)
        val style = STYLES[styleIndex]
        val colors = PALETTES[ClockFaceCatalog.paletteIndex(index)]
        val paletteStart = if (theme == 1) 4 else 0
        var background = Color.parseColor(colors[paletteStart])
        val main = Color.parseColor(colors[paletteStart + 1])
        val onMain = Color.parseColor(colors[paletteStart + 2])
        val accent = Color.parseColor(colors[paletteStart + 3])
        if (theme == 2) background = Color.BLACK
        val dateColor = accent

        canvas.drawColor(background)
        canvas.save()
        canvas.translate(sin(minute * .7f) * unit, cos(minute * .5f) * unit)

        var dateY = h / 2f + (if (landscape) 41f else 62f) * unit
        var dateX = centerX
        var dateAlign = Paint.Align.CENTER

        if (analog) {
            val variant = index - ClockFaceCatalog.DIGITAL_FACE_COUNT
            val t = if (digitSlots[3].changedAt == 0L) 1.0
                else (System.currentTimeMillis() - digitSlots[3].changedAt) / 1000.0
            val bounce = if (t < .8) 1.0 - kotlin.math.exp(-7.0 * t) * cos(17.0 * t) else 1.0
            setFill(main)
            when (variant) {
                0 -> drawCookie(canvas, centerX, centerY, 45f * unit, 8)
                1 -> drawCookie(canvas, centerX, centerY, 45f * unit, 12)
                2 -> drawCircle(canvas, centerX, centerY, 45f * unit)
                3 -> drawRoundRect(canvas, centerX - 44f * unit, centerY - 44f * unit,
                    centerX + 44f * unit, centerY + 44f * unit, 28f * unit)
                4 -> drawCookie(canvas, centerX, centerY, 45f * unit, 4)
            }
            val faceColor = if (variant == 5) main else onMain
            if (variant > 1) {
                for (i in 0 until 12) {
                    val angle = i * Math.PI / 6.0
                    setFill(faceColor)
                    drawCircle(canvas,
                        centerX + (37f * unit * sin(angle)).toFloat(),
                        centerY - (37f * unit * cos(angle)).toFloat(),
                        (if (i % 3 == 0) 1.8f else .8f) * unit)
                }
            }
            drawHand(canvas, centerX, centerY,
                (now.get(Calendar.HOUR) % 12 + minute / 60f) * 30f,
                20f * unit, (if (variant % 2 == 1) 6f else 9f) * unit, faceColor)
            drawHand(canvas, centerX, centerY, (minute - 1f + bounce.toFloat()) * 6f,
                32f * unit, (if (variant % 2 == 1) 3f else 5f) * unit,
                if (variant == 5) accent else background)
            setFill(accent)
            drawCircle(canvas, centerX, centerY, 4f * unit)
        } else {
            val gap = GAPS[styleIndex]
            fun pairAt(firstDigit: Int, x: Float, y: Float, size: Float, color: Int) {
                drawDigit(firstDigit, style, x - size * gap / 2f, y, size, color)
                drawDigit(firstDigit + 1, style, x + size * gap / 2f, y, size, color)
            }
            fun two(x1: Float, y1: Float, x2: Float, y2: Float, size: Float, c1: Int, c2: Int) {
                pairAt(0, x1, y1, size, c1)
                pairAt(2, x2, y2, size, c2)
            }
            fun line(y: Float, size: Float, c1: Int, c2: Int) {
                pairAt(0, centerX - size * gap * 1.25f, y, size, c1)
                pairAt(2, centerX + size * gap * 1.25f, y, size, c2)
                setFill(c2)
                drawCircle(canvas, centerX, y - size * .17f, size * .055f)
                drawCircle(canvas, centerX, y + size * .17f, size * .055f)
            }
            when (layout) {
                0 -> if (landscape) two(centerX - 42f * unit, centerY,
                    centerX + 42f * unit, centerY, 42f * unit, main, accent)
                    else two(centerX, centerY - 27f * unit, centerX, centerY + 27f * unit,
                        46f * unit, main, accent)
                1 -> {
                    setFill(main); drawCookie(canvas, centerX, centerY, 46f * unit, 12)
                    two(centerX, centerY - 13f * unit, centerX, centerY + 13f * unit,
                        22f * unit, onMain, onMain)
                }
                2 -> {
                    for (i in 0 until 2) {
                        val x = centerX + (if (i == 1) 23f else -23f) * unit
                        setFill(if (i == 1) accent else main)
                        drawRoundRect(canvas, x - 22f * unit, centerY - 34f * unit,
                            x + 22f * unit, centerY + 34f * unit, 22f * unit)
                        pairAt(i * 2, x, centerY, 21f * unit, onMain)
                    }
                }
                3 -> line(centerY, (if (landscape) 30f else 19f) * unit, main, accent)
                4 -> {
                    for (i in 0 until 4) {
                        val x = centerX + (if (i < 2) -4f else 4f) * unit + (i - 1.5f) * 22f * unit
                        setFill(main)
                        drawRoundRect(canvas, x - 10f * unit, centerY - 22f * unit,
                            x + 10f * unit, centerY + 22f * unit, 5f * unit)
                        drawDigit(i, style, x, centerY, 22f * unit, onMain)
                        setFill(background)
                        canvas.drawRect(x - 10f * unit, centerY - .3f * unit,
                            x + 10f * unit, centerY + .3f * unit, paint)
                    }
                }
                5 -> {
                    val progress = floatArrayOf(minute / 60f,
                        (now.get(Calendar.HOUR) % 12 + minute / 60f) / 12f)
                    for (i in 0 until 2) {
                        paint.style = Paint.Style.STROKE
                        paint.strokeWidth = 4f * unit
                        paint.strokeCap = Paint.Cap.ROUND
                        paint.color = if (i == 1) accent else main
                        paint.alpha = 46
                        canvas.drawArc(centerX - (47f - i * 6f) * unit,
                            centerY - (47f - i * 6f) * unit,
                            centerX + (47f - i * 6f) * unit,
                            centerY + (47f - i * 6f) * unit,
                            0f, 360f, false, paint)
                        paint.alpha = 255
                        canvas.drawArc(centerX - (47f - i * 6f) * unit,
                            centerY - (47f - i * 6f) * unit,
                            centerX + (47f - i * 6f) * unit,
                            centerY + (47f - i * 6f) * unit,
                            -90f, 360f * max(.005f, progress[i]), false, paint)
                    }
                    two(centerX, centerY - 11f * unit, centerX, centerY + 11f * unit,
                        18f * unit, main, accent)
                }
                6 -> {
                    two(centerX - 13f * unit, centerY - 21f * unit,
                        centerX + 13f * unit, centerY + 21f * unit, 35f * unit, main, accent)
                    dateAlign = Paint.Align.LEFT
                    dateX = centerX - 42f * unit
                }
                7 -> {
                    for (i in 0 until 4) {
                        val x = centerX + (if (i % 2 == 1) 18f else -18f) * unit
                        val y = centerY + (if (i < 2) -18f else 18f) * unit
                        setFill(if (i == 1 || i == 2) accent else main)
                        if (i == 0 || i == 3) drawCircle(canvas, x, y, 17f * unit)
                        else drawRoundRect(canvas, x - 17f * unit, y - 17f * unit,
                            x + 17f * unit, y + 17f * unit, 10f * unit)
                        drawDigit(i, style, x, y, 18f * unit, onMain)
                    }
                }
                8 -> {
                    setFill(main)
                    drawPolygon(canvas, floatArrayOf(-3f * unit, -3f * unit,
                        w + 3f * unit, -3f * unit, w + 3f * unit, h * .38f,
                        -3f * unit, h * .58f))
                    two(centerX - 10f * unit, h * .25f, centerX + 10f * unit,
                        h * .72f, 34f * unit, onMain, main)
                    dateY = h * .9f
                }
                9 -> {
                    setFill(main); drawCircle(canvas, centerX, centerY - 12f * unit, 34f * unit)
                    pairAt(0, centerX, centerY - 12f * unit, 30f * unit, onMain)
                    pairAt(2, centerX, centerY + 37f * unit, 22f * unit, accent)
                }
                10 -> {
                    setFill(main); canvas.drawRect(-3f * unit, centerY - 33f * unit,
                        w + 3f * unit, centerY - unit, paint)
                    setFill(accent); canvas.drawRect(-3f * unit, centerY + unit,
                        w + 3f * unit, centerY + 33f * unit, paint)
                    two(centerX, centerY - 17f * unit, centerX, centerY + 17f * unit,
                        25f * unit, onMain, onMain)
                }
                11 -> {
                    setFill(main); drawCircle(canvas, centerX, centerY - 10f * unit, 36f * unit)
                    canvas.drawRect(centerX - 36f * unit, centerY - 10f * unit,
                        centerX + 36f * unit, centerY + 42f * unit, paint)
                    two(centerX, centerY - 10f * unit, centerX, centerY + 22f * unit,
                        26f * unit, onMain, onMain)
                }
                12 -> {
                    for (i in 0 until 4) {
                        val x = centerX + (i - 1.5f) * 22f * unit
                        val y = centerY + (i - 1.5f) * 18f * unit
                        setFill(if (i % 2 == 1) accent else main)
                        drawCircle(canvas, x, y, 14f * unit)
                        drawDigit(i, style, x, y, 15f * unit, onMain)
                    }
                }
                13 -> {
                    pairAt(0, centerX, centerY - 14f * unit, 52f * unit, main)
                    setFill(accent)
                    drawRoundRect(canvas, centerX - 24f * unit, centerY + 21f * unit,
                        centerX + 24f * unit, centerY + 47f * unit, 13f * unit)
                    pairAt(2, centerX, centerY + 34f * unit, 16f * unit, onMain)
                }
                14 -> {
                    setFill(main)
                    canvas.drawRect(-3f * unit, -3f * unit,
                        centerX - 24f * unit + 3f * unit, h + 3f * unit, paint)
                    setFill(accent)
                    drawRoundRect(canvas, centerX - 31f * unit, centerY - 40f * unit,
                        centerX - 17f * unit, centerY + 40f * unit, 7f * unit)
                    two(centerX + 14f * unit, centerY - 22f * unit,
                        centerX + 14f * unit, centerY + 22f * unit,
                        35f * unit, main, accent)
                    dateX = centerX + 14f * unit
                }
                15 -> {
                    setFill(main)
                    drawPolygon(canvas, floatArrayOf(centerX, centerY - 48f * unit,
                        centerX + 48f * unit, centerY, centerX, centerY + 48f * unit,
                        centerX - 48f * unit, centerY))
                    two(centerX, centerY - 13f * unit, centerX, centerY + 13f * unit,
                        21f * unit, onMain, onMain)
                }
                16 -> {
                    setFill(main); drawCookie(canvas, centerX - 14f * unit, centerY - 23f * unit, 29f * unit, 9)
                    setFill(accent); drawCookie(canvas, centerX + 14f * unit, centerY + 23f * unit, 29f * unit, 6)
                    two(centerX - 14f * unit, centerY - 23f * unit,
                        centerX + 14f * unit, centerY + 23f * unit, 21f * unit, onMain, onMain)
                }
                else -> {
                    setFill(main)
                    drawRoundRect(canvas, centerX - 47f * unit, centerY - 30f * unit,
                        centerX + 47f * unit, centerY + 30f * unit, 20f * unit)
                    setFill(background)
                    drawRoundRect(canvas, centerX - 44f * unit, centerY - 27f * unit,
                        centerX + 44f * unit, centerY + 27f * unit, 17f * unit)
                    line(centerY, 18f * unit, main, accent)
                }
            }
        }

        canvas.restore()
        paint.reset()
        paint.isAntiAlias = true
        paint.color = if (!analog && layout == 8) accent else dateColor
        paint.textAlign = dateAlign
        paint.textSize = 6f * unit
        paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        canvas.drawText(dateLabel, dateX, dateY, paint)
        drawThemeButton(canvas, w)
        if (showOverlay && System.currentTimeMillis() < toastUntil) {
            drawToast(canvas, w, h, index)
        }
        currentCanvas = previousCanvas
        canvasForShape = previousShapeCanvas
    }

    private fun drawDigit(slotIndex: Int, style: String, x: Float, y: Float,
                          size: Float, color: Int) {
        val slot = digitSlots[slotIndex]
        val now = System.currentTimeMillis()
        val t = if (slot.changedAt == 0L) 1.0 else (now - slot.changedAt) / 1000.0
        if (t >= .8) {
            drawShape(style, slot.current, x, y, size, color, 1f)
            return
        }
        if (t < .18) {
            val q = t / .18
            drawShape(style, slot.old, x, y - size * .35f * q.toFloat() * q.toFloat(),
                size * (1f - .25f * q.toFloat()), color, (1.0 - q).toFloat())
        }
        val u = max(0.0, t - .08)
        val e = 1.0 - kotlin.math.exp(-7.0 * u) * cos(17.0 * u)
        val squash = (e - 1.0) * .35
        val alpha = min(1.0, u * 9.0).toFloat()
        val sx = ((.6 + .4 * e) * (1.0 - squash)).toFloat()
        val sy = ((.6 + .4 * e) * (1.0 + squash)).toFloat()
        // The digit is transformed around its center to reproduce the reference spring.
        drawAnimatedShape(style, slot.current, x, y + size * .42f * (1f - e.toFloat()),
            size, color, alpha, sx, sy)
    }

    private fun drawAnimatedShape(style: String, character: Char, x: Float, y: Float,
                                  size: Float, color: Int, alpha: Float, sx: Float, sy: Float) {
        // Each digit scales around the same anchor as the canvas reference's spring animation.
        val save = currentCanvas
        if (save != null) {
            val count = save.save()
            save.translate(x, y)
            save.scale(sx, sy)
            drawShape(style, character, 0f, 0f, size, color, alpha)
            save.restoreToCount(count)
        }
    }

    private var currentCanvas: Canvas? = null

    private fun drawShape(style: String, character: Char, x: Float, y: Float,
                          size: Float, color: Int, alpha: Float) {
        if (alpha <= 0f) return
        when (style) {
            "seg" -> drawSegmentDigit(character, x, y, size, color, alpha)
            "dot" -> drawDotDigit(character, x, y, size, color, alpha)
            else -> {
                val path = getGlyphPath(style, character) ?: return
                val save = currentCanvas?.save() ?: return
                currentCanvas?.translate(x, y)
                currentCanvas?.scale(size / 100f, size / 100f)
                paint.reset()
                paint.isAntiAlias = true
                paint.style = Paint.Style.FILL
                paint.color = color
                paint.alpha = (255f * alpha).toInt().coerceIn(0, 255)
                currentCanvas?.drawPath(path, paint)
                currentCanvas?.restoreToCount(save)
            }
        }
    }

    private fun getGlyphPath(style: String, character: Char): Path? {
        val key = style + character
        pathCache[key]?.let { return it }
        return try {
            val glyphs = glyphData.getJSONObject(style)
            val commands = glyphs.getJSONArray(character.toString())
            val path = Path()
            var index = 0
            while (index < commands.length()) {
                when (commands.getString(index++)) {
                    "M" -> path.moveTo(commands.getDouble(index++).toFloat(), commands.getDouble(index++).toFloat())
                    "L" -> path.lineTo(commands.getDouble(index++).toFloat(), commands.getDouble(index++).toFloat())
                    "Q" -> {
                        val x1 = commands.getDouble(index++).toFloat()
                        val y1 = commands.getDouble(index++).toFloat()
                        val x2 = commands.getDouble(index++).toFloat()
                        val y2 = commands.getDouble(index++).toFloat()
                        path.quadTo(x1, y1, x2, y2)
                    }
                    "C" -> {
                        val x1 = commands.getDouble(index++).toFloat()
                        val y1 = commands.getDouble(index++).toFloat()
                        val x2 = commands.getDouble(index++).toFloat()
                        val y2 = commands.getDouble(index++).toFloat()
                        val x3 = commands.getDouble(index++).toFloat()
                        val y3 = commands.getDouble(index++).toFloat()
                        path.cubicTo(x1, y1, x2, y2, x3, y3)
                    }
                    "Z" -> path.close()
                }
            }
            path.fillType = Path.FillType.WINDING
            pathCache[key] = path
            path
        } catch (_: Exception) {
            null
        }
    }

    private fun drawSegmentDigit(character: Char, x: Float, y: Float,
                                 size: Float, color: Int, alpha: Float) {
        val digit = character - '0'
        if (digit !in 0..9) return
        val width = size * .52f
        val thickness = size * .11f
        val segments = arrayOf(
            floatArrayOf(0f, -size / 2f, 1f), floatArrayOf(0f, 0f, 1f),
            floatArrayOf(0f, size / 2f, 1f), floatArrayOf(-width / 2f, -size / 4f, 0f),
            floatArrayOf(width / 2f, -size / 4f, 0f), floatArrayOf(-width / 2f, size / 4f, 0f),
            floatArrayOf(width / 2f, size / 4f, 0f)
        )
        val names = arrayOf("a", "g", "d", "f", "b", "e", "c")
        for (i in names.indices) {
            val enabled = SEGMENTS[digit].contains(names[i])
            paint.reset()
            paint.isAntiAlias = true
            paint.style = Paint.Style.FILL
            paint.color = color
            paint.alpha = (255f * alpha * (if (enabled) 1f else .09f)).toInt().coerceIn(0, 255)
            val segment = segments[i]
            if (segment[2] == 1f) {
                val left = x + segment[0] - width / 2f + thickness * .6f
                val top = y + segment[1] - thickness / 2f
                canvasForShape?.drawRoundRect(RectF(left, top,
                    left + width - thickness * 1.2f, top + thickness), thickness / 2f, thickness / 2f, paint)
            } else {
                val left = x + segment[0] - thickness / 2f
                val top = y + segment[1] - size / 4f + thickness * .6f
                canvasForShape?.drawRoundRect(RectF(left, top, left + thickness,
                    top + size / 2f - thickness * 1.2f), thickness / 2f, thickness / 2f, paint)
            }
        }
    }

    private fun drawDotDigit(character: Char, x: Float, y: Float,
                             size: Float, color: Int, alpha: Float) {
        val digit = character - '0'
        if (digit !in 0..9) return
        val diameter = size / 5f
        val pattern = DOTS[digit]
        for (row in 0 until 5) {
            val bits = pattern[row] - '0'
            for (column in 0 until 3) {
                if ((bits and (4 shr column)) != 0) {
                    paint.reset()
                    paint.isAntiAlias = true
                    paint.style = Paint.Style.FILL
                    paint.color = color
                    paint.alpha = (255f * alpha).toInt().coerceIn(0, 255)
                    canvasForShape?.drawCircle(x + (column - 1) * diameter,
                        y + (row - 2) * diameter, diameter * .43f, paint)
                }
            }
        }
    }

    private var canvasForShape: Canvas? = null

    private fun setFill(color: Int) {
        paint.reset()
        paint.isAntiAlias = true
        paint.style = Paint.Style.FILL
        paint.color = color
    }

    private fun drawCircle(canvas: Canvas, x: Float, y: Float, radius: Float) {
        canvas.drawCircle(x, y, radius, paint)
    }

    private fun drawRoundRect(canvas: Canvas, left: Float, top: Float,
                              right: Float, bottom: Float, radius: Float) {
        canvas.drawRoundRect(RectF(left, top, right, bottom), radius, radius, paint)
    }

    private fun drawCookie(canvas: Canvas, x: Float, y: Float, radius: Float, points: Int) {
        val path = Path()
        for (i in 0..180) {
            val angle = i * Math.PI / 90.0
            val r = radius * (1.0 + .055 * cos(angle * points))
            val px = x + (r * cos(angle)).toFloat()
            val py = y + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawPolygon(canvas: Canvas, points: FloatArray) {
        val path = Path()
        path.moveTo(points[0], points[1])
        var i = 2
        while (i < points.size) {
            path.lineTo(points[i], points[i + 1])
            i += 2
        }
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawHand(canvas: Canvas, x: Float, y: Float, angle: Float,
                         length: Float, stroke: Float, color: Int) {
        val radians = Math.toRadians(angle.toDouble())
        paint.reset()
        paint.isAntiAlias = true
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = stroke
        paint.color = color
        canvas.drawLine(x, y,
            x + (length * sin(radians)).toFloat(),
            y - (length * cos(radians)).toFloat(), paint)
    }

    private fun drawThemeButton(canvas: Canvas, logicalWidth: Float) {
        val x = logicalWidth - 34f
        val y = 34f
        setFill(if (theme == 1) Color.parseColor("#e8e0ee") else Color.parseColor("#2b2930"))
        drawRoundRect(canvas, x - 22f, y - 22f, x + 22f, y + 22f, 16f)
        val ink = if (theme == 1) Color.parseColor("#21005d") else Color.parseColor("#eaddff")
        setFill(ink)
        paint.strokeWidth = 2f
        when (theme) {
            0 -> {
                drawCircle(canvas, x, y, 10f)
                setFill(Color.parseColor("#2b2930"))
                drawCircle(canvas, x + 5f, y - 4f, 8f)
            }
            1 -> {
                drawCircle(canvas, x, y, 6f)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2f
                for (i in 0 until 8) {
                    val angle = i * .7854
                    canvas.drawLine(x + (cos(angle) * 9.0).toFloat(), y + (sin(angle) * 9.0).toFloat(),
                        x + (cos(angle) * 12.0).toFloat(), y + (sin(angle) * 12.0).toFloat(), paint)
                }
            }
            else -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f
                canvas.drawCircle(x, y, 10f, paint)
                setFill(ink)
                drawCircle(canvas, x, y, 4f)
            }
        }
    }

    private fun drawToast(canvas: Canvas, logicalWidth: Float, logicalHeight: Float, index: Int) {
        val label = (index + 1).toString() + " / " + PAGE_COUNT + "  " +
            arrayOf("Dark", "Light", "AMOLED")[theme]
        setFill(Color.parseColor("#2b2930"))
        drawRoundRect(canvas, logicalWidth / 2f - 72f, logicalHeight - 40f,
            logicalWidth / 2f + 72f, logicalHeight - 12f, 14f)
        paint.reset()
        paint.isAntiAlias = true
        paint.color = Color.parseColor("#eaddff")
        paint.textSize = 13f
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        canvas.drawText(label, logicalWidth / 2f, logicalHeight - 26f, paint)
    }
}
