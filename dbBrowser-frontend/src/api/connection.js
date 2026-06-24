import api from '../api/axios';

export const connectionApi = {
  getAll: () => api.get('/connections'),
  create: (data) => api.post('/connections', data),
  update: (id, data) => api.put(`/connections/${id}`, data),
  delete: (id) => api.delete(`/connections/${id}`),
  test: (data) => api.post('/connections/test', data),
};
