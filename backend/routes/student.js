const express = require('express');
const router = express.Router();
const db = require('../db');

// PUT /api/student/grade
router.put('/grade', async (req, res) => {
  try {
    const { studentId } = req.query;
    const { grade } = req.body;

    if (!studentId || !grade) {
      return res.status(400).json({ success: false, message: 'شناسه دانش‌آموز و پایه تحصیلی جدید الزامی است.' });
    }

    await db.query('UPDATE users SET grade = $1 WHERE id = $2', [grade, studentId]);

    res.json({ success: true, message: 'پایه تحصیلی با موفقیت به روزرسانی شد.' });
  } catch (error) {
    console.error('Update Grade Error:', error);
    res.status(500).json({ success: false, message: 'خطا در به روزرسانی پایه تحصیلی.' });
  }
});

// GET /api/student/feedbacks?studentId=...
router.get('/feedbacks', async (req, res) => {
  try {
    const { studentId } = req.query;

    if (!studentId) {
      return res.status(400).json({ success: false, message: 'شناسه دانش‌آموز الزامی است.' });
    }

    const result = await db.query(
      `SELECT * FROM teacher_feedbacks WHERE student_id = $1 ORDER BY created_at DESC`,
      [studentId]
    );

    const feedbacks = result.rows.map(f => ({
      id: f.id,
      studentId: f.student_id,
      teacherName: f.teacher_name,
      subject: f.subject,
      message: f.message,
      gradeAssigned: f.grade_assigned,
      createdAt: parseInt(f.created_at, 10)
    }));

    res.json({ success: true, feedbacks });
  } catch (error) {
    console.error('Get Feedbacks Error:', error);
    res.status(500).json({ success: false, message: 'خطا در دریافت بازخوردها.' });
  }
});

module.exports = router;
