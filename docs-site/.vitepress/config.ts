import { defineConfig } from 'vitepress'

export default defineConfig({
  base: '/liuli-clash-pro/',
  title: '琉璃 Clash Pro',
  cleanUrls: true,
  lastUpdated: true,
  head: [
    ['link', { rel: 'icon', href: '/liuli-clash-pro/icon.png' }],
    ['meta', { name: 'theme-color', content: '#7c5cff' }],
    ['meta', { name: 'color-scheme', content: 'light dark' }],
    ['meta', { property: 'og:title', content: '琉璃 Clash Pro 文档' }],
    ['meta', { property: 'og:description', content: '基于 Clash Meta for Android 的社区二次创作版本' }],
  ],
  markdown: {
    image: { lazyLoading: true },
  },
  themeConfig: {
    logo: '/icon.png',
    socialLinks: [{ icon: 'github', link: 'https://github.com/csc751/liuli-clash-pro' }],
    search: {
      provider: 'local',
      options: {
        translations: {
          button: { buttonText: '搜索文档', buttonAriaLabel: '搜索文档' },
          modal: {
            noResultsText: '没有找到相关内容',
            resetButtonTitle: '清除查询',
            footer: { selectText: '选择', navigateText: '切换', closeText: '关闭' },
          },
        },
      },
    },
  },
  locales: {
    root: {
      label: '简体中文',
      lang: 'zh-CN',
      title: '琉璃 Clash Pro',
      description: '基于 Clash Meta for Android 的社区二次创作版本 · 液态玻璃底栏 · miuix 风格首页 · 内置壁纸',
      themeConfig: {
        outline: { level: [2, 3], label: '页面导航' },
        docFooter: { prev: '上一页', next: '下一页' },
        returnToTopLabel: '回到顶部',
        sidebarMenuLabel: '菜单',
        darkModeSwitchLabel: '主题',
        langMenuLabel: '切换语言',
        nav: [
          { text: '首页', link: '/' },
          { text: '更新日志', link: '/changelog' },
          { text: '功能导览', link: '/guide/features' },
          { text: '使用教程', link: '/guide/usage' },
          { text: '安装', link: '/guide/install' },
          { text: '常见问题', link: '/guide/faq' },
        ],
        sidebar: {
          '/guide/': [
            {
              text: '入门',
              items: [
                { text: '功能导览', link: '/guide/features' },
                { text: '安装', link: '/guide/install' },
              ],
            },
            {
              text: '使用',
              items: [
                { text: '使用教程', link: '/guide/usage' },
                { text: '界面说明', link: '/guide/ui' },
              ],
            },
            {
              text: '更多',
              items: [
                { text: '常见问题', link: '/guide/faq' },
                { text: '构建与部署', link: '/guide/build' },
              ],
            },
          ],
        },
        footer: {
          message: '基于 GPL-3.0 许可发布',
          copyright: `Copyright © ${new Date().getFullYear()} 忆星河 · 琉璃 Clash Pro`,
        },
      },
    },
    en: {
      label: 'English',
      lang: 'en-US',
      link: '/en/',
      title: 'Liuli Clash Pro',
      description: 'A community fork of Clash Meta for Android · liquid glass bar · miuix home · built-in wallpaper',
      themeConfig: {
        outline: { level: [2, 3], label: 'On this page' },
        docFooter: { prev: 'Previous page', next: 'Next page' },
        returnToTopLabel: 'Return to top',
        sidebarMenuLabel: 'Menu',
        darkModeSwitchLabel: 'Appearance',
        langMenuLabel: 'Change language',
        nav: [
          { text: 'Home', link: '/en/' },
          { text: 'Changelog', link: '/en/changelog' },
          { text: 'Features', link: '/en/guide/features' },
          { text: 'Usage', link: '/en/guide/usage' },
          { text: 'Install', link: '/en/guide/install' },
          { text: 'FAQ', link: '/en/guide/faq' },
        ],
        sidebar: {
          '/en/guide/': [
            {
              text: 'Getting Started',
              items: [
                { text: 'Features', link: '/en/guide/features' },
                { text: 'Install', link: '/en/guide/install' },
              ],
            },
            {
              text: 'Usage',
              items: [
                { text: 'How to Use', link: '/en/guide/usage' },
                { text: 'Interface', link: '/en/guide/ui' },
              ],
            },
            {
              text: 'More',
              items: [
                { text: 'FAQ', link: '/en/guide/faq' },
                { text: 'Build & Deploy', link: '/en/guide/build' },
              ],
            },
          ],
        },
        footer: {
          message: 'Released under the GPL-3.0 License',
          copyright: `Copyright © ${new Date().getFullYear()} 忆星河 · Liuli Clash Pro`,
        },
      },
    },
  },
})
