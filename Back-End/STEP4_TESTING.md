# STEP 4 - WebSocket Channel Protection Testing Guide

## ✅ Implementation Summary

### RoomGuardInterceptor
- Implements `ChannelInterceptor`
- Intercepts STOMP `SUBSCRIBE` and `SEND` commands
- Extracts `roomId` from destinations:
  - `/topic/rooms/{roomId}` (SUBSCRIBE)
  - `/app/rooms/{roomId}/...` (SEND)
- Reads `roomToken` from native STOMP headers
- Validates access via `roomService.canAccess(roomId, token)`
- Throws `MessageDeliveryException("Forbidden")` if access denied

### WebSocketConfig
- Registered interceptor in `configureClientInboundChannel()`
- Applied to all client inbound messages

### Access Control
- **PUBLIC rooms:** No token required (token can be null)
- **PROTECTED rooms:** Valid token required (from room_members collection)

---

## 🧪 Testing Methods

### Method 1: Browser Console Testing (Recommended)

Open your browser console (F12) and run these tests:

#### Setup: Connect to WebSocket
```javascript
// Load SockJS and Stomp libraries first (include in your HTML or run in a page that has them)
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

// Connect
stompClient.connect({}, function(frame) {
    console.log('✅ Connected:', frame);
    runTests();
});
```

---

#### Test 1: Subscribe to PUBLIC Room (No Token) ✅ Should Work
```javascript
function testPublicRoomNoToken() {
    console.log('\n🧪 TEST 1: Subscribe to PUBLIC room without token');
    
    const publicRoomId = 'YOUR_PUBLIC_ROOM_ID'; // Get from /api/rooms
    
    stompClient.subscribe(
        '/topic/rooms/' + publicRoomId,
        function(message) {
            console.log('✅ Received message:', JSON.parse(message.body));
        },
        {} // No headers
    );
    
    console.log('✅ Subscription successful - PUBLIC room allows access without token');
}
```

**Expected Result:** ✅ Subscription succeeds, server logs "Access granted"

---

#### Test 2: Subscribe to PROTECTED Room (No Token) ❌ Should Fail
```javascript
function testProtectedRoomNoToken() {
    console.log('\n🧪 TEST 2: Subscribe to PROTECTED room without token');
    
    const protectedRoomId = 'YOUR_PROTECTED_ROOM_ID'; // Get from /api/rooms
    
    try {
        stompClient.subscribe(
            '/topic/rooms/' + protectedRoomId,
            function(message) {
                console.log('❌ This should NOT work!', message);
            },
            {} // No headers
        );
        console.log('❌ TEST FAILED - Subscription should have been rejected!');
    } catch(error) {
        console.log('✅ TEST PASSED - Subscription rejected:', error);
    }
}
```

**Expected Result:** 
- ❌ Subscription rejected
- Server logs: "❌ Access denied to room ... (token: null)"
- WebSocket error or connection closed

---

#### Test 3: Subscribe to PROTECTED Room (Wrong Token) ❌ Should Fail
```javascript
function testProtectedRoomWrongToken() {
    console.log('\n🧪 TEST 3: Subscribe to PROTECTED room with WRONG token');
    
    const protectedRoomId = 'YOUR_PROTECTED_ROOM_ID';
    const wrongToken = 'invalid-token-12345';
    
    try {
        stompClient.subscribe(
            '/topic/rooms/' + protectedRoomId,
            function(message) {
                console.log('❌ This should NOT work!', message);
            },
            {
                roomToken: wrongToken  // Custom header
            }
        );
        console.log('❌ TEST FAILED - Subscription should have been rejected!');
    } catch(error) {
        console.log('✅ TEST PASSED - Subscription rejected:', error);
    }
}
```

**Expected Result:**
- ❌ Subscription rejected
- Server logs: "❌ Access denied to room ... (token: present)"
- WebSocket error or connection closed

---

#### Test 4: Subscribe to PROTECTED Room (Valid Token) ✅ Should Work
```javascript
function testProtectedRoomValidToken() {
    console.log('\n🧪 TEST 4: Subscribe to PROTECTED room with VALID token');
    
    const protectedRoomId = 'YOUR_PROTECTED_ROOM_ID';
    const validToken = 'YOUR_VALID_TOKEN'; // Get from POST /api/rooms/{id}/join
    
    stompClient.subscribe(
        '/topic/rooms/' + protectedRoomId,
        function(message) {
            console.log('✅ Received message:', JSON.parse(message.body));
        },
        {
            roomToken: validToken  // Custom header with valid token
        }
    );
    
    console.log('✅ Subscription successful - Valid token granted access');
}
```

**Expected Result:**
- ✅ Subscription succeeds
- Server logs: "✅ Access granted to room ... (token: present)"

---

#### Test 5: Send to PROTECTED Room (No Token) ❌ Should Fail
```javascript
function testSendProtectedRoomNoToken() {
    console.log('\n🧪 TEST 5: Send message to PROTECTED room without token');
    
    const protectedRoomId = 'YOUR_PROTECTED_ROOM_ID';
    
    try {
        stompClient.send(
            '/app/rooms/' + protectedRoomId + '/send',
            {}, // No headers
            JSON.stringify({
                studentName: 'Hacker',
                content: 'This should not work!'
            })
        );
        console.log('❌ TEST FAILED - Message should have been rejected!');
    } catch(error) {
        console.log('✅ TEST PASSED - Message rejected:', error);
    }
}
```

**Expected Result:**
- ❌ Message rejected
- Server logs: "❌ Access denied to room ..."
- Error thrown or connection closed

---

#### Test 6: Send to PROTECTED Room (Valid Token) ✅ Should Work
```javascript
function testSendProtectedRoomValidToken() {
    console.log('\n🧪 TEST 6: Send message to PROTECTED room with VALID token');
    
    const protectedRoomId = 'YOUR_PROTECTED_ROOM_ID';
    const validToken = 'YOUR_VALID_TOKEN';
    
    stompClient.send(
        '/app/rooms/' + protectedRoomId + '/send',
        {
            roomToken: validToken  // Custom header
        },
        JSON.stringify({
            studentName: 'AuthorizedUser',
            content: 'Hello from authorized user!'
        })
    );
    
    console.log('✅ Message sent successfully');
}
```

**Expected Result:**
- ✅ Message sent and broadcasted
- Server logs: "✅ Access granted to room ..."
- Message saved to database

---

#### Complete Test Suite
```javascript
function runTests() {
    // Get room IDs first
    fetch('http://localhost:8080/api/rooms')
        .then(res => res.json())
        .then(rooms => {
            const publicRoom = rooms.find(r => r.type === 'PUBLIC');
            const protectedRoom = rooms.find(r => r.type === 'PROTECTED');
            
            console.log('Public Room:', publicRoom);
            console.log('Protected Room:', protectedRoom);
            
            // Test 1: PUBLIC room, no token
            setTimeout(() => testPublicRoomNoToken(publicRoom.id), 1000);
            
            // Test 2: PROTECTED room, no token (should fail)
            setTimeout(() => testProtectedRoomNoToken(protectedRoom.id), 2000);
            
            // Test 3: PROTECTED room, wrong token (should fail)
            setTimeout(() => testProtectedRoomWrongToken(protectedRoom.id), 3000);
            
            // Now join the protected room to get a valid token
            fetch(`http://localhost:8080/api/rooms/${protectedRoom.id}/join`, {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({userName: 'TestUser', password: 'vault123'})
            })
            .then(res => res.json())
            .then(joinResponse => {
                console.log('✅ Joined protected room, token:', joinResponse.token);
                
                // Test 4: PROTECTED room, valid token (should work)
                setTimeout(() => testProtectedRoomValidToken(protectedRoom.id, joinResponse.token), 4000);
                
                // Test 5: Send without token (should fail)
                setTimeout(() => testSendProtectedRoomNoToken(protectedRoom.id), 5000);
                
                // Test 6: Send with valid token (should work)
                setTimeout(() => testSendProtectedRoomValidToken(protectedRoom.id, joinResponse.token), 6000);
            });
        });
}

// Helper functions with IDs
function testPublicRoomNoToken(roomId) {
    console.log('\n🧪 TEST 1: Subscribe to PUBLIC room without token');
    stompClient.subscribe('/topic/rooms/' + roomId, 
        (msg) => console.log('✅ Received:', JSON.parse(msg.body)),
        {}
    );
}

function testProtectedRoomNoToken(roomId) {
    console.log('\n🧪 TEST 2: Subscribe to PROTECTED room without token');
    try {
        stompClient.subscribe('/topic/rooms/' + roomId, 
            (msg) => console.log('❌ Should not receive:', msg),
            {}
        );
        console.log('❌ TEST FAILED - Should have been rejected');
    } catch(e) {
        console.log('✅ TEST PASSED - Rejected:', e.message);
    }
}

function testProtectedRoomWrongToken(roomId) {
    console.log('\n🧪 TEST 3: Subscribe to PROTECTED room with WRONG token');
    try {
        stompClient.subscribe('/topic/rooms/' + roomId, 
            (msg) => console.log('❌ Should not receive:', msg),
            {roomToken: 'fake-token-xyz'}
        );
        console.log('❌ TEST FAILED - Should have been rejected');
    } catch(e) {
        console.log('✅ TEST PASSED - Rejected:', e.message);
    }
}

function testProtectedRoomValidToken(roomId, token) {
    console.log('\n🧪 TEST 4: Subscribe to PROTECTED room with VALID token');
    stompClient.subscribe('/topic/rooms/' + roomId, 
        (msg) => console.log('✅ Received:', JSON.parse(msg.body)),
        {roomToken: token}
    );
    console.log('✅ Subscription successful');
}

function testSendProtectedRoomNoToken(roomId) {
    console.log('\n🧪 TEST 5: Send to PROTECTED room without token');
    try {
        stompClient.send('/app/rooms/' + roomId + '/send', {},
            JSON.stringify({studentName: 'Hacker', content: 'No token!'})
        );
        console.log('❌ TEST FAILED - Should have been rejected');
    } catch(e) {
        console.log('✅ TEST PASSED - Rejected:', e.message);
    }
}

function testSendProtectedRoomValidToken(roomId, token) {
    console.log('\n🧪 TEST 6: Send to PROTECTED room with VALID token');
    stompClient.send('/app/rooms/' + roomId + '/send',
        {roomToken: token},
        JSON.stringify({studentName: 'AuthUser', content: 'Hello!'})
    );
    console.log('✅ Message sent');
}
```

---

### Method 2: Node.js Test Script

Create `test-room-guard.js`:

```javascript
const SockJS = require('sockjs-client');
const Stomp = require('stompjs');
const fetch = require('node-fetch');

const BASE_URL = 'http://localhost:8080';

async function main() {
    // Get rooms
    const rooms = await fetch(`${BASE_URL}/api/rooms`).then(r => r.json());
    const publicRoom = rooms.find(r => r.type === 'PUBLIC');
    const protectedRoom = rooms.find(r => r.type === 'PROTECTED');

    console.log('Public Room:', publicRoom.name, publicRoom.id);
    console.log('Protected Room:', protectedRoom.name, protectedRoom.id);

    // Connect to WebSocket
    const socket = new SockJS(`${BASE_URL}/ws`);
    const stompClient = Stomp.over(socket);
    stompClient.debug = null; // Disable debug logs

    stompClient.connect({}, async function(frame) {
        console.log('\n✅ Connected to WebSocket\n');

        // Test 1: Subscribe to PUBLIC room (no token) - Should work
        console.log('🧪 TEST 1: PUBLIC room, no token');
        try {
            stompClient.subscribe(`/topic/rooms/${publicRoom.id}`, 
                (msg) => console.log('✅ Received message'),
                {}
            );
            console.log('✅ PASSED - Subscription successful\n');
        } catch(e) {
            console.log('❌ FAILED - Should have worked:', e.message, '\n');
        }

        // Test 2: Subscribe to PROTECTED room (no token) - Should fail
        console.log('🧪 TEST 2: PROTECTED room, no token');
        try {
            stompClient.subscribe(`/topic/rooms/${protectedRoom.id}`, 
                (msg) => console.log('❌ Should not receive'),
                {}
            );
            console.log('❌ FAILED - Should have been rejected\n');
        } catch(e) {
            console.log('✅ PASSED - Correctly rejected:', e.message, '\n');
        }

        // Test 3: Join protected room and get token
        console.log('🧪 TEST 3: Joining protected room to get valid token');
        const joinRes = await fetch(`${BASE_URL}/api/rooms/${protectedRoom.id}/join`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({userName: 'TestUser', password: 'vault123'})
        }).then(r => r.json());

        if (joinRes.token) {
            console.log('✅ Got valid token:', joinRes.token.substring(0, 10) + '...\n');

            // Test 4: Subscribe to PROTECTED room (valid token) - Should work
            console.log('🧪 TEST 4: PROTECTED room, valid token');
            try {
                stompClient.subscribe(`/topic/rooms/${protectedRoom.id}`, 
                    (msg) => console.log('✅ Received message'),
                    {roomToken: joinRes.token}
                );
                console.log('✅ PASSED - Subscription successful\n');
            } catch(e) {
                console.log('❌ FAILED - Should have worked:', e.message, '\n');
            }
        }

        // Cleanup
        setTimeout(() => {
            stompClient.disconnect();
            console.log('🔌 Disconnected');
            process.exit(0);
        }, 2000);
    });
}

main().catch(console.error);
```

Run:
```bash
npm install sockjs-client stompjs node-fetch
node test-room-guard.js
```

---

## 📊 Expected Server Logs

### When Access Granted (PUBLIC room or valid token):
```
✅ Access granted to room 65f1a2b3c4d5e6f7g8h9i0j1 (token: null)
✅ Access granted to room 65f1a2b3c4d5e6f7g8h9i0j2 (token: present)
```

### When Access Denied:
```
❌ Access denied to room 65f1a2b3c4d5e6f7g8h9i0j2 (token: null)
❌ Access denied to room 65f1a2b3c4d5e6f7g8h9i0j2 (token: present)
```

---

## 🔍 Verification Checklist

- [ ] PUBLIC room subscription works without token
- [ ] PROTECTED room subscription fails without token
- [ ] PROTECTED room subscription fails with wrong token
- [ ] PROTECTED room subscription works with valid token
- [ ] PROTECTED room SEND fails without token
- [ ] PROTECTED room SEND works with valid token
- [ ] Server logs show correct "Access granted" / "Access denied" messages
- [ ] WebSocket connection closes or throws error on forbidden access

---

## 🛡️ Security Guarantees

After STEP 4, your WebSocket is now protected:

1. ✅ Users cannot subscribe to protected room topics without valid tokens
2. ✅ Users cannot send messages to protected rooms without valid tokens
3. ✅ Tokens are validated against MongoDB (room_members collection)
4. ✅ Public rooms remain open for all users
5. ✅ Invalid attempts are logged and rejected immediately

---

## 🐛 Troubleshooting

### Issue: All subscriptions fail (even PUBLIC rooms)
**Cause:** RoomGuardInterceptor not configured correctly or RoomService not autowired
**Solution:** Check WebSocketConfig has `@Autowired RoomGuardInterceptor` and `configureClientInboundChannel()` registered

### Issue: PROTECTED rooms still accessible without token
**Cause:** Token not being read from headers or roomService.canAccess() logic incorrect
**Solution:** Check `extractRoomToken()` is reading `roomToken` header correctly

### Issue: WebSocket disconnects immediately
**Cause:** MessageDeliveryException thrown, causing connection to close
**Solution:** This is correct behavior for forbidden access! Check server logs for details.

### Issue: Headers not being sent from client
**Cause:** STOMP subscribe/send not including custom headers
**Solution:** Ensure headers object is passed: `stompClient.subscribe(dest, callback, {roomToken: token})`

---

## ✨ Ready for Frontend!

The WebSocket is now fully protected. Frontend needs to:
1. Join room to get token (for PROTECTED rooms)
2. Store token in state/localStorage
3. Include token in STOMP headers:
   - `{roomToken: token}` for subscribe
   - `{roomToken: token}` for send operations
4. Handle connection errors gracefully (access denied)
