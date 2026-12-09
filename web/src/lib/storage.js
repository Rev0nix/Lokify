import { buildAvatarUrl, formatDisplayNameFromEmail, stableAccountHashId } from './civic';

const PREFIX = 'lokify_web_';

function readJson(key, fallback) {
  try {
    const raw = localStorage.getItem(PREFIX + key);
    return raw ? JSON.parse(raw) : fallback;
  } catch {
    return fallback;
  }
}

function writeJson(key, val) {
  try {
    if (val === null || val === undefined) {
      localStorage.removeItem(PREFIX + key);
    } else {
      localStorage.setItem(PREFIX + key, JSON.stringify(val));
    }
  } catch {
    // Ignore storage quota errors
  }
}

export function getOrCreateDeviceId() {
  const existing = localStorage.getItem(PREFIX + 'device_id');
  if (existing) return existing;
  const generated = 'lk_web_' + Math.random().toString(36).slice(2, 12);
  localStorage.setItem(PREFIX + 'device_id', generated);
  return generated;
}

export function getStoredUser() {
  const user = readJson('auth_session', null);
  if (!user) return null;
  const isOfficialAdmin =
    user.role === 'admin' &&
    String(user.email || '').trim().toLowerCase() === 'officer@lokify.in';
  return {
    ...user,
    role: isOfficialAdmin ? 'admin' : 'citizen',
  };
}

export function saveStoredUser(user) {
  writeJson('auth_session', user);
}

export function getDarkMode() {
  return localStorage.getItem(PREFIX + 'dark_mode') === 'true';
}

export function saveDarkMode(enabled) {
  localStorage.setItem(PREFIX + 'dark_mode', enabled ? 'true' : 'false');
}

export function getUpvotedIds() {
  return new Set(readJson('upvoted_ids', []));
}

export function saveUpvotedIds(set) {
  writeJson('upvoted_ids', Array.from(set));
}

export function getFollowedIds() {
  return new Set(readJson('followed_ids', []));
}

export function saveFollowedIds(set) {
  writeJson('followed_ids', Array.from(set));
}

export function getLastLocality() {
  return localStorage.getItem(PREFIX + 'last_locality') || 'Bengaluru, Karnataka';
}

export function saveLastLocality(loc) {
  if (loc && loc !== 'Locating...') {
    localStorage.setItem(PREFIX + 'last_locality', loc);
  }
}

export function getStoredMapLayer() {
  return localStorage.getItem(PREFIX + 'map_layer') || 'satellite';
}

export function saveStoredMapLayer(layer) {
  localStorage.setItem(PREFIX + 'map_layer', layer);
}

export function getStoredAlerts() {
  return readJson('alerts', []);
}

export function saveStoredAlerts(alerts) {
  writeJson('alerts', alerts.slice(0, 50));
}

export function getCachedGoogleAccounts() {
  return readJson('google_accounts', []);
}

export function saveCachedGoogleAccount(account) {
  if (!account?.email) return;
  const emailLower = account.email.trim().toLowerCase();
  const existing = getCachedGoogleAccounts().filter(
    (a) => a.email?.toLowerCase() !== emailLower
  );
  const name = account.displayName || formatDisplayNameFromEmail(emailLower);
  const next = [
    {
      id: account.id || stableAccountHashId(emailLower),
      email: emailLower,
      displayName: name,
      photoUrl: account.photoUrl || buildAvatarUrl(name),
      authProvider: account.authProvider || 'google-web',
    },
    ...existing,
  ].slice(0, 5);
  writeJson('google_accounts', next);
}

async function sha256Hex(text) {
  const buf = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(text));
  return Array.from(new Uint8Array(buf))
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('');
}

export function findLocalAccount(identifier) {
  const clean = String(identifier || '').trim().toLowerCase();
  if (!clean) return null;
  const list = readJson('registered_accounts', []);
  return (
    list.find(
      (a) => a.username?.toLowerCase() === clean || a.email?.toLowerCase() === clean
    ) || null
  );
}

export async function registerLocalAccount({ username, email, fullName, password }) {
  const cleanUser = username.trim();
  const cleanEmail = email.trim().toLowerCase();
  if (cleanEmail === 'officer@lokify.in' || cleanUser.toLowerCase() === 'officer@lokify.in') {
    throw new Error('This account is reserved.');
  }
  const list = readJson('registered_accounts', []);
  if (list.some((a) => a.username?.toLowerCase() === cleanUser.toLowerCase())) {
    throw new Error('This username is already taken.');
  }
  if (list.some((a) => a.email?.toLowerCase() === cleanEmail)) {
    throw new Error('An account with this email already exists.');
  }

  const salt = Math.random().toString(36).slice(2, 18);
  const passwordHash = await sha256Hex(`${salt}:${password}`);
  const role = 'citizen';
  const resolvedName = fullName.trim() || cleanUser;

  const record = {
    id: `usr_${stableAccountHashId(cleanEmail || cleanUser)}`,
    username: cleanUser,
    email: cleanEmail,
    fullName: resolvedName,
    role,
    salt,
    passwordHash,
  };
  writeJson('registered_accounts', [...list, record]);

  return {
    id: record.id,
    name: record.fullName,
    email: record.email,
    role: 'citizen',
    authProvider: 'email',
    avatarUrl: buildAvatarUrl(record.fullName),
    token: `session_${Date.now()}`,
    loginTime: String(Date.now()),
  };
}

export async function verifyLocalAccount(identifier, password) {
  const acc = findLocalAccount(identifier);
  if (!acc) throw new Error('Account not found.');
  if (String(acc.email || '').trim().toLowerCase() === 'officer@lokify.in') {
    throw new Error('Use the official admin credentials to sign in.');
  }
  const expected = await sha256Hex(`${acc.salt}:${password}`);
  if (expected !== acc.passwordHash) {
    throw new Error('Incorrect password. Please try again or reset via Forgot Password?');
  }
  const name = acc.fullName || acc.username;
  return {
    id: acc.id,
    name,
    email: acc.email,
    role: 'citizen',
    authProvider: 'email',
    avatarUrl: buildAvatarUrl(name),
    token: `session_${Date.now()}`,
    loginTime: String(Date.now()),
  };
}

export async function updateLocalPassword(identifier, newPassword) {
  const clean = String(identifier || '').trim().toLowerCase();
  const list = readJson('registered_accounts', []);
  const idx = list.findIndex(
    (a) => a.username?.toLowerCase() === clean || a.email?.toLowerCase() === clean
  );
  if (idx < 0) throw new Error(`No registered account found for "${identifier}".`);
  const salt = Math.random().toString(36).slice(2, 18);
  const passwordHash = await sha256Hex(`${salt}:${newPassword}`);
  const next = [...list];
  next[idx] = { ...next[idx], salt, passwordHash };
  writeJson('registered_accounts', next);
  return next[idx].email || next[idx].username;
}
