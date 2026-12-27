import { getSession } from '@/lib/iais';
import { GK_BUILDINGS, GK_CATEGORIES, GK_FLOORS, GK_MAP_META, GK_NAV_GRAPH } from '@/lib/gk-map-data';

export const dynamic = 'force-dynamic';

export async function GET(req) {
  const sid = (req.headers.get('cookie') || '')
    .split(';')
    .map((c) => c.trim())
    .find((c) => c.startsWith('petrsu_sid='))
    ?.slice(11);

  const session = getSession(sid);
  if (!session) {
    return Response.json(
      { error: 'Доступ к поэтажному плану открыт только после входа через ИАИС.' },
      { status: 401, headers: { 'Cache-Control': 'no-store' } }
    );
  }

  return Response.json(
    {
      meta: GK_MAP_META,
      categories: GK_CATEGORIES,
      buildings: GK_BUILDINGS,
      floors: GK_FLOORS,
      graph: GK_NAV_GRAPH,
    },
    {
      headers: {
        'Cache-Control': 'private, no-store',
      },
    }
  );
}
