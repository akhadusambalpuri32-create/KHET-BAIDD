package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.util.Base64
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.DrawableRes
import androidx.core.content.FileProvider
import com.example.model.LeafDiagnosis
import com.example.model.LeafHealthStatus
import com.example.model.LocalizedStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object LeafImageUtils {

    fun computeBitmapHash(bitmap: Bitmap): String {
        val thumb = Bitmap.createScaledBitmap(bitmap, 24, 24, true)
        val pixels = IntArray(24 * 24)
        thumb.getPixels(pixels, 0, 24, 0, 0, 24, 24)
        var hash = 17L
        for (p in pixels) {
            hash = 31L * hash + p.toLong()
        }
        return "${bitmap.width}x${bitmap.height}:$hash"
    }

    fun createCameraCaptureUri(context: Context): Uri {
        val dir = File(context.cacheDir, "leaves").apply { mkdirs() }
        val file = File(dir, "leaf_capture_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    suspend fun decodeScaledBitmapFromUri(
        context: Context,
        uri: Uri,
        maxDimension: Int = 1024
    ): Bitmap? = withContext(Dispatchers.IO) {
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, boundsOptions)
        }
        val sampleSize = calculateInSampleSize(
            boundsOptions.outWidth,
            boundsOptions.outHeight,
            maxDimension
        )
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val rawBitmap = context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, decodeOptions)
        } ?: return@withContext null

        val rotated = applyExifOrientation(context, uri, rawBitmap)
        scaleDownIfNeeded(rotated, maxDimension)
    }

    suspend fun decodeScaledBitmapFromDrawable(
        context: Context,
        @DrawableRes resId: Int,
        maxDimension: Int = 1024
    ): Bitmap? = withContext(Dispatchers.IO) {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, resId, options)
        val sampleSize = calculateInSampleSize(options.outWidth, options.outHeight, maxDimension)
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = BitmapFactory.decodeResource(context.resources, resId, decodeOptions)
            ?: return@withContext null
        scaleDownIfNeeded(bitmap, maxDimension)
    }

    private fun applyExifOrientation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        return try {
            val orientation = context.contentResolver.openInputStream(uri)?.use { input ->
                ExifInterface(input).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL

            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (degrees == 0f) return bitmap
            val matrix = Matrix().apply { postRotate(degrees) }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (_: Exception) {
            bitmap
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        if (width > maxDim || height > maxDim) {
            val halfW = width / 2
            val halfH = height / 2
            while ((halfW / inSampleSize) >= maxDim && (halfH / inSampleSize) >= maxDim) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDimension && h <= maxDimension) return bitmap
        val ratio = minOf(maxDimension.toFloat() / w, maxDimension.toFloat() / h)
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    fun printDiagnosisReport(
        context: Context,
        bitmap: Bitmap?,
        diagnosis: LeafDiagnosis
    ) {
        val strings = LocalizedStrings.get(diagnosis.language)
        val imageBase64 = bitmap?.let { bmp ->
            val thumb = scaleDownIfNeeded(bmp, 480)
            val baos = ByteArrayOutputStream()
            thumb.compress(Bitmap.CompressFormat.JPEG, 82, baos)
            Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        }

        val statusColor = when (diagnosis.healthStatus) {
            LeafHealthStatus.HEALTHY -> "#1B5E20"
            LeafHealthStatus.DISEASED -> "#C62828"
            LeafHealthStatus.NOT_A_LEAF -> "#D97706"
        }
        val timestamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

        val html = buildString {
            append("<!DOCTYPE html><html><head><meta charset='utf-8'/>")
            append("<style>")
            append("body{font-family:sans-serif;color:#132416;margin:24px;line-height:1.5;}")
            append(".header{border-bottom:3px solid #1B5E20;padding-bottom:12px;margin-bottom:16px;}")
            append(".title{font-size:22px;font-weight:bold;color:#1B5E20;margin:0;}")
            append(".sub{font-size:13px;color:#4A5D4D;margin:4px 0 0 0;}")
            append(".badge{display:inline-block;padding:6px 12px;border-radius:16px;color:#fff;font-weight:bold;background:")
            append(statusColor)
            append(";margin:8px 0;}")
            append(".leaf-img{max-width:260px;max-height:200px;border-radius:10px;border:2px solid #CDE2CB;margin:10px 0;}")
            append(".card{border:1px solid #CDE2CB;border-radius:10px;padding:12px 14px;margin-bottom:12px;background:#F8FBF7;}")
            append(".card h3{margin:0 0 6px 0;font-size:15px;color:#1B5E20;}")
            append(".card p, .card li{margin:4px 0;font-size:13px;}")
            append(".footer{margin-top:18px;font-size:11px;color:#4A5D4D;border-top:1px solid #DCE7DA;padding-top:8px;}")
            append("</style></head><body>")
            append("<div class='header'>")
            append("<p class='title'>${escapeHtml(strings.appTitle)}</p>")
            append("<p class='sub'>${escapeHtml(strings.appSubtitle)} | ${escapeHtml(strings.exhibitionTagline)}</p>")
            append("<p class='sub'><strong>${escapeHtml(strings.schoolNameLine)}</strong> | ${escapeHtml(strings.creatorsCreditLine)}</p>")
            append("<p class='sub'>Date: ${escapeHtml(timestamp)} | Language: ${escapeHtml(diagnosis.language.buttonLabel)}</p>")
            append("</div>")
            append("<div class='badge'>${escapeHtml(diagnosis.healthBadgeLabel.ifBlank { strings.diseasedStatusFallback })}</div>")
            if (imageBase64 != null) {
                append("<div><img class='leaf-img' src='data:image/jpeg;base64,$imageBase64' /></div>")
            }
            append("<p><strong>${escapeHtml(strings.cropLabel)}:</strong> ${escapeHtml(diagnosis.cropOrPlantName)}</p>")
            append("<p><strong>${escapeHtml(strings.observationLabel)}:</strong> ${escapeHtml(diagnosis.visualObservation)}</p>")

            append("<div class='card'><h3>${escapeHtml(strings.diseaseNameHeader)}</h3>")
            append("<p><strong>${escapeHtml(diagnosis.diseaseName)}</strong></p>")
            append("<p>${escapeHtml(diagnosis.visibleSymptoms)}</p></div>")

            append("<div class='card'><h3>${escapeHtml(strings.causeHeader)}</h3>")
            append("<p>${escapeHtml(diagnosis.cause)}</p></div>")

            append("<div class='card'><h3>${escapeHtml(strings.solutionHeader)}</h3>")
            append("<p><strong>${escapeHtml(strings.medicineLabel)}:</strong> ${escapeHtml(diagnosis.remedyName)}</p>")
            append("<p><strong>${escapeHtml(strings.dosageLabel)}:</strong> ${escapeHtml(diagnosis.dosageAndQuantity)}</p>")
            if (diagnosis.organicAlternative.isNotBlank()) {
                append("<p><strong>${escapeHtml(strings.organicLabel)}:</strong> ${escapeHtml(diagnosis.organicAlternative)}</p>")
            }
            append("</div>")

            if (diagnosis.preventionTips.isNotEmpty()) {
                append("<div class='card'><h3>${escapeHtml(strings.preventionHeader)}</h3><ul>")
                diagnosis.preventionTips.forEach { tip ->
                    append("<li>${escapeHtml(tip)}</li>")
                }
                append("</ul></div>")
            }

            append("<div class='footer'>${escapeHtml(strings.reportFooterNote)}</div>")
            append("</body></html>")
        }

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean = false

            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    ?: return
                val jobName = "Khet_Baid_Leaf_Report"
                val adapter = view?.createPrintDocumentAdapter(jobName) ?: return
                printManager.print(
                    jobName,
                    adapter,
                    PrintAttributes.Builder().build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    fun shareDiagnosisText(
        context: Context,
        diagnosis: LeafDiagnosis
    ) {
        val strings = LocalizedStrings.get(diagnosis.language)
        val shareText = buildString {
            appendLine(strings.appTitle)
            appendLine(strings.exhibitionTagline)
            appendLine(strings.schoolNameLine)
            appendLine(strings.creatorsCreditLine)
            appendLine("------------------------------")
            appendLine("${strings.cropLabel}: ${diagnosis.cropOrPlantName}")
            appendLine("${diagnosis.healthBadgeLabel.ifBlank { strings.diseasedStatusFallback }}")
            appendLine()
            appendLine("${strings.diseaseNameHeader}: ${diagnosis.diseaseName}")
            if (diagnosis.visibleSymptoms.isNotBlank()) {
                appendLine("${strings.symptomsLabel}: ${diagnosis.visibleSymptoms}")
            }
            appendLine()
            appendLine("${strings.causeHeader}: ${diagnosis.cause}")
            appendLine()
            appendLine("${strings.medicineLabel}: ${diagnosis.remedyName}")
            appendLine("${strings.dosageLabel}: ${diagnosis.dosageAndQuantity}")
            if (diagnosis.organicAlternative.isNotBlank()) {
                appendLine("${strings.organicLabel}: ${diagnosis.organicAlternative}")
            }
            if (diagnosis.preventionTips.isNotEmpty()) {
                appendLine()
                appendLine("${strings.preventionHeader}:")
                diagnosis.preventionTips.forEachIndexed { idx, tip ->
                    appendLine("${idx + 1}. $tip")
                }
            }
            appendLine()
            appendLine(strings.motiveBadgeText)
        }
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_SUBJECT, strings.shareSubject)
            putExtra(android.content.Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(
            android.content.Intent.createChooser(intent, strings.shareBtn)
        )
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
    }
}
