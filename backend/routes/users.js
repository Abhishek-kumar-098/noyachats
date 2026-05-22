const express = require('express');
const router  = express.Router();
const auth    = require('../middleware/auth');
const User    = require('../models/User');

// ── GET /api/users/me ────────────────────────────────────
router.get('/me', auth, async (req, res) => {
    try {
        const user = await User.findById(req.user.userId);
        if (!user) return res.status(404).json({ message: 'User not found' });
        res.json(user);
    } catch (err) {
        res.status(500).json({ message: 'Server error' });
    }
});

// ── GET /api/users/search?q=username ────────────────────
router.get('/search', auth, async (req, res) => {
    try {
        const { q } = req.query;
        if (!q || q.trim().length < 1) {
            return res.json([]);
        }
        const users = await User.find({
            username: { $regex: q.trim(), $options: 'i' },
            _id: { $ne: req.user.userId }
        }).select('-password').limit(20);
        res.json(users);
    } catch (err) {
        res.status(500).json({ message: 'Server error' });
    }
});

// ── PUT /api/users/me ────────────────────────────────────
router.put('/me', auth, async (req, res) => {
    try {
        const { username, status, avatar } = req.body;
        const user = await User.findByIdAndUpdate(
            req.user.userId,
            { username, status, avatar },
            { new: true, runValidators: true }
        );
        res.json(user);
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
});

module.exports = router;
