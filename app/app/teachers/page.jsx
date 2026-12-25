'use client';

import { useEffect, useMemo, useState } from 'react';

function Stars({ n }) {
  const full = Math.round(n || 0);
  return (
    <span className="stars" aria-label={`Оценка ${n || 0} из 5`}>
      {'★'.repeat(full)}
      <span style={{ opacity: 0.24 }}>{'★'.repeat(5 - full)}</span>
    </span>
  );
}

function fmtDate(ms) {
  return new Date(ms).toLocaleDateString('ru-RU', { day: 'numeric', month: 'long' });
}

export default function TeachersPage() {
  const [lecturers, setLecturers] = useState(null);
  const [selected, setSelected] = useState('');
  const [picked, setPicked] = useState(false);
  const [data, setData] = useState(null);
  const [rating, setRating] = useState(5);
  const [text, setText] = useState('');
  const [sending, setSending] = useState(false);
  const [toast, setToast] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetch('/api/lecturers')
      .then((r) => r.json())
      .then((j) => setLecturers(Array.isArray(j) ? j : []))
      .catch(() => setLecturers([]));
  }, []);

  const load = (name) => {
    if (!name) return;
    fetch(`/api/reviews?name=${encodeURIComponent(name)}`)
      .then((r) => r.json())
      .then(setData)
      .catch(() => setData(null));
  };

  useEffect(() => {
    if (selected.trim()) load(selected.trim());
    else setData(null);
  }, [selected]);

  const matches = useMemo(() => {
    if (!lecturers || !selected.trim() || picked) return [];
    const q = selected.trim().toLowerCase();
    return lecturers.filter((n) => n.toLowerCase().includes(q)).slice(0, 7);
  }, [lecturers, selected, picked]);

  const showToast = (msg) => {
    setToast(msg);
    setTimeout(() => setToast(null), 2400);
  };

  const submit = async (e) => {
    e.preventDefault();
    if (!selected.trim()) {
      setError('Сначала выберите преподавателя из списка');
      return;
    }
    if (text.trim().length < 10) {
      setError('Отзыв слишком короткий — минимум 10 символов');
      return;
    }
    setSending(true);
    setError(null);
    try {
      const r = await fetch('/api/reviews', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ lecturer: selected.trim(), rating, text }),
      });
      const j = await r.json();
      if (!r.ok) throw new Error(j.error || 'Ошибка отправки');
      setText('');
      setRating(5);
      load(selected.trim());
      showToast('Отзыв опубликован анонимно');
    } catch (err) {
      setError(err.message || 'Ошибка сети');
    } finally {
      setSending(false);
    }
  };

  if (lecturers === null) {
    return (
      <div className="page stack-sm">
        <div className="skeleton sk-line" style={{ width: '45%' }} />
        <div className="skeleton sk-card" />
      </div>
    );
  }

  return (
    <div className="page stack-md">
      <header>
        <h1 className="page-title">Преподаватели</h1>
        <p className="page-sub">
          Анонимные отзывы студентов по реальному списку преподавателей из расписания ПетрГУ.
        </p>
      </header>

      <div className="card stack-sm">
        <div className="field">
          <label className="label" htmlFor="teacher-search">Поиск преподавателя</label>
          <input
            id="teacher-search"
            className="input"
            placeholder="Начните вводить фамилию..."
            value={selected}
            onChange={(e) => {
              setSelected(e.target.value);
              setPicked(false);
            }}
            autoComplete="off"
          />
        </div>

        {matches.length > 0 && (
          <div className="dropdown-list" role="listbox" aria-label="Результаты поиска">
            {matches.map((n) => (
              <button
                key={n}
                type="button"
                role="option"
                className="dropdown-item"
                onClick={() => {
                  setSelected(n);
                  setPicked(true);
                }}
              >
                {n}
              </button>
            ))}
          </div>
        )}

        <div className="xsmall muted">
          В базе расписания ПетрГУ: {lecturers.length} преподавателей.
        </div>
      </div>

      {selected.trim() && data && (
        <div className="card stack-md tab-panel">
          <div className="row-between">
            <div>
              <h2 className="row-title" style={{ fontSize: 16 }}>{selected.trim()}</h2>
              <div className="muted small">
                {data.count > 0 ? `${data.count} отзывов` : 'Отзывов пока нет'}
                {data.rating ? ` · средняя ${data.rating}` : ''}
              </div>
            </div>
            {data.rating && <Stars n={data.rating} />}
          </div>

          {data.count > 0 ? (
            <div className="stack-sm">
              {data.reviews.map((r, i) => (
                <div className="review" key={i}>
                  <div className="row-between" style={{ marginBottom: 4 }}>
                    <span className="xsmall muted">анонимно · {fmtDate(r.at)}</span>
                    <Stars n={r.rating} />
                  </div>
                  <div className="rv-text">{r.text}</div>
                </div>
              ))}
            </div>
          ) : (
            <div className="empty" style={{ padding: '20px 12px' }}>
              <b>Будьте первым</b>
              <span>Об этом преподавателе ещё никто не написал.</span>
            </div>
          )}

          <form className="subpanel stack-sm" onSubmit={submit} noValidate>
            <div className="field">
              <span className="label">Ваша оценка</span>
              <div className="seg" role="radiogroup" aria-label="Оценка преподавателя">
                {[1, 2, 3, 4, 5].map((n) => (
                  <button
                    key={n}
                    type="button"
                    role="radio"
                    aria-checked={rating === n}
                    className={rating === n ? 'active' : ''}
                    onClick={() => setRating(n)}
                  >
                    {n} ★
                  </button>
                ))}
              </div>
            </div>

            <div className="field">
              <label className="label" htmlFor="teacher-review">Отзыв</label>
              <textarea
                id="teacher-review"
                className="textarea"
                rows="3"
                placeholder="Как проходят пары, зачёты, на что обратить внимание..."
                value={text}
                onChange={(e) => {
                  setText(e.target.value);
                  if (error) setError(null);
                }}
              />
            </div>

            {error && <div className="error-box" role="alert">{error}</div>}

            <button type="submit" className="btn btn-primary btn-block" disabled={sending}>
              {sending ? 'Публикуем...' : 'Опубликовать анонимно'}
            </button>
          </form>
        </div>
      )}

      {toast && (
        <div className="toast" role="status" aria-live="polite">
          {toast}
        </div>
      )}
    </div>
  );
}
