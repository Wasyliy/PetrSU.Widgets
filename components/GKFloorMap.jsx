'use client';

import { useCallback, useEffect, useMemo, useRef, useState } from 'react';

const CATEGORY_COLORS = {
  room: { fill: 'rgba(91, 141, 239, 0.16)', stroke: 'rgba(124, 166, 245, 0.52)', badge: '#5B8DEF' },
  lab: { fill: 'rgba(56, 189, 248, 0.16)', stroke: 'rgba(56, 189, 248, 0.52)', badge: '#38BDF8' },
  hall: { fill: 'rgba(245, 158, 11, 0.17)', stroke: 'rgba(251, 191, 36, 0.55)', badge: '#F59E0B' },
  food: { fill: 'rgba(251, 146, 60, 0.21)', stroke: 'rgba(251, 146, 60, 0.65)', badge: '#FB923C' },
  admin: { fill: 'rgba(52, 211, 153, 0.13)', stroke: 'rgba(52, 211, 153, 0.46)', badge: '#34D399' },
  wc: { fill: 'rgba(244, 114, 182, 0.17)', stroke: 'rgba(244, 114, 182, 0.58)', badge: '#F472B6' },
  stairs: { fill: 'rgba(148, 163, 184, 0.19)', stroke: 'rgba(148, 163, 184, 0.52)', badge: '#94A3B8' },
  exit: { fill: 'rgba(16, 185, 129, 0.20)', stroke: 'rgba(52, 211, 153, 0.62)', badge: '#10B981' },
};

function floorShort(f) {
  return `${f} эт.`;
}

function floorFull(f) {
  return `${f} этаж`;
}

function placeCenter(p) {
  return { x: p.x + p.w / 2, y: p.y + p.h / 2 };
}

function buildAdjacency(graph) {
  const adj = {};
  if (!graph?.nodes || !graph?.edges) return adj;
  for (const id of Object.keys(graph.nodes)) adj[id] = [];
  for (const edge of graph.edges) {
    const [a, b, customWeight] = edge;
    const na = graph.nodes[a];
    const nb = graph.nodes[b];
    if (!na || !nb) continue;
    const w =
      typeof customWeight === 'number'
        ? customWeight
        : Math.hypot(nb.x - na.x, nb.y - na.y);
    adj[a].push({ to: b, weight: w });
    adj[b].push({ to: a, weight: w });
  }
  return adj;
}

function findShortestPath(graph, adj, startNodeId, endNodeId) {
  if (!startNodeId || !endNodeId || !graph?.nodes?.[startNodeId] || !graph?.nodes?.[endNodeId]) {
    return null;
  }
  if (startNodeId === endNodeId) {
    return { nodeIds: [startNodeId], distanceUnits: 0 };
  }

  const dist = { [startNodeId]: 0 };
  const prev = {};
  const visited = new Set();
  const queue = [{ id: startNodeId, d: 0 }];

  while (queue.length > 0) {
    queue.sort((a, b) => a.d - b.d);
    const { id: cur, d } = queue.shift();
    if (visited.has(cur)) continue;
    visited.add(cur);
    if (cur === endNodeId) break;

    for (const { to, weight } of adj[cur] || []) {
      if (visited.has(to)) continue;
      const nd = d + weight;
      if (dist[to] === undefined || nd < dist[to]) {
        dist[to] = nd;
        prev[to] = cur;
        queue.push({ id: to, d: nd });
      }
    }
  }

  if (dist[endNodeId] === undefined) return null;
  const nodeIds = [];
  let cur = endNodeId;
  while (cur) {
    nodeIds.unshift(cur);
    cur = prev[cur];
  }
  return { nodeIds, distanceUnits: dist[endNodeId] };
}

function buildRouteSteps(startPlace, endPlace, graph, adj, metersPerUnit) {
  const res = findShortestPath(graph, adj, startPlace.doorNode, endPlace.doorNode);
  if (!res) return null;

  const startCenter = placeCenter(startPlace);
  const endCenter = placeCenter(endPlace);

  // Группируем последовательные узлы по этажам
  const rawSegments = [];
  for (const nid of res.nodeIds) {
    const node = graph.nodes[nid];
    if (!rawSegments.length || rawSegments[rawSegments.length - 1].floor !== node.floor) {
      rawSegments.push({ floor: node.floor, nodes: [node], nodeIds: [nid] });
    } else {
      rawSegments[rawSegments.length - 1].nodes.push(node);
      rawSegments[rawSegments.length - 1].nodeIds.push(nid);
    }
  }

  const steps = rawSegments.map((seg, idx) => {
    const isFirst = idx === 0;
    const isLast = idx === rawSegments.length - 1;
    const nextSeg = rawSegments[idx + 1] || null;
    const prevSeg = rawSegments[idx - 1] || null;

    const points = [];
    if (isFirst) points.push({ x: startCenter.x, y: startCenter.y });
    for (const n of seg.nodes) points.push({ x: n.x, y: n.y });
    if (isLast) points.push({ x: endCenter.x, y: endCenter.y });

    let instruction = `К точке Б (${endPlace.name})`;
    let transitionDir = null;
    let targetFloor = null;
    if (!isLast && nextSeg) {
      targetFloor = nextSeg.floor;
      transitionDir = nextSeg.floor > seg.floor ? 'up' : 'down';
      const lastNode = seg.nodes[seg.nodes.length - 1];
      const stairHint = lastNode.stairLabel ? ` (${lastNode.stairLabel})` : '';
      const viaNote = Math.abs(nextSeg.floor - seg.floor) > 1 ? ' через 1 этаж' : '';
      instruction =
        transitionDir === 'up'
          ? `По лестнице вверх на ${floorFull(nextSeg.floor)}${viaNote}${stairHint}`
          : `По лестнице вниз на ${floorFull(nextSeg.floor)}${viaNote}${stairHint}`;
    }

    return {
      index: idx,
      floor: seg.floor,
      points,
      isFirst,
      isLast,
      fromFloor: prevSeg ? prevSeg.floor : null,
      targetFloor,
      transitionDir,
      instruction,
    };
  });

  const extraDist =
    Math.hypot(startCenter.x - graph.nodes[startPlace.doorNode].x, startCenter.y - graph.nodes[startPlace.doorNode].y) +
    Math.hypot(endCenter.x - graph.nodes[endPlace.doorNode].x, endCenter.y - graph.nodes[endPlace.doorNode].y);

  const meters = Math.max(8, Math.round((res.distanceUnits + extraDist) * metersPerUnit));
  const minutes = Math.max(1, Math.ceil(meters / 65));

  return {
    startPlace,
    endPlace,
    steps,
    meters,
    minutes,
  };
}

function matchPlace(place, query) {
  const q = query.trim().toLowerCase();
  if (!q) return false;
  if (place.code.toLowerCase().includes(q)) return true;
  if (place.name.toLowerCase().includes(q)) return true;
  if (place.description?.toLowerCase().includes(q)) return true;
  if (place.aliases?.some((a) => a.toLowerCase().includes(q))) return true;
  return false;
}

function detectBuildingId(raw = '') {
  const s = String(raw || '').toLowerCase();
  if (s.includes('анохин') || s.includes('ук-1') || s.includes('ук 1') || s.includes('ук1') || s.includes('корп. 1')) {
    return 'uk1';
  }
  return 'gk';
}

function cleanRoomQuery(raw = '') {
  return String(raw || '')
    .replace(/\s*(ГК|УК-?1|УК\s*1|Анохина\s*,?\s*20|Ленина\s*,?\s*33)\s*/gi, ' ')
    .replace(/^(ауд\.?|каб\.?)\s*/i, '')
    .trim();
}

export default function GKFloorMap({ mapData, initialRoom = '', initialFrom = '', initialTo = '' }) {
  const { meta, categories } = mapData;
  const buildings = mapData.buildings || {
    gk: {
      id: 'gk',
      code: 'ГК',
      name: meta.building || 'Главный корпус',
      address: meta.address || 'пр. Ленина, 33',
      worldW: meta.worldW || 1200,
      worldH: meta.worldH || 760,
      metersPerUnit: meta.metersPerUnit || 0.12,
      availableFloors: meta.availableFloors || [5, 4, 3, 2, 1],
      defaultFloor: 1,
      defaultStartId: 'gk-1-main-entrance',
      defaultEndId: 'gk-2-canteen',
      floors: mapData.floors,
      graph: mapData.graph,
    },
  };
  const buildingList = Object.values(buildings);

  const [buildingId, setBuildingId] = useState(() =>
    detectBuildingId(initialTo || initialRoom || initialFrom || 'gk')
  );
  const [bldgMenuOpen, setBldgMenuOpen] = useState(false);

  const activeBuilding = buildings[buildingId] || buildingList[0];
  const floors = activeBuilding.floors;
  const graph = activeBuilding.graph;
  const floorList = activeBuilding.availableFloors;

  const allPlaces = useMemo(() => {
    const out = [];
    for (const f of floorList) {
      const fl = floors[f];
      if (fl?.places) out.push(...fl.places);
    }
    return out;
  }, [floors, floorList]);

  const adj = useMemo(() => buildAdjacency(graph), [graph]);

  const [floor, setFloor] = useState(activeBuilding.defaultFloor || 1);
  const [selected, setSelected] = useState(null);
  const [activeCategory, setActiveCategory] = useState(null);

  // Поиск
  const [searchOpen, setSearchOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');

  // Маршрутизация (как в ITMO.Widgets)
  const [routeMode, setRouteMode] = useState(false);
  const [routeStart, setRouteStart] = useState(null);
  const [routeEnd, setRouteEnd] = useState(null);
  const [pickingSlot, setPickingSlot] = useState(null); // 'start' | 'end' | null
  const [slotQuery, setSlotQuery] = useState('');
  const [stepIdx, setStepIdx] = useState(0);

  // Pan & Zoom
  const viewportRef = useRef(null);
  const [view, setView] = useState({ x: 0, y: 0, scale: 1 });
  const dragRef = useRef({ active: false, moved: false, startX: 0, startY: 0, origX: 0, origY: 0 });

  const centerOnBox = useCallback((x, y, targetScale = 1.45) => {
    const el = viewportRef.current;
    if (!el) return;
    const rect = el.getBoundingClientRect();
    const worldW = meta.worldW || 1200;
    const worldH = meta.worldH || 760;
    const baseScale = Math.min(rect.width / worldW, rect.height / worldH);
    const svgW = worldW * baseScale;
    const svgH = worldH * baseScale;
    const offsetX = (rect.width - svgW) / 2;
    const offsetY = (rect.height - svgH) / 2;

    const px = offsetX + x * baseScale;
    const py = offsetY + y * baseScale;

    const tx = rect.width / 2 - px * targetScale;
    const ty = rect.height / 2 - py * targetScale;
    setView({ x: tx, y: ty, scale: targetScale });
  }, [meta.worldW, meta.worldH]);

  const resetView = useCallback(() => {
    setView({ x: 0, y: 0, scale: 1 });
  }, []);

  // Поддержка ?room=... и ?from=...&to=... из расписания (маршрут до пары)
  useEffect(() => {
    if (initialTo) {
      const targetBldg = detectBuildingId(initialTo);
      if (targetBldg !== buildingId && buildings[targetBldg]) {
        setBuildingId(targetBldg);
        return;
      }
      const endClean = cleanRoomQuery(initialTo);
      const endHit = allPlaces.find((p) => matchPlace(p, endClean));
      if (endHit) {
        let startHit = null;
        if (initialFrom && detectBuildingId(initialFrom) === targetBldg) {
          const startClean = cleanRoomQuery(initialFrom);
          startHit = allPlaces.find((p) => matchPlace(p, startClean)) || null;
        }
        if (!startHit || startHit.id === endHit.id) {
          startHit =
            allPlaces.find((p) => p.id === activeBuilding.defaultStartId) ||
            allPlaces.find((p) => p.id !== endHit.id);
        }
        setRouteStart(startHit);
        setRouteEnd(endHit);
        setRouteMode(true);
        setSelected(null);
        setFloor(startHit?.floor || endHit.floor);
        return;
      }
    }
    if (!initialRoom) return;
    const clean = cleanRoomQuery(initialRoom);
    const hit = allPlaces.find((p) => matchPlace(p, clean));
    if (hit) {
      setFloor(hit.floor);
      setSelected(hit);
      const c = placeCenter(hit);
      setTimeout(() => centerOnBox(c.x, c.y, 1.5), 60);
    }
  }, [initialRoom, initialFrom, initialTo, buildingId, allPlaces, activeBuilding.defaultStartId, centerOnBox]);

  // Построение маршрута
  const route = useMemo(() => {
    if (!routeMode || !routeStart || !routeEnd) return null;
    return buildRouteSteps(routeStart, routeEnd, graph, adj, activeBuilding.metersPerUnit || 0.12);
  }, [routeMode, routeStart, routeEnd, graph, adj, activeBuilding.metersPerUnit]);

  useEffect(() => {
    setStepIdx(0);
    if (route && route.steps.length > 0) {
      setFloor(route.steps[0].floor);
    }
  }, [route]);

  const activeStep = route?.steps?.[stepIdx] || null;

  // Переключение этажа и фокусировка при перелистывании шагов маршрута
  const goToStep = (nextIdx) => {
    if (!route || nextIdx < 0 || nextIdx >= route.steps.length) return;
    setStepIdx(nextIdx);
    const st = route.steps[nextIdx];
    setFloor(st.floor);
    if (st.points.length > 0) {
      const mid = st.points[Math.floor(st.points.length / 2)];
      centerOnBox(mid.x, mid.y, 1.25);
    }
  };

  // Результаты поиска
  const searchResults = useMemo(() => {
    const q = (pickingSlot ? slotQuery : searchQuery).trim();
    if (!q) return allPlaces.filter((p) => p.popular);
    return allPlaces.filter((p) => matchPlace(p, q)).slice(0, 12);
  }, [allPlaces, searchQuery, slotQuery, pickingSlot]);

  // Счётчики по этажам для выбранной категории (как синие бейджи в ITMO.Widgets)
  const categoryCounts = useMemo(() => {
    if (!activeCategory) return {};
    const counts = {};
    for (const f of floorList) {
      counts[f] = (floors[f]?.places || []).filter((p) => p.category === activeCategory).length;
    }
    return counts;
  }, [activeCategory, floorList, floors]);

  // Ближайшие места для карточки «Сведения»
  const nearbyPlaces = useMemo(() => {
    if (!selected) return [];
    const curFloorPlaces = floors[selected.floor]?.places || [];
    return curFloorPlaces
      .filter((p) => p.id !== selected.id && p.category !== 'exit')
      .map((p) => {
        const res = findShortestPath(graph, adj, selected.doorNode, p.doorNode);
        const meters = res ? Math.max(5, Math.round(res.distanceUnits * (meta.metersPerUnit || 0.14))) : 999;
        return { place: p, meters, minutes: Math.max(1, Math.ceil(meters / 65)) };
      })
      .sort((a, b) => a.meters - b.meters)
      .slice(0, 3);
  }, [selected, floors, graph, adj, meta.metersPerUnit]);

  const startRouteTo = (targetPlace) => {
    const defaultStart =
      allPlaces.find((p) => p.id === activeBuilding.defaultStartId) || allPlaces[0];

    setRouteStart(defaultStart.id === targetPlace.id ? allPlaces.find((p) => p.id !== targetPlace.id) : defaultStart);
    setRouteEnd(targetPlace);
    setRouteMode(true);
    setSelected(null);
    setSearchOpen(false);
    setPickingSlot(null);
  };

  const switchBuilding = (nextId) => {
    if (nextId === buildingId || !buildings[nextId]) {
      setBldgMenuOpen(false);
      return;
    }
    setBuildingId(nextId);
    setBldgMenuOpen(false);
    setFloor(buildings[nextId].defaultFloor || 1);
    setSelected(null);
    setActiveCategory(null);
    setRouteMode(false);
    setRouteStart(null);
    setRouteEnd(null);
    setSearchOpen(false);
    setSearchQuery('');
    resetView();
  };

  const handleSelectPlace = (place) => {
    if (routeMode && pickingSlot) {
      if (pickingSlot === 'start') setRouteStart(place);
      else setRouteEnd(place);
      setPickingSlot(null);
      setSlotQuery('');
      setFloor(place.floor);
      return;
    }
    setFloor(place.floor);
    setSelected(place);
    setSearchOpen(false);
    setSearchQuery('');
    const c = placeCenter(place);
    centerOnBox(c.x, c.y, 1.55);
  };

  // Pointer drag для панорамирования
  const onPointerDown = (e) => {
    if (e.button !== 0 && e.pointerType === 'mouse') return;
    if (e.target.closest('button, input, .gkm-floating, .gkm-sheet')) return;
    dragRef.current = {
      active: true,
      moved: false,
      startX: e.clientX,
      startY: e.clientY,
      origX: view.x,
      origY: view.y,
    };
    e.currentTarget.setPointerCapture?.(e.pointerId);
  };

  const onPointerMove = (e) => {
    if (!dragRef.current.active) return;
    const dx = e.clientX - dragRef.current.startX;
    const dy = e.clientY - dragRef.current.startY;
    if (Math.hypot(dx, dy) > 4) dragRef.current.moved = true;
    setView((v) => ({ ...v, x: dragRef.current.origX + dx, y: dragRef.current.origY + dy }));
  };

  const onPointerUp = (e) => {
    dragRef.current.active = false;
    e.currentTarget.releasePointerCapture?.(e.pointerId);
  };

  const zoomBy = (factor) => {
    const el = viewportRef.current;
    if (!el) return;
    const rect = el.getBoundingClientRect();
    const cx = rect.width / 2;
    const cy = rect.height / 2;
    setView((v) => {
      const nextScale = Math.min(3.2, Math.max(0.7, +(v.scale * factor).toFixed(3)));
      const ratio = nextScale / v.scale;
      return {
        scale: nextScale,
        x: cx - (cx - v.x) * ratio,
        y: cy - (cy - v.y) * ratio,
      };
    });
  };

  const onWheel = (e) => {
    e.preventDefault();
    const factor = e.deltaY < 0 ? 1.14 : 0.88;
    zoomBy(factor);
  };

  const currentFloor = floors[floor] || floors[floorList[floorList.length - 1]];
  const scaleMeters = Math.max(5, Math.round((70 * (activeBuilding.metersPerUnit || 0.12)) / view.scale));

  // SVG путь активного сегмента маршрута
  const routePolyline = useMemo(() => {
    if (!activeStep || activeStep.floor !== floor || activeStep.points.length < 2) return null;
    return activeStep.points.map((pt, i) => `${i === 0 ? 'M' : 'L'} ${pt.x} ${pt.y}`).join(' ');
  }, [activeStep, floor]);

  return (
    <div className="gkm-root">
      {/* Верхняя плавающая панель: выбор корпуса + поиск + чипы категорий */}
      <div className="gkm-topbar gkm-floating">
        <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', alignItems: 'flex-start' }}>
          <div style={{ position: 'relative' }}>
            <button
              type="button"
              className="gkm-chip"
              style={{ height: 38, padding: '0 12px', fontWeight: 600 }}
              onClick={() => {
                setBldgMenuOpen((o) => !o);
                setSearchOpen(false);
              }}
            >
              <span>{activeBuilding.name}</span>
              <span style={{ opacity: 0.6, fontWeight: 400 }}>· {activeBuilding.address}</span>
              <span style={{ opacity: 0.7 }}>▾</span>
            </button>
            {bldgMenuOpen && (
              <div className="gkm-dropdown" style={{ position: 'absolute', top: 44, left: 0, minWidth: 260, zIndex: 40 }}>
                <div className="gkm-dropdown-list">
                  {buildingList.map((b) => (
                    <button
                      key={b.id}
                      type="button"
                      className="gkm-dropdown-item"
                      style={b.id === buildingId ? { background: 'rgba(59,130,246,0.16)' } : undefined}
                      onClick={() => switchBuilding(b.id)}
                    >
                      <span className="gkm-dropdown-text">
                        <b>{b.name}</b>
                        <span className="mono">{b.address} · {b.availableFloors.length} эт.</span>
                      </span>
                    </button>
                  ))}
                </div>
              </div>
            )}
          </div>
        </div>

        {!routeMode ? (
          <div className="gkm-search-wrap">
            <div className="gkm-search-box">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" strokeWidth="2" aria-hidden="true">
                <circle cx="11" cy="11" r="7" />
                <path d="m20 20-3.5-3.5" />
              </svg>
              <input
                type="text"
                className="gkm-search-input"
                placeholder="Аудитория, кабинет или место..."
                value={searchQuery}
                onFocus={() => setSearchOpen(true)}
                onChange={(e) => {
                  setSearchQuery(e.target.value);
                  setSearchOpen(true);
                }}
                aria-label="Поиск по Главному корпусу"
              />
              {(searchQuery || searchOpen) && (
                <button
                  type="button"
                  className="gkm-icon-x"
                  onClick={() => {
                    setSearchQuery('');
                    setSearchOpen(false);
                  }}
                  aria-label="Закрыть поиск"
                >
                  ×
                </button>
              )}
            </div>

            {searchOpen && (
              <div className="gkm-dropdown">
                <div className="gkm-dropdown-head">
                  {searchQuery.trim() ? 'Результаты поиска' : 'Популярные места'}
                </div>
                {searchResults.length === 0 ? (
                  <div className="gkm-dropdown-empty">
                    Ничего не найдено. Попробуйте номер аудитории (1–5 этажи ГК).
                  </div>
                ) : (
                  <div className="gkm-dropdown-list">
                    {searchResults.map((p) => (
                      <button
                        key={p.id}
                        type="button"
                        className="gkm-dropdown-item"
                        onClick={() => handleSelectPlace(p)}
                      >
                        <span
                          className="gkm-dot"
                          style={{ background: CATEGORY_COLORS[p.category]?.badge || '#64748b' }}
                        />
                        <span className="gkm-dropdown-text">
                          <b>{p.name}</b>
                          <span className="mono">{p.code} · {floorShort(p.floor)}</span>
                        </span>
                      </button>
                    ))}
                  </div>
                )}
              </div>
            )}
          </div>
        ) : (
          /* Панель построения маршрута А → Б (как в ITMO.Widgets) */
          <div className="gkm-route-panel">
            <div className="gkm-route-header">
              <span className="gkm-route-title">Маршрут по корпусу</span>
              <button
                type="button"
                className="gkm-icon-x"
                onClick={() => {
                  setRouteMode(false);
                  setPickingSlot(null);
                  setSlotQuery('');
                }}
                aria-label="Закрыть маршрут"
              >
                ×
              </button>
            </div>

            <div className="gkm-route-inputs">
              <div className="gkm-route-fields">
                <button
                  type="button"
                  className={'gkm-slot-btn' + (pickingSlot === 'start' ? ' active' : '')}
                  onClick={() => {
                    setPickingSlot(pickingSlot === 'start' ? null : 'start');
                    setSlotQuery('');
                  }}
                >
                  <span className="gkm-badge-a">А</span>
                  <span className="truncate">
                    {routeStart ? `${routeStart.name} (${floorShort(routeStart.floor)})` : 'Откуда...'}
                  </span>
                </button>
                <button
                  type="button"
                  className={'gkm-slot-btn' + (pickingSlot === 'end' ? ' active' : '')}
                  onClick={() => {
                    setPickingSlot(pickingSlot === 'end' ? null : 'end');
                    setSlotQuery('');
                  }}
                >
                  <span className="gkm-badge-b">Б</span>
                  <span className="truncate">
                    {routeEnd ? `${routeEnd.name} (${floorShort(routeEnd.floor)})` : 'Куда...'}
                  </span>
                </button>
              </div>
              <button
                type="button"
                className="gkm-swap-btn"
                title="Поменять местами"
                aria-label="Поменять точки местами"
                onClick={() => {
                  setRouteStart(routeEnd);
                  setRouteEnd(routeStart);
                }}
              >
                ⇅
              </button>
            </div>

            {pickingSlot && (
              <div className="gkm-slot-picker">
                <input
                  type="text"
                  autoFocus
                  className="gkm-slot-input"
                  placeholder={pickingSlot === 'start' ? 'Откуда идём? (или нажмите на плане)' : 'Куда идём? (или нажмите на плане)'}
                  value={slotQuery}
                  onChange={(e) => setSlotQuery(e.target.value)}
                />
                <div className="gkm-dropdown-list" style={{ maxHeight: 180 }}>
                  {searchResults.map((p) => (
                    <button
                      key={p.id}
                      type="button"
                      className="gkm-dropdown-item"
                      onClick={() => handleSelectPlace(p)}
                    >
                      <span
                        className="gkm-dot"
                        style={{ background: CATEGORY_COLORS[p.category]?.badge || '#64748b' }}
                      />
                      <span className="gkm-dropdown-text">
                        <b>{p.name}</b>
                        <span className="mono">{p.code} · {floorShort(p.floor)}</span>
                      </span>
                    </button>
                  ))}
                </div>
              </div>
            )}

            {route && !pickingSlot && (
              <div className="gkm-route-summary">
                <div className="gkm-route-meta mono">
                  <span>{route.minutes} мин</span>
                  <span>·</span>
                  <span>{route.meters} м</span>
                  <span>·</span>
                  <span>{route.steps.length > 1 ? 'с переходом по лестнице' : 'в пределах этажа'}</span>
                </div>

                {activeStep && (
                  <div className="gkm-step-box">
                    <div className="gkm-step-text">{activeStep.instruction}</div>
                    {route.steps.length > 1 && (
                      <div className="gkm-step-nav">
                        <button
                          type="button"
                          disabled={stepIdx === 0}
                          onClick={() => goToStep(stepIdx - 1)}
                          aria-label="Предыдущий шаг"
                        >
                          ‹
                        </button>
                        <span className="mono">
                          {stepIdx + 1} / {route.steps.length}
                        </span>
                        <button
                          type="button"
                          disabled={stepIdx === route.steps.length - 1}
                          onClick={() => goToStep(stepIdx + 1)}
                          aria-label="Следующий шаг"
                        >
                          ›
                        </button>
                      </div>
                    )}
                  </div>
                )}
              </div>
            )}
          </div>
        )}

        {/* Фильтр категорий */}
        {!routeMode && (
          <div className="gkm-chips" role="toolbar" aria-label="Категории мест">
            {categories.map((cat) => {
              const active = activeCategory === cat.id;
              return (
                <button
                  key={cat.id}
                  type="button"
                  className={'gkm-chip' + (active ? ' active' : '')}
                  onClick={() => setActiveCategory(active ? null : cat.id)}
                >
                  <span className="gkm-dot" style={{ background: cat.color }} />
                  <span>{cat.label}</span>
                </button>
              );
            })}
            <button
              type="button"
              className="gkm-chip gkm-chip-route"
              onClick={() => {
                setRouteMode(true);
                setRouteStart(allPlaces.find((p) => p.id === activeBuilding.defaultStartId) || allPlaces[0]);
                setRouteEnd(allPlaces.find((p) => p.id === activeBuilding.defaultEndId) || allPlaces[1]);
                setSelected(null);
                setSearchOpen(false);
              }}
            >
              Маршрут А→Б
            </button>
          </div>
        )}
      </div>

      {/* Интерактивная область SVG */}
      <div
        ref={viewportRef}
        className="gkm-viewport"
        onPointerDown={onPointerDown}
        onPointerMove={onPointerMove}
        onPointerUp={onPointerUp}
        onPointerCancel={onPointerUp}
        onWheel={onWheel}
      >
        <div
          className="gkm-stage"
          style={{
            transform: `translate3d(${view.x}px, ${view.y}px, 0) scale(${view.scale})`,
          }}
        >
          <svg
            viewBox={currentFloor.viewBox}
            className="gkm-svg"
            role="img"
            aria-label={`План: ${currentFloor.label}, Главный корпус ПетрГУ`}
          >
            <defs>
              <marker
                id="gkm-arrow"
                viewBox="0 0 10 10"
                refX="5"
                refY="5"
                markerWidth="4.5"
                markerHeight="4.5"
                orient="auto-start-reverse"
              >
                <path d="M 1 1 L 8 5 L 1 9 z" fill="#ffffff" />
              </marker>
            </defs>

            {/* Контуры стен здания */}
            <g className="gkm-footprint-group">
              {currentFloor.footprintPaths.map((d, idx) => (
                <path key={idx} d={d} className="gkm-footprint" />
              ))}
            </g>

            {/* Коридоры */}
            <g className="gkm-corridor-group">
              {currentFloor.corridors.map((c, idx) => (
                <rect key={idx} x={c.x} y={c.y} width={c.w} height={c.h} rx="4" className="gkm-corridor" />
              ))}
            </g>

            {/* Подписи крыльев */}
            <g className="gkm-wing-labels">
              {currentFloor.wingLabels.map((lbl, idx) => (
                <text key={idx} x={lbl.x} y={lbl.y} textAnchor="middle" className="gkm-wing-text">
                  {lbl.text}
                </text>
              ))}
            </g>

            {/* Помещения, отделы, лестницы и выходы */}
            <g className="gkm-places">
              {currentFloor.places.map((p) => {
                const palette = CATEGORY_COLORS[p.category] || CATEGORY_COLORS.room;
                const isSelected = selected?.id === p.id;
                const isFiltered = activeCategory && p.category === activeCategory;
                const isDimmed = activeCategory && p.category !== activeCategory;
                const isRouteEndpoint =
                  routeMode && (routeStart?.id === p.id || routeEnd?.id === p.id);
                const c = placeCenter(p);
                const small = p.w < 38 || p.h < 28;

                return (
                  <g
                    key={p.id}
                    style={p.mezzanine ? { opacity: isDimmed ? 0.14 : 0.48 } : undefined}
                    className={
                      'gkm-place' +
                      (isSelected || isRouteEndpoint ? ' selected' : '') +
                      (isFiltered ? ' filtered' : '') +
                      (isDimmed ? ' dimmed' : '')
                    }
                    onClick={(e) => {
                      e.stopPropagation();
                      if (dragRef.current.moved) return;
                      handleSelectPlace(p);
                    }}
                  >
                    <rect
                      x={p.x}
                      y={p.y}
                      width={p.w}
                      height={p.h}
                      rx="5"
                      fill={palette.fill}
                      stroke={isSelected || isRouteEndpoint ? '#3b82f6' : isFiltered ? '#ffffff' : palette.stroke}
                      strokeWidth={isSelected || isRouteEndpoint ? 3 : isFiltered ? 2.2 : 1.2}
                      strokeDasharray={p.mezzanine ? '4 3' : undefined}
                    />
                    <text
                      x={c.x}
                      y={c.y + (small ? 3.5 : 4)}
                      textAnchor="middle"
                      className={'gkm-room-code' + (small ? ' sm' : '')}
                    >
                      {p.code}
                    </text>
                    {!small && p.w >= 76 && p.h >= 44 && (
                      <text x={c.x} y={c.y + 18} textAnchor="middle" className="gkm-room-sub">
                        {p.name.length > 16 ? p.name.slice(0, 15) + '…' : p.name}
                      </text>
                    )}
                  </g>
                );
              })}
            </g>

            {/* Отрисовка маршрута (как в ITMO.Widgets: тёмная обводка + синяя линия + маркеры А/Б/лестницы) */}
            {routePolyline && activeStep && (
              <g className="gkm-route-layer">
                <path d={routePolyline} className="gkm-route-casing" />
                <path
                  d={routePolyline}
                  className="gkm-route-line"
                  markerMid="url(#gkm-arrow)"
                />

                {/* Начало сегмента */}
                {(() => {
                  const p0 = activeStep.points[0];
                  if (activeStep.isFirst) {
                    return (
                      <g transform={`translate(${p0.x}, ${p0.y})`}>
                        <circle r="12" fill="#2563eb" stroke="#ffffff" strokeWidth="2.5" />
                        <text y="4" textAnchor="middle" className="gkm-pin-text">А</text>
                      </g>
                    );
                  }
                  return (
                    <g transform={`translate(${p0.x}, ${p0.y})`}>
                      <circle r="11" fill="#121316" stroke="#3b82f6" strokeWidth="3" />
                      <text y="4" textAnchor="middle" className="gkm-pin-text">
                        {activeStep.floor}
                      </text>
                    </g>
                  );
                })()}

                {/* Конец сегмента */}
                {(() => {
                  const pLast = activeStep.points[activeStep.points.length - 1];
                  if (activeStep.isLast) {
                    return (
                      <g transform={`translate(${pLast.x}, ${pLast.y})`}>
                        <path
                          d="M 0 0 C -8 -10 -12 -16 -12 -22 A 12 12 0 1 1 12 -22 C 12 -16 8 -10 0 0 Z"
                          fill="#3b82f6"
                          stroke="#ffffff"
                          strokeWidth="2"
                        />
                        <text y="-18" textAnchor="middle" className="gkm-pin-text">Б</text>
                      </g>
                    );
                  }
                  // Таблетка перехода на другой этаж (как ↑ 2 / ↓ -1 в ITMO.Widgets)
                  return (
                    <g
                      transform={`translate(${pLast.x}, ${pLast.y})`}
                      style={{ cursor: 'pointer' }}
                      onClick={(e) => {
                        e.stopPropagation();
                        goToStep(stepIdx + 1);
                      }}
                    >
                      <rect x="-24" y="-13" width="48" height="26" rx="13" fill="#2563eb" stroke="#ffffff" strokeWidth="2" />
                      <text y="4" textAnchor="middle" className="gkm-pin-text">
                        {activeStep.transitionDir === 'up' ? '↑' : '↓'} {activeStep.targetFloor}
                      </text>
                    </g>
                  );
                })()}
              </g>
            )}
          </svg>
        </div>

        {/* Переключатель этажей справа (как в ITMO.Widgets) */}
        <div className="gkm-floors gkm-floating" role="tablist" aria-label="Этажи корпуса">
          {floorList.map((f) => {
            const count = categoryCounts[f] || 0;
            return (
              <button
                key={f}
                type="button"
                role="tab"
                aria-selected={floor === f}
                className={'gkm-floor-btn' + (floor === f ? ' active' : '')}
                onClick={() => {
                  setFloor(f);
                  if (routeMode && route) {
                    const matchStep = route.steps.findIndex((s) => s.floor === f);
                    if (matchStep >= 0) setStepIdx(matchStep);
                  }
                }}
              >
                <span>{floors[f].shortLabel}</span>
                {count > 0 && <span className="gkm-floor-count">{count}</span>}
              </button>
            );
          })}
        </div>

        {/* Кнопки масштаба и линейка масштаба внизу справа */}
        <div className="gkm-bottom-right gkm-floating">
          <div className="gkm-scale">
            <span className="gkm-scale-bar" />
            <span className="mono">{scaleMeters} м · {currentFloor.label}</span>
          </div>
          <div className="gkm-zoom">
            <button type="button" onClick={() => zoomBy(1.25)} aria-label="Приблизить">+</button>
            <button type="button" onClick={() => zoomBy(0.8)} aria-label="Отдалить">−</button>
            <button type="button" onClick={resetView} aria-label="По центру">⌖</button>
          </div>
        </div>

        {/* Карточка выбранного помещения («Сведения») */}
        {selected && !routeMode && (
          <div className="gkm-sheet">
            <div className="gkm-sheet-head">
              <div>
                <div className="gkm-sheet-title">{selected.name}</div>
                <div className="gkm-sheet-sub mono">
                  {selected.code} · {floorFull(selected.floor)}
                </div>
              </div>
              <button
                type="button"
                className="gkm-icon-x"
                onClick={() => setSelected(null)}
                aria-label="Закрыть сведения"
              >
                ×
              </button>
            </div>

            {selected.description && (
              <p className="gkm-sheet-desc">{selected.description}</p>
            )}

            <div className="gkm-sheet-actions">
              <button
                type="button"
                className="gkm-btn-white"
                onClick={() => startRouteTo(selected)}
              >
                Маршрут сюда
              </button>
              <button
                type="button"
                className="gkm-btn-ghost"
                onClick={() => {
                  setRouteStart(selected);
                  setRouteEnd(null);
                  setRouteMode(true);
                  setPickingSlot('end');
                  setSelected(null);
                }}
              >
                Отсюда
              </button>
            </div>

            {nearbyPlaces.length > 0 && (
              <div className="gkm-nearby">
                <div className="gkm-nearby-title">Рядом на этаже</div>
                <div className="gkm-nearby-list">
                  {nearbyPlaces.map(({ place, minutes }) => (
                    <button
                      key={place.id}
                      type="button"
                      className="gkm-nearby-item"
                      onClick={() => handleSelectPlace(place)}
                    >
                      <span className="truncate">{place.name}</span>
                      <span className="mono">{minutes} мин</span>
                    </button>
                  ))}
                </div>
              </div>
            )}
          </div>
        )}
      </div>

      {/* Нижняя полоса статуса этажей */}
      <div className="gkm-status-bar">
        <span className="xsmall muted">
          <b>{activeBuilding.name} ({activeBuilding.address})</b> · {currentFloor.subtitle}
        </span>
      </div>
    </div>
  );
}
