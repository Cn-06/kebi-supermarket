import axios from './axios'

export const dashboardApi = {
  getSummary: () => axios.get('/api/dashboard/summary'),
  getSalesTrend: (days = 7) => axios.get(`/api/dashboard/sales-trend?days=${days}`),
  getMemberLevelDistribution: () => axios.get('/api/dashboard/member-level-distribution'),
  getCategorySales: () => axios.get('/api/dashboard/category-sales'),
  getLatestOrders: (limit = 10) => axios.get(`/api/dashboard/latest-orders?limit=${limit}`),
  getTopProducts: (limit = 10) => axios.get(`/api/dashboard/top-products?limit=${limit}`),
  getLowStockProducts: () => axios.get('/api/dashboard/low-stock-products'),
  getExpiringPromotions: () => axios.get('/api/dashboard/expiring-promotions')
}