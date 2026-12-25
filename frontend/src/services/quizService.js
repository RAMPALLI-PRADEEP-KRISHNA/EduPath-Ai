import api from './api';

export const quizService = {
  startSession: async () => {
    const response = await api.post('/quiz-sessions');
    return response.data;
  },
  
  getNextQuestion: async (sessionId) => {
    const response = await api.get(`/quiz-sessions/${sessionId}/next-question`);
    return response.data;
  },
  
  submitAnswer: async (sessionId, data) => {
    const response = await api.post(`/quiz-sessions/${sessionId}/answers`, data);
    return response.data;
  },
  
  submitQuiz: async (sessionId) => {
    const response = await api.post(`/quiz-sessions/${sessionId}/submit`);
    return response.data;
  },

  getHistory: async () => {
    const response = await api.get('/quiz-sessions');
    return response.data;
  },

  getActiveQuestions: async () => {
    const response = await api.get('/questions');
    return response.data;
  },

  getAnswers: async (sessionId) => {
    const response = await api.get(`/quiz-sessions/${sessionId}/answers`);
    return response.data;
  },

  getSession: async (sessionId) => {
    const response = await api.get(`/quiz-sessions/${sessionId}`);
    return response.data;
  },
};
