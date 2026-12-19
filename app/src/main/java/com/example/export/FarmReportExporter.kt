package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.CropPlan
import com.example.data.JournalEntry
import com.example.data.KhataEntry
import com.example.data.SchemeReminder
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FarmReportInput(
    val farmerName: String,
    val villageOrMandal: String,
    val districtName: String,
    val landAcres: String,
    val purposeLabel: String,
    val includeKhata: Boolean,
    val includeCropPlans: Boolean,
    val includeSchemeReminders: Boolean,
    val includeJournal: Boolean,
    val khataEntries: List<KhataEntry>,
    val cropPlans: List<CropPlan>,
    val schemeReminders: List<SchemeReminder>,
    val journalEntries: List<JournalEntry>
)

object FarmReportExporter {

    private val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val fileTimestampFmt = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault())
    private val inrFmt = NumberFormat.getIntegerInstance(Locale("en", "IN"))

    fun buildPlainTextSummary(input: FarmReportInput): String {
        val totalIncome = input.khataEntries.filter { it.entryType == "INCOME" }.sumOf { it.amountInr }
        val totalExpense = input.khataEntries.filter { it.entryType == "EXPENSE" }.sumOf { it.amountInr }
        val netProfit = totalIncome - totalExpense
        val generatedOn = dateFmt.format(Date())

        return buildString {
            appendLine("AGRO BUDDY — FARM & KCC SUMMARY REPORT")
            appendLine("Generated: $generatedOn | Purpose: ${input.purposeLabel}")
            appendLine("Farmer: ${input.farmerName.ifBlank { "Local Farmer" }}")
            val loc = listOf(input.villageOrMandal.trim(), input.districtName.trim())
                .filter { it.isNotBlank() }
                .joinToString(", ")
            appendLine("Location: ${loc.ifBlank { input.districtName }} | Holding: ${input.landAcres.ifBlank { "-" }} Acres")
            appendLine()

            if (input.includeKhata) {
                appendLine("1. FARM KHATA FINANCIALS (${input.khataEntries.size} entries)")
                appendLine("• Total Income: Rs. ${inrFmt.format(totalIncome.toLong())}")
                appendLine("• Total Expense: Rs. ${inrFmt.format(totalExpense.toLong())}")
                appendLine("• Net Balance: Rs. ${inrFmt.format(netProfit.toLong())}")
                input.khataEntries.take(6).forEach { e ->
                    val sign = if (e.entryType == "INCOME") "+" else "-"
                    appendLine("  - [${dateFmt.format(Date(e.entryDateEpochMs))}] ${e.cropName} (${e.category}): $sign Rs.${inrFmt.format(e.amountInr.toLong())}")
                }
                appendLine()
            }

            if (input.includeCropPlans) {
                appendLine("2. ACTIVE CROP PLOTS (${input.cropPlans.size})")
                if (input.cropPlans.isEmpty()) {
                    appendLine("• No active crop calendar plots logged yet.")
                } else {
                    input.cropPlans.take(6).forEach { plan ->
                        appendLine("• ${plan.cropName} (${plan.plotName}, ${plan.acres} ac) — Sown ${dateFmt.format(Date(plan.sowingDateEpochMs))} (${plan.completedStages.size}/6 stages done)")
                    }
                }
                appendLine()
            }

            if (input.includeSchemeReminders) {
                val openAlerts = input.schemeReminders.filter { !it.isCompleted }
                appendLine("3. KISAN SCHEME ALERTS (${openAlerts.size} active)")
                if (openAlerts.isEmpty()) {
                    appendLine("• No pending Kisan scheme reminders.")
                } else {
                    openAlerts.take(6).forEach { rem ->
                        appendLine("• ${rem.schemeName} [${rem.reminderType}] — ${rem.releaseWindowLabel}")
                    }
                }
                appendLine()
            }

            if (input.includeJournal) {
                appendLine("4. FIELD JOURNAL & SOIL / DIAGNOSIS LOG (${input.journalEntries.size})")
                if (input.journalEntries.isEmpty()) {
                    appendLine("• No saved field diagnoses or soil tests yet.")
                } else {
                    input.journalEntries.take(6).forEach { j ->
                        appendLine("• [${j.entryKind}] ${j.title} (${j.cropName}, Status: ${j.recoveryStatus})")
                    }
                }
                appendLine()
            }

            appendLine("Generated offline via Agro Buddy")
        }.trim()
    }

    fun generatePdfFile(context: Context, input: FarmReportInput): File {
        val dir = File(context.cacheDir, "farm_reports").apply { mkdirs() }
        val file = File(dir, "AgroBuddy_Report_${fileTimestampFmt.format(Date())}.pdf")

        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val contentWidth = pageWidth - margin * 2

        val headerPaint = Paint().apply {
            color = Color.rgb(10, 21, 15)
            style = Paint.Style.FILL
        }
        val accentPaint = Paint().apply {
            color = Color.rgb(46, 125, 50)
            style = Paint.Style.FILL
        }
        val cardBgPaint = Paint().apply {
            color = Color.rgb(243, 246, 242)
            style = Paint.Style.FILL
        }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subHeaderPaint = Paint().apply {
            color = Color.rgb(180, 235, 200)
            textSize = 10.5f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(27, 94, 32)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyBoldPaint = Paint().apply {
            color = Color.rgb(20, 30, 24)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(45, 58, 50)
            textSize = 10f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = Color.rgb(105, 118, 110)
            textSize = 9f
            isAntiAlias = true
        }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = 0f

        fun startNewPage() {
            doc.finishPage(page)
            pageNum += 1
            page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            canvas = page.canvas
            y = 48f
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - 54f) {
                startNewPage()
            }
        }

        fun drawWrappedLine(text: String, paint: Paint, x: Float = margin, maxW: Float = contentWidth, lineGap: Float = 14f) {
            val words = text.split(" ")
            var line = ""
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) <= maxW) {
                    line = candidate
                } else {
                    ensureSpace(lineGap + 4f)
                    canvas.drawText(line, x, y, paint)
                    y += lineGap
                    line = word
                }
            }
            if (line.isNotEmpty()) {
                ensureSpace(lineGap + 4f)
                canvas.drawText(line, x, y, paint)
                y += lineGap
            }
        }

        // Top Header Band
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 86f, headerPaint)
        canvas.drawRect(0f, 82f, pageWidth.toFloat(), 86f, accentPaint)
        canvas.drawText("AGRO BUDDY — FARM & KCC REPORT", margin, 36f, titlePaint)
        canvas.drawText(
            "Purpose: ${input.purposeLabel}  |  Generated: ${dateFmt.format(Date())}",
            margin,
            58f,
            subHeaderPaint
        )
        y = 108f

        // Farmer Metadata Card
        canvas.drawRoundRect(margin, y, pageWidth - margin, y + 54f, 10f, 10f, cardBgPaint)
        canvas.drawText(
            "Farmer: ${input.farmerName.ifBlank { "Local Farmer" }}",
            margin + 12f,
            y + 20f,
            bodyBoldPaint
        )
        val loc = listOf(input.villageOrMandal.trim(), input.districtName.trim())
            .filter { it.isNotBlank() }
            .joinToString(", ")
        canvas.drawText(
            "Location: ${loc.ifBlank { input.districtName }}   |   Land Holding: ${input.landAcres.ifBlank { "-" }} Acres",
            margin + 12f,
            y + 39f,
            bodyPaint
        )
        y += 74f

        // Section 1: Khata
        if (input.includeKhata) {
            ensureSpace(95f)
            canvas.drawText("1. Farm Khata Financial Summary", margin, y, sectionPaint)
            y += 16f

            val income = input.khataEntries.filter { it.entryType == "INCOME" }.sumOf { it.amountInr }
            val expense = input.khataEntries.filter { it.entryType == "EXPENSE" }.sumOf { it.amountInr }
            val net = income - expense

            canvas.drawRoundRect(margin, y, pageWidth - margin, y + 40f, 8f, 8f, cardBgPaint)
            canvas.drawText(
                "Income: Rs.${inrFmt.format(income.toLong())}     Expense: Rs.${inrFmt.format(expense.toLong())}     Net: Rs.${inrFmt.format(net.toLong())}",
                margin + 12f,
                y + 24f,
                bodyBoldPaint
            )
            y += 54f

            if (input.khataEntries.isEmpty()) {
                drawWrappedLine("No Farm Khata entries logged yet.", mutedPaint)
            } else {
                input.khataEntries.take(12).forEach { e ->
                    val sign = if (e.entryType == "INCOME") "+" else "-"
                    val noteSuffix = if (!e.note.isNullOrBlank()) " (${e.note})" else ""
                    drawWrappedLine(
                        "${dateFmt.format(Date(e.entryDateEpochMs))}  |  ${e.cropName} [${e.category}]  |  $sign Rs.${inrFmt.format(e.amountInr.toLong())}$noteSuffix",
                        bodyPaint
                    )
                }
            }
            y += 12f
        }

        // Section 2: Crop Calendar
        if (input.includeCropPlans) {
            ensureSpace(50f)
            canvas.drawText("2. Active Crop Plots & Stages", margin, y, sectionPaint)
            y += 16f
            if (input.cropPlans.isEmpty()) {
                drawWrappedLine("No crop plans recorded.", mutedPaint)
            } else {
                input.cropPlans.forEach { p ->
                    drawWrappedLine(
                        "• ${p.cropName} — ${p.plotName} (${p.acres} Acres), Sown ${dateFmt.format(Date(p.sowingDateEpochMs))}, Completed ${p.completedStages.size}/6 stages",
                        bodyPaint
                    )
                }
            }
            y += 12f
        }

        // Section 3: Kisan Schemes
        if (input.includeSchemeReminders) {
            ensureSpace(50f)
            canvas.drawText("3. Kisan Government Scheme Reminders", margin, y, sectionPaint)
            y += 16f
            val active = input.schemeReminders.filter { !it.isCompleted }
            if (active.isEmpty()) {
                drawWrappedLine("No active scheme alerts saved.", mutedPaint)
            } else {
                active.forEach { r ->
                    drawWrappedLine(
                        "• ${r.schemeName} [${r.reminderType}] — Window: ${r.releaseWindowLabel} (Remind ${dateFmt.format(Date(r.remindAtEpochMs))})",
                        bodyPaint
                    )
                }
            }
            y += 12f
        }

        // Section 4: Field Journal
        if (input.includeJournal) {
            ensureSpace(50f)
            canvas.drawText("4. Field Journal, Soil Tests & Scans", margin, y, sectionPaint)
            y += 16f
            if (input.journalEntries.isEmpty()) {
                drawWrappedLine("No field journal records logged yet.", mutedPaint)
            } else {
                input.journalEntries.take(10).forEach { j ->
                    drawWrappedLine(
                        "• [${j.entryKind}] ${j.title} — ${j.cropName} (${j.plotName}) • Status: ${j.recoveryStatus}",
                        bodyBoldPaint
                    )
                    if (j.summary.isNotBlank()) {
                        drawWrappedLine("  ${j.summary}", bodyPaint, x = margin + 8f, maxW = contentWidth - 8f)
                    }
                }
            }
        }

        // Footer on last page
        canvas.drawText(
            "Generated by Agro Buddy Smart Farm Assistant • Page $pageNum",
            margin,
            pageHeight - 24f,
            mutedPaint
        )

        doc.finishPage(page)
        FileOutputStream(file).use { out ->
            doc.writeTo(out)
        }
        doc.close()
        return file
    }

    fun sharePdf(context: Context, pdfFile: File, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Farm PDF Report"))
    }

    fun shareText(context: Context, summaryText: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, summaryText)
        }
        context.startActivity(Intent.createChooser(intent, "Share Farm Summary"))
    }
}
