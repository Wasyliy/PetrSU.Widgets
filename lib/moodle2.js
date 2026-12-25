// Реальная интеграция с Moodle 2 ПетрГУ (https://moodle2.petrsu.ru).
// Вход через стандартную форму Moodle (logintoken + MoodleSession).
// Пароль используется один раз в момент входа и нигде не сохраняется.

const MOODLE2 = 'https://moodle2.petrsu.ru';
const UA = 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 PetrSUWidgets/2.0';

class MoodleJar {
  constructor(initial = {}) {
    this.map = new Map(Object.entries(initial || {}));
  }
  absorb(res) {
    const list = typeof res.headers.getSetCookie === 'function' ? res.headers.getSetCookie() : [];
    for (const raw of list) {
      const [pair] = raw.split(';');
      const idx = pair.indexOf('=');
      if (idx < 1) continue;
      const k = pair.slice(0, idx).trim();
      const v = pair.slice(idx + 1).trim();
      if (k) this.map.set(k, v);
    }
  }
  header() {
    return [...this.map.entries()].map(([k, v]) => `${k}=${v}`).join('; ');
  }
  dump() {
    return Object.fromEntries(this.map.entries());
  }
}

async function mReq(jar, url, { method = 'GET', body, contentType, referer } = {}) {
  const headers = {
    'User-Agent': UA,
    Accept: 'text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8',
  };
  const cookie = jar.header();
  if (cookie) headers.Cookie = cookie;
  if (referer) headers.Referer = referer;
  if (contentType) headers['Content-Type'] = contentType;
  const res = await fetch(url, {
    method,
    body,
    headers,
    redirect: 'manual',
    signal: AbortSignal.timeout(20000),
  });
  jar.absorb(res);
  return res;
}

async function followRedirects(jar, res, baseUrl) {
  let hops = 0;
  let cur = res;
  let lastUrl = baseUrl;
  while (cur.status >= 300 && cur.status < 400 && hops < 8) {
    const loc = cur.headers.get('location');
    if (!loc) break;
    lastUrl = new URL(loc, lastUrl).toString();
    cur = await mReq(jar, lastUrl, { referer: baseUrl });
    hops += 1;
  }
  return { res: cur, finalUrl: lastUrl };
}

function extractSesskey(html) {
  return (
    html.match(/"sesskey"\s*:\s*"([^"]+)"/)?.[1] ||
    html.match(/sesskey=([a-zA-Z0-9_-]{6,32})/)?.[1] ||
    null
  );
}

// ---------- Вход в moodle2.petrsu.ru ----------

export async function loginMoodle2(username, password) {
  const jar = new MoodleJar();
  const loginUrl = `${MOODLE2}/login/index.php`;

  let res;
  try {
    res = await mReq(jar, loginUrl);
  } catch (e) {
    return { ok: false, error: 'Не удалось подключиться к moodle2.petrsu.ru' };
  }
  const loginHtml = await res.text();
  const token = loginHtml.match(/name="logintoken"\s+value="([^"]+)"/i)?.[1] || '';

  const form = new URLSearchParams({
    anchor: '',
    logintoken: token,
    username: String(username || '').trim(),
    password: String(password || ''),
  });

  const postRes = await mReq(jar, loginUrl, {
    method: 'POST',
    body: form.toString(),
    contentType: 'application/x-www-form-urlencoded',
    referer: loginUrl,
  });

  const { res: finalRes, finalUrl } = await followRedirects(jar, postRes, loginUrl);
  const body = await finalRes.text();

  if (finalUrl.includes('/login/index.php') || /id="login"|loginerrors/i.test(body)) {
    const errMatch = body.match(/id="loginerrormessage"[^>]*>([\s\S]*?)<\/a>/i) ||
      body.match(/class="[^"]*alert-danger[^"]*"[^>]*>([\s\S]{4,200}?)<\/div>/i);
    const errMsg = errMatch
      ? errMatch[1].replace(/<[^>]+>/g, '').replace(/\s+/g, ' ').trim()
      : 'Неверный логин или пароль от moodle2.petrsu.ru';
    return { ok: false, error: errMsg, authError: true };
  }

  const sesskey = extractSesskey(body);
  const userMatch =
    body.match(/class="[^"]*usertext[^"]*"[^>]*>([^<]{2,80})</i) ||
    body.match(/aria-label="[^"]*Меню пользователя[^"]*"[^>]*>[\s\S]{0,120}?([А-ЯЁA-Z][^<]{2,60})</i);
  const userName = userMatch ? userMatch[1].replace(/\s+/g, ' ').trim() : null;

  return { ok: true, cookies: jar.dump(), sesskey, userName };
}

// ---------- Загрузка курсов и новых заданий из moodle2.petrsu.ru ----------

async function callMoodleAjax(jar, sesskey, calls) {
  const url = `${MOODLE2}/lib/ajax/service.php?sesskey=${encodeURIComponent(sesskey)}`;
  const res = await mReq(jar, url, {
    method: 'POST',
    body: JSON.stringify(calls),
    contentType: 'application/json',
    referer: `${MOODLE2}/my/courses.php`,
  });
  if (!res.ok) throw new Error(`Moodle AJAX HTTP ${res.status}`);
  return res.json();
}

export async function fetchMoodle2Data(cookies) {
  const jar = new MoodleJar(cookies);
  const coursesPage = await mReq(jar, `${MOODLE2}/my/courses.php`);
  const { res: pageRes, finalUrl } = await followRedirects(jar, coursesPage, `${MOODLE2}/my/courses.php`);
  const html = await pageRes.text();

  if (finalUrl.includes('/login/index.php') || /id="login"/i.test(html)) {
    return { connected: false, error: 'Сессия moodle2.petrsu.ru истекла — войдите заново.' };
  }

  const sesskey = extractSesskey(html);
  if (!sesskey) {
    return { connected: false, error: 'Не удалось получить sesskey от Moodle 2.' };
  }

  const nowSec = Math.floor(Date.now() / 1000);
  const twoWeeksAgo = nowSec - 14 * 86400;
  const twoMonthsAhead = nowSec + 60 * 86400;

  let courses = [];
  let assignments = [];

  try {
    const ajaxRes = await callMoodleAjax(jar, sesskey, [
      {
        index: 0,
        methodname: 'core_course_get_enrolled_courses_by_timeline_classification',
        args: {
          offset: 0,
          limit: 50,
          classification: 'all',
          sort: 'fullname',
          customfieldname: '',
          customfieldvalue: '',
        },
      },
      {
        index: 1,
        methodname: 'core_calendar_get_action_events_by_timesort',
        args: {
          limitnum: 40,
          timesortfrom: twoWeeksAgo,
          timesortto: twoMonthsAhead,
          limittononsuspendedevents: true,
        },
      },
    ]);

    if (Array.isArray(ajaxRes)) {
      const cBlock = ajaxRes[0];
      if (cBlock && !cBlock.error && Array.isArray(cBlock.data?.courses)) {
        courses = cBlock.data.courses.map((c) => ({
          id: c.id,
          name: c.fullname || c.shortname,
          category: c.coursecategory || null,
          progress: typeof c.progress === 'number' ? Math.round(c.progress) : null,
          url: c.viewurl || `${MOODLE2}/course/view.php?id=${c.id}`,
        }));
      }

      const eBlock = ajaxRes[1];
      if (eBlock && !eBlock.error && Array.isArray(eBlock.data?.events)) {
        assignments = eBlock.data.events.map((ev) => ({
          id: String(ev.id),
          name: ev.name || 'Задание',
          course: ev.course?.fullname || ev.course?.shortname || 'Курс Moodle',
          courseId: ev.course?.id || null,
          module: ev.modulename || 'assign',
          dueAt: (ev.timesort || ev.timestart || 0) * 1000,
          overdue: !!ev.overdue,
          actionLabel: ev.action?.name || 'Открыть',
          url: ev.action?.url || ev.url || `${MOODLE2}/my/`,
        }));
      }
    }
  } catch (e) {
    // Фолбэк на разбор ссылок курсов прямо из HTML, если AJAX-метод ограничен
    for (const m of html.matchAll(/href="(https:\/\/moodle2\.petrsu\.ru\/course\/view\.php\?id=(\d+))"[^>]*>([\s\S]{2,140}?)<\/a>/gi)) {
      const name = m[3].replace(/<[^>]+>/g, '').replace(/\s+/g, ' ').trim();
      if (name && !courses.some((c) => String(c.id) === m[2])) {
        courses.push({ id: Number(m[2]), name, category: null, progress: null, url: m[1] });
      }
    }
  }

  // Сортируем задания по ближайшему сроку
  assignments.sort((a, b) => (a.dueAt || Infinity) - (b.dueAt || Infinity));

  return {
    connected: true,
    source: 'moodle2.petrsu.ru',
    fetchedAt: Date.now(),
    courses,
    assignments,
  };
}

// ---------- Хранилище сессий Moodle 2 (в памяти процесса) ----------

const M_SESSIONS = (globalThis.__petrsuMoodle2Sessions ||= new Map());
const M_TTL = 1000 * 60 * 60 * 6;

export function saveMoodleSession(cookies, userName) {
  const sid = crypto.randomUUID();
  M_SESSIONS.set(sid, { cookies, userName: userName || null, createdAt: Date.now() });
  return sid;
}

export function getMoodleSession(sid) {
  if (!sid) return null;
  const s = M_SESSIONS.get(sid);
  if (!s || Date.now() - s.createdAt > M_TTL) {
    M_SESSIONS.delete(sid);
    return null;
  }
  return s;
}

export function dropMoodleSession(sid) {
  if (sid) M_SESSIONS.delete(sid);
}
