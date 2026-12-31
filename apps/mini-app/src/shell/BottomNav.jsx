import React from "react";
import { shellTheme } from "./theme.js";

/**
 * @param {{
 *   tab: string,
 *   onChange: (tab: string) => void,
 * }} props
 */
export function BottomNav({ tab, onChange }) {
  return (
    <nav
      aria-label="Điều hướng chính"
      style={{
        position: "fixed",
        left: 0,
        right: 0,
        bottom: 0,
        maxWidth: 448,
        margin: "0 auto",
        background: shellTheme.bg,
        borderTop: `1px solid ${shellTheme.border}`,
        padding: "0 8px",
      }}
    >
      <ul
        style={{
          display: "grid",
          gridTemplateColumns: "repeat(4, 1fr)",
          listStyle: "none",
          margin: 0,
          padding: 0,
          textAlign: "center",
        }}
      >
        <NavItem
          active={tab === "home"}
          label="Trang chủ"
          onClick={() => onChange("home")}
          icon={<HomeIcon />}
        />
        <NavItem
          active={tab === "reports"}
          label="Phản ánh"
          onClick={() => onChange("reports")}
          icon={<ReportsIcon />}
        />
        <NavItem
          active={tab === "notifications"}
          label="Thông báo"
          onClick={() => onChange("notifications")}
          icon={<BellIcon />}
        />
        <NavItem
          active={tab === "profile"}
          label="Hồ sơ"
          onClick={() => onChange("profile")}
          icon={<ProfileIcon />}
        />
      </ul>
    </nav>
  );
}

/**
 * @param {{ active: boolean, label: string, onClick: () => void, icon: React.ReactNode }} props
 */
function NavItem({ active, label, onClick, icon }) {
  const color = active ? shellTheme.terracotta : shellTheme.tabMuted;
  return (
    <li>
      <button
        type="button"
        aria-current={active ? "page" : undefined}
        onClick={onClick}
        style={{
          display: "flex",
          flexDirection: "column",
          alignItems: "center",
          gap: 4,
          width: "100%",
          border: 0,
          background: "transparent",
          color,
          padding: "8px 0 10px",
          minHeight: 64,
          justifyContent: "center",
          cursor: "pointer",
        }}
      >
        {icon}
        <span style={{ fontSize: 11, fontWeight: active ? 600 : 500 }}>{label}</span>
      </button>
    </li>
  );
}

function HomeIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" aria-hidden="true">
      <path d="M3 9.5L12 3l9 6.5V20a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1V9.5z" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

function ReportsIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true">
      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" strokeLinecap="round" strokeLinejoin="round" />
      <polyline points="14 2 14 8 20 8" strokeLinecap="round" strokeLinejoin="round" />
      <line x1="8" x2="16" y1="13" y2="13" strokeLinecap="round" />
      <line x1="8" x2="13" y1="17" y2="17" strokeLinecap="round" />
    </svg>
  );
}

function BellIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true">
      <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9" strokeLinecap="round" strokeLinejoin="round" />
      <path d="M13.73 21a2 2 0 0 1-3.46 0" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

function ProfileIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true">
      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" strokeLinecap="round" strokeLinejoin="round" />
      <circle cx="12" cy="7" r="4" />
    </svg>
  );
}
