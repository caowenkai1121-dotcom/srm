<template>
  <div class="empty-state">
    <div class="empty-icon">
      <el-icon :size="64">
        <component :is="icon" />
      </el-icon>
    </div>
    <h3 class="empty-title">{{ title }}</h3>
    <p class="empty-description">{{ description }}</p>
    <div class="empty-action" v-if="$slots.action || actionText">
      <slot name="action">
        <el-button type="primary" @click="$emit('action')">
          {{ actionText }}
        </el-button>
      </slot>
    </div>
  </div>
</template>

<script setup>
defineProps({
  icon: {
    type: String,
    default: 'FolderOpened'
  },
  title: {
    type: String,
    default: '暂无数据'
  },
  description: {
    type: String,
    default: '当前列表为空'
  },
  actionText: {
    type: String,
    default: ''
  }
})

defineEmits(['action'])
</script>

<style lang="scss" scoped>
// 品牌色变量
$primary-color: #F0C041;
$primary-light: #FFF8E6;
$primary-lighter: #FFFCF5;
$primary-dark: #D4A830;

$text-primary: #1A1A1A;
$text-secondary: #7A7A7A;

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 24px;
  text-align: center;

  .empty-icon {
    width: 140px;
    height: 140px;
    border-radius: 50%;
    background: linear-gradient(135deg, rgba($primary-color, 0.12) 0%, rgba($primary-dark, 0.06) 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 28px;
    position: relative;
    animation: float 3s ease-in-out infinite;

    // 外圈光晕效果
    &::before {
      content: '';
      position: absolute;
      inset: -8px;
      border-radius: 50%;
      background: linear-gradient(135deg, rgba($primary-color, 0.08) 0%, transparent 100%);
      animation: pulse 2s ease-in-out infinite;
    }

    // 内圈装饰
    &::after {
      content: '';
      position: absolute;
      inset: 10px;
      border-radius: 50%;
      border: 2px dashed rgba($primary-color, 0.2);
      animation: rotate 20s linear infinite;
    }

    .el-icon {
      color: $primary-color;
      position: relative;
      z-index: 1;
      filter: drop-shadow(0 2px 4px rgba($primary-color, 0.3));
    }
  }

  .empty-title {
    font-size: 18px;
    font-weight: 600;
    color: $text-primary;
    margin: 0 0 12px;
  }

  .empty-description {
    font-size: 14px;
    color: $text-secondary;
    margin: 0 0 28px;
    max-width: 320px;
    line-height: 1.6;
  }

  .empty-action {
    .el-button {
      background: linear-gradient(135deg, $primary-color 0%, $primary-dark 100%);
      border: none;
      border-radius: 10px;
      padding: 12px 28px;
      font-weight: 500;
      box-shadow: 0 4px 16px rgba($primary-color, 0.35);
      transition: all 0.3s ease;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 6px 24px rgba($primary-color, 0.45);
      }

      &:active {
        transform: translateY(0);
      }
    }
  }
}

// 浮动动画
@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-12px);
  }
}

// 脉冲动画
@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.5;
  }
  50% {
    transform: scale(1.05);
    opacity: 0.8;
  }
}

// 旋转动画
@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

// 响应式适配
@media screen and (max-width: 768px) {
  .empty-state {
    padding: 60px 20px;

    .empty-icon {
      width: 100px;
      height: 100px;
      margin-bottom: 20px;

      .el-icon {
        font-size: 48px;
      }
    }

    .empty-title {
      font-size: 16px;
    }

    .empty-description {
      font-size: 13px;
      max-width: 260px;
    }
  }
}

@media screen and (max-width: 480px) {
  .empty-state {
    padding: 40px 16px;

    .empty-icon {
      width: 80px;
      height: 80px;

      .el-icon {
        font-size: 36px;
      }
    }

    .empty-title {
      font-size: 15px;
    }

    .empty-description {
      font-size: 12px;
    }
  }
}
</style>
