import api from './api';

export const feedbackService = {
  submitFeedback: async (sessionId, data) => {
    // data should contain: chosenCourse, actualSelectedCourse, satisfactionRating, recommendationHelpfulness, feedbackText, topRecommendationsJson
    const response = await api.post(`/feedback/submit/${sessionId}`, data);
    return response.data;
  }
};
