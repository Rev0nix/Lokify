import React from 'react';
import { LokifyLogo } from './CommonUI';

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
      className="fixed inset-0 z-50 flex flex-col items-center justify-between overflow-hidden bg-gradient-to-b from-[#0284C7] via-[#0077B6] to-[#005F92] text-white select-none cursor-pointer animate-fadeIn"
    >
      {/* Top spacer */}
      <div className="pt-12" />

      {/* Center Emblem & Brand */}
      <div className="relative z-10 flex flex-col items-center text-center px-6 -mt-12">
        <div className="w-28 h-28 rounded-3xl bg-white/15 backdrop-blur-md border border-white/25 shadow-2xl flex items-center justify-center mb-6 p-3">
          <LokifyLogo size={88} />
        </div>
        <h1 className="text-4xl sm:text-5xl font-extrabold tracking-tight drop-shadow-sm">
          Lokify
        </h1>
        <p className="mt-2 text-sm sm:text-base font-medium text-sky-100 tracking-wide">
          Report • Track • Improve
        </p>

        {/* Loading indicator */}
        <div className="mt-10 flex flex-col items-center gap-2.5">
          <div className="w-7 h-7 rounded-full border-2 border-white/30 border-t-white animate-spin" />
          <p className="text-xs sm:text-sm font-semibold text-sky-50/95 tracking-wide">
            Building a Better Bengaluru...
          </p>
        </div>
      </div>

      {/* Bottom Vidhana Soudha Architectural Silhouette */}
      <div className="relative w-full h-44 sm:h-56 overflow-hidden pointer-events-none">
        <img
          src="./splash_bengaluru_bg.jpg"
          alt="Bengaluru Civic Skyline"
          className="w-full h-full object-cover object-bottom opacity-35 mix-blend-luminosity"
        />
        <div className="absolute inset-0 bg-gradient-to-t from-[#004A73] via-transparent to-[#0077B6]/95" />
      </div>
    </div>
  );
}
