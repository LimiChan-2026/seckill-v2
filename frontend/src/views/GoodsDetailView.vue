<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, RefreshCw, ShieldCheck, ShoppingCart } from '@lucide/vue'

import {
  doSeckill,
  getCaptchaUrl,
  getGoodsDetail,
  getSeckillPath,
  getSeckillResult,
  isSeckillWaiting,
  isSessionError,
} from '../services/api'
import { formatDate, formatMoney } from '../utils/date'

const props = defineProps({
  goodsId: {
    type: String,
    required: true,
  },
})

const router = useRouter()
const goods = ref(null)
const user = ref(null)
const remainSeconds = ref(0)
const secKillStatus = ref(1)
const captcha = ref('')
const captchaUrl = ref('')
const loading = ref(true)
const submitting = ref(false)
const message = ref('')
const error = ref('')
let countdownTimer = null
let resultTimer = null
let pollCount = 0

const statusText = computed(() => {
  if (secKillStatus.value === 0) {
    return `距离开始 ${remainSeconds.value} 秒`
  }
  if (secKillStatus.value === 2) {
    return '秒杀已结束'
  }
  return '秒杀进行中'
})

const canBuy = computed(() => secKillStatus.value === 1 && captcha.value.trim() && !submitting.value)

async function loadDetail() {
  loading.value = true
  error.value = ''
  message.value = ''

  try {
    const result = await getGoodsDetail(props.goodsId)
    if (isSessionError(result)) {
      router.replace('/login')
      return
    }
    if (result.code !== 200) {
      error.value = result.message || '商品详情加载失败'
      return
    }

    goods.value = result.obj.goods
    user.value = result.obj.user
    secKillStatus.value = result.obj.secKillStatus
    remainSeconds.value = result.obj.remainSeconds
    refreshCaptcha()
    startCountdown()
  } catch (err) {
    error.value = err.message || '商品详情加载失败'
  } finally {
    loading.value = false
  }
}

function startCountdown() {
  window.clearInterval(countdownTimer)
  if (remainSeconds.value <= 0) {
    return
  }

  countdownTimer = window.setInterval(() => {
    remainSeconds.value -= 1
    if (remainSeconds.value <= 0) {
      window.clearInterval(countdownTimer)
      remainSeconds.value = 0
      secKillStatus.value = 1
      refreshCaptcha()
    }
  }, 1000)
}

function refreshCaptcha() {
  if (secKillStatus.value === 1) {
    captchaUrl.value = getCaptchaUrl(props.goodsId)
  }
}

async function submitSeckill() {
  if (!canBuy.value) {
    return
  }

  submitting.value = true
  error.value = ''
  message.value = ''

  try {
    const pathResult = await getSeckillPath(props.goodsId, captcha.value.trim())
    if (isSessionError(pathResult)) {
      router.replace('/login')
      return
    }
    if (pathResult.code !== 200) {
      error.value = pathResult.message || '验证码校验失败'
      refreshCaptcha()
      return
    }

    const seckillResult = await doSeckill(pathResult.obj, props.goodsId)
    if (isSeckillWaiting(seckillResult) || seckillResult.code === 200) {
      message.value = seckillResult.message || '排队中'
      pollResult()
      return
    }

    error.value = seckillResult.message || '秒杀失败'
    refreshCaptcha()
  } catch (err) {
    error.value = err.message || '秒杀请求失败'
  } finally {
    submitting.value = false
  }
}

function pollResult() {
  window.clearInterval(resultTimer)
  pollCount = 0
  resultTimer = window.setInterval(async () => {
    pollCount += 1
    try {
      const result = await getSeckillResult(props.goodsId)
      if (isSessionError(result)) {
        window.clearInterval(resultTimer)
        router.replace('/login')
        return
      }
      if (result.code !== 200) {
        message.value = result.message || '结果查询中'
        return
      }

      const status = result.obj.status
      if (status === 1) {
        window.clearInterval(resultTimer)
        router.push(`/result?goodsId=${props.goodsId}`)
      } else if (status === 2) {
        window.clearInterval(resultTimer)
        error.value = '库存不足'
      } else {
        message.value = '排队中'
      }
    } catch (err) {
      message.value = err.message || '结果查询中'
    }

    if (pollCount >= 30) {
      window.clearInterval(resultTimer)
      message.value = '仍在排队中'
    }
  }, 1200)
}

onMounted(loadDetail)

onBeforeUnmount(() => {
  window.clearInterval(countdownTimer)
  window.clearInterval(resultTimer)
})
</script>

<template>
  <main class="app-shell detail-shell">
    <header class="topbar">
      <button class="ghost-button" type="button" @click="router.push('/goods')">
        <ArrowLeft :size="18" aria-hidden="true" />
        <span>返回</span>
      </button>
      <span v-if="user" class="user-pill">{{ user.nickname || user.id }}</span>
    </header>

    <section v-if="loading" class="state-panel">详情加载中</section>
    <section v-else-if="error && !goods" class="state-panel error">{{ error }}</section>

    <section v-else-if="goods" class="detail-layout">
      <div class="detail-media">
        <img :src="goods.goodsImg" :alt="goods.goodsName" />
      </div>

      <div class="detail-content">
        <p class="eyebrow">DETAIL</p>
        <h1>{{ goods.goodsName }}</h1>
        <p class="goods-title">{{ goods.goodsTitle }}</p>

        <div class="price-row large">
          <span class="seckill-price">{{ formatMoney(goods.seckillPrice) }}</span>
          <span class="origin-price">{{ formatMoney(goods.goodsPrice) }}</span>
        </div>

        <dl class="meta-grid">
          <div>
            <dt>库存</dt>
            <dd>{{ goods.stockCount }}</dd>
          </div>
          <div>
            <dt>开始时间</dt>
            <dd>{{ formatDate(goods.startDate) }}</dd>
          </div>
          <div>
            <dt>结束时间</dt>
            <dd>{{ formatDate(goods.endDate) }}</dd>
          </div>
          <div>
            <dt>状态</dt>
            <dd>{{ statusText }}</dd>
          </div>
        </dl>

        <div v-if="secKillStatus === 1" class="captcha-row">
          <img :src="captchaUrl" alt="验证码" @click="refreshCaptcha" />
          <input v-model="captcha" inputmode="numeric" placeholder="验证码" />
          <button class="icon-button" type="button" title="刷新验证码" @click="refreshCaptcha">
            <RefreshCw :size="18" aria-hidden="true" />
          </button>
        </div>

        <p v-if="message" class="form-note">
          <ShieldCheck :size="17" aria-hidden="true" />
          <span>{{ message }}</span>
        </p>
        <p v-if="error" class="form-error">{{ error }}</p>

        <button class="primary-action detail-action" type="button" :disabled="!canBuy" @click="submitSeckill">
          <ShoppingCart :size="18" aria-hidden="true" />
          <span>{{ submitting ? '提交中' : '立即秒杀' }}</span>
        </button>
      </div>
    </section>
  </main>
</template>
