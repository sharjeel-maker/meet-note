package com.meetnote.app.sharing

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.meetnote.app.data.entity.MeetingEntity
import com.meetnote.app.summary.ExtractiveSummarizer
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ShareOption { SUMMARY_ONLY, SUMMARY_AND_TRANSCRIPT, TRANSCRIPT_ONLY, AUDIO_FILE }

class ShareManager(private val context: Context) {

    private val summarizer = ExtractiveSummarizer()

    fun shareAsPlainText(meeting: MeetingEntity, option: ShareOption) {
        if (option == ShareOption.AUDIO_FILE) {
            shareAudioFile(meeting)
            return
        }

        val text = buildTextContent(meeting, option)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, meeting.title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, "Share Meeting")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun shareAsPdf(meeting: MeetingEntity, option: ShareOption) {
        val pdfFile = generatePdfFile(meeting, option) ?: return
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_SUBJECT, meeting.title)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share Meeting PDF")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun shareAudioFile(meeting: MeetingEntity) {
        val file = File(meeting.audioPath)
        if (!file.exists()) return

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "audio/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share Audio Recording")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun buildTextContent(meeting: MeetingEntity, option: ShareOption): String {
        val sb = StringBuilder()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val dateStr = dateFormat.format(Date(meeting.timestampMs))

        sb.append("📌 *${meeting.title}*\n")
        sb.append("📅 Date: $dateStr\n\n")

        if (option == ShareOption.SUMMARY_ONLY || option == ShareOption.SUMMARY_AND_TRANSCRIPT) {
            if (meeting.summaryOverview.isNotEmpty()) {
                sb.append("📝 *Quick Summary*\n${meeting.summaryOverview}\n\n")
            }
        }

        if (option == ShareOption.TRANSCRIPT_ONLY || option == ShareOption.SUMMARY_AND_TRANSCRIPT) {
            sb.append("🗣 *Transcript*\n${meeting.fullTranscript}\n")
        }

        return sb.toString()
    }

    private fun generatePdfFile(meeting: MeetingEntity, option: ShareOption): File? {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
        val page = document.startPage(pageInfo)

        val canvas: Canvas = page.canvas
        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 14f
        }

        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 20f
            isFakeBoldText = true
        }

        var y = 50f
        canvas.drawText("MeetNote - ${meeting.title}", 40f, y, titlePaint)
        y += 30f

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        paint.textSize = 12f
        canvas.drawText("Date: ${dateFormat.format(Date(meeting.timestampMs))}", 40f, y, paint)
        y += 30f

        val textContent = buildTextContent(meeting, option)
        val lines = textContent.split("\n")

        for (line in lines) {
            if (y > 780f) break
            canvas.drawText(line, 40f, y, paint)
            y += 20f
        }

        document.finishPage(page)

        val file = File(context.cacheDir, "Meeting_${meeting.id}.pdf")
        return try {
            FileOutputStream(file).use { out ->
                document.writeTo(out)
            }
            document.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            document.close()
            null
        }
    }
}
