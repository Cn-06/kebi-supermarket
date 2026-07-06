import axios from './axios'

export const getSuppliers = (params) => axios.get('/api/suppliers', { params })
export const getSupplier = (id) => axios.get(`/api/suppliers/${id}`)
export const createSupplier = (data) => axios.post('/api/suppliers', data)
export const updateSupplier = (id, data) => axios.put(`/api/suppliers/${id}`, data)
export const deleteSupplier = (id) => axios.delete(`/api/suppliers/${id}`)
