'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import GroupPicker from '../../../components/GroupPicker';
import { useSettings, useIAIS } from '../../../lib/hooks';

function ThemeToggle() {
  const [theme, setTheme] = useState('system');
  useEffect(() => {
    try {
      setTheme(localStorage.getItem('petrsu_theme') || 'system');
    } catch (e) {}
  }, []);
  const apply = (t) => {
    setTheme(t);
    localStorage.setItem('petrsu_theme', t);
    if (t === 'dark') document.documentElement.dataset.theme = 'dark';
    else if (t === 'light') delete document.documentElement.dataset.theme;
    else {
      if (window.matchMedia('(prefers-color-scheme: dark)').matches) document.documentElement.dataset.theme = 'dark';
      else delete document.documentElement.dataset.theme;
    }
  };
  return (
    <div className="seg" role="radiogroup" aria-label="Тема оформления">
      <button type="button" role="radio" aria-checked={theme === 'system'} className={theme === 'system' ? 'active' : ''} onClick={() => apply('system')}>Системная</button>
      <button type="button" role="radio" aria-checked={theme === 'light'} className={theme === 'light' ? 'active' : ''} onClick={() => apply('light')}>Светлая</button>
      <button type="button" role="radio" aria-checked={theme === 'dark'} className={theme === 'dark' ? 'active' : ''} onClick={() => apply('dark')}>Тёмная</button>
    </div>
  );
}

export default function SettingsPage() {
  const [settings, save] = useSettings();
  const [iais, refreshIAIS] = useIAIS();
  const [pickGroup, setPickGroup] = useState(false);
  const [saved, setSaved] = useState(false);

  if (!settings) return null;

  const flash = () => {
    setSaved(true);
    setTimeout(() => setSaved(false), 1800);
  };

  const logout = async () => {
    await fetch('/api/iais/logout', { method: 'POST' });
    refreshIAIS();
    flash();
  };

  return (
    <div className="page stack-md">
      <header>
        <h1 className="page-title">Настройки</h1>
      </header>

      <section className="card stack-sm">
        <span className="label">Учебная группа</span>
        {pickGroup ? (
          <GroupPicker
            selected={settings.group}
            onSelect={(code) => {
              save({ group: code, subgroup: 'all' });
              setPickGroup(false);
              flash();
            }}
            height={220}
          />
        ) : (
          <div className="row-between">
            <span className="pill accent mono">{settings.group}</span>
            <button type="button" className="btn btn-sm" onClick={() => setPickGroup(true)}>
              Сменить группу
            </button>
          </div>
        )}
        {saved && <div className="pill success" style={{ alignSelf: 'flex-start' }}>Сохранено</div>}
      </section>

      <section className="stack-sm">
        <h2 className="section-title" style={{ margin: 0 }}>Кабинет ИАИС</h2>
        <div className="card stack-sm">
          {iais.loading ? (
            <div className="skeleton sk-line" style={{ width: '50%' }} />
          ) : iais.connected ? (
            <>
              <div className="row-between">
                <div>
                  <div className="row-title">{iais.user?.name || 'Сессия ИАИС активна'}</div>
                  <div className="xsmall muted">Сессия Цифрового пространства (6 часов)</div>
                </div>
                <span className="pill success">активен</span>
              </div>
              <button type="button" className="btn btn-block btn-danger-ghost" onClick={logout}>
                Выйти из ИАИС
              </button>
            </>
          ) : (
            <>
              <div className="row-title">Кабинет не подключён</div>
              <p className="hint">
                Войдите по логину ИАИС, чтобы открыть зачётку, текущий контроль, физкультуру,
                стипендию и Moodle.
              </p>
              <Link href="/app/profile" className="btn btn-primary btn-block">
                Войти в кабинет
              </Link>
            </>
          )}
          <p className="hint">
            Пароль используется один раз в момент входа и нигде не сохраняется.
          </p>
        </div>
      </section>

      <section className="stack-sm">
        <h2 className="section-title" style={{ margin: 0 }}>Оформление</h2>
        <div className="card">
          <ThemeToggle />
        </div>
      </section>

      <section className="stack-sm">
        <h2 className="section-title" style={{ margin: 0 }}>Локальные данные</h2>
        <div className="card stack-sm">
          <p className="hint">
            В браузере сохраняются только выбранная группа, подгруппа и тема оформления.
          </p>
          <button
            type="button"
            className="btn btn-block btn-danger-ghost"
            onClick={() => {
              localStorage.clear();
              location.reload();
            }}
          >
            Сбросить локальные данные
          </button>
        </div>
      </section>
    </div>
  );
}
