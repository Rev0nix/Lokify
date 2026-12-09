import { getApp, getApps, initializeApp } from 'firebase/app';
import {
  GoogleAuthProvider,
  createUserWithEmailAndPassword,
  getAuth,
  getRedirectResult,
  onAuthStateChanged,
  sendPasswordResetEmail,
  signInWithEmailAndPassword,
  signInWithPopup,
  signInWithRedirect,
  signOut,
  updateProfile,
} from 'firebase/auth';
import { buildAvatarUrl, formatDisplayNameFromEmail } from './civic';

const injectedConfig =
  typeof __LOKIFY_FIREBASE_CONFIG__ !== 'undefined' ? __LOKIFY_FIREBASE_CONFIG__ : {};

const rawConfig = {
  apiKey: (import.meta.env.VITE_FIREBASE_API_KEY || injectedConfig.apiKey || '').trim(),
  authDomain: (
    import.meta.env.VITE_FIREBASE_AUTH_DOMAIN ||
    injectedConfig.authDomain ||
    'lokify-af716.firebaseapp.com'
  ).trim(),
  projectId: (
    import.meta.env.VITE_FIREBASE_PROJECT_ID ||
    injectedConfig.projectId ||
    'lokify-af716'
  ).trim(),
  storageBucket: (
    import.meta.env.VITE_FIREBASE_STORAGE_BUCKET ||
    injectedConfig.storageBucket ||
    'lokify-af716.firebasestorage.app'
  ).trim(),
  messagingSenderId: (
    import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID ||
    injectedConfig.messagingSenderId ||
    '227077048446'
  ).trim(),
  appId: (import.meta.env.VITE_FIREBASE_APP_ID || injectedConfig.appId || '').trim(),
};

const firebaseConfig = {
  apiKey: rawConfig.apiKey,
  authDomain: rawConfig.authDomain,
  projectId: rawConfig.projectId,
  ...(rawConfig.storageBucket ? { storageBucket: rawConfig.storageBucket } : {}),
  ...(rawConfig.messagingSenderId ? { messagingSenderId: rawConfig.messagingSenderId } : {}),
  ...(rawConfig.appId ? { appId: rawConfig.appId } : {}),
};

export const isFirebaseConfigured = Boolean(
  firebaseConfig.apiKey &&
    !firebaseConfig.apiKey.includes('your-') &&
    !firebaseConfig.apiKey.includes('your_') &&
    firebaseConfig.authDomain &&
    firebaseConfig.projectId,
);

const firebaseApp = isFirebaseConfigured
  ? getApps().length > 0
    ? getApp()
    : initializeApp(firebaseConfig)
  : null;

export const firebaseAuth = firebaseApp ? getAuth(firebaseApp) : null;

export function mapFirebaseUserToLokify(fbUser) {
  if (!fbUser) return null;
  const email = (fbUser.email || '').trim().toLowerCase();
  const displayName =
    fbUser.displayName?.trim() ||
    (email ? formatDisplayNameFromEmail(email) : 'Bengaluru Citizen');
  const usesGoogle = fbUser.providerData?.some((p) => p?.providerId === 'google.com');

  return {
    id: fbUser.uid,
    name: displayName,
    email,
    username: email ? email.split('@')[0] : fbUser.uid.slice(0, 8),
    role: 'citizen',
    provider: usesGoogle ? 'firebase-google' : 'firebase-email',
    isFirebaseSession: true,
    avatar: fbUser.photoURL || buildAvatarUrl(displayName),
  };
}

export function getFirebaseAuthErrorInfo(err) {
  const code = err?.code || '';
  switch (code) {
    case 'auth/popup-closed-by-user':
    case 'auth/cancelled-popup-request':
      return { cancelled: true, message: 'Google sign-in was cancelled.' };
    case 'auth/popup-blocked':
      return {
        cancelled: false,
        message: 'Sign-in popup was blocked by your browser. Please allow popups and try again.',
      };
    case 'auth/unauthorized-domain':
      return {
        cancelled: false,
        message: `Domain "${window.location.hostname}" is not authorized in Firebase Auth. Add it under Firebase Console -> Authentication -> Settings -> Authorized domains.`,
      };
    case 'auth/network-request-failed':
      return {
        cancelled: false,
        message: 'Network error while connecting to Firebase Auth. Check your connection and retry.',
      };
    case 'auth/invalid-credential':
    case 'auth/wrong-password':
    case 'auth/user-not-found':
      return { cancelled: false, message: 'Invalid email or password.' };
    case 'auth/email-already-in-use':
      return {
        cancelled: false,
        message: 'An account with this email already exists in Firebase.',
      };
    case 'auth/weak-password':
      return {
        cancelled: false,
        message: 'Password must be at least 6 characters long.',
      };
    case 'auth/too-many-requests':
      return {
        cancelled: false,
        message: 'Too many sign-in attempts. Please wait a moment and try again.',
      };
    case 'auth/operation-not-allowed':
      return {
        cancelled: false,
        message:
          'This Firebase Auth provider is not enabled yet. Enable it in Firebase Console -> Authentication -> Sign-in method.',
      };
    case 'auth/invalid-api-key':
      return {
        cancelled: false,
        message:
          'Invalid Firebase Web API key. Check VITE_FIREBASE_API_KEY for the web app.',
      };
    default:
      return {
        cancelled: false,
        message: err?.message || 'Firebase authentication failed. Please try again.',
      };
  }
}

function createGoogleProvider() {
  const provider = new GoogleAuthProvider();
  provider.setCustomParameters({ prompt: 'select_account' });
  return provider;
}

export async function signInWithFirebaseGoogle() {
  if (!firebaseAuth) {
    throw new Error(
      'Firebase Web Auth is not configured. Set VITE_FIREBASE_API_KEY in your environment.',
    );
  }
  const provider = createGoogleProvider();
  try {
    const result = await signInWithPopup(firebaseAuth, provider);
    return { redirected: false, user: mapFirebaseUserToLokify(result.user) };
  } catch (err) {
    if (
      err?.code === 'auth/popup-blocked' ||
      err?.code === 'auth/operation-not-supported-in-this-environment'
    ) {
      await signInWithRedirect(firebaseAuth, provider);
      return { redirected: true, user: null };
    }
    throw err;
  }
}

export async function consumeFirebaseRedirectResult() {
  if (!firebaseAuth) return null;
  try {
    const result = await getRedirectResult(firebaseAuth);
    return result?.user ? mapFirebaseUserToLokify(result.user) : null;
  } catch (err) {
    const info = getFirebaseAuthErrorInfo(err);
    throw new Error(info.message);
  }
}

export async function signInWithFirebaseEmail(email, password) {
  if (!firebaseAuth) {
    throw new Error('Firebase Web Auth is not configured.');
  }
  const cred = await signInWithEmailAndPassword(
    firebaseAuth,
    email.trim().toLowerCase(),
    password,
  );
  return mapFirebaseUserToLokify(cred.user);
}

export async function signUpWithFirebaseEmail({ email, password, fullName }) {
  if (!firebaseAuth) {
    throw new Error('Firebase Web Auth is not configured.');
  }
  const cred = await createUserWithEmailAndPassword(
    firebaseAuth,
    email.trim().toLowerCase(),
    password,
  );
  const cleanName = (fullName || '').trim();
  if (cleanName) {
    try {
      await updateProfile(cred.user, { displayName: cleanName });
    } catch {
      // Non-fatal if profile update fails right after registration
    }
  }
  const mapped = mapFirebaseUserToLokify(cred.user);
  return cleanName ? { ...mapped, name: cleanName, avatar: buildAvatarUrl(cleanName) } : mapped;
}

export async function sendFirebasePasswordReset(email) {
  if (!firebaseAuth) {
    throw new Error('Firebase Web Auth is not configured.');
  }
  await sendPasswordResetEmail(firebaseAuth, email.trim().toLowerCase());
}

export async function updateFirebaseDisplayName(displayName) {
  if (!firebaseAuth?.currentUser || !displayName?.trim()) return;
  try {
    await updateProfile(firebaseAuth.currentUser, {
      displayName: displayName.trim(),
    });
  } catch {
    // Non-fatal fallback to local state
  }
}

export function subscribeToFirebaseAuth(callback) {
  if (!firebaseAuth) return () => {};
  return onAuthStateChanged(firebaseAuth, (fbUser) => {
    callback(fbUser ? mapFirebaseUserToLokify(fbUser) : null);
  });
}

export async function signOutFirebase() {
  if (!firebaseAuth) return;
  try {
    await signOut(firebaseAuth);
  } catch {
    // Clear local session regardless
  }
}
