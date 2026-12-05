export function extractLocality(address, fallbackLat, fallbackLng) {
  if (!address || !String(address).trim()) {
    if (fallbackLat != null && fallbackLng != null) {
      return `Near ${Number(fallbackLat).toFixed(3)}, ${Number(fallbackLng).toFixed(3)}`;
    }
    return 'Current Location';
  }
  const trimmed = String(address).trim();
  if (trimmed.length < 35 && !/^\d/.test(trimmed) && !trimmed.includes('+')) {
    return trimmed;
  }
  const filtered = trimmed
    .split(',')
    .map((p) => p.trim())
    .filter(
      (part) =>
        part &&
        !/^\d+([-/]\d+)*[a-zA-Z]?$/.test(part) &&
        !/^\d{5,6}$/.test(part) &&
        !/^[A-Z0-9]{4,8}\+[A-Z0-9]{2,4}/.test(part) &&
        part.toLowerCase() !== 'unnamed road' &&
        part.toLowerCase() !== 'india'
    );
  if (filtered.length >= 2) return `${filtered[0]}, ${filtered[1]}`;
  if (filtered.length === 1) return filtered[0];
  if (fallbackLat != null && fallbackLng != null) {
    return `Near ${Number(fallbackLat).toFixed(3)}, ${Number(fallbackLng).toFixed(3)}`;
  }
  return 'Current Location';
}

export async function reverseGeocode(lat, lng) {
  try {
    const res = await fetch(
      `https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=${lat}&longitude=${lng}&localityLanguage=en`
    );
    if (res.ok) {
      const json = await res.json();
      const sub = json.locality || '';
      const city = json.city || json.principalSubdivision || '';
      const locality =
        sub && city && sub !== city ? `${sub}, ${city}` : sub || city || '';
      if (locality) {
        return {
          locality,
          fullAddress: [sub, json.city, json.principalSubdivision].filter(Boolean).join(', '),
        };
      }
    }
  } catch {
    // Fall through to Nominatim
  }

  try {
    const res = await fetch(
      `https://nominatim.openstreetmap.org/reverse?lat=${lat}&lon=${lng}&format=json`
    );
    if (res.ok) {
      const json = await res.json();
      if (json.display_name) {
        return {
          locality: extractLocality(json.display_name, lat, lng),
          fullAddress: json.display_name,
        };
      }
    }
  } catch {
    // Ignore
  }

  return {
    locality: `Near ${Number(lat).toFixed(3)}, ${Number(lng).toFixed(3)}`,
    fullAddress: `GPS: ${Number(lat).toFixed(5)}, ${Number(lng).toFixed(5)}`,
  };
}

export async function acquireBrowserLocation() {
  if (!('geolocation' in navigator)) {
    throw new Error('Geolocation not supported in this browser.');
  }
  const pos = await new Promise((resolve, reject) => {
    navigator.geolocation.getCurrentPosition(resolve, reject, {
      enableHighAccuracy: true,
      timeout: 8000,
      maximumAge: 45000,
    });
  });
  const lat = pos.coords.latitude;
  const lng = pos.coords.longitude;
  const geo = await reverseGeocode(lat, lng);
  return {
    latitude: lat,
    longitude: lng,
    locality: geo.locality,
    fullAddress: geo.fullAddress,
  };
}
