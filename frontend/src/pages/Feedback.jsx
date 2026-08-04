import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { PageHeader } from '../components/PageHeader';
import { Card, CardHeader, CardContent } from '../components/Card';
import { Button } from '../components/Button';
import { Input } from '../components/Input';
import { ErrorMessage } from '../components/ErrorMessage';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { dashboardService } from '../services/dashboardService';
import { feedbackService } from '../services/feedbackService';
import { MessageSquare, Star, CheckCircle2, AlertCircle } from 'lucide-react';

export const Feedback = () => {
  const navigate = useNavigate();

  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(false);
  const [session, setSession] = useState(null);
  const [topRecs, setTopRecs] = useState([]);

  const [formData, setFormData] = useState({
    chosenCourse: '',
    actualSelectedCourse: '',
    satisfactionRating: 5,
    recommendationHelpfulness: 5,
    feedbackText: ''
  });

  useEffect(() => {
    const fetchSession = async () => {
      try {
        setLoading(true);
        const dashData = await dashboardService.getDashboardData();
        const latestSession = dashData.latestQuizSession;
        
        if (!latestSession || latestSession.status !== 'COMPLETED' && latestSession.status !== 'SCORED') {
          setError("You do not have a completed assessment eligible for feedback.");
          return;
        }

        setSession(latestSession);
        setTopRecs(dashData.topRecommendations || []);
      } catch (err) {
        setError("Failed to load session data. Please try again.");
      } finally {
        setLoading(false);
      }
    };
    fetchSession();
  }, []);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: name.includes('Rating') || name === 'recommendationHelpfulness' ? parseInt(value) : value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      setSubmitting(true);
      setError(null);
      
      const payload = {
        ...formData,
        topRecommendationsJson: JSON.stringify(topRecs)
      };

      await feedbackService.submitFeedback(session.id, payload);
      setSuccess(true);
    } catch (err) {
      if (err.response?.status === 409) {
        setError("You have already submitted feedback for this assessment.");
      } else {
        setError("Failed to submit feedback. Please try again.");
      }
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center py-20">
        <LoadingSpinner />
      </div>
    );
  }

  if (success) {
    return (
      <div className="max-w-2xl mx-auto py-16 text-center space-y-6">
        <Card className="border-green-100 bg-green-50/50">
          <CardContent className="p-12">
            <CheckCircle2 className="w-16 h-16 text-green-500 mx-auto mb-4" />
            <h2 className="text-2xl font-bold text-green-900 mb-2">Thank You!</h2>
            <p className="text-green-700 mb-8">
              Your feedback has been submitted successfully. This data is critical for our 
              Self-Learning Recommendation System and will help future students get better advice.
            </p>
            <Button onClick={() => navigate('/dashboard')}>Return to Dashboard</Button>
          </CardContent>
        </Card>
      </div>
    );
  }

  return (
    <div className="max-w-3xl mx-auto space-y-8 pb-12">
      <PageHeader 
        title="6-Month Review" 
        subtitle="Help us refine our recommendation engine by sharing what you actually pursued."
      />

      {error && <ErrorMessage message={error} />}

      {!error && (
        <Card>
          <CardHeader title="Student Feedback Form" />
          <CardContent>
            <form onSubmit={handleSubmit} className="space-y-6">
              
              <div className="bg-blue-50 p-4 rounded-xl border border-blue-100 mb-6 flex items-start space-x-3">
                <MessageSquare className="w-5 h-5 text-blue-600 shrink-0 mt-0.5" />
                <p className="text-sm text-blue-800 leading-relaxed">
                  Our system generated career recommendations for you on {new Date(session?.scoredAt || Date.now()).toLocaleDateString()}. 
                  Please let us know which path you chose and how helpful our guidance was.
                </p>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div className="space-y-2">
                  <label className="text-sm font-bold text-slate-700">What was your intended course/career?</label>
                  <Input 
                    name="chosenCourse"
                    value={formData.chosenCourse}
                    onChange={handleChange}
                    placeholder="e.g. B.Tech Computer Science"
                    required
                  />
                </div>
                <div className="space-y-2">
                  <label className="text-sm font-bold text-slate-700">What did you actually select?</label>
                  <Input 
                    name="actualSelectedCourse"
                    value={formData.actualSelectedCourse}
                    onChange={handleChange}
                    placeholder="e.g. B.Sc Data Science"
                    required
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-6 pt-4 border-t border-slate-100">
                <div className="space-y-2">
                  <label className="text-sm font-bold text-slate-700 flex items-center justify-between">
                    <span>Recommendation Helpfulness</span>
                    <span className="text-slate-500 font-normal">{formData.recommendationHelpfulness} / 5</span>
                  </label>
                  <input 
                    type="range" 
                    name="recommendationHelpfulness" 
                    min="1" max="5" 
                    value={formData.recommendationHelpfulness} 
                    onChange={handleChange}
                    className="w-full accent-blue-600"
                  />
                  <div className="flex justify-between text-xs text-slate-400">
                    <span>Not Helpful</span>
                    <span>Very Helpful</span>
                  </div>
                </div>

                <div className="space-y-2">
                  <label className="text-sm font-bold text-slate-700 flex items-center justify-between">
                    <span>Overall Satisfaction</span>
                    <span className="text-slate-500 font-normal">{formData.satisfactionRating} / 5</span>
                  </label>
                  <input 
                    type="range" 
                    name="satisfactionRating" 
                    min="1" max="5" 
                    value={formData.satisfactionRating} 
                    onChange={handleChange}
                    className="w-full accent-blue-600"
                  />
                  <div className="flex justify-between text-xs text-slate-400">
                    <span>Dissatisfied</span>
                    <span>Highly Satisfied</span>
                  </div>
                </div>
              </div>

              <div className="space-y-2 pt-4 border-t border-slate-100">
                <label className="text-sm font-bold text-slate-700">Additional Comments</label>
                <textarea 
                  name="feedbackText"
                  value={formData.feedbackText}
                  onChange={handleChange}
                  rows="4"
                  className="w-full px-4 py-2 bg-slate-50 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none transition-all resize-none text-slate-900"
                  placeholder="How did the system influence your decision? Any unexpected factors?"
                />
              </div>

              <div className="pt-4 flex justify-end">
                <Button type="submit" isLoading={submitting} className="w-full sm:w-auto text-lg px-8 py-3">
                  Submit Feedback
                </Button>
              </div>

            </form>
          </CardContent>
        </Card>
      )}
    </div>
  );
};
