package com.pillpal.domain

import com.pillpal.domain.model.ParsedMedicineLabel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 药品标签 OCR 文本解析器（Part 5）。
 *
 * 从 ML Kit 识别出的原始文本中尽力提取：
 * - 过期日期：优先「有效期/失效期/EXP」等关键词后紧跟的日期，否则取全文第一个日期。
 * - 剂量：数字 + 单位（mg / g / ml / 片 / 粒 等）。
 * - 药品名：第一个不像日期 / 关键词 / 剂量的短行。
 *
 * 纯 Kotlin，可单元测试。
 */
object MedicineLabelParser {

    private val ISO_DATE: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    // 「有效期至 / 有效期 / 失效期 / EXP」等关键词（按长度降序，避免「有效期至」被「有效期」截断）
    private val EXPIRY_KEYWORDS = listOf(
        "有效期至", "失效日期", "使用期限", "有效期", "失效期", "EXP DATE", "EXPIRY", "EXP"
    )

    // yyyy-MM-dd / yyyy.MM.dd / yyyy/MM/dd / yyyy年MM月dd日
    private val DATE_FULL = Regex("""(\d{4})\s*[-/.年]\s*(\d{1,2})\s*[-/.月]\s*(\d{1,2})\s*日?""")

    private val DOSAGE = Regex(
        """(\d+(?:\.\d+)?)\s*(mg|mcg|ml|g|μg|µg|ug|片|粒|袋|支|丸|胶囊)""",
        RegexOption.IGNORE_CASE
    )

    private val NAME_KEYWORD = Regex(
        """(有效期|失效|生产|批准文号|国药准字|规格|用法|用量|贮藏|储存|批号|商品名|通用名|说明书|药品名称|【|】)"""
    )

    fun parse(rawText: String): ParsedMedicineLabel {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return ParsedMedicineLabel()

        return ParsedMedicineLabel(
            name = extractName(lines),
            expiryDate = extractExpiryDate(rawText),
            dosage = extractDosage(rawText)
        )
    }

    private fun extractExpiryDate(text: String): String? {
        for (keyword in EXPIRY_KEYWORDS) {
            val idx = text.indexOf(keyword, ignoreCase = true)
            if (idx >= 0) {
                val tail = text.substring(idx + keyword.length)
                val match = DATE_FULL.find(tail)
                if (match != null) {
                    return normalizeDate(match.groupValues[1], match.groupValues[2], match.groupValues[3])
                }
            }
        }
        // 无关键词时，取全文第一个日期（假定为有效期）
        val any = DATE_FULL.find(text)
        return any?.let {
            normalizeDate(it.groupValues[1], it.groupValues[2], it.groupValues[3])
        }
    }

    private fun extractDosage(text: String): String? =
        DOSAGE.find(text)?.value?.trim()?.lowercase()

    private fun extractName(lines: List<String>): String? =
        lines.firstOrNull { line ->
            !NAME_KEYWORD.containsMatchIn(line) &&
                !DATE_FULL.containsMatchIn(line) &&
                !DOSAGE.containsMatchIn(line) &&
                line.length in 2..24
        }

    private fun normalizeDate(year: String, month: String, day: String): String? =
        runCatching {
            LocalDate.of(year.toInt(), month.toInt(), day.toInt()).format(ISO_DATE)
        }.getOrNull()
}
