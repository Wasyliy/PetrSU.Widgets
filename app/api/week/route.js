import { fallbackWeek } from '@/lib/petrsu';

export const revalidate = 300;

export async function GET() {
  try {
    const r = await fetch('https://petrsu.egipti.com/api/v2/week', {
      next: { revalidate: 300 },
      signal: AbortSignal.timeout(8000),
    });
    if (r.ok) {
      const j = await r.json();
      return Response.json(j);
    }
    throw new Error('status ' + r.status);
  } catch (e) {
    return Response.json(fallbackWeek(), { headers: { 'X-Data-Source': 'fallback' } });
  }
}
