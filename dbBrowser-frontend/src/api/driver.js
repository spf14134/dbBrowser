import api from '../api/axios';

export const driverApi = {
  upload: (file, metadata) => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('driverClassName', metadata.driverClass);
    formData.append('displayName', metadata.displayName);
    formData.append('defaultPort', metadata.defaultPort);
    formData.append('jdbcUrlPrefix', metadata.jdbcUrlPrefix);
    return api.post('/drivers/upload', formData);
  },
  list: () => api.get('/drivers/list'),
};
