'use client';

import { useCallback, useEffect, useMemo, useState } from 'react';
import { useIAIS } from '../../../lib/hooks';
import Moodle2Panel from '../../../components/Moodle2Panel';

const TABS = [
  { id: 'recordbook', label: 'Зачётка' },
  { id: 'sport', label: 'Спорт' },
  { id: 'notifications', label: 'Уведомления' },
  { id: 'scoresheet', label: 'Контроль' },
  { id: 'grant', label: 'Стипендия' },
  { id: 'moodle', label: 'Moodle' },
  { id: 'profile', label: 'О себе' },
];

function gradeTone(g) {
  if (g === 'зачёт' || g === 'зачтено') return 'pass';
  if (g === 'не зачёт' || g === 'незачёт' || g === 'не зачтено') return 'fail';
  if (g === 5) return 'g5';
  if (g === 4) return 'g4';
  if (g === 3) return 'g3';
  if (g === 2) return 'g2';
  return 'neutral';
}

function gradeStats(rows) {
  let sum = 0;
  let exams = 0;
  let passed = 0;
  for (const r of rows) {
    if (typeof r.grade === 'number') {
      sum += r.grade;
      exams += 1;
      if (r.grade >= 3) passed += 1;
    } else if (r.grade === 'зачёт' || r.grade === 'зачтено') {
      passed += 1;
    }
  }
  return {
    avg: exams ? Math.round((sum / exams) * 100) / 100 : null,
    passed,
    total: rows.length,
  };
}

function DataTable({ t }) {
  return (
    <div className="dtable-wrap">
      <table className="dtable">
        <thead>
          <tr>
            {t.headers.map((h, i) => (
              <th key={i}>{h || ' '}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {t.rows.map((r, i) => (
            <tr key={i}>
              {r.map((c, j) => (
                <td key={j}>{c || ' '}</td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function KVList({ kv }) {
  return (
    <div className="kv-list">
      {kv.map((row, i) => (
        <div className="kv-row" key={i}>
          <span className="kv-k">{row.k}</span>
          <span className="kv-v">{row.v}</span>
        </div>
      ))}
    </div>
  );
}

function DocView({ doc }) {
  if (!doc || !doc.blocks.length) {
    return (
      <div className="empty">
        <b>Раздел пуст</b>
        <span>На странице кабинета нет данных для отображения.</span>
      </div>
    );
  }
  return (
    <div className="stack-md">
      {doc.blocks.map((b, i) => {
        const hasKV = b.kv.length > 0;
        const hasTables = b.tables.length > 0;
        if (!hasKV && !hasTables) return null;
        return (
          <section key={i} className="stack-sm">
            {b.heading && <h2 className="section-title">{b.heading}</h2>}
            {hasKV && (
              <div className="card">
                <KVList kv={b.kv} />
              </div>
            )}
            {hasTables &&
              b.tables.map((t, j) => (
                <div className="card card-flush" key={j}>
                  <DataTable t={t} />
                </div>
              ))}
          </section>
        );
      })}
    </div>
  );
}

// Зачётка в стиле скриншота 1: карточка Сессия + отдельные тёмные карточки дисциплин
function RecordbookView({ data }) {
  const [semFilter, setSemFilter] = useState('all');
  const [query, setQuery] = useState('');

  const rows = data.grades?.rows || [];
  const semesters = useMemo(() => {
    const s = new Set();
    for (const r of rows) if (r.semester) s.add(r.semester);
    return [...s];
  }, [rows]);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return rows.filter((r) => {
      if (semFilter !== 'all' && (r.semester || 'Результаты') !== semFilter) return false;
      if (q && !r.subject.toLowerCase().includes(q) && !(r.teacher || '').toLowerCase().includes(q)) {
        return false;
      }
      return true;
    });
  }, [rows, semFilter, query]);

  if (!rows.length) {
    return (
      <div className="stack-md">
        <div className="notice">
          Таблицу оценок не удалось разобрать автоматически — показаны исходные таблицы из кабинета.
        </div>
        <DocView doc={data.doc} />
      </div>
    );
  }

  const stats = gradeStats(filtered);
  const pct = stats.total ? Math.round((stats.passed / stats.total) * 100) : 0;

  return (
    <div className="stack-md">
      <section className="session-card">
        <div className="xsmall" style={{ opacity: 0.82 }}>Сессия · Зачётная книжка</div>
        <div className="session-big">
          Сдано <b className="mono">{stats.passed}</b>{' '}
          <span style={{ fontSize: 16, fontWeight: 400, opacity: 0.8 }}>из {stats.total}</span>
        </div>
        <div className="session-bar">
          <i style={{ width: `${pct}%` }} />
        </div>
        <div className="session-divider" />
        <div className="row-between">
          <div>
            <div className="xsmall" style={{ opacity: 0.78 }}>Средний балл</div>
            <div className="mono" style={{ fontSize: 20, fontWeight: 600 }}>
              {stats.avg !== null ? stats.avg.toFixed(2) : '—'}
            </div>
          </div>
          <div style={{ textAlign: 'right' }}>
            <div className="xsmall" style={{ opacity: 0.78 }}>Источник</div>
            <div className="small" style={{ fontWeight: 500 }}>ИАИС ПетрГУ</div>
          </div>
        </div>
      </section>

      <div className="stack-sm">
        <input
          className="input"
          placeholder="Поиск дисциплины или преподавателя..."
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          aria-label="Поиск по зачётке"
        />
        {semesters.length > 1 && (
          <div className="chip-row">
            <button
              type="button"
              className={'filter-chip' + (semFilter === 'all' ? ' active' : '')}
              onClick={() => setSemFilter('all')}
            >
              Все ({rows.length})
            </button>
            {semesters.map((s) => (
              <button
                key={s}
                type="button"
                className={'filter-chip' + (semFilter === s ? ' active' : '')}
                onClick={() => setSemFilter(s)}
              >
                {s}
              </button>
            ))}
          </div>
        )}
      </div>

      <section className="stack-sm">
        <h2 className="section-title" style={{ margin: 0, fontSize: 16, color: 'var(--fg)' }}>
          Дисциплины
        </h2>

        {filtered.length === 0 ? (
          <div className="empty">
            <b>Ничего не найдено</b>
            <span>По запросу «{query}» записей нет.</span>
          </div>
        ) : (
          <div className="stack-xs">
            {filtered.map((r, i) => (
              <article className="m3-grade-card" key={i}>
                <div style={{ minWidth: 0 }}>
                  <div className="row-title">{r.subject || '—'}</div>
                  <div className="xsmall muted" style={{ marginTop: 3 }}>
                    {[r.kind, r.date, r.semester].filter(Boolean).join(' · ') || 'ИАИС'}
                  </div>
                </div>
                <div className="m3-grade-right">
                  <span className={'grade-val ' + gradeTone(r.grade)}>{r.grade}</span>
                  <span className="xsmall muted">ИАИС</span>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}

function SportView({ data }) {
  const s = data.sport;
  const [goal, setGoal] = useState(54);

  useEffect(() => {
    try {
      const saved = parseInt(localStorage.getItem('petrsu_sport_goal') || '54', 10);
      if (Number.isFinite(saved) && saved >= 10 && saved <= 200) setGoal(saved);
    } catch {}
  }, []);

  const updateGoal = (next) => {
    const clamped = Math.max(10, Math.min(200, next));
    setGoal(clamped);
    try {
      localStorage.setItem('petrsu_sport_goal', String(clamped));
    } catch {}
  };

  if (!s) return <DocView doc={data.doc} />;
  const pct = Math.min(100, Math.max(0, Math.round((s.total / goal) * 100)));
  const dashOffset = 213.6 - (213.6 * pct) / 100;
  const left = Math.max(0, goal - s.total);

  return (
    <div className="stack-md">
      <div className="sport-ring-card" style={{ borderRadius: 22, padding: 20 }}>
        <svg viewBox="0 0 84 84" width="84" height="84" aria-hidden="true">
          <circle cx="42" cy="42" r="34" fill="none" stroke="rgba(255,255,255,0.14)" strokeWidth="7" />
          <circle
            cx="42"
            cy="42"
            r="34"
            fill="none"
            stroke="#f07b9a"
            strokeWidth="7"
            strokeLinecap="round"
            strokeDasharray="213.6"
            strokeDashoffset={dashOffset}
            transform="rotate(-90 42 42)"
          />
          <text x="42" y="40" textAnchor="middle" fill="#fff" fontSize="18" fontWeight="700">{s.total}</text>
          <text x="42" y="54" textAnchor="middle" fill="rgba(255,255,255,0.72)" fontSize="9.5">из {goal}</text>
        </svg>
        <div className="stack-xs" style={{ flex: 1 }}>
          <div style={{ fontSize: 18, fontWeight: 600, color: '#fff' }}>Физическая культура</div>
          <div className="small" style={{ color: 'rgba(255,255,255,0.82)' }}>
            Всего баллов: <b className="mono">{s.total}</b>
          </div>
          <div className="xsmall" style={{ color: 'rgba(255,255,255,0.68)' }}>
            {left > 0 ? `До зачёта (${goal}) осталось: ${left}` : `Порог зачёта (${goal}) выполнен!`}
          </div>
          <div className="row" style={{ gap: 6, marginTop: 4 }}>
            <span className="xsmall" style={{ color: 'rgba(255,255,255,0.7)' }}>Порог:</span>
            <button type="button" className="btn btn-sm" style={{ minHeight: 26, padding: '0 8px' }} onClick={() => updateGoal(goal - 2)}>−</button>
            <span className="mono small" style={{ color: '#fff', fontWeight: 600 }}>{goal}</span>
            <button type="button" className="btn btn-sm" style={{ minHeight: 26, padding: '0 8px' }} onClick={() => updateGoal(goal + 2)}>+</button>
          </div>
        </div>
      </div>

      <div className="tiles">
        {[
          ['Нормативы', s.normatives],
          ['Походы', s.hikes],
          ['Доп. занятия', s.extra],
          ['Прочая активность', s.other],
        ].map(([label, val]) => (
          <div className="card stack-xs" key={label}>
            <span className="xsmall muted">{label}</span>
            <span className="mono" style={{ fontSize: 26, fontWeight: 700 }}>{val}</span>
          </div>
        ))}
      </div>
    </div>
  );
}

function NotificationsView({ data }) {
  const list = data.notifications || [];
  if (!list.length) {
    return (
      <div className="empty">
        <b>Уведомлений нет</b>
        <span>На странице student.petrsu.ru/profile/notification новых сообщений не найдено.</span>
      </div>
    );
  }
  return (
    <div className="stack-xs">
      {list.map((n, i) => (
        <article className="m3-grade-card" key={i} style={{ alignItems: 'flex-start' }}>
          <div style={{ minWidth: 0, width: '100%' }}>
            <div className="row-between" style={{ marginBottom: 4 }}>
              {n.subject ? <b className="small">{n.subject}</b> : <span />}
              {n.date && <span className="xsmall muted mono">{n.date}</span>}
            </div>
            <div className="small muted" style={{ lineHeight: 1.5 }}>{n.text}</div>
          </div>
        </article>
      ))}
    </div>
  );
}

function MoodleView({ data }) {
  const hasCourses = data?.courses && data.courses.length > 0;

  return (
    <div className="stack-md">
      <Moodle2Panel />

      {hasCourses && (
        <section className="stack-xs">
          <h2 className="section-title" style={{ margin: '0 0 6px' }}>
            Курсы из Цифрового пространства ({data.courses.length})
          </h2>
          {data.courses.map((c, i) => (
            <div className="m3-grade-card" key={i}>
              <div className="row-title">{c.name}</div>
            </div>
          ))}
        </section>
      )}
    </div>
  );
}

export default function ProfilePage() {
  const [iais, refreshIAIS] = useIAIS();
  const [form, setForm] = useState({ username: '', password: '' });
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);
  const [tab, setTab] = useState('recordbook');
  const [data, setData] = useState(null);
  const [fetchErr, setFetchErr] = useState(null);
  const [loading, setLoading] = useState(false);

  const load = useCallback((name) => {
    setLoading(true);
    setFetchErr(null);
    fetch('/api/iais/section?name=' + name)
      .then(async (r) => {
        const j = await r.json();
        if (!r.ok) throw new Error(j.error || 'Ошибка загрузки раздела');
        setData(j);
      })
      .catch((e) => setFetchErr(e.message))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    if (iais.connected) load(tab);
  }, [iais.connected, tab, load]);

  const submit = async (e) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const r = await fetch('/api/iais/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(form),
      });
      const j = await r.json();
      if (!r.ok) throw new Error(j.error || 'Не удалось войти');
      setForm({ username: '', password: '' });
      refreshIAIS();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  const logout = async () => {
    await fetch('/api/iais/logout', { method: 'POST' });
    setData(null);
    setFetchErr(null);
    refreshIAIS();
  };

  if (iais.loading) {
    return (
      <div className="page stack-sm">
        <div className="skeleton sk-line" style={{ width: '40%' }} />
        <div className="skeleton sk-card" />
      </div>
    );
  }

  if (!iais.connected) {
    return (
      <div className="page stack-md">
        <header>
          <h1 className="page-title">Зачётка и Moodle 2</h1>
          <p className="page-sub">
            Войдите в ИАИС (зачётка, текущий контроль, физкультура, стипендия) или сразу подключите
            moodle2.petrsu.ru для отслеживания новых заданий.
          </p>
        </header>

        <div className="seg" role="tablist" aria-label="Выбор входа">
          <button
            type="button"
            role="tab"
            aria-selected={tab !== 'moodle'}
            className={tab !== 'moodle' ? 'active' : ''}
            onClick={() => setTab('recordbook')}
          >
            Кабинет ИАИС
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={tab === 'moodle'}
            className={tab === 'moodle' ? 'active' : ''}
            onClick={() => setTab('moodle')}
          >
            Moodle 2 (задания)
          </button>
        </div>

        {tab === 'moodle' ? (
          <Moodle2Panel />
        ) : (
          <form className="card stack-sm" onSubmit={submit} noValidate>
            <div className="row-between">
              <span className="pill accent">student.petrsu.ru</span>
              <a href="https://student.petrsu.ru" target="_blank" rel="noreferrer" className="xsmall link-subtle">
                Открыть сайт
              </a>
            </div>

            <div className="field">
              <label className="label" htmlFor="iais-user">Логин ИАИС</label>
              <input
                id="iais-user"
                className="input"
                placeholder="Логин от student.petrsu.ru"
                value={form.username}
                onChange={(e) => setForm({ ...form, username: e.target.value })}
                autoCapitalize="none"
                autoComplete="username"
                required
              />
            </div>

            <div className="field">
              <label className="label" htmlFor="iais-pass">Пароль</label>
              <input
                id="iais-pass"
                className="input"
                type="password"
                placeholder="Пароль от ИАИС"
                value={form.password}
                onChange={(e) => setForm({ ...form, password: e.target.value })}
                autoComplete="current-password"
                required
              />
            </div>

            {error && <div className="error-box" role="alert">{error}</div>}

            <button className="btn btn-primary btn-block" disabled={busy}>
              {busy && <span className="spin" aria-hidden="true" />}
              {busy ? 'Входим через auth.petrsu.ru...' : 'Войти в ИАИС + Moodle 2'}
            </button>

            <p className="hint">
              Пароль используется один раз и нигде не сохраняется. Сессия хранится в памяти сервера
              6 часов и удаляется кнопкой «Выйти».
            </p>
          </form>
        )}
      </div>
    );
  }

  const isRecord = tab === 'recordbook' && data?.section === 'recordbook';
  const isSport = tab === 'sport' && data?.section === 'sport';
  const isNotif = tab === 'notifications' && data?.section === 'notifications';
  const isMoodle = tab === 'moodle' && data?.section === 'moodle';

  return (
    <div className="page stack-md">
      <header className="row-between">
        <div style={{ minWidth: 0 }}>
          <h1 className="page-title">Зачётка</h1>
          <div className="muted small truncate">
            {data?.user?.name || 'Цифровое пространство ПетрГУ'}
          </div>
        </div>
        <div className="row" style={{ gap: 6 }}>
          <button type="button" className="btn btn-sm" onClick={() => load(tab)} disabled={loading}>
            Обновить
          </button>
          <button type="button" className="btn btn-sm btn-danger-ghost" onClick={logout}>
            Выйти
          </button>
        </div>
      </header>

      <div className="seg seg-scroll" role="tablist" aria-label="Разделы кабинета">
        {TABS.map((t) => (
          <button
            key={t.id}
            type="button"
            role="tab"
            aria-selected={tab === t.id}
            className={'seg-btn' + (tab === t.id ? ' active' : '')}
            onClick={() => setTab(t.id)}
          >
            {t.label}
          </button>
        ))}
      </div>

      {loading && (
        <div className="stack-sm">
          <div className="skeleton sk-card" />
          <div className="skeleton sk-card" />
        </div>
      )}

      {!loading && fetchErr && (
        <div className="card stack-sm">
          <div className="error-box" role="alert">{fetchErr}</div>
          <button type="button" className="btn btn-block" onClick={() => load(tab)}>
            Повторить загрузку
          </button>
        </div>
      )}

      {!loading && data && !fetchErr && (
        <div key={tab} className="tab-panel">
          {isRecord && <RecordbookView data={data} />}
          {isSport && <SportView data={data} />}
          {isNotif && <NotificationsView data={data} />}
          {isMoodle && <MoodleView data={data} />}
          {!isRecord && !isSport && !isNotif && !isMoodle && <DocView doc={data.doc} />}
          <div className="source-note">
            Источник: student.petrsu.ru{data.source || ''} · без дублей меню и кураторов.
          </div>
        </div>
      )}
    </div>
  );
}
