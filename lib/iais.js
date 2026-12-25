// Реальная интеграция с Цифровым пространством ПетрГУ (student.petrsu.ru).
// Вход — через официальный Keycloak университета (auth.petrsu.ru, realm iias).
// Пароль используется один раз в момент запроса и нигде не сохраняется:
// на сервере остаются только сессионные cookie, полученные от ПетрГУ.

import fs from 'node:fs';
import path from 'node:path';

const STUDENT = 'https://student.petrsu.ru';
const AUTH_START = `${STUDENT}/auth?authclient=keycloak`;
const UA = 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 PetrSUWidgets/2.0 (edu assistant)';

// ---------- Cookie jar (минимальный, domain-scoped) ----------

class Jar {
  constructor() {
    this.cookies = new Map(); // name -> {value, domain}
  }
  absorb(url, res) {
    const list = typeof res.headers.getSetCookie === 'function' ? res.headers.getSetCookie() : [];
    let host = '';
    try {
      host = new URL(url).hostname;
    } catch (e) {
      return;
    }
    for (const raw of list) {
      const [pair] = raw.split(';');
      const idx = pair.indexOf('=');
      if (idx < 1) continue;
      const name = pair.slice(0, idx).trim();
      const value = pair.slice(idx + 1).trim();
      if (!name) continue;
      const existing = this.cookies.get(name);
      if (existing && existing.domain && existing.domain !== host && host.includes('petrsu.ru')) {
        this.cookies.set(name + '@' + host, { value, domain: host });
      } else {
        this.cookies.set(name, { value, domain: host });
      }
    }
  }
  header(url) {
    let host = '';
    try {
      host = new URL(url).hostname;
    } catch (e) {
      return '';
    }
    const parts = [];
    for (const [name, { value, domain }] of this.cookies.entries()) {
      if (!domain || host === domain || host.endsWith(domain) || domain.endsWith(host)) {
        const cleanName = name.includes('@') ? name.split('@')[0] : name;
        parts.push(`${cleanName}=${value}`);
      }
    }
    return parts.join('; ');
  }
  dump() {
    const out = {};
    for (const [name, { value, domain }] of this.cookies.entries()) out[name] = { value, domain };
    return out;
  }
  static load(data) {
    const jar = new Jar();
    if (data) for (const [name, { value, domain }] of Object.entries(data)) jar.cookies.set(name, { value, domain });
    return jar;
  }
}

async function req(jar, url, { method = 'GET', body, referer } = {}) {
  const headers = { 'User-Agent': UA, Accept: 'text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8' };
  const cookie = jar.header(url);
  if (cookie) headers.Cookie = cookie;
  if (referer) headers.Referer = referer;
  if (body) headers['Content-Type'] = 'application/x-www-form-urlencoded';
  const res = await fetch(url, { method, body, headers, redirect: 'manual', signal: AbortSignal.timeout(25000) });
  jar.absorb(url, res);
  return res;
}

async function followOnce(jar, res, referer) {
  const loc = res.headers.get('location');
  if (!loc) return null;
  const abs = new URL(loc, res.url || referer).toString();
  return req(jar, abs, { referer });
}

// ---------- Вход ----------

export async function loginIAIS(username, password) {
  const jar = new Jar();
  let res = await req(jar, AUTH_START);
  let hops = 0;
  while (res.status >= 300 && res.status < 400 && hops < 6) {
    res = await followOnce(jar, res, AUTH_START);
    if (!res) break;
    hops += 1;
  }
  const loginHtml = await res.text();

  const actionMatch =
    loginHtml.match(/id="kc-form-login"[^>]*action="([^"]+)"/) ||
    loginHtml.match(/<form[^>]*action="([^"]+)"[^>]*id="kc-form-login"/);
  if (!actionMatch) {
    return { ok: false, error: 'Не удалось найти форму входа на auth.petrsu.ru — возможно, изменилась страница входа ИАИС.' };
  }
  const action = actionMatch[1].replace(/&amp;/g, '&');
  const actionUrl = action.startsWith('http') ? action : `https://auth.petrsu.ru${action}`;

  const fields = {};
  for (const m of loginHtml.matchAll(/<input[^>]*name="([^"]+)"[^>]*value="([^"]*)"/g)) {
    if (!['username', 'password'].includes(m[1])) fields[m[1]] = m[2];
  }
  fields.username = username;
  fields.password = password;

  res = await req(jar, actionUrl, {
    method: 'POST',
    body: new URLSearchParams(fields).toString(),
    referer: res.url || 'https://auth.petrsu.ru/',
  });
  hops = 0;
  while (res.status >= 300 && res.status < 400 && hops < 8) {
    const next = await followOnce(jar, res, actionUrl);
    if (!next) break;
    res = next;
    hops += 1;
  }

  const finalUrl = res.url || '';
  const body = await res.text();

  if (finalUrl.includes('login-actions') || body.includes('kc-form-login')) {
    const fb =
      body.match(/kc-feedback-text[^>]*>\s*<[^>]*>([^<]{5,160})</) ||
      body.match(/kc-feedback-text[^>]*>([^<]{5,160})</);
    const msg = fb ? fb[1].trim() : 'Неправильное имя пользователя или пароль.';
    return { ok: false, error: msg, authError: true };
  }
  if (!finalUrl.startsWith(STUDENT)) {
    return { ok: false, error: 'Keycloak не вернул сессию Цифрового пространства. Попробуйте позже.' };
  }

  const profile = parseProfile(body);
  return { ok: true, cookies: jar.dump(), profile };
}

// Парсим имя и меню из главной страницы кабинета
function parseProfile(html) {
  const out = { name: null, menu: [] };
  const nameMatch =
    html.match(/class="[^"]*(?:user-name|profile-name|username|fio)[^"]*"[^>]*>\s*([^<]{4,80})</i) ||
    html.match(/Вы вошли как[:\s]*([^<]{4,80})</i) ||
    html.match(/class="[^"]*profile[^"]*"[^>]*>\s*([А-ЯЁA-Z][^<]{4,80})</);
  if (nameMatch) {
    const candidate = stripTags(nameMatch[1]);
    if (candidate && !/цифровое пространство|личный кабинет|петргу/i.test(candidate)) {
      out.name = candidate;
    }
  }

  const seen = new Set();
  for (const m of html.matchAll(/<a[^>]*href="(\/[a-zA-Z0-9_\-/?=&.]{2,120})"[^>]*>([\s\S]{0,120}?)<\/a>/g)) {
    const href = m[1];
    const text = stripTags(m[2]);
    if (!text || text.length > 60) continue;
    const key = href.split('?')[0] + '|' + text;
    if (seen.has(key)) continue;
    seen.add(key);
    out.menu.push({ href, text });
  }
  return out;
}

// ---------- Разделы Цифрового пространства (реальные пути) ----------

export const SECTIONS = {
  profile:       { path: '/profile/index',                    title: 'Общая информация' },
  recordbook:    { path: '/profile/recordbook',               title: 'Зачётная книжка' },
  sport:         { path: '/profile/sport',                    title: 'Баллы по физкультуре' },
  notifications: { path: '/profile/notification',             title: 'Уведомления' },
  scoresheet:    { path: '/profile-score-sheet-current/index', title: 'Текущий контроль' },
  moodle:        { path: '/profile-moodle/index',             title: 'Курсы Moodle' },
  grant:         { path: '/profile/grant',                    title: 'Стипендия' },
};

async function isAuthedPage(jar, url) {
  const res = await req(jar, url);
  const body = await res.text();
  if (body.includes('kc-form-login')) return { authed: false, body: '' };
  return { authed: true, body, finalUrl: res.url || url };
}

// ---------- Очистка HTML-оболочки (удаление сайдбаров, модалок, кураторов, навигации) ----------

// Удаляет сбалансированные теги <tag ...>...</tag>, совпадающие с предикатом
function stripBalancedTag(html, tagName, matchOpenTag) {
  const openRe = new RegExp(`<${tagName}\\b[^>]*>`, 'gi');
  const tagTokenRe = new RegExp(`<(\\/?)${tagName}\\b[^>]*>`, 'gi');
  let result = html;
  let safety = 0;

  while (safety++ < 80) {
    openRe.lastIndex = 0;
    let found = null;
    let m;
    while ((m = openRe.exec(result))) {
      if (!matchOpenTag || matchOpenTag(m[0])) {
        found = m;
        break;
      }
    }
    if (!found) break;

    const start = found.index;
    tagTokenRe.lastIndex = start + found[0].length;
    let depth = 1;
    let end = result.length;
    let tm;
    while ((tm = tagTokenRe.exec(result))) {
      if (tm[1] === '/') depth -= 1;
      else if (!tm[0].endsWith('/>')) depth += 1;
      if (depth === 0) {
        end = tm.index + tm[0].length;
        break;
      }
    }
    result = result.slice(0, start) + ' ' + result.slice(end);
  }
  return result;
}

// Извлекает содержимое основного контейнера (main / content-wrapper / #content), если он есть
function extractMainContainer(html) {
  const candidates = [
    { tag: 'main', pred: () => true },
    { tag: 'div', pred: (t) => /role\s*=\s*["']main["']/i.test(t) },
    { tag: 'section', pred: (t) => /\bclass\s*=\s*["'][^"']*\bcontent\b[^"']*["']/i.test(t) },
    { tag: 'div', pred: (t) => /\bid\s*=\s*["'](?:content|main-content|page-content|pjax-container)["']/i.test(t) },
    { tag: 'div', pred: (t) => /\bclass\s*=\s*["'][^"']*\b(?:content-wrapper|main-content|page-content|lk-content)\b[^"']*["']/i.test(t) },
  ];

  for (const { tag, pred } of candidates) {
    const openRe = new RegExp(`<${tag}\\b[^>]*>`, 'gi');
    const tokenRe = new RegExp(`<(\\/?)${tag}\\b[^>]*>`, 'gi');
    let m;
    while ((m = openRe.exec(html))) {
      if (!pred(m[0])) continue;
      const innerStart = m.index + m[0].length;
      tokenRe.lastIndex = innerStart;
      let depth = 1;
      let innerEnd = -1;
      let tm;
      while ((tm = tokenRe.exec(html))) {
        if (tm[1] === '/') depth -= 1;
        else if (!tm[0].endsWith('/>')) depth += 1;
        if (depth === 0) {
          innerEnd = tm.index;
          break;
        }
      }
      if (innerEnd > innerStart) {
        const inner = html.slice(innerStart, innerEnd);
        if (inner.length > 150) return inner;
      }
    }
  }
  return html;
}

const CHROME_ATTR_RE =
  /(?:class|id)\s*=\s*["'][^"']*(?:sidebar|main-sidebar|left-sidebar|control-sidebar|navbar|topbar|site-header|main-header|site-footer|main-footer|breadcrumb|modal|dropdown-menu|offcanvas|popover|tooltip|cookie|user-panel|nav-pills|nav-tabs|pagination|alert-cookie|feedback-widget|support-widget)[^"']*["']/i;

const CURATOR_ATTR_RE =
  /(?:class|id)\s*=\s*["'][^"']*(?:curator|curators|profile-sidebar|student-card|user-card|info-sidebar)[^"']*["']/i;

function cleanChrome(html, section) {
  let clean = html
    .replace(/<!--[\s\S]*?-->/g, '')
    .replace(/<script[\s\S]*?<\/script>/gi, '')
    .replace(/<style[\s\S]*?<\/style>/gi, '')
    .replace(/<noscript[\s\S]*?<\/noscript>/gi, '')
    .replace(/<svg[\s\S]*?<\/svg>/gi, '')
    .replace(/<template[\s\S]*?<\/template>/gi, '');

  // Удаляем семантическую навигацию и служебные области
  for (const tag of ['nav', 'header', 'footer', 'aside']) {
    clean = stripBalancedTag(clean, tag, null);
  }

  // Пробуем выделить основной контент страницы
  clean = extractMainContainer(clean);

  // Удаляем оставшиеся модалки, сайдбары, крошки и виджеты внутри контента
  for (const tag of ['div', 'section', 'ul']) {
    clean = stripBalancedTag(clean, tag, (open) => {
      if (CHROME_ATTR_RE.test(open)) return true;
      if (section !== 'profile' && CURATOR_ATTR_RE.test(open)) return true;
      return false;
    });
  }

  return clean;
}

// Заголовки служебных/повторяющихся блоков, которые не нужны на всех вкладках
const GLOBAL_NOISE_HEADING_RE =
  /^(?:навигация|меню|уведомления|сообщения|обратная связь|поддержка|поиск|фильтр|помощь|справка|цифровое пространство|личный кабинет|выход|войти|быстрые ссылки|мои ссылки|контакты техподдержки|техническая поддержка)$/i;

const NON_PROFILE_NOISE_HEADING_RE =
  /(?:куратор|наставник|информация о студенте|сведения о студенте|общая информация|личные данные|профиль студента|карточка студента)/i;

const STUDENT_CARD_KEYS_RE =
  /^(?:куратор|кураторы|фио куратора|телефон куратора|e-?mail куратора|почта куратора|кабинет куратора|наставник|студент|фио|институт|факультет|кафедра|группа|курс|направление|направление подготовки|профиль|форма обучения|основа обучения|статус|год поступления|зач[её]тная книжка №|№ зач[её]тной книжки)$/i;

function isCuratorOrCardTable(headers, rows, section) {
  if (section === 'profile') return false;
  const allText = [headers.join(' '), ...rows.map((r) => r.join(' '))].join(' ').toLowerCase();
  if (/\bкуратор/.test(allText) && rows.length <= 8) return true;
  // Если это таблица-карточка студента из 2 колонок, где все ключи — общие метаданные профиля
  if (headers.length === 2 && rows.length > 0 && rows.length <= 12) {
    const keys = [headers[0], ...rows.map((r) => r[0] || '')].filter(Boolean);
    const cardHits = keys.filter((k) => STUDENT_CARD_KEYS_RE.test(k.trim())).length;
    if (keys.length > 0 && cardHits / keys.length >= 0.6) return true;
  }
  return false;
}

function isCuratorOrCardKV(kv, section) {
  if (section === 'profile' || !kv.length) return false;
  const allText = kv.map((x) => `${x.k} ${x.v}`).join(' ').toLowerCase();
  if (/\bкуратор/.test(allText) && kv.length <= 8) return true;
  const cardHits = kv.filter((x) => STUDENT_CARD_KEYS_RE.test(x.k.trim())).length;
  if (cardHits / kv.length >= 0.6) return true;
  return false;
}

// ---------- Универсальный разбор страницы ИАИС (без дублей) ----------

export function parseDocument(html, section = 'profile') {
  const clean = cleanChrome(html, section);

  const titleRaw =
    clean.match(/<h1[^>]*>([\s\S]{2,160}?)<\/h1>/i)?.[1] ||
    html.match(/<title>([^<]{2,160})<\/title>/i)?.[1] ||
    null;

  // Разрезаем очищенный контент по заголовкам h1-h4
  const parts = [];
  let lastIdx = 0;
  const re = /<h([1-4])[^>]*>([\s\S]*?)<\/h\1>/gi;
  let m;
  while ((m = re.exec(clean))) {
    parts.push({ html: clean.slice(lastIdx, m.index), heading: null });
    parts.push({ html: '', heading: stripTags(m[2]) });
    lastIdx = m.index + m[0].length;
  }
  parts.push({ html: clean.slice(lastIdx), heading: null });

  // Склеиваем заголовок со следующим за ним фрагментом HTML
  const sections = [];
  let currentHeading = null;
  for (const part of parts) {
    if (part.heading !== null) {
      currentHeading = part.heading;
    } else if (part.html.trim()) {
      sections.push({ heading: currentHeading, html: part.html });
      currentHeading = null;
    }
  }

  const seenTables = new Set();
  const seenKV = new Set();
  const blocks = [];

  for (const sec of sections) {
    const rawHeading = sec.heading && sec.heading.trim() ? sec.heading.trim() : null;
    const isNoiseHeading =
      rawHeading &&
      (GLOBAL_NOISE_HEADING_RE.test(rawHeading) ||
        (section !== 'profile' && NON_PROFILE_NOISE_HEADING_RE.test(rawHeading)));

    const { tables, kv } = extractTablesAndKV(sec.html, section, seenTables, seenKV);

    if (!tables.length && !kv.length) continue;

    // Не дублируем главный заголовок страницы и не показываем служебные/кураторские заголовки
    const cleanHeading =
      isNoiseHeading || (rawHeading && titleRaw && rawHeading.toLowerCase() === stripTags(titleRaw).toLowerCase())
        ? null
        : rawHeading;

    blocks.push({ heading: cleanHeading, tables, kv });
  }

  return { title: titleRaw ? stripTags(titleRaw) : null, blocks };
}

function extractTablesAndKV(html, section, seenTables, seenKV) {
  const tables = [];
  const kv = [];

  for (const tm of html.matchAll(/<table\b([^>]*)>([\s\S]*?)<\/table>/gi)) {
    const attrs = tm[1] || '';
    const tableInner = tm[2];
    const trs = [...tableInner.matchAll(/<tr[^>]*>([\s\S]*?)<\/tr>/gi)].map((x) => x[1]);
    if (!trs.length) continue;

    // Проверяем, является ли таблица Yii2 DetailView (каждая строка: <th>Ключ</th><td>Значение</td>)
    const isDetailView =
      /detail-view/i.test(attrs) ||
      trs.every((tr) => {
        const ths = tr.match(/<th\b/gi) || [];
        const tds = tr.match(/<td\b/gi) || [];
        return ths.length === 1 && tds.length === 1;
      });

    if (isDetailView) {
      const pairs = [];
      for (const tr of trs) {
        const cells = [...tr.matchAll(/<t[dh][^>]*>([\s\S]*?)<\/t[dh]>/gi)].map((c) => stripTags(c[1]));
        if (cells.length === 2 && cells[0] && cells[0].length <= 80) {
          pairs.push({ k: cells[0], v: cells[1] || '—' });
        }
      }
      if (pairs.length && !isCuratorOrCardKV(pairs, section)) {
        for (const p of pairs) {
          const fp = `${p.k.toLowerCase()}|${p.v.toLowerCase()}`;
          if (!seenKV.has(fp)) {
            seenKV.add(fp);
            kv.push(p);
          }
        }
      }
      continue;
    }

    const rows = trs
      .map((tr) => [...tr.matchAll(/<t[dh][^>]*>([\s\S]*?)<\/t[dh]>/gi)].map((c) => stripTags(c[1])))
      .filter((cells) => cells.length && cells.some((c) => c.length));
    if (!rows.length) continue;

    const headers = rows[0];
    const body = rows.slice(1).filter((r) => r.length && r.some((c) => c));
    if (!headers.length) continue;
    if (!body.length && headers.length < 2) continue;

    if (isCuratorOrCardTable(headers, body, section)) continue;

    // Если это простая 2-колоночная таблица вида «Параметр / Значение» без осмысленной шапки-таблицы,
    // преобразуем её ТОЛЬКО в KV (не дублируя в tables!)
    const isPureKVTable =
      headers.length === 2 &&
      body.length > 0 &&
      body.every((r) => r.length === 2 && r[0] && r[0].length <= 60) &&
      (!headers[0] || /^(?:параметр|поле|название|свойство|показатель|характеристика)$/i.test(headers[0]));

    if (isPureKVTable) {
      const pairs = body.map(([k, v]) => ({ k, v: v || '—' }));
      if (!isCuratorOrCardKV(pairs, section)) {
        for (const p of pairs) {
          const fp = `${p.k.toLowerCase()}|${p.v.toLowerCase()}`;
          if (!seenKV.has(fp)) {
            seenKV.add(fp);
            kv.push(p);
          }
        }
      }
      continue;
    }

    // Дедупликация строк внутри таблицы и самой таблицы на странице
    const uniqueRows = [];
    const rowSeen = new Set();
    for (const r of body) {
      const rKey = r.join('|').toLowerCase();
      if (!rowSeen.has(rKey)) {
        rowSeen.add(rKey);
        uniqueRows.push(r);
      }
    }

    const tableFp = JSON.stringify({ h: headers, r: uniqueRows }).toLowerCase();
    if (seenTables.has(tableFp)) continue;
    seenTables.add(tableFp);

    tables.push({ headers, rows: uniqueRows });
  }

  // Также извлекаем <dl><dt>...</dt><dd>...</dd></dl>
  const dlPairs = [];
  for (const dm of html.matchAll(/<dt[^>]*>([\s\S]*?)<\/dt>\s*<dd[^>]*>([\s\S]*?)<\/dd>/gi)) {
    const k = stripTags(dm[1]);
    const v = stripTags(dm[2]);
    if (k && k.length <= 70) dlPairs.push({ k, v: v || '—' });
  }
  if (dlPairs.length && !isCuratorOrCardKV(dlPairs, section)) {
    for (const p of dlPairs) {
      const fp = `${p.k.toLowerCase()}|${p.v.toLowerCase()}`;
      if (!seenKV.has(fp)) {
        seenKV.add(fp);
        kv.push(p);
      }
    }
  }

  return { tables, kv };
}

// ---------- Загрузка раздела ----------

export async function fetchSection(sessionCookies, name) {
  const jar = Jar.load(sessionCookies);
  const sec = SECTIONS[name];
  if (!sec) return { connected: false, error: 'Неизвестный раздел' };

  const page = await isAuthedPage(jar, STUDENT + sec.path);
  if (!page.authed) {
    return { connected: false, error: 'Сессия ИАИС истекла — войдите заново.' };
  }

  const doc = parseDocument(page.body, name);
  const result = {
    connected: true,
    section: name,
    title: sec.title,
    source: sec.path,
    fetchedAt: Date.now(),
    doc,
  };

  if (name === 'recordbook') {
    const grades = parseGradeTables(cleanChrome(page.body, 'recordbook'));
    if (grades.rows.length) result.grades = grades;
  }

  if (name === 'sport') {
    const sport = parseSportSummary(page.body);
    if (sport) result.sport = sport;
  }

  if (name === 'notifications') {
    result.notifications = parseNotifications(page.body);
  }

  result.updatedCookies = jar.dump();
  return result;
}

// Курсы Moodle из раздела «Курсы Moodle» Цифрового пространства
function extractMoodleCourses(doc) {
  const out = [];
  for (const b of doc.blocks) {
    for (const t of b.tables) {
      for (const r of t.rows) {
        const name = r.find((c) => c && c.length > 2 && !/^\d+$/.test(c) && !/^подробнее|перейти|открыть$/i.test(c));
        if (name) out.push({ name, detail: null });
      }
    }
  }
  const seen = new Set();
  return out.filter((c) => (seen.has(c.name) ? false : (seen.add(c.name), true)));
}

// Попытка единого входа в Moodle через Keycloak (сессия ИАИС ещё жива)
async function tryMoodleSSO(jar) {
  const MOODLE = 'https://moodle.petrsu.ru';
  const note = (ok, message, extra = {}) => ({ attempted: true, ok, message, ...extra });

  let res;
  try {
    res = await req(jar, MOODLE + '/login/index.php');
  } catch (e) {
    return note(false, 'Moodle недоступен со стороны сервера — попробуйте позже.');
  }
  let body = await res.text();
  const url = res.url || MOODLE + '/login/index.php';

  const loggedIn = /\blogout\b|выйти/i.test(body) && !/loginform|kc-form-login/i.test(body);
  if (loggedIn) {
    const grades = await fetchMoodleGrades(jar, MOODLE);
    return note(true, 'Вход в Moodle выполнен по единой записи (SSO).', grades);
  }

  const ssoHref =
    body.match(/href="([^"]*(?:keycloak|idp|sso|authclient)[^"]*)"/i)?.[1] ||
    body.match(/href="(https?:\/\/auth\.petrsu\.ru[^"]*)"/i)?.[1];
  if (!ssoHref) {
    return note(false, 'Moodle не принял сессию автоматически. Показан список курсов из Цифрового пространства.');
  }

  try {
    let url2 = ssoHref.startsWith('http') ? ssoHref : new URL(ssoHref, MOODLE).toString();
    let res2 = await req(jar, url2, { referer: url });
    let hops = 0;
    while (res2.status >= 300 && res2.status < 400 && hops < 10) {
      const loc = res2.headers.get('location');
      if (!loc) break;
      url2 = new URL(loc, res2.url || url2).toString();
      res2 = await req(jar, url2, { referer: url2 });
      hops += 1;
    }
    const body2 = await res2.text();
    const auto = body2.match(/<form[^>]*action="([^"]+)"[^>]*>/i);
    if (res2.status === 200 && auto && /javascript|auto/i.test(body2.slice(0, 2000))) {
      const action = auto[1].replace(/&amp;/g, '&');
      const fields = {};
      for (const fm of body2.matchAll(/<input[^>]*name="([^"]+)"[^>]*value="([^"]*)"/g)) {
        fields[fm[1]] = fm[2].replace(/&quot;/g, '"').replace(/&amp;/g, '&');
      }
      const postUrl = action.startsWith('http') ? action : new URL(action, res2.url || url2).toString();
      res2 = await req(jar, postUrl, { method: 'POST', body: new URLSearchParams(fields).toString(), referer: res2.url || url2 });
      let h2 = 0;
      while (res2.status >= 300 && res2.status < 400 && h2 < 10) {
        const loc = res2.headers.get('location');
        if (!loc) break;
        const next = new URL(loc, res2.url || postUrl).toString();
        res2 = await req(jar, next, { referer: postUrl });
        h2 += 1;
      }
    }

    const dash = await req(jar, MOODLE + '/my/');
    const dashBody = await dash.text();
    const okNow = /\blogout\b/i.test(dashBody) || /мои курсы/i.test(dashBody);
    if (!okNow) {
      return note(false, 'Автоматический вход в Moodle не сработал. Показаны курсы из Цифрового пространства.');
    }
    const grades = await fetchMoodleGrades(jar, MOODLE);
    return note(true, 'Вход в Moodle выполнен по единой записи (SSO).', grades);
  } catch (e) {
    return note(false, 'Вход в Moodle не удался: ' + (e.message || 'ошибка сети'));
  }
}

async function fetchMoodleGrades(jar, MOODLE) {
  const out = {};
  for (const [label, path] of [
    ['courses', '/my/'],
    ['grades', '/grade/report/overview/index.php'],
    ['gradesUser', '/grade/report/user/index.php'],
  ]) {
    try {
      const res = await req(jar, MOODLE + path);
      const body = await res.text();
      if (body.includes('loginform') || body.includes('kc-form-login')) continue;
      const doc = parseDocument(body, 'moodle');
      if (doc.blocks.length) out[label] = doc;
    } catch (e) {}
  }
  return out;
}

// Универсальный парсер таблиц оценок (зачётка)
function parseGradeTables(html) {
  const rows = [];
  // Ищем таблицы и возможный заголовок семестра прямо перед таблицей
  const tokenRe = /(<h[2-4][^>]*>[\s\S]*?<\/h[2-4]>|<table[\s\S]*?<\/table>)/gi;
  let lastHeading = null;
  let m;

  while ((m = tokenRe.exec(html))) {
    const chunk = m[0];
    if (/^<h[2-4]/i.test(chunk)) {
      const h = stripTags(chunk);
      if (/семестр|курс|\d{4}/i.test(h)) lastHeading = h;
      continue;
    }

    const trs = [...chunk.matchAll(/<tr[^>]*>([\s\S]*?)<\/tr>/gi)].map((x) => x[1]);
    if (trs.length < 2) continue;
    const headerCells = trs[0].match(/<t[hd][^>]*>([\s\S]*?)<\/t[hd]>/gi) || [];
    const headers = headerCells.map((c) => stripTags(c).toLowerCase());
    const hasGradeCol = headers.some((h) => /оценк|балл|итог|результат/.test(h));
    const hasSubjCol = headers.some((h) => /дисциплин|предмет|курс|наименован/.test(h));
    if (!hasGradeCol || !hasSubjCol) continue;

    const colIdx = (re) => headers.findIndex((h) => re.test(h));
    const iSubj = colIdx(/дисциплин|предмет|наименован/);
    const iGrade = colIdx(/оценк|балл|итог|результат/);
    const iKind = colIdx(/форма|вид (контроля|аттестац)|тип/);
    const iSem = colIdx(/семестр|сем\./);
    const iTeacher = colIdx(/преподават|препод\./);
    const iDate = colIdx(/дата/);
    const iHours = colIdx(/час|з\.?е\.?|кредит/i);

    for (const tr of trs.slice(1)) {
      const cells = [...tr.matchAll(/<td[^>]*>([\s\S]*?)<\/td>/gi)].map((c) => stripTags(c[1]));
      if (!cells.length) continue;
      const subject = iSubj >= 0 ? (cells[iSubj] || '').trim() : '';
      const gradeRaw = iGrade >= 0 ? (cells[iGrade] || '').trim() : '';
      if (!subject && !gradeRaw) continue;
      const g = gradeRaw.replace(/\s+/g, ' ');
      let kind = iKind >= 0 ? (cells[iKind] || '').trim().toLowerCase() : '';
      if (!kind) kind = /зач[её]т/.test(g) ? 'зачёт' : 'экзамен';
      const isPass = /зач[её]т|незач[её]т|зачтено/i.test(g);
      const numeric = parseInt(g, 10);
      const semVal = iSem >= 0 ? (cells[iSem] || '').trim() : lastHeading || undefined;
      rows.push({
        subject,
        grade: isPass ? (/незач/i.test(g) ? 'не зачёт' : 'зачёт') : isNaN(numeric) ? g || '—' : numeric,
        kind,
        semester: semVal || undefined,
        teacher: iTeacher >= 0 ? (cells[iTeacher] || '').trim() || undefined : undefined,
        date: iDate >= 0 ? (cells[iDate] || '').trim() || undefined : undefined,
        hours: iHours >= 0 ? (cells[iHours] || '').trim() || undefined : undefined,
      });
    }
  }

  const seen = new Set();
  const clean = rows.filter((r) => {
    const key = (r.subject + '|' + r.grade + '|' + (r.semester || '')).toLowerCase();
    if (seen.has(key) || (!r.subject && r.grade === '—')) return false;
    seen.add(key);
    return true;
  });
  return { rows: clean, count: clean.length };
}

// Парсер баллов по физкультуре (student.petrsu.ru/profile/sport)
function parseSportSummary(html) {
  const text = stripTags(html);
  const grab = (re) => {
    const m = text.match(re);
    return m ? parseInt(m[1], 10) : null;
  };
  const normatives = grab(/Нормативы\s*:\s*(\d+)/i);
  const hikes = grab(/Походы\s*:\s*(\d+)/i);
  const extra = grab(/Дополнительные\s+занятия\s*:\s*(\d+)/i);
  const other = grab(/Прочая\s+активность\s*:\s*(\d+)/i);
  const totalMatch = grab(/Всего\s*:\s*(\d+)/i);

  if (normatives === null && hikes === null && extra === null && other === null && totalMatch === null) {
    return null;
  }
  const n = normatives ?? 0;
  const h = hikes ?? 0;
  const e = extra ?? 0;
  const o = other ?? 0;
  const total = totalMatch ?? (n + h + e + o);
  return { normatives: n, hikes: h, extra: e, other: o, total, target: 54 };
}

// Парсер уведомлений (student.petrsu.ru/profile/notification) — предмет/заголовок, дата и текст
function cleanNotifText(s) {
  return String(s || '')
    .replace(/^[\s,.;:·\-–—•/\\|]+/, '')
    .replace(/\s+,\s*/g, ', ')
    .replace(/\s{2,}/g, ' ')
    .trim();
}

function parseNotifications(html) {
  const clean = cleanChrome(html, 'notifications');
  const items = [];
  const seen = new Set();

  for (const tm of clean.matchAll(/<table[\s\S]*?<\/table>/gi)) {
    for (const tr of tm[0].matchAll(/<tr[^>]*>([\s\S]*?)<\/tr>/gi)) {
      const rawCells = [...tr[1].matchAll(/<t[dh][^>]*>([\s\S]*?)<\/t[dh]>/gi)].map((c) => c[1]);
      const cells = rawCells.map((c) => stripTags(c)).filter(Boolean);
      if (!cells.length) continue;
      if (cells.every((c) => /^(дата|сообщение|уведомление|предмет|дисциплина|тема|статус|№)$/i.test(c))) continue;
      const date = cells.find((c) => /\d{2}\.\d{2}\.\d{2,4}/.test(c)) || '';
      const rest = cells.filter((c) => c !== date);
      if (!rest.length) continue;
      let subject = '';
      let text = '';
      if (rest.length >= 2) {
        subject = cleanNotifText(rest[0]);
        text = cleanNotifText(rest.slice(1).join(' · '));
      } else {
        const bold = rawCells.join(' ').match(/<(?:b|strong|h[3-6]|a)[^>]*>([\s\S]{3,140}?)<\/(?:b|strong|h[3-6]|a)>/i);
        const bt = bold ? cleanNotifText(stripTags(bold[1])) : '';
        if (bt.length >= 3 && bt !== cleanNotifText(rest[0])) {
          subject = bt;
          text = cleanNotifText(rest[0].replace(bt, '')) || cleanNotifText(rest[0]);
        } else {
          text = cleanNotifText(rest[0]);
        }
      }
      if ((subject + text).length < 4 || /куратор/i.test(subject + text)) continue;
      const fp = (date + '|' + subject + '|' + text).toLowerCase();
      if (seen.add(fp)) items.push({ subject, date, text });
    }
  }

  if (!items.length) {
    for (const m of clean.matchAll(/<(?:div|li|article)[^>]*class="[^"]*(?:alert|notification|list-group-item|panel|card|message)[^"]*"[^>]*>([\s\S]{10,1600}?)<\/(?:div|li|article)>/gi)) {
      const chunk = m[1];
      const txt = stripTags(chunk);
      if (txt.length < 6 || /куратор|навигация|меню/i.test(txt)) continue;
      const dateMatch = txt.match(/\d{2}\.\d{2}\.\d{2,4}(?:\s+\d{2}:\d{2})?/);
      const date = dateMatch ? dateMatch[0] : '';
      const hMatch = chunk.match(/<(?:h[2-6]|b|strong)[^>]*>([\s\S]{3,140}?)<\/(?:h[2-6]|b|strong)>/i);
      const subject = hMatch ? stripTags(hMatch[1]) : '';
      let body = date ? txt.replace(date, '') : txt;
      if (subject && body.length > subject.length + 4) body = body.replace(subject, '');
      body = body.replace(/^[\s·:\-–]+/, '').trim() || txt;
      const fp = (date + '|' + subject + '|' + body).toLowerCase();
      if (body.length >= 4 && seen.add(fp)) items.push({ subject, date, text: body });
    }
  }

  return items.slice(0, 60);
}

function stripTags(s) {
  return String(s || '')
    .replace(/<script[\s\S]*?<\/script>/gi, '')
    .replace(/<style[\s\S]*?<\/style>/gi, '')
    .replace(/<[^>]+>/g, ' ')
    .replace(/&nbsp;/g, ' ')
    .replace(/&amp;/g, '&')
    .replace(/&quot;/g, '"')
    .replace(/&#039;/g, "'")
    .replace(/&laquo;/g, '«')
    .replace(/&raquo;/g, '»')
    .replace(/\s+/g, ' ')
    .trim();
}

// ---------- Постоянное хранилище сессий (память + диск, 30 дней) ----------

const SESSION_FILE = path.join(process.cwd(), '.petrsu-sessions.json');
const TTL = 1000 * 60 * 60 * 24 * 30; // 30 дней (скользящий)

function loadSessionsFromDisk() {
  const map = new Map();
  try {
    if (fs.existsSync(SESSION_FILE)) {
      const parsed = JSON.parse(fs.readFileSync(SESSION_FILE, 'utf8'));
      const now = Date.now();
      for (const [k, v] of Object.entries(parsed || {})) {
        if (v && now - (v.updatedAt || v.createdAt || 0) <= TTL) map.set(k, v);
      }
    }
  } catch {}
  return map;
}

function flushSessionsToDisk(map) {
  try {
    fs.writeFileSync(SESSION_FILE, JSON.stringify(Object.fromEntries(map.entries())), 'utf8');
  } catch {}
}

const SESSIONS = (globalThis.__petrsuSessions ||= loadSessionsFromDisk());

export function saveSession(cookies, profile) {
  const sid = crypto.randomUUID();
  SESSIONS.set(sid, { cookies, profile, createdAt: Date.now(), updatedAt: Date.now() });
  cleanup();
  flushSessionsToDisk(SESSIONS);
  return sid;
}

export function getSession(sid) {
  if (!sid) return null;
  let s = SESSIONS.get(sid);
  if (!s) {
    // Повторная подгрузка с диска (на случай нового воркера Next.js)
    const disk = loadSessionsFromDisk();
    s = disk.get(sid);
    if (s) SESSIONS.set(sid, s);
  }
  if (!s || Date.now() - (s.updatedAt || s.createdAt) > TTL) {
    SESSIONS.delete(sid);
    return null;
  }
  s.updatedAt = Date.now();
  return s;
}

export function updateSessionCookies(sid, cookies) {
  const s = SESSIONS.get(sid);
  if (!s || !cookies) return;
  s.cookies = cookies;
  s.updatedAt = Date.now();
  flushSessionsToDisk(SESSIONS);
}

export function dropSession(sid) {
  if (sid) {
    SESSIONS.delete(sid);
    flushSessionsToDisk(SESSIONS);
  }
}

function cleanup() {
  const now = Date.now();
  for (const [k, v] of SESSIONS.entries()) if (now - (v.updatedAt || v.createdAt) > TTL) SESSIONS.delete(k);
}

// Защита от перебора: не более 5 попыток входа за 10 минут на IP
const ATTEMPTS = (globalThis.__petrsuLoginAttempts ||= new Map());
export function loginAllowed(ip) {
  const now = Date.now();
  const arr = (ATTEMPTS.get(ip) || []).filter((t) => now - t < 10 * 60 * 1000);
  if (arr.length >= 5) return false;
  arr.push(now);
  ATTEMPTS.set(ip, arr);
  return true;
}
