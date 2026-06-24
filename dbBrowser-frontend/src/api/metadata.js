import api from '../api/axios';

export const metadataApi = {
  getSchema: (connectionName) => api.get(`/metadata/schema/${connectionName}`),
  getCatalogs: (connectionName) => api.get(`/metadata/catalogs/${connectionName}`),
  getSchemas: (connectionName) => api.get(`/metadata/schemas/${connectionName}`),
  getTable: (connectionName, tableName) => api.get(`/metadata/table/${connectionName}/${tableName}`),
};
