import { defineConfig } from 'vitepress'

const configuredBase = process.env.ORYXOS_SITE_BASE ?? '/oryxos/'
const BASE = configuredBase === '/'
  ? '/'
  : `/${configuredBase.replace(/^\/+|\/+$/g, '')}/`
const SITE_URL = (process.env.ORYXOS_SITE_URL ?? 'https://gxstax.github.io/oryxos').replace(/\/+$/, '')

export default defineConfig({
  title: 'OryxOS',
  titleTemplate: ':title · OryxOS',
  description: 'A Java-native Agent OS for private enterprise deployment.',
  base: BASE,
  cleanUrls: true,
  appearance: 'force-light',
  sitemap: {
    hostname: SITE_URL,
  },
  transformHead({ pageData }) {
    const path = pageData.relativePath
      .replace(/(^|\/)index\.md$/, '$1')
      .replace(/\.md$/, '')
    const canonicalUrl = `${SITE_URL}/${path}`

    return [
      ['link', { rel: 'canonical', href: canonicalUrl }],
      ['meta', { property: 'og:url', content: canonicalUrl }],
    ]
  },
  head: [
    ['link', { rel: 'icon', type: 'image/svg+xml', href: `${BASE}images/oryxos-logo.svg` }],
    ['meta', { name: 'theme-color', content: '#0f172a' }],
    ['meta', { property: 'og:type', content: 'website' }],
    ['meta', { property: 'og:site_name', content: 'OryxOS' }],
    ['meta', { name: 'twitter:card', content: 'summary_large_image' }],
  ],
  locales: {
    root: {
      label: 'English',
      lang: 'en-US',
    },
    zh: {
      label: '简体中文',
      lang: 'zh-CN',
      link: '/zh/',
    },
  },
  themeConfig: {
    logo: '/images/oryxos-logo.svg',
    siteTitle: false,
    nav: [
      { text: 'Home', link: '/' },
      { text: 'Docs', link: '/docs/introduction' },
      { text: 'Architecture', link: '/docs/architecture' },
      { text: 'Development', link: '/docs/development-status' },
      { text: 'GitHub', link: 'https://github.com/gxstax/oryxos' },
    ],
    socialLinks: [
      { icon: 'github', link: 'https://github.com/gxstax/oryxos' },
    ],
    sidebar: {
      '/docs/': [
        {
          text: 'OryxOS',
          items: [
            { text: 'Introduction', link: '/docs/introduction' },
            { text: 'Quick Start', link: '/docs/quick-start' },
            { text: 'Architecture', link: '/docs/architecture' },
            { text: 'Development Status', link: '/docs/development-status' },
          ],
        },
      ],
    },
    outline: { level: [2, 3], label: 'On this page' },
    docFooter: { prev: 'Previous page', next: 'Next page' },
    locales: {
      zh: {
        nav: [
          { text: '首页', link: '/zh/' },
          { text: '文档', link: '/zh/docs/introduction' },
          { text: '架构', link: '/zh/docs/architecture' },
          { text: '开发状态', link: '/zh/docs/development-status' },
          { text: 'GitHub', link: 'https://github.com/gxstax/oryxos' },
        ],
        sidebar: {
          '/zh/docs/': [
            {
              text: 'OryxOS',
              items: [
                { text: '项目介绍', link: '/zh/docs/introduction' },
                { text: '快速开始', link: '/zh/docs/quick-start' },
                { text: '系统架构', link: '/zh/docs/architecture' },
                { text: '开发状态', link: '/zh/docs/development-status' },
              ],
            },
          ],
        },
        outline: { level: [2, 3], label: '页面导航' },
        docFooter: { prev: '上一页', next: '下一页' },
      },
    },
  },
})
