'use client';

import { useEffect, useRef, useState } from 'react';
import QRCode from 'qrcode';

const PLATFORMS = [
  {
    id: 'android',
    label: 'Android',
    step: 'Откройте сайт в Chrome, нажмите меню (⋮) в правом верхнем углу и выберите «Установить приложение».',
  },
  {
    id: 'ios',
    label: 'iPhone',
    step: 'Откройте сайт в Safari, нажмите «Поделиться» внизу экрана и выберите «На экран “Домой”».',
  },
  {
    id: 'desktop',
    label: 'Компьютер',
    step: 'В Chrome или Edge нажмите значок установки в правой части адресной строки — приложение откроется в отдельном окне.',
  },
];

export default function InstallSection() {
  const [url, setUrl] = useState('');
  const [qr, setQr] = useState(null);
  const [installReady, setInstallReady] = useState(false);
  const [installed, setInstalled] = useState(false);
  const [platform, setPlatform] = useState('android');
  const deferredRef = useRef(null);

  useEffect(() => {
    setUrl(window.location.origin);
    setInstalled(window.matchMedia('(display-mode: standalone)').matches);

    const onPrompt = (e) => {
      e.preventDefault();
      deferredRef.current = e;
      setInstallReady(true);
    };
    const onInstalled = () => {
      setInstalled(true);
      setInstallReady(false);
    };
    window.addEventListener('beforeinstallprompt', onPrompt);
    window.addEventListener('appinstalled', onInstalled);
    return () => {
      window.removeEventListener('beforeinstallprompt', onPrompt);
      window.removeEventListener('appinstalled', onInstalled);
    };
  }, []);

  useEffect(() => {
    if (!url) return;
    let alive = true;
    QRCode.toDataURL(url, {
      width: 440,
      margin: 1,
      color: { dark: '#141518', light: '#ffffff' },
    })
      .then((d) => alive && setQr(d))
      .catch(() => {});
    return () => {
      alive = false;
    };
  }, [url]);

  const doInstall = async () => {
    const ev = deferredRef.current;
    if (!ev) return;
    ev.prompt();
    try {
      await ev.userChoice;
    } catch (e) {}
    deferredRef.current = null;
    setInstallReady(false);
  };

  const current = PLATFORMS.find((p) => p.id === platform) || PLATFORMS[0];

  return (
    <section className="land-section" id="install">
      <div className="land-container">
        <div className="install-card">
          <div className="stack-md">
            <div className="stack-xs">
              <h2 className="land-h2">Установка как PWA</h2>
              <p className="land-sub">
                Работает в браузере и ставится на домашний экран телефона: своя иконка,
                полноэкранный режим и офлайн-кеш последнего расписания.
              </p>
            </div>

            <div className="seg" style={{ maxWidth: 360 }} role="tablist" aria-label="Платформа установки">
              {PLATFORMS.map((p) => (
                <button
                  key={p.id}
                  type="button"
                  role="tab"
                  aria-selected={platform === p.id}
                  className={platform === p.id ? 'active' : ''}
                  onClick={() => setPlatform(p.id)}
                >
                  {p.label}
                </button>
              ))}
            </div>

            <p key={platform} className="small muted tab-panel" style={{ margin: 0, maxWidth: '54ch' }}>
              {current.step}
            </p>

            <div className="row" style={{ gap: 10, flexWrap: 'wrap' }}>
              {installed ? (
                <span className="pill success">Приложение установлено</span>
              ) : installReady ? (
                <button type="button" className="btn btn-primary" onClick={doInstall}>
                  Установить приложение
                </button>
              ) : (
                <span className="xsmall muted">
                  Для установки откройте ссылку на телефоне или через меню браузера
                </span>
              )}
            </div>
          </div>

          <div className="install-qr-col">
            <div className="qr-box">
              {qr ? (
                // eslint-disable-next-line @next/next/no-img-element
                <img src={qr} alt="QR-код для открытия приложения на телефоне" width="160" height="160" />
              ) : (
                <div className="skeleton" style={{ width: 160, height: 160, borderRadius: 8 }} />
              )}
            </div>
            <div className="xsmall muted center" style={{ marginTop: 10 }}>
              Наведите камеру телефона
              {url && (
                <div className="mono" style={{ marginTop: 2, color: 'var(--fg)' }}>
                  {url}
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
