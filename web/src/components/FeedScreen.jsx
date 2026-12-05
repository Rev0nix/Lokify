import React, { useMemo, useState } from 'react';
import {
  Search,
  List,
  Map as MapIcon,
  ThumbsUp,
  Share2,
  MapPin,
  Download,
  RotateCcw,
  ShieldCheck,
  Sparkles,
  Clock,
} from 'lucide-react';
import {
  CIVIC_CATEGORIES,
  getCategoryName,
  getCategoryIllustrationUrl,
  getRelativeTime,
  formatIssueId,
} from '../lib/civic';
import { StatusBadge, PriorityBadge } from './CommonUI';
import CivicMap from './CivicMap';

/**
 * Community Feed & Officer Command Bar with search, status/category filters, List/Map toggle, and CSV export.
 */
export default function FeedScreen({
  issues,
  addresses,
  user,
  isOfficer,
  upvotedIds,
  onToggleUpvote,
  onSelectIssue,
  onShareIssue,
  onExportCsv,
  isLoading,
  mapLayer,
  onChangeMapLayer,
  userLat,
  userLng,
  onRefreshLocation,
}) {
  const [viewMode, setViewMode] = useState('list'); // 'list' | 'map'
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState(0); // 0 = All
  const [selectedStatus, setSelectedStatus] = useState('all'); // 'all' | 'open' | 'active' | 'fixed'

  const stats = useMemo(() => {
    let open = 0;
    let active = 0;
    let fixed = 0;
    issues.forEach((item) => {
      const s = (item.status || 'Open').toLowerCase();
      if (s === 'fixed' || s === 'resolved') fixed += 1;
      else if (s === 'in progress' || s === 'under review') active += 1;
      else open += 1;
    });
    return { total: issues.length, open, active, fixed };
  }, [issues]);

  const filteredIssues = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return issues.filter((item) => {
      if (selectedCategory !== 0 && Number(item.categoryId) !== selectedCategory) {
        return false;
      }

      const s = (item.status || 'Open').toLowerCase();
      if (selectedStatus === 'open' && (s === 'fixed' || s === 'resolved' || s === 'in progress' || s === 'under review')) {
        return false;
      }
      if (selectedStatus === 'active' && s !== 'in progress' && s !== 'under review') {
        return false;
      }
      if (selectedStatus === 'fixed' && s !== 'fixed' && s !== 'resolved') {
        return false;
      }

      if (!q) return true;
      const addr = (addresses[item.id] || '').toLowerCase();
      const cat = getCategoryName(item.categoryId).toLowerCase();
      const idStr = formatIssueId(item.id).toLowerCase();
      return (
        item.title.toLowerCase().includes(q) ||
        item.description.toLowerCase().includes(q) ||
        addr.includes(q) ||
        cat.includes(q) ||
        idStr.includes(q)
      );
    });
  }, [issues, searchQuery, selectedCategory, selectedStatus, addresses]);

  const resetFilters = () => {
    setSearchQuery('');
    setSelectedCategory(0);
    setSelectedStatus('all');
  };

  return (
    <div className="space-y-5">
      {/* Officer Command Banner (only rendered for Ward Officer / Admin accounts) */}
      {isOfficer && (
        <div className="rounded-3xl bg-gradient-to-r from-[#0077B6] to-[#0284C7] text-white p-4 sm:p-5 shadow-lg shadow-sky-900/15 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="flex items-start sm:items-center gap-3">
            <div className="w-11 h-11 rounded-2xl bg-white/15 backdrop-blur flex items-center justify-center shrink-0">
              <ShieldCheck className="w-6 h-6" />
            </div>
            <div>
              <h2 className="text-sm sm:text-base font-extrabold tracking-tight">
                BBMP Ward Officer Dashboard Active
              </h2>
              <p className="text-xs text-sky-100 mt-0.5">
                Inspect issues to update official status, notify reporters by email, or export ward reports.
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={onExportCsv}
            className="inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-full bg-white text-[#0077B6] hover:bg-sky-50 text-xs font-bold shadow-sm shrink-0 transition-colors"
          >
            <Download className="w-4 h-4" />
            <span>Export CSV ({filteredIssues.length})</span>
          </button>
        </div>
      )}

      {/* Summary Stat Cards */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
        {[
          {
            id: 'all',
            label: 'Total Issues',
            count: stats.total,
            accent: 'text-[#0077B6] dark:text-[#38BDF8]',
            ring: selectedStatus === 'all' ? 'ring-2 ring-[#0077B6]' : '',
          },
          {
            id: 'open',
            label: 'Open',
            count: stats.open,
            accent: 'text-rose-600 dark:text-rose-400',
            ring: selectedStatus === 'open' ? 'ring-2 ring-rose-500' : '',
          },
          {
            id: 'active',
            label: 'Active Work',
            count: stats.active,
            accent: 'text-amber-600 dark:text-amber-400',
            ring: selectedStatus === 'active' ? 'ring-2 ring-amber-500' : '',
          },
          {
            id: 'fixed',
            label: 'Fixed',
            count: stats.fixed,
            accent: 'text-emerald-600 dark:text-emerald-400',
            ring: selectedStatus === 'fixed' ? 'ring-2 ring-emerald-500' : '',
          },
        ].map((card) => (
          <button
            key={card.id}
            type="button"
            onClick={() =>
              setSelectedStatus((prev) => (prev === card.id ? 'all' : card.id))
            }
            className={`text-left bg-white dark:bg-[#152038] rounded-2xl p-4 border border-slate-200/80 dark:border-slate-800 shadow-sm hover:shadow-md transition-all ${card.ring}`}
          >
            <p className="text-xs font-semibold text-slate-500 dark:text-slate-400">
              {card.label}
            </p>
            <p className={`text-2xl sm:text-3xl font-extrabold mt-1 ${card.accent}`}>
              {card.count}
            </p>
          </button>
        ))}
      </div>

      {/* Search Bar + List / Map Toggle */}
      <div className="flex flex-col sm:flex-row gap-3">
        <div className="relative flex-1">
          <Search className="w-4 h-4 text-slate-400 absolute left-4 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search by issue title, locality, category, or LKF ID..."
            className="w-full pl-11 pr-4 py-3 rounded-2xl bg-white dark:bg-[#152038] border border-slate-200 dark:border-slate-800 text-sm text-slate-900 dark:text-white placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-[#0077B6] shadow-sm"
          />
        </div>

        <div className="inline-flex p-1 rounded-2xl bg-white dark:bg-[#152038] border border-slate-200 dark:border-slate-800 shadow-sm self-start sm:self-auto">
          <button
            type="button"
            onClick={() => setViewMode('list')}
            className={`inline-flex items-center gap-1.5 px-4 py-2 rounded-xl text-xs font-bold transition-colors ${
              viewMode === 'list'
                ? 'bg-[#0077B6] text-white'
                : 'text-slate-600 dark:text-slate-300 hover:bg-slate-50 dark:hover:bg-[#1E2E4F]'
            }`}
          >
            <List className="w-4 h-4" />
            <span>List</span>
          </button>
          <button
            type="button"
            onClick={() => setViewMode('map')}
            className={`inline-flex items-center gap-1.5 px-4 py-2 rounded-xl text-xs font-bold transition-colors ${
              viewMode === 'map'
                ? 'bg-[#0077B6] text-white'
                : 'text-slate-600 dark:text-slate-300 hover:bg-slate-50 dark:hover:bg-[#1E2E4F]'
            }`}
          >
            <MapIcon className="w-4 h-4" />
            <span>Map</span>
          </button>
        </div>
      </div>

      {/* Category Filter Chips */}
      <div className="flex items-center gap-2 overflow-x-auto pb-1 no-scrollbar">
        <button
          type="button"
          onClick={() => setSelectedCategory(0)}
          className={`px-3.5 py-2 rounded-full text-xs font-semibold whitespace-nowrap border transition-colors ${
            selectedCategory === 0
              ? 'bg-[#0077B6] text-white border-[#0077B6]'
              : 'bg-white dark:bg-[#152038] text-slate-600 dark:text-slate-300 border-slate-200 dark:border-slate-700 hover:border-[#0077B6]'
          }`}
        >
          All Categories
        </button>
        {CIVIC_CATEGORIES.map((cat) => {
          const active = selectedCategory === cat.id;
          return (
            <button
              key={cat.id}
              type="button"
              onClick={() => setSelectedCategory(active ? 0 : cat.id)}
              className={`px-3.5 py-2 rounded-full text-xs font-semibold whitespace-nowrap border transition-colors ${
                active
                  ? 'bg-[#0077B6] text-white border-[#0077B6]'
                  : 'bg-white dark:bg-[#152038] text-slate-600 dark:text-slate-300 border-slate-200 dark:border-slate-700 hover:border-[#0077B6]'
              }`}
            >
              {cat.label}
            </button>
          );
        })}
      </div>

      {/* Content Area */}
      {isLoading && issues.length === 0 ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {[1, 2, 3].map((n) => (
            <div
              key={n}
              className="h-72 rounded-3xl bg-white dark:bg-[#152038] border border-slate-200 dark:border-slate-800 animate-pulse"
            />
          ))}
        </div>
      ) : viewMode === 'map' ? (
        <CivicMap
          issues={filteredIssues}
          addresses={addresses}
          userLat={userLat}
          userLng={userLng}
          mapLayer={mapLayer}
          onChangeMapLayer={onChangeMapLayer}
          onSelectIssue={onSelectIssue}
          onRefreshLocation={onRefreshLocation}
          upvotedIds={upvotedIds}
          onToggleUpvote={onToggleUpvote}
          compactHeight
        />
      ) : filteredIssues.length === 0 ? (
        <div className="rounded-3xl bg-white dark:bg-[#152038] border border-slate-200 dark:border-slate-800 p-10 text-center">
          <Sparkles className="w-10 h-10 text-[#0077B6] mx-auto mb-3 opacity-80" />
          <h3 className="text-base font-bold text-slate-900 dark:text-white">
            No matching civic reports
          </h3>
          <p className="text-xs text-slate-500 dark:text-slate-400 mt-1 max-w-md mx-auto">
            Try clearing your search query or switching category and status filters to view all neighborhood reports.
          </p>
          <button
            type="button"
            onClick={resetFilters}
            className="mt-4 inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-[#0077B6] hover:bg-[#005F92] text-white text-xs font-bold transition-colors"
          >
            <RotateCcw className="w-3.5 h-3.5" />
            <span>Reset Filters</span>
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
          {filteredIssues.map((issue) => {
            const addr =
              addresses[issue.id] ||
              `${issue.latitude?.toFixed(4)}, ${issue.longitude?.toFixed(4)}`;
            const upvoted = upvotedIds.has(issue.id);
            const isMine =
              user?.email &&
              issue.userEmail &&
              user.email.toLowerCase() === issue.userEmail.toLowerCase();

            return (
              <article
                key={issue.id}
                onClick={() => onSelectIssue(issue)}
                className="group bg-white dark:bg-[#152038] rounded-3xl border border-slate-200/80 dark:border-slate-800 overflow-hidden shadow-sm hover:shadow-xl hover:border-[#0077B6]/40 transition-all cursor-pointer flex flex-col"
              >
                {/* Hero Photo */}
                <div className="relative h-48 bg-slate-100 dark:bg-[#0E182D] overflow-hidden">
                  <img
                    src={
                      issue.photoUrl || getCategoryIllustrationUrl(issue.categoryId)
                    }
                    alt={issue.title}
                    loading="lazy"
                    className="w-full h-full object-cover group-hover:scale-[1.03] transition-transform duration-300"
                  />
                  <div className="absolute top-3 left-3 flex items-center gap-1.5">
                    <StatusBadge status={issue.status} />
                  </div>
                  <div className="absolute top-3 right-3">
                    <PriorityBadge priority={issue.priority} />
                  </div>
                  <div className="absolute bottom-2.5 left-3 px-2.5 py-1 rounded-full bg-slate-950/65 backdrop-blur-sm text-white text-[10px] font-bold">
                    {formatIssueId(issue.id)} • {getCategoryName(issue.categoryId)}
                  </div>
                  {isMine && (
                    <div className="absolute bottom-2.5 right-3 px-2 py-0.5 rounded-full bg-[#0077B6] text-white text-[10px] font-bold">
                      Yours
                    </div>
                  )}
                </div>

                {/* Card Body */}
                <div className="p-4 flex-1 flex flex-col">
                  <h3 className="text-base font-bold text-slate-900 dark:text-white line-clamp-1 group-hover:text-[#0077B6] dark:group-hover:text-[#38BDF8] transition-colors">
                    {issue.title}
                  </h3>
                  <p className="mt-1 text-xs text-slate-600 dark:text-slate-300 line-clamp-2 flex-1">
                    {issue.description || 'Civic hazard reported via Lokify.'}
                  </p>

                  {/* Location & Relative time */}
                  <div className="mt-3 pt-3 border-t border-slate-100 dark:border-slate-800 flex items-center justify-between gap-2 text-[11px] text-slate-500 dark:text-slate-400">
                    <span className="inline-flex items-center gap-1 min-w-0 truncate">
                      <MapPin className="w-3.5 h-3.5 text-[#0077B6] shrink-0" />
                      <span className="truncate">{addr}</span>
                    </span>
                    <span className="inline-flex items-center gap-1 shrink-0">
                      <Clock className="w-3 h-3" />
                      <span>{getRelativeTime(issue.createdAt)}</span>
                    </span>
                  </div>

                  {/* Actions */}
                  <div className="mt-3 flex items-center justify-between gap-2">
                    <button
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        onToggleUpvote(issue);
                      }}
                      className={`inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full text-xs font-bold transition-colors ${
                        upvoted
                          ? 'bg-[#0077B6] text-white shadow-sm'
                          : 'bg-slate-100 dark:bg-[#1C2A48] text-slate-700 dark:text-slate-200 hover:bg-sky-50 dark:hover:bg-sky-900/30 hover:text-[#0077B6]'
                      }`}
                    >
                      <ThumbsUp className="w-3.5 h-3.5" />
                      <span>
                        {upvoted ? 'Upvoted' : 'Upvote'} ({issue.upvotes})
                      </span>
                    </button>

                    <button
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        onShareIssue(issue);
                      }}
                      aria-label="Share issue"
                      className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-semibold text-slate-500 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-[#1C2A48] transition-colors"
                    >
                      <Share2 className="w-3.5 h-3.5" />
                      <span>Share</span>
                    </button>
                  </div>
                </div>
              </article>
            );
          })}
        </div>
      )}
    </div>
  );
}
