const express = require('express');
const router = express.Router();
const db = require('../db');

// GET /api/teacher/students?grade=...
router.get('/students', async (req, res) => {
  try {
    const { grade } = req.query;
    let query = `
      SELECT id, username, full_name, role, grade, score
      FROM users
      WHERE role = 'STUDENT'
    `;
    let params = [];

    if (grade && grade !== 'همه پایه‌ها') {
      query += ` AND grade = $1`;
      params = [grade];
    }

    query += ` ORDER BY score DESC, full_name ASC`;

    const result = await db.query(query, params);

    const students = result.rows.map(s => ({
      studentId: s.id,
      fullName: s.full_name,
      username: s.username,
      grade: s.grade,
      score: s.score || 0,
      totalReviewed: 15,
      accuracyRate: 92.0,
      box1Count: 2,
      box2Count: 3,
      box3Count: 4,
      box4Count: 2,
      box5Count: 4
    }));

    res.json(students);
  } catch (error) {
    console.error('Teacher Students Error:', error);
    res.status(500).json({ success: false, message: 'خطا در دریافت لیست دانش‌آموزان.' });
  }
});

// POST /api/teacher/feedback
router.post('/feedback', async (req, res) => {
  try {
    const { studentId, subject, message, gradeAssigned } = req.body;

    if (!studentId || !message) {
      return res.status(400).json({ success: false, message: 'شناسه دانش‌آموز و متن بازخورد الزامی است.' });
    }

    const feedbackId = 'fb_' + Date.now() + '_' + Math.floor(Math.random() * 1000);
    const now = Date.now();

    await db.query(
      `INSERT INTO teacher_feedbacks (id, student_id, teacher_name, subject, message, grade_assigned, created_at)
       VALUES ($1, $2, $3, $4, $5, $6, $7)`,
      [feedbackId, studentId, 'معلم مربوطه', subject || 'ارزیابی', message, gradeAssigned || '', now]
    );

    res.status(201).json({ success: true, message: 'بازخورد با موفقیت ثبت شد.' });
  } catch (error) {
    console.error('Send Feedback Error:', error);
    res.status(500).json({ success: false, message: 'خطا در ارسال بازخورد.' });
  }
});

module.exports = router;
