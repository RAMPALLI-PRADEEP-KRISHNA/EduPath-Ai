const axios = require('axios');

const API_BASE = 'http://localhost:8080/api/v1';
let token = '';
let sessionId = '';

async function runTest() {
  try {
    console.log('--- 1. Register ---');
    const registerRes = await axios.post(`${API_BASE}/auth/register`, {
      fullName: 'Integration Test User',
      email: 'integration@test.com',
      password: 'password123',
      currentClass: 12,
      board: 'CBSE',
      state: 'TestState'
    }).catch(e => e.response);
    console.log('Register Status:', registerRes.status);

    console.log('\n--- 2. Login ---');
    const loginRes = await axios.post(`${API_BASE}/auth/login`, {
      email: 'integration@test.com',
      password: 'password123'
    });
    console.log('Login Status:', loginRes.status);
    token = loginRes.data.accessToken;
    console.log('JWT Received:', !!token);

    const config = { headers: { Authorization: `Bearer ${token}` } };

    console.log('\n--- 3. Student Profile ---');
    const profileRes = await axios.get(`${API_BASE}/students/me`, config);
    console.log('Profile Status:', profileRes.status);
    console.log('Profile Data:', profileRes.data.fullName);

    console.log('\n--- 4. Dashboard ---');
    const dashRes = await axios.get(`${API_BASE}/dashboard`, config);
    console.log('Dashboard Status:', dashRes.status);

    console.log('\n--- 5. Start Quiz ---');
    const startRes = await axios.post(`${API_BASE}/quiz-sessions`, {}, config);
    console.log('Start Quiz Status:', startRes.status);
    sessionId = startRes.data.id;
    console.log('Session ID:', sessionId);

    console.log('\n--- 6. Get Next Question ---');
    const nextQRes = await axios.get(`${API_BASE}/quiz-sessions/${sessionId}/next-question`, config);
    console.log('Next Question Status:', nextQRes.status);
    console.log('Question:', nextQRes.data.questionText);

    console.log('\n--- 7. Answer Question ---');
    const ansRes = await axios.post(`${API_BASE}/quiz-sessions/${sessionId}/answers`, {
      answers: [{
        questionId: nextQRes.data.id,
        selectedOptionIndex: 3,
        timeTakenSeconds: 5
      }]
    }, config);
    console.log('Answer Status:', ansRes.status);

    console.log('\n--- 8. Submit Quiz ---');
    // Note: Quiz submission normally requires all 60 questions, but we will test the endpoint anyway.
    const submitRes = await axios.post(`${API_BASE}/quiz-sessions/${sessionId}/submit`, {}, config);
    console.log('Submit Status:', submitRes.status);

    console.log('\n--- 9. Recommendations ---');
    const recRes = await axios.get(`${API_BASE}/recommendations/${sessionId}`, config);
    console.log('Recommendations Status:', recRes.status);

  } catch (error) {
    console.error('Test Failed:', error.response ? error.response.data : error.message);
  }
}

runTest();
