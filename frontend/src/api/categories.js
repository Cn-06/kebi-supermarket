import axios from './axios'

export const getCategories = (params) => axios.get('/api/categories', { params })
export const getCategory = (id) => axios.get(`/api/categories/${id}`)
export const createCategory = (data) => axios.post('/api/categories', data)
export const updateCategory = (id, data) => axios.put(`/api/categories/${id}`, data)
export const deleteCategory = (id) => axios.delete(`/api/categories/${id}`)