import React, { useState } from 'react';
import {
  X,
  ThumbsUp,
  Bell,
  BellOff,
  Share2,
  MapPin,
  ExternalLink,
  CheckCircle2,
  Trash2,
  ShieldCheck,
  Clock,
  AlertCircle,
} from 'lucide-react';
import {
  getCategoryName,
  getCategoryIllustrationUrl,
  getRelativeTime,
  formatIssueId,
} from '../lib/civic';
import { StatusBadge, PriorityBadge } from './CommonUI';
import { MiniLeafletMap } from './CivicMap';

const STAGES = ['Open', 'Under Review', 'In Progress', 'Fixed'];

function getStageIndex(status) {
  const s = (status || 'Open').toLowerCase();
  if (s === 'fixed' || s === 'resolved') return 3;
  if (s === 'in progress') return 2;
  if (s === 'under review') return 1;
  return 0;
}

/**
 * Rich Issue Inspection Modal with 4-stage resolution timeline, mini-map, citizen actions, and Ward Officer workflow.
 */
export default function IssueDetailModal({
  issue,
  address,
  onClose,
  isOfficer,
  isUpvoted,
  isFollowed,
  onToggleUpvote,
  onToggleFollow,
  onShare,
  onStatusChange,
  onDeleteIssue,
}) {
  const [confirmDelete, setConfirmDelete] = useState(false);
  const [updatingStatus, setUpdatingStatus] = useState(false);

  if (!issue) return null;

  const currentStage = getStageIndex(issue.status);
  const mapsUrl = `https://www.google.com/maps/search/?api=1&query=${issue.latitude},${issue.longitude}`;

  const handleStatusClick = async (nextStatus) => {
    setUpdatingStatus(true);
    try {
      await onStatusChange(issue, nextStatus);
    } finally {
      setUpdatingStatus(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-end sm:items-center justify-center p-0 sm:p-4 overflow-y-auto">
      <div className="w-full max-w-2xl bg-white dark:bg-[#141414] rounded-t-3xl sm:rounded-3xl shadow-2xl border border-slate-200 dark:border-neutral-800 max-h-[94vh] flex flex-col overflow-hidden">
        {/* Hero Image Header */}
        <div className="relative h-56 sm:h-64 bg-black shrink-0">
          <img
            src={issue.photoUrl || getCategoryIllustrationUrl(issue.categoryId)}
            alt={issue.title}
            className="w-full h-full object-cover"
          />
          <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-black/20 to-transparent" />

          <button
            type="button"
            onClick={onClose}
            aria-label="Close issue details"
            className="absolute top-4 right-4 p-2 rounded-full bg-black/65 hover:bg-black text-white backdrop-blur"
          >
            <X className="w-5 h-5" />
          </button>

          <div className="absolute bottom-4 left-5 right-5 text-white">
            <div className="flex flex-wrap items-center gap-2 mb-1.5">
              <span className="px-2.5 py-0.5 rounded-full bg-white/20 backdrop-blur text-[11px] font-bold">
                {formatIssueId(issue.id)}
              </span>
              <span className="px-2.5 py-0.5 rounded-full bg-[#0077B6] text-[11px] font-bold">
                {getCategoryName(issue.categoryId)}
              </span>
              <PriorityBadge priority={issue.priority} />
            </div>
            <h2 className="text-lg sm:text-xl font-extrabold leading-snug">
              {issue.title}
            </h2>
          </div>
        </div>

        {/* Scrollable Content */}
        <div className="overflow-y-auto px-5 sm:px-6 py-5 space-y-5">
          {/* Status + Metadata */}
          <div className="flex flex-wrap items-center justify-between gap-3">
            <StatusBadge status={issue.status} />
            <div className="flex items-center gap-3 text-xs text-slate-500 dark:text-neutral-400">
              <span className="inline-flex items-center gap-1">
                <Clock className="w-3.5 h-3.5" />
                {getRelativeTime(issue.createdAt)}
              </span>
              {issue.userEmail && (
                <span className="truncate max-w-[180px]">
                  By {issue.userEmail.split('@')[0]}
                </span>
              )}
            </div>
          </div>

          {/* 4-Stage Progress Timeline */}
          <div className="rounded-2xl bg-slate-50 dark:bg-[#0B0B0B] border border-slate-200/70 dark:border-neutral-800 p-4">
            <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500 dark:text-neutral-400 mb-3">
              Resolution Progress
            </p>
            <div className="grid grid-cols-4 gap-2">
              {STAGES.map((stage, idx) => {
                const done = idx <= currentStage;
                return (
                  <div key={stage} className="flex flex-col items-center text-center">
                    <div
                      className={`w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold mb-1.5 transition-colors ${
                        done
                          ? 'bg-[#0077B6] text-white shadow-sm'
                          : 'bg-slate-200 dark:bg-neutral-800 text-slate-400 dark:text-neutral-500'
                      }`}
                    >
                      {done ? <CheckCircle2 className="w-4 h-4" /> : idx + 1}
                    </div>
                    <span
                      className={`text-[10px] font-semibold leading-tight ${
                        done
                          ? 'text-slate-900 dark:text-white'
                          : 'text-slate-400 dark:text-neutral-500'
                      }`}
                    >
                      {stage === 'Open' ? 'Reported' : stage}
                    </span>
                  </div>
                );
              })}
            </div>
          </div>

          {/* Description */}
          <div>
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-neutral-400 mb-1.5">
              Citizen Description
            </h3>
            <p className="text-sm text-slate-700 dark:text-neutral-200 leading-relaxed whitespace-pre-line">
              {issue.description || 'No additional description was provided by the reporter.'}
            </p>
          </div>

          {/* Citizen Action Bar */}
          <div className="flex flex-wrap items-center gap-2.5">
            <button
              type="button"
              onClick={() => onToggleUpvote(issue)}
              className={`inline-flex items-center gap-2 px-4 py-2.5 rounded-full text-xs font-bold transition-colors ${
                isUpvoted
                  ? 'bg-[#0077B6] text-white shadow-sm'
                  : 'bg-slate-100 dark:bg-[#222222] text-slate-700 dark:text-neutral-200 hover:bg-sky-50'
              }`}
            >
              <ThumbsUp className="w-4 h-4" />
              <span>{isUpvoted ? 'Upvoted' : 'Upvote'} ({issue.upvotes})</span>
            </button>

            <button
              type="button"
              onClick={() => onToggleFollow(issue)}
              className={`inline-flex items-center gap-2 px-4 py-2.5 rounded-full text-xs font-bold transition-colors ${
                isFollowed
                  ? 'bg-sky-100 dark:bg-sky-900/40 text-[#0077B6] dark:text-sky-300 border border-sky-300 dark:border-sky-700'
                  : 'bg-slate-100 dark:bg-[#222222] text-slate-700 dark:text-neutral-200 hover:bg-sky-50'
              }`}
            >
              {isFollowed ? <BellOff className="w-4 h-4" /> : <Bell className="w-4 h-4" />}
              <span>{isFollowed ? 'Following' : 'Follow Updates'}</span>
            </button>

            <button
              type="button"
              onClick={() => onShare(issue)}
              className="inline-flex items-center gap-2 px-4 py-2.5 rounded-full bg-slate-100 dark:bg-[#222222] text-slate-700 dark:text-neutral-200 hover:bg-sky-50 text-xs font-bold transition-colors"
            >
              <Share2 className="w-4 h-4" />
              <span>Share</span>
            </button>
          </div>

          {/* Citizen Verification Banner */}
          {(currentStage === 2 || currentStage === 3) && (
            <div className="rounded-2xl bg-sky-50 dark:bg-sky-900/20 border border-sky-200 dark:border-sky-800 p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
              <div>
                <p className="text-xs font-bold text-slate-900 dark:text-white">
                  Verify Work on Ground
                </p>
                <p className="text-[11px] text-slate-600 dark:text-neutral-300">
                  Is this issue completely resolved on site?
                </p>
              </div>
              <div className="flex items-center gap-2">
                {currentStage !== 3 && (
                  <button
                    type="button"
                    disabled={updatingStatus}
                    onClick={() => handleStatusClick('Fixed')}
                    className="px-3.5 py-1.5 rounded-full bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold"
                  >
                    Confirm Fixed
                  </button>
                )}
                {currentStage === 3 && (
                  <button
                    type="button"
                    disabled={updatingStatus}
                    onClick={() => handleStatusClick('Open')}
                    className="inline-flex items-center gap-1 px-3.5 py-1.5 rounded-full bg-rose-600 hover:bg-rose-700 text-white text-xs font-bold"
                  >
                    <AlertCircle className="w-3.5 h-3.5" />
                    Still Broken
                  </button>
                )}
              </div>
            </div>
          )}

          {/* Location Mini-Map */}
          <div>
            <div className="flex items-center justify-between mb-2">
              <div className="flex items-center gap-1.5 text-xs font-semibold text-slate-700 dark:text-neutral-200 min-w-0">
                <MapPin className="w-4 h-4 text-[#0077B6] shrink-0" />
                <span className="truncate">
                  {address || `${issue.latitude?.toFixed(4)}, ${issue.longitude?.toFixed(4)}`}
                </span>
              </div>
              <a
                href={mapsUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center gap-1 text-xs font-bold text-[#0077B6] dark:text-[#38BDF8] hover:underline shrink-0"
              >
                <span>Google Maps</span>
                <ExternalLink className="w-3.5 h-3.5" />
              </a>
            </div>
            <MiniLeafletMap
              latitude={issue.latitude}
              longitude={issue.longitude}
              interactive={false}
              heightClass="h-44"
            />
          </div>

          {/* BBMP Officer Resolution Controls */}
          {isOfficer && (
            <div className="rounded-2xl bg-slate-900 dark:bg-[#0A0A0A] text-white p-4 space-y-3 border border-slate-800 dark:border-neutral-800">
              <div className="flex items-center justify-between">
                <span className="inline-flex items-center gap-1.5 text-xs font-bold text-sky-300">
                  <ShieldCheck className="w-4 h-4" />
                  Officer Status Control
                </span>
                <span className="text-[10px] text-slate-400 dark:text-neutral-400">
                  Sends EmailJS alert on progress/fix
                </span>
              </div>

              <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
                {STAGES.map((st) => {
                  const active =
                    (issue.status || 'Open').toLowerCase() === st.toLowerCase();
                  return (
                    <button
                      key={st}
                      type="button"
                      disabled={updatingStatus || active}
                      onClick={() => handleStatusClick(st)}
                      className={`py-2 px-2.5 rounded-xl text-xs font-bold transition-colors ${
                        active
                          ? 'bg-[#0077B6] text-white ring-2 ring-sky-300'
                          : 'bg-slate-800 hover:bg-slate-700 dark:bg-[#222222] dark:hover:bg-[#2A2A2A] text-slate-200 dark:text-neutral-200'
                      }`}
                    >
                      {st}
                    </button>
                  );
                })}
              </div>

              <div className="pt-2 border-t border-slate-800 dark:border-neutral-800 flex items-center justify-between">
                {!confirmDelete ? (
                  <button
                    type="button"
                    onClick={() => setConfirmDelete(true)}
                    className="inline-flex items-center gap-1.5 text-xs font-semibold text-rose-400 hover:text-rose-300"
                  >
                    <Trash2 className="w-3.5 h-3.5" />
                    Remove Duplicate / Spam Report
                  </button>
                ) : (
                  <div className="flex items-center gap-2">
                    <span className="text-xs text-rose-300 font-semibold">
                      Delete permanently?
                    </span>
                    <button
                      type="button"
                      onClick={() => onDeleteIssue(issue)}
                      className="px-3 py-1 rounded-full bg-rose-600 text-white text-xs font-bold"
                    >
                      Confirm Delete
                    </button>
                    <button
                      type="button"
                      onClick={() => setConfirmDelete(false)}
                      className="px-3 py-1 rounded-full bg-slate-700 dark:bg-neutral-800 text-slate-200 text-xs font-semibold"
                    >
                      Cancel
                    </button>
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
