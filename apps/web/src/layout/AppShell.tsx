import { useState } from 'react';
import { Button, Drawer, Layout, Menu, type MenuProps } from 'antd';
import { Link, Outlet, matchPath, useLocation, useNavigate } from 'react-router';

import type { WebRole, WebScreen } from '../app/roles';
import { webRoleLabels } from '../app/roles';

interface AppShellProps {
  role: WebRole;
  screens: readonly WebScreen[];
}

function toScreenPath(path: string): string {
  if (!path) {
    return '/';
  }
  return path.startsWith('/') ? path : `/${path}`;
}

function findBestMatchingScreen(
  screens: readonly WebScreen[],
  pathname: string,
  exactOnly: boolean,
): WebScreen | undefined {
  const exactMatch = screens.find(
    (screen) => matchPath({ path: toScreenPath(screen.path), end: true }, pathname) !== null,
  );
  if (exactMatch || exactOnly) {
    return exactMatch;
  }

  return screens
    .filter((screen) => toScreenPath(screen.path) !== '/')
    .sort((a, b) => toScreenPath(b.path).length - toScreenPath(a.path).length)
    .find(
      (screen) =>
        matchPath({ path: toScreenPath(screen.path), end: false }, pathname) !== null,
    );
}

function AlertBandSlot({ role }: { role: WebRole }) {
  if (role === 'WARD_LEADER') {
    return null;
  }

  return <div className="alert-band-slot" data-testid="alert-band-slot" />;
}

function NotificationSlot({ role }: { role: WebRole }) {
  return (
    <div
      className="notification-slot"
      aria-label="Vùng thông báo"
      data-testid="notification-slot"
    >
      {role === 'WARD_OFFICER' ? (
        <Button type="text" disabled aria-label="Thông báo, sẽ có trong Epic 9">
          Thông báo
        </Button>
      ) : null}
    </div>
  );
}

export function AppShell({ role, screens }: AppShellProps) {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const location = useLocation();
  const navigate = useNavigate();

  const menuScreens = screens.filter((screen) => screen.inMenu !== false);
  const menuItems: MenuProps['items'] = [
    ...menuScreens.map((screen) => ({
      key: toScreenPath(screen.path),
      label: screen.label,
    })),
    { key: '/about', label: 'Giới thiệu' },
  ];
  const isAboutPage = location.pathname === '/about';
  const activeScreen = isAboutPage
    ? undefined
    : findBestMatchingScreen(screens, location.pathname, true);
  const activeMenuScreen = isAboutPage
    ? undefined
    : findBestMatchingScreen(menuScreens, location.pathname, false);
  const selectedKey = isAboutPage
    ? '/about'
    : activeMenuScreen
      ? toScreenPath(activeMenuScreen.path)
      : '';
  const pageTitle = isAboutPage
    ? 'Giới thiệu'
    : (activeScreen?.label ?? 'Không tìm thấy trang');

  function handleMenuClick(key: string) {
    void navigate(key);
    setMobileMenuOpen(false);
  }

  const menu = (
    <Menu
      mode="inline"
      items={menuItems}
      selectedKeys={selectedKey ? [selectedKey] : []}
      onClick={({ key }) => handleMenuClick(key)}
    />
  );

  return (
    <div className="web-shell">
      <AlertBandSlot role={role} />
      <Layout className="web-layout">
        <Layout.Sider
          className="desktop-sider"
          width={240}
          breakpoint="md"
          collapsedWidth={0}
          trigger={null}
        >
          <div className="brand-block">
            <strong>WRMS</strong>
            <span>Phường Hòa Xuân</span>
          </div>
          {menu}
        </Layout.Sider>
        <Layout>
          <Layout.Header className="web-header">
            <Button
              className="mobile-menu-trigger"
              onClick={() => setMobileMenuOpen(true)}
              aria-label="Mở menu"
            >
              Menu
            </Button>
            <div className="header-title">
              <h1>{pageTitle}</h1>
              <span>{webRoleLabels[role]}</span>
            </div>
            <NotificationSlot role={role} />
          </Layout.Header>
          <Layout.Content className="web-content">
            <main id="main-content">
              <Outlet />
            </main>
          </Layout.Content>
        </Layout>
      </Layout>
      <Drawer
        title={
          <Link to="/" onClick={() => setMobileMenuOpen(false)}>
            WRMS · Phường Hòa Xuân
          </Link>
        }
        placement="left"
        size={240}
        open={mobileMenuOpen}
        onClose={() => setMobileMenuOpen(false)}
        className="mobile-menu-drawer"
      >
        {menu}
      </Drawer>
    </div>
  );
}
