# 🌟 Nova Chat - noyachats

Real-time chat app built with **Kotlin (Android)** + **Node.js Backend** + **MongoDB** + **Socket.IO** + **JWT Auth**

---

## 📁 Project Structure

```
noyachats/
├── app/                    ← Android App (Kotlin)
│   └── src/main/
│       ├── java/com/example/noyachats/
│       └── res/
├── backend/                ← Node.js Backend
│   ├── server.js
│   ├── models/
│   ├── routes/
│   └── middleware/
├── build.gradle
└── settings.gradle
```

---

## 🚀 Backend Setup

### Prerequisites
- Node.js v18+
- MongoDB (local or Atlas)

### Steps

```bash
# 1. Go to backend folder
cd backend

# 2. Install dependencies
npm install

# 3. Edit .env file (already created)
# Default: mongodb://localhost:27017/noyachats

# 4. Start server
npm start

# OR for development (auto-restart)
npm run dev
```

Server runs on: `http://localhost:3000`

---

## 📱 Android App Setup

### Prerequisites
- Android Studio (latest)
- Android SDK 24+

### Steps

1. Open project in Android Studio:
   `File → Open → select noyachats folder`

2. Wait for Gradle sync

3. Make sure backend is running

4. Run on emulator (uses `http://10.0.2.2:3000` automatically)

---

## 🔧 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login |
| GET | `/api/users/me` | Get my profile |
| GET | `/api/users/search?q=name` | Search users |
| GET | `/api/rooms` | Get my rooms |
| POST | `/api/rooms/direct` | Create direct chat |
| GET | `/api/messages/:roomId` | Get messages |

---

## 🌐 MongoDB Atlas (Optional)

If you don't have local MongoDB, use free MongoDB Atlas:
1. Go to https://cloud.mongodb.com
2. Create free cluster
3. Get connection string
4. Replace in `backend/.env`:
   ```
   MONGO_URI=mongodb+srv://username:password@cluster.mongodb.net/noyachats
   ```

---

## ✨ Features
- JWT Authentication (7 day token)
- Real-time messaging (Socket.IO)
- Online/offline status
- Typing indicators
- Dark theme UI (Nova Chat design)
- Message history
- User search
- Direct & Group chats
