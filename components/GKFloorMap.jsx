'use client';

import { useEffect, useMemo, useState } from 'react';

// Схема ориентирования Главного корпуса ПетрГУ (пр. Ленина, 33), этажи 1–4.
// Реальная П-образная конфигурация корпуса: центральная часть вдоль пр. Ленина,
// левое крыло (ул. Анохина) и правое крыло (ул. Антикайнена / Научная библиотека).
const FLOORS = {
  1: {
    label: '1 этаж',
    summary: 'Главный вход с пр. Ленина, вестибюль, гардеробы, столовая, ауд. 110–148',
    rooms: [
      { id: 'entry', label: 'Главный вход', x: 350, y: 292, w: 100, h: 32, kind: 'entry', note: 'Вход с пр. Ленина, 33, вахта' },
      { id: 'wardrobe-l', label: 'Гардероб', x: 185, y: 245, w: 96, h: 42, kind: 'poi', note: 'Левый гардероб' },
      { id: 'wardrobe-r', label: 'Гардероб', x: 519, y: 245, w: 96, h: 42, kind: 'poi', note: 'Правый гардероб' },
      { id: 'canteen', label: 'Столовая', x: 64, y: 120, w: 98, h: 86, kind: 'food', note: 'Студенческая столовая и буфет' },
      { id: 'wc-1', label: 'WC', x: 64, y: 64, w: 98, h: 44, kind: 'wc', note: 'Санузел левого крыла' },
      { id: '132', label: '132', x: 200, y: 174, w: 68, h: 46, kind: 'room', note: 'Ауд. 132 ГК' },
      { id: '138', label: '138', x: 276, y: 174, w: 68, h: 46, kind: 'room', note: 'Ауд. 138 ГК' },
      { id: '142', label: '142', x: 456, y: 174, w: 68, h: 46, kind: 'room', note: 'Ауд. 142 ГК' },
      { id: '146', label: '146', x: 532, y: 174, w: 68, h: 46, kind: 'room', note: 'Ауд. 146 ГК' },
      { id: 'library', label: 'Научная библиотека', x: 634, y: 74, w: 106, h: 132, kind: 'lib', note: 'Читальные залы и абонемент' },
      { id: 'stairs-c', label: 'Лестница', x: 360, y: 174, w: 80, h: 46, kind: 'stairs', note: 'Центральная парадная лестница' },
    ],
  },
  2: {
    label: '2 этаж',
    summary: 'Актовый зал, деканаты, лекционные ауд. 214–265',
    rooms: [
      { id: '214', label: '214', x: 64, y: 70, w: 98, h: 52, kind: 'room', note: 'Левое крыло, ауд. 214 ГК' },
      { id: '220', label: '220', x: 64, y: 130, w: 98, h: 52, kind: 'room', note: 'Левое крыло, ауд. 220 ГК' },
      { id: '237', label: '237', x: 185, y: 174, w: 72, h: 48, kind: 'room', note: 'Центральный коридор, ауд. 237 ГК' },
      { id: '245', label: '245', x: 265, y: 174, w: 72, h: 48, kind: 'room', note: 'Центральный коридор, ауд. 245 ГК' },
      { id: 'stairs-c2', label: 'Лестница', x: 360, y: 174, w: 80, h: 48, kind: 'stairs', note: 'Центральная лестница' },
      { id: '250', label: '250', x: 460, y: 174, w: 72, h: 48, kind: 'room', note: 'Ауд. 250 ГК' },
      { id: '258', label: '258', x: 540, y: 174, w: 72, h: 48, kind: 'room', note: 'Ауд. 258 ГК' },
      { id: '259', label: '259', x: 634, y: 150, w: 106, h: 58, kind: 'room', note: 'Правое крыло, ауд. 259 ГК' },
      { id: 'hall', label: 'Актовый зал', x: 245, y: 244, w: 310, h: 48, kind: 'poi', note: 'Центральный актовый зал ПетрГУ' },
      { id: 'wc-2', label: 'WC', x: 634, y: 74, w: 106, h: 58, kind: 'wc', note: 'Санузел правого крыла' },
    ],
  },
  3: {
    label: '3 этаж',
    summary: 'ИМИТ, лекционные залы и компьютерные классы, ауд. 315–365',
    rooms: [
      { id: '315', label: '315', x: 64, y: 70, w: 98, h: 52, kind: 'room', note: 'Левое крыло, ауд. 315 ГК' },
      { id: '322', label: '322', x: 64, y: 130, w: 98, h: 52, kind: 'room', note: 'Левое крыло, ауд. 322 ГК' },
      { id: '341', label: '341', x: 185, y: 174, w: 76, h: 48, kind: 'room', note: 'Лекционная ауд. 341 ГК' },
      { id: '348', label: '348', x: 269, y: 174, w: 76, h: 48, kind: 'room', note: 'Ауд. 348 ГК' },
      { id: 'stairs-c3', label: 'Лестница', x: 360, y: 174, w: 80, h: 48, kind: 'stairs', note: 'Центральная лестница' },
      { id: '350', label: '350', x: 456, y: 174, w: 76, h: 48, kind: 'room', note: 'Ауд. 350 ГК' },
      { id: '356', label: '356', x: 540, y: 174, w: 76, h: 48, kind: 'room', note: 'Ауд. 356 ГК' },
      { id: '361', label: '361', x: 634, y: 146, w: 106, h: 60, kind: 'room', note: 'Правое крыло, ауд. 361 ГК' },
      { id: 'imit', label: 'Деканат ИМИТ', x: 270, y: 244, w: 260, h: 46, kind: 'poi', note: 'Институт математики и ИТ' },
      { id: 'wc-3', label: 'WC', x: 634, y: 74, w: 106, h: 56, kind: 'wc', note: 'Санузел правого крыла' },
    ],
  },
  4: {
    label: '4 этаж',
    summary: 'Кафедры, лаборатории и компьютерные классы, ауд. 401–465',
    rooms: [
      { id: '401', label: '401', x: 64, y: 70, w: 98, h: 52, kind: 'room', note: 'Левое крыло, ауд. 401 ГК' },
      { id: '411', label: '411', x: 64, y: 130, w: 98, h: 52, kind: 'room', note: 'Левое крыло, ауд. 411 ГК' },
      { id: '429', label: '429', x: 185, y: 174, w: 76, h: 48, kind: 'room', note: 'Центральный коридор, ауд. 429 ГК' },
      { id: '440', label: '440', x: 269, y: 174, w: 76, h: 48, kind: 'room', note: 'Компьютерный класс, ауд. 440 ГК' },
      { id: 'stairs-c4', label: 'Лестница', x: 360, y: 174, w: 80, h: 48, kind: 'stairs', note: 'Центральная лестница' },
      { id: '450', label: '450', x: 456, y: 174, w: 76, h: 48, kind: 'room', note: 'Ауд. 450 ГК' },
      { id: '460', label: '460', x: 540, y: 174, w: 76, h: 48, kind: 'room', note: 'Ауд. 460 ГК' },
      { id: '461', label: '461', x: 634, y: 146, w: 106, h: 60, kind: 'room', note: 'Правое крыло, ауд. 461 ГК' },
      { id: 'labs', label: 'Кафедры и лаборатории', x: 260, y: 244, w: 280, h: 46, kind: 'poi', note: 'Кафедральные кабинеты 4-го этажа' },
      { id: 'wc-4', label: 'WC', x: 634, y: 74, w: 106, h: 56, kind: 'wc', note: 'Санузел правого крыла' },
    ],
  },
};

function findRoomLocation(raw) {
  const q = String(raw || '').trim().toLowerCase();
  if (!q) return null;
  const digits = q.replace(/\D+/g, '');

  for (const [fKey, fObj] of Object.entries(FLOORS)) {
    for (const r of fObj.rooms) {
      if (
        r.label.toLowerCase().includes(q) ||
        r.note.toLowerCase().includes(q) ||
        (digits && r.id === digits)
      ) {
        return { floor: Number(fKey), room: r, exact: true };
      }
    }
  }

  // Если аудитория не нанесена явно, вычисляем этаж и крыло по номеру (100–499)
  const num = parseInt(digits, 10);
  if (Number.isFinite(num) && num >= 100 && num <= 499) {
    const floor = Math.floor(num / 100);
    const tail = num % 100;
    const x = tail <= 25 ? 113 : tail >= 55 ? 687 : 260 + (tail - 25) * 8;
    const y = tail <= 25 || tail >= 55 ? 140 : 198;
    return {
      floor,
      exact: false,
      room: {
        id: String(num),
        label: `${num} ГК`,
        x: Math.min(680, Math.max(80, x)) - 34,
        y: y - 22,
        w: 68,
        h: 44,
        kind: 'room',
        note: `${floor}-й этаж, ${tail <= 25 ? 'левое крыло (ул. Анохина)' : tail >= 55 ? 'правое крыло (ул. Антикайнена)' : 'центральная часть (пр. Ленина)'}`,
      },
    };
  }
  return null;
}

export default function GKFloorMap({ initialRoom = '' }) {
  const [floor, setFloor] = useState(3);
  const [query, setQuery] = useState(initialRoom);
  const [zoom, setZoom] = useState(1);
  const [selected, setSelected] = useState(null);

  useEffect(() => {
    if (!initialRoom) return;
    setQuery(initialRoom);
    const hit = findRoomLocation(initialRoom);
    if (hit) {
      setFloor(hit.floor);
      setSelected(hit.room);
    }
  }, [initialRoom]);

  const searchHit = useMemo(() => findRoomLocation(query), [query]);

  useEffect(() => {
    if (searchHit) {
      setFloor(searchHit.floor);
      setSelected(searchHit.room);
    }
  }, [searchHit]);

  const currentFloor = FLOORS[floor];
  const rooms = currentFloor.rooms;

  // Строим маршрут от центральной лестницы/входа до выбранной аудитории
  const routePath = useMemo(() => {
    if (!selected) return null;
    const targetX = selected.x + selected.w / 2;
    const targetY = selected.y + selected.h / 2;
    const startX = 400;
    const startY = floor === 1 ? 290 : 210;
    const corridorY = 230;
    return `M ${startX} ${startY} L ${startX} ${corridorY} L ${targetX} ${corridorY} L ${targetX} ${targetY}`;
  }, [selected, floor]);

  return (
    <div className="gk-map-shell">
      <div className="gk-map-toolbar">
        <input
          className="input"
          placeholder="Аудитория или место в ГК (например: 341, 250, столовая, библиотека)"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          aria-label="Поиск аудитории в Главном корпусе"
        />
        <div className="row" style={{ gap: 6, flexWrap: 'wrap' }}>
          {['341', '250', 'Столовая', 'Библиотека', 'Гардероб'].map((preset) => (
            <button
              key={preset}
              type="button"
              className={'filter-chip' + (query.toLowerCase() === preset.toLowerCase() ? ' active' : '')}
              onClick={() => setQuery(preset)}
            >
              {preset}
            </button>
          ))}
        </div>
      </div>

      <div className="gk-viewport">
        <div className="gk-stage" style={{ transform: `scale(${zoom})` }}>
          <svg viewBox="0 0 800 350" className="gk-svg" role="img" aria-label={`План ${floor}-го этажа Главного корпуса ПетрГУ`}>
            {/* Подложка П-образного здания ГК (пр. Ленина, 33) */}
            <path
              d="M 52 54 H 176 V 222 H 624 V 54 H 748 V 304 H 52 Z"
              className="gk-footprint"
            />
            {/* Внутренний коридор */}
            <path
              d="M 114 114 V 230 H 686 V 114"
              fill="none"
              className="gk-corridor"
            />

            {/* Подписи крыльев */}
            <text x="114" y="42" textAnchor="middle" className="gk-wing-label">
              ул. Анохина (левое крыло)
            </text>
            <text x="400" y="336" textAnchor="middle" className="gk-wing-label">
              проспект Ленина, 33 (главный фасад)
            </text>
            <text x="686" y="42" textAnchor="middle" className="gk-wing-label">
              ул. Антикайнена (правое крыло)
            </text>

            {/* Помещения этажа */}
            {rooms.map((r) => {
              const isSel = selected && selected.id === r.id;
              return (
                <g
                  key={r.id}
                  className={`gk-room kind-${r.kind}${isSel ? ' selected' : ''}`}
                  onClick={() => setSelected(r)}
                  style={{ cursor: 'pointer' }}
                >
                  <rect x={r.x} y={r.y} width={r.w} height={r.h} rx="7" />
                  <text x={r.x + r.w / 2} y={r.y + r.h / 2 + 4} textAnchor="middle">
                    {r.label}
                  </text>
                </g>
              );
            })}

            {/* Если найдена произвольная аудитория по номеру (не из базового набора) */}
            {selected && !rooms.some((r) => r.id === selected.id) && (
              <g className="gk-room kind-room selected">
                <rect x={selected.x} y={selected.y} width={selected.w} height={selected.h} rx="7" />
                <text x={selected.x + selected.w / 2} y={selected.y + selected.h / 2 + 4} textAnchor="middle">
                  {selected.label}
                </text>
              </g>
            )}

            {/* Маршрут от лестницы/входа */}
            {routePath && <path d={routePath} className="gk-route" />}
          </svg>
        </div>

        {/* Переключатель этажей справа (как в ITMO.Widgets /map) */}
        <div className="gk-floors" role="tablist" aria-label="Этажи Главного корпуса">
          {[4, 3, 2, 1].map((f) => (
            <button
              key={f}
              type="button"
              role="tab"
              aria-selected={floor === f}
              className={'gk-floor-btn' + (floor === f ? ' active' : '')}
              onClick={() => {
                setFloor(f);
                setSelected(null);
              }}
            >
              {f}
            </button>
          ))}
        </div>

        {/* Кнопки масштаба */}
        <div className="gk-zoom">
          <button type="button" onClick={() => setZoom((z) => Math.min(1.5, +(z + 0.15).toFixed(2)))} aria-label="Приблизить">+</button>
          <button type="button" onClick={() => setZoom((z) => Math.max(0.85, +(z - 0.15).toFixed(2)))} aria-label="Отдалить">−</button>
          <button type="button" onClick={() => setZoom(1)} aria-label="Сбросить масштаб">1:1</button>
        </div>
      </div>

      <div className="gk-map-footer">
        {selected ? (
          <div className="row-between" style={{ flexWrap: 'wrap', gap: 8 }}>
            <div>
              <b style={{ fontSize: 15 }}>{selected.label}</b>
              <div className="xsmall muted">{selected.note}</div>
            </div>
            <span className="pill accent">
              {floor}-й этаж · маршрут показан
            </span>
          </div>
        ) : (
          <div className="xsmall muted">
            <b>{currentFloor.label}:</b> {currentFloor.summary}. Нажмите на аудиторию, чтобы построить маршрут от лестницы.
          </div>
        )}
      </div>
    </div>
  );
}
