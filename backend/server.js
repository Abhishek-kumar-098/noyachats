const express   = require('express');
const mongoose  = require('mongoose');
const cors      = require('cors');
const http      = require('http');
const socketIo  = require('socket.io');
const jwt       = require('jsonwebtoken');
require('dotenv').config();

const app    = express();
const server = http.createServer(app);
const io     = socketIo(server, {
    cors: { origin: '*', methods: ['GET', 'POST'] }
});

// ── Middleware ──────────────────────────────────────────
app.use(cors());
app.use(express.json());

// ── REST Routes ─────────────────────────────────────────
app.use('/api/auth',     require('./routes/auth'));
app.use('/api/users',    require('./routes/users'));
app.use('/api/messages', require('./routes/messages'));
app.use('/api/rooms',    require('./routes/rooms'));

// Health check
app.get('/', (req, res) => res.json({ status: '✅ Nova Chat Server Running' }));

// ── Socket.IO JWT Middleware ─────────────────────────────
io.use((socket, next) => {
    const token = socket.handshake.auth.token;
    if (!token) return next(new Error('Authentication error: No token'));
    try {
        const decoded = jwt.verify(token, process.env.JWT_SECRET);
        socket.user = decoded;
        next();
    } catch (err) {
        next(new Error('Authentication error: Invalid token'));
    }
});

// ── Online Users Map ─────────────────────────────────────
const onlineUsers = new Map(); // userId -> socketId

// ── Socket.IO Events ────────────────────────────────────
io.on('connection', (socket) => {
    const userId = socket.user.userId;
    console.log(`🟢 User connected: ${userId}`);

    // Mark user online
    onlineUsers.set(userId, socket.id);
    io.emit('user_online', { userId, online: true });

    // Update DB
    const User = require('./models/User');
    User.findByIdAndUpdate(userId, { isOnline: true, lastSeen: new Date() }).exec();

    // ── Join a chat room ──────────────────────────────────
    socket.on('join_room', (roomId) => {
        socket.join(roomId);
        console.log(`📩 ${userId} joined room: ${roomId}`);
    });

    // ── Send Message ──────────────────────────────────────
    socket.on('send_message', async (data) => {
        try {
            const { roomId, content, type = 'text' } = data;
            if (!roomId || !content) return;

            const Message = require('./models/Message');
            const Room    = require('./models/Room');

            // Save message to DB
            const msg = new Message({
                roomId,
                content,
                type,
                senderId: userId,
                timestamp: new Date()
            });
            await msg.save();

            // Update room last message
            await Room.findByIdAndUpdate(roomId, {
                lastMessage: msg._id,
                updatedAt: new Date()
            });

            // Populate sender info
            const populated = await msg.populate('senderId', 'username avatar');

            // Emit to all room members
            io.to(roomId).emit('new_message', populated);
            console.log(`💬 Message in room ${roomId}: ${content}`);

        } catch (err) {
            console.error('send_message error:', err.message);
        }
    });

    // ── Typing Indicator ──────────────────────────────────
    socket.on('typing', (data) => {
        const { roomId, isTyping } = data;
        socket.to(roomId).emit('user_typing', { userId, isTyping });
    });

    // ── Disconnect ────────────────────────────────────────
    socket.on('disconnect', () => {
        console.log(`🔴 User disconnected: ${userId}`);
        onlineUsers.delete(userId);
        io.emit('user_online', { userId, online: false });
        User.findByIdAndUpdate(userId, { isOnline: false, lastSeen: new Date() }).exec();
    });
});

// ── Connect MongoDB & Start Server ───────────────────────
const PORT      = process.env.PORT || 3000;
const MONGO_URI = process.env.MONGO_URI || 'mongodb://localhost:27017/noyachats';

mongoose.connect(MONGO_URI)
    .then(() => {
        console.log('✅ MongoDB connected');
    })
    .catch(err => {
        console.error('❌ MongoDB connection failed:', err.message);
        console.log('⚠️ Continuing without DB for connectivity testing...');
    });

server.listen(PORT, '0.0.0.0', () => {
    console.log(`🚀 Nova Chat server running on http://localhost:${PORT}`);
    console.log(`📱 Physical Device use: http://192.168.3.194:${PORT}`);
});
