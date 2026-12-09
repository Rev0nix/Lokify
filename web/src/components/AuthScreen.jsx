import React, { useState } from 'react';
import { Eye, EyeOff, ArrowLeft, ShieldCheck, CheckCircle2 } from 'lucide-react';
import { LokifyLogo, GoogleGLogo } from './CommonUI';
import {
  buildAvatarUrl,
  formatDisplayNameFromEmail,
  stableAccountHashId,
} from '../lib/civic';
import {
  findLocalAccount,
  registerLocalAccount,
  verifyLocalAccount,
  updateLocalPassword,
} from '../lib/storage';
import {
  signInSupabaseEmailPassword,
  signUpSupabaseEmailPassword,
  sendSupabasePasswordReset,
} from '../lib/supabase';
import {
  getFirebaseAuthErrorInfo,
  isFirebaseConfigured,
  sendFirebasePasswordReset,
  signInWithFirebaseEmail,
  signInWithFirebaseGoogle,
  signUpWithFirebaseEmail,
} from '../lib/firebase';

const ADMIN_EMAIL = 'officer@lokify.in';
const OFFICERS = {
  'officer@lokify.in': 'lokify1623',
};

/**
 * Minimal Ocean Blue Sign-In / Registration / Forgot-Password screen matching Android v2.1.5.
 */
export default function AuthScreen({ onSuccess, onNotify }) {
  const [mode, setMode] = useState('login'); // 'login' | 'register' | 'forgot'
  const [username, setUsername] = useState('');
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [isGoogleLoading, setIsGoogleLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState('');
  const [successMsg, setSuccessMsg] = useState('');

  const anyLoading = isLoading || isGoogleLoading;

  const handleLogin = async (e) => {
    e.preventDefault();
    setErrorMsg('');
    setSuccessMsg('');
    const identifier = username.trim();
    if (!identifier || !password) {
      setErrorMsg('Please enter both username/email and password.');
      return;
    }

    setIsLoading(true);
    try {
      const lower = identifier.toLowerCase();

      // 1. Only officer@lokify.in with its exact password can sign in as admin
      if (lower === ADMIN_EMAIL) {
        if (OFFICERS[lower] === password) {
          onSuccess({
            id: stableAccountHashId(lower),
            name: 'Ward Officer',
            email: lower,
            username: 'officer',
            role: 'admin',
            provider: 'officer',
            avatar: buildAvatarUrl('Ward Officer'),
          });
        } else {
          setErrorMsg('Invalid password for officer@lokify.in.');
        }
        return;
      }

      // 2. Try Firebase Authentication for email/password accounts when configured
      let firebaseError = null;
      if (identifier.includes('@') && isFirebaseConfigured) {
        try {
          const fbUser = await signInWithFirebaseEmail(lower, password);
          onSuccess(fbUser);
          return;
        } catch (fbErr) {
          firebaseError = fbErr;
        }
      }

      // 3. Fallback to legacy browser-registered accounts (SHA-256 verified)
      const localCheck = await verifyLocalAccount(identifier, password);
      if (localCheck.ok) {
        const acc = localCheck.account;
        onSuccess({
          id: stableAccountHashId(acc.email),
          name: acc.fullName || formatDisplayNameFromEmail(acc.email),
          email: acc.email,
          username: acc.username,
          role: 'citizen',
          provider: 'password',
          avatar: buildAvatarUrl(acc.fullName || acc.username),
        });
        return;
      }

      // 4. Fallback to Supabase Auth if identifier looks like an email
      if (identifier.includes('@')) {
        try {
          const authData = await signInSupabaseEmailPassword(lower, password);
          const supaUser = authData.user;
          const displayName =
            supaUser?.user_metadata?.full_name || formatDisplayNameFromEmail(lower);
          onSuccess({
            id: stableAccountHashId(lower),
            name: displayName,
            email: lower,
            username: lower.split('@')[0],
            role: 'citizen',
            provider: 'supabase',
            avatar: buildAvatarUrl(displayName),
          });
          return;
        } catch (supaErr) {
          if (firebaseError) {
            setErrorMsg(getFirebaseAuthErrorInfo(firebaseError).message);
          } else {
            setErrorMsg(
              supaErr.message || 'Invalid credentials. Please check your username or password.',
            );
          }
          return;
        }
      }

      if (firebaseError) {
        setErrorMsg(getFirebaseAuthErrorInfo(firebaseError).message);
        return;
      }

      setErrorMsg('Account not found or wrong password.');
    } finally {
      setIsLoading(false);
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    setErrorMsg('');
    setSuccessMsg('');

    const cleanUser = username.trim();
    const cleanEmail = email.trim().toLowerCase();
    const cleanName = fullName.trim() || cleanUser;

    if (!cleanUser || !cleanEmail.includes('@') || password.length < 6) {
      setErrorMsg('Provide a username, valid email, and a password of at least 6 characters.');
      return;
    }
    if (cleanEmail === ADMIN_EMAIL || cleanUser.toLowerCase() === ADMIN_EMAIL) {
      setErrorMsg('This account is reserved.');
      return;
    }
    if (password !== confirmPassword) {
      setErrorMsg('Passwords do not match.');
      return;
    }

    setIsLoading(true);
    try {
      if (isFirebaseConfigured) {
        try {
          const fbUser = await signUpWithFirebaseEmail({
            email: cleanEmail,
            password,
            fullName: cleanName,
          });
          onNotify?.('Account created! Welcome to Lokify.', 'success');
          onSuccess(fbUser);
          return;
        } catch (fbErr) {
          setErrorMsg(getFirebaseAuthErrorInfo(fbErr).message);
          return;
        }
      }

      const existing = findLocalAccount(cleanEmail) || findLocalAccount(cleanUser);
      if (existing) {
        setErrorMsg('An account with this username or email already exists.');
        return;
      }

      // Fallback Supabase sign-up when Firebase Web SDK env vars are absent
      try {
        await signUpSupabaseEmailPassword({
          email: cleanEmail,
          password,
          fullName: cleanName,
          username: cleanUser,
        });
      } catch {
        // Keep registration working seamlessly offline/without confirmation lock
      }

      const saved = await registerLocalAccount({
        username: cleanUser,
        email: cleanEmail,
        fullName: cleanName,
        password,
      });

      onNotify?.('Account created! Welcome to Lokify.', 'success');
      onSuccess({
        id: stableAccountHashId(saved.email),
        name: saved.fullName,
        email: saved.email,
        username: saved.username,
        role: 'citizen',
        provider: 'password',
        avatar: buildAvatarUrl(saved.fullName),
      });
    } finally {
      setIsLoading(false);
    }
  };

  const handleForgotPassword = async (e) => {
    e.preventDefault();
    setErrorMsg('');
    setSuccessMsg('');
    const identifier = email.trim().toLowerCase() || username.trim().toLowerCase();
    if (!identifier) {
      setErrorMsg('Enter your registered email or username.');
      return;
    }

    setIsLoading(true);
    try {
      let sentRemote = false;
      if (identifier.includes('@') && isFirebaseConfigured) {
        try {
          await sendFirebasePasswordReset(identifier);
          sentRemote = true;
        } catch {
          // fallback below
        }
      }

      if (!sentRemote && identifier.includes('@')) {
        try {
          await sendSupabasePasswordReset(identifier);
          sentRemote = true;
        } catch {
          // fallback below
        }
      }

      if (password && password.length >= 6) {
        const updated = await updateLocalPassword(identifier, password);
        if (updated) {
          setSuccessMsg('Password updated locally. You can sign in now.');
          return;
        }
      }

      if (sentRemote) {
        setSuccessMsg(`Password reset instructions sent to ${identifier}.`);
      } else {
        setErrorMsg(
          'Enter a registered email for Firebase reset, or a new password (min 6 chars) for a local browser account.',
        );
      }
    } finally {
      setIsLoading(false);
    }
  };

  const handleGoogleSignIn = async () => {
    setErrorMsg('');
    setSuccessMsg('');

    if (!isFirebaseConfigured) {
      setErrorMsg(
        'Firebase Web Auth is not configured yet. Add VITE_FIREBASE_API_KEY and VITE_FIREBASE_APP_ID to your environment.',
      );
      return;
    }

    setIsGoogleLoading(true);
    try {
      const result = await signInWithFirebaseGoogle();
      if (result.redirected) {
        onNotify?.('Redirecting to Google Sign-In...', 'info');
        return;
      }
      if (result.user) {
        if (result.user.email === ADMIN_EMAIL) {
          setErrorMsg('Please sign in with the officer credentials form for officer@lokify.in.');
          return;
        }
        onSuccess(result.user);
      }
    } catch (err) {
      const info = getFirebaseAuthErrorInfo(err);
      if (info.cancelled) {
        onNotify?.(info.message, 'info');
      } else {
        setErrorMsg(info.message);
      }
    } finally {
      setIsGoogleLoading(false);
    }
  };

  const enterGuestCitizenMode = () => {
    onSuccess({
      id: stableAccountHashId('citizen@bengaluru.in'),
      name: 'Bengaluru Citizen',
      email: 'citizen@bengaluru.in',
      username: 'citizen',
      role: 'citizen',
      provider: 'guest',
      avatar: buildAvatarUrl('Bengaluru Citizen'),
    });
  };

  return (
    <div className="min-h-screen w-full bg-[#F0F1F4] dark:bg-[#0B1324] flex flex-col items-center justify-center px-4 py-8 transition-colors">
      <div className="w-full max-w-[430px] bg-white dark:bg-[#152038] rounded-[28px] shadow-xl shadow-slate-900/5 border border-slate-200/80 dark:border-slate-800 px-6 sm:px-8 py-8 sm:py-10">
        {/* Top bar for submodes */}
        {mode !== 'login' && (
          <button
            type="button"
            onClick={() => {
              setMode('login');
              setErrorMsg('');
              setSuccessMsg('');
            }}
            className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-500 hover:text-[#0077B6] dark:text-slate-400 dark:hover:text-sky-300 mb-4"
          >
            <ArrowLeft className="w-4 h-4" />
            Back to Sign in
          </button>
        )}

        {/* Brand Header */}
        <div className="flex flex-col items-center text-center mb-7">
          <LokifyLogo size={64} className="mb-3 shadow-md" />
          <h1 className="text-2xl font-extrabold text-slate-900 dark:text-white tracking-tight">
            {mode === 'login'
              ? 'Sign in to Lokify'
              : mode === 'register'
                ? 'Create your Lokify account'
                : 'Reset your password'}
          </h1>
          <p className="mt-1 text-xs font-medium text-slate-500 dark:text-slate-400">
            {mode === 'login'
              ? 'Bengaluru Civic Reporting — Mobile & Web'
              : mode === 'register'
                ? 'Join citizens improving wards across Bengaluru'
                : 'Recover access to your civic account'}
          </p>
        </div>

        {/* Status Messages */}
        {errorMsg && (
          <div className="mb-4 px-3.5 py-2.5 rounded-xl bg-rose-50 dark:bg-rose-900/25 border border-rose-200 dark:border-rose-800 text-xs font-medium text-rose-700 dark:text-rose-300">
            {errorMsg}
          </div>
        )}
        {successMsg && (
          <div className="mb-4 px-3.5 py-2.5 rounded-xl bg-emerald-50 dark:bg-emerald-900/25 border border-emerald-200 dark:border-emerald-800 text-xs font-medium text-emerald-700 dark:text-emerald-300 flex items-center gap-2">
            <CheckCircle2 className="w-4 h-4 shrink-0" />
            <span>{successMsg}</span>
          </div>
        )}

        {/* LOGIN FORM */}
        {mode === 'login' && (
          <form onSubmit={handleLogin} className="space-y-4">
            <div>
              <input
                type="text"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                placeholder="Username or email"
                autoComplete="username"
                className="w-full px-4 py-3.5 rounded-xl bg-slate-50 dark:bg-[#0E182D] border border-slate-200 dark:border-slate-700 text-sm text-slate-900 dark:text-white placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
              />
            </div>

            <div className="relative">
              <input
                type={showPassword ? 'text' : 'password'}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Password"
                autoComplete="current-password"
                className="w-full px-4 py-3.5 pr-11 rounded-xl bg-slate-50 dark:bg-[#0E182D] border border-slate-200 dark:border-slate-700 text-sm text-slate-900 dark:text-white placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
              />
              <button
                type="button"
                onClick={() => setShowPassword((v) => !v)}
                aria-label="Toggle password visibility"
                className="absolute right-3.5 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600 dark:hover:text-slate-200"
              >
                {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
              </button>
            </div>

            <div className="flex items-center justify-end">
              <button
                type="button"
                onClick={() => {
                  setMode('forgot');
                  setErrorMsg('');
                }}
                className="text-xs font-semibold text-[#0077B6] dark:text-[#38BDF8] hover:underline"
              >
                Forgot Password?
              </button>
            </div>

            <button
              type="submit"
              disabled={anyLoading}
              className="w-full py-3.5 rounded-full bg-[#0077B6] hover:bg-[#005F92] disabled:opacity-60 text-white text-sm font-bold shadow-md shadow-sky-900/15 transition-all active:scale-[0.99]"
            >
              {isLoading ? 'Signing in...' : 'Sign in'}
            </button>

            <div className="text-center pt-1">
              <button
                type="button"
                onClick={() => {
                  setMode('register');
                  setErrorMsg('');
                }}
                className="text-xs font-semibold text-[#0077B6] dark:text-[#38BDF8] hover:underline"
              >
                Create an account
              </button>
            </div>

            {/* Divider */}
            <div className="flex items-center gap-3 py-1">
              <div className="flex-1 h-px bg-slate-200 dark:bg-slate-700" />
              <span className="text-xs font-medium text-slate-400">Or</span>
              <div className="flex-1 h-px bg-slate-200 dark:bg-slate-700" />
            </div>

            {/* Real Firebase Auth Google Sign-In matching mobile app */}
            <button
              type="button"
              disabled={anyLoading}
              onClick={handleGoogleSignIn}
              className="w-full py-3.5 rounded-full bg-slate-950 hover:bg-slate-900 dark:bg-black dark:hover:bg-slate-900 disabled:opacity-60 border border-slate-800 text-white text-sm font-semibold flex items-center justify-center gap-3 shadow-sm transition-all active:scale-[0.99]"
            >
              <GoogleGLogo size={18} />
              <span>{isGoogleLoading ? 'Connecting to Google...' : 'Continue with Google'}</span>
            </button>

            {/* Quick Citizen Browser Entry + Officer hint */}
            <div className="pt-2 flex flex-col gap-2">
              <button
                type="button"
                onClick={enterGuestCitizenMode}
                className="w-full py-2.5 rounded-full border border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-300 hover:bg-slate-50 dark:hover:bg-[#1C2A48] text-xs font-semibold transition-colors"
              >
                Explore Public Civic Feed as Citizen
              </button>
              <p className="text-[11px] text-center text-slate-400 dark:text-slate-500 flex items-center justify-center gap-1 pt-1">
                <ShieldCheck className="w-3.5 h-3.5 text-[#0077B6]" />
                <span>BBMP Officers can sign in with officer@lokify.in</span>
              </p>
            </div>
          </form>
        )}

        {/* REGISTRATION FORM */}
        {mode === 'register' && (
          <form onSubmit={handleRegister} className="space-y-3.5">
            <input
              type="text"
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              placeholder="Full name"
              className="w-full px-4 py-3 rounded-xl bg-slate-50 dark:bg-[#0E182D] border border-slate-200 dark:border-slate-700 text-sm text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
            />
            <input
              type="text"
              required
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Username"
              className="w-full px-4 py-3 rounded-xl bg-slate-50 dark:bg-[#0E182D] border border-slate-200 dark:border-slate-700 text-sm text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
            />
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="Email address"
              className="w-full px-4 py-3 rounded-xl bg-slate-50 dark:bg-[#0E182D] border border-slate-200 dark:border-slate-700 text-sm text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
            />
            <input
              type="password"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Password (min 6 characters)"
              className="w-full px-4 py-3 rounded-xl bg-slate-50 dark:bg-[#0E182D] border border-slate-200 dark:border-slate-700 text-sm text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
            />
            <input
              type="password"
              required
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              placeholder="Confirm password"
              className="w-full px-4 py-3 rounded-xl bg-slate-50 dark:bg-[#0E182D] border border-slate-200 dark:border-slate-700 text-sm text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
            />
            <button
              type="submit"
              disabled={isLoading}
              className="w-full py-3.5 rounded-full bg-[#0077B6] hover:bg-[#005F92] disabled:opacity-60 text-white text-sm font-bold shadow-md transition-all"
            >
              {isLoading ? 'Creating account...' : 'Create account'}
            </button>
          </form>
        )}

        {/* FORGOT PASSWORD FORM */}
        {mode === 'forgot' && (
          <form onSubmit={handleForgotPassword} className="space-y-4">
            <input
              type="text"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="Registered email or username"
              className="w-full px-4 py-3 rounded-xl bg-slate-50 dark:bg-[#0E182D] border border-slate-200 dark:border-slate-700 text-sm text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
            />
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="New password (for local browser account reset)"
              className="w-full px-4 py-3 rounded-xl bg-slate-50 dark:bg-[#0E182D] border border-slate-200 dark:border-slate-700 text-sm text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
            />
            <button
              type="submit"
              disabled={isLoading}
              className="w-full py-3.5 rounded-full bg-[#0077B6] hover:bg-[#005F92] text-white text-sm font-bold shadow-md"
            >
              {isLoading ? 'Processing...' : 'Reset Password'}
            </button>
          </form>
        )}
      </div>
    </div>
  );
}
