import { createApp } from 'vue'
import App from './App.vue'
import router from './router/index.js'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import axios from 'axios'
axios.defaults.baseURL = 'http://localhost:3100/';
axios.defaults.withCredentials = true
axios.defaults.headers.post['Content-Type'] = 'application/json';
import { createPinia } from 'pinia';

const vue = createApp(App)
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    vue.component(key, component)
}
// 创建并挂载Pinia
const pinia = createPinia();
vue.use(pinia);
vue.use(router)
vue.use(ElementPlus)
vue.mount('#app')