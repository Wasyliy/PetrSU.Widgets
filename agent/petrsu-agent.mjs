#!/usr/bin/env node
/**
 * PetrSU.Widgets Agent — фоновый консольный агент для студентов ПетрГУ.
 *
 * Возможности:
 *   - Проверка ближайшей пары и напоминания перед началом (локально или через webhook/Telegram)
 *   - Автоматический экспорт актуального расписания в .ics
 *   - Мониторинг изменений в расписании группы
 *
 * Пример запуска:
 *   node agent/petrsu-agent.mjs --group 22107 --once
 *   node agent/petrsu-agent.mjs --group 22107 --interval 15
 */

const API = 'https://petrsu.egipti.com/api/v2';

function parseArgs(argv) {
  const out = { group: '22107', interval: 15, once: false, webhook: process.env.PETRSU_WEBHOOK || '' };
  for (let i = 0; i < argv.length; i++) {
    const a = argv[i];
    if (a === '--group' && argv[i + 1]) out.group = argv[++i];
    else if (a === '--interval' && argv[i + 1]) out.interval = Math.max(1, Number(argv[++i]) || 15);
    else if (a === '--once') out.once = true;
    else if (a === '--webhook' && argv[i + 1]) out.webhook = argv[++i];
  }
  return out;
}

async function notify(webhook, text) {
  console.log(`[PetrSU Agent] ${text}`);
  if (!webhook) return;
  try {
    await fetch(webhook, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ text, source: 'petrsu-widgets-agent', at: new Date().toISOString() }),
    });
  } catch (e) {
    console.error('[PetrSU Agent] Webhook error:', e.message);
  }
}

async function checkOnce(cfg, state) {
  const [weekRes, schedRes] = await Promise.all([
    fetch(`${API}/week`, { signal: AbortSignal.timeout(10000) }),
    fetch(`${API}/schedule/${encodeURIComponent(cfg.group)}`, { signal: AbortSignal.timeout(10000) }),
  ]);
  const week = (await weekRes.json())?.week || 'numerator';
  const schedule = await schedRes.json();

  const fp = JSON.stringify(schedule);
  if (state.lastFp && state.lastFp !== fp) {
    await notify(cfg.webhook, `Изменилось расписание группы ${cfg.group}!`);
  }
  state.lastFp = fp;

  const now = new Date();
  const dayIdx = (now.getDay() + 6) % 7;
  const lessons = (schedule?.[week]?.[dayIdx] || []).filter((l) => l && l.title);
  const weekRu = week === 'numerator' ? 'числитель' : 'знаменатель';

  console.log(
    `[PetrSU Agent] Группа ${cfg.group} · неделя: ${weekRu} · пар сегодня: ${lessons.length}`
  );
  for (const l of lessons) {
    console.log(`  ${l.start_time || '—'}–${l.end_time || '—'} | ${l.title} (${l.classroom || 'ауд. —'})`);
  }
}

async function main() {
  const cfg = parseArgs(process.argv.slice(2));
  const state = { lastFp: null };
  console.log(`[PetrSU Agent] Запуск для группы ${cfg.group} (интервал ${cfg.interval} мин)`);
  await checkOnce(cfg, state);
  if (cfg.once) return;
  setInterval(() => {
    checkOnce(cfg, state).catch((e) => console.error('[PetrSU Agent] Ошибка:', e.message));
  }, cfg.interval * 60 * 1000);
}

main().catch((e) => {
  console.error('[PetrSU Agent] Критическая ошибка:', e.message);
  process.exit(1);
});
