'use client';

import { useEffect, useState } from 'react';

const TYPES = ['Идея', 'Проблема', 'Другое'];
const PLATFORMS = ['Веб', 'Android', 'iOS'];

function statusTone(s) {
  if (s === 'Готово') return 'success';
  if (s === 'Запланировано') return 'accent';
  if (s === 'На проверке') return 'warn';
  return 'neutral';
}

export default function IdeasPage() {
  const [items, setItems] = useState(null);
  const [filter, setFilter] = useState('Все');
  const [type, setType] = useState('Идея');
  const [platform, setPlatform] = useState('Веб');
  const [title, setTitle] = useState('');
  const [details, setDetails] = useState('');
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const [toast, setToast] = useState(null);
  const [voted, setVoted] = useState({});

  useEffect(() => {
    try {
      setVoted(JSON.parse(localStorage.getItem('petrsu_idea_votes') || '{}'));
    } catch (e) {}
    fetch('/api/ideas')
      .then((r) => r.json())
      .then((j) => setItems(Array.isArray(j) ? j : []))
      .catch(() => setItems([]));
  }, []);

  const flash = (msg) => {
    setToast(msg);
    setTimeout(() => setToast(null), 2400);
  };

  const toggleVote = async (id) => {
    const already = !!voted[id];
    const delta = already ? -1 : 1;
    const nextVoted = { ...voted, [id]: !already };
    setVoted(nextVoted);
    try {
      localStorage.setItem('petrsu_idea_votes', JSON.stringify(nextVoted));
    } catch (e) {}

    setItems((prev) =>
      prev ? prev.map((x) => (x.id === id ? { ...x, votes: Math.max(0, x.votes + delta) } : x)) : prev
    );

    try {
      await fetch('/api/ideas', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ action: 'vote', id, delta }),
      });
    } catch (e) {}
  };

  const submit = async (e) => {
    e.preventDefault();
    if (title.trim().length < 4) {
      setError('Укажите заголовок (минимум 4 символа)');
      return;
    }
    if (details.trim().length < 10) {
      setError('Опишите подробнее (минимум 10 символов)');
      return;
    }
    setBusy(true);
    setError(null);
    try {
      const r = await fetch('/api/ideas', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ type, platform, title, details }),
      });
      const j = await r.json();
      if (!r.ok) throw new Error(j.error || 'Не удалось отправить');
      setItems((prev) => [j.item, ...(prev || [])]);
      const nextVoted = { ...voted, [j.item.id]: true };
      setVoted(nextVoted);
      try {
        localStorage.setItem('petrsu_idea_votes', JSON.stringify(nextVoted));
      } catch (e) {}
      setTitle('');
      setDetails('');
      flash('Запись добавлена в общий список');
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  const visible = (items || []).filter((x) => filter === 'Все' || x.type === filter);

  return (
    <div className="page stack-md">
      <header>
        <h1 className="page-title">Идеи и баги</h1>
        <p className="page-sub">
          Предлагайте новые функции для PetrSU.Widgets или сообщайте о проблемах. Голосуйте за то,
          что нужно в первую очередь.
        </p>
      </header>

      <form className="card stack-sm" onSubmit={submit} noValidate>
        <div className="seg" role="tablist" aria-label="Тип обращения">
          {TYPES.map((t) => (
            <button
              key={t}
              type="button"
              role="tab"
              aria-selected={type === t}
              className={type === t ? 'active' : ''}
              onClick={() => setType(t)}
            >
              {t}
            </button>
          ))}
        </div>

        <div className="field">
          <label className="label" htmlFor="idea-title">Заголовок</label>
          <input
            id="idea-title"
            className="input"
            placeholder="Коротко: что добавить или исправить"
            value={title}
            maxLength={120}
            onChange={(e) => {
              setTitle(e.target.value);
              if (error) setError(null);
            }}
          />
        </div>

        <div className="field">
          <div className="row-between">
            <label className="label" htmlFor="idea-details">Подробности</label>
            <span className="xsmall muted mono">{details.length}/1500</span>
          </div>
          <textarea
            id="idea-details"
            className="textarea"
            rows="3"
            maxLength={1500}
            placeholder="Как это должно работать или при каких действиях возникает ошибка..."
            value={details}
            onChange={(e) => {
              setDetails(e.target.value);
              if (error) setError(null);
            }}
          />
        </div>

        <div className="field">
          <span className="label">Платформа</span>
          <div className="chip-row">
            {PLATFORMS.map((p) => (
              <button
                key={p}
                type="button"
                className={'filter-chip' + (platform === p ? ' active' : '')}
                onClick={() => setPlatform(p)}
              >
                {p}
              </button>
            ))}
          </div>
        </div>

        {error && <div className="error-box" role="alert">{error}</div>}

        <button type="submit" className="btn btn-primary btn-block" disabled={busy}>
          {busy ? 'Отправляем...' : 'Отправить предложение'}
        </button>
      </form>

      <section className="stack-sm">
        <div className="row-between">
          <h2 className="section-title" style={{ margin: 0 }}>
            Список ({visible.length})
          </h2>
          <div className="chip-row">
            {['Все', ...TYPES].map((f) => (
              <button
                key={f}
                type="button"
                className={'filter-chip' + (filter === f ? ' active' : '')}
                onClick={() => setFilter(f)}
              >
                {f}
              </button>
            ))}
          </div>
        </div>

        {items === null ? (
          <div className="skeleton sk-card" />
        ) : visible.length === 0 ? (
          <div className="empty">
            <b>Пока пусто</b>
            <span>В категории «{filter}» ещё нет записей.</span>
          </div>
        ) : (
          <div className="stack-sm">
            {visible.map((item) => {
              const isVoted = !!voted[item.id];
              return (
                <article className="card idea-card" key={item.id}>
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div className="row" style={{ gap: 6, flexWrap: 'wrap', marginBottom: 6 }}>
                      <span className={'pill ' + statusTone(item.status)}>{item.status}</span>
                      <span className="pill neutral">{item.type}</span>
                      <span className="xsmall muted">{item.platform}</span>
                    </div>
                    <h3 className="row-title" style={{ marginBottom: 4 }}>{item.title}</h3>
                    <p className="small muted" style={{ margin: 0 }}>{item.details}</p>
                  </div>
                  <button
                    type="button"
                    className={'vote-btn' + (isVoted ? ' active' : '')}
                    onClick={() => toggleVote(item.id)}
                    aria-pressed={isVoted}
                    aria-label={`Поддержать: ${item.votes}`}
                  >
                    <svg viewBox="0 0 16 16" width="14" height="14" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                      <path d="M8 3.5 3.5 8.5h9L8 3.5Z" fill={isVoted ? 'currentColor' : 'none'} />
                    </svg>
                    <span className="mono">{item.votes}</span>
                  </button>
                </article>
              );
            })}
          </div>
        )}
      </section>

      {toast && (
        <div className="toast" role="status" aria-live="polite">
          {toast}
        </div>
      )}
    </div>
  );
}
