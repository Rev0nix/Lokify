import React, { useEffect, useMemo, useState } from 'react';
import {
  X,
  Camera,
  Image as ImageIcon,
  Crosshair,
  AlertTriangle,
  Sparkles,
  CheckCircle2,
  MapPin,
} from 'lucide-react';
import {
  CIVIC_CATEGORIES,
  analyzePriority,
  isDuplicateLocation,
  calculateDistanceMeters,
  formatIssueId,
} from '../lib/civic';
import { acquireBrowserLocation, reverseGeocode } from '../lib/location';
import { uploadIssuePhoto, createIssue } from '../lib/supabase';
import { PriorityBadge } from './CommonUI';
import { MiniLeafletMap } from './CivicMap';

/**
 * Interactive civic hazard reporting modal with camera/file upload, interactive map pin, and duplicate detection.
 */
export default function ReportModal({
  isOpen,
  onClose,
  user,
  deviceId,
  issues,
  defaultLat,
  defaultLng,
  defaultLocality,
  onCreated,
  onSelectExistingIssue,
  onNotify,
}) {
  const [title, setTitle] = useState('');
  const [categoryId, setCategoryId] = useState(1);
  const [description, setDescription] = useState('');
  const [email, setEmail] = useState(user?.email || '');
  const [photoFile, setPhotoFile] = useState(null);
  const [photoPreview, setPhotoPreview] = useState('');
  const [latitude, setLatitude] = useState(defaultLat || 12.9716);
  const [longitude, setLongitude] = useState(defaultLng || 77.5946);
  const [pickedLocality, setPickedLocality] = useState(defaultLocality || 'Bengaluru');
  const [isLocating, setIsLocating] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [ignoreDuplicate, setIgnoreDuplicate] = useState(false);

  useEffect(() => {
    if (!isOpen) return;
    setEmail(user?.email || '');
    setLatitude(defaultLat || 12.9716);
    setLongitude(defaultLng || 77.5946);
    setPickedLocality(defaultLocality || 'Bengaluru');
    setIgnoreDuplicate(false);
  }, [isOpen, user?.email, defaultLat, defaultLng, defaultLocality]);

  useEffect(() => {
    return () => {
      if (photoPreview) URL.revokeObjectURL(photoPreview);
    };
  }, [photoPreview]);

  const predictedPriority = useMemo(
    () => analyzePriority(title, description),
    [title, description],
  );

  const nearbyDuplicate = useMemo(() => {
    if (!Number.isFinite(latitude) || !Number.isFinite(longitude)) return null;
    for (const item of issues) {
      const s = (item.status || '').toLowerCase();
      if (s === 'fixed' || s === 'resolved') continue;
      if (isDuplicateLocation(latitude, longitude, item.latitude, item.longitude, 100)) {
        const dist = Math.round(
          calculateDistanceMeters(latitude, longitude, item.latitude, item.longitude),
        );
        return { issue: item, distance: dist };
      }
    }
    return null;
  }, [issues, latitude, longitude]);

  if (!isOpen) return null;

  const handlePhotoSelect = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (photoPreview) URL.revokeObjectURL(photoPreview);
    setPhotoFile(file);
    setPhotoPreview(URL.createObjectURL(file));
  };

  const handlePinMove = async (nextLat, nextLng) => {
    setLatitude(nextLat);
    setLongitude(nextLng);
    setIgnoreDuplicate(false);
    const geo = await reverseGeocode(nextLat, nextLng);
    setPickedLocality(geo.locality);
  };

  const handleUseMyGps = async () => {
    setIsLocating(true);
    try {
      const gps = await acquireBrowserLocation();
      setLatitude(gps.latitude);
      setLongitude(gps.longitude);
      setPickedLocality(gps.locality);
      onNotify?.(`Pinned GPS location: ${gps.locality}`, 'info');
    } catch {
      onNotify?.('Could not access browser GPS. Drag the map pin manually.', 'warning');
    } finally {
      setIsLocating(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!title.trim()) {
      onNotify?.('Please enter a short issue title.', 'warning');
      return;
    }
    if (nearbyDuplicate && !ignoreDuplicate) {
      onNotify?.('A nearby open report exists within 100m. Review or confirm submit anyway.', 'warning');
      return;
    }

    setIsSubmitting(true);
    try {
      let uploadedUrl = '';
      if (photoFile) {
        uploadedUrl = await uploadIssuePhoto(photoFile);
      }

      const created = await createIssue({
        title: title.trim(),
        description: description.trim(),
        categoryId,
        userEmail: email.trim() || user?.email || 'citizen@bengaluru.in',
        photoUrl: uploadedUrl,
        latitude,
        longitude,
        deviceId,
        priority: predictedPriority,
      });

      // Reset fields
      setTitle('');
      setDescription('');
      setPhotoFile(null);
      if (photoPreview) URL.revokeObjectURL(photoPreview);
      setPhotoPreview('');
      onCreated?.(created, pickedLocality);
    } catch (err) {
      onNotify?.(err.message || 'Failed to submit civic report.', 'error');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-end sm:items-center justify-center p-0 sm:p-4 overflow-y-auto">
      <div className="w-full max-w-2xl bg-white dark:bg-[#141414] rounded-t-3xl sm:rounded-3xl shadow-2xl border border-slate-200 dark:border-neutral-800 max-h-[94vh] flex flex-col overflow-hidden">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100 dark:border-neutral-800 bg-white dark:bg-[#141414]">
          <div>
            <h2 className="text-lg font-extrabold text-slate-900 dark:text-white">
              Report Civic Issue
            </h2>
            <p className="text-xs text-slate-500 dark:text-neutral-400">
              Syncs directly to the live Lokify Bengaluru database
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="p-2 rounded-full bg-slate-100 dark:bg-[#222222] text-slate-500 dark:text-neutral-400 hover:text-slate-900 dark:hover:text-white"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Form Body */}
        <form onSubmit={handleSubmit} className="overflow-y-auto px-6 py-5 space-y-5">
          {/* Photo Capture / Upload */}
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-neutral-400 mb-2">
              Evidence Photo
            </label>
            {photoPreview ? (
              <div className="relative rounded-2xl overflow-hidden border border-slate-200 dark:border-neutral-800 h-48 bg-slate-100 dark:bg-neutral-900">
                <img
                  src={photoPreview}
                  alt="Preview"
                  className="w-full h-full object-cover"
                />
                <button
                  type="button"
                  onClick={() => {
                    URL.revokeObjectURL(photoPreview);
                    setPhotoPreview('');
                    setPhotoFile(null);
                  }}
                  className="absolute top-3 right-3 px-3 py-1 rounded-full bg-black/75 text-white text-xs font-bold hover:bg-black"
                >
                  Remove
                </button>
              </div>
            ) : (
              <div className="grid grid-cols-2 gap-3">
                <label className="cursor-pointer flex flex-col items-center justify-center gap-2 py-5 px-3 rounded-2xl border-2 border-dashed border-sky-300 dark:border-sky-800 bg-sky-50/50 dark:bg-sky-900/15 hover:bg-sky-50 dark:hover:bg-sky-900/25 transition-colors">
                  <Camera className="w-6 h-6 text-[#0077B6] dark:text-[#38BDF8]" />
                  <span className="text-xs font-bold text-[#0077B6] dark:text-[#38BDF8]">
                    Take Photo
                  </span>
                  <input
                    type="file"
                    accept="image/*"
                    capture="environment"
                    onChange={handlePhotoSelect}
                    className="hidden"
                  />
                </label>

                <label className="cursor-pointer flex flex-col items-center justify-center gap-2 py-5 px-3 rounded-2xl border-2 border-dashed border-slate-300 dark:border-neutral-700 bg-slate-50/70 dark:bg-[#0B0B0B] hover:bg-slate-100 dark:hover:bg-[#222222] transition-colors">
                  <ImageIcon className="w-6 h-6 text-slate-600 dark:text-neutral-300" />
                  <span className="text-xs font-bold text-slate-700 dark:text-neutral-200">
                    Upload Image
                  </span>
                  <input
                    type="file"
                    accept="image/*"
                    onChange={handlePhotoSelect}
                    className="hidden"
                  />
                </label>
              </div>
            )}
          </div>

          {/* Issue Title + Live AI Priority */}
          <div>
            <div className="flex items-center justify-between mb-1.5">
              <label className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-neutral-400">
                Issue Title *
              </label>
              <span className="inline-flex items-center gap-1.5 text-[11px] text-slate-500 dark:text-neutral-400">
                <Sparkles className="w-3.5 h-3.5 text-[#0077B6]" />
                AI Severity: <PriorityBadge priority={predictedPriority} />
              </span>
            </div>
            <input
              type="text"
              required
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="e.g., Deep pothole near Indiranagar 100ft Road"
              className="w-full px-4 py-3 rounded-xl bg-slate-50 dark:bg-[#0B0B0B] border border-slate-200 dark:border-neutral-800 text-sm text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
            />
          </div>

          {/* Category Grid */}
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-neutral-400 mb-2">
              Civic Category
            </label>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
              {CIVIC_CATEGORIES.map((cat) => {
                const active = categoryId === cat.id;
                return (
                  <button
                    key={cat.id}
                    type="button"
                    onClick={() => setCategoryId(cat.id)}
                    className={`px-3 py-2.5 rounded-xl text-xs font-bold border text-center transition-all ${
                      active
                        ? 'bg-[#0077B6] text-white border-[#0077B6] shadow-sm'
                        : 'bg-slate-50 dark:bg-[#0B0B0B] text-slate-700 dark:text-neutral-200 border-slate-200 dark:border-neutral-800 hover:border-[#0077B6]'
                    }`}
                  >
                    {cat.label}
                  </button>
                );
              })}
            </div>
          </div>

          {/* Description */}
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-neutral-400 mb-1.5">
              Description & Safety Details
            </label>
            <textarea
              rows={3}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Describe landmarks, traffic impact, waterlogging, or safety hazard..."
              className="w-full px-4 py-3 rounded-xl bg-slate-50 dark:bg-[#0B0B0B] border border-slate-200 dark:border-neutral-800 text-sm text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
            />
          </div>

          {/* Interactive Map Pin Selector */}
          <div>
            <div className="flex items-center justify-between gap-2 mb-2">
              <div className="min-w-0">
                <label className="block text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-neutral-400">
                  Location Pin (Click or drag pin)
                </label>
                <p className="text-xs font-semibold text-[#0077B6] dark:text-[#38BDF8] flex items-center gap-1 truncate mt-0.5">
                  <MapPin className="w-3.5 h-3.5 shrink-0" />
                  <span className="truncate">
                    {pickedLocality} ({latitude.toFixed(4)}, {longitude.toFixed(4)})
                  </span>
                </p>
              </div>
              <button
                type="button"
                onClick={handleUseMyGps}
                disabled={isLocating}
                className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sky-50 dark:bg-sky-900/30 text-[#0077B6] dark:text-[#38BDF8] border border-sky-200 dark:border-sky-800 text-xs font-bold shrink-0 hover:bg-sky-100 transition-colors"
              >
                <Crosshair className={`w-3.5 h-3.5 ${isLocating ? 'animate-spin' : ''}`} />
                <span>{isLocating ? 'Locating...' : 'Use GPS'}</span>
              </button>
            </div>

            <MiniLeafletMap
              latitude={latitude}
              longitude={longitude}
              interactive
              onLocationChange={handlePinMove}
              heightClass="h-44"
            />
          </div>

          {/* Nearby 100m Duplicate Warning */}
          {nearbyDuplicate && (
            <div className="rounded-2xl bg-amber-50 dark:bg-amber-900/25 border border-amber-200 dark:border-amber-800 p-4 space-y-2.5">
              <div className="flex items-start gap-2.5">
                <AlertTriangle className="w-5 h-5 text-amber-600 dark:text-amber-400 shrink-0 mt-0.5" />
                <div className="text-xs text-amber-900 dark:text-amber-100">
                  <p className="font-bold">
                    Similar open report found {nearbyDuplicate.distance}m away (
                    {formatIssueId(nearbyDuplicate.issue.id)})
                  </p>
                  <p className="opacity-85 mt-0.5">
                    “{nearbyDuplicate.issue.title}” — Consider upvoting that report instead to boost priority, or proceed if this is distinct.
                  </p>
                </div>
              </div>
              <div className="flex flex-wrap items-center gap-2">
                <button
                  type="button"
                  onClick={() => {
                    onClose();
                    onSelectExistingIssue?.(nearbyDuplicate.issue);
                  }}
                  className="px-3 py-1.5 rounded-full bg-amber-600 text-white text-xs font-bold hover:bg-amber-700"
                >
                  View Existing Issue
                </button>
                <label className="inline-flex items-center gap-1.5 text-xs font-semibold text-amber-900 dark:text-amber-200 cursor-pointer">
                  <input
                    type="checkbox"
                    checked={ignoreDuplicate}
                    onChange={(e) => setIgnoreDuplicate(e.target.checked)}
                    className="rounded border-amber-400 text-[#0077B6]"
                  />
                  Submit as a new report anyway
                </label>
              </div>
            </div>
          )}

          {/* Optional Notification Email */}
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-neutral-400 mb-1.5">
              Status Update Email (Optional)
            </label>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="citizen@example.com"
              className="w-full px-4 py-2.5 rounded-xl bg-slate-50 dark:bg-[#0B0B0B] border border-slate-200 dark:border-neutral-800 text-sm text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
            />
          </div>

          {/* Footer Buttons */}
          <div className="flex items-center justify-end gap-3 pt-2 pb-1">
            <button
              type="button"
              onClick={onClose}
              className="px-5 py-2.5 rounded-full border border-slate-200 dark:border-neutral-800 text-xs font-bold text-slate-600 dark:text-neutral-300 hover:bg-slate-50 dark:hover:bg-[#222222]"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSubmitting || (Boolean(nearbyDuplicate) && !ignoreDuplicate)}
              className="inline-flex items-center gap-2 px-6 py-2.5 rounded-full bg-[#0077B6] hover:bg-[#005F92] disabled:opacity-50 text-white text-xs font-bold shadow-lg shadow-sky-900/20 transition-all"
            >
              <CheckCircle2 className="w-4 h-4" />
              <span>{isSubmitting ? 'Submitting Report...' : 'Submit Civic Report'}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
