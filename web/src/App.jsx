import React, { useCallback, useEffect, useRef, useState } from 'react';
import { CheckCircle2, AlertTriangle, Info, X } from 'lucide-react';
import WelcomeSplash from './components/WelcomeSplash';
import AuthScreen from './components/AuthScreen';
import { Header, BottomNav } from './components/CommonUI';
import FeedScreen from './components/FeedScreen';
import CivicMap from './components/CivicMap';
import LokAiScreen from './components/LokAiScreen';
import MyReportsScreen from './components/MyReportsScreen';
import AlertsScreen from './components/AlertsScreen';
import ProfileScreen from './components/ProfileScreen';
import ReportModal from './components/ReportModal';
import IssueDetailModal from './components/IssueDetailModal';

import {
  getOrCreateDeviceId,
  getStoredUser,
  saveStoredUser,
  getDarkMode,
  saveDarkMode,
  getUpvotedIds,
  saveUpvotedIds,
  getFollowedIds,
  saveFollowedIds,
  getLastLocality,
  saveLastLocality,
  getStoredMapLayer,
  saveStoredMapLayer,
  getStoredAlerts,
  saveStoredAlerts,
} from './lib/storage';
import {
  fetchIssues,
  upvoteIssue,
  updateIssueStatus,
  deleteIssue,
  sendResolutionEmail,
  isSupabaseConfigured,
} from './lib/supabase';
import { acquireBrowserLocation, reverseGeocode } from './lib/location';
import { formatIssueId, getCategoryName } from './lib/civic';
import {
  consumeFirebaseRedirectResult,
  isFirebaseConfigured,
  signOutFirebase,
  subscribeToFirebaseAuth,
  updateFirebaseDisplayName,
} from './lib/firebase';

function escapeCsvCell(value) {
  const str = String(value ?? '').replace(/"/g, '""');
  return `"${str}"`;
}

export default function App() {
  const [showSplash, setShowSplash] = useState(true);
  const [currentUser, setCurrentUser] = useState(() => getStoredUser());
  const [darkMode, setDarkMode] = useState(() => getDarkMode());
  const [activeTab, setActiveTab] = useState('feed');

  const [issues, setIssues] = useState([]);
  const [addresses, setAddresses] = useState({});
  const [isLoadingIssues, setIsLoadingIssues] = useState(true);

  const [deviceId] = useState(() => getOrCreateDeviceId());
  const [upvotedIds, setUpvotedIds] = useState(() => getUpvotedIds());
  const [followedIds, setFollowedIds] = useState(() => getFollowedIds());
  const [alerts, setAlerts] = useState(() => getStoredAlerts());

  const [locality, setLocality] = useState(() => getLastLocality());
  const [userLat, setUserLat] = useState(12.9716);
  const [userLng, setUserLng] = useState(77.5946);
  const [isLocating, setIsLocating] = useState(false);

  const [mapLayer, setMapLayer] = useState(() => getStoredMapLayer());
  const [reportModalOpen, setReportModalOpen] = useState(false);
  const [selectedIssue, setSelectedIssue] = useState(null);
  const [toast, setToast] = useState(null);

  const geocodedIdsRef = useRef(new Set());
  const toastTimerRef = useRef(null);

  const isOfficer =
    currentUser?.role === 'admin' &&
    String(currentUser?.email || '').trim().toLowerCase() === 'officer@lokify.in';

  // Apply Dark Mode class on <html>
  useEffect(() => {
    const root = document.documentElement;
    if (darkMode) root.classList.add('dark');
    else root.classList.remove('dark');
    const themeMeta = document.querySelector('meta[name="theme-color"]');
    if (themeMeta) {
      themeMeta.setAttribute('content', darkMode ? '#000000' : '#0077B6');
    }
    saveDarkMode(darkMode);
  }, [darkMode]);

  // Brief Bengaluru Welcome Splash (1.2s max, non-blocking after load)
  useEffect(() => {
    const timer = setTimeout(() => setShowSplash(false), 1200);
    return () => clearTimeout(timer);
  }, []);

  const showToast = useCallback((message, type = 'info') => {
    if (toastTimerRef.current) clearTimeout(toastTimerRef.current);
    setToast({ message, type });
    toastTimerRef.current = setTimeout(() => setToast(null), 4000);
  }, []);

  const pushAlert = useCallback((title, body, issueId = null) => {
    setAlerts((prev) => {
      const next = [
        {
          id: `al-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
          title,
          body,
          issueId,
          read: false,
          createdAt: new Date().toISOString(),
        },
        ...prev,
      ].slice(0, 50);
      saveStoredAlerts(next);
      return next;
    });
  }, []);

  // Load issues from live Supabase
  const loadIssues = useCallback(
    async ({ silent = false } = {}) => {
      if (!isSupabaseConfigured) {
        setIsLoadingIssues(false);
        return;
      }
      if (!silent) setIsLoadingIssues(true);
      try {
        const list = await fetchIssues();
        setIssues(list);

        // Deep link check ?issue=ID on first load
        const params = new URLSearchParams(window.location.search);
        const linkedId = params.get('issue');
        if (linkedId && !silent) {
          const match = list.find((item) => String(item.id) === String(linkedId));
          if (match) setSelectedIssue(match);
        }

        // Reverse-geocode top 20 newly seen coordinates without flooding OSM
        const pending = list
          .filter(
            (i) =>
              !geocodedIdsRef.current.has(i.id) &&
              Number.isFinite(i.latitude) &&
              Number.isFinite(i.longitude),
          )
          .slice(0, 15);

        for (const item of pending) {
          geocodedIdsRef.current.add(item.id);
          reverseGeocode(item.latitude, item.longitude).then((geo) => {
            setAddresses((prev) => ({
              ...prev,
              [item.id]: geo.locality,
            }));
          });
        }
      } catch (err) {
        if (!silent) {
          showToast(err.message || 'Unable to sync issues from server.', 'error');
        }
      } finally {
        setIsLoadingIssues(false);
      }
    },
    [showToast],
  );

  // Initial load + 30s polling
  useEffect(() => {
    loadIssues();
    const interval = setInterval(() => loadIssues({ silent: true }), 30000);
    return () => clearInterval(interval);
  }, [loadIssues]);

  // Browser GPS acquisition
  const refreshLocation = useCallback(async () => {
    setIsLocating(true);
    try {
      const gps = await acquireBrowserLocation();
      setUserLat(gps.latitude);
      setUserLng(gps.longitude);
      setLocality(gps.locality);
      saveLastLocality(gps.locality);
    } catch {
      // Keep default Bengaluru fallback without throwing disruptive error unless requested
    } finally {
      setIsLocating(false);
    }
  }, []);

  useEffect(() => {
    if (currentUser) refreshLocation();
  }, [currentUser, refreshLocation]);

  useEffect(() => {
    if (!isFirebaseConfigured) return undefined;

    let active = true;
    consumeFirebaseRedirectResult()
      .then((redirectUser) => {
        if (!active || !redirectUser) return;
        if (String(redirectUser.email || '').toLowerCase() === 'officer@lokify.in') {
          showToast('Please sign in via the officer form for officer@lokify.in.', 'warning');
          signOutFirebase();
          return;
        }
        saveStoredUser(redirectUser);
        setCurrentUser(redirectUser);
        showToast(`Signed in as ${redirectUser.name}`, 'success');
      })
      .catch((err) => {
        if (active && err?.message) {
          showToast(err.message, 'error');
        }
      });

    const unsubscribe = subscribeToFirebaseAuth((fbUser) => {
      if (!active) return;
      if (fbUser) {
        if (String(fbUser.email || '').toLowerCase() === 'officer@lokify.in') {
          return;
        }
        setCurrentUser((prev) => {
          if (prev?.provider === 'officer') return prev;
          saveStoredUser(fbUser);
          return fbUser;
        });
      } else {
        setCurrentUser((prev) => {
          if (prev?.isFirebaseSession) {
            saveStoredUser(null);
            return null;
          }
          return prev;
        });
      }
    });

    return () => {
      active = false;
      unsubscribe();
    };
  }, [showToast]);

  const handleAuthSuccess = (user) => {
    saveStoredUser(user);
    setCurrentUser(user);
    showToast(`Signed in as ${user.name}`, 'success');
  };

  const handleLogout = async () => {
    await signOutFirebase();
    saveStoredUser(null);
    setCurrentUser(null);
    setActiveTab('feed');
    setSelectedIssue(null);
    showToast('Signed out of Lokify.', 'info');
  };

  const handleToggleUpvote = async (issue) => {
    const currentlyUpvoted = upvotedIds.has(issue.id);
    const delta = currentlyUpvoted ? -1 : 1;
    const nextVotes = Math.max(0, (issue.upvotes || 0) + delta);

    const nextSet = new Set(upvotedIds);
    if (currentlyUpvoted) nextSet.delete(issue.id);
    else nextSet.add(issue.id);

    setUpvotedIds(nextSet);
    saveUpvotedIds(nextSet);

    // Optimistic UI update
    setIssues((prev) =>
      prev.map((item) =>
        item.id === issue.id ? { ...item, upvotes: nextVotes } : item,
      ),
    );
    if (selectedIssue?.id === issue.id) {
      setSelectedIssue((prev) => (prev ? { ...prev, upvotes: nextVotes } : prev));
    }

    try {
      await upvoteIssue(issue.id, nextVotes);
    } catch {
      showToast('Could not save upvote right now.', 'error');
    }
  };

  const handleToggleFollow = (issue) => {
    const following = followedIds.has(issue.id);
    const nextSet = new Set(followedIds);
    if (following) {
      nextSet.delete(issue.id);
      showToast('Unfollowed issue updates.', 'info');
    } else {
      nextSet.add(issue.id);
      pushAlert(
        `Following ${formatIssueId(issue.id)}`,
        `You will see status updates for "${issue.title}".`,
        issue.id,
      );
      showToast('Following issue updates.', 'success');
    }
    setFollowedIds(nextSet);
    saveFollowedIds(nextSet);
  };

  const handleShareIssue = async (issue) => {
    const shareUrl = `${window.location.origin}${window.location.pathname}?issue=${encodeURIComponent(issue.id)}`;
    const shareText = `Lokify Bengaluru Alert (${formatIssueId(issue.id)}): ${issue.title} — Status: ${issue.status}`;

    try {
      if (navigator.share) {
        await navigator.share({
          title: `Lokify: ${issue.title}`,
          text: shareText,
          url: shareUrl,
        });
        return;
      }
      if (navigator.clipboard?.writeText) {
        await navigator.clipboard.writeText(`${shareText}\n${shareUrl}`);
        showToast('Issue link copied to clipboard!', 'success');
        return;
      }
    } catch {
      // User dismissed share sheet or clipboard denied
    }
    showToast(`Share URL: ${shareUrl}`, 'info');
  };

  const handleIssueCreated = (created, pickedLocality) => {
    setReportModalOpen(false);
    if (created) {
      setIssues((prev) => [created, ...prev]);
      if (pickedLocality) {
        setAddresses((prev) => ({ ...prev, [created.id]: pickedLocality }));
      }
      pushAlert(
        `Report Submitted (${formatIssueId(created.id)})`,
        `Submitted "${created.title}" in ${pickedLocality || locality}.`,
        created.id,
      );
    }
    showToast('Civic report submitted live!', 'success');
    loadIssues({ silent: true });
  };

  const handleStatusChange = async (issue, nextStatus) => {
    try {
      await updateIssueStatus(issue.id, nextStatus);
      setIssues((prev) =>
        prev.map((item) =>
          item.id === issue.id ? { ...item, status: nextStatus } : item,
        ),
      );
      setSelectedIssue((prev) =>
        prev?.id === issue.id ? { ...prev, status: nextStatus } : prev,
      );

      if (nextStatus === 'In Progress' || nextStatus === 'Fixed') {
        sendResolutionEmail(issue.userEmail, issue.title, nextStatus);
      }

      pushAlert(
        `${formatIssueId(issue.id)} marked ${nextStatus}`,
        `"${issue.title}" status updated to ${nextStatus}.`,
        issue.id,
      );
      showToast(`Status updated to ${nextStatus}.`, 'success');
    } catch (err) {
      showToast(err.message || 'Status update failed.', 'error');
    }
  };

  const handleDeleteIssue = async (issue) => {
    try {
      await deleteIssue(issue.id);
      setIssues((prev) => prev.filter((item) => item.id !== issue.id));
      setSelectedIssue(null);
      showToast('Report removed.', 'success');
    } catch (err) {
      showToast(err.message || 'Failed to delete issue.', 'error');
    }
  };

  const handleExportCsv = () => {
    const headers = [
      'ID',
      'Title',
      'Category',
      'Status',
      'Priority',
      'Upvotes',
      'Locality',
      'Latitude',
      'Longitude',
      'ReporterEmail',
      'CreatedAt',
    ];
    const rows = issues.map((item) => [
      formatIssueId(item.id),
      item.title,
      getCategoryName(item.categoryId),
      item.status,
      item.priority,
      item.upvotes,
      addresses[item.id] || '',
      item.latitude,
      item.longitude,
      item.userEmail,
      item.createdAt,
    ]);

    const csv = [headers, ...rows]
      .map((row) => row.map(escapeCsvCell).join(','))
      .join('\n');

    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `lokify_civic_reports_${new Date().toISOString().slice(0, 10)}.csv`;
    a.click();
    URL.revokeObjectURL(url);
    showToast('Exported civic reports CSV.', 'success');
  };

  const unreadAlertsCount = alerts.filter((a) => !a.read).length;

  return (
    <div className="min-h-screen bg-[#F6F9FC] dark:bg-black text-slate-900 dark:text-[#F5F5F5] transition-colors">
      {/* Startup Welcome Splash */}
      <WelcomeSplash visible={showSplash} onSkip={() => setShowSplash(false)} />

      {/* Main Auth Gate or App Shell */}
      {!currentUser ? (
        <AuthScreen onSuccess={handleAuthSuccess} onNotify={showToast} />
      ) : (
        <>
          <Header
            activeTab={activeTab}
            onTabChange={setActiveTab}
            locality={locality}
            isLocating={isLocating}
            onRefreshLocation={refreshLocation}
            unreadAlertsCount={unreadAlertsCount}
            onOpenReport={() => setReportModalOpen(true)}
            user={currentUser}
            isOfficer={isOfficer}
          />

          <main className="max-w-7xl mx-auto px-4 sm:px-6 pt-5 pb-24 lg:pb-10">
            {activeTab === 'feed' && (
              <FeedScreen
                issues={issues}
                addresses={addresses}
                user={currentUser}
                isOfficer={isOfficer}
                upvotedIds={upvotedIds}
                onToggleUpvote={handleToggleUpvote}
                onSelectIssue={setSelectedIssue}
                onShareIssue={handleShareIssue}
                onExportCsv={handleExportCsv}
                isLoading={isLoadingIssues}
                mapLayer={mapLayer}
                onChangeMapLayer={(next) => {
                  setMapLayer(next);
                  saveStoredMapLayer(next);
                }}
                userLat={userLat}
                userLng={userLng}
                onRefreshLocation={refreshLocation}
              />
            )}

            {activeTab === 'map' && (
              <CivicMap
                issues={issues}
                addresses={addresses}
                userLat={userLat}
                userLng={userLng}
                mapLayer={mapLayer}
                onChangeMapLayer={(next) => {
                  setMapLayer(next);
                  saveStoredMapLayer(next);
                }}
                onSelectIssue={setSelectedIssue}
                onRefreshLocation={refreshLocation}
                upvotedIds={upvotedIds}
                onToggleUpvote={handleToggleUpvote}
              />
            )}

            {activeTab === 'ai' && (
              <LokAiScreen
                issues={issues}
                user={currentUser}
                locality={locality}
                onSelectIssue={setSelectedIssue}
              />
            )}

            {activeTab === 'my_reports' && (
              <MyReportsScreen
                issues={issues}
                addresses={addresses}
                user={currentUser}
                deviceId={deviceId}
                onSelectIssue={setSelectedIssue}
                onOpenReport={() => setReportModalOpen(true)}
                onBackToProfile={() => setActiveTab('profile')}
              />
            )}

            {activeTab === 'alerts' && (
              <AlertsScreen
                alerts={alerts}
                issues={issues}
                onMarkAllRead={() => {
                  const next = alerts.map((a) => ({ ...a, read: true }));
                  setAlerts(next);
                  saveStoredAlerts(next);
                }}
                onClearAll={() => {
                  setAlerts([]);
                  saveStoredAlerts([]);
                }}
                onSelectIssue={setSelectedIssue}
              />
            )}

            {activeTab === 'profile' && (
              <ProfileScreen
                user={currentUser}
                isOfficer={isOfficer}
                issues={issues}
                upvotedIds={upvotedIds}
                followedIds={followedIds}
                darkMode={darkMode}
                onSetDarkMode={setDarkMode}
                onUpdateProfile={(updated) => {
                  if (updated?.isFirebaseSession) {
                    updateFirebaseDisplayName(updated.name);
                  }
                  setCurrentUser(updated);
                  saveStoredUser(updated);
                  showToast('Display name updated.', 'success');
                }}
                onOpenMyReports={() => setActiveTab('my_reports')}
                onOpenAlerts={() => setActiveTab('alerts')}
                onSelectIssue={setSelectedIssue}
                onLogout={handleLogout}
              />
            )}
          </main>

          <BottomNav
            activeTab={activeTab}
            onTabChange={setActiveTab}
            onOpenReport={() => setReportModalOpen(true)}
          />

          <ReportModal
            isOpen={reportModalOpen}
            onClose={() => setReportModalOpen(false)}
            user={currentUser}
            deviceId={deviceId}
            issues={issues}
            defaultLat={userLat}
            defaultLng={userLng}
            defaultLocality={locality}
            onCreated={handleIssueCreated}
            onSelectExistingIssue={setSelectedIssue}
            onNotify={showToast}
          />

          <IssueDetailModal
            issue={selectedIssue}
            address={selectedIssue ? addresses[selectedIssue.id] : ''}
            onClose={() => setSelectedIssue(null)}
            isOfficer={isOfficer}
            isUpvoted={Boolean(selectedIssue && upvotedIds.has(selectedIssue.id))}
            isFollowed={Boolean(selectedIssue && followedIds.has(selectedIssue.id))}
            onToggleUpvote={handleToggleUpvote}
            onToggleFollow={handleToggleFollow}
            onShare={handleShareIssue}
            onStatusChange={handleStatusChange}
            onDeleteIssue={handleDeleteIssue}
          />
        </>
      )}

      {/* Floating Toast Notification */}
      {toast && (
        <div className="fixed bottom-20 lg:bottom-6 right-4 z-[60] max-w-sm">
          <div className="flex items-center gap-2.5 px-4 py-3 rounded-2xl bg-slate-900 dark:bg-[#141414] text-white shadow-2xl border border-slate-700 dark:border-neutral-800 text-xs font-semibold">
            {toast.type === 'success' ? (
              <CheckCircle2 className="w-4 h-4 text-emerald-400 shrink-0" />
            ) : toast.type === 'warning' || toast.type === 'error' ? (
              <AlertTriangle className="w-4 h-4 text-amber-400 shrink-0" />
            ) : (
              <Info className="w-4 h-4 text-sky-400 shrink-0" />
            )}
            <span>{toast.message}</span>
            <button
              type="button"
              onClick={() => setToast(null)}
              className="ml-1 text-slate-400 dark:text-neutral-400 hover:text-white"
            >
              <X className="w-3.5 h-3.5" />
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
