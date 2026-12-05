import React from 'react';

/**
 * Full-screen Ocean Blue Welcome Splash featuring Bengaluru Vidhana Soudha backdrop.
 * Shown once on startup while live Supabase & GPS data warm up.
 */
export default function WelcomeSplash({ visible, onSkip }) {
  if (!visible) return null;

  return (
    <div
      onClick={onSkip}
      role="button"
      tabIndex={0}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') onSkip?.();
      }}
      style={{
        background:
          'linear-gradient(to bottom, #031930 0%, #052D52 38%, #063E6E 70%, #031930 100%)',
      }}
      className="fixed inset-0 z-50 flex flex-col items-center justify-between overflow-hidden text-white select-none cursor-pointer"
    >
      {/* Full-screen Bengaluru Vidhana Soudha & skyline architectural backdrop */}
      <div className="absolute inset-0 flex items-end justify-center overflow-hidden pointer-events-none">
        <img
          src="./splash_bengaluru_bg.jpg"
          alt="Bengaluru Vidhana Soudha Skyline"
          className="lokify-splash-bg opacity-[0.88]"
        />
      </div>

      {/* Smooth Ocean Blue top-to-horizon atmospheric blend over backdrop */}
      <div
        className="absolute inset-0 pointer-events-none"
        style={{
          background:
            'linear-gradient(to bottom, #031930 0%, rgba(4, 38, 72, 0.90) 40%, rgba(6, 78, 133, 0.33) 68%, rgba(4, 37, 68, 0.60) 86%, rgba(2, 20, 38, 0.92) 100%)',
        }}
      />

      {/* Atmospheric Ocean Blue halo glow behind center emblem */}
      <div
        className="absolute inset-0 pointer-events-none"
        style={{
          background:
            'radial-gradient(circle at 50% 42%, rgba(14, 165, 233, 0.30) 0%, rgba(2, 119, 189, 0.13) 35%, transparent 70%)',
        }}
      />

      {/* Foreground Brand Identity & Bottom Loading Status */}
      <div className="relative z-10 flex flex-col items-center w-full h-full px-6 py-8">
        <div className="flex-[0.95]" />

        {/* Lokify App Logo */}
        <div className="w-[96px] h-[96px] sm:w-[102px] sm:h-[102px] rounded-[26px] border border-[#BAE6FD]/35 shadow-[0_18px_40px_rgba(14,165,233,0.35)] overflow-hidden shrink-0">
          <img
            src="./lokify_logo.png"
            alt="Lokify Logo"
            className="w-full h-full object-cover"
          />
        </div>

        <h1 className="mt-5 text-[36px] sm:text-[40px] font-extrabold tracking-[-0.02em] text-white drop-shadow-sm leading-none">
          Lokify
        </h1>
        <p className="mt-2.5 text-sm font-medium text-[#BAE6FD] tracking-[0.06em] text-center">
          Report • Track • Improve
        </p>

        <div className="flex-[1.35]" />

        {/* Bottom loading indicator & Bengaluru message */}
        <div className="flex flex-col items-center gap-2.5 pb-4">
          <div className="w-6 h-6 rounded-full border-[2.5px] border-[#7DD3FC]/25 border-t-[#7DD3FC] animate-spin" />
          <p className="text-[13px] font-medium text-[#E0F2FE] tracking-[0.015em]">
            Building a Better Bengaluru...
          </p>
        </div>
      </div>
    </div>
  );
}
