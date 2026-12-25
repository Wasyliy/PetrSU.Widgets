import { dropMoodleSession } from '@/lib/moodle2';

export async function POST(req) {
  const sid = (req.headers.get('cookie') || '')
    .split(';')
    .map((c) => c.trim())
    .find((c) => c.startsWith('petrsu_m2_sid='))
    ?.slice(14);
  dropMoodleSession(sid);
  const res = Response.json({ ok: true });
  res.headers.append('Set-Cookie', 'petrsu_m2_sid=; HttpOnly; SameSite=Lax; Path=/; Max-Age=0');
  return res;
}
