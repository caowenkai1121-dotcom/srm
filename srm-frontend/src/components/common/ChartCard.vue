<template>
  <div class="chart-card">
    <div class="chart-header">
      <div class="chart-title">
        <el-icon v-if="icon" :size="20">
          <component :is="icon" />
        </el-icon>
        <span>{{ title }}</span>
      </div>
      <div class="chart-actions">
        <slot name="actions"></slot>
      </div>
    </div>
    <div class="chart-body" :style="{ height: height + 'px' }">
      <div v-if="loading" class="chart-loading">
        <div class="loading-spinner"></div>
        <span>加载中...</span>
      </div>
      <div v-else-if="empty" class="chart-empty">
        <el-icon :size="40"><PieChart /></el-icon>
        <span>暂无数据</span>
      </div>
      <div v-else ref="chartRef" class="chart-container"></div>
    </div>
    <div v-if="$slots.footer" class="chart-footer">
      <slot name="footer"></slot>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  title: {
    type: String,
    default: ''
  },
  icon: {
    type: String,
    default: 'TrendCharts'
  },
  height: {
    type: Number,
    default: 300
  },
  option: {
    type: Object,
    default: () => ({})
  },
  loading: {
    type: Boolean,
    default: false
  },
  empty: {
    type: Boolean,
    default: false
  }
})

const chartRef = ref()
let chartInstance = null

const initChart = () => {
  if (chartRef.value && props.option && Object.keys(props.option).length > 0) {
    chartInstance = echarts.init(chartRef.value)
    chartInstance.setOption(props.option)
  }
}

const resize = () => {
  chartInstance?.resize()
}

watch(() => props.option, (newOption) => {
  if (chartInstance && newOption) {
    chartInstance.setOption(newOption)
  } else {
    nextTick(initChart)
  }
}, { deep: true })

onMounted(() => {
  nextTick(initChart)
  window.addEventListener('resize', resize)
})

onUnmounted(() => {
  chartInstance?.dispose()
  window.removeEventListener('resize', resize)
})

defineExpose({
  chartInstance,
  resize
})
</script>

<style lang="scss" scoped>
// 品牌色变量
$primary-color: #F0C041;
$primary-light: #FFF8E6;
$primary-lighter: #FFFCF5;
$primary-dark: #D4A830;

$text-primary: #1A1A1A;
$text-secondary: #7A7A7A;
$text-placeholder: #A0A0A0;

$border-light: #F0F0F0;
$border-lighter: #F5F5F5;

$bg-color: #F5F5F5;
$bg-white: #FFFFFF;
$bg-warm: #FFFCF5;

$shadow-sm: 0 1px 3px rgba(0, 0, 0, 0.04);
$shadow-md: 0 4px 6px rgba(0, 0, 0, 0.04);
$shadow-card-hover: 0 6px 16px rgba(0, 0, 0, 0.06);

$radius-md: 8px;
$radius-lg: 12px;
$radius-xl: 16px;

$transition-fast: 0.15s ease;
$transition-normal: 0.2s ease;
$transition-smooth: 0.25s cubic-bezier(0.4, 0, 0.2, 1);

.chart-card {
  background: $bg-white;
  border-radius: $radius-xl;
  box-shadow: $shadow-sm;
  border: 1px solid $border-lighter;
  transition: all $transition-smooth;
  overflow: hidden;
  position: relative;

  // 顶部品牌色装饰线
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 3px;
    background: linear-gradient(135deg, $primary-color 0%, $primary-dark 100%);
    opacity: 0;
    transition: opacity $transition-normal;
  }

  &:hover {
    box-shadow: $shadow-card-hover;
    border-color: rgba($primary-color, 0.2);

    &::before {
      opacity: 1;
    }
  }

  // ========================================
  // 图表头部
  // ========================================
  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px 24px;
    border-bottom: 1px solid $border-lighter;
    background: $bg-warm;
    position: relative;

    // 头部底部装饰
    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 24px;
      right: 24px;
      height: 1px;
      background: linear-gradient(90deg, transparent, rgba($primary-color, 0.3), transparent);
    }

    .chart-title {
      display: flex;
      align-items: center;
      gap: 12px;
      font-size: 16px;
      font-weight: 600;
      color: $text-primary;

      .el-icon {
        color: $primary-color;
        font-size: 20px;
        transition: transform $transition-fast;
      }

      &:hover .el-icon {
        transform: scale(1.15);
      }
    }

    .chart-actions {
      display: flex;
      align-items: center;
      gap: 10px;

      :deep(.el-button) {
        border-radius: $radius-md;
        transition: all $transition-fast;

        &:hover {
          transform: translateY(-1px);
        }

        &.el-button--primary {
          background: linear-gradient(135deg, $primary-color 0%, $primary-dark 100%);
          border: none;
          box-shadow: 0 2px 8px rgba($primary-color, 0.25);
        }

        &:not(.el-button--primary) {
          background: $bg-white;
          border: 1px solid $border-light;
          color: $text-secondary;

          &:hover {
            border-color: $primary-color;
            color: $primary-color;
            background: $primary-lighter;
          }
        }
      }
    }
  }

  // ========================================
  // 图表主体
  // ========================================
  .chart-body {
    padding: 24px;
    position: relative;

    .chart-container {
      width: 100%;
      height: 100%;
    }

    // 加载状态
    .chart-loading,
    .chart-empty {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      gap: 16px;
      color: $text-placeholder;
      background: $bg-white;

      .loading-spinner {
        width: 36px;
        height: 36px;
        border: 3px solid $border-lighter;
        border-top-color: $primary-color;
        border-radius: 50%;
        animation: spin 1s linear infinite;
      }

      span {
        font-size: 14px;
        color: $text-secondary;
      }

      .el-icon {
        color: $primary-color;
        opacity: 0.5;
      }
    }
  }

  // ========================================
  // 图表底部
  // ========================================
  .chart-footer {
    padding: 16px 24px;
    border-top: 1px solid $border-lighter;
    background: $bg-color;
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 16px;
    flex-wrap: wrap;
  }
}

// ========================================
// 加载旋转动画
// ========================================
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

// ========================================
// 响应式适配
// ========================================
@media screen and (max-width: 1400px) {
  .chart-card {
    .chart-header,
    .chart-body,
    .chart-footer {
      padding-left: 20px;
      padding-right: 20px;
    }
  }
}

@media screen and (max-width: 1200px) {
  .chart-card {
    .chart-header {
      flex-wrap: wrap;
      gap: 12px;

      .chart-actions {
        flex-wrap: wrap;
      }
    }
  }
}

@media screen and (max-width: 768px) {
  .chart-card {
    border-radius: $radius-lg;

    .chart-header {
      padding: 16px;
      flex-direction: column;
      align-items: flex-start;

      .chart-title {
        font-size: 15px;
      }

      .chart-actions {
        width: 100%;
        justify-content: flex-start;
        flex-wrap: wrap;
        gap: 8px;
      }
    }

    .chart-body {
      padding: 16px;
    }

    .chart-footer {
      padding: 12px 16px;
      flex-direction: column;
      align-items: flex-start;
    }
  }
}

@media screen and (max-width: 480px) {
  .chart-card {
    border-radius: $radius-md;

    .chart-header {
      padding: 12px;

      .chart-title {
        font-size: 14px;
        gap: 8px;

        .el-icon {
          font-size: 18px;
        }
      }

      .chart-actions {
        :deep(.el-button) {
          padding: 0 12px;
          font-size: 13px;
        }
      }
    }

    .chart-body {
      padding: 12px;
    }

    .chart-footer {
      padding: 10px 12px;
    }
  }
}
</style>
