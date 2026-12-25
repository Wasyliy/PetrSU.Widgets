'use client';

import { useEffect, useState } from 'react';

const KEY = 'petrsu_settings';
const FRIENDS_KEY = 'petrsu_friends';

export function readSettings() {
  try {
    return JSON.parse(localStorage.getItem(KEY) || '{}');
  } catch {
    return {};
  }
}

export function writeSettings(patch) {
  const next = { ...readSettings(), ...patch };
  localStorage.setItem(KEY, JSON.stringify(next));
  window.dispatchEvent(new CustomEvent('petrsu_settings', { detail: next }));
  return next;
}

export function useSettings() {
  const [settings, setSettings] = useState(null);
  useEffect(() => {
    setSettings(readSettings());
    const on = (e) => setSettings(e.detail || readSettings());
    window.addEventListener('petrsu_settings', on);
    return () => window.removeEventListener('petrsu_settings', on);
  }, []);
  return [settings, writeSettings];
}

// Сохранённые друзья и чужие группы для переключения «Чьё расписание»
export function readFriends() {
  try {
    const arr = JSON.parse(localStorage.getItem(FRIENDS_KEY) || '[]');
    return Array.isArray(arr) ? arr : [];
  } catch {
    return [];
  }
}

export function writeFriends(list) {
  localStorage.setItem(FRIENDS_KEY, JSON.stringify(list));
  window.dispatchEvent(new CustomEvent('petrsu_friends', { detail: list }));
  return list;
}

export function useFriends() {
  const [friends, setFriends] = useState([]);
  useEffect(() => {
    setFriends(readFriends());
    const on = (e) => setFriends(e.detail || readFriends());
    window.addEventListener('petrsu_friends', on);
    return () => window.removeEventListener('petrsu_friends', on);
  }, []);

  const addFriend = (name, group) => {
    const cleanName = String(name || '').trim() || `Группа ${group}`;
    const cleanGroup = String(group || '').trim();
    if (!cleanGroup) return;
    const item = {
      id: 'f-' + Date.now().toString(36) + Math.random().toString(36).slice(2, 6),
      name: cleanName,
      group: cleanGroup,
    };
    const next = [...readFriends().filter((x) => !(x.name === cleanName && x.group === cleanGroup)), item];
    writeFriends(next);
    return item;
  };

  const removeFriend = (id) => {
    const next = readFriends().filter((x) => x.id !== id);
    writeFriends(next);
  };

  return { friends, addFriend, removeFriend };
}

export function useSchedule(group) {
  const [state, setState] = useState({ schedule: null, loading: true, stale: false, error: null });
  useEffect(() => {
    if (!group) return;
    let alive = true;
    const cacheKey = `petrsu_sched_${group}`;
    try {
      const cached = JSON.parse(localStorage.getItem(cacheKey) || 'null');
      if (cached) {
        setState({ schedule: cached, loading: false, stale: true, error: null });
      }
    } catch {}
    fetch(`/api/schedule/${encodeURIComponent(group)}`)
      .then((r) => r.json())
      .then((j) => {
        if (!alive) return;
        try {
          localStorage.setItem(cacheKey, JSON.stringify(j));
        } catch {}
        setState({ schedule: j, loading: false, stale: false, error: null });
      })
      .catch(() => {
        if (!alive) return;
        setState((s) => ({ ...s, loading: false, error: 'no network' }));
      });
    return () => {
      alive = false;
    };
  }, [group]);
  return state;
}

export function useWeek() {
  const [week, setWeek] = useState(null);
  useEffect(() => {
    let alive = true;
    fetch('/api/week')
      .then((r) => r.json())
      .then((j) => alive && setWeek(j.week || 'numerator'))
      .catch(() => {});
    return () => {
      alive = false;
    };
  }, []);
  return week;
}

export function useIAIS() {
  const [state, setState] = useState({ loading: true, connected: false, user: null });
  const refresh = () => {
    fetch('/api/iais/session')
      .then((r) => r.json())
      .then((j) => setState({ loading: false, connected: !!j.connected, user: j.user || null }))
      .catch(() => setState({ loading: false, connected: false, user: null }));
  };
  useEffect(refresh, []);
  return [state, refresh];
}
