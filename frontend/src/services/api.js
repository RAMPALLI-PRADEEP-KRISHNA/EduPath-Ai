import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add a request interceptor to attach JWT token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Add a response interceptor to handle 401s without logging out on 403s
api.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    if (error.response) {
      const status = error.response.status;
      if (status === 401) {
        // Clear token and reload/redirect to login
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        window.location.href = '/login';
      } else if (status === 403) {
        error.accessDenied = true;
        error.userMessage = 'Access denied. You do not have permission to perform this action.';
      } else if (status === 404) {
        console.error('Not Found (404): The requested resource was not found.');
      } else if (status >= 500) {
        console.error('Server Error (500+): An unexpected error occurred on the server.');
      }
    }
    return Promise.reject(error);
  }
);

export default api;
