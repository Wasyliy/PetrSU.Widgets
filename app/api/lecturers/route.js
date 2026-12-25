// Реальный список преподавателей ПетрГУ из API расписания (petrsu.egipti.com).
const cache = (globalThis.__petrsuLecturers ||= { at: 0, list: null });

export async function GET() {
  const now = Date.now();
  if (cache.list && now - cache.at < 24 * 60 * 60 * 1000) {
    return Response.json(cache.list);
  }
  try {
    const r = await fetch('https://petrsu.egipti.com/api/v2/lecturers', {
      next: { revalidate: 3600 },
      signal: AbortSignal.timeout(15000),
    });
    if (!r.ok) throw new Error('status ' + r.status);
    const list = await r.json();
    cache.list = list;
    cache.at = now;
    return Response.json(list);
  } catch (e) {
    if (cache.list) return Response.json(cache.list);
    return Response.json([], { status: 502 });
  }
}
