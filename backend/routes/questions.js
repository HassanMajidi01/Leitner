const express = require('express');
const router = express.Router();
const db = require('../db');

// GET /api/questions?grade=...
router.get('/', async (req, res) => {
  try {
    const { grade } = req.query;
    let query = 'SELECT * FROM questions ORDER BY box_number ASC, created_at DESC';
    let params = [];

    if (grade) {
      query = 'SELECT * FROM questions WHERE grade = $1 ORDER BY box_number ASC, created_at DESC';
      params = [grade];
    }

    const result = await db.query(query, params);

    const questions = result.rows.map(q => ({
      id: q.id,
      questionText: q.question_text,
      answerText: q.answer_text,
      grade: q.grade,
      subject: q.subject,
      boxNumber: q.box_number,
      createdById: q.created_by_id
    }));

    res.json({ success: true, questions });
  } catch (error) {
    console.error('Get Questions Error:', error);
    res.status(500).json({ success: false, message: 'خطا در دریافت سوالات.' });
  }
});

// POST /api/questions (Teacher adds question)
router.post('/', async (req, res) => {
  try {
    const { questionText, answerText, grade, subject } = req.body;

    if (!questionText || !answerText || !grade || !subject) {
      return res.status(400).json({ success: false, message: 'تمام مشخصات سوال را وارد کنید.' });
    }

    const qId = 'q_' + Date.now() + '_' + Math.floor(Math.random() * 1000);

    await db.query(
      `INSERT INTO questions (id, question_text, answer_text, grade, subject, box_number)
       VALUES ($1, $2, $3, $4, $5, 1)`,
      [qId, questionText, answerText, grade, subject]
    );

    res.status(201).json({ success: true, message: 'سوال جدید با موفقیت اضافه شد.', questionId: qId });
  } catch (error) {
    console.error('Add Question Error:', error);
    res.status(500).json({ success: false, message: 'خطا در افزودن سوال.' });
  }
});

// DELETE /api/questions/:id
router.delete('/:id', async (req, res) => {
  try {
    const { id } = req.params;
    await db.query('DELETE FROM questions WHERE id = $1', [id]);
    res.json({ success: true, message: 'سوال حذف شد.' });
  } catch (error) {
    console.error('Delete Question Error:', error);
    res.status(500).json({ success: false, message: 'خطا در حذف سوال.' });
  }
});

module.exports = router;
