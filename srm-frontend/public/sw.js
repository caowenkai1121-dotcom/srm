// Service Worker - 皇家小虎SRM离线缓存策略
const CACHE_NAME = 'srm-cache-v1'
const RUNTIME_CACHE = 'srm-runtime-v1'

// 需要预缓存的静态资源
const PRE_CACHE_URLS = [
  '/',
  '/index.html'
]

// 安装事件 - 预缓存关键资源
self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => {
      return cache.addAll(PRE_CACHE_URLS)
    }).then(() => {
      return self.skipWaiting()
    })
  )
})

// 激活事件 - 清理旧缓存
self.addEventListener('activate', (event) => {
  const currentCaches = [CACHE_NAME, RUNTIME_CACHE]
  event.waitUntil(
    caches.keys().then((cacheNames) => {
      return Promise.all(
        cacheNames.map((cacheName) => {
          if (!currentCaches.includes(cacheName)) {
            return caches.delete(cacheName)
          }
        })
      )
    }).then(() => {
      return self.clients.claim()
    })
  )
})

// 网络优先策略 - 适用于API请求
async function networkFirst(request) {
  try {
    const response = await fetch(request)
    const cache = await caches.open(RUNTIME_CACHE)
    cache.put(request, response.clone())
    return response
  } catch (error) {
    const cached = await caches.match(request)
    if (cached) {
      return cached
    }
    throw error
  }
}

// 缓存优先策略 - 适用于静态资源
async function cacheFirst(request) {
  const cached = await caches.match(request)
  if (cached) {
    return cached
  }
  try {
    const response = await fetch(request)
    const cache = await caches.open(CACHE_NAME)
    cache.put(request, response.clone())
    return response
  } catch (error) {
    return new Response('Network error', { status: 408 })
  }
}

// 仅缓存策略 - 适用于不变的资源
async function cacheOnly(request) {
  const cached = await caches.match(request)
  return cached || new Response('Not found', { status: 404 })
}

// 请求拦截
self.addEventListener('fetch', (event) => {
  const { request } = event
  const url = new URL(request.url)

  // 跳过非GET请求
  if (request.method !== 'GET') return

  // API请求使用网络优先策略
  if (url.pathname.startsWith('/api/')) {
    event.respondWith(networkFirst(request))
    return
  }

  // 静态资源使用缓存优先策略
  if (
    url.pathname.match(/\.(js|css|png|jpg|jpeg|gif|svg|ico|woff|woff2|ttf|eot)$/) ||
    url.pathname.startsWith('/assets/')
  ) {
    event.respondWith(cacheFirst(request))
    return
  }

  // 导航请求使用网络优先
  if (request.mode === 'navigate') {
    event.respondWith(networkFirst(request))
    return
  }

  // 其他请求使用缓存优先
  event.respondWith(cacheFirst(request))
})

// 推送通知
self.addEventListener('push', (event) => {
  const data = event.data ? event.data.json() : {}
  const options = {
    body: data.body || '您有一条新的消息',
    icon: '/logo-192.png',
    badge: '/logo-192.png',
    data: {
      url: data.url || '/'
    }
  }

  event.waitUntil(
    self.registration.showNotification(
      data.title || '皇家小虎SRM',
      options
    )
  )
})

// 通知点击
self.addEventListener('notificationclick', (event) => {
  event.notification.close()
  const url = event.notification.data?.url || '/'

  event.waitUntil(
    self.clients.matchAll({ type: 'window' }).then((clients) => {
      for (const client of clients) {
        if (client.url.includes(url) && 'focus' in client) {
          return client.focus()
        }
      }
      if (self.clients.openWindow) {
        return self.clients.openWindow(url)
      }
    })
  )
})
