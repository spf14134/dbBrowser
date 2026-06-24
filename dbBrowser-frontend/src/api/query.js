import api from '../api/axios';

export const queryApi = {
  execute: (data) => api.post('/query/execute', data),
  update: (data) => api.post('/query/update', data),
  getHistory: (connectionName) => api.get(`/query/history/${connectionName}`),
};
