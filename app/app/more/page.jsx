'use client';

import Link from 'next/link';
import { useIAIS } from '../../../lib/hooks';
import { IcoMap, IcoProfile, IcoChat, IcoGear, IcoMore } from '../../../components/Icons';

const LINKS = [
  { href: '/app/profile', Ico: IcoProfile, name: 'Кабинет ИАИС', sub: 'Зачётка, текущий контроль, физкультура, Moodle' },
  { href: '/app/mcp', Ico: IcoMore, name: 'Агент и MCP-сервер', sub: 'Интеграция с Claude, Cursor, Antigravity и CLI' },
  { href: '/app/map', Ico: IcoMap, name: 'Карта ГК и корпуса', sub: 'Схема этажей пр. Ленина, 33 и адреса корпусов' },
  { href: '/app/teachers', Ico: IcoChat, name: 'Преподаватели и отзывы', sub: 'Поиск по ФИО и анонимные отзывы' },
  { href: '/app/ideas', Ico: IcoMore, name: 'Идеи и баги', sub: 'Предложить функцию или проголосовать' },
  { href: '/app/settings', Ico: IcoGear, name: 'Настройки', sub: 'Группа, подгруппа, тема, сессия ИАИС' },
];

const SERVICES = [
  { href: 'https://t.me/petrsuwidgets', name: 'Telegram-канал проекта', sub: 't.me/petrsuwidgets — обновления и новости' },
  { href: 'https://petrsu.ru', name: 'petrsu.ru', sub: 'Официальный сайт университета' },
  { href: 'https://student.petrsu.ru', name: 'Цифровое пространство', sub: 'Личный кабинет студента ПетрГУ' },
  { href: 'https://moodle.petrsu.ru', name: 'Moodle ПетрГУ', sub: 'Электронные курсы и задания' },
  { href: 'https://petrsu.ru/schedule/index', name: 'Расписание ПетрГУ', sub: 'Официальный источник данных' },
];

export default function MorePage() {
  const [iais] = useIAIS();
  return (
    <div className="page stack-md">
      <header>
        <h1 className="page-title">Ещё</h1>
      </header>

      <div className="card card-list">
        {LINKS.map((l) => (
          <Link href={l.href} key={l.href} className="list-row">
            <span className="tile-ico tile-ico-sm">
              <l.Ico />
            </span>
            <span style={{ flex: 1, minWidth: 0 }}>
              <span className="row-title" style={{ display: 'block' }}>{l.name}</span>
              <span className="muted xsmall">{l.sub}</span>
            </span>
            {l.href === '/app/profile' && iais.connected && (
              <span className="pill success">активен</span>
            )}
          </Link>
        ))}
      </div>

      <section className="stack-sm">
        <h2 className="section-title" style={{ margin: 0 }}>Сервисы ПетрГУ</h2>
        <div className="card card-list">
          {SERVICES.map((l) => (
            <a href={l.href} target="_blank" rel="noreferrer" key={l.href} className="list-row">
              <span style={{ flex: 1, minWidth: 0 }}>
                <span className="row-title" style={{ display: 'block' }}>{l.name}</span>
                <span className="muted xsmall">{l.sub}</span>
              </span>
              <span className="muted small" aria-hidden="true">↗</span>
            </a>
          ))}
        </div>
      </section>

      <div className="card">
        <div className="small" style={{ fontWeight: 600 }}>PetrSU.Widgets</div>
        <p className="hint" style={{ marginTop: 4 }}>
          Неофициальное веб-приложение, PWA, агент и MCP-сервер для студентов ПетрГУ.{' '}
          <Link href="/" className="link-subtle">На главную страницу</Link>
        </p>
      </div>
    </div>
  );
}
