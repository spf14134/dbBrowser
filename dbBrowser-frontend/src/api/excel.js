import api from '../api/axios';

export const excelApi = {
  import: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post('/excel/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  export: (connectionName, sql) => {
    return api.get('/excel/export', {
      params: { connectionName, sql },
      responseType: 'blob',
    });
  },
};
