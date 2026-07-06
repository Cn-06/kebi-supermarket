import axios from './axios'

export const getInventory = (params) => axios.get('/api/inventory', { params })
export const getInventoryById = (id) => axios.get(`/api/inventory/${id}`)
export const createInventory = (data) => axios.post('/api/inventory', data)
export const updateInventory = (id, data) => axios.put(`/api/inventory/${id}`, data)
export const deleteInventory = (id) => axios.delete(`/api/inventory/${id}`)