'use client';

import { useCallback, useEffect, useState } from 'react';

const SEEN_KEY = 'petrsu_moodle2_seen';

function fmtDue(ms) {
  if (!ms) return 'Срок не указан';
  const d = new Date(ms);
  return d.toLocaleString('ru-RU', {
    day: 'numeric',
    month: 'short',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export default function Moodle2Panel() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [form, setForm] = useState({ username: '', password: '' });
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);
  const [seenIds, setSeenIds] = useState([]);

  useEffect(() => {
    try {
      const saved = JSON.parse(localStorage.getItem(SEEN_KEY) || '[]');
      if (Array.isArray(saved)) setSeenIds(saved);
    } catch {}
  }, []);

  const load = useCallback(() => {
    setLoading(true);
    fetch('/api/moodle/data')
      .then((r) => r.json())
      .then((j) => setData(j))
      .catch(() => setData({ connected: false, error: 'Не удалось связаться с сервером' }))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const submit = async (e) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const r = await fetch('/api/moodle/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(form),
      });
      const j = await r.json();
      if (!r.ok) throw new Error(j.error || 'Не удалось войти в Moodle 2');
      setForm({ username: '', password: '' });
      load();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  const logout = async () => {
    await fetch('/api/moodle/logout', { method: 'POST' });
    setData({ connected: false });
  };

  const markAllSeen = () => {
    const ids = (data?.assignments || []).map((a) => a.id);
    const merged = [...new Set([...seenIds, ...ids])];
    setSeenIds(merged);
    try {
      localStorage.setItem(SEEN_KEY, JSON.stringify(merged));
    } catch {}
  };

  if (loading) {
    return (
      <div className="stack-sm">
        <div className="skeleton sk-card" />
        <div className="skeleton sk-card" />
      </div>
    );
  }

  if (!data?.connected) {
    return (
      <form className="card stack-sm" onSubmit={submit} noValidate>
        <div className="row-between">
          <span className="pill accent">moodle2.petrsu.ru</span>
          <a href="https://moodle2.petrsu.ru/my/courses.php" target="_blank" rel="noreferrer" className="xsmall link-subtle">
            Открыть Moodle 2 ↗
          </a>
        </div>
        <p className="small muted" style={{ margin: 0 }}>
          Войдите в Moodle 2, чтобы видеть новые задания от преподавателей, дедлайны и прогресс по курсам.
        </p>

        <div className="field">
          <label className="label" htmlFor="m2-user">Логин Moodle 2</label>
          <input
            id="m2-user"
            className="input"
            placeholder="Логин от moodle2.petrsu.ru"
            value={form.username}
            onChange={(e) => setForm({ ...form, username: e.target.value })}
            autoCapitalize="none"
            required
          />
        </div>
        <div className="field">
          <label className="label" htmlFor="m2-pass">Пароль</label>
          <input
            id="m2-pass"
            className="input"
            type="password"
            placeholder="Пароль от Moodle 2"
            value={form.password}
            onChange={(e) => setForm({ ...form, password: e.target.value })}
            required
          />
        </div>

        {error && <div className="error-box" role="alert">{error}</div>}

        <button type="submit" className="btn btn-primary btn-block" disabled={busy}>
          {busy && <span className="spin" aria-hidden="true" />}
          {busy ? 'Подключаем Moodle 2...' : 'Подключить moodle2.petrsu.ru'}
        </button>

        <p className="hint">
          Пароль используется один раз для получения сессии и нигде не сохраняется.
        </p>
      </form>
    );
  }

  const assignments = data.assignments || [];
  const courses = data.courses || [];
  const newCount = assignments.filter((a) => !seenIds.includes(a.id)).length;

  return (
    <div className="stack-md">
      <div className="row-between" style={{ flexWrap: 'wrap', gap: 8 }}>
        <div className="row" style={{ gap: 8 }}>
          <span className="pill success">moodle2.petrsu.ru</span>
          {newCount > 0 && <span className="pill accent">Новых: {newCount}</span>}
        </div>
        <div className="row" style={{ gap: 6 }}>
          {newCount > 0 && (
            <button type="button" className="btn btn-sm" onClick={markAllSeen}>
              Прочитано
            </button>
          )}
          <button type="button" className="btn btn-sm" onClick={load}>
            Обновить
          </button>
          <button type="button" className="btn btn-sm btn-danger-ghost" onClick={logout}>
            Выйти
          </button>
        </div>
      </div>

      {/* Новые и ближайшие задания по курсам */}
      <section className="stack-sm">
        <h2 className="section-title" style={{ margin: 0, fontSize: 16, color: 'var(--fg)' }}>
          Задания и дедлайны ({assignments.length})
        </h2>

        {assignments.length === 0 ? (
          <div className="empty">
            <b>Новых заданий нет</b>
            <span>На ближайшие 60 дней в moodle2.petrsu.ru активных дедлайнов не найдено.</span>
          </div>
        ) : (
          <div className="stack-xs">
            {assignments.map((a) => {
              const isNew = !seenIds.includes(a.id);
              return (
                <a
                  key={a.id}
                  href={a.url}
                  target="_blank"
                  rel="noreferrer"
                  className="m3-grade-card"
                  style={{ transition: 'border-color 140ms ease' }}
                >
                  <div style={{ minWidth: 0 }}>
                    <div className="row" style={{ gap: 6, flexWrap: 'wrap', marginBottom: 3 }}>
                      {isNew && <span className="pill accent">Новое</span>}
                      {a.overdue && <span className="pill danger">Просрочено</span>}
                      <span className="xsmall muted truncate">{a.course}</span>
                    </div>
                    <div className="row-title">{a.name}</div>
                    <div className="xsmall muted mono" style={{ marginTop: 3 }}>
                      Срок: {fmtDue(a.dueAt)}
                    </div>
                  </div>
                  <span className="xsmall muted" aria-hidden="true">↗</span>
                </a>
              );
            })}
          </div>
        )}
      </section>

      {/* Мои курсы Moodle 2 */}
      <section className="stack-sm">
        <h2 className="section-title" style={{ margin: 0, fontSize: 16, color: 'var(--fg)' }}>
          Мои курсы ({courses.length})
        </h2>

        {courses.length === 0 ? (
          <div className="empty">
            <b>Курсы не найдены</b>
            <span>На странице my/courses.php пока нет активных курсов.</span>
          </div>
        ) : (
          <div className="stack-xs">
            {courses.map((c) => (
              <a
                key={c.id}
                href={c.url}
                target="_blank"
                rel="noreferrer"
                className="m3-grade-card"
              >
                <div style={{ flex: 1, minWidth: 0 }}>
                  <div className="row-title">{c.name}</div>
                  {c.category && <div className="xsmall muted" style={{ marginTop: 2 }}>{c.category}</div>}
                  {c.progress !== null && (
                    <div className="row" style={{ gap: 8, marginTop: 8 }}>
                      <div className="progress-track" style={{ flex: 1 }}>
                        <i style={{ width: `${c.progress}%` }} />
                      </div>
                      <span className="xsmall mono muted">{c.progress}%</span>
                    </div>
                  )}
                </div>
                <span className="xsmall muted" aria-hidden="true">↗</span>
              </a>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
