export const formatDate = (dateStr, format = 'YYYY-MM-DD HH:mm:ss') => {
  if (!dateStr) return '-'
  
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

export const formatMoney = (amount, decimals = 2) => {
  if (amount === null || amount === undefined) return '0.00'
  return parseFloat(amount).toFixed(decimals)
}

export const formatNumber = (num) => {
  if (num === null || num === undefined) return '0'
  return parseInt(num).toLocaleString()
}

export const debounce = (fn, delay = 300) => {
  let timer = null
  return function (...args) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => {
      fn.apply(this, args)
    }, delay)
  }
}

export const throttle = (fn, limit = 300) => {
  let inThrottle = false
  return function (...args) {
    if (!inThrottle) {
      fn.apply(this, args)
      inThrottle = true
      setTimeout(() => (inThrottle = false), limit)
    }
  }
}

export const generateId = () => {
  return Date.now().toString(36) + Math.random().toString(36).substr(2)
}

export const validatePhone = (phone) => {
  const reg = /^1[3-9]\d{9}$/
  return reg.test(phone)
}

export const validateEmail = (email) => {
  const reg = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  return reg.test(email)
}

export const validateIdCard = (idCard) => {
  const reg = /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/
  return reg.test(idCard)
}

export const deepClone = (obj) => {
  if (obj === null || typeof obj !== 'object') return obj
  if (obj instanceof Date) return new Date(obj.getTime())
  if (obj instanceof Array) return obj.map(item => deepClone(item))
  if (typeof obj === 'object') {
    const clonedObj = {}
    for (const key in obj) {
      if (obj.hasOwnProperty(key)) {
        clonedObj[key] = deepClone(obj[key])
      }
    }
    return clonedObj
  }
}

export const getStatusText = (status, type = 'default') => {
  const statusMap = {
    default: {
      ACTIVE: '启用',
      INACTIVE: '停用',
      PENDING: '待处理',
      COMPLETED: '已完成',
      CANCELLED: '已取消'
    },
    order: {
      PENDING: '待支付',
      PAID: '已支付',
      SHIPPED: '已发货',
      COMPLETED: '已完成',
      CANCELLED: '已取消'
    },
    member: {
      ACTIVE: '正常',
      INACTIVE: '冻结',
      BRONZE: '青铜会员',
      SILVER: '白银会员',
      GOLD: '黄金会员',
      PLATINUM: '铂金会员',
      DIAMOND: '钻石会员'
    },
    product: {
      ACTIVE: '上架',
      INACTIVE: '下架',
      DELETED: '已删除'
    }
  }
  
  const map = statusMap[type] || statusMap.default
  return map[status] || status
}

export const getStatusType = (status, type = 'default') => {
  const typeMap = {
    default: {
      ACTIVE: 'success',
      INACTIVE: 'danger',
      PENDING: 'warning',
      COMPLETED: 'success',
      CANCELLED: 'danger'
    },
    order: {
      PENDING: 'warning',
      PAID: 'primary',
      SHIPPED: 'info',
      COMPLETED: 'success',
      CANCELLED: 'danger'
    },
    member: {
      ACTIVE: 'success',
      INACTIVE: 'danger',
      BRONZE: 'default',
      SILVER: 'info',
      GOLD: 'warning',
      PLATINUM: 'success',
      DIAMOND: 'danger'
    },
    product: {
      ACTIVE: 'success',
      INACTIVE: 'warning',
      DELETED: 'danger'
    }
  }
  
  const map = typeMap[type] || typeMap.default
  return map[status] || 'info'
}
