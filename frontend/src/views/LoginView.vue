<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import md5 from 'js-md5'
import { LockKeyhole, LogIn, Smartphone } from '@lucide/vue'

import { login } from '../services/api'

const router = useRouter()
const mobile = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')
const passwordSalt = '4tIY5VcX'

const canSubmit = computed(() => mobile.value.trim() && password.value)

async function submit() {
  if (!canSubmit.value || loading.value) {
    return
  }

  loading.value = true
  error.value = ''

  try {
    const salted = `${passwordSalt.charAt(0)}${password.value}${passwordSalt.charAt(6)}`
    const result = await login(mobile.value.trim(), md5(salted))
    if (result.code === 200) {
      router.replace('/goods')
      return
    }
    error.value = result.message || '登录失败'
  } catch (err) {
    error.value = err.message || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="auth-shell">
    <section class="login-panel">
      <div class="brand-block">
        <p class="eyebrow">SECKILL</p>
        <h1>秒杀商城</h1>
        <p class="brand-copy">高并发抢购演示系统</p>
      </div>

      <form class="login-form" @submit.prevent="submit">
        <label class="field">
          <span>手机号</span>
          <div class="input-shell">
            <Smartphone :size="18" aria-hidden="true" />
            <input v-model="mobile" autocomplete="username" inputmode="numeric" placeholder="请输入手机号" />
          </div>
        </label>

        <label class="field">
          <span>密码</span>
          <div class="input-shell">
            <LockKeyhole :size="18" aria-hidden="true" />
            <input v-model="password" autocomplete="current-password" type="password" placeholder="请输入密码" />
          </div>
        </label>

        <p v-if="error" class="form-error">{{ error }}</p>

        <button class="primary-action" type="submit" :disabled="!canSubmit || loading">
          <LogIn :size="18" aria-hidden="true" />
          <span>{{ loading ? '登录中' : '登录' }}</span>
        </button>
      </form>
    </section>
  </main>
</template>
