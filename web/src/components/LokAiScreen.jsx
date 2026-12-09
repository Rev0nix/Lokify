import React, { useMemo, useRef, useState } from 'react';
import { Bot, Send, Languages, Phone, Sparkles, MapPin } from 'lucide-react';
import { getCategoryName, formatIssueId } from '../lib/civic';

/**
 * Bilingual English + Kannada Civic Intelligence Assistant grounded in live Bengaluru Supabase data.
 */
export default function LokAiScreen({ issues, user, locality, onSelectIssue }) {
  const [lang, setLang] = useState('en'); // 'en' | 'kn'
  const [input, setInput] = useState('');
  const [messages, setMessages] = useState([
    {
      id: 'welcome',
      sender: 'bot',
      text:
        'Namaskara! I am Lok AI — your Bengaluru civic assistant. Ask me about live civic issues around you, BBMP/BESCOM/BWSSB helplines, priority hotspots, or switch to Kannada anytime.',
    },
  ]);

  const listEndRef = useRef(null);

  const summary = useMemo(() => {
    const openIssues = issues.filter(
      (i) => !['fixed', 'resolved'].includes((i.status || '').toLowerCase()),
    );
    const fixedCount = issues.length - openIssues.length;
    const criticalCount = openIssues.filter(
      (i) => (i.priority || '').toLowerCase() === 'critical',
    ).length;
    const myCount = issues.filter(
      (i) =>
        user?.email &&
        i.userEmail &&
        i.userEmail.toLowerCase() === user.email.toLowerCase(),
    ).length;

    const categoryCounts = {};
    openIssues.forEach((i) => {
      const cat = getCategoryName(i.categoryId);
      categoryCounts[cat] = (categoryCounts[cat] || 0) + 1;
    });
    const topCategory =
      Object.entries(categoryCounts).sort((a, b) => b[1] - a[1])[0]?.[0] ||
      'None';

    return {
      total: issues.length,
      open: openIssues.length,
      fixed: fixedCount,
      critical: criticalCount,
      mine: myCount,
      topCategory,
      topUrgent: openIssues.slice(0, 3),
    };
  }, [issues, user?.email]);

  const buildReply = (promptText, activeLang) => {
    const q = promptText.toLowerCase();

    if (activeLang === 'kn') {
      if (q.includes('pothole') || q.includes('ರಸ್ತೆ') || q.includes('ಗುಂಡಿ')) {
        return `ಬೆಂಗಳೂರಿನಲ್ಲಿ ಪ್ರಸ್ತುತ ಒಟ್ಟು ${summary.total} ಸಮಸ್ಯೆಗಳು ದಾಖಲಾಗಿವೆ (${summary.open} ಬಾಕಿ ಇವೆ). ರಸ್ತೆ ಗುಂಡಿ ದೂರುಗಳಿಗೆ + ಬಟನ್ ಒತ್ತಿ ಫೋಟೋ ಮತ್ತು GPS ಸ್ಥಳವನ್ನು ಸೇರಿಸಿ. BBMP ಸಹಾಯವಾಣಿ: 1533.`;
      }
      if (q.includes('water') || q.includes('ನೀರು') || q.includes('bwssb')) {
        return `ನೀರು ಸರಬರಾಜು ಅಥವಾ ಒಳಚರಂಡಿ ಸಮಸ್ಯೆಗಳಿಗೆ BWSSB ಸಹಾಯವಾಣಿ 1916 ಗೆ ಕರೆ ಮಾಡಿ ಅಥವಾ ಲೋಕಿಫೈ ನಲ್ಲಿ "Water Supply" / "Drainage" ವಿಭಾಗದಲ್ಲಿ ದೂರು ದಾಖಲಿಸಿ.`;
      }
      if (q.includes('power') || q.includes('light') || q.includes('ವಿದ್ಯುತ್') || q.includes('bescom')) {
        return `ಬೀದಿ ದೀಪ ಮತ್ತು ವಿದ್ಯುತ್ ಸಮಸ್ಯೆಗಳಿಗೆ BESCOM ಸಹಾಯವಾಣಿ 1912 ಲಭ್ಯವಿದೆ. ನಿಮ್ಮ ಸುತ್ತಮುತ್ತಲಿನ ಪ್ರದೇಶ (${locality}) ದಲ್ಲಿ ತಕ್ಷಣದ ದೂರು ಸಲ್ಲಿಸಲು + ಬಟನ್ ಬಳಸಿ.`;
      }
      return `ನಮಸ್ಕಾರ ${user?.name || 'ನಾಗರಿಕರೇ'}! ನಿಮ್ಮ ಪ್ರಸ್ತುತ ಸ್ಥಳ: ${locality}. ಲೈವ್ ಡೇಟಾ ಪ್ರಕಾರ ಒಟ್ಟು ${summary.total} ದೂರುಗಳಿವೆ (${summary.open} ಬಾಕಿ, ${summary.fixed} ಪರಿಹಾರವಾಗಿದೆ). ಪ್ರಮುಖ ವಿಭಾಗ: ${summary.topCategory}.`;
    }

    if (q.includes('helpline') || q.includes('bbmp') || q.includes('number') || q.includes('call')) {
      return `Bengaluru Civic Helplines:\n• BBMP Control Room: 1533 (Potholes, Garbage, Trees, Roads)\n• BESCOM Electricity & Streetlights: 1912\n• BWSSB Water & Sewage: 1916\n• Emergency / Traffic / Police: 112`;
    }

    if (q.includes('critical') || q.includes('urgent') || q.includes('hotspot')) {
      if (summary.topUrgent.length === 0) {
        return `Great news — there are currently no unresolved critical alerts in ${locality}.`;
      }
      const list = summary.topUrgent
        .map(
          (i) =>
            `• ${formatIssueId(i.id)}: ${i.title} [${getCategoryName(i.categoryId)} — ${i.priority}]`,
        )
        .join('\n');
      return `Live priority items (${summary.critical} critical open):\n${list}\n\nClick any urgent card below to open details.`;
    }

    if (q.includes('my') || q.includes('report')) {
      return `You have submitted ${summary.mine} civic report(s) under ${user?.email || 'your account'}. Out of ${summary.total} live citywide issues, ${summary.fixed} are marked Fixed and ${summary.open} remain active.`;
    }

    return `Live snapshot for ${locality}: ${summary.total} total issues tracked (${summary.open} open/active, ${summary.fixed} fixed, ${summary.critical} critical priority). Top active category right now is ${summary.topCategory}. You can ask about "critical hotspots", "helplines", or "my reports".`;
  };

  const sendMessage = (textOverride) => {
    const query = (textOverride ?? input).trim();
    if (!query) return;

    const userMsg = { id: `u-${Date.now()}`, sender: 'user', text: query };
    const botText = buildReply(query, lang);
    const botMsg = { id: `b-${Date.now() + 1}`, sender: 'bot', text: botText };

    setMessages((prev) => [...prev, userMsg, botMsg]);
    if (!textOverride) setInput('');

    setTimeout(() => {
      listEndRef.current?.scrollIntoView({ behavior: 'smooth' });
    }, 50);
  };

  const quickChips =
    lang === 'kn'
      ? [
          'ಇಂದಿನ ಲೈವ್ ವರದಿಗಳು ಎಷ್ಟು?',
          'ರಸ್ತೆ ಗುಂಡಿ ದೂರು ಹೇಗೆ ಸಲ್ಲಿಸುವುದು?',
          'ನೀರು ಮತ್ತು ಒಳಚರಂಡಿ ಸಹಾಯವಾಣಿ',
          'ವಿದ್ಯುತ್ ಮತ್ತು ಬೀದಿ ದೀಪ ಸಹಾಯವಾಣಿ',
        ]
      : [
          'Live ward summary',
          'Show critical hotspots',
          'BBMP & utility helplines',
          'Check my report stats',
        ];

  return (
    <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">
      {/* Left Column: Live Civic Context & Helplines */}
      <div className="space-y-4">
        <div className="bg-white dark:bg-[#141414] rounded-3xl border border-slate-200 dark:border-neutral-800 p-5 shadow-sm">
          <div className="flex items-center justify-between mb-3">
            <div className="flex items-center gap-2">
              <div className="w-10 h-10 rounded-2xl bg-[#0077B6] text-white flex items-center justify-center">
                <Bot className="w-5 h-5" />
              </div>
              <div>
                <h2 className="text-sm font-extrabold text-slate-900 dark:text-white">
                  Lok AI Copilot
                </h2>
                <p className="text-[11px] text-slate-500 dark:text-neutral-400">
                  Live Supabase telemetry
                </p>
              </div>
            </div>

            <button
              type="button"
              onClick={() => setLang((prev) => (prev === 'en' ? 'kn' : 'en'))}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sky-50 dark:bg-sky-900/30 text-[#0077B6] dark:text-[#38BDF8] text-xs font-bold border border-sky-200 dark:border-sky-800"
            >
              <Languages className="w-3.5 h-3.5" />
              <span>{lang === 'en' ? 'EN / ಕನ್ನಡ' : 'ಕನ್ನಡ / EN'}</span>
            </button>
          </div>

          <div className="flex items-center gap-1.5 text-xs font-semibold text-slate-600 dark:text-neutral-300 mb-4">
            <MapPin className="w-3.5 h-3.5 text-[#0077B6]" />
            <span>Active Locality: {locality || 'Bengaluru'}</span>
          </div>

          <div className="grid grid-cols-2 gap-2.5 text-center">
            <div className="rounded-2xl bg-slate-50 dark:bg-[#0B0B0B] p-3">
              <p className="text-[11px] text-slate-500 dark:text-neutral-400">Live Open</p>
              <p className="text-xl font-extrabold text-[#0077B6] dark:text-[#38BDF8]">
                {summary.open}
              </p>
            </div>
            <div className="rounded-2xl bg-slate-50 dark:bg-[#0B0B0B] p-3">
              <p className="text-[11px] text-slate-500 dark:text-neutral-400">Critical</p>
              <p className="text-xl font-extrabold text-rose-600 dark:text-rose-400">
                {summary.critical}
              </p>
            </div>
          </div>
        </div>

        {/* Urgent Open Shortcut Cards */}
        {summary.topUrgent.length > 0 && (
          <div className="bg-white dark:bg-[#141414] rounded-3xl border border-slate-200 dark:border-neutral-800 p-5 shadow-sm space-y-2.5">
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-neutral-400 flex items-center gap-1.5">
              <Sparkles className="w-3.5 h-3.5 text-[#0077B6]" />
              <span>Recent Active Alerts</span>
            </h3>
            {summary.topUrgent.map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => onSelectIssue?.(item)}
                className="w-full text-left p-3 rounded-2xl bg-slate-50 dark:bg-[#0B0B0B] hover:bg-sky-50 dark:hover:bg-[#222222] border border-transparent hover:border-[#0077B6]/30 transition-all"
              >
                <p className="text-[10px] font-bold text-[#0077B6] dark:text-[#38BDF8]">
                  {formatIssueId(item.id)} • {getCategoryName(item.categoryId)}
                </p>
                <p className="text-xs font-bold text-slate-900 dark:text-white truncate mt-0.5">
                  {item.title}
                </p>
              </button>
            ))}
          </div>
        )}

        {/* Bengaluru Helplines */}
        <div className="bg-white dark:bg-[#141414] rounded-3xl border border-slate-200 dark:border-neutral-800 p-5 shadow-sm space-y-2">
          <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-neutral-400 flex items-center gap-1.5">
            <Phone className="w-3.5 h-3.5 text-[#0077B6]" />
            <span>Direct Bengaluru Helplines</span>
          </h3>
          {[
            { org: 'BBMP Civic Control', num: '1533' },
            { org: 'BESCOM Electricity', num: '1912' },
            { org: 'BWSSB Water & Drain', num: '1916' },
            { org: 'Emergency Response', num: '112' },
          ].map((h) => (
            <a
              key={h.num}
              href={`tel:${h.num}`}
              className="flex items-center justify-between px-3 py-2 rounded-xl bg-slate-50 dark:bg-[#0B0B0B] hover:bg-sky-50 dark:hover:bg-[#222222] text-xs font-semibold text-slate-700 dark:text-neutral-200"
            >
              <span>{h.org}</span>
              <span className="font-bold text-[#0077B6] dark:text-[#38BDF8]">{h.num}</span>
            </a>
          ))}
        </div>
      </div>

      {/* Right Column: Interactive Bilingual Chat */}
      <div className="lg:col-span-2 bg-white dark:bg-[#141414] rounded-3xl border border-slate-200 dark:border-neutral-800 shadow-sm flex flex-col h-[540px] sm:h-[620px] overflow-hidden">
        <div className="px-5 py-4 border-b border-slate-100 dark:border-neutral-800 flex items-center justify-between">
          <div>
            <h3 className="text-sm font-extrabold text-slate-900 dark:text-white">
              {lang === 'kn' ? 'ಲೋಕ್ AI ಸಹಾಯಕ (ಕನ್ನಡ)' : 'Lok AI Civic Assistant (English)'}
            </h3>
            <p className="text-xs text-slate-500 dark:text-neutral-400">
              Grounded in real-time reports and Bengaluru ward numbers
            </p>
          </div>
          <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-emerald-50 dark:bg-emerald-900/30 text-emerald-700 dark:text-emerald-300 text-[11px] font-bold">
            <span className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse" />
            Online
          </span>
        </div>

        {/* Message List */}
        <div className="flex-1 overflow-y-auto p-5 space-y-3">
          {messages.map((msg) => (
            <div
              key={msg.id}
              className={`flex ${msg.sender === 'user' ? 'justify-end' : 'justify-start'}`}
            >
              <div
                className={`max-w-[85%] rounded-2xl px-4 py-3 text-xs sm:text-sm whitespace-pre-line leading-relaxed ${
                  msg.sender === 'user'
                    ? 'bg-[#0077B6] text-white rounded-br-sm'
                    : 'bg-slate-100 dark:bg-[#1C1C1C] text-slate-800 dark:text-neutral-100 rounded-bl-sm border border-slate-200/60 dark:border-neutral-800'
                }`}
              >
                {msg.text}
              </div>
            </div>
          ))}
          <div ref={listEndRef} />
        </div>

        {/* Quick Prompt Chips */}
        <div className="px-4 py-2.5 border-t border-slate-100 dark:border-neutral-800 flex items-center gap-2 overflow-x-auto no-scrollbar">
          {quickChips.map((chip) => (
            <button
              key={chip}
              type="button"
              onClick={() => sendMessage(chip)}
              className="px-3 py-1.5 rounded-full bg-sky-50 dark:bg-sky-900/30 text-[#0077B6] dark:text-[#38BDF8] text-xs font-semibold whitespace-nowrap border border-sky-200/70 dark:border-sky-800 hover:bg-sky-100"
            >
              {chip}
            </button>
          ))}
        </div>

        {/* Input Box */}
        <form
          onSubmit={(e) => {
            e.preventDefault();
            sendMessage();
          }}
          className="p-4 border-t border-slate-100 dark:border-neutral-800 flex items-center gap-2.5 bg-slate-50/60 dark:bg-[#0B0B0B]"
        >
          <input
            type="text"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder={
              lang === 'kn'
                ? 'ಬೆಂಗಳೂರು ನಾಗರಿಕ ಸಮಸ್ಯೆಗಳ ಬಗ್ಗೆ ಕೇಳಿ...'
                : 'Ask about issues, priorities, or ward helplines...'
            }
            className="flex-1 px-4 py-3 rounded-full bg-white dark:bg-[#141414] border border-slate-200 dark:border-neutral-800 text-sm text-slate-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#0077B6]"
          />
          <button
            type="submit"
            className="w-11 h-11 rounded-full bg-[#0077B6] hover:bg-[#005F92] text-white flex items-center justify-center shrink-0 shadow-md transition-colors"
          >
            <Send className="w-4 h-4" />
          </button>
        </form>
      </div>
    </div>
  );
}
