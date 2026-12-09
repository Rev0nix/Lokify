import React from 'react';
import {
  MapPin,
  RefreshCw,
  Bell,
  Home,
  Map as MapIcon,
  Plus,
  Bot,
  User,
  Download,
  ShieldCheck,
  X,
} from 'lucide-react';
import { getStatusBadgeClasses, buildAvatarUrl } from '../lib/civic';

/**
 * Lokify crest logo rendered from local public asset with graceful SVG fallback.
 */
export function LokifyLogo({ size = 40, className = '' }) {
  return (
    <img
      src="./lokify_logo.png"
      alt="Lokify"
      style={{ width: size, height: size }}
      className={`rounded-2xl object-contain shrink-0 ${className}`}
      onError={(e) => {
        e.currentTarget.style.display = 'none';
      }}
    />
  );
}

/**
 * Authentic 4-color Google G badge used inside the Google sign-in button and chooser.
 */
export function GoogleGLogo({ size = 20 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" aria-hidden="true">
      <path
        fill="#4285F4"
        d="M23.745 12.27c0-.7-.06-1.4-.19-2.07H12v4.51h6.6c-.29 1.52-1.14 2.82-2.4 3.68v3.05h3.88c2.27-2.09 3.665-5.17 3.665-9.17Z"
      />
      <path
        fill="#34A853"
        d="M12 24c3.24 0 5.95-1.08 7.93-2.91l-3.88-3.05c-1.08.72-2.45 1.16-4.05 1.16-3.12 0-5.77-2.11-6.72-4.96H1.29v3.14C3.26 21.3 7.31 24 12 24Z"
      />
      <path
        fill="#FBBC05"
        d="M5.28 14.24c-.24-.72-.38-1.49-.38-2.24s.14-1.52.38-2.24V6.62H1.29C.47 8.24 0 10.06 0 12s.47 3.76 1.29 5.38l3.99-3.14Z"
      />
      <path
        fill="#EA4335"
        d="M12 4.75c1.77 0 3.35.61 4.6 1.8l3.42-3.42C17.95 1.19 15.24 0 12 0 7.31 0 3.26 2.7 1.29 6.62l3.99 3.14c.95-2.85 3.6-4.96 6.72-4.96Z"
      />
    </svg>
  );
}

/**
 * Status pill matching Android's Reported / Under Review / In Progress / Fixed badges.
 */
export function StatusBadge({ status }) {
  const { label, badgeCls, dotCls } = getStatusBadgeClasses(status);
  return (
    <span
      className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[11px] font-semibold tracking-wide ${badgeCls}`}
    >
      <span className={`w-1.5 h-1.5 rounded-full ${dotCls}`} />
      {label}
    </span>
  );
}

/**
 * Urgency chip for AI-scored priority.
 */
export function PriorityBadge({ priority }) {
  const p = (priority || 'Medium').toLowerCase();
  let cls =
    'bg-sky-50 text-[#0077B6] border border-sky-200 dark:bg-sky-900/30 dark:text-sky-300 dark:border-sky-800';
  if (p === 'critical') {
    cls =
      'bg-rose-50 text-rose-700 border border-rose-200 dark:bg-rose-900/30 dark:text-rose-300 dark:border-rose-800';
  } else if (p === 'high') {
    cls =
      'bg-amber-50 text-amber-700 border border-amber-200 dark:bg-amber-900/30 dark:text-amber-300 dark:border-amber-800';
  }
  return (
    <span
      className={`inline-flex items-center px-2 py-0.5 rounded-md text-[10px] font-bold uppercase tracking-wider ${cls}`}
    >
      {priority || 'Medium'}
    </span>
  );
}

/**
 * Responsive application top header with Desktop tab navigation + Mobile locality & alerts bar.
 */
export function Header({
  activeTab,
  onTabChange,
  locality,
  isLocating,
  onRefreshLocation,
  unreadAlertsCount,
  onOpenReport,
  user,
  isOfficer,
}) {
  const navItems = [
    { id: 'feed', label: 'Community Feed', icon: Home },
    { id: 'map', label: 'Live Map', icon: MapIcon },
    { id: 'ai', label: 'Lok AI', icon: Bot },
    { id: 'alerts', label: 'Alerts', icon: Bell, badge: unreadAlertsCount },
    { id: 'profile', label: 'Profile', icon: User },
  ];

  return (
    <header className="sticky top-0 z-30 bg-white/95 dark:bg-[#0A0A0A]/95 backdrop-blur-md border-b border-slate-200/80 dark:border-neutral-800 transition-colors">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 h-16 flex items-center justify-between gap-3">
        {/* Left: Brand & Locality pill */}
        <div className="flex items-center gap-3 min-w-0">
          <button
            type="button"
            onClick={() => onTabChange('feed')}
            className="flex items-center gap-2.5 text-left focus:outline-none group"
          >
            <LokifyLogo size={38} className="shadow-sm group-hover:scale-105 transition-transform" />
            <div className="hidden xs:block sm:block">
              <div className="flex items-center gap-1.5">
                <span className="text-lg font-extrabold tracking-tight text-slate-900 dark:text-white">
                  Lokify
                </span>
                {isOfficer && (
                  <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-bold bg-[#0077B6]/10 text-[#0077B6] dark:bg-sky-400/20 dark:text-sky-300">
                    <ShieldCheck className="w-3 h-3" />
                    Officer
                  </span>
                )}
              </div>
              <p className="text-[11px] font-medium text-slate-500 dark:text-neutral-400 -mt-0.5 hidden sm:block">
                Report • Track • Improve
              </p>
            </div>
          </button>

          {/* GPS Locality Pill */}
          <button
            type="button"
            onClick={onRefreshLocation}
            title="Refresh current GPS locality"
            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-slate-100 hover:bg-sky-50 dark:bg-[#161616] dark:hover:bg-[#222222] text-slate-700 dark:text-neutral-200 text-xs font-semibold border border-slate-200/70 dark:border-neutral-800 transition-colors max-w-[190px] sm:max-w-[230px]"
          >
            <MapPin className="w-3.5 h-3.5 text-[#0077B6] dark:text-[#38BDF8] shrink-0" />
            <span className="truncate">{locality || 'Bengaluru'}</span>
            <RefreshCw
              className={`w-3 h-3 text-slate-400 shrink-0 ${isLocating ? 'animate-spin text-[#0077B6]' : ''}`}
            />
          </button>
        </div>

        {/* Center: Desktop Navigation Tabs */}
        <nav className="hidden lg:flex items-center gap-1 bg-slate-100/80 dark:bg-[#161616] p-1 rounded-2xl border border-slate-200/60 dark:border-neutral-800">
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = activeTab === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => onTabChange(item.id)}
                className={`relative flex items-center gap-2 px-3.5 py-2 rounded-xl text-xs font-semibold transition-all ${
                  active
                    ? 'bg-[#0077B6] text-white shadow-sm'
                    : 'text-slate-600 dark:text-neutral-300 hover:text-[#0077B6] dark:hover:text-sky-300 hover:bg-white/70 dark:hover:bg-[#222222]'
                }`}
              >
                <Icon className="w-4 h-4" />
                <span>{item.label}</span>
                {item.badge > 0 && (
                  <span
                    className={`px-1.5 py-0.2 rounded-full text-[10px] font-bold ${
                      active ? 'bg-white text-[#0077B6]' : 'bg-rose-500 text-white'
                    }`}
                  >
                    {item.badge > 99 ? '99+' : item.badge}
                  </span>
                )}
              </button>
            );
          })}
        </nav>

        {/* Right: Report CTA + Alerts shortcut + APK link */}
        <div className="flex items-center gap-2">
          <a
            href="https://github.com/Rev0nix/Lokify/releases/latest"
            target="_blank"
            rel="noopener noreferrer"
            title="Download Lokify Android APK"
            className="hidden md:inline-flex items-center gap-1.5 px-3 py-2 rounded-xl text-xs font-semibold border border-slate-200 dark:border-neutral-800 text-slate-700 dark:text-neutral-200 hover:border-[#0077B6] hover:text-[#0077B6] dark:hover:text-sky-300 transition-colors"
          >
            <Download className="w-3.5 h-3.5" />
            <span>Android App</span>
          </a>

          <button
            type="button"
            onClick={onOpenReport}
            className="hidden sm:inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-[#0077B6] hover:bg-[#005F92] text-white text-xs font-bold shadow-md shadow-sky-900/15 transition-all active:scale-95"
          >
            <Plus className="w-4 h-4 stroke-[2.5]" />
            <span>Report Issue</span>
          </button>

          {/* Mobile notification bell */}
          <button
            type="button"
            onClick={() => onTabChange('alerts')}
            aria-label="Alerts"
            className="lg:hidden relative p-2 rounded-full bg-slate-100 dark:bg-[#161616] text-slate-700 dark:text-neutral-200 hover:bg-sky-50 dark:hover:bg-[#222222] transition-colors"
          >
            <Bell className="w-5 h-5" />
            {unreadAlertsCount > 0 && (
              <span className="absolute -top-0.5 -right-0.5 min-w-[18px] h-[18px] px-1 rounded-full bg-rose-500 text-white text-[10px] font-bold flex items-center justify-center">
                {unreadAlertsCount > 9 ? '9+' : unreadAlertsCount}
              </span>
            )}
          </button>

          {/* Quick Avatar -> Profile */}
          <button
            type="button"
            onClick={() => onTabChange('profile')}
            title={user?.name || 'Profile'}
            className="hidden sm:flex lg:hidden items-center justify-center w-9 h-9 rounded-full overflow-hidden border-2 border-[#0077B6]/30"
          >
            <img
              src={user?.avatar || buildAvatarUrl(user?.name || 'Citizen')}
              alt={user?.name || 'Citizen'}
              className="w-full h-full object-cover"
            />
          </button>
        </div>
      </div>
    </header>
  );
}

/**
 * Mobile-first bottom navigation bar featuring the centered round (+) Ocean Blue Report button.
 */
export function BottomNav({ activeTab, onTabChange, onOpenReport }) {
  const leftItems = [
    { id: 'feed', label: 'Feed', icon: Home },
    { id: 'map', label: 'Map', icon: MapIcon },
  ];
  const rightItems = [
    { id: 'ai', label: 'Lok AI', icon: Bot },
    { id: 'profile', label: 'Profile', icon: User },
  ];

  const renderTab = (item) => {
    const Icon = item.icon;
    const active = activeTab === item.id;
    return (
      <button
        key={item.id}
        type="button"
        onClick={() => onTabChange(item.id)}
        className={`flex flex-col items-center justify-center gap-0.5 flex-1 py-1.5 transition-colors ${
          active
            ? 'text-[#0077B6] dark:text-[#38BDF8]'
            : 'text-slate-500 dark:text-neutral-400 hover:text-slate-800 dark:hover:text-neutral-200'
        }`}
      >
        <Icon className={`w-5 h-5 ${active ? 'stroke-[2.3]' : 'stroke-[1.9]'}`} />
        <span className={`text-[10px] ${active ? 'font-bold' : 'font-medium'}`}>
          {item.label}
        </span>
      </button>
    );
  };

  return (
    <nav className="lg:hidden fixed bottom-0 inset-x-0 z-30 bg-white/95 dark:bg-[#0A0A0A]/95 backdrop-blur-md border-t border-slate-200 dark:border-neutral-800 px-2 pb-[env(safe-area-inset-bottom)]">
      <div className="max-w-md mx-auto h-16 flex items-center justify-around relative">
        {leftItems.map(renderTab)}

        {/* Centered circular Ocean Blue Report CTA button */}
        <div className="flex-1 flex items-center justify-center">
          <button
            type="button"
            onClick={onOpenReport}
            aria-label="Report civic issue"
            className="-mt-6 w-14 h-14 rounded-full bg-[#0077B6] hover:bg-[#005F92] text-white shadow-lg shadow-sky-900/30 ring-4 ring-white dark:ring-[#0A0A0A] flex items-center justify-center transition-transform active:scale-95"
          >
            <Plus className="w-7 h-7 stroke-[2.6]" />
          </button>
        </div>

        {rightItems.map(renderTab)}
      </div>
    </nav>
  );
}

/**
 * Multi-account Google picker modal so web users can pick or enter their Google civic identity.
 */
export function GoogleAccountModal({
  isOpen,
  accounts,
  onSelectAccount,
  onAddCustomAccount,
  onClose,
}) {
  const [customEmail, setCustomEmail] = React.useState('');
  const [customName, setCustomName] = React.useState('');

  if (!isOpen) return null;

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!customEmail.trim() || !customEmail.includes('@')) return;
    onAddCustomAccount({
      email: customEmail.trim().toLowerCase(),
      name: customName.trim(),
    });
    setCustomEmail('');
    setCustomName('');
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/65 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="w-full max-w-md bg-white dark:bg-[#141414] rounded-3xl shadow-2xl border border-slate-200 dark:border-neutral-800 overflow-hidden">
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100 dark:border-neutral-800">
          <div className="flex items-center gap-2.5">
            <GoogleGLogo size={20} />
            <div>
              <h3 className="text-sm font-bold text-slate-900 dark:text-white">
                Choose an account
              </h3>
              <p className="text-xs text-slate-500 dark:text-neutral-400">
                to continue to Lokify
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="p-1.5 rounded-full text-slate-400 hover:text-slate-700 dark:hover:text-white hover:bg-slate-100 dark:hover:bg-neutral-800"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="p-4 space-y-2 max-h-64 overflow-y-auto">
          {accounts.map((acc) => (
            <button
              key={acc.email}
              type="button"
              onClick={() => onSelectAccount(acc)}
              className="w-full flex items-center gap-3 p-3 rounded-2xl hover:bg-sky-50 dark:hover:bg-[#222222] border border-transparent hover:border-sky-200 dark:hover:border-sky-800 transition-all text-left"
            >
              <img
                src={acc.avatar || buildAvatarUrl(acc.name)}
                alt={acc.name}
                className="w-10 h-10 rounded-full object-cover shrink-0"
              />
              <div className="min-w-0">
                <p className="text-sm font-semibold text-slate-900 dark:text-white truncate">
                  {acc.name}
                </p>
                <p className="text-xs text-slate-500 dark:text-neutral-400 truncate">
                  {acc.email}
                </p>
              </div>
            </button>
          ))}
        </div>

        <form
          onSubmit={handleSubmit}
          className="px-5 py-4 bg-slate-50 dark:bg-[#0B0B0B] border-t border-slate-100 dark:border-neutral-800 space-y-2.5"
        >
          <p className="text-xs font-semibold text-slate-600 dark:text-neutral-300">
            Use another Google email
          </p>
          <input
            type="email"
            required
            value={customEmail}
            onChange={(e) => setCustomEmail(e.target.value)}
            placeholder="name@gmail.com"
            className="w-full px-3.5 py-2.5 rounded-xl text-sm bg-white dark:bg-[#141414] border border-slate-200 dark:border-neutral-800 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
          />
          <input
            type="text"
            value={customName}
            onChange={(e) => setCustomName(e.target.value)}
            placeholder="Full Name (optional)"
            className="w-full px-3.5 py-2.5 rounded-xl text-sm bg-white dark:bg-[#141414] border border-slate-200 dark:border-neutral-800 text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
          />
          <button
            type="submit"
            className="w-full py-2.5 rounded-full bg-[#0077B6] hover:bg-[#005F92] text-white text-sm font-semibold transition-colors"
          >
            Continue with Google
          </button>
        </form>
      </div>
    </div>
  );
}
