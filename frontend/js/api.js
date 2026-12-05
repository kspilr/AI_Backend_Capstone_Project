const API_BASE = "/api";

const Auth = {
  getToken() {
    return localStorage.getItem("bookworm_token");
  },
  setToken(token) {
    localStorage.setItem("bookworm_token", token);
  },
  clearToken() {
    localStorage.removeItem("bookworm_token");
  },
  getUser() {
    const raw = localStorage.getItem("bookworm_user");
    return raw ? JSON.parse(raw) : null;
  },
  setUser(user) {
    localStorage.setItem("bookworm_user", JSON.stringify(user));
  },
  clearUser() {
    localStorage.removeItem("bookworm_user");
  },
  isLoggedIn() {
    return !!this.getToken();
  },
  logout() {
    this.clearToken();
    this.clearUser();
  },
};

async function apiRequest(method, path, body) {
  const headers = { "Content-Type": "application/json" };
  const token = Auth.getToken();
  if (token) headers["Authorization"] = `Bearer ${token}`;

  const resp = await fetch(`${API_BASE}${path}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (resp.status === 204) return null;

  const data = await resp.json().catch(() => null);

  if (!resp.ok) {
    const message = (data && (data.detail || JSON.stringify(data))) || `Request failed (${resp.status})`;
    const err = new Error(message);
    err.status = resp.status;
    throw err;
  }
  return data;
}

const Api = {
  get: (path) => apiRequest("GET", path),
  post: (path, body) => apiRequest("POST", path, body),
  put: (path, body) => apiRequest("PUT", path, body),
  del: (path) => apiRequest("DELETE", path),
};
