import { createApp } from "vue";
import { registerSW } from 'virtual:pwa-register'

registerSW({ immediate: true })
import { createPinia } from "pinia";
import router from "./router";
import store from "./store";
import "./style.css";
import App from "./App.vue";
import * as filters from './filters'


const app = createApp(App);

app.use(createPinia()).use(router).use(store).mount("#app");

app.config.globalProperties.$filters = filters


