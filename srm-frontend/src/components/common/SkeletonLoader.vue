<template>
  <div class="skeleton-loader">
    <!-- 卡片骨架 -->
    <template v-if="type === 'card'">
      <div class="skeleton-card" v-for="i in count" :key="i">
        <div class="skeleton-card-header">
          <div class="skeleton-avatar"></div>
          <div class="skeleton-card-title"></div>
        </div>
        <div class="skeleton-card-body">
          <div class="skeleton-line" style="width: 80%"></div>
          <div class="skeleton-line" style="width: 60%"></div>
        </div>
      </div>
    </template>

    <!-- 表格骨架 -->
    <template v-else-if="type === 'table'">
      <div class="skeleton-table">
        <div class="skeleton-table-header">
          <div class="skeleton-cell" v-for="i in columns" :key="i"></div>
        </div>
        <div class="skeleton-table-row" v-for="row in rows" :key="row">
          <div class="skeleton-cell" v-for="col in columns" :key="col"></div>
        </div>
      </div>
    </template>

    <!-- 列表骨架 -->
    <template v-else-if="type === 'list'">
      <div class="skeleton-list">
        <div class="skeleton-list-item" v-for="i in count" :key="i">
          <div class="skeleton-avatar"></div>
          <div class="skeleton-list-content">
            <div class="skeleton-line" style="width: 70%"></div>
            <div class="skeleton-line" style="width: 40%"></div>
          </div>
        </div>
      </div>
    </template>

    <!-- 详情骨架 -->
    <template v-else-if="type === 'detail'">
      <div class="skeleton-detail">
        <div class="skeleton-detail-header">
          <div class="skeleton-avatar large"></div>
          <div class="skeleton-detail-title">
            <div class="skeleton-line" style="width: 50%"></div>
            <div class="skeleton-line" style="width: 30%"></div>
          </div>
        </div>
        <div class="skeleton-detail-body">
          <div class="skeleton-section" v-for="i in 3" :key="i">
            <div class="skeleton-section-title"></div>
            <div class="skeleton-grid">
              <div class="skeleton-field" v-for="j in 4" :key="j">
                <div class="skeleton-label"></div>
                <div class="skeleton-value"></div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
defineProps({
  type: {
    type: String,
    default: 'card',
    validator: (value) => ['card', 'table', 'list', 'detail'].includes(value)
  },
  count: {
    type: Number,
    default: 4
  },
  rows: {
    type: Number,
    default: 5
  },
  columns: {
    type: Number,
    default: 5
  }
})
</script>

<style lang="scss" scoped>
// 品牌色变量
$primary-color: #F0C041;
$primary-light: #FFF8E6;
$primary-lighter: #FFFCF5;

$text-primary: #1A1A1A;
$text-secondary: #7A7A7A;

$border-light: #F0F0F0;
$border-lighter: #F5F5F5;

$radius-md: 8px;
$radius-lg: 12px;
$radius-xl: 16px;

.skeleton-loader {
  @keyframes shimmer {
    0% {
      background-position: -200% 0;
    }
    100% {
      background-position: 200% 0;
    }
  }

  // 骨架元素基础样式
  .skeleton-line,
  .skeleton-avatar,
  .skeleton-cell,
  .skeleton-section-title,
  .skeleton-label,
  .skeleton-value {
    background: linear-gradient(
      90deg,
      $border-lighter 25%,
      $border-light 50%,
      $border-lighter 75%
    );
    background-size: 200% 100%;
    animation: shimmer 1.5s ease-in-out infinite;
    border-radius: $radius-md;
  }

  // ========================================
  // 卡片骨架优化
  // ========================================
  .skeleton-card {
    background: #fff;
    border-radius: $radius-xl;
    padding: 24px;
    margin-bottom: 16px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
    border: 1px solid $border-lighter;

    .skeleton-card-header {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 20px;
    }

    .skeleton-avatar {
      width: 52px;
      height: 52px;
      border-radius: $radius-lg;
    }

    .skeleton-card-title {
      width: 140px;
      height: 22px;
    }

    .skeleton-card-body {
      .skeleton-line {
        height: 16px;
        margin-bottom: 10px;

        &:last-child {
          margin-bottom: 0;
        }
      }
    }
  }

  // ========================================
  // 表格骨架优化
  // ========================================
  .skeleton-table {
    background: #fff;
    border-radius: $radius-xl;
    padding: 24px;
    border: 1px solid $border-lighter;

    .skeleton-table-header {
      display: flex;
      gap: 20px;
      padding-bottom: 20px;
      border-bottom: 1px solid $border-lighter;
      margin-bottom: 16px;

      .skeleton-cell {
        flex: 1;
        height: 18px;
      }
    }

    .skeleton-table-row {
      display: flex;
      gap: 20px;
      padding: 14px 0;

      &:not(:last-child) {
        border-bottom: 1px solid rgba($border-lighter, 0.5);
      }

      .skeleton-cell {
        flex: 1;
        height: 16px;
      }
    }
  }

  // ========================================
  // 列表骨架优化
  // ========================================
  .skeleton-list {
    background: #fff;
    border-radius: $radius-xl;
    padding: 20px;
    border: 1px solid $border-lighter;

    .skeleton-list-item {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 18px 0;
      border-bottom: 1px solid $border-lighter;

      &:last-child {
        border-bottom: none;
        padding-bottom: 0;
      }

      &:first-child {
        padding-top: 0;
      }

      .skeleton-avatar {
        width: 44px;
        height: 44px;
        border-radius: 50%;
        flex-shrink: 0;
      }

      .skeleton-list-content {
        flex: 1;

        .skeleton-line {
          height: 16px;
          margin-bottom: 10px;

          &:last-child {
            margin-bottom: 0;
            height: 12px;
          }
        }
      }
    }
  }

  // ========================================
  // 详情骨架优化
  // ========================================
  .skeleton-detail {
    background: #fff;
    border-radius: $radius-xl;
    padding: 28px;
    border: 1px solid $border-lighter;

    .skeleton-detail-header {
      display: flex;
      align-items: center;
      gap: 24px;
      padding-bottom: 28px;
      border-bottom: 1px solid $border-lighter;
      margin-bottom: 28px;

      .skeleton-avatar {
        width: 90px;
        height: 90px;
        border-radius: $radius-xl;
        flex-shrink: 0;

        &.large {
          width: 110px;
          height: 110px;
        }
      }

      .skeleton-detail-title {
        flex: 1;

        .skeleton-line {
          height: 24px;
          margin-bottom: 14px;

          &:last-child {
            width: 60%;
            height: 18px;
            margin-bottom: 0;
          }
        }
      }
    }

    .skeleton-detail-body {
      .skeleton-section {
        margin-bottom: 36px;

        &:last-child {
          margin-bottom: 0;
        }

        .skeleton-section-title {
          width: 140px;
          height: 20px;
          margin-bottom: 24px;
        }

        .skeleton-grid {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 24px;

          .skeleton-field {
            .skeleton-label {
              width: 90px;
              height: 14px;
              margin-bottom: 10px;
            }

            .skeleton-value {
              height: 18px;
              width: 70%;
            }
          }
        }
      }
    }
  }
}

// ========================================
// 响应式适配
// ========================================
@media screen and (max-width: 768px) {
  .skeleton-loader {
    .skeleton-card,
    .skeleton-table,
    .skeleton-list,
    .skeleton-detail {
      border-radius: $radius-lg;
      padding: 20px;
    }

    .skeleton-detail {
      .skeleton-detail-header {
        flex-direction: column;
        text-align: center;

        .skeleton-avatar {
          &.large {
            width: 90px;
            height: 90px;
          }
        }

        .skeleton-detail-title {
          .skeleton-line:last-child {
            width: 80%;
            margin-left: auto;
            margin-right: auto;
          }
        }
      }

      .skeleton-detail-body {
        .skeleton-section {
          margin-bottom: 28px;

          .skeleton-grid {
            grid-template-columns: 1fr;
            gap: 20px;
          }
        }
      }
    }
  }
}

@media screen and (max-width: 480px) {
  .skeleton-loader {
    .skeleton-card,
    .skeleton-table,
    .skeleton-list,
    .skeleton-detail {
      border-radius: $radius-md;
      padding: 16px;
    }

    .skeleton-card {
      .skeleton-avatar {
        width: 44px;
        height: 44px;
      }

      .skeleton-card-title {
        width: 100px;
        height: 18px;
      }
    }

    .skeleton-list {
      .skeleton-list-item {
        .skeleton-avatar {
          width: 36px;
          height: 36px;
        }
      }
    }
  }
}
</style>
