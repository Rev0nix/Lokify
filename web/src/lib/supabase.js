import { createClient } from '@supabase/supabase-js';
import emailjs from '@emailjs/browser';
import {
  buildAvatarUrl,
  encodeCategoryFallbackDescription,
  extractCategoryAndCleanDescription,
  formatDisplayNameFromEmail,
  mapToDbCategoryId,
} from './civic';

const supabaseUrl = (import.meta.env.VITE_SUPABASE_URL || '').trim().replace(/\/+$/, '');
const supabaseAnonKey = (import.meta.env.VITE_SUPABASE_ANON_KEY || '').trim();

export const isSupabaseConfigured = Boolean(
  supabaseUrl.startsWith('http') &&
    supabaseAnonKey &&
    !supabaseAnonKey.includes('your-supabase')
);

export const supabase = isSupabaseConfigured
  ? createClient(supabaseUrl, supabaseAnonKey)
  : null;

function parseLocationPoint(row) {
  let lat = typeof row.latitude === 'number' ? row.latitude : null;
  let lng = typeof row.longitude === 'number' ? row.longitude : null;
  const rawLoc = row.location;
  let locString = null;

  if (rawLoc && typeof rawLoc === 'object') {
    if (Array.isArray(rawLoc.coordinates) && rawLoc.coordinates.length >= 2) {
      lng = Number(rawLoc.coordinates[0]);
      lat = Number(rawLoc.coordinates[1]);
    } else if (typeof rawLoc.lat === 'number' && typeof rawLoc.lng === 'number') {
      lat = rawLoc.lat;
      lng = rawLoc.lng;
    }
    locString = JSON.stringify(rawLoc);
  } else if (rawLoc) {
    locString = String(rawLoc);
  }

  if ((lat == null || lng == null) && locString) {
    const match = locString.match(/POINT\s*\(\s*([-\d.]+)\s+([-\d.]+)\s*\)/i);
    if (match) {
      lng = parseFloat(match[1]);
      lat = parseFloat(match[2]);
    } else if (locString.includes(',')) {
      const parts = locString.split(',');
      if (parts.length === 2) {
        const p1 = parseFloat(parts[0]);
        const p2 = parseFloat(parts[1]);
        if (!Number.isNaN(p1) && !Number.isNaN(p2)) {
          lat = p1;
          lng = p2;
        }
      }
    }
  }

  const { categoryId: resolvedCategoryId, description: cleanDescription } =
    extractCategoryAndCleanDescription(row.description || '', Number(row.category_id || 1));

  return {
    id: String(row.id || ''),
    title: row.title || 'Civic Issue',
    description: cleanDescription,
    categoryId: resolvedCategoryId,
    status: row.status || 'Submitted',
    priority: row.priority || 'Low',
    photoUrl: row.photo_url || null,
    userEmail: row.user_email || null,
    deviceId: row.device_id || null,
    upvotes: Number(row.upvotes || 0),
    latitude: Number.isFinite(lat) ? lat : null,
    longitude: Number.isFinite(lng) ? lng : null,
    locationRaw: locString,
    createdAt: row.created_at || null,
  };
}

export async function fetchIssues() {
  if (!supabase) return [];
  const { data, error } = await supabase
    .from('issues')
    .select('*')
    .order('created_at', { ascending: false });
  if (error) throw new Error(error.message);
  return (data || []).map(parseLocationPoint);
}

export async function compressImageFile(file) {
  if (!file) return null;
  const img = await new Promise((resolve, reject) => {
    const image = new Image();
    const url = URL.createObjectURL(file);
    image.onload = () => {
      URL.revokeObjectURL(url);
      resolve(image);
    };
    image.onerror = (err) => {
      URL.revokeObjectURL(url);
      reject(err);
    };
    image.src = url;
  });

  const maxDim = 1200;
  const scale = Math.min(maxDim / img.width, maxDim / img.height, 1);
  const w = Math.max(1, Math.round(img.width * scale));
  const h = Math.max(1, Math.round(img.height * scale));
  const canvas = document.createElement('canvas');
  canvas.width = w;
  canvas.height = h;
  const ctx = canvas.getContext('2d');
  ctx.drawImage(img, 0, 0, w, h);

  return new Promise((resolve) => {
    canvas.toBlob((blob) => resolve(blob || file), 'image/jpeg', 0.76);
  });
}

export async function uploadIssuePhoto(file) {
  if (!supabase || !file) return null;
  try {
    const blob = await compressImageFile(file);
    const filePath = `lokify_${Date.now()}.jpg`;
    const { error } = await supabase.storage
      .from('issue-photos')
      .upload(filePath, blob, { contentType: 'image/jpeg', upsert: true });
    if (error) return null;
    const { data } = supabase.storage.from('issue-photos').getPublicUrl(filePath);
    return data?.publicUrl || null;
  } catch {
    return null;
  }
}

export async function createIssue({
  title,
  description,
  categoryId,
  userEmail,
  photoUrl,
  latitude,
  longitude,
  deviceId,
  priority,
}) {
  if (!supabase) throw new Error('Supabase is not configured in environment.');
  const pointLocation = `POINT(${longitude} ${latitude})`;
  const safeCategoryId = Number(categoryId) >= 1 && Number(categoryId) <= 8 ? Number(categoryId) : 1;

  const buildPayload = (catId, descText) => ({
    title,
    user_email: userEmail,
    description: descText,
    photo_url: photoUrl || null,
    location: pointLocation,
    category_id: catId,
    status: 'Submitted',
    device_id: deviceId,
    upvotes: 0,
    priority,
  });

  const { error } = await supabase.from('issues').insert(buildPayload(safeCategoryId, description));
  if (error) {
    if (error.message?.includes('issues_category_id_fkey') || error.code === '23503') {
      const taggedDesc = encodeCategoryFallbackDescription(description, safeCategoryId);
      const fallbackCat = mapToDbCategoryId(safeCategoryId);
      const retry = await supabase.from('issues').insert(buildPayload(fallbackCat, taggedDesc));
      if (retry.error) {
        if ((retry.error.message?.includes('issues_category_id_fkey') || retry.error.code === '23503') && fallbackCat !== 1) {
          const rootRetry = await supabase.from('issues').insert(buildPayload(1, taggedDesc));
          if (rootRetry.error) throw new Error(rootRetry.error.message);
          return;
        }
        throw new Error(retry.error.message);
      }
      return;
    }
    throw new Error(error.message);
  }
}

export async function upvoteIssue(issueId, newVotes) {
  if (!supabase) return;
  const { error } = await supabase.from('issues').update({ upvotes: newVotes }).eq('id', issueId);
  if (error) throw new Error(error.message);
}

export async function updateIssueStatus(issueId, newStatus) {
  if (!supabase) throw new Error('Supabase not configured');
  const { error } = await supabase.from('issues').update({ status: newStatus }).eq('id', issueId);
  if (error) throw new Error(error.message);
}

export async function deleteIssue(issueId) {
  if (!supabase) throw new Error('Supabase not configured');
  const { error } = await supabase.from('issues').delete().eq('id', issueId);
  if (error) throw new Error(error.message);
}

export async function sendResolutionEmail(userEmail, issueTitle, status) {
  try {
    await emailjs.send(
      'service_7v8m16b',
      'template_vtc51wn',
      { email: userEmail, issue_title: issueTitle, status },
      'hIQcr3HDUS9AFupsd'
    );
  } catch {
    // Non-blocking notification
  }
}

export async function signInSupabaseEmailPassword(email, password) {
  if (!supabase) throw new Error('Backend not configured');
  const { data, error } = await supabase.auth.signInWithPassword({
    email: email.trim().toLowerCase(),
    password,
  });
  if (error || !data?.user) throw new Error(error?.message || 'Invalid login credentials.');
  const u = data.user;
  const mail = (u.email || email).trim().toLowerCase();
  const name = u.user_metadata?.full_name || u.user_metadata?.username || formatDisplayNameFromEmail(mail);
  const role = 'citizen';
  return {
    id: u.id,
    name,
    email: mail,
    role,
    authProvider: 'email',
    avatarUrl: buildAvatarUrl(name),
    token: data.session?.access_token || `session_${Date.now()}`,
    loginTime: String(Date.now()),
  };
}

export async function signUpSupabaseEmailPassword({ email, password, fullName, username }) {
  if (!supabase) return null;
  const { data, error } = await supabase.auth.signUp({
    email: email.trim().toLowerCase(),
    password,
    options: {
      data: {
        full_name: fullName.trim() || username.trim(),
        username: username.trim(),
      },
    },
  });
  if (error) return null;
  if (data?.session && data?.user) {
    const mail = (data.user.email || email).trim().toLowerCase();
    const name = fullName.trim() || username.trim();
    return {
      id: data.user.id,
      name,
      email: mail,
      role: 'citizen',
      authProvider: 'email',
      avatarUrl: buildAvatarUrl(name),
      token: data.session.access_token,
      loginTime: String(Date.now()),
    };
  }
  return null;
}

export async function sendSupabasePasswordReset(email) {
  if (!supabase) return false;
  const { error } = await supabase.auth.resetPasswordForEmail(email.trim().toLowerCase());
  return !error;
}
