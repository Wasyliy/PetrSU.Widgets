'use client';

import { useState } from 'react';
import GroupPicker from './GroupPicker';
import { useFriends, useSettings } from '../lib/hooks';

function initials(name) {
  const parts = String(name || '').trim().split(/\s+/).filter(Boolean);
  if (parts.length >= 2) return (parts[0][0] + parts[1][0]).toUpperCase();
  return (parts[0] || 'Я').slice(0, 2).toUpperCase();
}

export default function ScheduleSwitcher({ open, onClose }) {
  const [settings, saveSettings] = useSettings();
  const { friends, addFriend, removeFriend } = useFriends();
  const [adding, setAdding] = useState(false);
  const [friendName, setFriendName] = useState('');
  const [pickedGroup, setPickedGroup] = useState('');

  if (!open || !settings) return null;

  const activeGroup = settings.viewingGroup || settings.group;
  const activeId = settings.viewingFriendId || 'me';

  const selectMe = () => {
    saveSettings({ viewingGroup: null, viewingFriendId: null, viewingFriendName: null });
    onClose();
  };

  const selectFriend = (f) => {
    saveSettings({ viewingGroup: f.group, viewingFriendId: f.id, viewingFriendName: f.name });
    onClose();
  };

  const handleAdd = () => {
    if (!pickedGroup) return;
    const created = addFriend(friendName || `Группа ${pickedGroup}`, pickedGroup);
    setFriendName('');
    setPickedGroup('');
    setAdding(false);
    if (created) selectFriend(created);
  };

  return (
    <div className="sheet-backdrop" role="dialog" aria-modal="true" aria-label="Чьё расписание" onClick={onClose}>
      <div className="sheet-card" onClick={(e) => e.stopPropagation()}>
        <div className="row-between" style={{ marginBottom: 14 }}>
          <h2 style={{ fontSize: 18, fontWeight: 600 }}>Чьё расписание</h2>
          <button type="button" className="icon-btn" onClick={onClose} aria-label="Закрыть">
            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round">
              <path d="M6 6l12 12M18 6 6 18" />
            </svg>
          </button>
        </div>

        {!adding ? (
          <div className="stack-sm">
            <div className="sheet-list">
              <button
                type="button"
                className={'sheet-person' + (activeId === 'me' ? ' active' : '')}
                onClick={selectMe}
              >
                <span className="avatar-badge me">Я</span>
                <span style={{ flex: 1, minWidth: 0, textAlign: 'left' }}>
                  <span className="row-title" style={{ display: 'block' }}>Моё</span>
                  <span className="xsmall muted mono">группа {settings.group}</span>
                </span>
                {activeId === 'me' && (
                  <span className="check-circle" aria-hidden="true">✓</span>
                )}
              </button>

              {friends.map((f) => {
                const isSelected = activeId === f.id;
                return (
                  <div key={f.id} className={'sheet-person' + (isSelected ? ' active' : '')}>
                    <button
                      type="button"
                      className="sheet-person-main"
                      onClick={() => selectFriend(f)}
                    >
                      <span className="avatar-badge">{initials(f.name)}</span>
                      <span style={{ flex: 1, minWidth: 0, textAlign: 'left' }}>
                        <span className="row-title truncate" style={{ display: 'block' }}>{f.name}</span>
                        <span className="xsmall muted mono">группа {f.group}</span>
                      </span>
                    </button>
                    <div className="row" style={{ gap: 6 }}>
                      {isSelected && <span className="check-circle" aria-hidden="true">✓</span>}
                      <button
                        type="button"
                        className="xsmall muted btn-text"
                        style={{ padding: '4px 6px' }}
                        onClick={() => {
                          if (isSelected) saveSettings({ viewingGroup: null, viewingFriendId: null, viewingFriendName: null });
                          removeFriend(f.id);
                        }}
                        aria-label={`Удалить ${f.name}`}
                      >
                        ✕
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>

            <button type="button" className="btn btn-primary btn-block" onClick={() => setAdding(true)}>
              Добавить друга или другую группу
            </button>

            <p className="xsmall muted" style={{ margin: 0, lineHeight: 1.5 }}>
              ПетрГУ не публикует открытые списки ФИО студентов по группам (152-ФЗ), поэтому
              вы можете сохранить имя друга и его группу — переключение работает мгновенно.
            </p>
          </div>
        ) : (
          <div className="stack-sm">
            <div className="field">
              <label className="label" htmlFor="friend-name">Имя или ФИО (необязательно)</label>
              <input
                id="friend-name"
                className="input"
                placeholder="Например: Волкова Мария"
                value={friendName}
                onChange={(e) => setFriendName(e.target.value)}
              />
            </div>

            <div className="field">
              <span className="label">
                Группа ПетрГУ {pickedGroup ? `(выбрано: ${pickedGroup})` : ''}
              </span>
              <GroupPicker selected={pickedGroup} onSelect={setPickedGroup} height={180} />
            </div>

            <div className="row" style={{ gap: 8 }}>
              <button type="button" className="btn" style={{ flex: 1 }} onClick={() => setAdding(false)}>
                Назад
              </button>
              <button
                type="button"
                className="btn btn-primary"
                style={{ flex: 1 }}
                disabled={!pickedGroup}
                onClick={handleAdd}
              >
                Сохранить и открыть
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
