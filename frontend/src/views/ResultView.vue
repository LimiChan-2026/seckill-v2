<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, CheckCircle2, Clock3, XCircle } from '@lucide/vue'

import { getSeckillResult, isSessionError } from '../services/api'
import { formatDate, formatMoney } from '../utils/date'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const status = ref(0)
const order = ref(null)
const goods = ref(null)
const error = ref('')

async function loadResult() {
  const goodsId = route.query.goodsId
  if (!goodsId) {
    error.value = '缺少商品参数'
    loading.value = false
    return
  }

  try {
    const result = await getSeckillResult(goodsId)
    if (isSessionError(result)) {
      router.replace('/login')
      return
    }
    if (result.code !== 200) {
      error.value = result.message || '结果查询失败'
      return
    }

    status.value = result.obj.status
    order.value = result.obj.order || null
    goods.value = result.obj.goods || null
  } catch (err) {
    error.value = err.message || '结果查询失败'
  } finally {
    loading.value = false
  }
}

onMounted(loadResult)
</script>

<template>
  <main class="app-shell result-shell">
    <header class="topbar">
      <button class="ghost-button" type="button" @click="router.push('/goods')">
        <ArrowLeft :size="18" aria-hidden="true" />
        <span>返回商品</span>
      </button>
    </header>

    <section v-if="loading" class="state-panel">结果查询中</section>
    <section v-else-if="error" class="state-panel error">{{ error }}</section>

    <section v-else class="result-panel">
      <div v-if="status === 1" class="result-icon success">
        <CheckCircle2 :size="44" aria-hidden="true" />
      </div>
      <div v-else-if="status === 2" class="result-icon error">
        <XCircle :size="44" aria-hidden="true" />
      </div>
      <div v-else class="result-icon waiting">
        <Clock3 :size="44" aria-hidden="true" />
      </div>

      <h1 v-if="status === 1">秒杀成功</h1>
      <h1 v-else-if="status === 2">库存不足</h1>
      <h1 v-else>排队中</h1>

      <div v-if="order && goods" class="order-summary">
        <img :src="goods.goodsImg" :alt="goods.goodsName" />
        <div>
          <h2>{{ goods.goodsName }}</h2>
          <p>{{ formatMoney(order.goodsPrice) }}</p>
          <p>下单时间 {{ formatDate(order.createDate) }}</p>
        </div>
      </div>
    </section>
  </main>
</template>
