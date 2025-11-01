const IS_PRODUCTION = import.meta.env.PROD;

export const API_BASE = IS_PRODUCTION
  ? "http://localhost:8080"   // when in Docker
  : "http://localhost:8080";  // when running locally

export const WEBSOCKET_URL = `${API_BASE}/ws`;
export const MESSAGES_API = `${API_BASE}/api/chat/messages`;
