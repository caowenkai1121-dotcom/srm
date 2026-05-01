<template>
  <div class="login-container">
    <!-- 粒子背景动画 -->
    <canvas ref="particleCanvas" class="particle-canvas"></canvas>

    <!-- 登录卡片 -->
    <div class="login-card-wrapper">
      <div class="login-card">
        <!-- 左侧插图区域 -->
        <div class="login-illustration">
          <div class="illustration-content">
            <div class="illustration-badge">
              <span>SRM</span>
            </div>
            <h2 class="illustration-title">皇家小虎</h2>
            <p class="illustration-subtitle">供应商关系管理平台</p>
            <div class="illustration-features">
              <div class="feature-item">
                <div class="feature-icon"><el-icon><Check /></el-icon></div>
                <span>智能供应商管理</span>
              </div>
              <div class="feature-item">
                <div class="feature-icon"><el-icon><Check /></el-icon></div>
                <span>全流程采购协同</span>
              </div>
              <div class="feature-item">
                <div class="feature-icon"><el-icon><Check /></el-icon></div>
                <span>数据驱动决策</span>
              </div>
            </div>
          </div>
          <div class="illustration-shapes">
            <div class="shape shape-1"></div>
            <div class="shape shape-2"></div>
            <div class="shape shape-3"></div>
          </div>
        </div>

        <!-- 右侧登录表单 -->
        <div class="login-form-section">
          <div class="form-header">
            <h3>欢迎回来</h3>
            <p>请登录您的账号</p>
          </div>

          <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" class="login-form">
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名"
                :prefix-icon="User"
                size="large"
                clearable
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                :prefix-icon="Lock"
                size="large"
                show-password
                @keyup.enter="handleLogin"
              />
            </el-form-item>
            <div class="form-options">
              <el-checkbox v-model="loginForm.rememberMe">记住我</el-checkbox>
              <el-link type="primary" :underline="false">忘记密码？</el-link>
            </div>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              class="login-btn"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form>

          <div class="demo-tip">
            <el-icon><InfoFilled /></el-icon>
            <span>演示账号：admin / 123456</span>
          </div>
        </div>
      </div>

      <!-- 版权 -->
      <div class="login-copyright">
        &copy; 2026 皇家小虎 版权所有
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Check, InfoFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginFormRef = ref()
const loading = ref(false)
const particleCanvas = ref(null)

const loginForm = reactive({
  username: 'admin',
  password: '123456',
  rememberMe: false
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(loginForm)
    await userStore.getUserInfo()
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (error) {
    console.error('登录失败：', error)
  } finally {
    loading.value = false
  }
}

// 粒子动画
let particles = []
let animationId = null

const initParticles = () => {
  const canvas = particleCanvas.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')

  const resize = () => {
    canvas.width = window.innerWidth
    canvas.height = window.innerHeight
  }
  resize()
  window.addEventListener('resize', resize)

  const count = 60
  particles = Array.from({ length: count }, () => ({
    x: Math.random() * canvas.width,
    y: Math.random() * canvas.height,
    vx: (Math.random() - 0.5) * 0.5,
    vy: (Math.random() - 0.5) * 0.5,
    radius: Math.random() * 2 + 1,
    opacity: Math.random() * 0.5 + 0.2
  }))

  const animate = () => {
    ctx.clearRect(0, 0, canvas.width, canvas.height)

    for (let i = 0; i < particles.length; i++) {
      const p = particles[i]
      p.x += p.vx
      p.y += p.vy

      if (p.x < 0 || p.x > canvas.width) p.vx *= -1
      if (p.y < 0 || p.y > canvas.height) p.vy *= -1

      ctx.beginPath()
      ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2)
      ctx.fillStyle = `rgba(37, 99, 235, ${p.opacity})`
      ctx.fill()

      // 连线
      for (let j = i + 1; j < particles.length; j++) {
        const p2 = particles[j]
        const dx = p.x - p2.x
        const dy = p.y - p2.y
        const dist = Math.sqrt(dx * dx + dy * dy)
        if (dist < 120) {
          ctx.beginPath()
          ctx.moveTo(p.x, p.y)
          ctx.lineTo(p2.x, p2.y)
          ctx.strokeStyle = `rgba(37, 99, 235, ${0.08 * (1 - dist / 120)})`
          ctx.lineWidth = 0.5
          ctx.stroke()
        }
      }
    }

    animationId = requestAnimationFrame(animate)
  }
  animate()
}

onMounted(() => {
  initParticles()
})

onUnmounted(() => {
  if (animationId) cancelAnimationFrame(animationId)
})
</script>

<style lang="scss" scoped>
.login-container {
  width: 100%;
  height: 100vh;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0F172A 0%, #1E3A5F 50%, #111827 100%);
}

.particle-canvas {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  pointer-events: none;
}

// 登录卡片容器
.login-card-wrapper {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  animation: cardEnter 0.6s ease;
}

.login-card {
  display: flex;
  width: 880px;
  min-height: 520px;
  background: var(--bg-card);
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

// 左侧插图
.login-illustration {
  width: 420px;
  background: var(--primary-gradient);
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;

  .illustration-content {
    position: relative;
    z-index: 2;
    text-align: center;
    color: #fff;
  }

  .illustration-badge {
    width: 72px;
    height: 72px;
    margin: 0 auto 24px;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
    backdrop-filter: blur(10px);
    border: 1px solid rgba(255, 255, 255, 0.25);

    span {
      font-size: 24px;
      font-weight: 800;
      letter-spacing: 2px;
    }
  }

  .illustration-title {
    font-size: 28px;
    font-weight: 700;
    margin-bottom: 8px;
    letter-spacing: 4px;
  }

  .illustration-subtitle {
    font-size: 14px;
    opacity: 0.9;
    margin-bottom: 40px;
    letter-spacing: 2px;
  }

  .illustration-features {
    display: flex;
    flex-direction: column;
    gap: 16px;
    align-items: center;

    .feature-item {
      display: flex;
      align-items: center;
      gap: 10px;
      font-size: 14px;
      opacity: 0.85;

      .feature-icon {
        width: 24px;
        height: 24px;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.2);
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 12px;
      }
    }
  }

  .illustration-shapes {
    position: absolute;
    inset: 0;
    pointer-events: none;

    .shape {
      position: absolute;
      border-radius: 50%;
    }

    .shape-1 {
      width: 300px;
      height: 300px;
      background: rgba(255, 255, 255, 0.05);
      top: -100px;
      right: -100px;
    }

    .shape-2 {
      width: 200px;
      height: 200px;
      background: rgba(255, 255, 255, 0.04);
      bottom: -50px;
      left: -50px;
    }

    .shape-3 {
      width: 120px;
      height: 120px;
      background: rgba(255, 255, 255, 0.06);
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
    }
  }
}

// 右侧表单
.login-form-section {
  flex: 1;
  padding: 48px 56px;
  display: flex;
  flex-direction: column;
  justify-content: center;

  .form-header {
    margin-bottom: 36px;

    h3 {
      font-size: 24px;
      font-weight: 700;
      color: var(--color-text-primary);
      margin-bottom: 8px;
    }

    p {
      font-size: 14px;
      color: var(--color-text-secondary);
    }
  }

  .login-form {
    .el-form-item {
      margin-bottom: 22px;
    }

    .form-options {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 28px;
    }

    .login-btn {
      width: 100%;
      height: 48px;
      font-size: 16px;
      font-weight: 600;
      letter-spacing: 6px;
    }
  }

  .demo-tip {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    margin-top: 28px;
    padding: 12px;
    background: var(--color-primary-bg);
    border-radius: var(--border-radius-md);
    color: var(--color-text-secondary);
    font-size: 13px;

    .el-icon {
      color: var(--color-primary);
    }
  }
}

.login-copyright {
  margin-top: 24px;
  color: rgba(255, 255, 255, 0.5);
  font-size: 12px;
  text-align: center;
}

@keyframes cardEnter {
  from {
    opacity: 0;
    transform: translateY(30px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

// 响应式
@media screen and (max-width: 920px) {
  .login-card {
    width: 94vw;
    flex-direction: column;

    .login-illustration {
      width: 100%;
      min-height: 200px;
      padding: 32px;
    }
  }

  .login-form-section {
    padding: 32px;
  }
}
</style>
