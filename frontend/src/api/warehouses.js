import axios from './axios'

export const getWarehouses = (params) => axios.get('/api/warehouses', { params })
export const getWarehouse = (id) => axios.get(`/api/warehouses/${id}`)
export const createWarehouse = (data) => axios.post('/api/warehouses', data)
export const updateWarehouse = (id, data) => axios.put(`/api/warehouses/${id}`, data)
export const deleteWarehouse = (id) => axios.delete(`/api/warehouses/${id}`)
