import type { ThemeConfig } from 'antd';

export const webTheme: ThemeConfig = {
  token: {
    colorPrimary: '#B4481F',
    colorPrimaryHover: '#B4481F',
    colorPrimaryBorder: '#B4481F',
    colorLink: '#B4481F',
    colorLinkHover: '#B4481F',
    colorTextBase: '#271C14',
    colorTextSecondary: '#6B5C4C',
    colorBgLayout: '#FFFCF5',
    colorBgContainer: '#FFFFFF',
    colorBorder: '#94836F',
    colorBorderSecondary: '#EBE1CE',
    colorSuccess: '#2A6A38',
    colorWarning: '#8A3A1A',
    colorError: '#A33224',
    colorInfo: '#256A72',
    fontFamily:
      '-apple-system, BlinkMacSystemFont, "Segoe UI", "Noto Sans", sans-serif',
    fontSize: 16,
    fontSizeSM: 14,
    controlHeight: 44,
    controlHeightSM: 36,
    borderRadius: 12,
    borderRadiusLG: 14,
    borderRadiusSM: 10,
    boxShadow: 'none',
    boxShadowSecondary: 'none',
  },
  components: {
    Layout: {
      bodyBg: '#FFFCF5',
      headerBg: '#FFFCF5',
      headerHeight: 64,
      siderBg: '#FFFCF5',
    },
    Menu: {
      itemHeight: 44,
      itemSelectedBg: '#FBEFE6',
      itemSelectedColor: '#B4481F',
    },
  },
};
