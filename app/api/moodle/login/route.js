import { loginMoodle2, saveMoodleSession } from '@/lib/moodle2';
import { loginAllowed } from '@/lib/iais';

export async function POST(req) {
  let body;
  try {
    body = await req.json();
  } catch {
    return Response.json({ ok: false, error: 'Некорректный запрос' }, { status: 400 });
  }
  const username = String(body?.username || '').trim();
  const password = String(body?.password || '');
  if (!username || !password) {
    return Response.json({ ok: false, error: 'Введите логин и пароль от moodle2.petrsu.ru' }, { status: 400 });
  }

  const ip = req.headers.get('x-forwarded-for')?.split(',')[0]?.trim() || 'local';
  if (!loginAllowed('moodle2:' + ip)) {
    return Response.json({ ok: false, error: 'Слишком много попыток входа. Подождите 10 минут.' }, { status: 429 });
  }

  const resLogin = await loginMoodle2(username, password);
  if (!resLogin.ok) {
    return Response.json({ ok: false, error: resLogin.error }, { status: 401 });
  }

  const sid = saveMoodleSession(resLogin.cookies, resLogin.userName);
  const res = Response.json({ ok: true, userName: resLogin.userName });
  res.headers.append(
    'Set-Cookie',
    `petrsu_m2_sid=${sid}; HttpOnly; SameSite=Lax; Path=/; Max-Age=${60 * 60 * 6}`
  );
  return res;
}
