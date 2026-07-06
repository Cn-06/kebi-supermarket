import axios from './axios'

export const getMembers = (params) => axios.get('/api/members', { params })
export const getMemberById = (id) => axios.get(`/api/members/${id}`)
export const getMemberByCardNo = (cardNo) => axios.get(`/api/members/card/${cardNo}`)
export const getMemberByPhone = (phone) => axios.get(`/api/members/phone/${phone}`)
export const createMember = (data) => axios.post('/api/members', data)
export const updateMember = (id, data) => axios.put(`/api/members/${id}`, data)
export const deleteMember = (id) => axios.delete(`/api/members/${id}`)
export const updateMemberPoints = (id, points) => axios.put(`/api/members/${id}/points?points=${points}`)
export const rechargeMember = (id, amount) => axios.post(`/api/members/${id}/recharge?amount=${amount}`)
export const memberLogin = (data) => axios.post('/api/members/login', data)

export const memberLevelsApi = {
  getAll: () => axios.get('/api/member-levels'),
  getActive: () => axios.get('/api/member-levels/active'),
  getById: (id) => axios.get(`/api/member-levels/${id}`),
  getByCode: (code) => axios.get(`/api/member-levels/code/${code}`),
  getByPoints: (points) => axios.get(`/api/member-levels/points/${points}`),
  create: (data) => axios.post('/api/member-levels', data),
  update: (id, data) => axios.put(`/api/member-levels/${id}`, data),
  delete: (id) => axios.delete(`/api/member-levels/${id}`)
}

export const memberTagsApi = {
  getAll: () => axios.get('/api/member-tags'),
  getActive: () => axios.get('/api/member-tags/active'),
  getById: (id) => axios.get(`/api/member-tags/${id}`),
  getByName: (name) => axios.get(`/api/member-tags/name/${name}`),
  create: (data) => axios.post('/api/member-tags', data),
  update: (id, data) => axios.put(`/api/member-tags/${id}`, data),
  delete: (id) => axios.delete(`/api/member-tags/${id}`)
}
