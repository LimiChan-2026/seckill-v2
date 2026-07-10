const SESSION_ERROR = 500503
const SECKILL_WAIT = 500504

async function request(url, options = {}) {
  const response = await fetch(url, {
    credentials: 'include',
    ...options,
    headers: {
      ...(options.headers || {}),
    },
  })

  const contentType = response.headers.get('content-type') || ''
  if (!contentType.includes('application/json')) {
    throw new Error('服务端返回了非 JSON 响应')
  }

  return response.json()
}

function formBody(data) {
  const body = new URLSearchParams()
  Object.entries(data).forEach(([key, value]) => {
    if (value !== undefined && value !== null) {
      body.append(key, value)
    }
  })
  return body
}

export function isSessionError(data) {
  return data && data.code === SESSION_ERROR
}

export function isSeckillWaiting(data) {
  return data && data.code === SECKILL_WAIT
}

export function login(mobile, password) {
  return request('/login/doLogin', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8',
    },
    body: formBody({ mobile, password }),
  })
}

export function register(mobile, nickname, password) {
  return request('/login/register', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8',
    },
    body: formBody({ mobile, nickname, password }),
  })
}

export function getGoodsList() {
  return request('/api/goods')
}

export function getGoodsDetail(goodsId) {
  return request(`/api/goods/${goodsId}`)
}

export function getCaptchaUrl(goodsId) {
  return `/seckill/captcha?goodsId=${encodeURIComponent(goodsId)}&t=${Date.now()}`
}

export function getSeckillPath(goodsId, captcha) {
  const query = new URLSearchParams({ goodsId, captcha })
  return request(`/seckill/path?${query.toString()}`)
}

export function doSeckill(path, goodsId) {
  return request(`/seckill/${path}/doSeckill`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8',
    },
    body: formBody({ goodsId }),
  })
}

export function getSeckillResult(goodsId) {
  const query = new URLSearchParams({ goodsId })
  return request(`/seckill/result?${query.toString()}`)
}
