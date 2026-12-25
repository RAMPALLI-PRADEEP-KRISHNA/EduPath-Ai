import React, { useState, useEffect } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { PageHeader } from '../components/PageHeader';
import { V2RecommendationCard } from '../components/V2RecommendationCard';
import { recommendationService } from '../services/recommendationService';
import { dashboardService } from '../services/dashboardService';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { ErrorMessage } from '../components/ErrorMessage';
import { Button } from '../components/Button';
import { ArrowLeft } from 'lucide-react';

export const V2Results = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const stateSessionId = location.state?.sessionId;
  const focusedCourseId = location.state?.courseId;

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [v2Data, setV2Data] = useState(null);

  useEffect(() => {
    const fetchV2Results = async () => {
      try {
        setLoading(true);
        let currentSessionId = stateSessionId;

        // If no sessionId passed in state, try to fetch the latest from dashboard
        if (!currentSessionId) {
          const dashData = await dashboardService.getDashboardData();
          if (dashData && dashData.latestQuizSession) {
            currentSessionId = dashData.latestQuizSession.id;
          }
        }

        if (!currentSessionId) {
          setError('No quiz session found. Please complete the assessment first.');
          setLoading(false);
          return;
        }

        // Fetch V2 Recommendations using the new API client method
        const response = await recommendationService.getV2Recommendations(currentSessionId);
        setV2Data(response);
      } catch (err) {
        console.error('Failed to load V2 recommendations:', err);
        setError('Unable to load career recommendations at this time. Please try again later.');
      } finally {
        setLoading(false);
      }
    };

    fetchV2Results();
  }, [stateSessionId]);

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[50vh] space-y-4">
        <LoadingSpinner />
        <p className="text-slate-500">Analyzing your profile and calculating fit...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="max-w-4xl mx-auto py-16 space-y-6">
        <PageHeader 
          title="Career Recommendations (V2)" 
          description="Advanced structured analysis." 
        />
        <ErrorMessage message={error} />
        <div className="mt-6 text-center">
          <Button variant="secondary" onClick={() => navigate('/dashboard')}>
            Return to Dashboard
          </Button>
        </div>
      </div>
    );
  }

  const { assessmentVersion, scoringVersion, recommendations } = v2Data || {};

  return (
    <div className="max-w-4xl mx-auto space-y-6 pb-12">
      <PageHeader 
        title="Career Recommendations (V2)" 
        description="Your personalized course recommendations based on the V2 assessment engine."
        actions={
          <Button variant="secondary" onClick={() => navigate(-1)} className="flex items-center space-x-2">
            <ArrowLeft className="w-4 h-4" />
            <span>Go Back</span>
          </Button>
        }
      />
      
      {/* Technical Metadata */}
      {(assessmentVersion || scoringVersion) && (
        <div className="text-xs text-slate-500 sm:text-right -mt-2">
          Engine: {assessmentVersion} | Scoring: {scoringVersion}
        </div>
      )}

      {(!recommendations || recommendations.length === 0) ? (
        <div className="bg-slate-50 rounded-xl p-8 text-center border border-slate-200">
          <p className="text-slate-600">No recommendations are available yet.</p>
        </div>
      ) : (
        <div className="space-y-6">
          {recommendations.map((rec, index) => (
            <div
              key={rec.courseId || index}
              className={focusedCourseId && rec.courseId === focusedCourseId ? 'ring-2 ring-blue-500 rounded-xl' : ''}
            >
              <V2RecommendationCard
                recommendation={rec}
                rankOrder={index + 1}
              />
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
