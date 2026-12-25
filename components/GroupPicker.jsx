'use client';

import { useEffect, useMemo, useState } from 'react';

export default function GroupPicker({ onSelect, selected, height = 300 }) {
  const [groups, setGroups] = useState(null);
  const [q, setQ] = useState('');

  useEffect(() => {
    let alive = true;
    fetch('/api/groups')
      .then((r) => r.json())
      .then((j) => alive && setGroups(j))
      .catch(() => alive && setGroups({}));
    return () => {
      alive = false;
    };
  }, []);

  const list = useMemo(() => {
    if (!groups) return [];
    const query = q.trim().toLowerCase();
    const entries = Object.entries(groups);
    const filtered = query
      ? entries.filter(
          ([code, name]) => code.toLowerCase().includes(query) || String(name).toLowerCase().includes(query)
        )
      : entries;
    return filtered.sort((a, b) => a[0].localeCompare(b[0], 'ru')).slice(0, 300);
  }, [groups, q]);

  if (groups === null) {
    return (
      <div className="stack-xs">
        <div className="skeleton sk-line" style={{ width: '60%' }} />
        <div className="skeleton sk-line" style={{ width: '80%' }} />
        <div className="skeleton sk-line" style={{ width: '45%' }} />
      </div>
    );
  }

  return (
    <div className="stack-xs">
      <input
        className="input"
        placeholder="Номер группы или название (например, 22105)"
        value={q}
        onChange={(e) => setQ(e.target.value)}
        inputMode="search"
        aria-label="Поиск группы"
      />
      <div className="dropdown-list" style={{ maxHeight: height, overflowY: 'auto' }}>
        {list.length === 0 && (
          <div className="empty" style={{ padding: '18px 12px' }}>
            <b>Группа не найдена</b>
            <span>Проверьте номер или попробуйте другой запрос.</span>
          </div>
        )}
        {list.map(([code, name]) => (
          <button
            key={code}
            type="button"
            onClick={() => onSelect(code)}
            className={'dropdown-item row-between' + (selected === code ? ' active' : '')}
          >
            <b className="mono">{code}</b>
            <span className="muted xsmall" style={{ textAlign: 'right' }}>{name}</span>
          </button>
        ))}
      </div>
      <div className="xsmall muted">
        Показано: {list.length} · список из расписания ПетрГУ.
      </div>
    </div>
  );
}
