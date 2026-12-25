import { getSession, dropSession, fetchSection, updateSessionCookies } from '@/lib/iais';

const ALLOWED = ['profile', 'recordbook', 'sport', 'notifications', 'scoresheet', 'moodle', 'grant'];

export async function GET(req) {
  const sid = (req.headers.get('cookie') || '')
    .split(';')
    .map((c) => c.trim())
    .find((c) => c.startsWith('petrsu_sid='))
    ?.slice(11);
  const session = getSession(sid);
  if (!session) {
    return Response.json({ connected: false, error: 'Нет активной сессии ИАИС' }, { status: 401 });
  }
  const name = new URL(req.url).searchParams.get('name') || 'recordbook';
  if (!ALLOWED.includes(name)) {
    return Response.json({ connected: true, error: 'Неизвестный раздел' }, { status: 400 });
  }
  try {
    const result = await fetchSection(session.cookies, name);
    if (!result.connected) {
      dropSession(sid);
      return Response.json(result, { status: 401 });
    }
    if (result.updatedCookies) {
      updateSessionCookies(sid, result.updatedCookies);
      delete result.updatedCookies;
    }
    return Response.json({ user: { name: session.profile?.name || null }, ...result });
  } catch (e) {
    return Response.json(
      { connected: true, error: 'Не удалось загрузить раздел: ' + (e.message || 'ошибка сети') },
      { status: 502 }
    );
  }
}
