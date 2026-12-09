import React from 'react';
import { Bell, CheckCheck, Trash2, ArrowUpRight } from 'lucide-react';
import { getRelativeTime } from '../lib/civic';

/**
 * Notifications & Activity Alert center synced with real submission, upvote, and status events.
 */
export default function AlertsScreen({
  alerts,
  issues,
  onMarkAllRead,
  onClearAll,
  onSelectIssue,
}) {
  return (
    <div className="max-w-3xl mx-auto space-y-4">
      <div className="bg-white dark:bg-[#141414] rounded-3xl border border-slate-200 dark:border-neutral-800 p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-3 shadow-sm">
        <div>
          <h2 className="text-xl font-extrabold text-slate-900 dark:text-white">
            Civic Activity Alerts
          </h2>
          <p className="text-xs text-slate-500 dark:text-neutral-400 mt-0.5">
            Real-time updates for reports you follow, submit, or verify
          </p>
        </div>

        {alerts.length > 0 && (
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={onMarkAllRead}
              className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sky-50 dark:bg-sky-900/30 text-[#0077B6] dark:text-[#38BDF8] text-xs font-bold hover:bg-sky-100"
            >
              <CheckCheck className="w-3.5 h-3.5" />
              <span>Mark all read</span>
            </button>
            <button
              type="button"
              onClick={onClearAll}
              className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-slate-100 dark:bg-[#222222] text-slate-600 dark:text-neutral-300 text-xs font-bold hover:text-rose-600"
            >
              <Trash2 className="w-3.5 h-3.5" />
              <span>Clear</span>
            </button>
          </div>
        )}
      </div>

      {alerts.length === 0 ? (
        <div className="bg-white dark:bg-[#141414] rounded-3xl border border-slate-200 dark:border-neutral-800 p-10 text-center">
          <Bell className="w-10 h-10 text-[#0077B6] mx-auto mb-3 opacity-75" />
          <h3 className="text-base font-bold text-slate-900 dark:text-white">
            You&apos;re all caught up
          </h3>
          <p className="text-xs text-slate-500 dark:text-neutral-400 mt-1">
            Notifications appear here whenever a followed issue changes status or you submit a civic report.
          </p>
        </div>
      ) : (
        <div className="space-y-2.5">
          {alerts.map((alert) => {
            const linkedIssue = issues.find(
              (i) => String(i.id) === String(alert.issueId),
            );
            return (
              <div
                key={alert.id}
                onClick={() => linkedIssue && onSelectIssue(linkedIssue)}
                className={`rounded-2xl p-4 border transition-all flex items-start justify-between gap-3 ${
                  linkedIssue ? 'cursor-pointer hover:border-[#0077B6]/50' : ''
                } ${
                  alert.read
                    ? 'bg-white dark:bg-[#141414] border-slate-200 dark:border-neutral-800'
                    : 'bg-sky-50/70 dark:bg-sky-900/20 border-sky-200 dark:border-sky-800'
                }`}
              >
                <div className="flex items-start gap-3">
                  <span
                    className={`mt-1 w-2.5 h-2.5 rounded-full shrink-0 ${
                      alert.read ? 'bg-slate-300 dark:bg-neutral-600' : 'bg-[#0077B6]'
                    }`}
                  />
                  <div>
                    <p className="text-sm font-bold text-slate-900 dark:text-white">
                      {alert.title}
                    </p>
                    <p className="text-xs text-slate-600 dark:text-neutral-300 mt-0.5">
                      {alert.body}
                    </p>
                    <p className="text-[11px] text-slate-400 dark:text-neutral-500 mt-1">
                      {getRelativeTime(alert.createdAt)}
                    </p>
                  </div>
                </div>
                {linkedIssue && (
                  <ArrowUpRight className="w-4 h-4 text-[#0077B6] shrink-0 mt-1" />
                )}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
