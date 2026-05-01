<template>
  <div class="advanced-search">
    <div class="search-bar">
      <div class="search-input-wrapper">
        <el-input
          v-model="keyword"
          :placeholder="placeholder"
          prefix-icon="Search"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleClear"
        />
      </div>
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>
        <span>搜索</span>
      </el-button>
      <el-button v-if="showAdvanced" @click="toggleAdvanced">
        <el-icon><Setting /></el-icon>
        <span>高级筛选</span>
        <el-icon :class="{ 'is-reverse': showAdvancedPanel }">
          <ArrowDown />
        </el-icon>
      </el-button>
    </div>

    <el-collapse-transition>
      <div v-show="showAdvancedPanel" class="advanced-panel">
        <slot></slot>
        <div class="advanced-actions">
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            <span>重置</span>
          </el-button>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            <span>查询</span>
          </el-button>
        </div>
      </div>
    </el-collapse-transition>

    <!-- 已选标签 -->
    <div v-if="selectedTags.length > 0" class="selected-tags">
      <span class="tags-label">已选条件：</span>
      <el-tag
        v-for="tag in selectedTags"
        :key="tag.key"
        closable
        @close="handleRemoveTag(tag)"
      >
        {{ tag.label }}: {{ tag.value }}
      </el-tag>
      <el-button type="primary" link @click="handleClearAll">清空</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  placeholder: {
    type: String,
    default: '请输入关键词搜索'
  },
  showAdvanced: {
    type: Boolean,
    default: true
  },
  modelValue: {
    type: String,
    default: ''
  },
  tags: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue', 'search', 'reset', 'remove-tag', 'clear'])

const showAdvancedPanel = ref(false)
const keyword = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const selectedTags = computed(() => props.tags)

const toggleAdvanced = () => {
  showAdvancedPanel.value = !showAdvancedPanel.value
}

const handleSearch = () => {
  emit('search', { keyword: keyword.value })
}

const handleClear = () => {
  keyword.value = ''
}

const handleReset = () => {
  keyword.value = ''
  emit('reset')
}

const handleRemoveTag = (tag) => {
  emit('remove-tag', tag)
}

const handleClearAll = () => {
  keyword.value = ''
  emit('clear')
}

defineExpose({
  toggleAdvanced,
  showAdvancedPanel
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

$border-color: #EBEBEB;
$border-light: #F0F0F0;
$border-lighter: #F5F5F5;

$bg-color: #F5F5F5;
$bg-white: #FFFFFF;
$bg-warm: #FFFCF5;

$shadow-sm: 0 1px 3px rgba(0, 0, 0, 0.04);
$shadow-md: 0 4px 6px rgba(0, 0, 0, 0.04);
$shadow-lg: 0 10px 15px rgba(0, 0, 0, 0.05);

$radius-md: 8px;
$radius-lg: 12px;
$radius-xl: 16px;

$transition-fast: 0.15s ease;
$transition-normal: 0.2s ease;
$transition-smooth: 0.25s cubic-bezier(0.4, 0, 0.2, 1);

.advanced-search {
  background: $bg-white;
  border-radius: $radius-xl;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: $shadow-sm;
  border: 1px solid $border-lighter;
  position: relative;
  overflow: hidden;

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

  &:hover::before {
    opacity: 1;
  }

  // ========================================
  // 搜索栏样式
  // ========================================
  .search-bar {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;

    .search-input-wrapper {
      flex: 1;
      min-width: 200px;
      max-width: 400px;

      :deep(.el-input__wrapper) {
        border-radius: $radius-md;
        border: 1px solid $border-color;
        background: $bg-white;
        transition: all $transition-smooth;

        &:hover {
          border-color: $primary-color;
          background: $primary-lighter;
        }

        &.is-focus {
          border-color: $primary-color;
          box-shadow: 0 0 0 3px rgba($primary-color, 0.15);
          background: $primary-lighter;
        }
      }

      :deep(.el-input__inner) {
        color: $text-primary;

        &::placeholder {
          color: $text-placeholder;
        }
      }

      :deep(.el-input__prefix) {
        color: $text-secondary;
        transition: color $transition-fast;
      }

      &:hover :deep(.el-input__prefix) {
        color: $primary-color;
      }
    }

    .el-button {
      border-radius: $radius-md;
      font-weight: 500;
      transition: all $transition-smooth;
      height: 36px;
      padding: 0 20px;

      &:hover {
        transform: translateY(-2px);
      }

      &:active {
        transform: translateY(0);
      }

      .el-icon {
        margin-right: 6px;
      }

      &.el-button--primary {
        background: linear-gradient(135deg, $primary-color 0%, $primary-dark 100%);
        border: none;
        box-shadow: 0 4px 12px rgba($primary-color, 0.25);

        &:hover {
          box-shadow: 0 6px 20px rgba($primary-color, 0.35);
        }
      }

      &:not(.el-button--primary) {
        background: $bg-white;
        border: 1px solid $border-color;
        color: $text-secondary;

        &:hover {
          border-color: $primary-color;
          color: $primary-color;
          background: $primary-lighter;
        }

        .is-reverse {
          transition: transform 0.3s ease;
          color: $primary-color;
        }
      }
    }
  }

  // ========================================
  // 高级搜索面板
  // ========================================
  .advanced-panel {
    margin-top: 24px;
    padding-top: 24px;
    border-top: 1px solid $border-lighter;
    position: relative;

    // 渐变背景装饰
    &::before {
      content: '';
      position: absolute;
      top: 24px;
      left: 0;
      right: 0;
      bottom: 0;
      background: linear-gradient(180deg, $bg-warm 0%, $bg-white 100%);
      border-radius: $radius-lg;
      z-index: -1;
      opacity: 0.5;
    }

    .advanced-actions {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
      margin-top: 24px;
      padding-top: 20px;
      border-top: 1px solid $border-light;

      .el-button {
        min-width: 90px;

        .el-icon {
          margin-right: 6px;
        }
      }
    }
  }

  // ========================================
  // 已选标签区域
  // ========================================
  .selected-tags {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid $border-lighter;

    .tags-label {
      font-size: 13px;
      font-weight: 500;
      color: $text-secondary;
      margin-right: 4px;
    }

    :deep(.el-tag) {
      border-radius: $radius-md;
      border: none;
      background: $primary-light;
      color: $primary-dark;
      font-weight: 500;
      padding: 4px 12px;
      height: auto;
      display: inline-flex;
      align-items: center;
      gap: 6px;
      transition: all $transition-fast;

      &:hover {
        background: $primary-color;
        color: #fff;
      }

      .el-tag__close {
        margin-left: 4px;
        background: transparent;
        color: inherit;
        font-size: 12px;

        &:hover {
          background: transparent;
          transform: scale(1.2);
        }
      }
    }

    .el-button.is-link {
      color: $primary-dark;
      font-weight: 500;
      padding: 4px 8px;

      &:hover {
        color: $primary-color;
        background: $primary-lighter;
      }
    }
  }

  // ========================================
  // 图标旋转动画
  // ========================================
  .is-reverse {
    transform: rotate(180deg);
    transition: transform 0.3s ease;
  }
}

// ========================================
// 响应式适配
// ========================================
@media screen and (max-width: 1200px) {
  .advanced-search {
    padding: 20px;

    .search-bar {
      .search-input-wrapper {
        max-width: 300px;
      }
    }
  }
}

@media screen and (max-width: 768px) {
  .advanced-search {
    border-radius: $radius-lg;
    padding: 16px;
    margin-bottom: 16px;

    .search-bar {
      flex-direction: column;
      align-items: stretch;

      .search-input-wrapper {
        max-width: 100%;
      }

      .el-button {
        width: 100%;
        justify-content: center;
      }
    }

    .advanced-panel {
      margin-top: 20px;
      padding-top: 20px;

      .advanced-actions {
        flex-direction: column;
        gap: 10px;

        .el-button {
          width: 100%;
        }
      }
    }

    .selected-tags {
      margin-top: 16px;
      padding-top: 16px;
      gap: 8px;

      .tags-label {
        width: 100%;
        margin-bottom: 4px;
      }
    }
  }
}

@media screen and (max-width: 480px) {
  .advanced-search {
    border-radius: $radius-md;
    padding: 12px;

    .search-bar {
      gap: 10px;
    }

    .advanced-panel .advanced-actions {
      margin-top: 16px;
      padding-top: 16px;
    }
  }
}
</style>
