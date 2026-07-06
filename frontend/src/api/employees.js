import axios from './axios'

export const getEmployees = (params) => axios.get('/api/employees', { params })
export const getEmployee = (id) => axios.get(`/api/employees/${id}`)
export const createEmployee = (data) => axios.post('/api/employees', data)
export const updateEmployee = (id, data) => axios.put(`/api/employees/${id}`, data)
export const deleteEmployee = (id) => axios.delete(`/api/employees/${id}`)