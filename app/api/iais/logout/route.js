import { dropSession } from '@/lib/iais';

export async function POST(req) {
  const sid = (req.headers.get('cookie') || '')
    .split(';')
    .map((c) => c.trim())
    .find((c) => c.startsWith('petrsu_sid='))
    ?.slice(11);
  dropSession(sid);
  const res = Response.json({ ok: true });
  res.headers.append('Set-Cookie', 'petrsu_sid=; HttpOnly; SameSite=Lax; Path=/; Max-Age=0');
  return res;
}
