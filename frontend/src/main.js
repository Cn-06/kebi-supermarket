import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/theme-chalk/index.css'
import { loadingPlugin } from './utils/loading'
import './styles/global.css'

const app = createApp(App)
app.use(ElementPlus)
app.use(router)
app.use(loadingPlugin)
app.mount('#app')