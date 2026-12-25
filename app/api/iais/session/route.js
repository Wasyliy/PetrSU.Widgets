import { getSession } from '@/lib/iais';

export async function GET(req) {
  const sid = (req.headers.get('cookie') || '')
    .split(';')
    .map((c) => c.trim())
    .find((c) => c.startsWith('petrsu_sid='))
    ?.slice(11);
  const session = getSession(sid);
  if (!session) return Response.json({ connected: false });
  return Response.json({ connected: true, user: { name: session.profile?.name || null } });
}
