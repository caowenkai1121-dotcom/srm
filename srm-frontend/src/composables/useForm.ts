import { ref, reactive, type Ref } from 'vue'

export interface UseFormOptions {
  beforeOpen?: (ctx: { mode: 'add' | 'edit'; row: any }) => void
}

export interface UseFormReturn<T extends Record<string, any>> {
  formVisible: Ref<boolean>
  formLoading: Ref<boolean>
  formData: T
  isEdit: Ref<boolean>
  handleAdd: (extraData?: Partial<T>) => void
  handleEdit: (row: any, loadDetailFn?: (row: any) => Promise<T>) => Promise<void>
  handleSubmit: (submitFn: (formData: T) => Promise<void>) => Promise<void>
  closeForm: () => void
}

export function useForm<T extends Record<string, any>>(
  formDefaults: T,
  options: UseFormOptions = {}
): UseFormReturn<T> {
  const { beforeOpen } = options

  const formVisible = ref(false)
  const formLoading = ref(false)
  const isEdit = ref(false)
  const formData = reactive<T>({ ...formDefaults }) as T

  const handleAdd = (extraData?: Partial<T>) => {
    isEdit.value = false
    Object.assign(formData, formDefaults, extraData ?? {})
    if (beforeOpen) beforeOpen({ mode: 'add', row: null })
    formVisible.value = true
  }

  const handleEdit = async (row: any, loadDetailFn?: (row: any) => Promise<T>) => {
    isEdit.value = true
    if (loadDetailFn) {
      try {
        const detail = await loadDetailFn(row)
        Object.assign(formData, formDefaults, detail)
      } catch (error) {
        console.error('获取详情失败：', error)
        return
      }
    } else {
      Object.assign(formData, formDefaults, row)
    }
    if (beforeOpen) beforeOpen({ mode: 'edit', row })
    formVisible.value = true
  }

  const handleSubmit = async (submitFn: (formData: T) => Promise<void>) => {
    try {
      formLoading.value = true
      await submitFn(formData)
      formVisible.value = false
    } catch (error) {
      console.error('提交失败：', error)
    } finally {
      formLoading.value = false
    }
  }

  const closeForm = () => {
    formVisible.value = false
  }

  return { formVisible, formLoading, formData, isEdit, handleAdd, handleEdit, handleSubmit, closeForm }
}
