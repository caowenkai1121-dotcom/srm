<template>
  <div class="layout-container">
    <!-- 侧边栏 -->
    <div class="sidebar" :class="{ 'is-collapse': isCollapse }">
      <div class="logo">
        <div class="logo-icon">
          <span>虎</span>
        </div>
        <transition name="fade">
          <span v-show="!isCollapse" class="logo-text">皇家小虎SRM</span>
        </transition>
      </div>
      <el-scrollbar class="menu-scrollbar">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :unique-opened="true"
          background-color="transparent"
          text-color="rgba(255, 255, 255, 0.65)"
          active-text-color="#fff"
          router
        >
          <template v-for="route in menuRoutes" :key="route.path">
            <!-- 有子菜单 -->
            <el-sub-menu v-if="route.children && route.children.length > 1" :index="route.path">
              <template #title>
                <el-icon><component :is="route.meta?.icon" /></el-icon>
                <span>{{ route.meta?.title }}</span>
              </template>
              <el-menu-item
                v-for="child in route.children.filter(c => !c.meta?.hidden)"
                :key="child.path"
                :index="route.path + '/' + child.path"
              >
                <el-icon><component :is="child.meta?.icon" /></el-icon>
                <span>{{ child.meta?.title }}</span>
              </el-menu-item>
            </el-sub-menu>
            <!-- 只有一个子菜单 -->
            <el-menu-item v-else-if="route.children && route.children.length === 1" :index="route.path + '/' + route.children[0].path">
              <el-icon><component :is="route.children[0].meta?.icon || route.meta?.icon" /></el-icon>
              <span>{{ route.children[0].meta?.title || route.meta?.title }}</span>
            </el-menu-item>
            <!-- 无子菜单 -->
            <el-menu-item v-else :index="route.path">
              <el-icon><component :is="route.meta?.icon" /></el-icon>
              <span>{{ route.meta?.title }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>

      <!-- 折叠按钮 -->
      <div class="collapse-toggle" @click="toggleSidebar">
        <el-icon :size="18">
          <component :is="isCollapse ? 'Expand' : 'Fold'" />
        </el-icon>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 顶部导航栏 -->
      <div class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
              {{ item.meta?.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <!-- 通知图标 -->
          <el-badge :value="12" class="header-badge">
            <el-icon class="header-icon" :size="20"><Bell /></el-icon>
          </el-badge>

          <!-- 消息图标 -->
          <el-badge :value="3" class="header-badge">
            <el-icon class="header-icon" :size="20"><Message /></el-icon>
          </el-badge>

          <!-- 主题切换 -->
          <el-tooltip :content="appStore.theme === 'dark' ? '切换亮色模式' : '切换暗黑模式'" placement="bottom">
            <div class="theme-toggle" @click="appStore.toggleTheme()">
              <el-icon :size="20">
                <Sunny v-if="appStore.theme === 'dark'" />
                <Moon v-else />
              </el-icon>
            </div>
          </el-tooltip>

          <!-- 用户下拉菜单 -->
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-info">
              <el-avatar :size="36" :src="userInfo?.avatar || defaultAvatar" class="user-avatar">
                {{ userInfo?.realName?.charAt(0) }}
              </el-avatar>
              <div class="user-detail">
                <span class="user-name">{{ userInfo?.realName || '用户' }}</span>
                <span class="user-role">{{ userInfo?.roleName || '管理员' }}</span>
              </div>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  <span>个人中心</span>
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon>
                  <span>修改密码</span>
                </el-dropdown-item>
                <el-dropdown-item command="setting">
                  <el-icon><Setting /></el-icon>
                  <span>系统设置</span>
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 内容区 -->
      <div class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="slide-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { asyncRoutes } from '@/router'
import defaultAvatar from '@/assets/default-avatar.png'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

// 侧边栏折叠状态
const isCollapse = computed(() => appStore.sidebar.isCollapse)

// 用户信息
const userInfo = computed(() => userStore.userInfo)

// 当前激活菜单
const activeMenu = computed(() => route.path)

// 面包屑
const breadcrumbs = computed(() => {
  const matched = route.matched.filter(item => item.meta?.title)
  return matched
})

// 菜单路由（过滤隐藏的路由）
const menuRoutes = computed(() => {
  return asyncRoutes.filter(route => !route.meta?.hidden)
})

// 切换侧边栏
const toggleSidebar = () => {
  appStore.toggleSidebar()
}

// 下拉菜单命令
const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'password':
      router.push('/password')
      break
    case 'setting':
      router.push('/setting')
      break
    case 'logout':
      userStore.logout()
      break
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  display: flex;
  height: 100vh;
  background: var(--bg-page);
}

// ========================================
// 侧边栏样式优化
// ========================================
.sidebar {
  width: 240px;
  background: linear-gradient(180deg, #3A3A3A 0%, #1A1A1A 100%);
  display: flex;
  flex-direction: column;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
  box-shadow: 4px 0 20px rgba(0, 0, 0, 0.12);
  position: relative;
  z-index: 100;

  // 侧边栏右侧品牌色装饰线
  &::before {
    content: '';
    position: absolute;
    right: 0;
    top: 0;
    bottom: 0;
    width: 2px;
    background: linear-gradient(
      180deg,
      rgba(37, 99, 235, 0.6) 0%,
      rgba(37, 99, 235, 0.2) 25%,
      rgba(37, 99, 235, 0.1) 50%,
      rgba(37, 99, 235, 0.2) 75%,
      rgba(37, 99, 235, 0.6) 100%
    );
  }

  // 侧边栏内部光效
  &::after {
    content: '';
    position: absolute;
    top: 50%;
    left: 20%;
    width: 60%;
    height: 200px;
    background: radial-gradient(ellipse, rgba(37, 99, 235, 0.03) 0%, transparent 70%);
    transform: translateY(-50%);
    pointer-events: none;
  }

  &.is-collapse {
    width: 64px;

    .logo {
      padding: 0;
      justify-content: center;

      .logo-icon {
        margin: 0;
      }
    }

    .collapse-toggle {
      padding: 0;
      justify-content: center;
    }

    // 折叠时隐藏文字
    .logo-text,
    .el-menu-item span,
    .el-sub-menu__title span {
      display: none;
    }
  }

  // ========================================
  // Logo区域优化
  // ========================================
  .logo {
    height: 64px;
    display: flex;
    align-items: center;
    padding: 0 20px;
    background: rgba(0, 0, 0, 0.25);
    flex-shrink: 0;
    position: relative;

    // Logo底部渐变分隔线
    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 20px;
      right: 20px;
      height: 1px;
      background: linear-gradient(90deg, transparent, rgba(37, 99, 235, 0.3), transparent);
    }

    .logo-icon {
      width: 40px;
      height: 40px;
      background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
      border-radius: var(--border-radius-lg);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 12px;
      flex-shrink: 0;
      transition: all 0.3s ease;
      box-shadow: 0 4px 16px rgba(37, 99, 235, 0.4);

      span {
        font-size: 22px;
        font-weight: 700;
        color: #fff;
      }

      &:hover {
        transform: scale(1.05);
        box-shadow: 0 6px 20px rgba(37, 99, 235, 0.5);
      }
    }

    .logo-text {
      font-size: 15px;
      font-weight: 600;
      color: #fff;
      white-space: nowrap;
      letter-spacing: 1px;
      position: relative;

      // Logo文字品牌色点缀
      &::after {
        content: '';
        position: absolute;
        bottom: -2px;
        left: 0;
        width: 100%;
        height: 2px;
        background: linear-gradient(90deg, var(--color-primary), transparent);
        opacity: 0.5;
      }
    }
  }

  // ========================================
  // 菜单滚动区域优化
  // ========================================
  .menu-scrollbar {
    flex: 1;
    overflow: hidden;
    padding: 16px 0;

    :deep(.el-scrollbar__wrap) {
      overflow-x: hidden;
    }

    // 菜单样式优化
    .el-menu {
      border-right: none;
      padding: 8px 0;

      .el-menu-item,
      .el-sub-menu__title {
        height: 48px;
        line-height: 48px;
        margin: 4px 12px;
        border-radius: var(--border-radius-lg);
        transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
        font-size: 14px;
        font-weight: 500;
        position: relative;
        overflow: hidden;
        white-space: nowrap;
        text-overflow: ellipsis;

        &:hover {
          background: rgba(255, 255, 255, 0.1) !important;
          color: var(--color-primary);
        }

        .el-icon {
          font-size: 18px;
          margin-right: 12px;
          transition: transform 0.2s ease;
        }

        &:hover .el-icon {
          transform: scale(1.1);
        }
      }

      // 选中状态增强
      .el-menu-item.is-active {
        background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%) !important;
        color: #fff;
        font-weight: 600;
        box-shadow: 0 4px 16px rgba(37, 99, 235, 0.5);

        // 选中左侧指示器
        &::before {
          content: '';
          position: absolute;
          left: 0;
          top: 50%;
          transform: translateY(-50%);
          width: 4px;
          height: 24px;
          background: #fff;
          border-radius: 0 4px 4px 0;
          box-shadow: 0 2px 8px rgba(255, 255, 255, 0.3);
        }

        .el-icon {
          color: #fff;
          transform: scale(1.1);
        }
      }

      // 子菜单优化
      .el-sub-menu {
        .el-menu {
          .el-menu-item {
            padding-left: 56px !important;
            min-width: auto;
            margin: 4px 12px;
            font-size: 13px;
            height: 42px;
            line-height: 42px;
            overflow: hidden;
            white-space: nowrap;
            text-overflow: ellipsis;

            &:hover {
              background: rgba(37, 99, 235, 0.15) !important;
            }

            &.is-active {
              background: rgba(37, 99, 235, 0.9) !important;
            }
          }
        }

        &.is-active > .el-sub-menu__title {
          color: var(--color-primary);
          background: rgba(37, 99, 235, 0.1) !important;
        }

        // 子菜单展开图标
        .el-sub-menu__icon-arrow {
          transition: transform 0.3s ease;
        }

        &.is-opened > .el-sub-menu__title .el-sub-menu__icon-arrow {
          transform: rotate(180deg);
          color: var(--color-primary);
        }
      }
    }
  }

  // ========================================
  // 折叠按钮优化
  // ========================================
  .collapse-toggle {
    height: 56px;
    display: flex;
    align-items: center;
    justify-content: flex-end;
    padding: 0 20px;
    color: rgba(255, 255, 255, 0.6);
    cursor: pointer;
    background: rgba(0, 0, 0, 0.25);
    transition: all 0.25s ease;
    position: relative;

    // 折叠按钮顶部装饰线
    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 20px;
      right: 20px;
      height: 1px;
      background: linear-gradient(90deg, transparent, rgba(37, 99, 235, 0.3), transparent);
    }

    &:hover {
      color: var(--color-primary);
      background: rgba(255, 255, 255, 0.08);

      .el-icon {
        transform: scale(1.2);
      }
    }

    .el-icon {
      transition: transform 0.3s ease;
    }
  }
}

// ========================================
// 主内容区
// ========================================
.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 0;
  background: var(--bg-page);

  // ========================================
  // 顶部导航栏优化
  // ========================================
  .header {
    height: 64px;
    background: var(--bg-card);
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 24px;
    box-shadow: var(--shadow-sm);
    z-index: 10;
    position: relative;

    // 顶部品牌色装饰线
    &::before {
      content: '';
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      height: 2px;
      background: linear-gradient(
        90deg,
        var(--color-primary) 0%,
        transparent 15%,
        transparent 85%,
        var(--color-primary) 100%
      );
      opacity: 0.6;
    }

    // ========================================
    // 头部左侧 - 面包屑优化
    // ========================================
    .header-left {
      display: flex;
      align-items: center;

      :deep(.el-breadcrumb) {
        font-size: 13px;

        .el-breadcrumb__item {
          .el-breadcrumb__inner {
            color: var(--color-text-secondary);
            font-weight: 400;
            transition: color 0.2s ease;

            &.is-link:hover {
              color: var(--color-primary);
            }
          }

          &:last-child .el-breadcrumb__inner {
            color: var(--color-text-primary);
            font-weight: 600;
            position: relative;

            // 当前页面标识
            &::after {
              content: '';
              position: absolute;
              bottom: -2px;
              left: 0;
              width: 100%;
              height: 2px;
              background: var(--color-primary);
              opacity: 0.5;
              border-radius: 1px;
            }
          }
        }

        .el-breadcrumb__separator {
          color: var(--color-text-placeholder);
          margin: 0 8px;
        }

        .el-breadcrumb__inner a,
        .el-breadcrumb__inner.is-link {
          display: inline-flex;
          align-items: center;

          &:hover {
            text-decoration: none;
          }
        }
      }
    }

    // ========================================
    // 头部右侧优化
    // ========================================
    .header-right {
      display: flex;
      align-items: center;
      gap: 20px;

      .header-badge {
        cursor: pointer;
        position: relative;

        .header-icon {
          color: var(--color-text-secondary);
          transition: all 0.25s ease;
          padding: 10px;
          border-radius: var(--border-radius-md);
          display: flex;
          align-items: center;
          justify-content: center;

          &:hover {
            color: var(--color-primary);
            background: var(--color-primary-bg-hover);
            transform: scale(1.15);
          }
        }

        :deep(.el-badge__content) {
          border: none;
          background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
          font-size: 11px;
          height: 18px;
          line-height: 18px;
          padding: 0 6px;
          font-weight: 600;
          box-shadow: 0 2px 6px rgba(37, 99, 235, 0.3);
        }

        &:hover :deep(.el-badge__content) {
          transform: scale(1.1);
        }
      }

      // 主题切换按钮
      .theme-toggle {
        cursor: pointer;
        width: 40px;
        height: 40px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: var(--border-radius-md);
        color: var(--color-text-secondary);
        transition: all 0.25s ease;

        &:hover {
          color: var(--color-primary);
          background: var(--color-primary-bg-hover);
          transform: rotate(15deg);
        }
      }

      // ========================================
      // 用户信息优化
      // ========================================
      .user-info {
        display: flex;
        align-items: center;
        cursor: pointer;
        padding: 8px 16px;
        border-radius: var(--border-radius-lg);
        transition: all 0.25s ease;
        border: 1px solid transparent;
        position: relative;

        &:hover {
          background: var(--color-primary-bg-hover);
          border-color: rgba(37, 99, 235, 0.3);

          .user-avatar {
            transform: scale(1.05);
            box-shadow: 0 4px 12px rgba(37, 99, 235, 0.4);
          }

          .dropdown-icon {
            color: var(--color-primary);
            transform: rotate(180deg);
          }
        }

        .user-avatar {
          background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
          color: #fff;
          font-weight: 600;
          font-size: 14px;
          box-shadow: 0 2px 10px rgba(37, 99, 235, 0.3);
          transition: all 0.3s ease;
        }

        .user-detail {
          margin-left: 12px;
          display: flex;
          flex-direction: column;

          .user-name {
            font-size: 14px;
            font-weight: 600;
            color: var(--color-text-primary);
            line-height: 1.3;
          }

          .user-role {
            font-size: 12px;
            color: var(--color-text-secondary);
            line-height: 1.3;
          }
        }

        .dropdown-icon {
          margin-left: 8px;
          color: var(--color-text-placeholder);
          transition: all 0.3s ease;
          font-size: 12px;
        }
      }
    }
  }

  // ========================================
  // 内容区优化
  // ========================================
  .app-main {
    flex: 1;
    padding: 24px;
    overflow: auto;
    background: var(--bg-page);

    // 自定义滚动条
    &::-webkit-scrollbar {
      width: 6px;
      height: 6px;
    }

    &::-webkit-scrollbar-thumb {
      background: rgba(37, 99, 235, 0.3);
      border-radius: 3px;

      &:hover {
        background: rgba(37, 99, 235, 0.5);
      }
    }

    &::-webkit-scrollbar-track {
      background: transparent;
    }
  }
}

// ========================================
// 过渡动画优化
// ========================================
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.slide-fade-enter-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.slide-fade-leave-active {
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.slide-fade-enter-from {
  transform: translateX(24px);
  opacity: 0;
}

.slide-fade-leave-to {
  transform: translateX(-24px);
  opacity: 0;
}

// ========================================
// 下拉菜单样式优化
// ========================================
:deep(.el-dropdown-menu) {
  padding: 8px;
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-lg);
  border: 1px solid var(--border-color);
  margin-top: 8px;

  .el-dropdown-menu__item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 16px;
    font-size: 14px;
    border-radius: var(--border-radius-md);
    margin: 4px 0;
    transition: all 0.2s ease;
    color: var(--color-text-primary);

    .el-icon {
      font-size: 16px;
      color: var(--color-text-secondary);
      transition: all 0.2s ease;
    }

    &:hover {
      background: var(--color-primary-bg-hover);
      color: var(--color-primary-dark);

      .el-icon {
        color: var(--color-primary);
        transform: scale(1.1);
      }
    }

    &:active {
      background: var(--color-primary-bg);
    }
  }

  // 分隔线样式
  .el-dropdown-menu__item--divided {
    border-top: 1px solid var(--border-color);
    margin-top: 8px;
    padding-top: 12px;
  }
}

// ========================================
// 响应式适配优化
// ========================================
@media screen and (max-width: 1400px) {
  .sidebar {
    width: 220px;
  }

  .main-container .app-main {
    padding: 20px;
  }
}

@media screen and (max-width: 1200px) {
  .sidebar {
    width: 200px;
  }

  .main-container .header {
    padding: 0 20px;
  }
}

@media screen and (max-width: 992px) {
  .sidebar {
    width: 64px;

    .logo {
      padding: 0;
      justify-content: center;

      .logo-icon {
        margin: 0;
      }
    }

    .logo-text {
      display: none;
    }

    .collapse-toggle {
      padding: 0;
      justify-content: center;
    }
  }

  .main-container .app-main {
    padding: 16px;
  }
}

@media screen and (max-width: 768px) {
  .sidebar {
    width: 64px;

    .logo {
      padding: 0;
      justify-content: center;

      .logo-icon {
        margin: 0;
        width: 36px;
        height: 36px;
      }
    }

    .logo-text {
      display: none;
    }

    // 移动端菜单图标
    .el-menu-item,
    .el-sub-menu__title {
      padding-left: 20px !important;
      justify-content: center;

      .el-icon {
        margin-right: 0;
      }
    }
  }

  .main-container {
    .header {
      height: 56px;
      padding: 0 12px;

      .header-left :deep(.el-breadcrumb) {
        font-size: 12px;

        .el-breadcrumb__separator {
          margin: 0 4px;
        }
      }

      .header-right {
        gap: 12px;

        .header-badge .header-icon {
          padding: 6px;

          &:hover {
            transform: none;
          }
        }

        .user-info {
          padding: 6px 12px;

          .user-detail {
            display: none;
          }

          .dropdown-icon {
            display: none;
          }

          .user-avatar {
            width: 32px;
            height: 32px;
          }
        }
      }
    }

    .app-main {
      padding: 12px;
    }
  }
}

@media screen and (max-width: 480px) {
  .main-container {
    .header {
      padding: 0 8px;

      .header-left :deep(.el-breadcrumb) {
        // 超小屏幕只显示当前页
        .el-breadcrumb__item:not(:last-child) {
          display: none;
        }
      }

      .header-right {
        gap: 8px;
      }
    }

    .app-main {
      padding: 8px;
    }
  }
}
</style>
