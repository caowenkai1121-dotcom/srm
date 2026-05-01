import { defineStore } from 'pinia'
import { ref, watch } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebar = ref({
    isCollapse: localStorage.getItem('sidebar-collapse') === 'true'
  })

  const theme = ref(localStorage.getItem('srm-theme') || 'light')

  const device = ref('desktop')

  function applyTheme(t) {
    const html = document.documentElement
    if (t === 'dark') {
      html.classList.add('dark')
    } else {
      html.classList.remove('dark')
    }
  }

  applyTheme(theme.value)

  watch(theme, (val) => {
    localStorage.setItem('srm-theme', val)
    applyTheme(val)
  })

  function toggleSidebar() {
    sidebar.value.isCollapse = !sidebar.value.isCollapse
    localStorage.setItem('sidebar-collapse', sidebar.value.isCollapse)
  }

  function closeSidebar() {
    sidebar.value.isCollapse = true
    localStorage.setItem('sidebar-collapse', 'true')
  }

  function toggleDevice(d) {
    device.value = d
  }

  function toggleTheme() {
    theme.value = theme.value === 'dark' ? 'light' : 'dark'
  }

  function setTheme(t) {
    theme.value = t
  }

  return {
    sidebar,
    theme,
    device,
    toggleSidebar,
    closeSidebar,
    toggleDevice,
    toggleTheme,
    setTheme
  }
})
