import api from './api';

export const recommendationService = {
  getRecommendations: async (sessionId) => {
    const response = await api.get(`/recommendations/${sessionId}`);
    return response.data;
  },
  getV2Recommendations: async (sessionId) => {
    const customBase = api.defaults.baseURL.replace('/api/v1', '');
    const response = await api.get(`/api/v2/recommendations/${sessionId}`, {
      baseURL: customBase
    });
    return response.data;
  }
};
