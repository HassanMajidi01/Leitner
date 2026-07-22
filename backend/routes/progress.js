const express = require('express');
const router = express.Router();
const db = require('../db');

// POST /api/progress/sync
router.post('/sync', async (req, res) => {
  try {
    const { studentId, grade, logs } = req.body;

    if (!studentId) {
      return res.status(400).json({ success: false, message: 'شناسه دانش‌آموز الزامی است.' });
    }

    const syncedLogIds = [];

    if (Array.isArray(logs) && logs.length > 0) {
      for (const log of logs) {
        try {
          await db.query(
            `INSERT INTO activity_logs (id, student_id, question_id, is_correct, timestamp, box_from, box_to)
             VALUES ($1, $2, $3, $4, $5, $6, $7)
             ON CONFLICT (id) DO NOTHING`,
            [log.id, studentId, log.questionId, log.isCorrect, log.timestamp, log.boxFrom, log.boxTo]
          );

          // Update student score
          const addedScore = log.isCorrect ? 10 * log.boxTo : 2;
          await db.query(
            `UPDATE users SET score = score + $1 WHERE id = $2`,
            [addedScore, studentId]
          );

          syncedLogIds.push(log.id);
        } catch (err) {
          console.error('Log sync item error:', err);
        }
      }
    }

    res.json({
      success: true,
      message: 'همگام‌سازی با موفقیت انجام شد.',
      syncedLogIds
    });
  } catch (error) {
    console.error('Progress Sync Error:', error);
    res.status(500).json({ success: false, message: 'خطا در همگام‌سازی داده‌ها.' });
  }
});

module.exports = router;
