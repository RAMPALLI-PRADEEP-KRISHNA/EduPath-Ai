const axios = require('axios');
const API_BASE = 'http://localhost:8080/api/v1';

async function run() {
  try {
    // Register
    const email = 'verify_' + Date.now() + '@test.com';
    await axios.post(`${API_BASE}/auth/register`, {
      email,
      password: 'password123',
      fullName: 'Verify User',
      currentClass: 12,
      board: 'CBSE',
      state: 'Delhi'
    });

    const loginRes = await axios.post(`${API_BASE}/auth/login`, {
      email,
      password: 'password123'
    });
    const config = { headers: { Authorization: `Bearer ${loginRes.data.accessToken}` } };

    const startRes = await axios.post(`${API_BASE}/quiz-sessions`, {}, config);
    const sessionId = startRes.data.id;
    console.log('Started Quiz Session:', sessionId);
    console.log('User Email:', email);
    console.log('Password:', 'password123');

    for (let i = 0; i < 57; i++) {
      const nextQRes = await axios.get(`${API_BASE}/quiz-sessions/${sessionId}/next-question`, config);
      await axios.post(`${API_BASE}/quiz-sessions/${sessionId}/answers`, {
        answers: [{
          questionId: nextQRes.data.id,
          selectedOptionIndex: 4,
          timeTakenSeconds: 3
        }]
      }, config);
    }
    console.log('Answered 57 questions.');
  } catch (e) {
    console.error('Error:', e.response ? e.response.data : e.message);
  }
}
run();
