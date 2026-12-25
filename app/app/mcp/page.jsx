'use client';

import { useState } from 'react';

const CLIENTS = [
  {
    id: 'claude',
    label: 'Claude / Antigravity',
    desc: 'Добавьте в mcp_config.json (или claude_desktop_config.json), чтобы AI-ассистент знал ваше расписание, неделю, преподавателей и аудитории ГК.',
    code: `{
  "mcpServers": {
    "petrsu": {
      "command": "node",
      "args": ["mcp/petrsu-mcp.mjs"]
    }
  }
}`,
  },
  {
    id: 'cursor',
    label: 'Cursor / Windsurf',
    desc: 'Откройте Settings → MCP Servers → Add Server (stdio) и укажите команду запуска.',
    code: `node mcp/petrsu-mcp.mjs`,
  },
  {
    id: 'agent',
    label: 'Фоновый Агент',
    desc: 'Автономный демон для Linux/macOS/Windows: проверяет пары, отслеживает изменения расписания и отправляет уведомления на webhook.',
    code: `node agent/petrsu-agent.mjs --group 22107 --interval 15`,
  },
];

const TOOLS = [
  { name: 'get_week', label: 'Текущая неделя', param: null },
  { name: 'find_gk_room', label: 'Найти ауд. в ГК', param: { key: 'room', def: '341' } },
  { name: 'search_groups', label: 'Поиск групп', param: { key: 'query', def: '221' } },
  { name: 'get_schedule', label: 'Расписание группы', param: { key: 'group', def: '22107' } },
  { name: 'search_lecturers', label: 'Поиск преподавателя', param: { key: 'query', def: 'Абрам' } },
  { name: 'get_buildings', label: 'Корпуса ПетрГУ', param: null },
];

export default function McpPage() {
  const [clientTab, setClientTab] = useState('claude');
  const [copied, setCopied] = useState(false);
  const [tool, setTool] = useState(TOOLS[1]);
  const [argVal, setArgVal] = useState('341');
  const [output, setOutput] = useState(null);
  const [running, setRunning] = useState(false);

  const activeClient = CLIENTS.find((c) => c.id === clientTab) || CLIENTS[0];

  const copyCode = async () => {
    try {
      await navigator.clipboard.writeText(activeClient.code);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {}
  };

  const runTool = async () => {
    setRunning(true);
    try {
      const args = tool.param ? { [tool.param.key]: argVal } : {};
      const r = await fetch('/api/mcp', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ tool: tool.name, args }),
      });
      const j = await r.json();
      setOutput(JSON.stringify(j, null, 2));
    } catch (e) {
      setOutput(JSON.stringify({ ok: false, error: e.message }, null, 2));
    } finally {
      setRunning(false);
    }
  };

  return (
    <div className="page stack-md">
      <header>
        <h1 className="page-title">Агент и MCP-сервер</h1>
        <p className="page-sub">
          Подключите расписание, корпуса и поиск преподавателей ПетрГУ к Claude, Cursor,
          Antigravity или запустите фонового агента на своём устройстве.
        </p>
      </header>

      <section className="card stack-sm">
        <div className="seg" role="tablist" aria-label="Вариант подключения">
          {CLIENTS.map((c) => (
            <button
              key={c.id}
              type="button"
              role="tab"
              aria-selected={clientTab === c.id}
              className={clientTab === c.id ? 'active' : ''}
              onClick={() => setClientTab(c.id)}
            >
              {c.label}
            </button>
          ))}
        </div>

        <p className="small muted" style={{ margin: 0 }}>{activeClient.desc}</p>

        <div className="code-block">
          <pre className="mono">{activeClient.code}</pre>
          <button type="button" className="btn btn-sm" onClick={copyCode}>
            {copied ? 'Скопировано' : 'Копировать'}
          </button>
        </div>

        <div className="xsmall muted">
          Файлы уже лежат в проекте: <code className="mono">mcp/petrsu-mcp.mjs</code> (JSON-RPC 2.0 stdio) и{' '}
          <code className="mono">agent/petrsu-agent.mjs</code>. Пароли ИАИС не передаются.
        </div>
      </section>

      <section className="card stack-sm">
        <div className="row-between">
          <h2 className="row-title">Песочница MCP-инструментов</h2>
          <span className="pill accent mono">POST /api/mcp</span>
        </div>

        <div className="chip-row">
          {TOOLS.map((t) => (
            <button
              key={t.name}
              type="button"
              className={'filter-chip' + (tool.name === t.name ? ' active' : '')}
              onClick={() => {
                setTool(t);
                setArgVal(t.param ? t.param.def : '');
                setOutput(null);
              }}
            >
              {t.label}
            </button>
          ))}
        </div>

        {tool.param && (
          <div className="field">
            <label className="label" htmlFor="mcp-arg">Параметр: {tool.param.key}</label>
            <input
              id="mcp-arg"
              className="input mono"
              value={argVal}
              onChange={(e) => setArgVal(e.target.value)}
            />
          </div>
        )}

        <button type="button" className="btn btn-primary" onClick={runTool} disabled={running}>
          {running ? 'Выполняем...' : `Вызвать ${tool.name}()`}
        </button>

        {output && (
          <div className="code-block" style={{ maxHeight: 280, overflowY: 'auto' }}>
            <pre className="mono" style={{ fontSize: 12 }}>{output}</pre>
          </div>
        )}
      </section>
    </div>
  );
}
