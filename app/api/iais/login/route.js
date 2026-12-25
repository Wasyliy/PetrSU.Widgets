import { loginIAIS, saveSession, loginAllowed } from '@/lib/iais';
import { loginMoodle2, saveMoodleSession } from '@/lib/moodle2';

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
    return Response.json({ ok: false, error: 'Введите логин и пароль ИАИС' }, { status: 400 });
  }
  if (username.length > 64 || password.length > 128) {
    return Response.json({ ok: false, error: 'Слишком длинные данные' }, { status: 400 });
  }

  const ip = req.headers.get('x-forwarded-for')?.split(',')[0]?.trim() || 'local';
  if (!loginAllowed(ip)) {
    return Response.json(
      { ok: false, error: 'Слишком много попыток входа. Подождите 10 минут.' },
      { status: 429 }
    );
  }

  // Параллельно входим в ИАИС и пробуем сразу подхватить сессию moodle2.petrsu.ru
  const [result, m2] = await Promise.all([
    loginIAIS(username, password),
    loginMoodle2(username, password).catch(() => ({ ok: false })),
  ]);

  if (!result.ok) {
    return Response.json({ ok: false, error: result.error, authError: !!result.authError }, { status: 401 });
  }

  const sid = saveSession(result.cookies, result.profile);
  const res = Response.json({
    ok: true,
    moodle2Connected: !!m2?.ok,
    user: { name: result.profile.name, menuCount: result.profile.menu.length },
  });
  res.headers.append(
    'Set-Cookie',
    `petrsu_sid=${sid}; HttpOnly; SameSite=Lax; Path=/; Max-Age=${60 * 60 * 24 * 30}`
  );
  if (m2?.ok) {
    const m2Sid = saveMoodleSession(m2.cookies, m2.userName);
    res.headers.append(
      'Set-Cookie',
      `petrsu_m2_sid=${m2Sid}; HttpOnly; SameSite=Lax; Path=/; Max-Age=${60 * 60 * 24 * 30}`
    );
  }
  return res;
}
