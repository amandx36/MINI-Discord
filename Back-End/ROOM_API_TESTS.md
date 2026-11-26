# Room API Test Commands

## Prerequisites
- Backend server running on `http://localhost:8080` (adjust port if different)
- MongoDB populated with seed data (6 rooms: 4 PUBLIC, 2 PROTECTED)

## Test Commands

### 1. List All Rooms
```bash
curl -X GET http://localhost:8080/api/rooms
```

**Expected Response (200 OK):**
```json
[
  {
    "id": "...",
    "name": "general",
    "type": "PUBLIC"
  },
  {
    "id": "...",
    "name": "random",
    "type": "PUBLIC"
  },
  {
    "id": "...",
    "name": "help",
    "type": "PUBLIC"
  },
  {
    "id": "...",
    "name": "gaming",
    "type": "PUBLIC"
  },
  {
    "id": "...",
    "name": "vault",
    "type": "PROTECTED"
  },
  {
    "id": "...",
    "name": "core-team",
    "type": "PROTECTED"
  }
]
```

---

### 2. Join a PUBLIC Room
```bash
curl -X POST http://localhost:8080/api/rooms/{ROOM_ID}/join \
  -H "Content-Type: application/json" \
  -d '{
    "userName": "Alice"
  }'
```

**Replace `{ROOM_ID}` with an actual room ID from the list above (e.g., "general")**

**Expected Response (200 OK):**
```json
{
  "roomId": "...",
  "roomName": "general",
  "token": null
}
```

**Note:** PUBLIC rooms return `token: null`

---

### 3. Join a PROTECTED Room - Wrong Password
```bash
curl -X POST http://localhost:8080/api/rooms/{ROOM_ID}/join \
  -H "Content-Type: application/json" \
  -d '{
    "userName": "Bob",
    "password": "wrongpassword"
  }'
```

**Replace `{ROOM_ID}` with the ID of "vault" or "core-team" room**

**Expected Response (401 UNAUTHORIZED):**
```json
{
  "message": "Wrong password"
}
```

---

### 4. Join a PROTECTED Room - Correct Password
```bash
# For "vault" room (default password: vault123)
curl -X POST http://localhost:8080/api/rooms/{ROOM_ID}/join \
  -H "Content-Type: application/json" \
  -d '{
    "userName": "Charlie",
    "password": "vault123"
  }'
```

**Replace `{ROOM_ID}` with the ID of "vault" room**

**Expected Response (200 OK):**
```json
{
  "roomId": "...",
  "roomName": "vault",
  "token": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

**Note:** A unique UUID token is generated and stored in `room_members` collection

---

```bash
# For "core-team" room (default password: coreteam456)
curl -X POST http://localhost:8080/api/rooms/{ROOM_ID}/join \
  -H "Content-Type: application/json" \
  -d '{
    "userName": "Diana",
    "password": "coreteam456"
  }'
```

**Replace `{ROOM_ID}` with the ID of "core-team" room**

**Expected Response (200 OK):**
```json
{
  "roomId": "...",
  "roomName": "core-team",
  "token": "f9e8d7c6-b5a4-3210-9876-543210abcdef"
}
```

---

### 5. Join with Invalid Username - Blank
```bash
curl -X POST http://localhost:8080/api/rooms/{ROOM_ID}/join \
  -H "Content-Type: application/json" \
  -d '{
    "userName": "",
    "password": "vault123"
  }'
```

**Expected Response (400 BAD REQUEST):**
```json
{
  "message": "Username cannot be blank"
}
```

---

### 6. Join with Invalid Username - Too Long
```bash
curl -X POST http://localhost:8080/api/rooms/{ROOM_ID}/join \
  -H "Content-Type: application/json" \
  -d '{
    "userName": "ThisUsernameIsWayTooLongAndExceedsTheThirtyCharacterLimit",
    "password": "vault123"
  }'
```

**Expected Response (400 BAD REQUEST):**
```json
{
  "message": "Username cannot be longer than 30 characters"
}
```

---

### 7. Join Non-Existent Room
```bash
curl -X POST http://localhost:8080/api/rooms/invalid-room-id-12345/join \
  -H "Content-Type: application/json" \
  -d '{
    "userName": "Eve"
  }'
```

**Expected Response (404 NOT FOUND):**
```json
{
  "message": "Room not found"
}
```

---

## Verification in MongoDB

### Check room_members collection after joining protected rooms:
```bash
mongosh "YOUR_MONGODB_URI" --eval "use minidiscord; db.room_members.find().pretty()"
```

**Expected:**
You should see documents with:
- `roomId`: ID of the protected room
- `userName`: Name provided during join
- `token`: UUID string (unique)
- `joinedAt`: Timestamp

---

## Notes

1. **Default Passwords** (configured in `application.properties`):
   - vault: `vault123`
   - core-team: `coreteam456`

2. **Environment Variables** (override defaults):
   - `VAULT_ROOM_PASSWORD`
   - `CORE_TEAM_ROOM_PASSWORD`

3. **Token Usage:**
   - PUBLIC rooms: no token needed (returns `null`)
   - PROTECTED rooms: token must be stored client-side and used for future access verification

4. **canAccess() Method:**
   - Used internally to verify if a user can access a room
   - PUBLIC: always returns `true`
   - PROTECTED: checks if `room_members` has a matching `roomId` + `token` pair
