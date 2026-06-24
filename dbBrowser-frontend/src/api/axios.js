import axios from 'axios';
import { encrypt, decrypt } from '../utils/aes';
import { getToken, clearAuth } from '../utils/storage';
import { API_BASE_URL } from '../utils/constants';
import { message } from 'antd';

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 300000,
});

api.interceptors.request.use(
  (config) => {
    const token = getToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }

    if (config.method === 'post' || config.method === 'put') {
      if (config.data && !(config.data instanceof FormData)) {
        const isAuthRequest = config.url && (config.url.startsWith('/auth/') || config.url.startsWith('/api/auth'));
        if (!isAuthRequest) {
          const encrypted = encrypt(JSON.stringify(config.data));
          config.data = encrypted;
          config.headers['Content-Type'] = 'text/plain';
        }
      }
    }

    return config;
  },
  (error) => Promise.reject(error)
);

function tryDecryptData(data) {
  if (typeof data === 'string') {
    try {
      const decrypted = decrypt(data);
      return JSON.parse(decrypted);
    } catch (e) {
      try {
        return JSON.parse(data);
      } catch (e2) {
        return { message: data };
      }
    }
  }
  return data;
}

api.interceptors.response.use(
  (response) => {
    response.data = tryDecryptData(response.data);
    return response;
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      const url = error.config?.url || '';
      const isAuthEndpoint = url.startsWith('/auth/') || url.startsWith('/api/auth');
      if (!isAuthEndpoint) {
        clearAuth();
        window.location.href = '/login';
      }
    }
    if (error.response && error.response.data) {
      error.response.data = tryDecryptData(error.response.data);
    }
    return Promise.reject(error);
  }
);

export default api;
