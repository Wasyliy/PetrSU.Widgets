'use client';

import { useId } from 'react';

// Плавно движущаяся синусоида прогресса пары (GPU transform-only анимация)
export default function WavyProgress({ percent = 50, animated = true }) {
  const clipId = useId();
  const clamped = Math.max(4, Math.min(100, Number(percent) || 0));
  const splitX = (clamped / 100) * 300;

  // Длина одной полной волны = 24px. Рисуем с запасом (-24..324) для бесшовного сдвига на 24px
  const pts = [];
  const amp = 3.2;
  const period = 24;
  for (let x = -period; x <= 324; x += 2) {
    const y = 8 + Math.sin((x / period) * Math.PI * 2) * amp;
    pts.push(`${x.toFixed(1)},${y.toFixed(1)}`);
  }
  const wavePath = `M ${pts.join(' L ')}`;

  return (
    <svg
      className="wavy-progress"
      viewBox="0 0 304 16"
      preserveAspectRatio="none"
      aria-hidden="true"
    >
      <defs>
        <clipPath id={clipId}>
          <rect x="2" y="0" width={Math.max(4, splitX - 2)} height="16" />
        </clipPath>
      </defs>

      {/* Оставшаяся прямая линия */}
      <line
        x1={Math.min(298, splitX + 4)}
        y1="8"
        x2="300"
        y2="8"
        stroke="currentColor"
        strokeOpacity="0.28"
        strokeWidth="2.4"
        strokeLinecap="round"
      />
      <circle cx="300" cy="8" r="2" fill="currentColor" fillOpacity="0.45" />

      {/* Плавно бегущая синусоида внутри активного участка */}
      <g clipPath={`url(#${clipId})`}>
        <path
          className={animated ? 'wavy-path-moving' : ''}
          d={wavePath}
          fill="none"
          stroke="currentColor"
          strokeWidth="2.6"
          strokeLinecap="round"
          strokeLinejoin="round"
        />
      </g>
    </svg>
  );
}
