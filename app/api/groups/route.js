import { fallbackGroups } from '@/lib/petrsu';

export const revalidate = 600;

export async function GET() {
  try {
    const r = await fetch('https://petrsu.egipti.com/api/v2/groups', {
      next: { revalidate: 600 },
      signal: AbortSignal.timeout(8000),
    });
    if (r.ok) {
      const j = await r.json();
      return Response.json(j);
    }
    throw new Error('status ' + r.status);
  } catch (e) {
    return Response.json(fallbackGroups(), { headers: { 'X-Data-Source': 'fallback' } });
  }
}
