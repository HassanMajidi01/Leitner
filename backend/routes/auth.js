const express = require('express');
const router = express.Router();
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const db = require('../db');

const JWT_SECRET = process.env.JWT_SECRET || 'leitner_app_super_secret_jwt_key_2026';

// POST /api/auth/register
router.post('/register', async (req, res) => {
  try {
    const { fullName, username, password, role, grade, teachingSubject } = req.body;

    if (!fullName || !username || !password || !role) {
      return res.status(400).json({ success: false, message: 'تمام فیلدهای اجباری را وارد کنید.' });
    }

    const userCheck = await db.query('SELECT id FROM users WHERE username = $1', [username]);
    if (userCheck.rows.length > 0) {
      return res.status(400).json({ success: false, message: 'این نام کاربری قبلا ثبت شده است.' });
    }

    const salt = await bcrypt.genSalt(10);
    const passwordHash = await bcrypt.hash(password, salt);

    const generatedId = role === 'STUDENT'
      ? 'STU-' + Math.floor(10000 + Math.random() * 90000)
      : 'TCH-' + Math.floor(100 + Math.random() * 900);

    const insertQuery = `
      INSERT INTO users (id, username, password_hash, full_name, role, grade, teaching_subject, score)
      VALUES ($1, $2, $3, $4, $5, $6, $7, 0)
      RETURNING id, username, full_name, role, grade, teaching_subject, score
    `;

    const result = await db.query(insertQuery, [
      generatedId,
      username,
      passwordHash,
      fullName,
      role,
      grade || 'پایه اول',
      teachingSubject || ''
    ]);

    const user = result.rows[0];
    const token = jwt.sign({ id: user.id, role: user.role, username: user.username }, JWT_SECRET, { expiresIn: '30d' });

    res.status(201).json({
      success: true,
      message: 'ثبت‌نام با موفقیت انجام شد.',
      token,
      user: {
        id: user.id,
        username: user.username,
        fullName: user.full_name,
        role: user.role,
        grade: user.grade,
        teachingSubject: user.teaching_subject,
        score: user.score
      }
    });
  } catch (error) {
    console.error('Register Error:', error);
    res.status(500).json({ success: false, message: 'خطای سرور هنگام ثبت‌نام.' });
  }
});

// POST /api/auth/login
router.post('/login', async (req, res) => {
  try {
    const { username, password } = req.body;

    if (!username || !password) {
      return res.status(400).json({ success: false, message: 'نام کاربری و رمز عبور را وارد کنید.' });
    }

    const result = await db.query('SELECT * FROM users WHERE username = $1', [username]);
    if (result.rows.length === 0) {
      return res.status(400).json({ success: false, message: 'نام کاربری یا رمز عبور اشتباه است.' });
    }

    const user = result.rows[0];
    const isMatch = await bcrypt.compare(password, user.password_hash);
    if (!isMatch) {
      return res.status(400).json({ success: false, message: 'نام کاربری یا رمز عبور اشتباه است.' });
    }

    const token = jwt.sign({ id: user.id, role: user.role, username: user.username }, JWT_SECRET, { expiresIn: '30d' });

    res.json({
      success: true,
      message: 'ورود موفقیت‌آمیز بود.',
      token,
      user: {
        id: user.id,
        username: user.username,
        fullName: user.full_name,
        role: user.role,
        grade: user.grade,
        teachingSubject: user.teaching_subject,
        score: user.score
      }
    });
  } catch (error) {
    console.error('Login Error:', error);
    res.status(500).json({ success: false, message: 'خطای سرور هنگام ورود.' });
  }
});

module.exports = router;
