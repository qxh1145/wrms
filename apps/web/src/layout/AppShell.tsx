import { useState } from 'react';
import { Avatar, Button, Drawer, Dropdown, Layout, Menu, type MenuProps } from 'antd';
import { Link, Outlet, matchPath, useLocation, useNavigate } from 'react-router';

import type { MeProfile } from '../api/auth';
import type { WebRole, WebScreen } from '../app/roles';
import { webRoleLabels } from '../app/roles';
import { initialsOf } from '../utils/initials';

interface AppShellProps {
  role: WebRole;
  screens: readonly WebScreen[];
  user?: Pick<MeProfile, 'fullName' | 'username' | 'avatarUrl'>;
  onLogout?: () => void | Promise<void>;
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

export function AppShell({ role, screens, user, onLogout }: AppShellProps) {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [loggingOut, setLoggingOut] = useState(false);
  const location = useLocation();
  const navigate = useNavigate();

  const displayName = user?.fullName?.trim() || user?.username?.trim() || null;

  async function handleLogoutClick() {
    if (!onLogout || loggingOut) {
      return;
    }
    setLoggingOut(true);
    try {
      await onLogout();
    } catch {
      // Logout errors are handled by the caller; guard against unhandled promise rejections.
    } finally {
      setLoggingOut(false);
    }
  }

  const menuScreens = screens.filter((screen) => screen.inMenu !== false);
  const menuItems: MenuProps['items'] = [];
  const groupedMenus = new Map<
    string,
    {
      type: 'group';
      key: string;
      label: string;
      children: Array<{ key: string; label: string }>;
    }
  >();

  for (const screen of menuScreens) {
    const item = {
      key: toScreenPath(screen.path),
      label: screen.label,
    };
    if (!screen.menuGroup) {
      menuItems.push(item);
      continue;
    }
    let groupItem = groupedMenus.get(screen.menuGroup);
    if (!groupItem) {
      groupItem = {
        type: 'group',
        key: `group:${screen.menuGroup}`,
        label: screen.menuGroup,
        children: [],
      };
      groupedMenus.set(screen.menuGroup, groupItem);
      menuItems.push(groupItem);
    }
    groupItem.children.push(item);
  }
  menuItems.push({ key: '/about', label: 'Giới thiệu' });

  const isAboutPage = location.pathname === '/about';
  const isProfilePage = location.pathname === '/profile';
  const activeScreen =
    isAboutPage || isProfilePage
      ? undefined
      : findBestMatchingScreen(screens, location.pathname, true);
  const activeMenuScreen =
    isAboutPage || isProfilePage
      ? undefined
      : findBestMatchingScreen(menuScreens, location.pathname, false);
  const selectedKey = isAboutPage
    ? '/about'
    : activeMenuScreen
      ? toScreenPath(activeMenuScreen.path)
      : '';
  const pageTitle = isAboutPage
    ? 'Giới thiệu'
    : isProfilePage
      ? 'Hồ sơ'
      : (activeScreen?.label ?? 'Không tìm thấy trang');

  function handleMenuClick(key: string) {
    void navigate(key);
    setMobileMenuOpen(false);
  }

  const accountMenuItems: MenuProps['items'] = [
    { key: 'profile', label: 'Hồ sơ' },
    ...(onLogout ? [{ type: 'divider' as const }, { key: 'logout', label: 'Đăng xuất', disabled: loggingOut }] : []),
  ];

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
            <div className="header-actions">
              <NotificationSlot role={role} />
              {displayName || onLogout ? (
                <Dropdown
                  trigger={['click']}
                  menu={{
                    items: accountMenuItems,
                    onClick: ({ key }) => {
                      if (key === 'profile') {
                        void navigate('/profile');
                      } else if (key === 'logout') {
                        void handleLogoutClick();
                      }
                    },
                  }}
                >
                  <button
                    type="button"
                    className="header-account-btn"
                    aria-label={displayName ? `Tài khoản ${displayName}` : 'Tài khoản'}
                  >
                    <Avatar
                      size={28}
                      src={user?.avatarUrl ?? undefined}
                      alt={displayName ?? 'Tài khoản'}
                    >
                      {initialsOf(user?.fullName, user?.username)}
                    </Avatar>
                    {displayName ? (
                      <span className="header-user">{displayName}</span>
                    ) : (
                      <span className="header-user">Tài khoản</span>
                    )}
                  </button>
                </Dropdown>
              ) : null}
            </div>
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
