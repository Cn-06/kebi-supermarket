import axios from './axios'

export const getPurchaseOrders = (params) => axios.get('/api/purchase-orders', { params })
export const getPurchaseOrder = (id) => axios.get(`/api/purchase-orders/${id}`)
export const createPurchaseOrder = (data) => axios.post('/api/purchase-orders', data)
export const updatePurchaseOrder = (id, data) => axios.put(`/api/purchase-orders/${id}`, data)
export const deletePurchaseOrder = (id) => axios.delete(`/api/purchase-orders/${id}`)
export const getPurchaseOrderItems = (id) => axios.get(`/api/purchase-orders/${id}/items`)
