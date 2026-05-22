const express = require('express');
const router  = express.Router();
const auth    = require('../middleware/auth');
const Message = require('../models/Message');

// ── GET /api/messages/:roomId ────────────────────────────
router.get('/:roomId', auth, async (req, res) => {
    try {
        const { page = 1, limit = 50 } = req.query;

        const messages = await Message.find({ roomId: req.params.roomId })
            .populate('senderId', 'username avatar')
            .sort({ timestamp: -1 })
            .limit(Number(limit))
            .skip((Number(page) - 1) * Number(limit));

        // Return in ascending order (oldest first)
        res.json(messages.reverse());
    } catch (err) {
        res.status(500).json({ message: 'Server error' });
    }
});

// ── DELETE /api/messages/:id ─────────────────────────────
router.delete('/:id', auth, async (req, res) => {
    try {
        const msg = await Message.findById(req.params.id);
        if (!msg) return res.status(404).json({ message: 'Message not found' });

        if (msg.senderId.toString() !== req.user.userId) {
            return res.status(403).json({ message: 'Not authorized to delete this message' });
        }

        await msg.deleteOne();
        res.json({ message: 'Message deleted' });
    } catch (err) {
        res.status(500).json({ message: 'Server error' });
    }
});

module.exports = router;
