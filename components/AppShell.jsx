'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { useEffect, useState } from 'react';
import GroupPicker from './GroupPicker';
import { IcoToday, IcoSchedule, IcoGrades, IcoMap, IcoMore, LogoMark } from './Icons';
import { useSettings, writeSettings } from '../lib/hooks';

// Нижняя навигация в стиле Material 3 (как на скринах ITMO.Widgets)
const TABS = [
  { href: '/app/profile', label: 'Зачётка', ico: IcoGrades, match: (p) => p.startsWith('/app/profile') || p.startsWith('/app/grades') },
  { href: '/app/schedule', label: 'Расписание', ico: IcoSchedule, match: (p) => p.startsWith('/app/schedule') },
  { href: '/app', label: 'Сегодня', ico: IcoToday, match: (p) => p === '/app' },
  { href: '/app/map', label: 'Корпуса', ico: IcoMap, match: (p) => p.startsWith('/app/map') },
  {
    href: '/app/more',
    label: 'Профиль',
    ico: IcoMore,
    match: (p) => ['/app/more', '/app/teachers', '/app/settings', '/app/ideas', '/app/mcp'].some((x) => p.startsWith(x)),
  },
];

function Onboarding({ onDone }) {
  const [step, setStep] = useState(0);
  return (
    <div className="onboarding-overlay">
      <div className="onboarding-card">
        {step === 0 ? (
          <div className="stack-md center">
            <div style={{ display: 'flex', justifyContent: 'center' }}>
              <LogoMark size={48} />
            </div>
            <div className="stack-xs">
              <h1 className="page-title" style={{ fontSize: 28 }}>
                PetrSU<span style={{ color: 'var(--accent)' }}>.Widgets</span>
              </h1>
              <p className="muted small" style={{ margin: '0 auto', maxWidth: 360 }}>
                Расписание групп ПетрГУ, чужое расписание друзей, зачётка ИАИС и MCP-сервер.
              </p>
            </div>
            <button type="button" className="btn btn-primary btn-block" onClick={() => setStep(1)}>
              Выбрать учебную группу
            </button>
          </div>
        ) : (
          <div className="stack-sm">
            <div>
              <h2 className="page-title" style={{ fontSize: 22 }}>Ваша группа</h2>
              <p className="muted small" style={{ margin: '4px 0 0' }}>
                Введите номер группы — расписание загрузится автоматически.
              </p>
            </div>
            <GroupPicker
              onSelect={(code) => {
                writeSettings({ group: code, subgroup: 'all' });
                onDone();
              }}
            />
          </div>
        )}
      </div>
    </div>
  );
}

export default function AppShell({ children }) {
  const pathname = usePathname();
  const [settings] = useSettings();
  const [ready, setReady] = useState(false);

  useEffect(() => {
    const t = setTimeout(() => setReady(true), 0);
    return () => clearTimeout(t);
  }, []);

  const needOnboarding = ready && settings !== null && !settings.group;

  return (
    <div className="app-shell">
      {needOnboarding && <Onboarding onDone={() => {}} />}

      <main>{children}</main>

      <nav className="tabbar" aria-label="Основная навигация">
        <div className="tabbar-inner">
          {TABS.map((t) => {
            const active = t.match(pathname);
            const Ico = t.ico;
            return (
              <Link
                href={t.href}
                className={'tab' + (active ? ' active' : '')}
                key={t.href}
                aria-current={active ? 'page' : undefined}
              >
                <span className="tab-pill">
                  <Ico active={active} />
                </span>
                <span>{t.label}</span>
              </Link>
            );
          })}
        </div>
      </nav>
    </div>
  );
}
