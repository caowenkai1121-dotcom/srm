<template>
  <div class="error-container">
    <div class="error-bg">
      <div class="error-orb orb-1"></div>
      <div class="error-orb orb-2"></div>
      <div class="error-orb orb-3"></div>
    </div>
    <div class="error-content">
      <div class="error-code">404</div>
      <div class="error-divider"></div>
      <h2 class="error-title">页面未找到</h2>
      <p class="error-desc">抱歉，您访问的页面不存在或已被移除</p>
      <div class="error-actions">
        <el-button type="primary" size="large" round @click="goHome">
          <el-icon><HomeFilled /></el-icon>
          返回首页
        </el-button>
        <el-button size="large" round @click="goBack">
          <el-icon><Back /></el-icon>
          返回上页
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/')
}

const goBack = () => {
  router.go(-1)
}
</script>

<style lang="scss" scoped>
$primary-color: #F0C041;
$primary-dark: #D4A830;

.error-container {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100vh;
  background: linear-gradient(135deg, #FAFBFC 0%, #F0F2F5 100%);
  position: relative;
  overflow: hidden;
}

.error-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;

  .error-orb {
    position: absolute;
    border-radius: 50%;
    opacity: 0.06;

    &.orb-1 {
      width: 600px;
      height: 600px;
      background: radial-gradient(circle, $primary-color, transparent);
      top: -200px;
      right: -150px;
      animation: orbFloat 8s ease-in-out infinite;
    }

    &.orb-2 {
      width: 400px;
      height: 400px;
      background: radial-gradient(circle, #1890FF, transparent);
      bottom: -150px;
      left: -100px;
      animation: orbFloat 10s ease-in-out infinite reverse;
    }

    &.orb-3 {
      width: 300px;
      height: 300px;
      background: radial-gradient(circle, $primary-dark, transparent);
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      animation: orbFloat 6s ease-in-out infinite;
    }
  }
}

.error-content {
  position: relative;
  text-align: center;
  z-index: 1;

  .error-code {
    font-size: 160px;
    font-weight: 800;
    line-height: 1;
    background: linear-gradient(135deg, $primary-color 0%, $primary-dark 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    letter-spacing: -4px;
    animation: fadeInUp 0.6s ease;
  }

  .error-divider {
    width: 60px;
    height: 4px;
    background: linear-gradient(90deg, $primary-color, $primary-dark);
    border-radius: 2px;
    margin: 24px auto;
    animation: fadeInUp 0.6s ease 0.1s both;
  }

  .error-title {
    font-size: 24px;
    font-weight: 600;
    color: #1A1A1A;
    margin: 0 0 12px;
    animation: fadeInUp 0.6s ease 0.15s both;
  }

  .error-desc {
    font-size: 15px;
    color: #7A7A7A;
    margin: 0 0 40px;
    animation: fadeInUp 0.6s ease 0.2s both;
  }

  .error-actions {
    display: flex;
    gap: 16px;
    justify-content: center;
    animation: fadeInUp 0.6s ease 0.25s both;

    .el-button--primary {
      background: linear-gradient(135deg, $primary-color, $primary-dark);
      border: none;
      box-shadow: 0 4px 16px rgba($primary-color, 0.35);

      &:hover {
        box-shadow: 0 6px 24px rgba($primary-color, 0.5);
        transform: translateY(-2px);
      }
    }
  }
}

@keyframes orbFloat {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(30px, -30px) scale(1.05); }
  66% { transform: translate(-20px, 20px) scale(0.95); }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
