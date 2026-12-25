#!/usr/bin/env node
/**
 * PetrSU.Widgets MCP Server (Model Context Protocol over stdio, JSON-RPC 2.0)
 * Подключается к Claude Desktop, Cursor, Windsurf, Antigravity и другим MCP-клиентам.
 *
 * Запуск:
 *   node mcp/petrsu-mcp.mjs
 */

import readline from 'node:readline';

const API = 'https://petrsu.egipti.com/api/v2';

const BUILDINGS = [
  { code: 'ГК', name: 'Главный корпус', address: 'пр. Ленина, 33', floors: '1–4' },
  { code: 'ИТ', name: 'ИТ-парк ПетрГУ', address: 'пр. Ленина, 31', floors: '1–4' },
  { code: 'УЛК', name: 'Учебный корпус № 2 (УЛК)', address: 'ул. Правды, 1', floors: '1–4' },
  { code: 'К3', name: 'Учебный корпус № 3', address: 'ул. Пушкинская, 17', floors: '1–3' },
  { code: 'К6', name: 'Учебный корпус № 6', address: 'Университетская ул., 10А', floors: '1–4' },
  { code: 'К8', name: 'Учебный корпус № 8', address: 'ул. Дзержинского, 7', floors: '1–3' },
];

const TOOLS = [
  {
    name: 'get_week',
    description: 'Возвращает текущую учебную неделю ПетрГУ (numerator — числитель, denominator — знаменатель).',
    inputSchema: { type: 'object', properties: {} },
  },
  {
    name: 'search_groups',
    description: 'Поиск академических групп ПетрГУ по номеру или названию (из 872 групп).',
    inputSchema: {
      type: 'object',
      properties: {
        query: { type: 'string', description: 'Часть номера или названия группы, например "22107" или "ИМИТ"' },
      },
      required: ['query'],
    },
  },
  {
    name: 'get_schedule',
    description: 'Возвращает расписание занятий ПетрГУ для указанной группы на числитель и знаменатель.',
    inputSchema: {
      type: 'object',
      properties: {
        group: { type: 'string', description: 'Номер группы ПетрГУ, например "22107"' },
      },
      required: ['group'],
    },
  },
  {
    name: 'search_lecturers',
    description: 'Поиск преподавателей ПетрГУ по фамилии или имени (ФИО).',
    inputSchema: {
      type: 'object',
      properties: {
        query: { type: 'string', description: 'Фамилия или часть ФИО преподавателя' },
      },
      required: ['query'],
    },
  },
  {
    name: 'get_buildings',
    description: 'Список учебных корпусов ПетрГУ с проверенными адресами.',
    inputSchema: { type: 'object', properties: {} },
  },
  {
    name: 'find_gk_room',
    description: 'Определяет этаж и крыло аудитории в Главном корпусе ПетрГУ (пр. Ленина, 33).',
    inputSchema: {
      type: 'object',
      properties: {
        room: { type: 'string', description: 'Номер аудитории, например "341" или "250 ГК"' },
      },
      required: ['room'],
    },
  },
];

async function fetchJson(url) {
  const res = await fetch(url, { signal: AbortSignal.timeout(10000) });
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  return res.json();
}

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

async function callTool(name, args = {}) {
  switch (name) {
    case 'get_week':
      return await fetchJson(`${API}/week`);
    case 'search_groups': {
      const q = String(args.query || '').trim().toLowerCase();
      const all = await fetchJson(`${API}/groups`);
      const matches = Object.entries(all)
        .filter(([code, title]) => code.toLowerCase().includes(q) || String(title).toLowerCase().includes(q))
        .slice(0, 25)
        .map(([code, title]) => ({ code, title }));
      return { query: args.query, count: matches.length, groups: matches };
    }
    case 'get_schedule': {
      const group = String(args.group || '').trim();
      if (!group) throw new Error('Не указана группа');
      return await fetchJson(`${API}/schedule/${encodeURIComponent(group)}`);
    }
    case 'search_lecturers': {
      const q = String(args.query || '').trim().toLowerCase();
      const list = await fetchJson(`${API}/lecturers`);
      const matches = (Array.isArray(list) ? list : []).filter((n) => n.toLowerCase().includes(q)).slice(0, 25);
      return { query: args.query, count: matches.length, lecturers: matches };
    }
    case 'get_buildings':
      return { buildings: BUILDINGS };
    case 'find_gk_room':
      return locateGKRoom(args.room);
    default:
      throw new Error(`Неизвестный инструмент: ${name}`);
  }
}

function send(msg) {
  process.stdout.write(JSON.stringify(msg) + '\n');
}

const rl = readline.createInterface({ input: process.stdin, crlfDelay: Infinity });

rl.on('line', async (line) => {
  const trimmed = line.trim();
  if (!trimmed) return;
  let req;
  try {
    req = JSON.parse(trimmed);
  } catch {
    return;
  }
  const { id, method, params } = req;

  try {
    if (method === 'initialize') {
      return send({
        jsonrpc: '2.0',
        id,
        result: {
          protocolVersion: '2024-11-05',
          capabilities: { tools: {} },
          serverInfo: { name: 'petrsu-mcp', version: '1.0.0' },
        },
      });
    }
    if (method === 'notifications/initialized') return;
    if (method === 'tools/list') {
      return send({ jsonrpc: '2.0', id, result: { tools: TOOLS } });
    }
    if (method === 'tools/call') {
      const data = await callTool(params?.name, params?.arguments || {});
      return send({
        jsonrpc: '2.0',
        id,
        result: {
          content: [{ type: 'text', text: JSON.stringify(data, null, 2) }],
        },
      });
    }
    if (id !== undefined) {
      send({ jsonrpc: '2.0', id, error: { code: -32601, message: `Method not found: ${method}` } });
    }
  } catch (err) {
    if (id !== undefined) {
      send({ jsonrpc: '2.0', id, error: { code: -32000, message: err?.message || 'Internal error' } });
    }
  }
});
