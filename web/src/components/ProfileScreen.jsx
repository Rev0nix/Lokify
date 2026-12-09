import React, { useMemo, useState } from 'react';
import {
  Sun,
  Moon,
  FileText,
  Bookmark,
  Bell,
  Download,
  LogOut,
  Edit3,
  ShieldCheck,
  Smartphone,
  Globe,
  X,
  ChevronRight,
} from 'lucide-react';
import { buildAvatarUrl, formatIssueId, getCategoryName } from '../lib/civic';
import { StatusBadge } from './CommonUI';

/**
 * Citizen & Officer Profile, Impact Dashboard, Persistent Light/Dark Mode Selector, and Android APK Link.
 */
export default function ProfileScreen({
  user,
  isOfficer,
  issues,
  upvotedIds,
  followedIds,
  darkMode,
  onSetDarkMode,
  onUpdateProfile,
  onOpenMyReports,
  onOpenAlerts,
  onSelectIssue,
  onLogout,
}) {
  const [editOpen, setEditOpen] = useState(false);
  const [savedOpen, setSavedOpen] = useState(false);
  const [draftName, setDraftName] = useState(user?.name || '');

  const stats = useMemo(() => {
    const email = (user?.email || '').toLowerCase();
    const mine = issues.filter(
      (i) => email && i.userEmail && i.userEmail.toLowerCase() === email,
    );
    const fixed = mine.filter((i) =>
      ['fixed', 'resolved'].includes((i.status || '').toLowerCase()),
    );
    return {
      reported: mine.length,
      upvoted: upvotedIds.size,
      fixed: fixed.length,
    };
  }, [issues, user?.email, upvotedIds]);

  const savedIssues = useMemo(
    () => issues.filter((i) => followedIds.has(i.id)),
    [issues, followedIds],
  );

  const handleSaveName = (e) => {
    e.preventDefault();
    if (!draftName.trim()) return;
    onUpdateProfile({
      ...user,
      name: draftName.trim(),
      avatar: buildAvatarUrl(draftName.trim()),
    });
    setEditOpen(false);
  };

  return (
    <div className="max-w-3xl mx-auto space-y-5">
      {/* User Identity Card */}
      <div className="bg-white dark:bg-[#141414] rounded-3xl border border-slate-200 dark:border-neutral-800 p-6 shadow-sm flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="flex items-center gap-4">
          <img
            src={user?.avatar || buildAvatarUrl(user?.name || 'Citizen')}
            alt={user?.name}
            className="w-16 h-16 rounded-full object-cover border-2 border-[#0077B6]/30 shadow-sm shrink-0"
          />
          <div className="min-w-0">
            <div className="flex items-center gap-2 flex-wrap">
              <h2 className="text-lg font-extrabold text-slate-900 dark:text-white truncate">
                {user?.name || 'Bengaluru Citizen'}
              </h2>
              {isOfficer && (
                <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-sky-100 dark:bg-sky-900/40 text-[#0077B6] dark:text-[#38BDF8] text-[11px] font-bold">
                  <ShieldCheck className="w-3.5 h-3.5" />
                  Ward Officer
                </span>
              )}
            </div>
            <p className="text-xs text-slate-500 dark:text-neutral-400 truncate mt-0.5">
              {user?.email || 'citizen@bengaluru.in'}
            </p>
            <p className="text-[11px] font-medium text-[#0077B6] dark:text-[#38BDF8] mt-1">
              Signed in via {user?.provider || 'lokify'}
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={() => {
            setDraftName(user?.name || '');
            setEditOpen(true);
          }}
          className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full border border-slate-200 dark:border-neutral-700 text-xs font-bold text-slate-700 dark:text-neutral-200 hover:border-[#0077B6] hover:text-[#0077B6] self-start sm:self-auto"
        >
          <Edit3 className="w-3.5 h-3.5" />
          <span>Edit Name</span>
        </button>
      </div>

      {/* Citizen Civic Impact */}
      <div className="grid grid-cols-3 gap-3">
        <div className="bg-white dark:bg-[#141414] rounded-2xl border border-slate-200 dark:border-neutral-800 p-4 text-center shadow-sm">
          <p className="text-2xl font-extrabold text-[#0077B6] dark:text-[#38BDF8]">
            {stats.reported}
          </p>
          <p className="text-xs font-semibold text-slate-500 dark:text-neutral-400 mt-0.5">
            Reported
          </p>
        </div>
        <div className="bg-white dark:bg-[#141414] rounded-2xl border border-slate-200 dark:border-neutral-800 p-4 text-center shadow-sm">
          <p className="text-2xl font-extrabold text-amber-600 dark:text-amber-400">
            {stats.upvoted}
          </p>
          <p className="text-xs font-semibold text-slate-500 dark:text-neutral-400 mt-0.5">
            Upvoted
          </p>
        </div>
        <div className="bg-white dark:bg-[#141414] rounded-2xl border border-slate-200 dark:border-neutral-800 p-4 text-center shadow-sm">
          <p className="text-2xl font-extrabold text-emerald-600 dark:text-emerald-400">
            {stats.fixed}
          </p>
          <p className="text-xs font-semibold text-slate-500 dark:text-neutral-400 mt-0.5">
            Fixed
          </p>
        </div>
      </div>

      {/* Appearance: Light Mode / Dark Mode Theme Selector */}
      <div className="bg-white dark:bg-[#141414] rounded-3xl border border-slate-200 dark:border-neutral-800 p-5 shadow-sm space-y-3">
        <div>
          <h3 className="text-sm font-extrabold text-slate-900 dark:text-white">
            Appearance & Theme
          </h3>
          <p className="text-xs text-slate-500 dark:text-neutral-400">
            Switch between crisp Ocean Light Mode and Pure Black Dark Mode
          </p>
        </div>

        <div className="grid grid-cols-2 gap-3">
          <button
            type="button"
            onClick={() => onSetDarkMode(false)}
            className={`flex items-center justify-center gap-2 py-3 rounded-2xl border text-xs font-bold transition-all ${
              !darkMode
                ? 'bg-[#0077B6] text-white border-[#0077B6] shadow-md'
                : 'bg-slate-50 dark:bg-[#0B0B0B] text-slate-700 dark:text-neutral-200 border-slate-200 dark:border-neutral-800'
            }`}
          >
            <Sun className="w-4 h-4" />
            <span>Light Mode</span>
          </button>
          <button
            type="button"
            onClick={() => onSetDarkMode(true)}
            className={`flex items-center justify-center gap-2 py-3 rounded-2xl border text-xs font-bold transition-all ${
              darkMode
                ? 'bg-[#0077B6] text-white border-[#0077B6] shadow-md'
                : 'bg-slate-50 dark:bg-[#0B0B0B] text-slate-700 dark:text-neutral-200 border-slate-200 dark:border-neutral-800'
            }`}
          >
            <Moon className="w-4 h-4" />
            <span>Dark Mode</span>
          </button>
        </div>
      </div>

      {/* Civic Shortcuts */}
      <div className="bg-white dark:bg-[#141414] rounded-3xl border border-slate-200 dark:border-neutral-800 overflow-hidden shadow-sm divide-y divide-slate-100 dark:divide-neutral-800">
        <button
          type="button"
          onClick={onOpenMyReports}
          className="w-full px-5 py-4 flex items-center justify-between hover:bg-slate-50 dark:hover:bg-[#222222] transition-colors text-left"
        >
          <span className="flex items-center gap-3 text-sm font-bold text-slate-800 dark:text-white">
            <FileText className="w-4 h-4 text-[#0077B6]" />
            <span>My Submitted Reports ({stats.reported})</span>
          </span>
          <ChevronRight className="w-4 h-4 text-slate-400 dark:text-neutral-500" />
        </button>

        <button
          type="button"
          onClick={() => setSavedOpen(true)}
          className="w-full px-5 py-4 flex items-center justify-between hover:bg-slate-50 dark:hover:bg-[#222222] transition-colors text-left"
        >
          <span className="flex items-center gap-3 text-sm font-bold text-slate-800 dark:text-white">
            <Bookmark className="w-4 h-4 text-[#0077B6]" />
            <span>Followed / Saved Issues ({savedIssues.length})</span>
          </span>
          <ChevronRight className="w-4 h-4 text-slate-400 dark:text-neutral-500" />
        </button>

        <button
          type="button"
          onClick={onOpenAlerts}
          className="w-full px-5 py-4 flex items-center justify-between hover:bg-slate-50 dark:hover:bg-[#222222] transition-colors text-left"
        >
          <span className="flex items-center gap-3 text-sm font-bold text-slate-800 dark:text-white">
            <Bell className="w-4 h-4 text-[#0077B6]" />
            <span>Civic Activity Alerts</span>
          </span>
          <ChevronRight className="w-4 h-4 text-slate-400 dark:text-neutral-500" />
        </button>
      </div>

      {/* Multi-Platform Card: Web + Android Mobile App */}
      <div className="bg-gradient-to-br from-[#0284C7] to-[#005F92] rounded-3xl p-5 sm:p-6 text-white shadow-lg flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="space-y-1">
          <div className="inline-flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-sky-100">
            <Globe className="w-3.5 h-3.5" />
            <span>Lokify Web v2.1.10</span>
            <span>•</span>
            <Smartphone className="w-3.5 h-3.5" />
            <span>Android APK Ready</span>
          </div>
          <h3 className="text-base font-extrabold">
            Use Lokify on Android & Any Browser
          </h3>
          <p className="text-xs text-sky-100/90 max-w-md">
            Both the native Android app and this web app share the exact same live Bengaluru Supabase database in real time.
          </p>
        </div>

        <a
          href="https://github.com/Rev0nix/Lokify/releases/latest"
          target="_blank"
          rel="noopener noreferrer"
          className="inline-flex items-center justify-center gap-2 px-5 py-3 rounded-full bg-white text-[#0077B6] hover:bg-sky-50 text-xs font-extrabold shadow-md shrink-0 transition-colors"
        >
          <Download className="w-4 h-4" />
          <span>Download Android APK</span>
        </a>
      </div>

      {/* Sign Out */}
      <button
        type="button"
        onClick={onLogout}
        className="w-full py-3.5 rounded-2xl bg-rose-50 dark:bg-rose-900/20 border border-rose-200 dark:border-rose-800 text-rose-600 dark:text-rose-300 text-sm font-bold flex items-center justify-center gap-2 hover:bg-rose-100 dark:hover:bg-rose-900/35 transition-colors"
      >
        <LogOut className="w-4 h-4" />
        <span>Sign Out</span>
      </button>

      {/* Edit Name Modal */}
      {editOpen && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <form
            onSubmit={handleSaveName}
            className="w-full max-w-sm bg-white dark:bg-[#141414] rounded-3xl p-6 shadow-2xl border border-slate-200 dark:border-neutral-800 space-y-4"
          >
            <div className="flex items-center justify-between">
              <h3 className="text-base font-extrabold text-slate-900 dark:text-white">
                Update Display Name
              </h3>
              <button
                type="button"
                onClick={() => setEditOpen(false)}
                className="text-slate-400 hover:text-slate-700 dark:hover:text-white"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
            <input
              type="text"
              required
              value={draftName}
              onChange={(e) => setDraftName(e.target.value)}
              className="w-full px-4 py-3 rounded-xl bg-slate-50 dark:bg-[#0B0B0B] border border-slate-200 dark:border-neutral-800 text-sm text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
            />
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setEditOpen(false)}
                className="px-4 py-2 rounded-full text-xs font-bold text-slate-500 dark:text-neutral-400"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-5 py-2 rounded-full bg-[#0077B6] text-white text-xs font-bold"
              >
                Save Name
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Followed Issues Modal */}
      {savedOpen && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="w-full max-w-lg bg-white dark:bg-[#141414] rounded-3xl p-6 shadow-2xl border border-slate-200 dark:border-neutral-800 max-h-[80vh] flex flex-col">
            <div className="flex items-center justify-between pb-3 border-b border-slate-100 dark:border-neutral-800">
              <h3 className="text-base font-extrabold text-slate-900 dark:text-white">
                Followed Issues ({savedIssues.length})
              </h3>
              <button
                type="button"
                onClick={() => setSavedOpen(false)}
                className="text-slate-400 hover:text-slate-700 dark:hover:text-white"
              >
                <X className="w-5 h-5" />
              </button>
            </div>
            <div className="overflow-y-auto py-3 space-y-2.5">
              {savedIssues.length === 0 ? (
                <p className="text-xs text-slate-500 dark:text-neutral-400 text-center py-6">
                  Follow any civic issue from its detail modal to track updates here.
                </p>
              ) : (
                savedIssues.map((item) => (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => {
                      setSavedOpen(false);
                      onSelectIssue(item);
                    }}
                    className="w-full text-left p-3.5 rounded-2xl bg-slate-50 dark:bg-[#0B0B0B] hover:bg-sky-50 dark:hover:bg-[#222222] flex items-center justify-between gap-3"
                  >
                    <div className="min-w-0">
                      <p className="text-[10px] font-bold text-[#0077B6] dark:text-[#38BDF8]">
                        {formatIssueId(item.id)} • {getCategoryName(item.categoryId)}
                      </p>
                      <p className="text-sm font-bold text-slate-900 dark:text-white truncate">
                        {item.title}
                      </p>
                    </div>
                    <StatusBadge status={item.status} />
                  </button>
                ))
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
