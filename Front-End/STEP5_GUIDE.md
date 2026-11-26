# STEP 5 - Frontend Room Implementation Guide

## ✅ Implementation Summary

### New Features
1. **Environment Configuration**
   - Backend URL from `REACT_APP_API_URL` environment variable
   - Fallback to `http://localhost:8080`
   - `.env.example` file for reference

2. **RoomSidebar Component**
   - Lists all rooms (PUBLIC and PROTECTED)
   - Shows 🔒 lock icon for PROTECTED rooms
   - Click PUBLIC room → join immediately
   - Click PROTECTED room → shows password input
   - Inline error display for wrong passwords
   - Stores tokens in React state `{ roomId: token }`

3. **useRoomChat Custom Hook**
   - Single STOMP client for entire app
   - Reconnect delay: 5000ms
   - Automatic room switching (unsubscribe old, subscribe new)
   - Message history loading with token support
   - Duplicate message prevention using message IDs
   - Auto-scroll to newest message
   - Real connection status tracking

4. **Updated Components**
   - **ChatHeader**: Shows room name and real connection status
   - **MessageList**: Uses `message.id` as React key, auto-scroll ref
   - **MessageInput**: Disabled when no room selected or disconnected
   - **ChatPage**: Takes room props and displays room-scoped chat

5. **Connection Status**
   - Connected (green pulsing dot)
   - Disconnected (gray dot)
   - Reconnecting (shown during reconnect attempts)
   - Error (on STOMP/WebSocket errors)

---

## 📁 File Structure

```
Front-End/
├── .env.example                        # NEW
├── src/
│   ├── App.js                          # UPDATED - Room-based architecture
│   ├── App.css                         # UPDATED - Sidebar layout
│   ├── utils/
│   │   └── constants.js                # UPDATED - Environment variable support
│   ├── hooks/
│   │   └── useRoomChat.js              # NEW - Custom hook for room chat
│   ├── Components/
│   │   ├── JoinPage/                   # UNCHANGED
│   │   │   ├── JoinPage.js
│   │   │   └── JoinPage.css
│   │   ├── RoomSidebar/                # NEW
│   │   │   ├── RoomSidebar.js
│   │   │   └── RoomSidebar.css
│   │   ├── ChatPage/
│   │   │   ├── ChatPage.js             # UPDATED - Room props
│   │   │   └── ChatPage.css            # UPDATED - Flex layout
│   │   ├── ChatHeader/
│   │   │   ├── ChatHeader.js           # UPDATED - Connection status
│   │   │   └── ChatHeader.css          # UPDATED - Status colors
│   │   ├── MessageList/
│   │   │   ├── MessageList.js          # UPDATED - message.id keys, auto-scroll
│   │   │   └── MessageList.css         # UPDATED - Loading/empty states
│   │   └── MessageInput/
│   │       ├── MessageInput.js         # UPDATED - Disabled state
│   │       └── MessageInput.css        # UNCHANGED
│   └── services/
│       └── websocketService.js         # DEPRECATED - replaced by useRoomChat
```

---

## 🚀 Setup Instructions

### 1. Install Dependencies (if not already installed)
```bash
cd Front-End
npm install
```

Required packages (should already be in package.json):
- `sockjs-client`
- `@stomp/stompjs`
- `react`
- `react-dom`

### 2. Configure Environment (Optional)
```bash
# Create .env file (optional - defaults to localhost:8080)
cp .env.example .env

# Edit .env if backend is on a different URL
# REACT_APP_API_URL=http://your-backend-url:port
```

### 3. Start the Application
```bash
npm start
```

Application will open at `http://localhost:3000`

---

## 🧪 User Flow & Testing

### Flow 1: Join a PUBLIC Room

1. **Enter Display Name**
   - Type your name on the join page
   - Press Enter or click "Join Chat"

2. **Select a PUBLIC Room**
   - See list of rooms in left sidebar
   - PUBLIC rooms (no lock icon): general, random, help, gaming
   - Click on any PUBLIC room (e.g., "general")

3. **Expected Behavior**
   - Room is highlighted in sidebar
   - ChatHeader shows "# general"
   - Connection status shows "Connected" with green pulsing dot
   - Message history loads automatically
   - Your join message appears: "YourName joined the chat"
   - Message input is enabled

4. **Send Messages**
   - Type a message in the input field
   - Press Enter or click "Send"
   - Message appears immediately for all users in the room

---

### Flow 2: Join a PROTECTED Room

1. **After Entering Display Name**
   - See rooms in sidebar
   - PROTECTED rooms show 🔒 icon: vault, core-team

2. **Click a PROTECTED Room**
   - Password input field appears below the room name
   - Enter password (default passwords):
     - vault: `vault123`
     - core-team: `coreteam456`
   - Click "Join" button

3. **Wrong Password**
   - Red error message appears: "Wrong password"
   - Try again with correct password

4. **Correct Password**
   - Room opens immediately
   - Token stored in React state
   - Join message sent and displayed
   - Can send messages normally

5. **Switch Back to PROTECTED Room**
   - If you switch to another room and come back
   - Token is remembered (stored in state)
   - No password required again
   - Direct access granted

---

### Flow 3: Switch Between Rooms

1. **In Room "general"**
   - Chat actively, see messages

2. **Click Room "random"**
   - Old subscription unsubscribed
   - Messages cleared
   - New history loaded for "random"
   - Subscribed to "random" topic
   - Join message sent for "random"

3. **Return to "general"**
   - Process repeats
   - New join message sent
   - Previous messages in "general" reloaded

---

## 🔍 Key Behaviors

### Token Management
- **Storage**: React state only (not localStorage)
- **Lifetime**: Lost on page refresh
- **Scope**: Per room (supports multiple protected rooms)
- **Usage**: Sent in STOMP headers and HTTP X-Room-Token header

### Connection Status
| Status | Display | Dot Color | Meaning |
|--------|---------|-----------|---------|
| Connected | "Connected" | Green (pulsing) | WebSocket active |
| Disconnected | "Disconnected" | Gray | Not connected |
| Reconnecting | "Reconnecting" | Gray | Auto-reconnect in progress |
| Error | "Error" | Gray | STOMP/WebSocket error |

### Message Deduplication
- Uses `message.id` from MongoDB
- Tracks seen IDs in a Set
- Skips duplicates from WebSocket
- Clears tracking when switching rooms

### Auto-Scroll
- Automatically scrolls to newest message
- Triggered on new message arrival
- Uses `messagesEndRef` for smooth scroll behavior

### Input Field States
- **Enabled**: Room selected + Connected
- **Disabled**: No room selected OR not connected
- **Placeholder**: Changes based on state

---

## 🎨 UI/UX Features

### Room Sidebar (Left Panel)
- **Width**: 250px
- **Background**: Dark theme (#2c2f33)
- **Active Room**: Purple highlight (#667eea)
- **Hover**: Subtle gray highlight
- **Lock Icon**: 🔒 for PROTECTED rooms
- **Password Input**: Inline, appears on PROTECTED room click

### Chat Area (Right Panel)
- **Header**: 
  - Shows room name with # prefix
  - Connection status with colored dot
  - User welcome message
- **Messages**:
  - JOIN messages: Green background, centered
  - CHAT messages: White background, left-aligned
  - Timestamps on each message
  - Auto-scroll to bottom
- **Input**:
  - Disabled when no room or disconnected
  - Gray placeholder when disabled

### Color Scheme (Preserved from Original)
- Primary: #667eea (Purple)
- Secondary: #764ba2 (Dark Purple)
- Success: #4caf50 (Green)
- Background: #f8f9fa (Light Gray)
- Sidebar: #2c2f33 (Dark Gray)

---

## 🐛 Troubleshooting

### Issue: "Failed to load rooms"
**Cause**: Backend not running or CORS issue
**Solution**: 
- Ensure backend is running on port 8080
- Check backend CORS configuration allows `*`
- Check browser console for fetch errors

### Issue: Connection status stuck on "Disconnected"
**Cause**: WebSocket connection failed
**Solution**:
- Verify backend WebSocket endpoint `/ws` is accessible
- Check browser console for WebSocket errors
- Ensure SockJS is working (backend has `withSockJS()`)

### Issue: "Access denied" when subscribing to PROTECTED room
**Cause**: Token not being sent or invalid
**Solution**:
- Check if `roomToken` header is in STOMP subscription
- Verify token was stored after successful join
- Try rejoining the room to get a new token

### Issue: Messages appear duplicated
**Cause**: Message ID tracking failed
**Solution**:
- Ensure backend sends `id` field in messages
- Check browser console for duplicate warnings
- Clear and reload if persists

### Issue: Auto-scroll not working
**Cause**: `messagesEndRef` not attached
**Solution**:
- Verify `messagesEndRef` is passed to MessageList
- Check that div with ref exists at end of messages
- May need to scroll manually once

### Issue: Can't send messages after switching rooms
**Cause**: Input disabled or connection lost
**Solution**:
- Check connection status is "Connected"
- Ensure room is selected (highlighted in sidebar)
- Wait for reconnection if status is "Reconnecting"

---

## 🔒 Security Notes

1. **Tokens in Memory Only**
   - Tokens stored in React state
   - Lost on page refresh (intentional)
   - Not persisted in localStorage or cookies
   - User must rejoin PROTECTED rooms after refresh

2. **Password Transmission**
   - Sent over HTTPS in production
   - Validated by backend with BCrypt
   - Never stored client-side

3. **WebSocket Protection**
   - `roomToken` header sent with every SUBSCRIBE and SEND
   - Backend validates token before allowing access
   - Invalid attempts logged and rejected

---

## 📊 Performance Considerations

### Single STOMP Client
- One WebSocket connection for entire app
- Reused across room switches
- Reduces connection overhead
- Auto-reconnect on disconnection

### Message History
- Loaded once per room entry
- Fetched from REST API (not WebSocket)
- Token sent if PROTECTED room
- Cleared when switching rooms

### Subscription Management
- Old subscription unsubscribed before new one
- Prevents memory leaks
- Ensures clean room switches

---

## ✨ Next Steps / Enhancements

Possible future improvements:
1. **Persist tokens** in encrypted localStorage
2. **Leave message** when switching rooms
3. **Typing indicators** per room
4. **User list** per room
5. **Room creation** UI
6. **Direct messages** (1-on-1 rooms)
7. **File uploads** per room
8. **Emoji picker** for messages
9. **Message reactions**
10. **Search** messages per room

---

## 🎉 Testing Checklist

- [ ] Enter display name and join
- [ ] See all 6 rooms in sidebar (4 PUBLIC, 2 PROTECTED)
- [ ] Join PUBLIC room "general" - no password required
- [ ] See message history load
- [ ] Send a message in "general"
- [ ] Join another PUBLIC room "random"
- [ ] Verify "general" unsubscribed and "random" loaded
- [ ] Try PROTECTED room "vault" with wrong password
- [ ] See "Wrong password" error
- [ ] Try again with correct password "vault123"
- [ ] Join "vault" successfully
- [ ] Switch to PUBLIC room and back to "vault"
- [ ] Verify no password required second time (token remembered)
- [ ] Check connection status shows "Connected" with green dot
- [ ] Send messages and verify auto-scroll works
- [ ] Verify no duplicate messages appear
- [ ] Check that input is disabled when no room selected

---

## 🚀 Ready to Use!

Your frontend is now fully integrated with the room-based backend:
- ✅ Environment configuration with fallback
- ✅ Room sidebar with PUBLIC/PROTECTED indicators
- ✅ Password protection with inline errors
- ✅ Token management in React state
- ✅ Single STOMP client with auto-reconnect
- ✅ Room-scoped message history
- ✅ Message deduplication by ID
- ✅ Real connection status display
- ✅ Auto-scroll to newest messages
- ✅ Proper cleanup on room switches

**Start chatting in multiple rooms! 🎊**
