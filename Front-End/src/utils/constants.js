// Read backend URL from environment variable with fallback
export const API_BASE = process.env.REACT_APP_API_URL || "http://localhost:8080";

export const WEBSOCKET_URL = `${API_BASE}/ws`;
export const ROOMS_API = `${API_BASE}/api/rooms`;
