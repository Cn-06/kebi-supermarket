import { ref } from 'vue'

const loadingCount = ref(0)
const loadingText = ref('加载中...')

export const useLoading = () => {
  const startLoading = (text = '加载中...') => {
    loadingCount.value++
    loadingText.value = text
  }

  const endLoading = () => {
    if (loadingCount.value > 0) {
      loadingCount.value--
    }
  }

  const isLoading = () => {
    return loadingCount.value > 0
  }

  const getLoadingText = () => {
    return loadingText.value
  }

  return {
    startLoading,
    endLoading,
    isLoading,
    getLoadingText,
    loadingCount,
    loadingText
  }
}

export const loadingPlugin = {
  install(app) {
    const { startLoading, endLoading, isLoading, getLoadingText } = useLoading()
    
    app.config.globalProperties.$loading = {
      start: startLoading,
      end: endLoading,
      isLoading,
      getText: getLoadingText
    }
  }
}
