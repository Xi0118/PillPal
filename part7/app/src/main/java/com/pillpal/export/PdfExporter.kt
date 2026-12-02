package com.pillpal.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 本地 PDF 导出（FR13）：使用 android.graphics.pdf.PdfDocument 生成药品清单。
 */
data class PdfExportRow(
    val name: String,
    val member: String?,
    val expiryDate: String,
    val status: String
)

@Singleton
class PdfExporter @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun export(uri: Uri, title: String, rows: List<PdfExportRow>) {
        val output = context.contentResolver.openOutputStream(uri) ?: return
        val document = PdfDocument()

        val titlePaint = textPaint(20f, bold = true)
        val headerPaint = textPaint(12f, bold = true)
        val bodyPaint = textPaint(11f, bold = false)

        val columns = listOf(48f, 200f, 320f, 440f)

        var pageIndex = 0
        var page = document.startPage(pageInfo(pageIndex))
        var canvas = page.canvas
        var y = PAGE_HEIGHT - MARGIN

        // 标题
        canvas.drawText(title, MARGIN, y, titlePaint)
        y -= 30f

        // 表头
        drawRow(canvas, columns, listOf("药品名", "成员", "过期日期", "状态"), headerPaint, y)
        y -= 22f

        for (row in rows) {
            if (y < MARGIN + 24f) {
                document.finishPage(page)
                pageIndex++
                page = document.startPage(pageInfo(pageIndex))
                canvas = page.canvas
                y = PAGE_HEIGHT - MARGIN
            }
            drawRow(
                canvas,
                columns,
                listOf(row.name, row.member ?: "-", row.expiryDate, row.status),
                bodyPaint,
                y
            )
            y -= 18f
        }

        document.finishPage(page)
        output.use { document.writeTo(it) }
        document.close()
    }

    private fun pageInfo(index: Int): PdfDocument.PageInfo =
        PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, index).create()

    private fun textPaint(size: Float, bold: Boolean): Paint = Paint().apply {
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        textSize = size
        color = Color.BLACK
        isAntiAlias = true
    }

    private fun drawRow(
        canvas: Canvas,
        columns: List<Float>,
        values: List<String>,
        paint: Paint,
        y: Float
    ) {
        columns.zip(values).forEach { (x, value) ->
            canvas.drawText(value, x, y, paint)
        }
    }

    private companion object {
        // A4 纵向（points）
        const val PAGE_WIDTH = 595
        const val PAGE_HEIGHT = 842
        const val MARGIN = 48f
    }
}
