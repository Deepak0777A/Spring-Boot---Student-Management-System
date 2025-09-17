const BASE_URL = 'http://localhost:8080';

function saveCreds(username, password) {
  localStorage.setItem('sms_user', username);
  localStorage.setItem('sms_pass', password);
}
function clearCreds() {
  localStorage.removeItem('sms_user');
  localStorage.removeItem('sms_pass');
}
function getCreds() {
  return {
    u: localStorage.getItem('sms_user'),
    p: localStorage.getItem('sms_pass')
  };
}
function authHeader() {
  const { u, p } = getCreds();
  if (!u || !p) return {};
  const token = btoa(`${u}:${p}`);
  return { 'Authorization': `Basic ${token}`, 'Content-Type': 'application/json' };
}

async function apiFetch(path, options = {}, withAuth = true) {
  const headers = options.headers || {};
  const finalHeaders = withAuth ? { ...headers, ...authHeader() } : { ...headers, 'Content-Type': 'application/json' };
  const res = await fetch(BASE_URL + path, { ...options, headers: finalHeaders });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `HTTP ${res.status}`);
  }
  const contentType = res.headers.get('content-type') || '';
  if (contentType.includes('application/json')) {
    return await res.json();
  }
  return await res.text();
}

function apiGet(path, withAuth = true) {
  return apiFetch(path, { method: 'GET' }, withAuth);
}
function apiPost(path, body, withAuth = true) {
  return apiFetch(path, { method: 'POST', body: JSON.stringify(body) }, withAuth);
}
function apiPut(path, body, withAuth = true) {
  return apiFetch(path, { method: 'PUT', body: JSON.stringify(body) }, withAuth);
}
function apiDelete(path, withAuth = true) {
  return apiFetch(path, { method: 'DELETE' }, withAuth);
}

function ensureLoggedIn() {
  const { u, p } = getCreds();
  if (!u || !p) {
    location.href = './index.html';
  }
}

function logout() {
  clearCreds();
  location.href = './index.html';
}