const express = require('express');
const router  = express.Router();
const auth    = require('../middleware/auth');
const Room    = require('../models/Room');

// ── GET /api/rooms  (my rooms) ───────────────────────────
router.get('/', auth, async (req, res) => {
    try {
        const rooms = await Room.find({ members: req.user.userId })
            .populate('members', 'username avatar isOnline lastSeen')
            .populate({
                path: 'lastMessage',
                populate: { path: 'senderId', select: 'username' }
            })
            .sort({ updatedAt: -1 });
        res.json(rooms);
    } catch (err) {
        res.status(500).json({ message: 'Server error' });
    }
});

// ── POST /api/rooms/direct ───────────────────────────────
router.post('/direct', auth, async (req, res) => {
    try {
        const { userId } = req.body;
        if (!userId) return res.status(400).json({ message: 'userId required' });

        // Sort members so order doesn't matter
        const members = [req.user.userId, userId].sort();

        // Find existing direct room or create new one
        let room = await Room.findOne({
            type: 'direct',
            members: { $all: members, $size: 2 }
        }).populate('members', 'username avatar isOnline lastSeen');

        if (!room) {
            room = new Room({ type: 'direct', members, createdBy: req.user.userId });
            await room.save();
            await room.populate('members', 'username avatar isOnline lastSeen');
        }

        res.json(room);
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
});

// ── POST /api/rooms/group ────────────────────────────────
router.post('/group', auth, async (req, res) => {
    try {
        const { name, memberIds } = req.body;
        if (!name || !memberIds || memberIds.length === 0) {
            return res.status(400).json({ message: 'name and memberIds required' });
        }

        const members = [req.user.userId, ...memberIds];
        const room    = new Room({
            name,
            type: 'group',
            members,
            createdBy: req.user.userId
        });
        await room.save();
        await room.populate('members', 'username avatar isOnline');
        res.status(201).json(room);
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
});

// ── GET /api/rooms/:id ───────────────────────────────────
router.get('/:id', auth, async (req, res) => {
    try {
        const room = await Room.findById(req.params.id)
            .populate('members', 'username avatar isOnline lastSeen');
        if (!room) return res.status(404).json({ message: 'Room not found' });
        res.json(room);
    } catch (err) {
        res.status(500).json({ message: 'Server error' });
    }
});

module.exports = router;
