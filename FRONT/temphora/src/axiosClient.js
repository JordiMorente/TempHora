import axios from 'axios'

const axiosClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:5001',
});

axiosClient.interceptors.request.use(config => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

axiosClient.interceptors.response.use(
  (response) => response,
  (error) => {
    // Si el servidor devuelve 401 (No autorizado/Token caducado)
    if (error.response && error.response.status === 401) {
      // Evitar bucle si ya estamos en login
      if (!window.location.pathname.includes('/login')) {
         localStorage.clear();
         window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default axiosClient;