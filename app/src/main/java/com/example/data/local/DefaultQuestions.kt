package com.example.data.local

object DefaultQuestions {
    fun getInitialQuestions(): List<QuestionEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            // پایه اول
            QuestionEntity(
                id = "q_g1_1",
                questionText = "حاصل ۲ + ۳ چند می‌شود؟",
                answerText = "پاسخ: ۵",
                grade = "پایه اول",
                subject = "ریاضی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),
            QuestionEntity(
                id = "q_g1_2",
                questionText = "کدام کلمه با «آ» شروع می‌شود؟ (آب یا بابا)",
                answerText = "پاسخ: آب",
                grade = "پایه اول",
                subject = "فارسی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),

            // پایه دوم
            QuestionEntity(
                id = "q_g2_1",
                questionText = "حاصل ۱۵ - ۷ چند می‌شود؟",
                answerText = "پاسخ: ۸",
                grade = "پایه دوم",
                subject = "ریاضی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),

            // پایه سوم
            QuestionEntity(
                id = "q_g3_1",
                questionText = "حاصل ضرب ۶ × ۷ چند می‌شود؟",
                answerText = "پاسخ: ۴۲",
                grade = "پایه سوم",
                subject = "ریاضی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),

            // پایه چهارم
            QuestionEntity(
                id = "q_g4_1",
                questionText = "محیط مربعی به ضلع ۵ سانتی‌متر چقدر است؟",
                answerText = "فرمول: ۴ × ضلع = ۴ × ۵ = ۲۰ سانتی‌متر",
                grade = "پایه چهارم",
                subject = "ریاضی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),

            // پایه پنجم
            QuestionEntity(
                id = "q_g5_1",
                questionText = "کسر ۳/۴ معادل چند درصد است؟",
                answerText = "پاسخ: ۷۵٪ (۷۵ درصد)",
                grade = "پایه پنجم",
                subject = "ریاضی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),

            // پایه ششم
            QuestionEntity(
                id = "q_g6_1",
                questionText = "مساحت دایره به شعاع ۱۰ چگونه محاسبه می‌شود؟ (π ≈ ۳.۱۴)",
                answerText = "فرمول: π × r² = ۳.۱۴ × ۱۰ × ۱۰ = ۳۱۴",
                grade = "پایه ششم",
                subject = "ریاضی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),

            // پایه هفتم
            QuestionEntity(
                id = "q_g7_1",
                questionText = "جمله «توان توانی» در ریاضی: (۲³)⁴ برابر با چند است؟",
                answerText = "پاسخ: ۲¹² = ۴۰۹۶ (ضرب توان‌ها ۳ × ۴ = ۱۲)",
                grade = "پایه هفتم",
                subject = "ریاضی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),

            // پایه هشتم
            QuestionEntity(
                id = "q_g8_1",
                questionText = "قضیه فیثاغورس در مثلث قائم‌الزاویه چیست؟",
                answerText = "فرمول: a² + b² = c² (مجموع مربع دو ضلع برابر با مربع وتر است)",
                grade = "پایه هشتم",
                subject = "ریاضی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),

            // پایه نهم
            QuestionEntity(
                id = "q_g9_1",
                questionText = "اتحاد مربع دو جمله‌ای: (a + b)² چگونه باز می‌شود؟",
                answerText = "فرمول: a² + 2ab + b²",
                grade = "پایه نهم",
                subject = "ریاضی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),

            // پایه دهم
            QuestionEntity(
                id = "q_g10_1",
                questionText = "فرمول قانون دوم نیوتون در فیزیک چیست؟",
                answerText = "فرمول: F = m × a (نیرو برابر با جرم ضرب در شتاب)",
                grade = "پایه دهم",
                subject = "فیزیک",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),
            QuestionEntity(
                id = "q_g10_2",
                questionText = "فرمول شیب خط گذرنده از دو نقطه (x₁, y₁) و (x₂, y₂) چیست؟",
                answerText = "فرمول: m = (y₂ - y₁) / (x₂ - x₁)",
                grade = "پایه دهم",
                subject = "ریاضی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),

            // پایه یازدهم
            QuestionEntity(
                id = "q_g11_1",
                questionText = "معادله هموگین قانون کولن در الکترواستاتیک چیست؟",
                answerText = "فرمول: F = k × (|q₁ × q₂|) / r²",
                grade = "پایه یازدهم",
                subject = "فیزیک",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),
            QuestionEntity(
                id = "q_g11_2",
                questionText = "آرایه «استعاره» در ادبیات فارسی چیست؟",
                answerText = "پاسخ: تشبیهی است که یکی از طرفین تشبیه (مشبه یا مشبه‌به) حذف شده باشد.",
                grade = "پایه یازدهم",
                subject = "ادبیات فارسی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),

            // پایه دوازدهم
            QuestionEntity(
                id = "q_g12_1",
                questionText = "مشتق تابع f(x) = xⁿ در حسابان چیست؟",
                answerText = "فرمول: f'(x) = n × xⁿ⁻¹",
                grade = "پایه دوازدهم",
                subject = "ریاضی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),
            QuestionEntity(
                id = "q_g12_2",
                questionText = "رابطه هم‌ارزی جرم و انرژی اینشتین چیست؟",
                answerText = "فرمول: E = m × c² (c سرعت نور در خلاء ≈ ۳ × ۱۰⁸ m/s)",
                grade = "پایه دوازدهم",
                subject = "فیزیک",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            ),
            QuestionEntity(
                id = "q_g12_3",
                questionText = "فرمول فتوسنتز در زیست‌شناسی چیست؟",
                answerText = "واکنش: 6CO₂ + 6H₂O + نور solar → C₆H₁₂O₆ + 6O₂",
                grade = "پایه دوازدهم",
                subject = "زیست‌شناسی",
                boxNumber = 1,
                lastReviewedAt = 0L,
                nextReviewAt = 0L
            )
        )
    }
}
