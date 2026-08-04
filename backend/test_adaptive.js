const axios = require('axios');
const API_BASE = 'http://localhost:8080/api/v1';

async function runAdaptiveTest() {
  try {
    const loginRes = await axios.post(`${API_BASE}/auth/login`, {
      email: 'integration@test.com',
      password: 'password123'
    });
    const config = { headers: { Authorization: `Bearer ${loginRes.data.accessToken}` } };

    const startRes = await axios.post(`${API_BASE}/quiz-sessions`, {}, config);
    const sessionId = startRes.data.id;
    console.log('Started Quiz Session:', sessionId);

    let questionsAnswered = 0;
    const categoryCounts = { R: 0, I: 0, A: 0, S: 0, E: 0, C: 0 };
    const answeredIds = new Set();

    while (questionsAnswered < 60) {
      const nextQRes = await axios.get(`${API_BASE}/quiz-sessions/${sessionId}/next-question`, config);
      if (!nextQRes.data) {
        console.log('No more questions returned at count:', questionsAnswered);
        break;
      }
      
      const q = nextQRes.data;
      if (answeredIds.has(q.id)) {
        console.error('DUPLICATE QUESTION DETECTED:', q.id);
        break;
      }
      answeredIds.add(q.id);
      categoryCounts[q.riasecCode]++;
      
      if (questionsAnswered < 15 || questionsAnswered > 55) {
         console.log(`Q${questionsAnswered + 1}: ${q.riasecCode} - ID ${q.id} - ${q.questionText}`);
      }

      await axios.post(`${API_BASE}/quiz-sessions/${sessionId}/answers`, {
        answers: [{
          questionId: q.id,
          selectedOptionIndex: 4, // Strongly Agree
          timeTakenSeconds: 5
        }]
      }, config);
      
      questionsAnswered++;
    }

    console.log('Total Answered:', questionsAnswered);
    console.log('Category Counts:', categoryCounts);

    const submitRes = await axios.post(`${API_BASE}/quiz-sessions/${sessionId}/submit`, {}, config);
    console.log('Submit Status:', submitRes.status);

    const recRes = await axios.get(`${API_BASE}/recommendations/${sessionId}`, config);
    console.log('Recommendations Generated:', recRes.data.length);
    if (recRes.data.length > 0) {
        console.log('Top Recommendation:', recRes.data[0].recommendedCourse);
    }

  } catch (e) {
    console.error('Error:', e.response ? e.response.data : e.message);
  }
}
runAdaptiveTest();
