import { BUILDINGS, fallbackGroups, fallbackSchedule, fallbackWeek } from '@/lib/petrsu';

const API = 'https://petrsu.egipti.com/api/v2';

export const MCP_TOOLS = [
  {
    name: 'get_week',
    description: 'Текущая учебная неделя ПетрГУ (числитель / знаменатель).',
    params: [],
  },
  {
    name: 'search_groups',
    description: 'Поиск групп ПетрГУ по номеру или названию.',
    params: [{ name: 'query', placeholder: '22107' }],
  },
  {
    name: 'get_schedule',
    description: 'Расписание занятий выбранной группы ПетрГУ.',
    params: [{ name: 'group', placeholder: '22107' }],
  },
  {
    name: 'search_lecturers',
    description: 'Поиск преподавателей ПетрГУ по ФИО.',
    params: [{ name: 'query', placeholder: 'Иванов' }],
  },
  {
    name: 'find_gk_room',
    description: 'Этаж, крыло и ориентир аудитории в Главном корпусе (пр. Ленина, 33).',
    params: [{ name: 'room', placeholder: '341' }],
  },
  {
    name: 'get_buildings',
    description: 'Список учебных корпусов ПетрГУ с адресами.',
    params: [],
  },
];

function locateGKRoom(roomRaw) {
  const num = parseInt(String(roomRaw || '').replace(/\D+/g, ''), 10);
  if (!Number.isFinite(num) || num < 100 || num > 599) {
    return { room: roomRaw, found: false, note: 'Укажите трёхзначный номер аудитории ГК (100–499).' };
  }
  const floor = Math.floor(num / 100);
  const tail = num % 100;
  let wing = 'Центральная часть (пр. Ленина)';
  if (tail <= 25) wing = 'Левое крыло (со стороны ул. Анохина)';
  else if (tail >= 55) wing = 'Правое крыло (со стороны ул. Антикайнена)';
  return {
    room: `${num} ГК`,
    found: true,
    building: 'Главный корпус (пр. Ленина, 33)',
    floor,
    wing,
    hint: `Поднимитесь на ${floor}-й этаж от главного вестибюля, далее — ${wing.toLowerCase()}.`,
  };
}

export async function GET() {
  return Response.json({
    server: 'petrsu-mcp',
    version: '1.0.0',
    protocol: '2024-11-05',
    tools: MCP_TOOLS,
  });
}

export async function POST(req) {
  let body;
  try {
    body = await req.json();
  } catch {
    return Response.json({ ok: false, error: 'Некорректный JSON' }, { status: 400 });
  }

  const tool = String(body?.tool || '').trim();
  const args = body?.args || {};

  try {
    if (tool === 'get_week') {
      try {
        const r = await fetch(`${API}/week`, { signal: AbortSignal.timeout(8000) });
        if (r.ok) return Response.json({ ok: true, result: await r.json() });
      } catch {}
      return Response.json({ ok: true, result: fallbackWeek() });
    }

    if (tool === 'search_groups') {
      const q = String(args.query || '').trim().toLowerCase();
      let all;
      try {
        const r = await fetch(`${API}/groups`, { signal: AbortSignal.timeout(8000) });
        all = r.ok ? await r.json() : fallbackGroups();
      } catch {
        all = fallbackGroups();
      }
      const matches = Object.entries(all)
        .filter(([code, title]) => code.toLowerCase().includes(q) || String(title).toLowerCase().includes(q))
        .slice(0, 20)
        .map(([code, title]) => ({ code, title }));
      return Response.json({ ok: true, result: { query: args.query, count: matches.length, groups: matches } });
    }

    if (tool === 'get_schedule') {
      const group = String(args.group || '22107').trim();
      let data;
      try {
        const r = await fetch(`${API}/schedule/${encodeURIComponent(group)}`, { signal: AbortSignal.timeout(8000) });
        data = r.ok ? await r.json() : fallbackSchedule(group);
      } catch {
        data = fallbackSchedule(group);
      }
      return Response.json({
        ok: true,
        result: {
          group,
          numeratorDays: (data?.numerator || []).filter((d) => d && d.length).length,
          denominatorDays: (data?.denominator || []).filter((d) => d && d.length).length,
          sampleDay: (data?.numerator || []).find((d) => d && d.length)?.slice(0, 4) || [],
        },
      });
    }

    if (tool === 'search_lecturers') {
      const q = String(args.query || '').trim().toLowerCase();
      const r = await fetch(`${API}/lecturers`, { signal: AbortSignal.timeout(10000) });
      const list = r.ok ? await r.json() : [];
      const matches = (Array.isArray(list) ? list : []).filter((n) => n.toLowerCase().includes(q)).slice(0, 20);
      return Response.json({ ok: true, result: { query: args.query, count: matches.length, lecturers: matches } });
    }

    if (tool === 'find_gk_room') {
      return Response.json({ ok: true, result: locateGKRoom(args.room) });
    }

    if (tool === 'get_buildings') {
      return Response.json({ ok: true, result: { buildings: BUILDINGS } });
    }

    return Response.json({ ok: false, error: `Неизвестный инструмент: ${tool}` }, { status: 400 });
  } catch (e) {
    return Response.json({ ok: false, error: e?.message || 'Ошибка выполнения MCP-инструмента' }, { status: 500 });
  }
}
