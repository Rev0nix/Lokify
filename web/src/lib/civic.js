export const CIVIC_CATEGORIES = [
  { id: 1, label: 'Pothole' },
  { id: 2, label: 'Streetlight' },
  { id: 3, label: 'Garbage' },
  { id: 4, label: 'Water & Sewage' },
  { id: 5, label: 'Drainage' },
  { id: 6, label: 'Road Damage' },
  { id: 7, label: 'Public Safety' },
  { id: 8, label: 'Other' },
];

export const MAP_LAYERS = [
  { id: 'satellite', displayName: 'Satellite', subtitle: 'High-res aerial imagery', badge: 'SATELLITE' },
  { id: 'hybrid', displayName: 'Hybrid', subtitle: 'Satellite with street labels', badge: 'HYBRID' },
  { id: 'standard', displayName: 'Standard Map', subtitle: 'Streets, localities & places', badge: 'OSM' },
  { id: 'terrain', displayName: 'Terrain', subtitle: 'Topography & elevation contours', badge: 'TERRAIN' },
];

export function calculateDistanceMeters(lat1, lon1, lat2, lon2) {
  const R = 6371000.0;
  const toRad = (deg) => (deg * Math.PI) / 180.0;
  const dLat = toRad(lat2 - lat1);
  const dLon = toRad(lon2 - lon1);
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLon / 2) ** 2;
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return R * c;
}

export function isDuplicateLocation(lat1, lon1, lat2, lon2, thresholdMeters = 100.0) {
  return calculateDistanceMeters(lat1, lon1, lat2, lon2) <= thresholdMeters;
}

export function mapToDbCategoryId(catId) {
  if (catId === 6) return 1;
  if (catId === 7) return 2;
  if (catId === 8) return 3;
  if (catId === 5) return 4;
  return catId >= 1 && catId <= 4 ? catId : 1;
}

const CATEGORY_TAG_REGEX = /\s*\[cat:(\d+)]\s*$/;

export function encodeCategoryFallbackDescription(description, categoryId) {
  const clean = String(description || '').trim().replace(CATEGORY_TAG_REGEX, '').trim();
  const num = Number(categoryId);
  if (num < 5 || num > 8) return clean;
  return clean ? `${clean}\n[cat:${num}]` : `[cat:${num}]`;
}

export function extractCategoryAndCleanDescription(rawDescription, dbCategoryId) {
  const raw = String(rawDescription || '');
  const match = raw.match(CATEGORY_TAG_REGEX);
  if (match) {
    const parsed = Number(match[1]);
    const cleaned = raw.replace(CATEGORY_TAG_REGEX, '').trim();
    if (parsed >= 1 && parsed <= 8) {
      return { categoryId: parsed, description: cleaned };
    }
  }
  return { categoryId: Number(dbCategoryId || 1), description: raw };
}

export function getCategoryName(categoryId) {
  return CIVIC_CATEGORIES.find((c) => c.id === Number(categoryId))?.label || 'Municipal Issue';
}

export function getCategoryIllustrationUrl(categoryId) {
  switch (Number(categoryId)) {
    case 1:
      return 'https://images.unsplash.com/photo-1515162816999-a0c47dc192f7?auto=format&fit=crop&w=800&q=80';
    case 2:
      return 'https://images.unsplash.com/photo-1509198397868-475647b2a1e5?auto=format&fit=crop&w=800&q=80';
    case 3:
      return 'https://images.unsplash.com/photo-1611284446314-60a58ac0deb9?auto=format&fit=crop&w=800&q=80';
    case 4:
    case 5:
      return 'https://images.unsplash.com/photo-1541888946425-d0fbb18086f6?auto=format&fit=crop&w=800&q=80';
    case 6:
      return 'https://images.unsplash.com/photo-1578328819058-b69f3a3b0f6b?auto=format&fit=crop&w=800&q=80';
    default:
      return 'https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?auto=format&fit=crop&w=800&q=80';
  }
}

export function formatIssueId(rawId) {
  if (!rawId) return 'LK-0001';
  const str = String(rawId);
  const digits = str.replace(/\D/g, '');
  if (!digits) return `LK-${str.slice(0, 4).toUpperCase()}`;
  const numVal = Number(digits);
  if (!Number.isFinite(numVal)) return `LK-${str.slice(0, 4).toUpperCase()}`;
  return numVal < 1000 ? `LK-${2400 + numVal}` : `LK-${numVal}`;
}

export function analyzePriority(title, description) {
  const text = `${title} ${description}`.toLowerCase();
  if (['danger', 'accident', 'burst', 'severe', 'live wire', 'overflow'].some((k) => text.includes(k))) {
    return 'Critical';
  }
  if (['broken', 'damaged', 'leak', 'dark'].some((k) => text.includes(k))) {
    return 'Medium';
  }
  return 'Low';
}

export function formatDisplayNameFromEmail(email) {
  const username = String(email || '').split('@')[0];
  if (!username) return 'Citizen';
  return (
    username
      .split(/[._-]+/)
      .filter(Boolean)
      .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
      .join(' ') || 'Citizen'
  );
}

export function buildAvatarUrl(name) {
  const clean = encodeURIComponent(String(name || 'Citizen').trim().replace(/\s+/g, ' '));
  return `https://ui-avatars.com/api/?name=${clean}&background=0077B6&color=fff&bold=true`;
}

export function stableAccountHashId(seed) {
  let hash = 0;
  const s = String(seed || '').toLowerCase();
  for (let i = 0; i < s.length; i += 1) {
    hash = (hash * 31 + s.charCodeAt(i)) | 0;
  }
  return `g_${Math.abs(hash)}`;
}

export function getRelativeTime(dateInput) {
  if (!dateInput) return 'Recently';
  const ms = Date.parse(dateInput);
  if (Number.isNaN(ms) || ms <= 0) return 'Recently';
  const diffMin = Math.floor((Date.now() - ms) / 60000);
  if (diffMin < 1) return 'Just now';
  if (diffMin < 60) return `${diffMin}m ago`;
  const diffH = Math.floor(diffMin / 60);
  if (diffH < 24) return `${diffH}h ago`;
  const diffD = Math.floor(diffH / 24);
  if (diffD < 30) return `${diffD}d ago`;
  return new Date(ms).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
}

export function getStatusBadgeClasses(status) {
  switch (status) {
    case 'Resolved':
      return {
        label: 'Resolved',
        pinHex: '#20B486',
        badgeCls:
          'bg-[#EAF9F4] text-[#13805D] border-[#B9EAD9] dark:bg-[#132D28] dark:text-[#4CE0B1] dark:border-[#225449]',
        dotCls: 'bg-[#20B486]',
      };
    case 'In Progress':
      return {
        label: 'In Progress',
        pinHex: '#EAB64B',
        badgeCls:
          'bg-[#FDF6E6] text-[#A47210] border-[#F5DFA9] dark:bg-[#2B2417] dark:text-[#F7CE76] dark:border-[#564723]',
        dotCls: 'bg-[#EAB64B]',
      };
    case 'Acknowledged':
      return {
        label: 'Acknowledged',
        pinHex: '#0077B6',
        badgeCls:
          'bg-[#E6F4FA] text-[#0077B6] border-[#B6E0F5] dark:bg-[#132A46] dark:text-[#0EA5E9] dark:border-[#234B75]',
        dotCls: 'bg-[#0077B6] dark:bg-[#0EA5E9]',
      };
    case 'Reopened':
      return {
        label: 'Reopened',
        pinHex: '#E56A73',
        badgeCls:
          'bg-[#FDF0F1] text-[#B93843] border-[#F5C9CC] dark:bg-[#2E1B20] dark:text-[#FF8F97] dark:border-[#5A2E37]',
        dotCls: 'bg-[#E56A73]',
      };
    default:
      return {
        label: 'Open',
        pinHex: '#64748B',
        badgeCls:
          'bg-[#EDF3F8] text-[#64748B] border-[#E2E8F0] dark:bg-[#111C33] dark:text-[#94A3B8] dark:border-[#233354]',
        dotCls: 'bg-[#64748B]',
      };
  }
}
