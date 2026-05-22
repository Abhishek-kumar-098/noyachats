const express = require('express');
const router  = express.Router();
const jwt     = require('jsonwebtoken');
const User    = require('../models/User');

// Generate JWT token
const generateToken = (userId) => jwt.sign(
    { userId },
    process.env.JWT_SECRET,
    { expiresIn: '7d' }
);

// ── POST /api/auth/register ──────────────────────────────
router.post('/register', async (req, res) => {
    try {
        const { username, email, password } = req.body;

        if (!username || !email || !password) {
            return res.status(400).json({ message: 'All fields are required' });
        }

        // Check if user already exists
        const existing = await User.findOne({
            $or: [{ email: email.toLowerCase() }, { username }]
        });
        if (existing) {
            return res.status(409).json({ message: 'Username or email already taken' });
        }

        const user  = new User({ username, email, password });
        await user.save();

        const token = generateToken(user._id);
        console.log(`✅ New user registered: ${username}`);
        res.status(201).json({ token, user });

    } catch (err) {
        console.error('Register error:', err.message);
        res.status(500).json({ message: 'Server error', error: err.message });
    }
});

// ── POST /api/auth/login ─────────────────────────────────
router.post('/login', async (req, res) => {
    try {
        const { email, password } = req.body;

        if (!email || !password) {
            return res.status(400).json({ message: 'Email and password are required' });
        }

        const user = await User.findOne({ email: email.toLowerCase() });
        if (!user) {
            return res.status(401).json({ message: 'Invalid email or password' });
        }

        const isMatch = await user.comparePassword(password);
        if (!isMatch) {
            return res.status(401).json({ message: 'Invalid email or password' });
        }

        const token = generateToken(user._id);
        console.log(`✅ User logged in: ${user.username}`);
        res.json({ token, user });

    } catch (err) {
        console.error('Login error:', err.message);
        res.status(500).json({ message: 'Server error', error: err.message });
    }
});

// ── POST /api/auth/refresh ───────────────────────────────
router.post('/refresh', async (req, res) => {
    try {
        const { token } = req.body;
        const decoded   = jwt.verify(token, process.env.JWT_SECRET);
        const newToken  = generateToken(decoded.userId);
        res.json({ token: newToken });
    } catch (err) {
        res.status(401).json({ message: 'Invalid token' });
    }
});

module.exports = router;
