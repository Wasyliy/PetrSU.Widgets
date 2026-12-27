'use client';

import Link from 'next/link';
import { useEffect, useMemo, useState } from 'react';
import { BUILDINGS } from '../../../lib/petrsu';
import { useIAIS } from '../../../lib/hooks';
import GKFloorMap from '../../../components/GKFloorMap';

export default function MapPage() {
  const [iais] = useIAIS();
  const [mapData, setMapData] = useState(null);
  const [mapLoading, setMapLoading] = useState(false);
  const [mapError, setMapError] = useState(null);
  const [initialRoom, setInitialRoom] = useState('');
  const [initialFrom, setInitialFrom] = useState('');
  const [initialTo, setInitialTo] = useState('');

  const [query, setQuery] = useState('');
  const [copied, setCopied] = useState(null);

  useEffect(() => {
    try {
      const sp = new URLSearchParams(window.location.search);
      const r = sp.get('room');
      const f = sp.get('from');
      const t = sp.get('to');
      if (r) setInitialRoom(r);
      if (f) setInitialFrom(f);
      if (t) setInitialTo(t);
    } catch {}
  }, []);

  useEffect(() => {
    if (!iais.connected) {
      setMapData(null);
      setMapError(null);
      return;
    }
    let alive = true;
    setMapLoading(true);
    setMapError(null);
    fetch('/api/map/gk', { cache: 'no-store' })
      .then(async (res) => {
        if (!res.ok) {
          const err = await res.json().catch(() => ({}));
          throw new Error(err.error || 'Не удалось загрузить план корпуса');
        }
        return res.json();
      })
      .then((json) => {
        if (alive) {
          setMapData(json);
          setMapLoading(false);
        }
      })
      .catch((e) => {
        if (alive) {
          setMapError(e.message || 'Ошибка загрузки плана');
          setMapLoading(false);
        }
      });
    return () => {
      alive = false;
    };
  }, [iais.connected]);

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
        <h1 className="page-title">Корпуса и карта ГК</h1>
        <p className="page-sub">
          {iais.connected
            ? 'Интерактивный план Главного корпуса (1–5 этажи) с маршрутами и список всех зданий ПетрГУ.'
            : 'Адреса корпусов ПетрГУ и маршруты до зданий. Поэтажная карта аудиторий открывается после входа в ИАИС.'}
        </p>
      </header>

      {/* Защищённый поэтажный план ГК — только для авторизованных через ИАИС */}
      {iais.loading ? (
        <div className="card">
          <div className="small muted">Проверяем сессию ИАИС...</div>
        </div>
      ) : iais.connected ? (
        <section className="stack-xs" aria-label="Интерактивный план Главного корпуса">
          {mapLoading && (
            <div className="card">
              <div className="small muted">Загружаем интерактивный план Главного корпуса...</div>
            </div>
          )}
          {mapError && (
            <div className="notice">
              <span>{mapError}</span>
            </div>
          )}
          {mapData && (
            <GKFloorMap
              mapData={mapData}
              initialRoom={initialRoom}
              initialFrom={initialFrom}
              initialTo={initialTo}
            />
          )}
        </section>
      ) : (
        <section className="card gkm-lock-card" aria-label="Доступ к плану аудиторий ограничен">
          <div style={{ flex: 1, minWidth: 220 }}>
            <div className="row" style={{ gap: 8, marginBottom: 4 }}>
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                <rect x="4" y="11" width="16" height="10" rx="2" />
                <path d="M8 11V7a4 4 0 0 1 8 0v4" />
              </svg>
              <b className="row-title">Интерактивная карта аудиторий скрыта</b>
            </div>
            <p className="xsmall muted" style={{ margin: 0, lineHeight: 1.5 }}>
              В целях безопасности поэтажный план Главного корпуса (1–5 этажи) и
              построение маршрутов доступны только студентам ПетрГУ после входа через ИАИС.
            </p>
          </div>
          <Link href="/app/profile" className="btn btn-primary btn-sm">
            Войти через ИАИС
          </Link>
        </section>
      )}

      {/* Внешняя карта корпусов OpenStreetMap (пр. Ленина, 33) */}
      <div className="card card-flush">
        <iframe
          title="Карта Главного корпуса ПетрГУ (пр. Ленина, 33)"
          src="https://www.openstreetmap.org/export/embed.html?bbox=34.3445%2C61.7832%2C34.3595%2C61.7892&layer=mapnik&marker=61.7860%2C34.3518"
          style={{ width: '100%', height: 220, border: 0, display: 'block', filter: 'invert(90%) hue-rotate(180deg) contrast(92%)' }}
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
    </div>
  );
}
