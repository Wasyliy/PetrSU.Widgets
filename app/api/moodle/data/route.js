import { getMoodleSession, dropMoodleSession, fetchMoodle2Data } from '@/lib/moodle2';

export async function GET(req) {
  const sid = (req.headers.get('cookie') || '')
    .split(';')
    .map((c) => c.trim())
    .find((c) => c.startsWith('petrsu_m2_sid='))
    ?.slice(14);

  const session = getMoodleSession(sid);
  if (!session) {
    return Response.json({ connected: false });
  }

  try {
    const data = await fetchMoodle2Data(session.cookies);
    if (!data.connected) {
      dropMoodleSession(sid);
      return Response.json(data, { status: 401 });
    }
    return Response.json({ userName: session.userName, ...data });
  } catch (e) {
    return Response.json(
      { connected: true, error: 'Не удалось загрузить данные Moodle 2: ' + (e.message || 'ошибка сети') },
      { status: 502 }
    );
  }
}
