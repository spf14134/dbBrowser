const TOKEN_KEY = 'dbbrowser_token';
const USERNAME_KEY = 'dbbrowser_username';

export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token);
}

export function getUsername() {
  return localStorage.getItem(USERNAME_KEY);
}

export function setUsername(username) {
  localStorage.setItem(USERNAME_KEY, username);
}

export function clearAuth() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USERNAME_KEY);
}

export function isAuthenticated() {
  return !!getToken();
}
