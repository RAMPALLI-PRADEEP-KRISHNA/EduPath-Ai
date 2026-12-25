import api from './api';

export const studentService = {
  getProfile: async () => {
    const response = await api.get('/students/me');
    return response.data;
  },
  
  updateProfile: async (data) => {
    const response = await api.put('/students/me', data);
    return response.data;
  }
};
