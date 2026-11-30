import DefaultTheme from 'vitepress/theme'
import Layout from './components/Layout.vue'
import Home from './components/Home.vue'
import './custom.css'

export default {
  extends: DefaultTheme,
  Layout,
  enhanceApp({ app }) {
    app.component('Home', Home)
  },
}
