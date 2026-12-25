'use client';

import { useMemo, useState } from 'react';
import { BUILDINGS } from '../../../lib/petrsu';

export default function MapPage() {
  const [query, setQuery] = useState('');
  const [copied, setCopied] = useState(null);

  const list = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return BUILDINGS;
    return BUILDINGS.filter(
      (b) =>
        b.code.toLowerCase().includes(q) ||
        b.name.toLowerCase().includes(q) ||
        b.address.toLowerCase().includes(q) ||
        b.note.toLowerCase().includes(q)
    );
  }, [query]);

  const copyAddress = async (code, address) => {
    try {
      await navigator.clipboard.writeText(`Петрозаводск, ${address}`);
      setCopied(code);
      setTimeout(() => setCopied(null), 1800);
    } catch {}
  };

  return (
    <div className="page stack-md">
      <header>
        <h1 className="page-title">Корпуса ПетрГУ</h1>
        <p className="page-sub">
          Реальная карта Петрозаводска (Главный корпус, пр. Ленина, 33) и маршруты до учебных зданий.
        </p>
      </header>

      {/* Реальная встроенная карта OpenStreetMap (пр. Ленина, 33) */}
      <div className="card card-flush">
        <iframe
          title="Карта Главного корпуса ПетрГУ (пр. Ленина, 33)"
          src="https://www.openstreetmap.org/export/embed.html?bbox=34.3445%2C61.7832%2C34.3595%2C61.7892&layer=mapnik&marker=61.7860%2C34.3518"
          style={{ width: '100%', height: 240, border: 0, display: 'block', filter: 'invert(90%) hue-rotate(180deg) contrast(92%)' }}
          loading="lazy"
        />
        <div className="row-between" style={{ padding: '10px 14px', borderTop: '1px solid var(--border)' }}>
          <span className="xsmall muted">Главный корпус · пр. Ленина, 33</span>
          <a
            href="https://yandex.ru/maps/?text=%D0%9F%D0%B5%D1%82%D1%80%D0%BE%D0%B7%D0%B0%D0%B2%D0%BE%D0%B4%D1%81%D0%BA%20%D0%BF%D1%80.%20%D0%9B%D0%B5%D0%BD%D0%B8%D0%BD%D0%B0%2033"
            target="_blank"
            rel="noreferrer"
            className="xsmall link-subtle"
          >
            Открыть в Яндекс.Картах ↗
          </a>
        </div>
      </div>

      <input
        className="input"
        placeholder="Поиск корпуса по названию, коду (ГК, УЛК) или улице..."
        value={query}
        onChange={(e) => setQuery(e.target.value)}
        aria-label="Поиск корпуса"
      />

      {list.length === 0 ? (
        <div className="empty">
          <b>Корпус не найден</b>
          <span>По запросу «{query}» нет совпадений.</span>
        </div>
      ) : (
        <div className="stack-sm">
          {list.map((b) => (
            <article className="card building-card" key={b.code}>
              <div className="b-ico mono">{b.code}</div>
              <div style={{ flex: 1, minWidth: 0 }}>
                <div className="row-between" style={{ alignItems: 'flex-start' }}>
                  <div>
                    <h2 className="row-title">{b.name}</h2>
                    <div className="small muted">{b.address}</div>
                  </div>
                  <button
                    type="button"
                    className="btn btn-sm"
                    onClick={() => copyAddress(b.code, b.address)}
                  >
                    {copied === b.code ? 'Скопировано' : 'Адрес'}
                  </button>
                </div>
                <p className="xsmall muted" style={{ margin: '6px 0 0', lineHeight: 1.5 }}>
                  {b.note}
                </p>
                <div className="row" style={{ marginTop: 12, gap: 8, flexWrap: 'wrap' }}>
                  <a
                    className="btn btn-primary btn-sm"
                    href={`https://yandex.ru/maps/?text=${encodeURIComponent('Петрозаводск ' + b.address)}&mode=routes`}
                    target="_blank"
                    rel="noreferrer"
                  >
                    Яндекс.Карты
                  </a>
                  <a
                    className="btn btn-sm"
                    href={`https://2gis.ru/petrozavodsk/search/${encodeURIComponent('ПетрГУ ' + b.address)}`}
                    target="_blank"
                    rel="noreferrer"
                  >
                    2ГИС
                  </a>
                </div>
              </div>
            </article>
          ))}
        </div>
      )}

      <div className="notice">
        <span>
          Поэтажный план аудиторий ГК не публикуется ПетрГУ в открытом доступе — неточные схемы
          убраны. Чтобы добавить точную навигацию по этажам, достаточно прислать фото планов
          эвакуации 1–4 этажей ГК.
        </span>
      </div>
    </div>
  );
}
