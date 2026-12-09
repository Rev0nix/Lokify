import React, { useMemo } from 'react';
import { FileText, Plus, MapPin, Clock, ThumbsUp } from 'lucide-react';
import {
  getCategoryName,
  getCategoryIllustrationUrl,
  getRelativeTime,
  formatIssueId,
} from '../lib/civic';
import { StatusBadge, PriorityBadge } from './CommonUI';

/**
 * Citizen's personal submitted civic reports view.
 */
export default function MyReportsScreen({
  issues,
  addresses,
  user,
  deviceId,
  onSelectIssue,
  onOpenReport,
  onBackToProfile,
}) {
  const myIssues = useMemo(() => {
    const email = (user?.email || '').toLowerCase();
    return issues.filter((item) => {
      const matchEmail =
        email && item.userEmail && item.userEmail.toLowerCase() === email;
      const matchDevice = deviceId && item.deviceId === deviceId;
      return matchEmail || matchDevice;
    });
  }, [issues, user?.email, deviceId]);

  const resolvedCount = myIssues.filter((i) =>
    ['fixed', 'resolved'].includes((i.status || '').toLowerCase()),
  ).length;

  return (
    <div className="space-y-5">
      <div className="bg-white dark:bg-[#141414] rounded-3xl border border-slate-200 dark:border-neutral-800 p-5 sm:p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4 shadow-sm">
        <div>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={onBackToProfile}
              className="text-xs font-bold text-[#0077B6] dark:text-[#38BDF8] hover:underline"
            >
              Profile
            </button>
            <span className="text-xs text-slate-400 dark:text-neutral-500">/</span>
            <span className="text-xs font-bold text-slate-500 dark:text-neutral-400">My Reports</span>
          </div>
          <h2 className="text-xl font-extrabold text-slate-900 dark:text-white mt-1">
            My Civic Submissions
          </h2>
          <p className="text-xs text-slate-500 dark:text-neutral-400 mt-0.5">
            {myIssues.length} submitted • {resolvedCount} fixed by ward teams
          </p>
        </div>

        <button
          type="button"
          onClick={onOpenReport}
          className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-full bg-[#0077B6] hover:bg-[#005F92] text-white text-xs font-bold shadow-md self-start sm:self-auto"
        >
          <Plus className="w-4 h-4" />
          <span>New Report</span>
        </button>
      </div>

      {myIssues.length === 0 ? (
        <div className="bg-white dark:bg-[#141414] rounded-3xl border border-slate-200 dark:border-neutral-800 p-10 text-center">
          <FileText className="w-10 h-10 text-[#0077B6] mx-auto mb-3 opacity-80" />
          <h3 className="text-base font-bold text-slate-900 dark:text-white">
            You haven&apos;t reported any issues yet
          </h3>
          <p className="text-xs text-slate-500 dark:text-neutral-400 mt-1 max-w-md mx-auto">
            Spot a pothole, broken streetlight, or garbage pile? Tap the ocean-blue + button to report it directly to ward engineers.
          </p>
          <button
            type="button"
            onClick={onOpenReport}
            className="mt-4 inline-flex items-center gap-1.5 px-5 py-2.5 rounded-full bg-[#0077B6] hover:bg-[#005F92] text-white text-xs font-bold"
          >
            <Plus className="w-4 h-4" />
            <span>Submit Your First Report</span>
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {myIssues.map((issue) => (
            <article
              key={issue.id}
              onClick={() => onSelectIssue(issue)}
              className="bg-white dark:bg-[#141414] rounded-3xl border border-slate-200 dark:border-neutral-800 p-4 flex gap-4 cursor-pointer hover:border-[#0077B6]/50 hover:shadow-md transition-all"
            >
              <img
                src={issue.photoUrl || getCategoryIllustrationUrl(issue.categoryId)}
                alt={issue.title}
                className="w-24 h-24 rounded-2xl object-cover shrink-0 bg-slate-100 dark:bg-neutral-900"
              />
              <div className="flex-1 min-w-0">
                <div className="flex items-center justify-between gap-2">
                  <span className="text-[10px] font-bold text-[#0077B6] dark:text-[#38BDF8]">
                    {formatIssueId(issue.id)} • {getCategoryName(issue.categoryId)}
                  </span>
                  <PriorityBadge priority={issue.priority} />
                </div>
                <h3 className="text-sm font-bold text-slate-900 dark:text-white truncate mt-1">
                  {issue.title}
                </h3>
                <p className="text-xs text-slate-500 dark:text-neutral-400 flex items-center gap-1 truncate mt-1">
                  <MapPin className="w-3 h-3 text-[#0077B6] shrink-0" />
                  <span className="truncate">
                    {addresses[issue.id] ||
                      `${issue.latitude?.toFixed(4)}, ${issue.longitude?.toFixed(4)}`}
                  </span>
                </p>
                <div className="mt-2.5 flex items-center justify-between gap-2">
                  <StatusBadge status={issue.status} />
                  <div className="flex items-center gap-3 text-[11px] text-slate-500 dark:text-neutral-400">
                    <span className="inline-flex items-center gap-1">
                      <ThumbsUp className="w-3 h-3" /> {issue.upvotes}
                    </span>
                    <span className="inline-flex items-center gap-1">
                      <Clock className="w-3 h-3" /> {getRelativeTime(issue.createdAt)}
                    </span>
                  </div>
                </div>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
