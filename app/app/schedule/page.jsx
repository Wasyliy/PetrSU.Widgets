'use client';

import { useEffect, useMemo, useState } from 'react';
import { useSettings, useSchedule, useWeek } from '../../../lib/hooks';
import ScheduleSwitcher from '../../../components/ScheduleSwitcher';
import WavyProgress from '../../../components/WavyProgress';
import {
  lessonKind,
  lessonsForDay,
  weekLabel,
  otherWeek,
  extractWeekDates,
  extractSubgroups,
  generateICS,
  PAIRS,
  WEEKDAYS,
  WEEKDAYS_SHORT,
  buildingFromClassroom,
  BUILDINGS,
} from '../../../lib/petrsu';

function parseDate(d) {
  const [day, month, year] = d.split('.').map(Number);
  return new Date(year, month - 1, day);
}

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

const MONTHS_GEN = ['января', 'февраля', 'марта', 'апреля', 'мая', 'июня', 'июля', 'августа', 'сентября', 'октября', 'ноября', 'декабря'];
const MONTHS_NOM = ['Январь', 'Февраль', 'Март', 'Апрель', 'Май', 'Июнь', 'Июль', 'Август', 'Сентябрь', 'Октябрь', 'Ноябрь', 'Декабрь'];

export default function SchedulePage() {
  const [settings, saveSettings] = useSettings();
  const group = settings?.viewingGroup || settings?.group;
  const viewingName = settings?.viewingFriendName || null;
  const subgroup = viewingName ? 'all' : settings?.subgroup || 'all';
  const { schedule, loading } = useSchedule(group);
  const apiWeek = useWeek();
  const [week, setWeek] = useState(null);
  const [dayIdx, setDayIdx] = useState(null);
  const [showBells, setShowBells] = useState(false);
  const [switcherOpen, setSwitcherOpen] = useState(false);
  const [toast, setToast] = useState(null);
  const [now, setNow] = useState(() => new Date());

  useEffect(() => {
    const t = setInterval(() => setNow(new Date()), 1000);
    return () => clearInterval(t);
  }, []);

  function weekForDateSafe(sch, w, date) {
    const wd = extractWeekDates(sch);
    const idx = (date.getDay() + 6) % 7;
    const s =
      date &&
      `${String(date.getDate()).padStart(2, '0')}.${String(date.getMonth() + 1).padStart(2, '0')}.${date.getFullYear()}`;
    if (wd.numerator[idx] === s) return 'numerator';
    if (wd.denominator[idx] === s) return 'denominator';
    return w || 'numerator';
  }

  useEffect(() => {
    if (apiWeek && week === null) setWeek(apiWeek);
  }, [apiWeek, week]);

  useEffect(() => {
    if (dayIdx === null && schedule) {
      const d = new Date();
      setWeek((w) => weekForDateSafe(schedule, w || apiWeek, d));
      setDayIdx((d.getDay() + 6) % 7);
    }
  }, [schedule, dayIdx, apiWeek]);

  const dates = useMemo(() => (schedule ? extractWeekDates(schedule) : null), [schedule]);
  const subgroups = useMemo(() => extractSubgroups(schedule), [schedule]);
  const activeSubgroup = subgroups.includes(subgroup) ? subgroup : 'all';

  const lessons = useMemo(
    () => (schedule && week ? lessonsForDay(schedule, week, dayIdx ?? 0, activeSubgroup) : []),
    [schedule, week, dayIdx, activeSubgroup]
  );

  const exportCalendar = () => {
    if (!schedule || !group) return;
    const ics = generateICS(schedule, group, activeSubgroup);
    const blob = new Blob([ics], { type: 'text/calendar;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `petrsu-${group}.ics`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);
    setToast('Файл .ics скачан для импорта в календарь');
    setTimeout(() => setToast(null), 2400);
  };

  if (!group) return null;
  if (loading || !schedule || week === null || dayIdx === null) {
    return (
      <div className="page stack-sm">
        <div className="skeleton sk-line" style={{ width: '40%' }} />
        <div className="skeleton sk-line" style={{ height: 64 }} />
        <div className="skeleton sk-card" />
      </div>
    );
  }

  const todayIdx = (now.getDay() + 6) % 7;
  const todayWeek = weekForDateSafe(schedule, apiWeek || 'numerator', now);
  const isViewingToday = dayIdx === todayIdx && week === todayWeek;
  const nowMin = now.getHours() * 60 + now.getMinutes() + now.getSeconds() / 60;

  const activeDateObj = dates?.[week]?.[dayIdx] ? parseDate(dates[week][dayIdx]) : now;
  const monthHeading = MONTHS_NOM[activeDateObj.getMonth()];
  const fullDayHeading = dates?.[week]?.[dayIdx]
    ? `${WEEKDAYS[dayIdx]}, ${activeDateObj.getDate()} ${MONTHS_GEN[activeDateObj.getMonth()]}`
    : WEEKDAYS[dayIdx];

  const jumpToToday = () => {
    setWeek(todayWeek);
    setDayIdx(todayIdx);
  };

  return (
    <div className="page stack-md">
      {/* Шапка как на скриншоте 2: Месяц + неделя + переключение «Чьё расписание» */}
      <header className="row-between">
        <div className="row" style={{ gap: 10, alignItems: 'baseline', flexWrap: 'wrap' }}>
          <button
            type="button"
            className="btn-text m3-month-btn"
            onClick={() => setWeek(otherWeek(week))}
            title="Переключить числитель / знаменатель"
          >
            {monthHeading}
            <span className="m3-caret" aria-hidden="true">▾</span>
          </button>
          <span className="muted small">
            {weekLabel(week)} · {viewingName || `гр. ${group}`}
          </span>
        </div>

        <div className="row" style={{ gap: 6 }}>
          <button
            type="button"
            className="icon-btn"
            onClick={() => setShowBells((v) => !v)}
            aria-label="Расписание звонков"
            title="Звонки ПетрГУ"
          >
            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
              <circle cx="12" cy="12" r="8.5" />
              <path d="M12 7.5V12l3 2" />
            </svg>
          </button>
          <button
            type="button"
            className="icon-btn"
            onClick={exportCalendar}
            aria-label="Экспорт в календарь .ics"
            title="Скачать .ics"
          >
            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
              <path d="M12 3v12m0 0-4-4m4 4 4-4M4 17v2a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-2" />
            </svg>
          </button>
          <button
            type="button"
            className="icon-btn"
            onClick={() => setSwitcherOpen(true)}
            aria-label="Чьё расписание"
            title="Чьё расписание"
          >
            <svg viewBox="0 0 24 24" width="19" height="19" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
              <circle cx="10" cy="8" r="3.5" />
              <path d="M3.5 19.5c1.2-3 3.6-4.5 6.5-4.5s5.3 1.5 6.5 4.5" />
              <path d="M17.5 11.5a2.5 2.5 0 1 0 0-5M20.5 19c-.5-1.8-1.8-3-3.5-3.4" />
            </svg>
          </button>
        </div>
      </header>

      {/* Полоса дней недели с цветными точками пар (как на скрине 2) */}
      <div className="m3-week-strip" role="tablist" aria-label="День недели">
        {WEEKDAYS_SHORT.map((d, i) => {
          const dt = dates?.[week]?.[i] ? parseDate(dates[week][i]) : null;
          const dayLessons = lessonsForDay(schedule, week, i, activeSubgroup);
          const isActive = dayIdx === i;
          const isToday = todayIdx === i && week === todayWeek;
          return (
            <button
              key={d}
              type="button"
              role="tab"
              aria-selected={isActive}
              className={'m3-day' + (isActive ? ' active' : '') + (isToday ? ' today' : '')}
              onClick={() => setDayIdx(i)}
            >
              <span className="m3-wd">{d.toLowerCase()}</span>
              <b className="mono">{dt ? dt.getDate() : '·'}</b>
              <span className="m3-dots" aria-hidden="true">
                {dayLessons.slice(0, 5).map((l, j) => (
                  <i key={j} className={`dot-${dotClass(l.type)}`} />
                ))}
              </span>
            </button>
          );
        })}
      </div>

      {/* Быстрый переключатель недели и подгрупп */}
      <div className="row-between" style={{ flexWrap: 'wrap', gap: 8 }}>
        <div className="chip-row">
          <button
            type="button"
            className={'filter-chip' + (week === 'numerator' ? ' active' : '')}
            onClick={() => setWeek('numerator')}
          >
            Числитель
          </button>
          <button
            type="button"
            className={'filter-chip' + (week === 'denominator' ? ' active' : '')}
            onClick={() => setWeek('denominator')}
          >
            Знаменатель
          </button>
        </div>

        {!viewingName && subgroups.length > 1 && (
          <div className="chip-row">
            <button
              type="button"
              className={'filter-chip' + (activeSubgroup === 'all' ? ' active' : '')}
              onClick={() => saveSettings({ subgroup: 'all' })}
            >
              Все
            </button>
            {subgroups.map((sg) => (
              <button
                key={sg}
                type="button"
                className={'filter-chip' + (activeSubgroup === sg ? ' active' : '')}
                onClick={() => saveSettings({ subgroup: sg })}
              >
                {sg}
              </button>
            ))}
          </div>
        )}
      </div>

      {showBells && (
        <div className="card tab-panel">
          <div className="small" style={{ fontWeight: 600, marginBottom: 8 }}>Звонки ПетрГУ</div>
          <div className="bells-grid">
            {PAIRS.map((p) => (
              <div className="bell-item" key={p.n}>
                <span className="xsmall muted">{p.n} пара</span>
                <span className="mono small">{p.start}–{p.end}</span>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Заголовок дня и таймлайн (как на скрине 2) */}
      <div key={`${group}-${week}-${dayIdx}-${activeSubgroup}`} className="stack-sm tab-panel">
        <div className="row-between">
          <h2 style={{ fontSize: 17, fontWeight: 600 }}>{fullDayHeading}</h2>
          <span className="xsmall muted">
            {lessons.length > 0 ? pluralPairs(lessons.length) : 'Выходной'}
          </span>
        </div>

        {lessons.length === 0 ? (
          <div className="empty">
            <b>В этот день пар нет</b>
            <span>Можно отдохнуть или переключить неделю выше.</span>
          </div>
        ) : (
          <div className="timeline">
            {lessons.map((l, idx) => {
              const k = lessonKind(l.type);
              const dCls = dotClass(l.type);
              const bCode = buildingFromClassroom(l.classroom);
              const b = bCode ? BUILDINGS.find((x) => x.code === bCode) : null;

              const sParts = l.start_time.split(':').map(Number);
              const eParts = l.end_time.split(':').map(Number);
              const sTotal = sParts[0] * 60 + sParts[1];
              const eTotal = eParts[0] * 60 + eParts[1];
              const isNow = isViewingToday && nowMin >= sTotal && nowMin <= eTotal;
              const isPast = isViewingToday && nowMin > eTotal;
              const pct = isNow ? Math.max(4, Math.min(100, ((nowMin - sTotal) / Math.max(1, eTotal - sTotal)) * 100)) : 0;
              const leftMin = isNow ? Math.max(0, Math.round(eTotal - nowMin)) : 0;

              const nextL = lessons[idx + 1];
              let gapMin = 0;
              if (nextL) {
                const nsParts = nextL.start_time.split(':').map(Number);
                gapMin = nsParts[0] * 60 + nsParts[1] - eTotal;
              }

              return (
                <div key={idx}>
                  <div className={'tl-row' + (isNow ? ' is-now' : '') + (isPast ? ' is-past' : '')}>
                    <div className="tl-time mono">
                      <span className="t">{l.start_time}</span>
                      <span className="n">{l.end_time}</span>
                    </div>

                    <div className="tl-rail" aria-hidden="true">
                      <span className={'tl-dot ' + (isNow ? 'now' : dCls)} />
                      {idx < lessons.length - 1 && <span className="tl-line" />}
                    </div>

                    <div className={'tl-card' + (isNow ? ' elevated' : '')}>
                      <div className="row-between" style={{ gap: 8 }}>
                        <div className="tl-title">{l.title}</div>
                        {isNow && <span className="pill accent">Сейчас</span>}
                      </div>
                      <div className="tl-sub">
                        <span className={`tl-kind ${dCls}`}>{k.tag}</span>
                        {l.lecturer && <span className="muted"> · {l.lecturer}</span>}
                      </div>
                      <div className="tl-room xsmall muted">
                        <svg viewBox="0 0 16 16" width="12" height="12" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
                          <path d="M8 14s4.5-4.1 4.5-7.5a4.5 4.5 0 1 0-9 0C3.5 9.9 8 14 8 14Z" />
                          <circle cx="8" cy="6.5" r="1.4" />
                        </svg>
                        <span className="mono">{l.classroom || 'ауд. —'}</span>
                        {b && <span>, {b.code}</span>}
                      </div>
                      {isNow && (
                        <div className="tl-wave-box">
                          <WavyProgress percent={pct} animated />
                          <div className="row-between mono xsmall muted" style={{ marginTop: 2 }}>
                            <span>{l.start_time}</span>
                            <span style={{ color: 'var(--accent)' }}>ещё {leftMin} мин</span>
                            <span>{l.end_time}</span>
                          </div>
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
                      <div className="xsmall muted" style={{ padding: '4px 0 12px' }}>
                        {formatGap(gapMin)}
                      </div>
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        )}
      </div>

      {/* Плавающая кнопка «↑ Сегодня» (как на скриншоте 2) */}
      {!isViewingToday && (
        <button type="button" className="fab-pill fab-plum" onClick={jumpToToday}>
          <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
            <path d="M12 19V5m0 0-6 6m6-6 6 6" />
          </svg>
          Сегодня
        </button>
      )}

      <ScheduleSwitcher open={switcherOpen} onClose={() => setSwitcherOpen(false)} />

      {toast && (
        <div className="toast" role="status" aria-live="polite">
          {toast}
        </div>
      )}
    </div>
  );
}
