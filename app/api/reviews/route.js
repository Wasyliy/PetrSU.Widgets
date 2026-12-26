// Отзывы студентов о преподавателях — синхронизированы с общим облаком PetrSU.Widgets и зеркалом wasy.is-a.dev
const API_BASE = 'https://wasy.duckdns.org:9443/petrsu-api';
const MIRROR_URL = 'https://wasy.is-a.dev/petrsu-api/teacher-reviews.json';

function norm(name) {
  return String(name || '').toLowerCase().replace(/\s+/g, ' ').trim();
}

function avg(reviews) {
  if (!reviews.length) return null;
  return Math.round((reviews.reduce((s, r) => s + Number(r.rating || 5), 0) / reviews.length) * 10) / 10;
}

async function fetchAllRemoteReviews() {
  for (const url of [`${API_BASE}/reviews`, MIRROR_URL]) {
    try {
      const res = await fetch(url, { cache: 'no-store' });
      if (res.ok) {
        const arr = await res.json();
        if (Array.isArray(arr)) return arr;
      }
    } catch (_) {}
  }
  return [];
}

export async function GET(req) {
  const name = norm(new URL(req.url).searchParams.get('name'));
  const rawList = await fetchAllRemoteReviews();
  const byTeacher = new Map();
  for (const r of rawList) {
    const key = norm(r.teacher);
    if (!key) continue;
    const list = byTeacher.get(key) || [];
    list.push({
      id: r.id,
      author: r.author || 'Студент ПетрГУ',
      at: r.date || '',
      rating: Number(r.rating || 5),
      text: r.text || '',
    });
    byTeacher.set(key, list);
  }

  if (!name) {
    const all = [...byTeacher.entries()].map(([n, reviews]) => ({
      lecturer: n,
      count: reviews.length,
      rating: avg(reviews),
    }));
    return Response.json(all);
  }
  const reviews = byTeacher.get(name) || [];
  return Response.json({
    lecturer: name,
    count: reviews.length,
    rating: avg(reviews),
    reviews,
  });
}

export async function POST(req) {
  let body;
  try {
    body = await req.json();
  } catch (_) {
    return Response.json({ ok: false, error: 'Некорректный запрос' }, { status: 400 });
  }
  const teacher = String(body?.lecturer || body?.teacher || '').trim();
  const rating = Number(body?.rating);
  const text = String(body?.text || '').slice(0, 800).trim();
  if (!teacher || teacher.length < 3 || !Number.isFinite(rating) || rating < 1 || rating > 5) {
    return Response.json({ ok: false, error: 'Выберите преподавателя и оценку' }, { status: 400 });
  }
  if (text.length < 4) {
    return Response.json({ ok: false, error: 'Отзыв слишком короткий' }, { status: 400 });
  }
  try {
    const upstream = await fetch(`${API_BASE}/reviews`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ teacher, rating: Math.round(rating), text, author: 'Студент ПетрГУ (Web)' }),
    });
    const data = await upstream.json().catch(() => ({}));
    if (!upstream.ok) {
      return Response.json({ ok: false, error: data?.error || 'Отзыв отклонён' }, { status: upstream.status });
    }
    const matching = (data?.reviews || []).filter((r) => norm(r.teacher) === norm(teacher));
    return Response.json({ ok: true, count: matching.length, rating: avg(matching) });
  } catch (_) {
    return Response.json({ ok: false, error: 'Сервер отзывов временно недоступен' }, { status: 502 });
  }
}
