import './globals.css';
import RegisterSW from '../components/RegisterSW';

export const metadata = {
  title: 'PetrSU.Widgets — расписание, карта ГК, кабинет ИАИС и MCP для ПетрГУ',
  description:
    'Неофициальное приложение для студентов ПетрГУ: расписание всех групп, чужое расписание друзей, схема этажей ГК, кабинет ИАИС, Агент и MCP-сервер.',
  manifest: '/manifest.webmanifest',
  icons: {
    icon: '/icons/icon-192.png',
    apple: '/icons/apple-touch-icon.png',
  },
  appleWebApp: {
    capable: true,
    title: 'PetrSU.Widgets',
    statusBarStyle: 'black-translucent',
  },
};

export const viewport = {
  width: 'device-width',
  initialScale: 1,
  maximumScale: 5,
  viewportFit: 'cover',
  themeColor: '#111216',
};

export default function RootLayout({ children }) {
  return (
    <html lang="ru" data-theme="dark" suppressHydrationWarning>
      <head>
        <link rel="stylesheet" href="/fonts/fonts.css" />
        <link rel="preload" href="/fonts/GolosText-500-cyrillic.woff2" as="font" type="font/woff2" crossOrigin="anonymous" />
        <link rel="preload" href="/fonts/GolosText-600-cyrillic.woff2" as="font" type="font/woff2" crossOrigin="anonymous" />
        <link rel="preload" href="/fonts/JetBrainsMono-400-cyrillic.woff2" as="font" type="font/woff2" crossOrigin="anonymous" />
        <script
          dangerouslySetInnerHTML={{
            __html: `try{var t=localStorage.getItem('petrsu_theme');if(t==='light'){delete document.documentElement.dataset.theme}else{document.documentElement.dataset.theme='dark'}}catch(e){}`,
          }}
        />
      </head>
      <body>
        {children}
        <RegisterSW />
      </body>
    </html>
  );
}
