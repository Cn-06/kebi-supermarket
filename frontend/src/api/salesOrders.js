import axios from './axios'

export const getSalesOrders = (params) => axios.get('/api/sales-orders', { params })
export const getSalesOrder = (id) => axios.get(`/api/sales-orders/${id}`)
export const createSalesOrder = (data) => axios.post('/api/sales-orders', data)
export const updateSalesOrder = (id, data) => axios.put(`/api/sales-orders/${id}`, data)
export const deleteSalesOrder = (id) => axios.delete(`/api/sales-orders/${id}`)
export const getSalesOrderItems = (id) => axios.get(`/api/sales-orders/${id}/items`)
