// Отзывы студентов о преподавателях — бессерверная синхронизация через wasy.is-a.dev + HTTPS-443 шину ntfy.sh
const ARCHIVE_URL = 'https://wasy.is-a.dev/PetrSU.Widgets/api/teacher-reviews.json';
const DELETED_URL = 'https://wasy.is-a.dev/PetrSU.Widgets/api/deleted-reviews.json';
const NTFY_TOPIC = 'petrsu_widgets_reviews_v1_8f3a92c4e1b7';

function norm(name) {
  return String(name || '').toLowerCase().replace(/\s+/g, ' ').trim();
}

function avg(reviews) {
  if (!reviews.length) return null;
  return Math.round((reviews.reduce((s, r) => s + Number(r.rating || 5), 0) / reviews.length) * 10) / 10;
}

async function fetchAllRemoteReviews() {
  const deleted = new Set();
  try {
    const delRes = await fetch(DELETED_URL, { cache: 'no-store' });
    if (delRes.ok) {
      const ids = await delRes.json();
      if (Array.isArray(ids)) ids.forEach((x) => deleted.add(String(x)));
    }
  } catch (_) {}

  const archive = [];
  try {
    const res = await fetch(ARCHIVE_URL, { cache: 'no-store' });
    if (res.ok) {
      const arr = await res.json();
      if (Array.isArray(arr)) archive.push(...arr);
    }
  } catch (_) {}

  const live = [];
  try {
    const nRes = await fetch(`https://ntfy.sh/${NTFY_TOPIC}/json?poll=1&since=all`, { cache: 'no-store' });
    if (nRes.ok) {
      const txt = await nRes.text();
      for (const line of txt.split('\n')) {
        if (!line.trim()) continue;
        try {
          const env = JSON.parse(line);
          if (env.event === 'message' && env.message && env.message.startsWith('{')) {
            live.push(JSON.parse(env.message));
          }
        } catch (_) {}
      }
    }
  } catch (_) {}

  const seen = new Set();
  const out = [];
  for (const r of [...live.reverse(), ...archive]) {
    const id = String(r.id || '');
    const sig = `${norm(r.teacher)}|${String(r.text || '').trim().toLowerCase()}`;
    if (!r.teacher || !r.text || deleted.has(id) || seen.has(sig)) continue;
    seen.add(sig);
    out.push(r);
  }
  return out;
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
  const payload = JSON.stringify({
    id: `rev_${Date.now()}_${Math.floor(1000 + Math.random() * 9000)}`,
    teacher,
    rating: Math.round(rating),
    text,
    date: new Date().toISOString().slice(0, 10),
    author: 'Студент ПетрГУ (Web)',
  });
  try {
    const upstream = await fetch(`https://ntfy.sh/${NTFY_TOPIC}`, {
      method: 'POST',
      headers: { 'Content-Type': 'text/plain; charset=UTF-8', Title: 'PetrSU Review' },
      body: payload,
    });
    if (!upstream.ok) {
      return Response.json({ ok: false, error: 'Не удалось отправить отзыв' }, { status: upstream.status });
    }
    const all = await fetchAllRemoteReviews();
    const matching = all.filter((r) => norm(r.teacher) === norm(teacher));
    return Response.json({ ok: true, count: matching.length, rating: avg(matching) });
  } catch (_) {
    return Response.json({ ok: false, error: 'Шина отзывов временно недоступна' }, { status: 502 });
  }
}
