package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.local.ListingEntity
import com.example.data.local.PosterStyle
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.OutputStream

/**
 * Exact Android PdfDocument port of src/lib/posters.tsx.
 * Generates US Letter (612 x 792 pt) printable flyers for MINIMAL, BOLD, and NEWS styles.
 */
object PosterPdfGenerator {
    private const val PAGE_WIDTH = 612
    private const val PAGE_HEIGHT = 792

    private val NEON_ORANGE = Color.parseColor("#FF6A00")
    private val NEON_GREEN = Color.parseColor("#2CFF75")
    private val NEON_YELLOW = Color.parseColor("#FFF240")
    private val DARK_BG = Color.parseColor("#0A0A0A")

    fun writePosterPdf(
        listing: ListingEntity,
        style: PosterStyle,
        outputStream: OutputStream
    ) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val qrUrl = Pricing.salePublicUrl(listing.qrSlug, refFlyer = true)
        val qrBitmap = QrGenerator.generateQrBitmap(qrUrl, sizePx = 600, transparentBackground = false)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val titleText = listing.title.uppercase()
        val whenText = DateFormatters.formatPosterWhen(listing.startsAt, listing.endsAt)
        val qrSize = 220

        when (style) {
            PosterStyle.BOLD -> {
                // Full black background + neon orange top block (matching posters.tsx)
                paint.color = DARK_BG
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), paint)

                paint.color = NEON_ORANGE
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT * 0.40f, paint)

                // Neon accent rule
                paint.color = NEON_YELLOW
                canvas.drawRect(0f, PAGE_HEIGHT * 0.40f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT * 0.40f + 10f, paint)

                drawWrappedText(
                    canvas = canvas,
                    text = titleText,
                    x = 40f,
                    y = 66f,
                    maxWidth = PAGE_WIDTH - 80,
                    textSize = 48f,
                    color = Color.WHITE,
                    bold = true
                )

                // High-contrast info block
                drawWrappedText(
                    canvas = canvas,
                    text = listing.location,
                    x = 40f,
                    y = PAGE_HEIGHT * 0.45f,
                    maxWidth = PAGE_WIDTH - 80,
                    textSize = 24f,
                    color = NEON_YELLOW,
                    bold = true
                )
                drawWrappedText(
                    canvas = canvas,
                    text = whenText,
                    x = 40f,
                    y = PAGE_HEIGHT * 0.51f,
                    maxWidth = PAGE_WIDTH - 80,
                    textSize = 20f,
                    color = Color.WHITE,
                    bold = false
                )

                // White QR frame
                val qrLeft = PAGE_WIDTH - qrSize - 40
                val qrTop = PAGE_HEIGHT - qrSize - 76
                paint.color = Color.WHITE
                canvas.drawRoundRect(
                    RectF((qrLeft - 14).toFloat(), (qrTop - 14).toFloat(), (qrLeft + qrSize + 14).toFloat(), (qrTop + qrSize + 14).toFloat()),
                    16f,
                    16f,
                    paint
                )
                canvas.drawBitmap(qrBitmap, null, Rect(qrLeft, qrTop, qrLeft + qrSize, qrTop + qrSize), null)

                paint.color = NEON_GREEN
                paint.textSize = 13f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText("SCAN FOR DETAILS", qrLeft.toFloat(), (qrTop + qrSize + 36).toFloat(), paint)

                paint.color = Color.WHITE
                paint.textSize = 16f
                canvas.drawText("saleTAGr", 40f, (PAGE_HEIGHT - 40).toFloat(), paint)
                paint.color = Color.LTGRAY
                paint.textSize = 11f
                paint.typeface = Typeface.DEFAULT
                canvas.drawText("/s/${listing.qrSlug}", 40f, (PAGE_HEIGHT - 22).toFloat(), paint)
            }

            PosterStyle.NEWS -> {
                paint.color = Color.WHITE
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), paint)

                // Bold black newspaper masthead
                paint.color = Color.BLACK
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 96f, paint)
                paint.color = Color.WHITE
                paint.textSize = 36f
                paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                canvas.drawText("THE NEIGHBORHOOD EDITION", 40f, 60f, paint)

                paint.color = NEON_YELLOW
                canvas.drawRect(0f, 96f, PAGE_WIDTH.toFloat(), 106f, paint)

                drawWrappedText(
                    canvas = canvas,
                    text = titleText,
                    x = 40f,
                    y = 132f,
                    maxWidth = PAGE_WIDTH - 80,
                    textSize = 44f,
                    color = Color.BLACK,
                    bold = true
                )

                // Divider rule
                paint.color = Color.BLACK
                canvas.drawRect(40f, 250f, (PAGE_WIDTH - 40).toFloat(), 254f, paint)

                drawWrappedText(
                    canvas = canvas,
                    text = listing.location,
                    x = 40f,
                    y = 278f,
                    maxWidth = PAGE_WIDTH - 80,
                    textSize = 24f,
                    color = Color.BLACK,
                    bold = true
                )
                drawWrappedText(
                    canvas = canvas,
                    text = whenText,
                    x = 40f,
                    y = 330f,
                    maxWidth = PAGE_WIDTH - 80,
                    textSize = 20f,
                    color = Color.DKGRAY,
                    bold = false
                )

                val qrLeft = PAGE_WIDTH - qrSize - 40
                val qrTop = PAGE_HEIGHT - qrSize - 70
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f
                paint.color = Color.BLACK
                canvas.drawRect((qrLeft - 8).toFloat(), (qrTop - 8).toFloat(), (qrLeft + qrSize + 8).toFloat(), (qrTop + qrSize + 8).toFloat(), paint)
                paint.style = Paint.Style.FILL
                canvas.drawBitmap(qrBitmap, null, Rect(qrLeft, qrTop, qrLeft + qrSize, qrTop + qrSize), null)

                paint.color = Color.BLACK
                paint.textSize = 12f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText("SCAN FOR DETAILS", (qrLeft + 34).toFloat(), (qrTop + qrSize + 28).toFloat(), paint)
                paint.textSize = 15f
                canvas.drawText("saleTAGr", 40f, (PAGE_HEIGHT - 40).toFloat(), paint)
                paint.textSize = 11f
                paint.typeface = Typeface.DEFAULT
                canvas.drawText("/s/${listing.qrSlug}", 40f, (PAGE_HEIGHT - 22).toFloat(), paint)
            }

            PosterStyle.MINIMAL -> {
                paint.color = Color.WHITE
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), paint)

                // Subtle neon green top bar (matching posters.tsx)
                paint.color = NEON_GREEN
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 16f, paint)

                drawWrappedText(
                    canvas = canvas,
                    text = titleText,
                    x = 40f,
                    y = 84f,
                    maxWidth = PAGE_WIDTH - 80,
                    textSize = 46f,
                    color = Color.BLACK,
                    bold = true
                )

                drawWrappedText(
                    canvas = canvas,
                    text = listing.location,
                    x = 40f,
                    y = 220f,
                    maxWidth = PAGE_WIDTH - 80,
                    textSize = 24f,
                    color = Color.BLACK,
                    bold = true
                )
                drawWrappedText(
                    canvas = canvas,
                    text = whenText,
                    x = 40f,
                    y = 268f,
                    maxWidth = PAGE_WIDTH - 80,
                    textSize = 20f,
                    color = Color.DKGRAY,
                    bold = false
                )

                val qrLeft = PAGE_WIDTH - qrSize - 40
                val qrTop = PAGE_HEIGHT - qrSize - 70
                canvas.drawBitmap(qrBitmap, null, Rect(qrLeft, qrTop, qrLeft + qrSize, qrTop + qrSize), null)

                paint.color = Color.BLACK
                paint.textSize = 12f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText("SCAN FOR DETAILS", (qrLeft + 34).toFloat(), (qrTop + qrSize + 24).toFloat(), paint)

                paint.textSize = 15f
                canvas.drawText("saleTAGr", 40f, (PAGE_HEIGHT - 40).toFloat(), paint)
                paint.color = Color.DKGRAY
                paint.textSize = 11f
                paint.typeface = Typeface.DEFAULT
                canvas.drawText("/s/${listing.qrSlug}", 40f, (PAGE_HEIGHT - 22).toFloat(), paint)
            }
        }

        qrBitmap.recycle()
        pdfDocument.finishPage(page)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
    }

    private fun drawWrappedText(
        canvas: android.graphics.Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Int,
        textSize: Float,
        color: Int,
        bold: Boolean
    ) {
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.textSize = textSize
            this.typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
        }
        val staticLayout = StaticLayout.Builder.obtain(text, 0, text.length, textPaint, maxWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(4f, 1.05f)
            .setMaxLines(3)
            .build()
        canvas.save()
        canvas.translate(x, y)
        staticLayout.draw(canvas)
        canvas.restore()
    }

    fun generatePosterFile(context: Context, listing: ListingEntity, style: PosterStyle): File {
        val dir = File(context.cacheDir, "posters").apply { mkdirs() }
        val file = File(dir, "saletagr_${listing.qrSlug}_${style.name.lowercase()}.pdf")
        FileOutputStream(file).use { out ->
            writePosterPdf(listing, style, out)
        }
        return file
    }

    fun savePosterToUri(context: Context, uri: Uri, listing: ListingEntity, style: PosterStyle) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            writePosterPdf(listing, style, out)
        }
    }

    fun sharePosterPdf(context: Context, file: File, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "$title - Printable Poster")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share printable poster PDF"))
    }

    fun printPosterPdf(context: Context, file: File, jobName: String) {
        val printManager = context.getSystemService(PrintManager::class.java) ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(file.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    FileInputStream(file).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }
}
