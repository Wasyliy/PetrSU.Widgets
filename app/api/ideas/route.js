// Доска идей и баг-репортов (по образцу widgets.alllexey.dev/ideas).
// Хранится в памяти сервера на время сеанса.

const INITIAL_IDEAS = [
  {
    id: 'idea-ics',
    type: 'Идея',
    title: 'Экспорт расписания в Apple и Google Календарь (.ics)',
    details: 'Добавлено в раздел «Пары»: можно скачать актуальные недели в формате .ics и импортировать в календарь.',
    platform: 'Веб',
    status: 'Готово',
    votes: 14,
    at: Date.now() - 86400000 * 5,
  },
  {
    id: 'idea-subgroup',
    type: 'Идея',
    title: 'Фильтр по своей подгруппе в расписании',
    details: 'Чтобы не видеть пары других подгрупп потока и сразу видеть только свои занятия.',
    platform: 'Веб',
    status: 'Готово',
    votes: 11,
    at: Date.now() - 86400000 * 3,
  },
  {
    id: 'idea-push',
    type: 'Идея',
    title: 'Уведомления о новых оценках в зачётке ИАИС',
    details: 'Показывать уведомление при появлении новой оценки или изменении баллов текущего контроля.',
    platform: 'Android',
    status: 'Голосование',
    votes: 9,
    at: Date.now() - 86400000 * 2,
  },
  {
    id: 'idea-friends',
    type: 'Идея',
    title: 'Расписание друзей и общие окна между парами',
    details: 'Добавить несколько групп в закладки, чтобы быстро проверять, у кого сейчас свободное окно.',
    platform: 'iOS',
    status: 'Запланировано',
    votes: 7,
    at: Date.now() - 86400000,
  },
];

const store = (globalThis.__petrsuIdeas ||= [...INITIAL_IDEAS]);

export async function GET() {
  const sorted = [...store].sort((a, b) => b.votes - a.votes || b.at - a.at);
  return Response.json(sorted);
}

export async function POST(req) {
  let body;
  try {
    body = await req.json();
  } catch (e) {
    return Response.json({ ok: false, error: 'Некорректный запрос' }, { status: 400 });
  }

  // Голосование за существующую идею
  if (body?.action === 'vote' && body?.id) {
    const item = store.find((x) => x.id === body.id);
    if (!item) return Response.json({ ok: false, error: 'Запись не найдена' }, { status: 404 });
    item.votes += body.delta === -1 ? -1 : 1;
    if (item.votes < 0) item.votes = 0;
    return Response.json({ ok: true, item });
  }

  const type = ['Идея', 'Проблема', 'Другое'].includes(body?.type) ? body.type : 'Идея';
  const title = String(body?.title || '').trim().slice(0, 120);
  const details = String(body?.details || '').trim().slice(0, 1500);
  const platform = ['Веб', 'Android', 'iOS'].includes(body?.platform) ? body.platform : 'Веб';

  if (title.length < 4) {
    return Response.json({ ok: false, error: 'Короткий заголовок — опишите мысль чуть подробнее' }, { status: 400 });
  }
  if (details.length < 10) {
    return Response.json({ ok: false, error: 'Добавьте описание (минимум 10 символов)' }, { status: 400 });
  }

  const created = {
    id: 'idea-' + crypto.randomUUID().slice(0, 8),
    type,
    title,
    details,
    platform,
    status: type === 'Проблема' ? 'На проверке' : 'Голосование',
    votes: 1,
    at: Date.now(),
  };
  store.unshift(created);
  return Response.json({ ok: true, item: created }, { status: 201 });
}
