import axios from './axios'

export const promotionsApi = {
  getAll: (params) => axios.get('/api/promotions', { params }),
  getActive: () => axios.get('/api/promotions/active'),
  getById: (id) => axios.get(`/api/promotions/${id}`),
  getByStatus: (status) => axios.get(`/api/promotions/status/${status}`),
  getByType: (type) => axios.get(`/api/promotions/type/${type}`),
  getProducts: (id) => axios.get(`/api/promotions/${id}/products`),
  create: (data) => axios.post('/api/promotions', data),
  update: (id, data) => axios.put(`/api/promotions/${id}`, data),
  updateStatus: (id, status) => axios.put(`/api/promotions/${id}/status?status=${status}`),
  delete: (id) => axios.delete(`/api/promotions/${id}`),
  addProducts: (id, productIds) => axios.post(`/api/promotions/${id}/products`, { productIds }),
  removeProducts: (id, productIds) => axios.delete(`/api/promotions/${id}/products`, { data: { productIds } })
}
