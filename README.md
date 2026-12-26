<div align="center">

<h1>PetrSU.Widgets</h1>

<p>
  <strong>Неофициальное открытое приложение, виджеты на рабочий стол Android, веб-клиент и MCP-сервер для студентов ПетрГУ.</strong>
</p>

<p>
  <a href="https://wasy.is-a.dev/PetrSU.Widgets/"><strong>Сайт проекта</strong></a>
  &nbsp;·&nbsp;
  <a href="https://github.com/Wasyliy/PetrSU.Widgets/releases"><strong>Скачать APK</strong></a>
  &nbsp;·&nbsp;
  <a href="#mcp-и-агент"><strong>Агент и MCP</strong></a>
  &nbsp;·&nbsp;
  <a href="./LICENSE"><strong>MIT License</strong></a>
</p>

<p>
  <img src="https://img.shields.io/badge/Android-8.0%2B-181A20?style=flat-square&logo=android&logoColor=8CB2FF" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-181A20?style=flat-square&logo=kotlin&logoColor=B794F6" alt="Kotlin Compose" />
  <img src="https://img.shields.io/badge/Web-Next.js%2015%20PWA-181A20?style=flat-square&logo=nextdotjs&logoColor=FFFFFF" alt="Next.js 15" />
  <img src="https://img.shields.io/badge/MCP-JSON--RPC%202.0-181A20?style=flat-square" alt="MCP" />
  <img src="https://img.shields.io/badge/License-MIT-181A20?style=flat-square" alt="MIT" />
</p>

</div>

---

Вдохновлено проектом [ITMO.Widgets](https://github.com/alllexey-dev/ITMO.Widgets). Собрано для студентов Петрозаводского государственного университета: без рекламы, аналитики и сбора личных данных.

## Скриншоты

<table>
  <tr>
    <td align="center"><img src="./docs/screenshots/screen-today.png" width="200" alt="Экран Сегодня" /><br /><sub><b>Сегодня</b></sub></td>
    <td align="center"><img src="./docs/screenshots/screen-schedule.png" width="200" alt="Расписание по неделям" /><br /><sub><b>Пары</b></sub></td>
    <td align="center"><img src="./docs/screenshots/screen-iais.png" width="200" alt="ИАИС и Карта ГК" /><br /><sub><b>ИАИС и Карта ГК</b></sub></td>
    <td align="center"><img src="./docs/screenshots/screen-settings.png" width="200" alt="Настройки и сервисы" /><br /><sub><b>Настройки</b></sub></td>
  </tr>
</table>

## Что внутри

| Модуль | Описание |
| --- | --- |
| **Виджеты на рабочий стол** | Два нативных виджета Android: «Ближайшая пара» (4×2) и «Пары на сегодня» (4×3). Конструктор с режимами «Жидкое стекло», «Сплошной», «Прозрачный», «Градиент», прозрачностью 0–100%, скруглением и ФИО преподавателя. |
| **Расписание и подгруппы** | Все 872 группы ПетрГУ, листание на будущие недели вперёд с реальными датами, плавно движущаяся синусоида текущей пары, выбор подгруппы отдельно для каждого предмета и экспорт `.ics`. |
| **Заметки и дедлайны** | Заметки на любую будущую пару с цветовым выделением (`Дедлайн`, `Контрольная`, `Важно`), красным индикатором в полосе недели и выводом прямо на виджет. |
| **Устойчивость к VPN** | Многоуровневая загрузка расписания: прямой сокет в обход VPN (`NET_CAPABILITY_NOT_VPN`) + зеркало на GitHub Pages / GitHub Raw + офлайн-кэш. |
| **Кабинет ИАИС и карта ГК** | Вход через официальный Keycloak / Google внутри приложения с сохранением сессии. Экран физкультуры (кольцо прогресса с порогом 54 балла), уведомления с предметами, зачётка и интерактивная карта Главного корпуса (2 и −1 этажи с маршрутом А → Б). |
| **Сообщество** | Отзывы о преподавателях с автоподстановкой ФИО по фамилии и встроенным фильтром мата и оскорблений, а также лента объявлений. |
| **Статистика и челленджи** | Часы учёбы и окна в неделю, ранние подъёмы к 08:00, частые аудитории, трекер посещаемости, глобальные и собственные настраиваемые челленджи. |
| **Темы и цвета** | 8 тем приложения (`Графит`, `Стекло`, `Карелия`, `Полночь`, `Янтарь`, `Гранит`, `AMOLED`, `Бумага`), отключаемый новогодний снег и выбор цвета отдельно для лекций, практик, лабораторных и экзаменов. |

## Архитектура репозитория

```text
PetrSU.Widgets/
├── android/               # Нативное Android-приложение (Kotlin, Jetpack Compose, Material 3, AppWidgets)
├── app/                   # Веб-приложение и API-маршруты (Next.js 15 App Router)
├── components/            # UI-компоненты веб-версии
├── lib/                   # Парсеры расписания, ИАИС и Moodle 2
├── mcp/petrsu-mcp.mjs     # Локальный MCP-сервер (JSON-RPC 2.0 over stdio)
├── agent/petrsu-agent.mjs # Фоновый CLI-агент для мониторинга расписания
└── docs/                  # Статический сайт (GitHub Pages) и зеркало API
```

## Быстрый старт

### Android APK

Скачайте готовый подписанный `.apk` из раздела [Releases](https://github.com/Wasyliy/PetrSU.Widgets/releases) или соберите локально:

```bash
cd android
cp keystore.properties.example keystore.properties
./gradlew assembleRelease
```

Внутри приложения («Настройки → Обновления») встроена автоматическая проверка новых релизов с GitHub.

### Веб-версия (Next.js + PWA)

```bash
npm install
npm run dev
# Откроется на http://localhost:3000
```

### MCP и Агент

Подключение `petrsu-mcp` в Claude Desktop, Cursor или Antigravity (`mcp_config.json`):

```json
{
  "mcpServers": {
    "petrsu": {
      "command": "node",
      "args": ["mcp/petrsu-mcp.mjs"]
    }
  }
}
```

Доступные инструменты MCP: `get_week`, `search_groups`, `get_schedule`, `search_lecturers`, `get_buildings`.

Фоновый агент для уведомлений об изменении расписания:

```bash
node agent/petrsu-agent.mjs --group 22105 --interval 15
```

## Приватность

- Пароли от ИАИС и Moodle 2 не сохраняются ни в приложении, ни на сервере.
- Настройки, заметки, подгруппы и челленджи хранятся локально на вашем устройстве.
- Нет трекеров, рекламы и сторонней аналитики.

## Лицензия

Проект распространяется под лицензией [MIT](./LICENSE) — можно свободно форкать, улучшать и дополнять.

<sub>Неофициальный студенческий проект. Не аффилирован с Петрозаводским государственным университетом.</sub>
