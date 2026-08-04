import api from './api';

export const recommendationService = {
  getRecommendations: async (sessionId) => {
    const response = await api.get(`/recommendations/${sessionId}`);
    return response.data;
  }
};
