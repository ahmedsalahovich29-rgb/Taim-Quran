package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.ContextCompat
import android.provider.MediaStore
import android.widget.Toast
import com.example.data.util.QiblaCalculator

object ShareHelper {

    fun shareText(context: Context, text: String, title: String = "مشاركة من تيم قرآن") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "$text\n\n— تطبيق تيم قرآن (Taim Quran)")
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun copyText(context: Context, text: String, label: String = "Taim Quran") {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "تم النسخ إلى الحافظة", Toast.LENGTH_SHORT).show()
    }

    /**
     * Renders an elegant Islamic verse card Bitmap and shares it via standard Android share sheet.
     */
    fun shareAyahAsImage(context: Context, ayahText: String, reference: String) {
        try {
            val w = 1080
            val h = 1080
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    intArrayOf(0xFF061930.toInt(), 0xFF0D325E.toInt(), 0xFF0A4A52.toInt()),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

            // Gold decorative border
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 6f
                color = 0xFFD4AF37.toInt()
            }
            canvas.drawRoundRect(RectF(48f, 48f, w - 48f, h - 48f), 36f, 36f, borderPaint)

            // Title
            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFD4AF37.toInt()
                textSize = 42f
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
            }
            canvas.drawText("تيم قرآن • Taim Quran", w / 2f, 150f, titlePaint)

            // Ayah wrapped text
            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFAF8F3.toInt()
                textSize = if (ayahText.length > 140) 44f else 56f
            }
            val textWidth = w - 200
            val layout = StaticLayout.Builder
                .obtain(ayahText, 0, ayahText.length, textPaint, textWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(22f, 1.15f)
                .build()
            canvas.save()
            val textTop = (h - layout.height) / 2f
            canvas.translate(100f, textTop)
            layout.draw(canvas)
            canvas.restore()

            // Reference footer
            val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF2BB5A8.toInt()
                textSize = 36f
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
            }
            canvas.drawText(reference, w / 2f, h - 130f, refPaint)

            // Write to cache and share with content URI via MediaStore (zero storage permission on API 29+)
            val path = MediaStore.Images.Media.insertImage(
                context.contentResolver,
                bmp,
                "taim_ayah_${System.currentTimeMillis()}",
                reference
            )
            if (path != null) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/jpeg"
                    putExtra(Intent.EXTRA_STREAM, Uri.parse(path))
                    putExtra(Intent.EXTRA_TEXT, "$ayahText\n[$reference]\n— تيم قرآن")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "مشاركة الآية كصورة"))
            } else {
                shareText(context, "$ayahText\n[$reference]")
            }
        } catch (_: Exception) {
            shareText(context, "$ayahText\n[$reference]")
        }
    }

    fun openMapsToCoordinates(context: Context, lat: Double, lon: Double, label: String) {
        val uri = Uri.parse("geo:$lat,$lon?q=$lat,$lon(${Uri.encode(label)})")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        } else {
            val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lon"))
            context.startActivity(web)
        }
    }

    fun openQiblaOnMap(context: Context, lat: Double, lon: Double) {
        val bearing = QiblaCalculator.calculateBearing(lat, lon).toInt()
        val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&origin=$lat,$lon&destination=21.422487,39.826206")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "اتجاه القبلة: $bearing°", Toast.LENGTH_SHORT).show()
        }
    }
}
