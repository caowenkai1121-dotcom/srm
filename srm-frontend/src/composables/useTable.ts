import { ref, reactive, type Ref } from 'vue'
import type { PageParams, PageResult, ApiResponse } from '@/types/api'

export interface UseTableReturn<T = any> {
  queryParams: PageParams & Record<string, any>
  loading: Ref<boolean>
  tableData: Ref<T[]>
  total: Ref<number>
  getList: () => Promise<void>
  handleQuery: () => void
  resetQuery: () => void
  handleSizeChange: () => void
  handlePageChange: () => void
}

export function useTable<T = any>(
  listFn: (params: any) => Promise<ApiResponse<PageResult<T>>>,
  defaults: Record<string, any> = {}
): UseTableReturn<T> {
  const loading = ref(false)
  const tableData = ref<T[]>([]) as Ref<T[]>
  const total = ref(0)

  const queryParams = reactive<PageParams & Record<string, any>>({
    page: 1,
    pageSize: 10,
    ...defaults
  })

  const defaultParams = { page: 1, pageSize: 10, ...defaults }

  const getList = async () => {
    loading.value = true
    try {
      const res = await listFn(queryParams)
      tableData.value = (res.data as PageResult<T>).records ?? []
      total.value = (res.data as PageResult<T>).total ?? 0
    } catch (error) {
      console.error('获取列表失败：', error)
    } finally {
      loading.value = false
    }
  }

  const handleQuery = () => {
    queryParams.page = 1
    getList()
  }

  const resetQuery = () => {
    Object.assign(queryParams, defaultParams)
    handleQuery()
  }

  const handleSizeChange = () => {
    queryParams.page = 1
    getList()
  }

  const handlePageChange = () => {
    getList()
  }

  return { queryParams, loading, tableData, total, getList, handleQuery, resetQuery, handleSizeChange, handlePageChange }
}
