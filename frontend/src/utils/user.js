// user.js — получить id и имя пользователя из JWT токена
import { getToken } from "./auth";

export function getUserId() {
  try {
    const token = getToken();
    if (!token) return null;
    const payload = JSON.parse(atob(token.split(".")[1]));
    return payload.user_id || payload.userId || payload.id || null;
  } catch {
    return null;
  }
}

export function getUsername() {
  try {
    const token = getToken();
    if (!token) return null;
    const payload = JSON.parse(atob(token.split(".")[1]));
    return payload.username || null;
  } catch {
    return null;
  }
}
