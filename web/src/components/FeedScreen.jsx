import React, { useMemo, useState } from 'react';
import {
  Search,
  ThumbsUp,
  Share2,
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
import { StatusBadge } from './CommonUI';

/**
 * Community Feed & Officer Command Bar with search, category filters, and CSV export.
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
}) {
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState(0); // 0 = All

  const filteredIssues = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return issues.filter((item) => {
      if (selectedCategory !== 0 && Number(item.categoryId) !== selectedCategory) {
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
  }, [issues, searchQuery, selectedCategory, addresses]);

  const resetFilters = () => {
    setSearchQuery('');
    setSelectedCategory(0);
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

      {/* Search Bar */}
      <div className="relative">
        <Search className="w-4 h-4 text-slate-400 absolute left-4 top-1/2 -translate-y-1/2" />
        <input
          type="text"
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
          placeholder="Search by issue title, locality, category, or LKF ID..."
          className="w-full pl-11 pr-4 py-3 rounded-2xl bg-white dark:bg-[#141414] border border-slate-200 dark:border-neutral-800 text-sm text-slate-900 dark:text-white placeholder:text-slate-400 dark:placeholder:text-neutral-500 focus:outline-none focus:ring-2 focus:ring-[#0077B6] shadow-sm"
        />
      </div>

      {/* Category Filter Chips */}
      <div className="flex items-center gap-2 overflow-x-auto pb-1 no-scrollbar">
        <button
          type="button"
          onClick={() => setSelectedCategory(0)}
          className={`px-3.5 py-2 rounded-full text-xs font-semibold whitespace-nowrap border transition-colors ${
            selectedCategory === 0
              ? 'bg-[#0077B6] text-white border-[#0077B6]'
              : 'bg-white dark:bg-[#141414] text-slate-600 dark:text-neutral-300 border-slate-200 dark:border-neutral-800 hover:border-[#0077B6]'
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
                  : 'bg-white dark:bg-[#141414] text-slate-600 dark:text-neutral-300 border-slate-200 dark:border-neutral-800 hover:border-[#0077B6]'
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
              className="h-72 rounded-3xl bg-white dark:bg-[#141414] border border-slate-200 dark:border-neutral-800 animate-pulse"
            />
          ))}
        </div>
      ) : filteredIssues.length === 0 ? (
        <div className="rounded-3xl bg-white dark:bg-[#141414] border border-slate-200 dark:border-neutral-800 p-10 text-center">
          <Sparkles className="w-10 h-10 text-[#0077B6] mx-auto mb-3 opacity-80" />
          <h3 className="text-base font-bold text-slate-900 dark:text-white">
            No matching civic reports
          </h3>
          <p className="text-xs text-slate-500 dark:text-neutral-400 mt-1 max-w-md mx-auto">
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
            const upvoted = upvotedIds.has(issue.id);
            const isMine =
              user?.email &&
              issue.userEmail &&
              user.email.toLowerCase() === issue.userEmail.toLowerCase();

            return (
              <article
                key={issue.id}
                onClick={() => onSelectIssue(issue)}
                className="group bg-white dark:bg-[#141414] rounded-3xl border border-slate-200/80 dark:border-neutral-800 overflow-hidden shadow-sm hover:shadow-xl hover:border-[#0077B6]/40 transition-all cursor-pointer flex flex-col"
              >
                {/* Hero Photo */}
                <div className="relative h-48 bg-slate-100 dark:bg-[#0B0B0B] overflow-hidden">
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
                  <div className="absolute bottom-2.5 left-3 px-2.5 py-1 rounded-full bg-black/70 backdrop-blur-sm text-white text-[10px] font-bold">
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
                  <p className="mt-1 text-xs text-slate-600 dark:text-neutral-300 line-clamp-2 flex-1">
                    {issue.description || 'Civic hazard reported via Lokify.'}
                  </p>

                  {/* Relative time */}
                  <div className="mt-3 pt-3 border-t border-slate-100 dark:border-neutral-800 flex items-center justify-end gap-2 text-[11px] text-slate-500 dark:text-neutral-400">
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
                          : 'bg-slate-100 dark:bg-[#222222] text-slate-700 dark:text-neutral-200 hover:bg-sky-50 dark:hover:bg-sky-900/30 hover:text-[#0077B6]'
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
                      className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-semibold text-slate-500 dark:text-neutral-300 hover:bg-slate-100 dark:hover:bg-[#222222] transition-colors"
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
