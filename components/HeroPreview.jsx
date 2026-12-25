'use client';

import { useState } from 'react';
import WavyProgress from './WavyProgress';

const TABS = [
  { id: 'today', label: 'Сегодня' },
  { id: 'schedule', label: 'Расписание' },
  { id: 'grades', label: 'Зачётка' },
  { id: 'friends', label: 'Чьё расписание' },
];

export default function HeroPreview({ lessons, weekLabel }) {
  const [tab, setTab] = useState('today');
  const first = lessons[0] || {
    t: '09:45–11:20',
    name: 'Алгоритмы и структуры данных',
    meta: 'Лабораторная · ГК',
    room: '341 ГК',
  };

  return (
    <div className="ts-preview-wrap">
      <div className="ts-preview-tabs" role="tablist" aria-label="Экраны приложения">
        {TABS.map((t) => (
          <button
            key={t.id}
            type="button"
            role="tab"
            aria-selected={tab === t.id}
            className={'ts-preview-tab' + (tab === t.id ? ' active' : '')}
            onClick={() => setTab(t.id)}
          >
            {t.label}
          </button>
        ))}
      </div>

      <div className="ts-preview-frame">
        <div key={tab} className="tab-panel">
          {tab === 'today' && (
            <div className="preview-grid-2">
              <div className="hero-lesson-card" style={{ margin: 0 }}>
                <div className="row-between xsmall" style={{ opacity: 0.82 }}>
                  <span>Сейчас · {weekLabel}</span>
                  <span className="mono">ещё 25 мин</span>
                </div>
                <div className="hero-lesson-title" style={{ fontSize: 19 }}>{first.name}</div>
                <div className="xsmall" style={{ opacity: 0.78 }}>{first.meta}</div>
                <div className="hero-room-row" style={{ marginTop: 12 }}>
                  <div className="hero-room-num mono" style={{ fontSize: 34 }}>{first.room}</div>
                  <span className="route-pill" style={{ pointerEvents: 'none' }}>Маршрут</span>
                </div>
                <div className="xsmall" style={{ opacity: 0.82 }}>пр. Ленина, 33 · Главный корпус</div>
                <div className="hero-progress-wrap" style={{ marginTop: 10 }}>
                  <WavyProgress percent={68} />
                  <div className="row-between mono xsmall" style={{ opacity: 0.72 }}>
                    <span>{first.t.split('–')[0]}</span>
                    <span>{first.t.split('–')[1] || '11:20'}</span>
                  </div>
                </div>
              </div>

              <div className="timeline" style={{ padding: '4px 0' }}>
                {lessons.slice(0, 3).map((r, idx) => (
                  <div className={'tl-row' + (idx === 1 ? ' is-now' : idx === 0 ? ' is-past' : '')} key={idx}>
                    <div className="tl-time mono">
                      <span className="t">{r.t.split('–')[0]}</span>
                      <span className="n">{r.t.split('–')[1] || ''}</span>
                    </div>
                    <div className="tl-rail" aria-hidden="true">
                      <span className={'tl-dot ' + (idx === 1 ? 'now' : idx === 0 ? 'lect' : 'prac')} />
                      {idx < 2 && <span className="tl-line" />}
                    </div>
                    <div className={'tl-card' + (idx === 1 ? ' elevated' : '')}>
                      <div className="tl-title" style={{ fontSize: 13.5 }}>{r.name}</div>
                      <div className="xsmall muted truncate">{r.meta}</div>
                      <div className="xsmall muted mono" style={{ marginTop: 2 }}>{r.room}</div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {tab === 'schedule' && (
            <div className="stack-sm">
              <div className="m3-days-preview">
                {[
                  ['пн', '14', ['lect', 'prac', 'lect']],
                  ['вт', '15', ['lect', 'prac', 'lab', 'lect']],
                  ['ср', '16', ['prac', 'lab']],
                  ['чт', '17', ['lect', 'prac'], true],
                  ['пт', '18', ['lect', 'prac', 'lect', 'prac']],
                  ['сб', '19', ['prac', 'lab']],
                  ['вс', '20', []],
                ].map(([wd, num, dots, active]) => (
                  <div key={wd} className={'m3-day' + (active ? ' active' : '')}>
                    <span className="xsmall">{wd}</span>
                    <b className="mono">{num}</b>
                    <span className="m3-dots">
                      {dots.map((d, i) => (
                        <i key={i} className={`dot-${d}`} />
                      ))}
                    </span>
                  </div>
                ))}
              </div>
              <div className="timeline">
                {lessons.slice(0, 3).map((r, idx) => (
                  <div className="tl-row" key={idx}>
                    <div className="tl-time mono">
                      <span className="t">{r.t.split('–')[0]}</span>
                      <span className="n">{r.t.split('–')[1] || ''}</span>
                    </div>
                    <div className="tl-rail" aria-hidden="true">
                      <span className={'tl-dot ' + (idx % 2 === 0 ? 'lect' : 'prac')} />
                      {idx < 2 && <span className="tl-line" />}
                    </div>
                    <div className="tl-card">
                      <div className="tl-title" style={{ fontSize: 14 }}>{r.name}</div>
                      <div className="xsmall muted">{r.meta} · {r.room}</div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {tab === 'grades' && (
            <div className="preview-grid-2">
              <div className="session-card" style={{ margin: 0 }}>
                <div className="xsmall" style={{ opacity: 0.8 }}>Сессия · ИАИС</div>
                <div className="session-big">
                  Сдано <b>9</b> <span style={{ fontSize: 16, fontWeight: 400, opacity: 0.8 }}>из 12</span>
                </div>
                <div className="session-bar"><i style={{ width: '75%' }} /></div>
                <div className="session-divider" />
                <div className="xsmall" style={{ opacity: 0.78 }}>Средний балл</div>
                <div className="row-between">
                  <b className="mono" style={{ fontSize: 18 }}>4.75</b>
                  <span className="xsmall" style={{ opacity: 0.78 }}>student.petrsu.ru</span>
                </div>
              </div>
              <div className="stack-xs">
                {[
                  ['Математический анализ', 'Экзамен', '5'],
                  ['Дискретная математика', 'Экзамен', '5'],
                  ['Алгоритмы и структуры данных', 'Диф. зачёт', '4'],
                  ['Базы данных', 'Зачёт', 'зачёт'],
                ].map(([subj, kind, val]) => (
                  <div className="m3-grade-card" key={subj}>
                    <div style={{ minWidth: 0 }}>
                      <div className="small truncate" style={{ fontWeight: 500 }}>{subj}</div>
                      <div className="xsmall muted">{kind}</div>
                    </div>
                    <div className="m3-grade-right">
                      <span className="mono" style={{ fontWeight: 600, fontSize: 16 }}>{val}</span>
                      <span className="xsmall muted">ИАИС</span>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {tab === 'friends' && (
            <div className="mock-panel stack-sm" style={{ maxWidth: 460, margin: '0 auto' }}>
              <div className="row-between">
                <span className="small" style={{ fontWeight: 600 }}>Чьё расписание</span>
                <span className="xsmall muted">1 клик</span>
              </div>
              {[
                ['Я', 'Моё', 'группа 22107 · на паре до 11:20', true],
                ['ВМ', 'Волкова Мария', 'группа 22105 · окно 1 ч 35 мин', false],
                ['КИ', 'Кузнецов Иван', 'группа 22201 · пара в 341 ГК', false],
                ['ОД', 'Орлов Дмитрий', 'группа 22107 · первая пара в 11:30', false],
              ].map(([av, name, sub, active]) => (
                <div className={'sheet-person' + (active ? ' active' : '')} key={name}>
                  <span className={'avatar-badge' + (active ? ' me' : '')}>{av}</span>
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div className="small" style={{ fontWeight: 600 }}>{name}</div>
                    <div className="xsmall muted">{sub}</div>
                  </div>
                  {active && <span className="check-circle">✓</span>}
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
