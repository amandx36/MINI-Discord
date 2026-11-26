# STEP 3 - Room-Scoped Messages Testing Guide

## ✅ Changes Summary

### Message Model
- Added `roomId` field
- Added compound index on `(roomId, timestamp)`
- Server controls `type` and `timestamp` - never trust client

### MessageService
- `saveJoin(roomId, userName)` - saves JOIN messages
- `saveChat(roomId, dto)` - saves CHAT messages with validation
- `history(roomId)` - returns messages in ascending timestamp order
- **Validation Rules:**
  - Username: required, trimmed, max 30 chars
  - Content: required, trimmed, max 500 chars
  - Blank values rejected

### REST API
- **NEW:** `GET /api/rooms/{roomId}/messages`
  - For PUBLIC rooms: no auth required
  - For PROTECTED rooms: requires `X-Room-Token` header
  - Returns 403 if access denied

### WebSocket (STOMP)
- **OLD (REMOVED):**
  - `/app/chat.join` → `/topic/public`
  - `/app/chat.send` → `/topic/public`
  - `/api/chat/messages` endpoint

- **NEW (ROOM-SCOPED):**
  - `/app/rooms/{roomId}/join` → `/topic/rooms/{roomId}`
  - `/app/rooms/{roomId}/send` → `/topic/rooms/{roomId}`

---

## 🧪 REST API Tests

### Prerequisites
Get room IDs first:
```bash
curl -X GET http://localhost:8080/api/rooms
```

Save one PUBLIC room ID and one PROTECTED room ID (with token from join).

---

### Test 1: Get Messages from PUBLIC Room
```bash
curl -X GET http://localhost:8080/api/rooms/{PUBLIC_ROOM_ID}/messages
```

**Expected Response (200 OK):**
```json
[
  {
    "id": "...",
    "roomId": "...",
    "studentName": "Alice",
    "content": "Alice joined the chat",
    "timestamp": "2024-11-26T10:30:00",
    "type": "JOIN"
  },
  {
    "id": "...",
    "roomId": "...",
    "studentName": "Alice",
    "content": "Hello everyone!",
    "timestamp": "2024-11-26T10:31:00",
    "type": "CHAT"
  }
]
```

---

### Test 2: Get Messages from PROTECTED Room (No Token)
```bash
curl -X GET http://localhost:8080/api/rooms/{PROTECTED_ROOM_ID}/messages
```

**Expected Response (403 FORBIDDEN):**
```json
{
  "message": "Access denied to this room"
}
```

---

### Test 3: Get Messages from PROTECTED Room (With Valid Token)
```bash
# First join the protected room to get a token
curl -X POST http://localhost:8080/api/rooms/{PROTECTED_ROOM_ID}/join \
  -H "Content-Type: application/json" \
  -d '{"userName": "Bob", "password": "vault123"}'

# Save the token from response, then:
curl -X GET http://localhost:8080/api/rooms/{PROTECTED_ROOM_ID}/messages \
  -H "X-Room-Token: {TOKEN_FROM_JOIN}"
```

**Expected Response (200 OK):**
```json
[
  {
    "id": "...",
    "roomId": "...",
    "studentName": "Bob",
    "content": "Bob joined the chat",
    "timestamp": "2024-11-26T10:35:00",
    "type": "JOIN"
  }
]
```

---

### Test 4: Get Messages from PROTECTED Room (Invalid Token)
```bash
curl -X GET http://localhost:8080/api/rooms/{PROTECTED_ROOM_ID}/messages \
  -H "X-Room-Token: invalid-token-12345"
```

**Expected Response (403 FORBIDDEN):**
```json
{
  "message": "Access denied to this room"
}
```

---

## 🔌 WebSocket (STOMP) Tests

### Method 1: Using Browser Console

1. **Connect to WebSocket:**
```javascript
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    console.log('Connected: ' + frame);
    
    // Subscribe to a specific room
    const roomId = 'YOUR_ROOM_ID_HERE';
    stompClient.subscribe('/topic/rooms/' + roomId, function(message) {
        console.log('Received:', JSON.parse(message.body));
    });
});
```

2. **Join a Room:**
```javascript
const roomId = 'YOUR_ROOM_ID_HERE';
stompClient.send('/app/rooms/' + roomId + '/join', {}, JSON.stringify({
    studentName: 'Alice'
}));
```

3. **Send a Message:**
```javascript
const roomId = 'YOUR_ROOM_ID_HERE';
stompClient.send('/app/rooms/' + roomId + '/send', {}, JSON.stringify({
    studentName: 'Alice',
    content: 'Hello from the browser!'
}));
```

---

### Method 2: Using Node.js Script

Create a file `test-websocket.js`:

```javascript
const SockJS = require('sockjs-client');
const Stomp = require('stompjs');

const roomId = 'YOUR_ROOM_ID_HERE'; // Replace with actual room ID

const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    console.log('✅ Connected to WebSocket');

    // Subscribe to room
    stompClient.subscribe('/topic/rooms/' + roomId, function(message) {
        const msg = JSON.parse(message.body);
        console.log(`📨 [${msg.type}] ${msg.studentName}: ${msg.content}`);
    });

    // Send join message
    setTimeout(() => {
        console.log('📤 Sending JOIN message...');
        stompClient.send('/app/rooms/' + roomId + '/join', {}, JSON.stringify({
            studentName: 'TestUser'
        }));
    }, 1000);

    // Send chat message
    setTimeout(() => {
        console.log('📤 Sending CHAT message...');
        stompClient.send('/app/rooms/' + roomId + '/send', {}, JSON.stringify({
            studentName: 'TestUser',
            content: 'Hello from Node.js!'
        }));
    }, 2000);

    // Disconnect after tests
    setTimeout(() => {
        stompClient.disconnect(() => {
            console.log('❌ Disconnected');
            process.exit(0);
        });
    }, 5000);
});
```

Install dependencies:
```bash
npm install sockjs-client stompjs
```

Run:
```bash
node test-websocket.js
```

---

## 🧪 Validation Tests

### Test 1: Blank Username
```javascript
// WebSocket
stompClient.send('/app/rooms/' + roomId + '/join', {}, JSON.stringify({
    studentName: '   '  // blank after trim
}));
```

**Expected:** Server logs error, message not saved or broadcast.

---

### Test 2: Username Too Long (>30 chars)
```javascript
stompClient.send('/app/rooms/' + roomId + '/join', {}, JSON.stringify({
    studentName: 'ThisUsernameIsWayTooLongAndExceedsTheThirtyCharacterLimit'
}));
```

**Expected:** Server logs error, message not saved or broadcast.

---

### Test 3: Blank Message Content
```javascript
stompClient.send('/app/rooms/' + roomId + '/send', {}, JSON.stringify({
    studentName: 'Alice',
    content: '   '  // blank after trim
}));
```

**Expected:** Server logs error, message not saved or broadcast.

---

### Test 4: Message Content Too Long (>500 chars)
```javascript
const longContent = 'a'.repeat(501);
stompClient.send('/app/rooms/' + roomId + '/send', {}, JSON.stringify({
    studentName: 'Alice',
    content: longContent
}));
```

**Expected:** Server logs error, message not saved or broadcast.

---

## 🔍 MongoDB Verification

### Check Messages with roomId
```bash
mongosh "YOUR_MONGODB_URI" --eval "use minidiscord; db.messages.find().pretty()"
```

**Expected Fields:**
```json
{
  "_id": "...",
  "roomId": "...",
  "studentName": "Alice",
  "content": "Hello!",
  "timestamp": ISODate("2024-11-26T10:30:00.000Z"),
  "type": "CHAT",
  "_class": "..."
}
```

### Check Compound Index
```bash
mongosh "YOUR_MONGODB_URI" --eval "use minidiscord; db.messages.getIndexes()"
```

**Expected:**
```json
[
  {
    "v": 2,
    "key": { "_id": 1 },
    "name": "_id_"
  },
  {
    "v": 2,
    "key": { "roomId": 1, "timestamp": 1 },
    "name": "roomId_timestamp_idx"
  }
]
```

---

## 📊 Expected Server Logs

### When User Joins:
```
User joined room 65f1a2b3c4d5e6f7g8h9i0j1: Alice
```

### When Message Sent:
```
Message sent in room 65f1a2b3c4d5e6f7g8h9i0j1: Alice - Hello everyone!
```

### When Validation Fails:
```
Invalid join message: Username cannot be blank
Invalid message: Message content cannot be longer than 500 characters
```

---

## 🎯 Key Behavioral Changes

1. **Old Flow (REMOVED):**
   - Single global chat `/topic/public`
   - Client could set `type` and `timestamp`
   - No room isolation

2. **New Flow:**
   - Each room has its own topic `/topic/rooms/{roomId}`
   - Server enforces `type` and `timestamp`
   - Messages isolated per room
   - Protected rooms require token for history access

3. **Security Improvements:**
   - Server-side validation of all inputs
   - Trimming prevents whitespace abuse
   - Length limits prevent spam
   - Token-based access control for protected rooms

---

## 🔧 Troubleshooting

### Issue: WebSocket connection fails
**Solution:** Ensure `/ws` endpoint is accessible and CORS is configured.

### Issue: Messages not broadcasting
**Solution:** Check subscription topic matches broadcast topic `/topic/rooms/{roomId}`.

### Issue: 403 on protected room messages
**Solution:** Ensure `X-Room-Token` header is included and valid.

### Issue: Validation errors not showing
**Solution:** Check server console logs for `InvalidMessageException`.

---

## ✨ Ready for Frontend Integration!

The backend is now fully room-scoped and ready for the frontend to:
1. List rooms
2. Join PUBLIC rooms (no password)
3. Join PROTECTED rooms (with password, receive token)
4. Subscribe to room-specific WebSocket topics
5. Send and receive messages per room
6. Fetch message history (with token for protected rooms)
