package com.sarnoetics.matricmass.presentation.ui

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.sarnoetics.matricmass.R
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object AchievementShareHelper {

    /**
     * Helper to render vector/bitmap drawables into specific bounds on the Canvas.
     */
    private fun drawDrawable(
        canvas: Canvas,
        context: Context,
        drawableRes: Int,
        destination: RectF,
        tintColor: Int? = null
    ) {
        val drawable: Drawable = ContextCompat.getDrawable(context, drawableRes) ?: return
        canvas.save()
        drawable.bounds = Rect(
            destination.left.toInt(),
            destination.top.toInt(),
            destination.right.toInt(),
            destination.bottom.toInt()
        )
        if (tintColor != null) {
            drawable.setTint(tintColor)
        }
        drawable.draw(canvas)
        canvas.restore()
    }

    /**
     * Creates a high-end 1080 × 1920 Instagram Story achievement poster bitmap using SVG vector assets.
     */
    private fun createAchievementImage(
        context: Context,
        title: String,
        subtitle: String,
        metricHighlight: String,
        secondaryMetric: String? = null
    ): File? {
        return try {
            val width = 1080
            val height = 1920
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val centerX = width / 2f
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)

            // 1. FULL BACKGROUND ASSET (achievement_background.xml)
            drawDrawable(canvas, context, R.drawable.achievement_background, RectF(0f, 0f, 1080f, 1920f))

            // 2. CONFETTI ASSET OVERLAY (decorative_confetti.xml)
            drawDrawable(canvas, context, R.drawable.decorative_confetti, RectF(0f, 0f, 1080f, 1920f))

            // 3. TOP BRANDING: metricmass_logo.xml + "METRICMASS" Typography
            drawTopBranding(context, canvas, centerX, 130f)

            // 4. LAUREL WREATH (laurel.xml)
            val laurelRect = RectF(centerX - 270f, 380f, centerX + 270f, 650f)
            drawDrawable(canvas, context, R.drawable.laurel, laurelRect)

            // 5. TROPHY VISUAL (trophy.xml)
            val trophyRect = RectF(centerX - 190f, 310f, centerX + 190f, 690f)
            drawDrawable(canvas, context, R.drawable.trophy, trophyRect)

            // 6. ACHIEVEMENT BADGE: Pill with crown.xml & dynamic title
            val badgeY = 740f
            drawAchievementBadge(context, canvas, centerX, badgeY, title)

            // 7. DYNAMIC EXERCISE NAME: Multi-line wrapped text
            val exerciseY = 910f
            drawWrappedCenteredText(
                canvas = canvas,
                text = subtitle,
                centerX = centerX,
                startY = exerciseY,
                maxWidth = 920f,
                textSize = 62f,
                textColor = Color.parseColor("#F8FAFF"),
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            )

            // 8. MAIN ACHIEVEMENT METRIC: Cyan to Emerald gradient text
            val metricY = 1110f
            drawMetricHighlight(canvas, centerX, metricY, metricHighlight)

            // 9. SECONDARY METRIC PILL (dumbbell.xml + secondaryMetric)
            var currentY = 1205f
            if (!secondaryMetric.isNullOrBlank()) {
                drawSecondaryMetricPill(context, canvas, centerX, currentY, secondaryMetric)
                currentY += 85f
            } else {
                currentY += 25f
            }

            // 10. HORIZONTAL GRADIENT DIVIDER
            drawGradientDivider(canvas, centerX, currentY)
            currentY += 70f

            // 11. MOTIVATIONAL CELEBRATORY MESSAGE
            paint.shader = null
            paint.color = Color.parseColor("#F8FAFF")
            paint.textSize = 42f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("Crushed personal goals with MetricMass!", centerX, currentY, paint)
            currentY += 65f

            // 12. FEATURE HIGHLIGHTS: dumbbell.xml | analytics.xml | streak.xml / bolt.xml
            drawFeatureHighlights(context, canvas, centerX, currentY)

            // 13. BOTTOM FITNESS VISUAL: Dumbbell & Calligraphy Motto
            drawBottomFitnessVisual(context, canvas, width, height)

            // 14. POSTER BORDER ASSET (border.xml)
            drawDrawable(canvas, context, R.drawable.border, RectF(0f, 0f, 1080f, 1920f))

            // Save to internal app cache
            val cacheDir = File(context.cacheDir, "shared_images").apply { mkdirs() }
            val file = File(cacheDir, "metricmass_story_${System.currentTimeMillis()}.png")
            val fos = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            fos.flush()
            fos.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun drawTopBranding(context: Context, canvas: Canvas, centerX: Float, y: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val logoWidth = 56f
        val logoHeight = 56f
        val text = "METRICMASS"
        paint.textSize = 44f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.letterSpacing = 0.12f

        val textWidth = paint.measureText(text)
        val gap = 20f
        val totalWidth = logoWidth + gap + textWidth
        val startX = centerX - (totalWidth / 2f)

        // Draw official MetricMass logo: R.drawable.matricmass_logo
        val logoRect = RectF(startX, y - 44f, startX + logoWidth, y - 44f + logoHeight)
        drawDrawable(canvas, context, R.drawable.matricmass_logo, logoRect)

        paint.color = Color.parseColor("#F8FAFF")
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText(text, startX + logoWidth + gap, y, paint)
        paint.letterSpacing = 0f
    }

    private fun drawAchievementBadge(
        context: Context,
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        title: String
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val formattedTitle = title.uppercase(Locale.US).replace("ACHIEVEMENT", "").trim() + " ACHIEVEMENT"

        paint.textSize = 34f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.letterSpacing = 0.08f

        val iconWidth = 38f
        val iconHeight = 38f
        val textWidth = paint.measureText(formattedTitle)
        val hPadding = 46f
        val pillHeight = 74f
        val pillWidth = iconWidth + 16f + textWidth + (hPadding * 2)

        val pillRect = RectF(
            centerX - (pillWidth / 2f),
            centerY - (pillHeight / 2f),
            centerX + (pillWidth / 2f),
            centerY + (pillHeight / 2f)
        )

        // Vibrant Gradient Background (#6D4AFF -> #00B0FF)
        paint.shader = LinearGradient(
            pillRect.left, pillRect.top, pillRect.right, pillRect.bottom,
            Color.parseColor("#6D4AFF"),
            Color.parseColor("#00B0FF"),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(pillRect, pillHeight / 2f, pillHeight / 2f, paint)
        paint.shader = null

        // Glow Border Outline
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.5f
        paint.color = Color.parseColor("#80FFFFFF")
        canvas.drawRoundRect(pillRect, pillHeight / 2f, pillHeight / 2f, paint)
        paint.style = Paint.Style.FILL

        // Crown Icon Asset (crown.xml)
        val contentStartX = pillRect.left + hPadding
        val crownRect = RectF(contentStartX, centerY - (iconHeight / 2f), contentStartX + iconWidth, centerY + (iconHeight / 2f))
        drawDrawable(canvas, context, R.drawable.crown, crownRect)

        // Dynamic Title Text
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.LEFT
        val textY = centerY - ((paint.descent() + paint.ascent()) / 2f)
        canvas.drawText(formattedTitle, contentStartX + iconWidth + 16f, textY, paint)
        paint.letterSpacing = 0f
    }

    private fun drawMetricHighlight(canvas: Canvas, centerX: Float, y: Float, metric: String) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.textSize = 126f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER

        // Cyan to Vibrant Emerald LinearGradient (#00F0FF -> #12D6B0)
        paint.shader = LinearGradient(
            centerX - 240f, y - 100f, centerX + 240f, y,
            Color.parseColor("#00E5FF"),
            Color.parseColor("#10B981"),
            Shader.TileMode.CLAMP
        )

        canvas.drawText(metric, centerX, y, paint)
        paint.shader = null
    }

    private fun drawSecondaryMetricPill(
        context: Context,
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        text: String
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.textSize = 30f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val textWidth = paint.measureText(text)

        val iconW = 38f
        val iconH = 26f
        val pillHeight = 56f
        val hPadding = 36f
        val pillWidth = iconW + 14f + textWidth + (hPadding * 2)

        val pillRect = RectF(
            centerX - (pillWidth / 2f),
            centerY - (pillHeight / 2f),
            centerX + (pillWidth / 2f),
            centerY + (pillHeight / 2f)
        )

        // Pill background: Dark Indigo Translucent
        paint.color = Color.parseColor("#CC1E293B")
        canvas.drawRoundRect(pillRect, pillHeight / 2f, pillHeight / 2f, paint)

        // Subtle gradient stroke
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = Color.parseColor("#606366F1")
        canvas.drawRoundRect(pillRect, pillHeight / 2f, pillHeight / 2f, paint)
        paint.style = Paint.Style.FILL

        // Dumbbell icon asset (dumbbell.xml)
        val iconStartX = pillRect.left + hPadding
        val dumbbellRect = RectF(iconStartX, centerY - (iconH / 2f), iconStartX + iconW, centerY + (iconH / 2f))
        drawDrawable(canvas, context, R.drawable.dumbbell, dumbbellRect)

        // Secondary Text
        paint.color = Color.parseColor("#CBD5E1")
        paint.textAlign = Paint.Align.LEFT
        val textY = centerY - ((paint.descent() + paint.ascent()) / 2f)
        canvas.drawText(text, iconStartX + iconW + 14f, textY, paint)
    }

    private fun drawGradientDivider(canvas: Canvas, centerX: Float, y: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val halfWidth = 420f
        paint.shader = LinearGradient(
            centerX - halfWidth, y, centerX + halfWidth, y,
            intArrayOf(Color.TRANSPARENT, Color.parseColor("#806366F1"), Color.parseColor("#803B82F6"), Color.TRANSPARENT),
            floatArrayOf(0f, 0.4f, 0.6f, 1f),
            Shader.TileMode.CLAMP
        )
        paint.strokeWidth = 2.5f
        paint.style = Paint.Style.STROKE
        canvas.drawLine(centerX - halfWidth, y, centerX + halfWidth, y, paint)
        paint.shader = null
        paint.style = Paint.Style.FILL
    }

    private fun drawFeatureHighlights(context: Context, canvas: Canvas, centerX: Float, y: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.textSize = 28f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.parseColor("#94A3B8")

        val item1 = "Smart Workouts"
        val item2 = "Precision Analytics"
        val item3 = "Streaks"

        val w1 = paint.measureText(item1)
        val w2 = paint.measureText(item2)
        val w3 = paint.measureText(item3)
        val iconSize = 26f

        val spacing = 36f
        val separatorWidth = 14f

        val totalWidth = (iconSize + 10f + w1) + spacing + separatorWidth + spacing +
                (iconSize + 10f + w2) + spacing + separatorWidth + spacing +
                (iconSize + 10f + w3)

        var curX = centerX - (totalWidth / 2f)

        fun drawSection(text: String, iconRes: Int, textW: Float) {
            val iTop = y - (iconSize / 2f) - 6f
            drawDrawable(canvas, context, iconRes, RectF(curX, iTop, curX + iconSize, iTop + iconSize))
            curX += iconSize + 10f
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText(text, curX, y, paint)
            curX += textW
        }

        fun drawDivider() {
            curX += spacing
            paint.color = Color.parseColor("#475569")
            canvas.drawText("|", curX, y, paint)
            paint.color = Color.parseColor("#94A3B8")
            curX += separatorWidth + spacing
        }

        // Use dumbbell.xml, analytics.xml, bolt.xml / streak.xml
        drawSection(item1, R.drawable.dumbbell, w1)
        drawDivider()
        drawSection(item2, R.drawable.analytics, w2)
        drawDivider()
        drawSection(item3, R.drawable.bolt, w3)
    }

    private fun drawBottomFitnessVisual(context: Context, canvas: Canvas, width: Int, height: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Dark matte base floor shadow gradient
        paint.shader = LinearGradient(
            0f, height - 440f, 0f, height.toFloat(),
            Color.TRANSPARENT,
            Color.parseColor("#F5020617"),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, height - 440f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null

        // Dumbbell visual at bottom-right (240x150) using R.drawable.dumbbell
        val dumbbellW = 240f
        val dumbbellH = 150f
        val dumbbellRight = width - 80f
        val dumbbellBottom = height - 135f
        val dumbbellRect = RectF(
            dumbbellRight - dumbbellW,
            dumbbellBottom - dumbbellH,
            dumbbellRight,
            dumbbellBottom
        )
        drawDrawable(canvas, context, R.drawable.dumbbell, dumbbellRect)

        // Motto Calligraphy on the left: "Stronger Than Yesterday"
        paint.color = Color.parseColor("#94A3B8")
        paint.textSize = 46f
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        paint.textAlign = Paint.Align.LEFT

        val mx = 130f
        val my = 1690f
        canvas.save()
        canvas.rotate(-12f, mx, my)
        canvas.drawText("Stronger", mx, my - 20f, paint)
        canvas.drawText("Than Yesterday", mx - 10f, my + 42f, paint)

        // Artistic decorative underline
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = Color.parseColor("#818CF8")
        canvas.drawLine(mx - 10f, my + 62f, mx + 240f, my + 54f, paint)
        canvas.restore()
    }

    private fun drawWrappedCenteredText(
        canvas: Canvas,
        text: String,
        centerX: Float,
        startY: Float,
        maxWidth: Float,
        textSize: Float,
        textColor: Int,
        typeface: Typeface
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.textSize = textSize
            this.color = textColor
            this.typeface = typeface
            this.textAlign = Paint.Align.CENTER
        }

        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = StringBuilder()

        for (word in words) {
            val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(candidate) <= maxWidth) {
                currentLine = StringBuilder(candidate)
            } else {
                if (currentLine.isNotEmpty()) {
                    lines.add(currentLine.toString())
                }
                currentLine = StringBuilder(word)
            }
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine.toString())
        }

        // Limit to max 2 lines with clean typography spacing
        val lineHeight = textSize * 1.25f
        val totalHeight = lines.size * lineHeight
        var curY = startY - (totalHeight / 2f) + (textSize * 0.85f)

        for (line in lines.take(2)) {
            canvas.drawText(line, centerX, curY, paint)
            curY += lineHeight
        }
    }

    /**
     * Shares an achievement directly to Instagram Stories if installed, or falls back to Instagram Feed / standard share chooser.
     */
    fun shareAchievementToInstagram(
        context: Context,
        title: String,
        subtitle: String,
        metricHighlight: String,
        secondaryMetric: String? = null,
        captionText: String
    ) {
        val imageFile = createAchievementImage(context, title, subtitle, metricHighlight, secondaryMetric)

        if (imageFile != null) {
            val authority = "${context.packageName}.fileprovider"
            val imageUri = FileProvider.getUriForFile(context, authority, imageFile)

            // Attempt 1: Direct Instagram Story intent
            val storyIntent = Intent("com.instagram.share.ADD_TO_STORY").apply {
                setDataAndType(imageUri, "image/png")
                setPackage("com.instagram.android")
                putExtra("top_background_color", "#050B24")
                putExtra("bottom_background_color", "#081536")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            // Attempt 2: Instagram Feed/Post intent
            val feedIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, imageUri)
                putExtra(Intent.EXTRA_TEXT, captionText)
                setPackage("com.instagram.android")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.grantUriPermission("com.instagram.android", imageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)

            val pm = context.packageManager
            if (storyIntent.resolveActivity(pm) != null) {
                context.startActivity(storyIntent)
                Toast.makeText(context, "Opening Instagram Story...", Toast.LENGTH_SHORT).show()
                return
            } else if (feedIntent.resolveActivity(pm) != null) {
                context.startActivity(feedIntent)
                Toast.makeText(context, "Opening Instagram...", Toast.LENGTH_SHORT).show()
                return
            }
        }

        // Fallback: If image generation fails or Instagram is not directly available, launch standard sharing
        val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
            type = if (imageFile != null) "image/png" else "text/plain"
            if (imageFile != null) {
                val authority = "${context.packageName}.fileprovider"
                val imageUri = FileProvider.getUriForFile(context, authority, imageFile)
                putExtra(Intent.EXTRA_STREAM, imageUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            putExtra(Intent.EXTRA_TEXT, captionText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val chooser = Intent.createChooser(fallbackIntent, "Share Achievement via Instagram / Apps").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
