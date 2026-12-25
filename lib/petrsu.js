import fallback from './fallback-data.json';

export const SOURCE_NAME = 'petrsu.egipti.com (открытый API расписания ПетрГУ)';
export const DEFAULT_GROUP = '22105';

// Академические звонки ПетрГУ
export const PAIRS = [
  { n: 1, start: '08:00', end: '09:35' },
  { n: 2, start: '09:45', end: '11:20' },
  { n: 3, start: '11:30', end: '13:05' },
  { n: 4, start: '13:25', end: '15:00' },
  { n: 5, start: '15:10', end: '16:45' },
  { n: 6, start: '16:55', end: '18:30' },
  { n: 7, start: '18:40', end: '20:15' },
];

export const WEEKDAYS = ['Понедельник', 'Вторник', 'Среда', 'Четверг', 'Пятница', 'Суббота', 'Воскресенье'];
export const WEEKDAYS_SHORT = ['Пн', 'Вт', 'Ср', 'Чт', 'Пт', 'Сб', 'Вс'];

export function weekLabel(w) {
  return w === 'numerator' ? 'Числитель' : 'Знаменатель';
}

export function otherWeek(w) {
  return w === 'numerator' ? 'denominator' : 'numerator';
}

export function lessonKind(type = '') {
  const t = type.toLowerCase();
  if (t.includes('лекц')) return { tag: 'Лекция', tone: 'accent' };
  if (t.includes('лабор')) return { tag: 'Лаб.', tone: 'neutral' };
  if (t.includes('практ')) return { tag: 'Практ.', tone: 'success' };
  if (t.includes('консульт')) return { tag: 'Консульт.', tone: 'warn' };
  if (t.includes('экзамен')) return { tag: 'Экзамен', tone: 'danger' };
  if (t.includes('зачет') || t.includes('зачёт')) return { tag: 'Зачёт', tone: 'danger' };
  return { tag: 'Занятие', tone: 'neutral' };
}

export function buildingFromClassroom(classroom = '') {
  const c = (classroom || '').trim();
  if (!c) return null;
  if (/ГК/i.test(c)) return 'ГК';
  if (/УЛК|Учебн/i.test(c)) return 'УЛК';
  if (/ИТ/i.test(c)) return 'ИТ';
  if (/Пушкин/i.test(c)) return 'К3';
  if (/Университет/i.test(c)) return 'К6';
  return null;
}

// Проверенные адреса учебных корпусов ПетрГУ
export const BUILDINGS = [
  {
    code: 'ГК',
    name: 'Главный корпус',
    address: 'пр. Ленина, 33',
    note: 'В расписании обозначается «ГК» (например, 341 ГК). Ректорат, Научная библиотека, основные институты.',
  },
  {
    code: 'ИТ',
    name: 'ИТ-парк ПетрГУ',
    address: 'пр. Ленина, 31',
    note: 'Входы с пр. Ленина, 31 и ул. Антикайнена, 23 — рядом с главным корпусом.',
  },
  {
    code: 'УЛК',
    name: 'Учебный корпус № 2 (УЛК)',
    address: 'ул. Правды, 1',
    note: 'Учебно-лабораторный корпус в районе Зарека, 10 минут пешком от главного корпуса.',
  },
  {
    code: 'К3',
    name: 'Учебный корпус № 3',
    address: 'ул. Пушкинская, 17',
    note: 'Гуманитарные и педагогические направления, центр города.',
  },
  {
    code: 'К6',
    name: 'Учебный корпус № 6',
    address: 'Университетская ул., 10А',
    note: 'Рядом со студенческим городком и общежитиями на Древлянке.',
  },
  {
    code: 'К8',
    name: 'Учебный корпус № 8',
    address: 'ул. Дзержинского, 7',
    note: 'Центр города, в пешей доступности от пр. Ленина.',
  },
];

// ---------- Расписание: вспомогательные функции ----------

export function normalizeLesson(l) {
  if (l && l.start_time && l.end_time) return l;
  const n = parseInt(l?.number, 10);
  const pair = PAIRS[Number.isFinite(n) && n >= 1 && n <= PAIRS.length ? n - 1 : 0];
  return { ...l, start_time: l?.start_time || pair.start, end_time: l?.end_time || pair.end };
}

function parseDate(d) {
  const [day, month, year] = d.split('.').map(Number);
  return new Date(year, month - 1, day);
}

function fmtDate(d) {
  const dd = String(d.getDate()).padStart(2, '0');
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  return `${dd}.${mm}.${d.getFullYear()}`;
}

export function extractWeekDates(schedule) {
  const out = {};
  for (const w of ['numerator', 'denominator']) {
    const days = (schedule && schedule[w]) || [];
    out[w] = days.map((arr) => {
      if (!arr || !arr.length) return null;
      const raw = arr[0] && arr[0].date;
      if (!raw || !/\d{2}\.\d{2}\.\d{4}/.test(raw)) return null;
      return raw;
    });
  }
  return out;
}

export function weekForDate(schedule, date) {
  const wd = extractWeekDates(schedule);
  const s = fmtDate(date);
  const idx = (date.getDay() + 6) % 7;
  if (wd.numerator[idx] === s) return 'numerator';
  if (wd.denominator[idx] === s) return 'denominator';
  return null;
}

// Уникальные подгруппы, встречающиеся в расписании выбранной группы
export function extractSubgroups(schedule) {
  if (!schedule) return [];
  const set = new Set();
  for (const w of ['numerator', 'denominator']) {
    for (const day of schedule[w] || []) {
      for (const l of day || []) {
        const g = (l?.group || '').trim();
        if (g) set.add(g);
      }
    }
  }
  return [...set].sort((a, b) => a.localeCompare(b, 'ru'));
}

export function lessonsForDay(schedule, weekType, dayIdx, subgroup = 'all') {
  if (!schedule || !schedule[weekType]) return [];
  const arr = schedule[weekType][dayIdx];
  if (!Array.isArray(arr)) return [];
  return arr
    .map(normalizeLesson)
    .filter((l) => !subgroup || subgroup === 'all' || !l.group || l.group.trim() === subgroup)
    .sort((a, b) => (a.start_time || '').localeCompare(b.start_time || ''));
}

function toMin(t) {
  const [h, m] = t.split(':').map(Number);
  return h * 60 + m;
}

export function lessonStatus(lesson, now) {
  const start = toMin(lesson.start_time);
  const end = toMin(lesson.end_time);
  const n = now.getHours() * 60 + now.getMinutes() + now.getSeconds() / 60;
  if (n < start) return 'future';
  if (n >= start && n <= end) return 'now';
  return 'past';
}

export function upcomingLessons(schedule, now, maxDays = 10, subgroup = 'all') {
  const result = [];
  for (const w of ['numerator', 'denominator']) {
    const days = (schedule && schedule[w]) || [];
    days.forEach((arr, dayIdx) => {
      for (const raw of arr || []) {
        const l = normalizeLesson(raw);
        if (subgroup && subgroup !== 'all' && l.group && l.group.trim() !== subgroup) continue;
        if (!l.date || !l.start_time) continue;
        const d = parseDate(l.date);
        const diff = Math.round((d - now) / 86400000);
        if (diff < 0 || diff > maxDays) continue;
        result.push({ ...l, _week: w, _dayIdx: dayIdx, _date: d, _diff: diff });
      }
    });
  }
  return result
    .sort((a, b) => a._date - b._date || (a.start_time || '').localeCompare(b.start_time || ''))
    .filter((l) => l._diff > 0 || (l._diff === 0 && l.end_time > fmtHM(now)));
}

export function fmtHM(d) {
  return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
}

export function findNextLesson(schedule, now, subgroup = 'all') {
  const ups = upcomingLessons(schedule, now, 10, subgroup);
  if (!ups.length) return null;
  return ups[0];
}

export function humanDelta(minutes) {
  if (!Number.isFinite(minutes) || minutes <= 0) return 'уже началась';
  const h = Math.floor(minutes / 60);
  const m = Math.round(minutes % 60);
  if (h === 0) return `через ${m} мин`;
  return `через ${h} ч ${m ? m + ' мин' : ''}`.trim();
}

export function minutesBetween(t1, t2) {
  return toMin(t2) - toMin(t1);
}

// Генерация файла .ics для импорта в Apple Calendar / Google Calendar
export function generateICS(schedule, group, subgroup = 'all') {
  const lines = [
    'BEGIN:VCALENDAR',
    'VERSION:2.0',
    'PRODID:-//PetrSU.Widgets//Schedule//RU',
    'CALSCALE:GREGORIAN',
    `X-WR-CALNAME:ПетрГУ ${group}`,
    'X-WR-TIMEZONE:Europe/Moscow',
  ];

  const esc = (s) => String(s || '').replace(/\\/g, '\\\\').replace(/;/g, '\\;').replace(/,/g, '\\,').replace(/\n/g, '\\n');

  let idx = 0;
  for (const w of ['numerator', 'denominator']) {
    const days = (schedule && schedule[w]) || [];
    for (const day of days) {
      for (const raw of day || []) {
        const l = normalizeLesson(raw);
        if (subgroup && subgroup !== 'all' && l.group && l.group.trim() !== subgroup) continue;
        if (!l.date || !/\d{2}\.\d{2}\.\d{4}/.test(l.date) || !l.start_time || !l.end_time) continue;
        const [dd, mm, yyyy] = l.date.split('.');
        const sHM = l.start_time.replace(':', '') + '00';
        const eHM = l.end_time.replace(':', '') + '00';
        idx += 1;
        lines.push('BEGIN:VEVENT');
        lines.push(`UID:petrsu-${group}-${yyyy}${mm}${dd}-${sHM}-${idx}@petrsu.widgets`);
        lines.push(`DTSTART;TZID=Europe/Moscow:${yyyy}${mm}${dd}T${sHM}`);
        lines.push(`DTEND;TZID=Europe/Moscow:${yyyy}${mm}${dd}T${eHM}`);
        lines.push(`SUMMARY:${esc(l.title)}`);
        if (l.classroom) lines.push(`LOCATION:${esc('ауд. ' + l.classroom)}`);
        const desc = [l.type, l.lecturer, l.group ? `Подгруппа: ${l.group}` : ''].filter(Boolean).join(' · ');
        if (desc) lines.push(`DESCRIPTION:${esc(desc)}`);
        lines.push('END:VEVENT');
      }
    }
  }

  lines.push('END:VCALENDAR');
  return lines.join('\r\n');
}

// ---------- Фоллбэк ----------

export function fallbackGroups() {
  return fallback.groups;
}

export function fallbackSchedule(group) {
  const data = fallback.schedule;
  if (group === DEFAULT_GROUP) return data;
  const clone = JSON.parse(JSON.stringify(data));
  for (const w of ['numerator', 'denominator']) {
    for (const day of clone[w]) {
      for (const l of day) l.group = group;
    }
  }
  return clone;
}

export function fallbackWeek() {
  return { week: fallback.week };
}
