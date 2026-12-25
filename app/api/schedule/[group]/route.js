import { fallbackSchedule } from '@/lib/petrsu';

export const revalidate = 300;

export async function GET(req, { params }) {
  const { group } = await params;
  const g = (group || '').trim();
  if (!g) return Response.json({ error: 'no group' }, { status: 400 });
  try {
    const r = await fetch(`https://petrsu.egipti.com/api/v2/schedule/${encodeURIComponent(g)}`, {
      next: { revalidate: 300 },
      signal: AbortSignal.timeout(9000),
    });
    if (r.ok) {
      const j = await r.json();
      return Response.json(j);
    }
    throw new Error('status ' + r.status);
  } catch (e) {
    return Response.json(fallbackSchedule(g), { headers: { 'X-Data-Source': 'fallback' } });
  }
}
