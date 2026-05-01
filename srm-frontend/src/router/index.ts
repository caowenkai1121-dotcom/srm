import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth'

// 公共路由
export const constantRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/404',
    name: '404',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '404', hidden: true }
  }
]

// 动态路由（根据权限加载）
export const asyncRoutes = [
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      }
    ]
  },
  // 系统管理
  {
    path: '/system',
    name: 'System',
    component: () => import('@/layout/index.vue'),
    redirect: '/system/user',
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'role',
        name: 'Role',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', icon: 'UserFilled' }
      },
      {
        path: 'permission',
        name: 'Permission',
        component: () => import('@/views/system/permission/index.vue'),
        meta: { title: '权限管理', icon: 'Lock' }
      },
      {
        path: 'dept',
        name: 'Dept',
        component: () => import('@/views/system/dept/index.vue'),
        meta: { title: '部门管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'online',
        name: 'Online',
        component: () => import('@/views/system/online/index.vue'),
        meta: { title: '在线用户', icon: 'Monitor' }
      },
      {
        path: 'log',
        name: 'Log',
        component: () => import('@/views/system/log/index.vue'),
        meta: { title: '操作日志', icon: 'Document' }
      }
    ]
  },
  // 供应商管理
  {
    path: '/supplier',
    name: 'Supplier',
    component: () => import('@/layout/index.vue'),
    redirect: '/supplier/category',
    meta: { title: '供应商管理', icon: 'OfficeBuilding' },
    children: [
      {
        path: 'category',
        name: 'Category',
        component: () => import('@/views/supplier/category/index.vue'),
        meta: { title: '品类管理', icon: 'Grid' }
      },
      {
        path: 'entry',
        name: 'Entry',
        component: () => import('@/views/supplier/entry/index.vue'),
        meta: { title: '供应商准入', icon: 'DocumentChecked' }
      },
      {
        path: 'archive',
        name: 'Archive',
        component: () => import('@/views/supplier/archive/index.vue'),
        meta: { title: '供应商档案', icon: 'Tickets' }
      },
      {
        path: 'performance',
        name: 'Performance',
        component: () => import('@/views/supplier/performance/index.vue'),
        meta: { title: '绩效评估', icon: 'DataAnalysis' }
      },
      {
        path: 'risk',
        name: 'Risk',
        component: () => import('@/views/supplier/risk/index.vue'),
        meta: { title: '风险监控', icon: 'Warning' }
      },
      {
        path: 'blacklist',
        name: 'Blacklist',
        component: () => import('@/views/supplier/blacklist/index.vue'),
        meta: { title: '黑名单管理', icon: 'CircleClose' }
      },
      {
        path: 'archive/detail/:id',
        name: 'SupplierDetail',
        component: () => import('@/views/supplier/archive/detail.vue'),
        meta: { title: '供应商详情', icon: 'Document', hidden: true }
      },
      {
        path: 'panorama',
        name: 'Panorama',
        component: () => import('@/views/supplier/panorama/index.vue'),
        meta: { title: '供应商全景', icon: 'DataBoard' }
      },
      {
        path: 'development',
        name: 'Development',
        component: () => import('@/views/supplier/development/index.vue'),
        meta: { title: '发展计划', icon: 'TrendCharts' }
      },
      {
        path: 'development/detail/:id',
        name: 'DevelopmentDetail',
        component: () => import('@/views/supplier/development/detail.vue'),
        meta: { title: '发展计划详情', hidden: true }
      },
      {
        path: 'development/create',
        name: 'DevelopmentCreate',
        component: () => import('@/views/supplier/development/create.vue'),
        meta: { title: '创建发展计划', hidden: true }
      }
    ]
  },
  // 采购寻源管理（模块合并）
  {
    path: '/procurement',
    name: 'Procurement',
    component: () => import('@/layout/index.vue'),
    redirect: '/procurement/sourcing',
    meta: { title: '采购寻源', icon: 'ShoppingCart' },
    children: [
      {
        path: 'sourcing',
        name: 'ProcurementSourcing',
        component: () => import('@/views/procurement/sourcing/index.vue'),
        meta: { title: '寻源需求', icon: 'Search' }
      },
      {
        path: 'bidding',
        name: 'ProcurementBidding',
        component: () => import('@/views/procurement/bidding/index.vue'),
        meta: { title: '招标管理', icon: 'TrendCharts' }
      },
      {
        path: 'tender',
        name: 'ProcurementTender',
        component: () => import('@/views/procurement/tender/index.vue'),
        meta: { title: '投标管理', icon: 'Edit' }
      },
      {
        path: 'contract',
        name: 'ProcurementContract',
        component: () => import('@/views/procurement/contract/index.vue'),
        meta: { title: '合同管理', icon: 'Document' }
      },
      {
        path: 'order',
        name: 'ProcurementOrder',
        component: () => import('@/views/procurement/order/index.vue'),
        meta: { title: '采购订单', icon: 'List' }
      }
    ]
  },
  // 供应商门户
  {
    path: '/supplier-portal',
    name: 'SupplierPortal',
    component: () => import('@/layout/index.vue'),
    redirect: '/supplier-portal/bidding',
    meta: { title: '供应商门户', icon: 'OfficeBuilding' },
    children: [
      {
        path: 'bidding',
        name: 'SupplierBidding',
        component: () => import('@/views/supplier/bidding/index.vue'),
        meta: { title: '投标管理', icon: 'Edit' }
      },
      {
        path: 'orders',
        name: 'SupplierOrders',
        component: () => import('@/views/supplier/orders/index.vue'),
        meta: { title: '采购订单', icon: 'List' }
      }
    ]
  },
  // 质量管理
  {
    path: '/quality',
    name: 'Quality',
    component: () => import('@/layout/index.vue'),
    redirect: '/quality/standard',
    meta: { title: '质量管理', icon: 'CircleCheck' },
    children: [
      {
        path: 'standard',
        name: 'Standard',
        component: () => import('@/views/quality/standard/index.vue'),
        meta: { title: '质检标准', icon: 'DocumentChecked' }
      },
      {
        path: 'inspection',
        name: 'Inspection',
        component: () => import('@/views/quality/inspection/index.vue'),
        meta: { title: '质检记录', icon: 'Checked' }
      },
      {
        path: 'complaint',
        name: 'Complaint',
        component: () => import('@/views/quality/complaint/index.vue'),
        meta: { title: '客诉管理', icon: 'ChatDotSquare' }
      },
      {
        path: 'trace',
        name: 'Trace',
        component: () => import('@/views/quality/trace/index.vue'),
        meta: { title: '批次追溯', icon: 'Connection' }
      },
      {
        path: 'capa',
        name: 'CAPA',
        component: () => import('@/views/quality/capa/index.vue'),
        meta: { title: '8D CAPA', icon: 'Document' }
      },
      {
        path: 'capa/create',
        name: 'CAPACreate',
        component: () => import('@/views/quality/capa/create.vue'),
        meta: { title: '创建8D报告', hidden: true }
      },
      {
        path: 'capa/detail/:id',
        name: 'CAPADetail',
        component: () => import('@/views/quality/capa/detail.vue'),
        meta: { title: '8D报告详情', hidden: true }
      }
    ]
  },
  // 财务管理
  {
    path: '/finance',
    name: 'Finance',
    component: () => import('@/layout/index.vue'),
    redirect: '/finance/reconciliation',
    meta: { title: '财务管理', icon: 'Wallet' },
    children: [
      {
        path: 'reconciliation',
        name: 'Reconciliation',
        component: () => import('@/views/finance/reconciliation/index.vue'),
        meta: { title: '对账管理', icon: 'Tickets' }
      },
      {
        path: 'invoice',
        name: 'Invoice',
        component: () => import('@/views/finance/invoice/index.vue'),
        meta: { title: '发票管理', icon: 'Ticket' }
      },
      {
        path: 'payment',
        name: 'Payment',
        component: () => import('@/views/finance/payment/index.vue'),
        meta: { title: '付款管理', icon: 'Money' }
      }
    ]
  },
  // 消息中心
  {
    path: '/message',
    name: 'Message',
    component: () => import('@/layout/index.vue'),
    redirect: '/message/index',
    meta: { title: '消息中心', icon: 'Bell' },
    children: [
      {
        path: 'index',
        name: 'MessageList',
        component: () => import('@/views/message/index.vue'),
        meta: { title: '消息通知', icon: 'Bell' }
      }
    ]
  },
  // 数据分析
  {
    path: '/analysis',
    name: 'Analysis',
    component: () => import('@/layout/index.vue'),
    redirect: '/analysis/supplier',
    meta: { title: '数据分析', icon: 'DataBoard' },
    children: [
      {
        path: 'supplier',
        name: 'SupplierAnalysis',
        component: () => import('@/views/analysis/supplier/index.vue'),
        meta: { title: '供应商绩效', icon: 'DataLine' }
      },
      {
        path: 'purchase',
        name: 'PurchaseAnalysis',
        component: () => import('@/views/analysis/purchase/index.vue'),
        meta: { title: '采购分析', icon: 'PieChart' }
      },
      {
        path: 'quality',
        name: 'QualityAnalysis',
        component: () => import('@/views/analysis/quality/index.vue'),
        meta: { title: '质量分析', icon: 'Histogram' }
      }
    ]
  },
  // 404
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404',
    meta: { hidden: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: [...constantRoutes, ...asyncRoutes]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 皇家小虎SRM` : '皇家小虎SRM'

  const token = getToken()
  if (token) {
    if (to.path === '/login') {
      next({ path: '/' })
    } else {
      next()
    }
  } else {
    if (to.path === '/login') {
      next()
    } else {
      next(`/login?redirect=${to.path}`)
    }
  }
})

export default router
