import Link from 'next/link';
import { LogoMark } from '../components/Icons';
import InstallSection from '../components/InstallSection';
import HeroPreview from '../components/HeroPreview';
import fallback from '../lib/fallback-data.json';
import { normalizeLesson } from '../lib/petrsu';

function heroLessons() {
  const days = fallback.schedule.numerator || [];
  for (const arr of days) {
    if (arr && arr.length && arr[0].date && arr[0].start_time) {
      return arr.slice(0, 4).map((raw) => {
        const l = normalizeLesson(raw);
        return {
          t: `${l.start_time}–${l.end_time}`,
          name: l.title,
          meta: [l.lecturer, l.type].filter(Boolean).join(' · '),
          room: l.classroom || '—',
        };
      });
    }
  }
  return [];
}

function weekLabelRu(w) {
  return w === 'numerator' ? 'Числитель' : 'Знаменатель';
}

const FAQ = [
  {
    q: 'Это официальное приложение ПетрГУ?',
    a: 'Нет. PetrSU.Widgets — независимый студенческий проект по образцу ITMO.Widgets. Он работает на открытом API расписания ПетрГУ, вашем личном входе в ИАИС и moodle2.petrsu.ru.',
  },
  {
    q: 'Как работает отслеживание новых заданий в Moodle 2?',
    a: 'Во вкладке «Зачётка → Moodle 2» вы входите в moodle2.petrsu.ru. Приложение забирает ваши активные курсы, прогресс и ближайшие задания с дедлайнами, а новые задания, добавленные преподавателем с прошлого визита, подсвечивает меткой «Новое».',
  },
  {
    q: 'Как подключить Агента и MCP-сервер?',
    a: 'В проекте лежат готовый stdio MCP-сервер (mcp/petrsu-mcp.mjs) и фоновый агент (agent/petrsu-agent.mjs). Конфиг для Claude Desktop, Cursor и Antigravity и живая песочница доступны на странице «Агент и MCP».',
  },
  {
    q: 'Безопасно ли входить через ИАИС и Moodle 2?',
    a: 'Пароли используются один раз в момент входа и нигде не сохраняются. На сервере в памяти хранятся только сессионные cookie на 6 часов, которые удаляются кнопкой «Выйти».',
  },
];

export default function Landing() {
  const lessons = heroLessons();
  const weekText = weekLabelRu(fallback.week);

  return (
    <div className="ts-landing">
      <nav className="ts-pill-nav-wrap" aria-label="Навигация">
        <div className="ts-pill-nav">
          <Link href="/" className="brand" style={{ color: '#fff' }}>
            <LogoMark size={24} />
            <span>
              PetrSU<span style={{ color: '#ff8a54' }}>.</span>Widgets
            </span>
          </Link>

          <div className="ts-pill-links">
            <a href="#showcase">Внутри</a>
            <a href="#mcp">Агент и MCP</a>
            <Link href="/app/map">Корпуса</Link>
            <Link href="/app/ideas">Идеи</Link>
          </div>

          <Link href="/app" className="ts-nav-cta">
            Открыть
          </Link>
        </div>
      </nav>

      <header className="ts-hero">
        <div className="ts-hero-inner">
          <span className="ts-hero-badge">Неофициальная экосистема для студентов ПетрГУ</span>
          <h1 className="ts-hero-h1">
            Расписание, Moodle 2 и кабинет ИАИС — без лишнего
          </h1>
          <p className="ts-hero-lead">
            Все 872 группы ПетрГУ, живой таймлайн пар с плавной синусоидой, чужое расписание
            друзей, новые задания из moodle2.petrsu.ru и собственный MCP-сервер.
          </p>

          <div className="ts-hero-actions">
            <Link href="/app" className="ts-btn-primary">
              Открыть приложение
            </Link>
            <Link href="/app/mcp" className="ts-cmd-pill mono">
              <span style={{ opacity: 0.6 }}>$</span> node mcp/petrsu-mcp.mjs
            </Link>
          </div>
        </div>

        <HeroPreview lessons={lessons} weekLabel={weekText} />
      </header>

      <section className="ts-section" id="showcase">
        <div className="ts-container stack-lg">
          <div className="stack-xs">
            <h2 className="ts-h2">Сделано для реальной учёбы</h2>
            <p className="ts-sub">
              Внутри — быстрый тёмный интерфейс с плавно бегущей синусоидой текущей пары, окнами в
              таймлайне, чистой зачёткой и заданиями Moodle 2.
            </p>
          </div>

          <div className="showcase-trio">
            <article className="tint-card tint-plum">
              <div>
                <h3 className="tint-title">Зачётка и Moodle 2</h3>
                <p className="tint-desc">
                  Оценки и текущий контроль из ИАИС без дублей кураторов + автоматическая проверка
                  новых заданий и дедлайнов в moodle2.petrsu.ru.
                </p>
              </div>
              <div className="tint-mock">
                <div className="tint-mock-row">
                  <span>Новое · Лабораторная №4</span>
                  <span style={{ color: '#8cb2ff', fontSize: 12 }}>Moodle 2</span>
                </div>
                <div className="tint-mock-row">
                  <span>Математический анализ</span>
                  <b className="mono">5</b>
                </div>
                <div className="tint-mock-row">
                  <span>Базы данных</span>
                  <b className="mono">зачёт</b>
                </div>
              </div>
            </article>

            <article className="tint-card tint-forest">
              <div>
                <h3 className="tint-title">Расписание и окна</h3>
                <p className="tint-desc">
                  Полоса недели с цветными точками пар, живая синусоида текущей пары, автоматический
                  расчёт окон, фильтр подгрупп и экспорт в .ics.
                </p>
              </div>
              <div className="tint-mock">
                <div className="tint-mock-row">
                  <span>08:00 · Лекция</span>
                  <span className="mono" style={{ color: '#8cb2ff' }}>341 ГК</span>
                </div>
                <div className="tint-mock-row">
                  <span>09:45 · Практика</span>
                  <span className="mono" style={{ color: '#f5b942' }}>250 ГК</span>
                </div>
                <div className="tint-mock-row">
                  <span style={{ color: 'rgba(255,255,255,0.55)' }}>Окно 1 ч 35 мин</span>
                  <span style={{ color: 'rgba(255,255,255,0.55)' }}>· · ·</span>
                </div>
              </div>
            </article>

            <article className="tint-card tint-navy">
              <div>
                <h3 className="tint-title">Чужое расписание</h3>
                <p className="tint-desc">
                  Сохраняйте группы друзей под их именами и переключайтесь между расписаниями в один
                  тап — видно, кто на паре, а у кого окно.
                </p>
              </div>
              <div className="tint-mock">
                <div className="tint-mock-row">
                  <span>Моё · 22107</span>
                  <span style={{ color: '#8cb2ff', fontSize: 12 }}>активно</span>
                </div>
                <div className="tint-mock-row">
                  <span>Волкова Мария · 22105</span>
                  <span style={{ color: 'rgba(255,255,255,0.55)', fontSize: 12 }}>окно</span>
                </div>
                <div className="tint-mock-row">
                  <span>Кузнецов Иван · 22201</span>
                  <span style={{ color: 'rgba(255,255,255,0.55)', fontSize: 12 }}>341 ГК</span>
                </div>
              </div>
            </article>
          </div>
        </div>
      </section>

      <section className="ts-section" id="mcp">
        <div className="ts-container">
          <div className="ts-dark-spotlight">
            <div className="stack-md">
              <span className="ts-spot-tag">MCP-сервер + фоновый Агент</span>
              <h2 className="ts-spot-h2">Подключите ПетрГУ к своему AI-ассистенту</h2>
              <p className="ts-spot-lead">
                Локальный MCP-сервер отдаёт Claude, Cursor и Antigravity расписание, текущую неделю,
                поиск групп, преподавателей и корпусов. А фоновый агент отслеживает изменения пар и
                отправляет уведомления на webhook.
              </p>
              <div className="row" style={{ gap: 10, flexWrap: 'wrap' }}>
                <Link href="/app/mcp" className="ts-btn-primary">
                  Открыть песочницу MCP
                </Link>
                <Link href="/app/schedule" className="ts-btn-ghost-dark">
                  Перейти к расписанию
                </Link>
              </div>
            </div>

            <div className="ts-spot-code">
              <div className="xsmall mono" style={{ color: 'rgba(255,255,255,0.5)', marginBottom: 10 }}>
                mcp_config.json
              </div>
              <pre className="mono">{`{
  "mcpServers": {
    "petrsu": {
      "command": "node",
      "args": ["mcp/petrsu-mcp.mjs"]
    }
  }
}`}</pre>
              <div className="ts-spot-tools">
                <span>get_schedule</span>
                <span>get_week</span>
                <span>search_groups</span>
                <span>search_lecturers</span>
                <span>get_buildings</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <InstallSection />

      <section className="ts-section" id="faq">
        <div className="ts-container stack-md">
          <h2 className="ts-h2">Частые вопросы</h2>
          <div className="faq-list">
            {FAQ.map((f) => (
              <details className="faq-item" key={f.q}>
                <summary>{f.q}</summary>
                <div className="faq-body">{f.a}</div>
              </details>
            ))}
          </div>
        </div>
      </section>

      <footer className="ts-footer">
        <div className="ts-container land-footer-grid">
          <div className="stack-xs">
            <span className="brand">
              <LogoMark size={24} />
              <span>
                PetrSU<span style={{ color: '#e25822' }}>.</span>Widgets
              </span>
            </span>
            <p className="xsmall muted" style={{ margin: 0, maxWidth: '46ch' }}>
              Неофициальное приложение для студентов ПетрГУ. Без рекламы и аналитики.
            </p>
          </div>
          <div className="footer-col">
            <b>Приложение</b>
            <Link href="/app">Сегодня</Link>
            <Link href="/app/schedule">Расписание</Link>
            <Link href="/app/profile">Зачётка и Moodle 2</Link>
            <Link href="/app/map">Корпуса</Link>
            <Link href="/app/mcp">Агент и MCP</Link>
          </div>
          <div className="footer-col">
            <b>Сервисы ПетрГУ</b>
            <a href="https://petrsu.ru" target="_blank" rel="noreferrer">petrsu.ru</a>
            <a href="https://student.petrsu.ru" target="_blank" rel="noreferrer">Цифровое пространство</a>
            <a href="https://moodle2.petrsu.ru/my/courses.php" target="_blank" rel="noreferrer">Moodle 2 ПетрГУ</a>
          </div>
        </div>
      </footer>
    </div>
  );
}
