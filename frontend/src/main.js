import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'

import App from './App.vue'
import GoodsDetailView from './views/GoodsDetailView.vue'
import GoodsListView from './views/GoodsListView.vue'
import LoginView from './views/LoginView.vue'
import ResultView from './views/ResultView.vue'
import './styles.css'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/login' },
    { path: '/login', component: LoginView },
    { path: '/goods', component: GoodsListView },
    { path: '/goods/:goodsId', component: GoodsDetailView, props: true },
    { path: '/result', component: ResultView },
    { path: '/:pathMatch(.*)*', redirect: '/login' },
  ],
})

createApp(App).use(router).mount('#app')
