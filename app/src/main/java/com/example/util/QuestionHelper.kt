package com.example.util

import com.example.data.local.QuestionEntity

data class MultipleChoiceQuestion(
    val question: QuestionEntity,
    val options: List<String>,
    val correctOptionIndex: Int,
    val correctAnswerText: String
)

object QuestionHelper {
    fun generateMultipleChoice(question: QuestionEntity): MultipleChoiceQuestion {
        val answerRaw = question.answerText
            .replace("پاسخ: ", "")
            .replace("فرمول: ", "")
            .replace("واکنش: ", "")
            .trim()

        val qText = question.questionText

        val optionsList: List<String>
        val correctIndex: Int

        when {
            qText.contains("۲ + ۳") -> {
                optionsList = listOf("۴", "۵", "۶", "۷")
                correctIndex = 1
            }
            qText.contains("با «آ» شروع می‌شود") -> {
                optionsList = listOf("بابا", "آب", "سیب", "دادا")
                correctIndex = 1
            }
            qText.contains("۱۵ - ۷") -> {
                optionsList = listOf("۶", "۷", "۸", "۹")
                correctIndex = 2
            }
            qText.contains("۶ × ۷") -> {
                optionsList = listOf("۳۶", "۴۲", "۴۸", "۵۴")
                correctIndex = 1
            }
            qText.contains("محیط مربعی به ضلع ۵") -> {
                optionsList = listOf("۱۰ سانتی‌متر", "۱۵ سانتی‌متر", "۲۰ سانتی‌متر", "۲۵ سانتی‌متر")
                correctIndex = 2
            }
            qText.contains("۳/۴ معادل چند درصد") -> {
                optionsList = listOf("۲۵٪", "۵۰٪", "۷۵٪", "۸۰٪")
                correctIndex = 2
            }
            qText.contains("مساحت دایره به شعاع ۱۰") -> {
                optionsList = listOf("۳.۱۴", "۶۲.۸", "۳۱۴", "۶۲۸")
                correctIndex = 2
            }
            qText.contains("(۲³)⁴") -> {
                optionsList = listOf("۲¹² = ۴۰۹۶", "۲⁷ = ۱۲۸", "۲¹⁰ = ۱۰۲۴", "۳⁸ = ۶۵۶۱")
                correctIndex = 0
            }
            qText.contains("فیثاغورس") -> {
                optionsList = listOf("a + b = c", "a² + b² = c²", "a² - b² = c²", "a × b = c²")
                correctIndex = 1
            }
            qText.contains("(a + b)²") -> {
                optionsList = listOf("a² + b²", "a² + 2ab + b²", "a² - 2ab + b²", "a³ + b³")
                correctIndex = 1
            }
            qText.contains("قانون دوم نیوتون") -> {
                optionsList = listOf("F = m × a", "F = m / a", "E = m × c²", "P = F × v")
                correctIndex = 0
            }
            qText.contains("شیب خط گذرنده از دو نقطه") -> {
                optionsList = listOf(
                    "m = (x₂ - x₁) / (y₂ - y₁)",
                    "m = (y₂ - y₁) / (x₂ - x₁)",
                    "m = y₂ + y₁",
                    "m = x₂ × y₂"
                )
                correctIndex = 1
            }
            qText.contains("قانون کولن") -> {
                optionsList = listOf(
                    "F = k × (|q₁ × q₂|) / r²",
                    "F = k × q / r",
                    "F = m × g",
                    "E = k × q / r"
                )
                correctIndex = 0
            }
            qText.contains("استعاره") -> {
                optionsList = listOf(
                    "تشبیهی که یکی از طرفین آن حذف شده است",
                    "نسبت دادن صفات انسانی به اشیاء",
                    "تکرار کلمات هم‌صدا در شعر",
                    "اغراق در توصیف یک پدیده"
                )
                correctIndex = 0
            }
            qText.contains("f(x) = xⁿ") -> {
                optionsList = listOf("f'(x) = xⁿ⁺¹", "f'(x) = n × xⁿ⁻¹", "f'(x) = n × xⁿ", "f'(x) = x / n")
                correctIndex = 1
            }
            qText.contains("جرم و انرژی اینشتین") -> {
                optionsList = listOf("E = m × c²", "E = m × v", "E = ½ m v²", "F = m × a")
                correctIndex = 0
            }
            qText.contains("فتوسنتز") -> {
                optionsList = listOf(
                    "6CO₂ + 6H₂O + نور → C₆H₁₂O₆ + 6O₂",
                    "C₆H₁₂O₆ + 6O₂ → 6CO₂ + 6H₂O",
                    "CO₂ + O₂ → H₂O",
                    "N₂ + 3H₂ → 2NH₃"
                )
                correctIndex = 0
            }
            else -> {
                val correct = answerRaw
                val distractors = generateGenericDistractors(correct)
                val allList = (listOf(correct) + distractors).distinct().shuffled(java.util.Random(question.id.hashCode().toLong()))
                val cIdx = allList.indexOf(correct).coerceAtLeast(0)
                optionsList = allList
                correctIndex = cIdx
            }
        }

        return MultipleChoiceQuestion(
            question = question,
            options = optionsList,
            correctOptionIndex = correctIndex,
            correctAnswerText = optionsList[correctIndex]
        )
    }

    private fun generateGenericDistractors(correct: String): List<String> {
        val list = mutableListOf<String>()
        val num = correct.filter { it.isDigit() }.toIntOrNull()
        if (num != null) {
            list.add("${num + 1}")
            list.add("${(num - 2).coerceAtLeast(0)}")
            list.add("${num * 2}")
        } else {
            list.add("گزینه ۱ (نادرست)")
            list.add("گزینه ۲ (نادرست)")
            list.add("هیچ‌کدام از موارد فوق")
        }
        return list
    }
}
