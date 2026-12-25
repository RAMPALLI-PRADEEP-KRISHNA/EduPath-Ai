import api from './api';

const ADMIN_BASE_URL =
  (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1').replace(/\/api\/v1\/?$/, '') +
  '/api/admin/course-profiles';

const adminConfig = { baseURL: ADMIN_BASE_URL };

export const courseProfileAdminApi = {
  getAllProfiles: async () => {
    const res = await api.get('', adminConfig);
    return res.data;
  },

  getCourses: async () => {
    const res = await api.get('/courses', adminConfig);
    return res.data;
  },

  getProfile: async (id) => {
    const res = await api.get(`/${id}`, adminConfig);
    return res.data;
  },

  getCourseHistory: async (courseId) => {
    const res = await api.get(`/course/${courseId}/history`, adminConfig);
    return res.data;
  },

  createDraft: async (payload) => {
    const res = await api.post('', payload, adminConfig);
    return res.data;
  },

  updateDraft: async (id, payload) => {
    const res = await api.put(`/${id}`, payload, adminConfig);
    return res.data;
  },

  createNewVersion: async (id, version) => {
    const res = await api.post(`/${id}/new-version`, { version }, adminConfig);
    return res.data;
  },

  submitForReview: async (id) => {
    const res = await api.post(`/${id}/submit`, {}, adminConfig);
    return res.data;
  },

  reviewProfile: async (id, payload) => {
    const res = await api.post(`/${id}/review`, payload, adminConfig);
    return res.data;
  },

  unlockCorrection: async (id) => {
    const res = await api.post(`/${id}/unlock-correction`, {}, adminConfig);
    return res.data;
  },

  activateProfile: async (id) => {
    const res = await api.post(`/${id}/activate`, {}, adminConfig);
    return res.data;
  },

  archiveProfile: async (id) => {
    const res = await api.post(`/${id}/archive`, {}, adminConfig);
    return res.data;
  },
};
