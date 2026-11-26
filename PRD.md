# MINI Discord Product Requirements Document

**Document status:** Current-state analysis and forward requirements  
**Version:** 1.0  
**Date:** 2026-11-26  
**Repository:** amandx36/MINI-Discord

## 1. Product summary

MINI Discord is a lightweight, full-stack, real-time chat application inspired by Discord. It allows a visitor to enter a display name, join a shared public room, receive existing messages, and send or receive text messages instantly.

The current implementation is a browser-based React application backed by a Spring Boot WebSocket service and MongoDB. Docker Compose runs MongoDB, the backend, and the frontend together for local use.

## 2. Objectives

1. Provide a simple, low-friction public chat experience.
2. Deliver messages to all active participants in real time.
3. Persist chat activity so users can view earlier messages after joining.
4. Support a repeatable local setup with Docker Compose.
5. Maintain a small, understandable architecture suitable for student or prototype use.

## 3. Target users

- **Primary user:** A student or community participant who wants to join a shared chat with no account setup.
- **Operator:** A developer or course instructor deploying and maintaining the local or hosted demo.
- **Reviewer:** A stakeholder evaluating the React, Spring Boot, WebSocket, MongoDB, and Docker implementation.

## 4. Scope

### 4.1 Implemented capabilities

#### Join experience
- User enters a display name.
- Join is blocked for an empty or whitespace-only name.
- Join can be triggered with the Enter key or the Join Chat button.
- After joining, the app identifies the user in the chat header.

#### Real-time chat
- STOMP messages are transported over SockJS on `/ws`.
- The frontend subscribes to `/topic/public`.
- User chat messages use `/app/chat.send`.
- Join events use `/app/chat.join`.
- Incoming messages are appended to the browser chat state.
- An empty or whitespace-only chat message cannot be sent.
- Messages can be sent with Enter or the Send button.
- STOMP reconnection is attempted every five seconds.

#### Message persistence
- Chat and join messages are stored in the MongoDB `messages` collection.
- Joined users can retrieve all stored messages from `GET /api/chat/messages`.
- Stored messages are requested in ascending timestamp order.

#### Presentation
- Responsive card-style join page.
- Fixed-height chat view with header, scrollable message history, and composer.
- Join messages receive a system-style presentation.
- Chat messages show sender, content, and time.

#### Deployment
- Docker Compose provides MongoDB, backend, and frontend containers.
- MongoDB data is retained in the `mongo_data` named volume.
- The frontend is served by Nginx on container port 80.
- The backend is packaged as a Java 11 Spring Boot JAR.

### 4.2 Explicitly out of scope in the current implementation

- Authentication or user accounts.
- Private or direct messages.
- Multiple named channels or servers.
- Rooms or room membership.
- Leaving-chat messages despite a `LEAVE` enum value.
- Presence lists or accurate active-user counts.
- Message editing or deletion.
- File, image, reaction, or emoji-specific features.
- Push notifications.
- Moderation, blocking, reporting, or content filtering.
- Pagination or message search.
- Mobile applications.
- End-to-end encryption.
- Production-grade rate limiting or abuse prevention.

## 5. User stories and acceptance criteria

### US-1: Join the chat

**As** a visitor,  
**I want** to enter a display name and join,  
**so that** I can participate in the shared chat.

**Acceptance criteria**
- A blank name cannot join.
- A name containing only whitespace cannot join.
- The same name can be submitted using the button or Enter key.
- A successful join opens the chat view and sends a join event.
- The joining user is shown in the chat header.

### US-2: View prior messages

**As** a participant,  
**I want** to see previously stored messages,  
**so that** I can understand the conversation before contributing.

**Acceptance criteria**
- The frontend requests `/api/chat/messages` after the join state is activated.
- Returned messages appear in the message list.
- REST loading failures do not prevent the WebSocket connection.
- Message rendering tolerates an empty or missing message array.

### US-3: Send a chat message

**As** a participant,  
**I want** to submit text,  
**so that** every connected participant can receive it.

**Acceptance criteria**
- Blank messages cannot be sent.
- Message input is cleared after submission.
- A message is published to `/app/chat.send`.
- The backend assigns `CHAT` as the message type.
- The message is persisted before it is returned to subscribers.

### US-4: Receive real-time messages

**As** a participant,  
**I want** to receive broadcasts immediately,  
**so that** the chat feels live.

**Acceptance criteria**
- The frontend subscribes to `/topic/public` after connecting.
- Incoming STOMP payloads are parsed and appended once.
- Join notifications appear as system messages.
- Regular chat messages appear with sender and content.

### US-5: Run locally

**As** a developer,  
**I want** to start the whole application with Docker Compose,  
**so that** I can test or demonstrate it consistently.

**Acceptance criteria**
- MongoDB, backend, and frontend are defined as Compose services.
- The frontend is reachable on port 3000.
- The backend is reachable on port 8080.
- MongoDB is reachable on host port 27018 and uses the `mongo_data` volume.
- The backend receives `SPRING_DATA_MONGODB_URI=mongodb://mongo:27017/minidiscord`.

## 6. Functional requirements

| ID | Requirement | Current status |
|---|---|---|
| FR-1 | Entry page accepts a display name | Implemented |
| FR-2 | Join action sends a join event and updates UI state | Implemented |
| FR-3 | WebSocket connection uses SockJS and STOMP | Implemented |
| FR-4 | Client subscribes to the public broadcast topic | Implemented |
| FR-5 | Client can publish chat messages | Implemented |
| FR-6 | Server validates and forces message type based on endpoint | Implemented partially |
| FR-7 | Server persists join and chat messages | Implemented |
| FR-8 | REST endpoint returns stored messages | Implemented |
| FR-9 | Messages are displayed oldest to newest | Implemented through repository ordering |
| FR-10 | Join and leave notifications are supported | Join implemented; leave not implemented |
| FR-11 | Authentication or authorization is enforced | Not implemented |
| FR-12 | Channel, room, or server isolation is supported | Not implemented |
| FR-13 | Message metadata is always timestamped | Not implemented correctly |

## 7. System behavior and data model

### 7.1 End-to-end flow

1. The React app renders the join page.
2. The visitor enters a display name.
3. The app changes to the joined chat state.
4. The frontend loads `/api/chat/messages` with `fetch`.
5. The frontend opens a SockJS connection to `/ws`.
6. STOMP receives a connection confirmation.
7. The frontend subscribes to `/topic/public`.
8. The frontend publishes a join event to `/app/chat.join`.
9. Spring sets `JOIN`, generates join content, saves the message, and broadcasts it.
10. Chat messages follow `/app/chat.send`, receive `CHAT`, are saved, and are broadcast.

### 7.2 Message schema

Current MongoDB document fields:

- `id`: MongoDB-generated string identifier.
- `studentName`: Display name supplied by the sender.
- `content`: Join notification or chat text.
- `timestamp`: `LocalDateTime` value.
- `type`: `JOIN`, `CHAT`, or `LEAVE`.

The MongoDB collection is `messages`.

### 7.3 API contracts

**REST**

- `GET /api/chat/messages`
- Response: JSON array of message objects.
- Used for initial history loading.

**WebSocket**

- SockJS endpoint: `/ws`
- Broadcast topic: `/topic/public`
- Join destination: `/app/chat.join`
- Chat destination: `/app/chat.send`

Payload shape:

```json
{
  "studentName": "Aman",
  "content": "Hello",
  "type": "CHAT"
}
```

`timestamp` and `id` are server-generated or supplied by MongoDB for persisted records.

## 8. Architecture

### 8.1 Frontend

- React 18
- Create React App / `react-scripts`
- STOMP.js
- SockJS
- Component and CSS organization under `Front-End/src`

### 8.2 Backend

- Java 11
- Spring Boot 2.7.18
- Spring Web
- Spring WebSocket with STOMP
- Spring Data MongoDB
- Maven

### 8.3 Data store

- MongoDB 6
- Persistent Docker volume

### 8.4 Deployment

- Frontend: Nginx container on port 3000 locally
- Backend: Spring Boot JAR on port 8080
- Database: MongoDB on container port 27017, host port 27018
- The README documents Netlify frontend and Render backend hosting.

## 9. Non-functional requirements

### Reliability
- Reconnect WebSocket sessions after a transport disruption.
- Preserve messages after restart via MongoDB volume-backed storage.
- Use MongoDB in the data path for chat history.

### Performance
- The public demo should support a small classroom or community session.
- Initial history retrieval should remain responsive for modest message volumes.
- Real-time UI updates should occur without full page reloads.

### Security
- The future production system must not trust or expose display names as identities.
- CORS must be restricted to approved frontend origins.
- STOMP and REST endpoints must use authentication and authorization in production.
- Production secrets must not be committed to source or exposed in public configuration.
- Input length limits and rate limits must be introduced.

### Privacy
- Store only fields required for chat operation.
- Define retention and deletion behavior for persisted messages.
- Warn participants if messages are visible to anyone with access to the public room.

### Accessibility
- Preserve keyboard operation for joining and sending.
- Provide clear visible focus states and accessible form labels.
- Add appropriate labels, live regions, and color-independent message distinctions.

### Observability
- Add structured application logs.
- Expose health/readiness endpoints.
- Track connection, publish, persistence, REST, and WebSocket error rates.

## 10. Current implementation risks and gaps

1. **Deployment URLs:** `Front-End/src/utils/constants.js` currently points to `http://localhost:8080` for both development and production. It must use an environment-based hosted backend URL for Netlify/Render deployments.
2. **Timestamp generation:** Join and chat handlers set type/content but do not set `timestamp`; messages may reach MongoDB without a timestamp, and the current UI must handle null/invalid values.
3. **No room authorization:** Every user joins the same public broadcast topic and can submit a name without authentication.
4. **No server-side text validation:** Blank names and messages are blocked by the UI but can be sent directly to STOMP or modified by a client.
5. **No leave flow:** `LEAVE` exists as an enum but no backend or frontend leave event is implemented.
6. **No WebSocket connection UI:** The header always displays “Online” and is not tied to STOMP connection state.
7. **Potential duplicate join/history behavior:** History is loaded before or alongside the join event and WebSocket subscription, and reconnect or StrictMode effects could introduce duplicate state additions.
8. **No REST status handling:** The frontend logs history fetch failures but does not display a user-visible error.
9. **Test coverage:** The backend has a context-load test only. There are no frontend tests or integration tests for chat behavior.
10. **Backend test environment:** Running tests without `SPRING_DATA_MONGODB_URI` fails because the application property is an unresolved placeholder.
11. **Wrapper issue:** `Back-End/mvnw` references a missing Maven wrapper properties file, although system Maven works.
12. **Frontend toolchain mismatch:** The repository mixes CRA scripts and dependencies with Vite-style files such as `main.jsx` and `vite.config.js`. The CRA build is the functioning build path found in `package.json`.
13. **Dependency risk:** The frontend lockfile build reported 63 npm audit findings, including 3 critical findings.
14. **No message limits:** Names and message contents have no length, payload, or rate constraints.
15. **CORS and origin policy:** The backend permits all origins with `@CrossOrigin("*")` and WebSocket wildcard origin patterns.
16. **Content presentation:** The UI does not distinguish sender color per user and has no own-message alignment or avatar.

## 11. Recommended product roadmap

### Phase 1: Stabilize the prototype
- Set timestamps explicitly on every server-created message.
- Add environment-based frontend URLs.
- Add server-side join and message validation.
- Bind the Online indicator to actual connection state.
- Add history loading, connection, send, and reconnect feedback.
- Restrict CORS and WebSocket origins.
- Add backend unit and integration tests.
- Add frontend interaction tests.

### Phase 2: Add safe multi-user behavior
- Add authentication or at least generated session identities.
- Add rooms or channels.
- Add active-user presence and leave events.
- Add message pagination and ordered cursor retrieval.
- Implement unique message keys instead of array indexes.
- Add message length and abuse limits.

### Phase 3: Improve chat experience
- Add auto-scroll to latest message.
- Distinguish the current user's messages.
- Add unread indicators and message timestamps in a stable format.
- Add editing, deletion, and moderation.
- Add emoji, attachments, reactions, and rich text.
- Add accessibility and mobile layout improvements.

### Phase 4: Production operations
- Use managed MongoDB and secrets.
- Add CI/CD, health checks, metrics, logging, and backups.
- Add horizontal scaling with an external STOMP message broker.
- Introduce privacy, retention, and moderation policies.
- Upgrade or replace aging frontend and backend dependencies.

## 12. Success metrics

- 100% of join attempts with valid names establish an active chat session.
- 100% of valid sent messages are persisted and received by active subscribers.
- 99% of attempts use a successful WebSocket reconnection within five reconnect intervals after a temporary outage.
- Existing history loads within 2 seconds for a typical demo dataset.
- No secrets or credentials are present in source or client bundles.
- Backend and frontend builds complete from a clean checkout.
- Automated tests cover join, send, history, WebSocket, and persistence behavior.

## 13. Validation summary

Repository inspection and builds performed for this document found:

- The frontend production build completes successfully after `npm ci`.
- The frontend build reports 63 npm audit findings.
- The backend package and application context compile with Spring Boot.
- The backend context test passes when `SPRING_DATA_MONGODB_URI` is supplied.
- The backend test needs an available MongoDB instance for a fully connected integration check.
- The backend Maven wrapper is incomplete because `.mvn/wrapper/maven-wrapper.properties` is absent.
- Docker Compose is configured for MongoDB 6, backend port 8080, frontend port 3000, and host MongoDB port 27018.

## 14. Assumptions

- “Shared public chat” is the intended MVP behavior.
- MongoDB is the source of persisted chat history.
- Docker Compose is the primary local delivery mechanism.
- No account system is required for the MVP.
- All users share one public topic; separate servers and channels are future enhancements.
