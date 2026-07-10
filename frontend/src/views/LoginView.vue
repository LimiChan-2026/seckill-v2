<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import md5 from 'js-md5'
import { LockKeyhole, LogIn, Smartphone, UserPlus, UserRound } from '@lucide/vue'

import { login, register } from '../services/api'

const router = useRouter()
const mode = ref('login')
const mobile = ref('')
const nickname = ref('')
const password = ref('')
const confirmPassword = ref('')
const loading = ref(false)
const error = ref('')
const notice = ref('')
const passwordSalt = '4tIY5VcX'

const isRegistering = computed(() => mode.value === 'register')
const canSubmit = computed(() => {
  if (!mobile.value.trim() || !password.value) {
    return false
  }
  return !isRegistering.value || (nickname.value.trim() && confirmPassword.value)
})

function setMode(nextMode) {
  mode.value = nextMode
  password.value = ''
  confirmPassword.value = ''
  error.value = ''
  notice.value = ''
}

function toMidPassword(value) {
  const salted = `${passwordSalt.charAt(0)}${value}${passwordSalt.charAt(6)}`
  return md5(salted)
}

async function submit() {
  if (!canSubmit.value || loading.value) {
    return
  }

  loading.value = true
  error.value = ''
  notice.value = ''

  try {
    const midPassword = toMidPassword(password.value)
    if (!isRegistering.value) {
      const result = await login(mobile.value.trim(), midPassword)
      if (result.code === 200) {
        router.replace('/goods')
        return
      }
      error.value = result.message || '登录失败'
      return
    }

    if (password.value !== confirmPassword.value) {
      error.value = '两次输入的密码不一致'
      return
    }

    const result = await register(mobile.value.trim(), nickname.value.trim(), midPassword)
    if (result.code === 200) {
      mode.value = 'login'
      password.value = ''
      confirmPassword.value = ''
      notice.value = '注册成功，请登录'
      return
    }
    error.value = result.code === 500215 ? '该手机号已注册' : '注册失败，请稍后重试'
  } catch (err) {
    error.value = err.message || '请求失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="auth-shell">
    <section class="login-panel" :class="{ 'register-panel': isRegistering }">
      <div class="brand-block">
        <p class="eyebrow">SECKILL</p>
        <h1>秒杀商城</h1>
        <p class="brand-copy">高并发抢购演示系统</p>
      </div>

      <form class="login-form" @submit.prevent="submit">
        <div class="auth-mode" role="tablist" aria-label="账户操作">
          <button
            class="auth-mode-button"
            :class="{ active: !isRegistering }"
            type="button"
            role="tab"
            :aria-selected="!isRegistering"
            @click="setMode('login')"
          >
            登录
          </button>
          <button
            class="auth-mode-button"
            :class="{ active: isRegistering }"
            type="button"
            role="tab"
            :aria-selected="isRegistering"
            @click="setMode('register')"
          >
            注册
          </button>
        </div>

        <label v-if="isRegistering" class="field">
          <span>昵称</span>
          <div class="input-shell">
            <UserRound :size="18" aria-hidden="true" />
            <input v-model="nickname" autocomplete="nickname" maxlength="20" placeholder="请输入昵称" />
          </div>
        </label>

        <label class="field">
          <span>手机号</span>
          <div class="input-shell">
            <Smartphone :size="18" aria-hidden="true" />
            <input v-model="mobile" autocomplete="username" inputmode="numeric" maxlength="11" placeholder="请输入手机号" />
          </div>
        </label>

        <label class="field">
          <span>密码</span>
          <div class="input-shell">
            <LockKeyhole :size="18" aria-hidden="true" />
            <input
              v-model="password"
              :autocomplete="isRegistering ? 'new-password' : 'current-password'"
              type="password"
              placeholder="请输入密码"
            />
          </div>
        </label>

        <label v-if="isRegistering" class="field">
          <span>确认密码</span>
          <div class="input-shell">
            <LockKeyhole :size="18" aria-hidden="true" />
            <input v-model="confirmPassword" autocomplete="new-password" type="password" placeholder="请再次输入密码" />
          </div>
        </label>

        <p v-if="error" class="form-error">{{ error }}</p>
        <p v-if="notice" class="form-note">{{ notice }}</p>

        <button class="primary-action" type="submit" :disabled="!canSubmit || loading">
          <UserPlus v-if="isRegistering" :size="18" aria-hidden="true" />
          <LogIn v-else :size="18" aria-hidden="true" />
          <span>{{ loading ? '提交中' : isRegistering ? '注册' : '登录' }}</span>
        </button>
      </form>
    </section>
  </main>
</template>
