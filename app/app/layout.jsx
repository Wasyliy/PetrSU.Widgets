import AppShell from '../../components/AppShell';

export const metadata = {
  title: 'PetrSU.Widgets — приложение',
};

export default function AppLayout({ children }) {
  return <AppShell>{children}</AppShell>;
}
