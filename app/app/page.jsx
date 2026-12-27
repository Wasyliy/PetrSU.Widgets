'use client';

import Link from 'next/link';
import { useEffect, useMemo, useState } from 'react';
import { useSettings, useSchedule, useWeek, useIAIS } from '../../lib/hooks';
import WavyProgress from '../../components/WavyProgress';
import ScheduleSwitcher from '../../components/ScheduleSwitcher';
import {
  lessonKind,
  lessonsForDay,
  weekForDate,
  weekLabel,
  upcomingLessons,
  humanDelta,
  minutesBetween,
  buildingFromClassroom,
  BUILDINGS,
  WEEKDAYS,
  WEEKDAYS_SHORT,
} from '../../lib/petrsu';

function useNow() {
  const [now, setNow] = useState(null);
  useEffect(() => {
    setNow(new Date());
    const t = setInterval(() => setNow(new Date()), 1000);
    return () => clearInterval(t);
  }, []);
  return now;
}

const MONTHS = ['января', 'февраля', 'марта', 'апреля', 'мая', 'июня', 'июля', 'августа', 'сентября', 'октября', 'ноября', 'декабря'];

function dotClass(type = '') {
  const t = type.toLowerCase();
  if (t.includes('лекц')) return 'lect';
  if (t.includes('практ')) return 'prac';
  if (t.includes('лабор')) return 'lab';
  if (t.includes('экзамен') || t.includes('зачет') || t.includes('зачёт')) return 'exam';
  return 'lect';
}

function pluralPairs(n) {
  if (n % 10 === 1 && n % 100 !== 11) return `${n} пара`;
  if (n % 10 >= 2 && n % 10 <= 4 && (n % 100 < 10 || n % 100 >= 20)) return `${n} пары`;
  return `${n} пар`;
}

function formatGap(min) {
  const h = Math.floor(min / 60);
  const m = min % 60;
  if (h && m) return `Окно ${h} ч ${m} мин`;
  if (h) return `Окно ${h} ч`;
  return `Перемена ${m} мин`;
}

export default function Dashboard() {
  const [settings] = useSettings();
  const [iais] = useIAIS();
  const group = settings?.viewingGroup || settings?.group;
  const viewingName = settings?.viewingFriendName || null;
  const subgroup = viewingName ? 'all' : settings?.subgroup || 'all';
  const { schedule, loading } = useSchedule(group);
  const apiWeek = useWeek();
  const now = useNow();
  const [switcherOpen, setSwitcherOpen] = useState(false);

  const model = useMemo(() => {
    if (!schedule || !now) return null;
    const dayIdx = (now.getDay() + 6) % 7;
    let week = apiWeek || 'numerator';
    const byDate = weekForDate(schedule, now);
    if (byDate) week = byDate;
    const today = lessonsForDay(schedule, week, dayIdx, subgroup);

    const tomorrowDate = new Date(now.getTime() + 86400000);
    const tomorrowIdx = (tomorrowDate.getDay() + 6) % 7;
    const tomorrowWeek = weekForDate(schedule, tomorrowDate) || week;
    const tomorrow = lessonsForDay(schedule, tomorrowWeek, tomorrowIdx, subgroup);

    let current = null;
    for (const l of today) {
      const start = l.start_time.split(':').map(Number);
      const end = l.end_time.split(':').map(Number);
      const n = now.getHours() * 60 + now.getMinutes() + now.getSeconds() / 60;
      const sMin = start[0] * 60 + start[1];
      const eMin = end[0] * 60 + end[1];
      if (n >= sMin && n <= eMin) {
        const total = Math.max(1, eMin - sMin);
        const pct = Math.max(4, Math.min(100, ((n - sMin) / total) * 100));
        current = { lesson: l, left: Math.max(0, Math.round(eMin - n)), pct };
      }
    }

    const next = upcomingLessons(schedule, now, 10, subgroup)[0] || null;
    return { week, today, tomorrow, current, next, dayIdx };
  }, [schedule, apiWeek, now, subgroup]);

  const dateLabel = now
    ? `${WEEKDAYS[(now.getDay() + 6) % 7].toLowerCase()}, ${now.getDate()} ${MONTHS[now.getMonth()]}`
    : '';

  if (!group) return null;
  if (loading || !model || !now) {
    return (
      <div className="page stack-sm">
        <div className="skeleton sk-line" style={{ width: '55%' }} />
        <div className="skeleton sk-card" style={{ height: 190 }} />
        <div className="skeleton sk-card" />
      </div>
    );
  }

  const { week, today, tomorrow, current, next } = model;
  const n = now.getHours() * 60 + now.getMinutes();
  const nextAfterCurrent = useMemo(() => {
    if (!current || !today?.length) return null;
    const curEnd = current.lesson.end_time.split(':').map(Number);
    const curEndMin = curEnd[0] * 60 + curEnd[1];
    return today.find((l) => {
      const s = l.start_time.split(':').map(Number);
      return s[0] * 60 + s[1] >= curEndMin && l.classroom;
    }) || null;
  }, [current, today]);
  const todayAllPast =
    today.length > 0 &&
    !current &&
    today.every((l) => {
      const e = l.end_time.split(':').map(Number);
      return n > e[0] * 60 + e[1];
    });

  const heroLesson = current ? current.lesson : !todayAllPast ? next : null;
  const heroBuildingCode = heroLesson ? buildingFromClassroom(heroLesson.classroom) : null;
  const heroBuilding = heroBuildingCode ? BUILDINGS.find((b) => b.code === heroBuildingCode) : null;

  const heroDelta = current
    ? `ещё ${current.left} мин`
    : next
      ? humanDelta(
          next._diff > 0
            ? minutesBetween('00:00', next.start_time) +
                (next._diff - 1) * 1440 +
                (1440 - (now.getHours() * 60 + now.getMinutes()))
            : minutesBetween(
                `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`,
                next.start_time
              )
        )
      : '';

  return (
    <div className="page stack-md">
      <header className="row-between" style={{ alignItems: 'center' }}>
        <div className="row" style={{ gap: 10, alignItems: 'baseline', flexWrap: 'wrap' }}>
          <h1 className="page-title">Сегодня</h1>
          <span className="muted small">{dateLabel}</span>
        </div>
        <button
          type="button"
          className="who-pill"
          onClick={() => setSwitcherOpen(true)}
          aria-label="Переключить чьё расписание показывать"
        >
          <span className="who-dot" />
          <span className="truncate" style={{ maxWidth: 110 }}>
            {viewingName || `гр. ${group}`}
          </span>
        </button>
      </header>

      {/* Вариант 1: Идёт пара или есть ближайшая пара сегодня */}
      {heroLesson && (
        <section className="hero-lesson-card">
          <div className="row-between xsmall" style={{ opacity: 0.82 }}>
            <span>
              {current
                ? 'Сейчас'
                : next._diff > 0
                  ? `${WEEKDAYS_SHORT[next._dayIdx]}, ${next.date}`
                  : 'Ближайшая пара'}
            </span>
            <span className="mono">{heroDelta}</span>
          </div>

          <h2 className="hero-lesson-title">{heroLesson.title}</h2>
          <div className="small" style={{ opacity: 0.78 }}>
            {[heroLesson.type, heroLesson.lecturer].filter(Boolean).join(', ') || 'Занятие'}
          </div>

          <div className="hero-room-row">
            <div className="hero-room-num mono">{heroLesson.classroom || '—'}</div>
            {iais.connected && current && nextAfterCurrent?.classroom ? (
              <Link
                href={`/app/map?from=${encodeURIComponent(current.lesson.classroom || '')}&to=${encodeURIComponent(nextAfterCurrent.classroom)}`}
                className="route-pill"
                title={`Маршрут до следующей пары: ${nextAfterCurrent.title}`}
              >
                <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                  <circle cx="6" cy="19" r="3" />
                  <path d="M9 19h8.5a3.5 3.5 0 0 0 0-7h-11a3.5 3.5 0 0 1 0-7H15" />
                  <circle cx="18" cy="5" r="3" />
                </svg>
                К след. паре ({nextAfterCurrent.classroom.replace(/\s*(ГК|УК-?1)$/i, '')})
              </Link>
            ) : (
              <Link
                href={heroLesson.classroom ? `/app/map?to=${encodeURIComponent(heroLesson.classroom)}` : '/app/map'}
                className="route-pill"
              >
                <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                  <path d="M12 2 22 12 12 22 2 12 12 2Z" />
                  <path d="M10 14v-3a1 1 0 0 1 1-1h4m0 0-2-2m2 2-2 2" />
                </svg>
                {iais.connected ? 'Маршрут' : 'Корпус'}
              </Link>
            )}
          </div>

          <div className="xsmall" style={{ opacity: 0.85, marginTop: 2 }}>
            {heroBuilding ? `${heroBuilding.address} · ${heroBuilding.name}` : 'Петрозаводск · ПетрГУ'}
          </div>

          <div className="hero-progress-wrap">
            <WavyProgress percent={current ? current.pct : 12} />
            <div className="row-between mono xsmall" style={{ opacity: 0.75, marginTop: 2 }}>
              <span>{heroLesson.start_time}</span>
              <span>{heroLesson.end_time}</span>
            </div>
          </div>
        </section>
      )}

      {/* Компактный таймлайн после окончания пар (как на скриншоте 3) */}
      {todayAllPast ? (
        <section className="stack-lg">
          <div className="compact-timeline">
            {today.map((l, idx) => (
              <div className="ctl-row" key={idx}>
                <span className="mono xsmall muted">{l.start_time}</span>
                <span className="ctl-rail" aria-hidden="true">
                  <span className={`tl-dot ${dotClass(l.type)}`} style={{ marginTop: 4 }} />
                  <span className="tl-line" />
                </span>
                <span className="small truncate" style={{ opacity: 0.82 }}>{l.title}</span>
              </div>
            ))}
            <div className="ctl-row">
              <span className="mono xsmall muted">{today[today.length - 1]?.end_time}</span>
              <span className="ctl-rail" aria-hidden="true">
                <span className="tl-dot future" style={{ marginTop: 4 }} />
              </span>
              <span className="small muted">Пары закончились</span>
            </div>
          </div>

          <div className="stack-sm">
            <h2 style={{ fontSize: 22, fontWeight: 500 }}>
              {tomorrow.length === 0 ? 'Завтра пар нет' : `Завтра · ${pluralPairs(tomorrow.length)}`}
            </h2>
            {tomorrow.length > 0 && (
              <div className="card card-list">
                {tomorrow.slice(0, 3).map((l, i) => (
                  <div className="lesson" key={i}>
                    <div className="lesson-time">
                      <span className="t">{l.start_time}</span>
                      <span className="n">{l.end_time}</span>
                    </div>
                    <div className="lesson-body">
                      <div className="lesson-title">{l.title}</div>
                      <div className="xsmall muted">ауд. {l.classroom || '—'} · {l.lecturer}</div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </section>
      ) : (
        <section className="stack-sm">
          <div className="row-between">
            <h2 className="section-title" style={{ margin: 0, fontSize: 15, color: 'var(--fg)' }}>
              Пары
            </h2>
            <span className="xsmall muted">
              {today.length > 0 ? pluralPairs(today.length) : weekLabel(week)}
            </span>
          </div>

          {today.length === 0 ? (
            <div className="empty">
              <b>Сегодня пар нет</b>
              <span>
                {tomorrow.length > 0
                  ? `Завтра ${pluralPairs(tomorrow.length)}, первая в ${tomorrow[0].start_time}.`
                  : 'Завтра пар тоже нет.'}
              </span>
            </div>
          ) : (
            <div className="timeline">
              {today.map((l, idx) => {
                const k = lessonKind(l.type);
                const dCls = dotClass(l.type);
                const sMin = l.start_time.split(':').map(Number);
                const eMin = l.end_time.split(':').map(Number);
                const sTotal = sMin[0] * 60 + sMin[1];
                const eTotal = eMin[0] * 60 + eMin[1];
                const isNow = n >= sTotal && n <= eTotal;
                const isPast = n > eTotal;
                const pct = isNow ? Math.max(4, Math.min(100, ((n - sTotal) / Math.max(1, eTotal - sTotal)) * 100)) : 0;
                const leftMin = isNow ? Math.max(0, eTotal - n) : 0;

                const nextL = today[idx + 1];
                let gapMin = 0;
                if (nextL) {
                  const ns = nextL.start_time.split(':').map(Number);
                  gapMin = ns[0] * 60 + ns[1] - eTotal;
                }

                return (
                  <div key={l.number + l.start_time + l.title + idx}>
                    <div className={'tl-row' + (isNow ? ' is-now' : '') + (isPast ? ' is-past' : '')}>
                      <div className="tl-time mono">
                        <span className="t">{l.start_time}</span>
                        <span className="n">{l.end_time}</span>
                      </div>

                      <div className="tl-rail" aria-hidden="true">
                        <span className={'tl-dot ' + (isNow ? 'now' : dCls)} />
                        {idx < today.length - 1 && <span className="tl-line" />}
                      </div>

                      <div className={'tl-card' + (isNow ? ' elevated' : '')}>
                        <div className="tl-title">{l.title}</div>
                        <div className="tl-sub">
                          <span className={`tl-kind ${dCls}`}>{k.tag}</span>
                          {l.lecturer && <span className="muted"> · {l.lecturer}</span>}
                        </div>
                        <div className="tl-room xsmall muted">
                          <svg viewBox="0 0 16 16" width="12" height="12" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
                            <path d="M8 14s4.5-4.1 4.5-7.5a4.5 4.5 0 1 0-9 0C3.5 9.9 8 14 8 14Z" />
                            <circle cx="8" cy="6.5" r="1.4" />
                          </svg>
                          <span className="mono">{l.classroom || 'ауд. уточняется'}</span>
                        </div>
                        {isNow && (
                          <div className="tl-progress-row">
                            <div className="progress-track" style={{ flex: 1 }}>
                              <i style={{ width: `${pct}%` }} />
                            </div>
                            <span className="xsmall mono" style={{ color: 'var(--accent)' }}>
                              ещё {leftMin} мин
                            </span>
                          </div>
                        )}
                      </div>
                    </div>

                    {gapMin >= 40 && (
                      <div className="tl-gap">
                        <div className="tl-time" />
                        <div className="tl-rail" aria-hidden="true">
                          <span className="tl-line dotted" />
                        </div>
                        <div className="xsmall muted" style={{ padding: '4px 0 10px' }}>
                          {formatGap(gapMin)}
                        </div>
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          )}
        </section>
      )}

      {/* Плавающая кнопка быстрого перехода к друзьям / группам (как «Пропуск» на скрине 3) */}
      <button type="button" className="fab-pill fab-blue" onClick={() => setSwitcherOpen(true)}>
        <svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <circle cx="10" cy="8" r="3.5" />
          <path d="M3.5 19.5c1.2-3 3.6-4.5 6.5-4.5s5.3 1.5 6.5 4.5" />
          <path d="M17.5 11.5a2.5 2.5 0 1 0 0-5M20.5 19c-.5-1.8-1.8-3-3.5-3.4" />
        </svg>
        Друзья
      </button>

      <ScheduleSwitcher open={switcherOpen} onClose={() => setSwitcherOpen(false)} />
    </div>
  );
}
