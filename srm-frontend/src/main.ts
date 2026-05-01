import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import 'element-plus/dist/index.css'

import App from './App.vue'
import router from './router'
import './assets/styles/variables.css'
import './assets/styles/dark.css'
import './styles/index.scss'
import './styles/global.scss'

// 仅注册实际使用的Element Plus图标，避免全量导入影响构建体积
import {
  ArrowLeft, ArrowRight, Avatar, Back, Bell, Bottom, Camera,
  ChatDotRound, Check, CircleCheck, CircleCheckFilled, CircleClose,
  Clock, Close, Coin, Connection, CopyDocument, Cpu,
  DataAnalysis, DataLine, Delete, Document, DocumentChecked, Download,
  Edit, EditPen, Finished, Goods, Grid, Histogram,
  InfoFilled, Key, Link, List, Lock, Medal, Money, Moon,
  Odometer, OfficeBuilding, Phone, Picture, PieChart, Plus,
  Position, Promotion, Refresh, RefreshLeft, Right, Search,
  Service, Setting, ShoppingCart, Sort, Sunny, Switch, SwitchButton,
  Tickets, Top, TrendCharts, Trophy, TrophyBase, Unlock,
  Upload, User, Van, View, Wallet, Warning, WarningFilled
} from '@element-plus/icons-vue'

const icons = {
  ArrowLeft, ArrowRight, Avatar, Back, Bell, Bottom, Camera,
  ChatDotRound, Check, CircleCheck, CircleCheckFilled, CircleClose,
  Clock, Close, Coin, Connection, CopyDocument, Cpu,
  DataAnalysis, DataLine, Delete, Document, DocumentChecked, Download,
  Edit, EditPen, Finished, Goods, Grid, Histogram,
  InfoFilled, Key, Link, List, Lock, Medal, Money, Moon,
  Odometer, OfficeBuilding, Phone, Picture, PieChart, Plus,
  Position, Promotion, Refresh, RefreshLeft, Right, Search,
  Service, Setting, ShoppingCart, Sort, Sunny, Switch, SwitchButton,
  Tickets, Top, TrendCharts, Trophy, TrophyBase, Unlock,
  Upload, User, Van, View, Wallet, Warning, WarningFilled
}

const app = createApp(App)

for (const [key, component] of Object.entries(icons)) {
  app.component(key, component)
}

app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn as any })

app.mount('#app')
