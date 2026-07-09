<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { RefreshCw, ShoppingBag } from '@lucide/vue'

import { getGoodsList, isSessionError } from '../services/api'
import { formatMoney } from '../utils/date'

const router = useRouter()
const user = ref(null)
const goodsList = ref([])
const loading = ref(true)
const error = ref('')

async function loadGoods() {
  loading.value = true
  error.value = ''

  try {
    const result = await getGoodsList()
    if (isSessionError(result)) {
      router.replace('/login')
      return
    }
    if (result.code !== 200) {
      error.value = result.message || '商品加载失败'
      return
    }

    user.value = result.obj.user
    goodsList.value = result.obj.goodsList || []
  } catch (err) {
    error.value = err.message || '商品加载失败'
  } finally {
    loading.value = false
  }
}

function openGoods(goodsId) {
  router.push(`/goods/${goodsId}`)
}

onMounted(loadGoods)
</script>

<template>
  <main class="app-shell">
    <header class="topbar">
      <div>
        <p class="eyebrow">GOODS</p>
        <h1>秒杀商品</h1>
      </div>
      <div class="topbar-actions">
        <span v-if="user" class="user-pill">{{ user.nickname || user.id }}</span>
        <button class="icon-button" type="button" title="刷新商品" @click="loadGoods">
          <RefreshCw :size="18" aria-hidden="true" />
        </button>
      </div>
    </header>

    <section v-if="loading" class="state-panel">商品加载中</section>
    <section v-else-if="error" class="state-panel error">{{ error }}</section>

    <section v-else class="goods-grid" aria-label="秒杀商品列表">
      <article v-for="goods in goodsList" :key="goods.id" class="goods-card">
        <div class="goods-image">
          <img :src="goods.goodsImg" :alt="goods.goodsName" />
        </div>
        <div class="goods-body">
          <p class="stock-line">库存 {{ goods.stockCount }}</p>
          <h2>{{ goods.goodsName }}</h2>
          <p class="goods-title">{{ goods.goodsTitle }}</p>
          <div class="price-row">
            <span class="seckill-price">{{ formatMoney(goods.seckillPrice) }}</span>
            <span class="origin-price">{{ formatMoney(goods.goodsPrice) }}</span>
          </div>
          <button class="secondary-action" type="button" @click="openGoods(goods.id)">
            <ShoppingBag :size="17" aria-hidden="true" />
            <span>查看详情</span>
          </button>
        </div>
      </article>
    </section>
  </main>
</template>
