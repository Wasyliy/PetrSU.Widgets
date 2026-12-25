// Отзывы студентов о преподавателях. Хранятся на сервере приложения (в памяти).
// Никаких предзаполненных отзывов: пусто — значит никто ещё не написал.
const store = (globalThis.__petrsuReviews ||= new Map()); // key: ФИО преподавателя

function norm(name) {
  return String(name || '').toLowerCase().replace(/\s+/g, ' ').trim();
}

export async function GET(req) {
  const name = norm(new URL(req.url).searchParams.get('name'));
  if (!name) {
    // агрегат по всем преподавателям
    const all = [...store.entries()].map(([n, reviews]) => ({
      lecturer: n,
      count: reviews.length,
      rating: avg(reviews),
    }));
    return Response.json(all);
  }
  const reviews = store.get(name) || [];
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
  } catch (e) {
    return Response.json({ ok: false, error: 'Некорректный запрос' }, { status: 400 });
  }
  const lecturer = norm(body?.lecturer);
  const rating = Number(body?.rating);
  const text = String(body?.text || '').slice(0, 600).trim();
  if (!lecturer || lecturer.length < 4 || !Number.isFinite(rating) || rating < 1 || rating > 5) {
    return Response.json({ ok: false, error: 'Выберите преподавателя и оценку' }, { status: 400 });
  }
  if (text.length < 10) {
    return Response.json({ ok: false, error: 'Отзыв слишком короткий — минимум 10 символов' }, { status: 400 });
  }
  const reviews = store.get(lecturer) || [];
  reviews.unshift({
    author: 'анонимно',
    at: Date.now(),
    rating: Math.round(rating),
    text,
  });
  store.set(lecturer, reviews.slice(0, 200));
  return Response.json({ ok: true, count: reviews.length, rating: avg(reviews) });
}

function avg(reviews) {
  if (!reviews.length) return null;
  return Math.round((reviews.reduce((s, r) => s + r.rating, 0) / reviews.length) * 10) / 10;
}
