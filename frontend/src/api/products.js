import axios from './axios'

export const getProducts = (params) => axios.get('/api/products', { params })
export const getProduct = (id) => axios.get(`/api/products/${id}`)
export const createProduct = (data) => axios.post('/api/products', data)
export const updateProduct = (id, data) => axios.put(`/api/products/${id}`, data)
export const deleteProduct = (id) => axios.delete(`/api/products/${id}`)