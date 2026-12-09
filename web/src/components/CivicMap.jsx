import React, { useEffect, useRef, useState } from 'react';
import L from 'leaflet';
import {
  Compass,
  Layers,
  Crosshair,
  Plus,
  Minus,
  ThumbsUp,
  MapPin,
  X,
  ChevronRight,
} from 'lucide-react';
import {
  MAP_LAYERS,
  getCategoryName,
  getCategoryIllustrationUrl,
  getStatusBadgeClasses,
  formatIssueId,
} from '../lib/civic';
import { StatusBadge, PriorityBadge } from './CommonUI';

function attachTileLayers(map, layerType) {
  const created = [];

  if (layerType === 'satellite' || layerType === 'hybrid') {
    const sat = L.tileLayer(
      'https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}',
      { maxZoom: 19, attribution: 'Esri World Imagery' },
    ).addTo(map);
    created.push(sat);

    if (layerType === 'hybrid') {
      const roads = L.tileLayer(
        'https://services.arcgisonline.com/ArcGIS/rest/services/Reference/World_Transportation/MapServer/tile/{z}/{y}/{x}',
        { maxZoom: 19, opacity: 0.85 },
      ).addTo(map);
      const labels = L.tileLayer(
        'https://services.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/{z}/{y}/{x}',
        { maxZoom: 19 },
      ).addTo(map);
      created.push(roads, labels);
    }
  } else if (layerType === 'terrain') {
    const topo = L.tileLayer(
      'https://server.arcgisonline.com/ArcGIS/rest/services/World_Topo_Map/MapServer/tile/{z}/{y}/{x}',
      { maxZoom: 19, attribution: 'Esri World Topo' },
    ).addTo(map);
    created.push(topo);
  } else {
    const osm = L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; OpenStreetMap contributors',
    }).addTo(map);
    created.push(osm);
  }

  return created;
}

function buildStatusPinIcon(status, selected = false) {
  const { pinHex } = getStatusBadgeClasses(status);
  const scale = selected ? 1.2 : 1;
  const ring = selected ? '#FFFFFF' : '#FFFFFF';
  const html = `
    <div style="transform: scale(${scale}); transition: transform 150ms ease; filter: drop-shadow(0 3px 6px rgba(0,0,0,0.35));">
      <svg width="30" height="38" viewBox="0 0 30 38" fill="none" xmlns="http://www.w3.org/2000/svg">
        <path d="M15 1C7.82 1 2 6.82 2 14C2 23.2 15 36.5 15 36.5C15 36.5 28 23.2 28 14C28 6.82 22.18 1 15 1Z" fill="${pinHex}" stroke="${ring}" stroke-width="2.5"/>
        <circle cx="15" cy="14" r="5" fill="#FFFFFF"/>
      </svg>
    </div>
  `;
  return L.divIcon({
    html,
    className: '',
    iconSize: [30, 38],
    iconAnchor: [15, 36],
  });
}

function buildUserDotIcon() {
  const html = `
    <div style="position: relative; width: 22px; height: 22px; display:flex; align-items:center; justify-content:center;">
      <span style="position:absolute; inset:0; border-radius:9999px; background:rgba(14,165,233,0.35); animation: ping 1.8s cubic-bezier(0,0,0.2,1) infinite;"></span>
      <span style="width:13px; height:13px; border-radius:9999px; background:#0077B6; border:2.5px solid #FFFFFF; box-shadow: 0 2px 6px rgba(0,0,0,0.4);"></span>
    </div>
  `;
  return L.divIcon({
    html,
    className: '',
    iconSize: [22, 22],
    iconAnchor: [11, 11],
  });
}

/**
 * Full-screen interactive civic map powered by Leaflet + Esri/OSM map layers.
 */
export default function CivicMap({
  issues,
  addresses,
  userLat,
  userLng,
  mapLayer,
  onChangeMapLayer,
  onSelectIssue,
  onRefreshLocation,
  upvotedIds,
  onToggleUpvote,
  compactHeight = false,
}) {
  const mapContainerRef = useRef(null);
  const mapRef = useRef(null);
  const tileLayersRef = useRef([]);
  const markersLayerRef = useRef(null);
  const userMarkerRef = useRef(null);

  const [layerMenuOpen, setLayerMenuOpen] = useState(false);
  const [selectedIssueId, setSelectedIssueId] = useState(null);

  const selectedIssue =
    issues.find((item) => String(item.id) === String(selectedIssueId)) || null;

  // Initialize Leaflet instance once
  useEffect(() => {
    if (!mapContainerRef.current || mapRef.current) return;

    const initialLat = userLat || 12.9716;
    const initialLng = userLng || 77.5946;

    const map = L.map(mapContainerRef.current, {
      center: [initialLat, initialLng],
      zoom: 13,
      zoomControl: false,
      attributionControl: true,
    });

    mapRef.current = map;
    markersLayerRef.current = L.layerGroup().addTo(map);
    tileLayersRef.current = attachTileLayers(map, mapLayer || 'hybrid');

    // Keep container layout synced cleanly
    setTimeout(() => {
      map.invalidateSize();
    }, 150);

    return () => {
      map.remove();
      mapRef.current = null;
      tileLayersRef.current = [];
      markersLayerRef.current = null;
      userMarkerRef.current = null;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // Switch tile layers whenever mapLayer changes
  useEffect(() => {
    const map = mapRef.current;
    if (!map) return;

    tileLayersRef.current.forEach((layer) => {
      try {
        map.removeLayer(layer);
      } catch {
        // ignore
      }
    });
    tileLayersRef.current = attachTileLayers(map, mapLayer || 'hybrid');
  }, [mapLayer]);

  // Update blue user GPS dot
  useEffect(() => {
    const map = mapRef.current;
    if (!map || userLat == null || userLng == null) return;

    if (userMarkerRef.current) {
      userMarkerRef.current.setLatLng([userLat, userLng]);
    } else {
      userMarkerRef.current = L.marker([userLat, userLng], {
        icon: buildUserDotIcon(),
        zIndexOffset: 500,
      })
        .bindTooltip('Your Location', { direction: 'top' })
        .addTo(map);
    }
  }, [userLat, userLng]);

  // Render issue markers
  useEffect(() => {
    const group = markersLayerRef.current;
    const map = mapRef.current;
    if (!group || !map) return;

    group.clearLayers();
    issues.forEach((issue) => {
      if (!Number.isFinite(issue.latitude) || !Number.isFinite(issue.longitude)) return;
      const isSelected = String(issue.id) === String(selectedIssueId);
      const marker = L.marker([issue.latitude, issue.longitude], {
        icon: buildStatusPinIcon(issue.status, isSelected),
        zIndexOffset: isSelected ? 400 : 100,
      });
      marker.on('click', () => {
        setSelectedIssueId(issue.id);
        map.panTo([issue.latitude, issue.longitude], { animate: true });
      });
      marker.addTo(group);
    });
  }, [issues, selectedIssueId]);

  const handleRecenterGps = () => {
    const map = mapRef.current;
    onRefreshLocation?.();
    if (map && userLat != null && userLng != null) {
      map.setView([userLat, userLng], 15, { animate: true });
    }
  };

  const handleResetNorth = () => {
    const map = mapRef.current;
    if (!map) return;
    if (userLat != null && userLng != null) {
      map.setView([userLat, userLng], 13, { animate: true });
    } else {
      map.setView([12.9716, 77.5946], 12, { animate: true });
    }
  };

  const selectedAddress =
    selectedIssue &&
    (addresses[selectedIssue.id] ||
      `${selectedIssue.latitude?.toFixed(4)}, ${selectedIssue.longitude?.toFixed(4)}`);

  return (
    <div
      className={`relative w-full overflow-hidden rounded-3xl border border-slate-200 dark:border-neutral-800 shadow-lg bg-slate-900 dark:bg-black ${
        compactHeight ? 'h-[480px] sm:h-[580px]' : 'h-[calc(100vh-145px)] min-h-[480px]'
      }`}
    >
      {/* Leaflet Canvas */}
      <div ref={mapContainerRef} className="w-full h-full z-0" />

      {/* Top Left Status Legend Pill */}
      <div className="absolute top-3 left-3 z-[400] hidden sm:flex items-center gap-3 px-3.5 py-2 rounded-2xl bg-white/95 dark:bg-[#141414]/95 backdrop-blur-md shadow-md border border-slate-200/80 dark:border-neutral-800 text-[11px] font-semibold text-slate-700 dark:text-neutral-200">
        <span className="flex items-center gap-1.5">
          <span className="w-2.5 h-2.5 rounded-full bg-rose-500" /> Open
        </span>
        <span className="flex items-center gap-1.5">
          <span className="w-2.5 h-2.5 rounded-full bg-amber-500" /> Under Review
        </span>
        <span className="flex items-center gap-1.5">
          <span className="w-2.5 h-2.5 rounded-full bg-sky-500" /> In Progress
        </span>
        <span className="flex items-center gap-1.5">
          <span className="w-2.5 h-2.5 rounded-full bg-emerald-500" /> Fixed
        </span>
      </div>

      {/* Right-side Map Controls matching Android Map UI */}
      <div className="absolute top-3 right-3 z-[400] flex flex-col gap-2">
        <button
          type="button"
          onClick={handleResetNorth}
          title="Center on Bengaluru / GPS"
          className="w-11 h-11 rounded-2xl bg-white/95 dark:bg-[#141414]/95 backdrop-blur-md shadow-md border border-slate-200 dark:border-neutral-800 flex items-center justify-center text-slate-700 dark:text-neutral-200 hover:text-[#0077B6] transition-colors"
        >
          <Compass className="w-5 h-5" />
        </button>

        <button
          type="button"
          onClick={() => setLayerMenuOpen((v) => !v)}
          title="Map Layers"
          className={`w-11 h-11 rounded-2xl backdrop-blur-md shadow-md border flex items-center justify-center transition-colors ${
            layerMenuOpen
              ? 'bg-[#0077B6] text-white border-[#0077B6]'
              : 'bg-white/95 dark:bg-[#141414]/95 text-slate-700 dark:text-neutral-200 border-slate-200 dark:border-neutral-800 hover:text-[#0077B6]'
          }`}
        >
          <Layers className="w-5 h-5" />
        </button>

        <button
          type="button"
          onClick={handleRecenterGps}
          title="My Location"
          className="w-11 h-11 rounded-2xl bg-white/95 dark:bg-[#141414]/95 backdrop-blur-md shadow-md border border-slate-200 dark:border-neutral-800 flex items-center justify-center text-[#0077B6] dark:text-[#38BDF8] hover:bg-sky-50 dark:hover:bg-[#222222] transition-colors"
        >
          <Crosshair className="w-5 h-5" />
        </button>

        <div className="flex flex-col rounded-2xl overflow-hidden bg-white/95 dark:bg-[#141414]/95 backdrop-blur-md shadow-md border border-slate-200 dark:border-neutral-800">
          <button
            type="button"
            onClick={() => mapRef.current?.zoomIn()}
            title="Zoom in"
            className="w-11 h-10 flex items-center justify-center text-slate-700 dark:text-neutral-200 hover:bg-slate-100 dark:hover:bg-[#222222] border-b border-slate-200/70 dark:border-neutral-800"
          >
            <Plus className="w-4 h-4" />
          </button>
          <button
            type="button"
            onClick={() => mapRef.current?.zoomOut()}
            title="Zoom out"
            className="w-11 h-10 flex items-center justify-center text-slate-700 dark:text-neutral-200 hover:bg-slate-100 dark:hover:bg-[#222222]"
          >
            <Minus className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Layer Switcher Drawer */}
      {layerMenuOpen && (
        <div className="absolute top-3 right-16 z-[410] w-64 rounded-2xl bg-white/98 dark:bg-[#141414]/98 backdrop-blur-md shadow-2xl border border-slate-200 dark:border-neutral-800 p-3 space-y-1.5">
          <div className="flex items-center justify-between px-1 pb-1 border-b border-slate-100 dark:border-neutral-800">
            <span className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-neutral-400">
              Map Style
            </span>
            <button
              type="button"
              onClick={() => setLayerMenuOpen(false)}
              className="text-slate-400 hover:text-slate-600 dark:hover:text-white"
            >
              <X className="w-3.5 h-3.5" />
            </button>
          </div>
          {MAP_LAYERS.map((layer) => {
            const active = mapLayer === layer.id;
            return (
              <button
                key={layer.id}
                type="button"
                onClick={() => {
                  onChangeMapLayer(layer.id);
                  setLayerMenuOpen(false);
                }}
                className={`w-full text-left px-3 py-2 rounded-xl border transition-all ${
                  active
                    ? 'bg-sky-50 dark:bg-sky-900/30 border-[#0077B6] text-[#0077B6] dark:text-sky-300'
                    : 'border-transparent hover:bg-slate-50 dark:hover:bg-[#222222] text-slate-700 dark:text-neutral-200'
                }`}
              >
                <div className="flex items-center justify-between">
                  <span className="text-xs font-bold">{layer.displayName}</span>
                  <span className="text-[10px] font-semibold opacity-75">{layer.badge}</span>
                </div>
                <p className="text-[11px] opacity-70 truncate">{layer.subtitle}</p>
              </button>
            );
          })}
        </div>
      )}

      {/* Selected Issue Floating Preview Card */}
      {selectedIssue && (
        <div className="absolute bottom-3 left-3 right-3 sm:left-4 sm:right-auto sm:w-[390px] z-[400] bg-white/95 dark:bg-[#141414]/95 backdrop-blur-md rounded-2xl shadow-2xl border border-slate-200 dark:border-neutral-800 p-3.5">
          <div className="flex items-start gap-3">
            <img
              src={
                selectedIssue.photoUrl ||
                getCategoryIllustrationUrl(selectedIssue.categoryId)
              }
              alt={selectedIssue.title}
              className="w-20 h-20 rounded-xl object-cover shrink-0 bg-slate-100 dark:bg-neutral-900"
            />
            <div className="flex-1 min-w-0">
              <div className="flex items-center justify-between gap-2">
                <span className="text-[10px] font-bold uppercase tracking-wider text-[#0077B6] dark:text-[#38BDF8]">
                  {formatIssueId(selectedIssue.id)} • {getCategoryName(selectedIssue.categoryId)}
                </span>
                <button
                  type="button"
                  onClick={() => setSelectedIssueId(null)}
                  className="p-0.5 rounded-full text-slate-400 hover:text-slate-700 dark:hover:text-white"
                >
                  <X className="w-4 h-4" />
                </button>
              </div>
              <h4 className="text-sm font-bold text-slate-900 dark:text-white truncate mt-0.5">
                {selectedIssue.title}
              </h4>
              <p className="text-xs text-slate-500 dark:text-neutral-400 flex items-center gap-1 truncate mt-0.5">
                <MapPin className="w-3 h-3 text-[#0077B6] shrink-0" />
                <span className="truncate">{selectedAddress}</span>
              </p>
              <div className="flex items-center gap-2 mt-2">
                <StatusBadge status={selectedIssue.status} />
                <PriorityBadge priority={selectedIssue.priority} />
              </div>
            </div>
          </div>

          <div className="flex items-center justify-between gap-2 mt-3 pt-2.5 border-t border-slate-100 dark:border-neutral-800">
            <button
              type="button"
              onClick={() => onToggleUpvote?.(selectedIssue)}
              className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full text-xs font-bold transition-colors ${
                upvotedIds?.has(selectedIssue.id)
                  ? 'bg-[#0077B6] text-white'
                  : 'bg-slate-100 dark:bg-[#222222] text-slate-700 dark:text-neutral-200 hover:bg-sky-50'
              }`}
            >
              <ThumbsUp className="w-3.5 h-3.5" />
              <span>{selectedIssue.upvotes}</span>
            </button>

            <button
              type="button"
              onClick={() => onSelectIssue(selectedIssue)}
              className="inline-flex items-center gap-1 px-4 py-1.5 rounded-full bg-[#0077B6] hover:bg-[#005F92] text-white text-xs font-bold transition-colors"
            >
              <span>Inspect Issue</span>
              <ChevronRight className="w-3.5 h-3.5" />
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

/**
 * Reusable interactive mini-map for picking report coordinates or previewing detail location.
 */
export function MiniLeafletMap({
  latitude,
  longitude,
  interactive = false,
  onLocationChange,
  heightClass = 'h-48',
}) {
  const containerRef = useRef(null);
  const mapRef = useRef(null);
  const markerRef = useRef(null);

  useEffect(() => {
    if (!containerRef.current || mapRef.current) return;
    const lat = Number.isFinite(latitude) ? latitude : 12.9716;
    const lng = Number.isFinite(longitude) ? longitude : 77.5946;

    const map = L.map(containerRef.current, {
      center: [lat, lng],
      zoom: 15,
      zoomControl: false,
      attributionControl: false,
      dragging: interactive,
      scrollWheelZoom: interactive,
    });

    attachTileLayers(map, 'hybrid');

    const marker = L.marker([lat, lng], {
      draggable: interactive,
      icon: buildStatusPinIcon(interactive ? 'Open' : 'In Progress', true),
    }).addTo(map);

    if (interactive) {
      map.on('click', (e) => {
        const nextLat = e.latlng.lat;
        const nextLng = e.latlng.lng;
        marker.setLatLng([nextLat, nextLng]);
        onLocationChange?.(nextLat, nextLng);
      });
      marker.on('dragend', () => {
        const pos = marker.getLatLng();
        onLocationChange?.(pos.lat, pos.lng);
      });
    }

    mapRef.current = map;
    markerRef.current = marker;

    setTimeout(() => map.invalidateSize(), 180);

    return () => {
      map.remove();
      mapRef.current = null;
      markerRef.current = null;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => {
    const map = mapRef.current;
    const marker = markerRef.current;
    if (!map || !marker || !Number.isFinite(latitude) || !Number.isFinite(longitude)) return;
    marker.setLatLng([latitude, longitude]);
    map.setView([latitude, longitude], map.getZoom(), { animate: true });
  }, [latitude, longitude]);

  return (
    <div
      ref={containerRef}
      className={`w-full ${heightClass} rounded-2xl overflow-hidden border border-slate-200 dark:border-neutral-800 z-0`}
    />
  );
}
