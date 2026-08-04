import React, { useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { PageHeader } from '../components/PageHeader';
import { Card, CardHeader, CardContent } from '../components/Card';
import { Button } from '../components/Button';
import { Badge } from '../components/Badge';
import { RecommendationCard } from '../components/RecommendationCard';
import { Brain, Activity, LogOut, FileText, User, Play, Clock, CheckCircle2, MessageSquare, ShieldAlert } from 'lucide-react';
import { dashboardService } from '../services/dashboardService';
import { ErrorMessage } from '../components/ErrorMessage';
import { LoadingSpinner } from '../components/LoadingSpinner';

const getHollandTraitName = (code) => {
  const map = { R: 'Realistic', I: 'Investigative', A: 'Artistic', S: 'Social', E: 'Enterprising', C: 'Conventional' };
  return map[code] || 'Unknown';
};

export const Dashboard = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [dashData, setDashData] = useState(null);

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        setError(null);
        const data = await dashboardService.getDashboardData();
        setDashData(data);
      } catch (err) {
        if (err.response?.status === 401) {
          setError("Session expired. Please log out and log in again.");
        } else {
          setError("Failed to load dashboard data. Please try again later.");
        }
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, [location.key]);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[50vh]">
        <LoadingSpinner />
      </div>
    );
  }

  if (error) {
    return (
      <div className="max-w-2xl mx-auto py-12">
        <ErrorMessage message={error} />
      </div>
    );
  }

  const student = dashData?.student;
  const latestSession = dashData?.latestQuizSession;
  const activeSession = dashData?.activeQuizSession;
  const recommendations = dashData?.topRecommendations || [];
  
  const careerRecs = recommendations.filter(r => r.recommendationType === 'CAREER').slice(0, 3);
  const topCareer = careerRecs.length > 0 ? careerRecs[0] : null;

  const displaySession = activeSession || latestSession;
  const answeredCount = displaySession?.answeredCount || 0;
  const totalQuestions = 60; // Configurable
  const completionPercent = displaySession ? Math.round((answeredCount / totalQuestions) * 100) : 0;
  const sessionStatus = displaySession?.status || 'NOT_STARTED';
  
  const hasCompletedBefore = latestSession?.status === 'COMPLETED' || latestSession?.status === 'SCORED';
  const isCurrentlyCompleted = sessionStatus === 'COMPLETED' || sessionStatus === 'SCORED';

  // 6-month feedback check
  const scoredAtDate = latestSession?.scoredAt ? new Date(latestSession.scoredAt) : null;
  const isFeedbackEligible = hasCompletedBefore && scoredAtDate && (new Date() - scoredAtDate > 30 * 24 * 60 * 60 * 1000);

  return (
    <div className="space-y-8 pb-12">
      
      {/* 1. Welcome Section & Command Center Header */}
      <div className="bg-gradient-to-r from-slate-900 to-slate-800 rounded-2xl p-8 text-white shadow-lg flex flex-col md:flex-row justify-between items-start md:items-center">
        <div>
          <Badge variant="info" className="bg-blue-900/50 text-blue-200 ring-blue-500/30 mb-4 px-3 py-1 text-sm border border-blue-500/20">
            Student Command Center
          </Badge>
          <h1 className="text-3xl font-bold mb-2 text-white">Welcome, {student?.fullName || 'Student'}!</h1>
          <p className="text-slate-300 text-lg">
            {topCareer 
              ? sessionStatus === 'IN_PROGRESS' 
                  ? "You have an assessment in progress. Review past insights below or resume your assessment."
                  : "Your latest Student DNA Report is ready. Review your insights below." 
              : "Complete your assessment to unlock your personalized career roadmap."}
          </p>
        </div>
        {topCareer && (
          <div className="mt-6 md:mt-0 bg-white/5 rounded-xl p-5 border border-white/10 backdrop-blur-md">
             <div className="flex items-center space-x-3 mb-1">
               <Brain className="w-5 h-5 text-blue-400" />
               <span className="text-slate-300 font-medium">Primary Aptitude</span>
             </div>
             <p className="text-xl font-bold text-white">
               {latestSession?.primaryCode} - {getHollandTraitName(latestSession?.primaryCode)}
             </p>
          </div>
        )}
      </div>

      {/* 2. Quick Actions */}
      <div className="flex flex-wrap gap-4">
        {sessionStatus === 'IN_PROGRESS' ? (
          <Button onClick={() => navigate('/quiz')} className="bg-amber-600 hover:bg-amber-700">
            <Play className="w-4 h-4 mr-2" /> Resume Assessment
          </Button>
        ) : (
          <Button onClick={() => navigate('/quiz')} variant={hasCompletedBefore ? "secondary" : "primary"}>
            <Play className="w-4 h-4 mr-2" /> {hasCompletedBefore ? "Retake Assessment" : "Start Assessment"}
          </Button>
        )}
        
        <Button 
          onClick={() => navigate('/results')} 
          disabled={!hasCompletedBefore}
          variant={hasCompletedBefore ? "primary" : "secondary"}
        >
          <FileText className="w-4 h-4 mr-2" /> View Student DNA Report
        </Button>

        {isFeedbackEligible && (
          <Button onClick={() => navigate('/feedback')} className="bg-green-600 hover:bg-green-700 text-white">
            <MessageSquare className="w-4 h-4 mr-2" /> Submit 6-Month Feedback
          </Button>
        )}

        <Button onClick={handleLogout} variant="secondary" className="ml-auto">
          <LogOut className="w-4 h-4 mr-2" /> Logout
        </Button>
      </div>

      <div className="grid grid-cols-1 xl:grid-cols-3 gap-8">
        
        {/* Main Content Column */}
        <div className="xl:col-span-2 space-y-8">
          
          {/* Assessment Progress */}
          <Card>
            <CardContent className="p-8">
              <div className="flex items-center justify-between mb-6">
                <div className="flex items-center space-x-4">
                  <div className={`p-3 rounded-xl ${sessionStatus === 'IN_PROGRESS' ? 'bg-amber-100 text-amber-600' : 'bg-blue-100 text-blue-600'}`}>
                    <Activity className="w-6 h-6" />
                  </div>
                  <div>
                    <h3 className="text-lg font-bold text-slate-900">Assessment Progress</h3>
                    <p className="text-sm text-slate-500">Track your current evaluation</p>
                  </div>
                </div>
                <Badge variant={sessionStatus === 'IN_PROGRESS' ? 'warning' : isCurrentlyCompleted ? 'success' : 'neutral'}>
                  {sessionStatus.replace('_', ' ')}
                </Badge>
              </div>
              
              <div className="space-y-3">
                <div className="flex justify-between text-sm font-medium">
                  <span className="text-slate-700">{answeredCount} of {totalQuestions} Questions Completed</span>
                  <span className="text-blue-600">{completionPercent}%</span>
                </div>
                <div className="w-full bg-slate-100 rounded-full h-3">
                  <div 
                    className={`h-3 rounded-full transition-all duration-1000 ${sessionStatus === 'IN_PROGRESS' ? 'bg-amber-500' : isCurrentlyCompleted ? 'bg-green-500' : 'bg-blue-600'}`} 
                    style={{ width: `${completionPercent}%` }}
                  ></div>
                </div>
              </div>
            </CardContent>
          </Card>

          {/* Top Recommendation Highlights */}
          {topCareer && (
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <h3 className="text-xl font-bold text-slate-900">Your Top Recommended Career</h3>
                <Button variant="secondary" onClick={() => navigate('/results')} className="text-sm">
                  View All Recommendations
                </Button>
              </div>
              
              {/* Utilize the Reusable Recommendation Card from Phase 2 */}
              <RecommendationCard 
                recommendation={topCareer} 
                onViewRoadmap={() => navigate('/results')} 
              />
            </div>
          )}

          {!topCareer && (
            <Card>
              <CardContent className="p-12 text-center">
                <div className="w-16 h-16 bg-slate-100 text-slate-400 rounded-full flex items-center justify-center mx-auto mb-4">
                  <ShieldAlert className="w-8 h-8" />
                </div>
                <h3 className="text-lg font-bold text-slate-900 mb-2">Recommendations Locked</h3>
                <p className="text-slate-500">Complete your assessment to generate your Student DNA Report and unlock personalized career recommendations.</p>
              </CardContent>
            </Card>
          )}
        </div>

        {/* Sidebar Column */}
        <div className="space-y-8">
          
          {/* Profile Overview */}
          <Card>
            <CardHeader title="Student Profile" />
            <CardContent className="space-y-6">
              <div className="flex items-center gap-4">
                <div className="w-12 h-12 bg-slate-100 rounded-full flex items-center justify-center text-slate-500">
                  <User className="w-6 h-6" />
                </div>
                <div>
                  <p className="font-bold text-slate-900">{student?.fullName}</p>
                  <p className="text-sm text-slate-500">{student?.email}</p>
                </div>
              </div>
              
              <div className="pt-4 border-t border-slate-100 space-y-3">
                <div className="flex justify-between text-sm">
                  <span className="text-slate-500">Current Class</span>
                  <span className="font-medium text-slate-900">{student?.currentClass || 'Not Set'}</span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-slate-500">Board</span>
                  <span className="font-medium text-slate-900">{student?.board || 'Not Set'}</span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-slate-500">Joined</span>
                  <span className="font-medium text-slate-900">{new Date(student?.createdAt).toLocaleDateString()}</span>
                </div>
              </div>
              
              <Button variant="secondary" className="w-full text-sm" onClick={() => navigate('/profile')}>
                Update Profile
              </Button>
            </CardContent>
          </Card>

          {/* Feedback Status Loop */}
          <Card>
            <CardHeader title="Feedback Loop" />
            <CardContent>
              {isFeedbackEligible ? (
                <div className="bg-green-50 p-4 rounded-xl border border-green-100 text-center">
                  <MessageSquare className="w-8 h-8 text-green-500 mx-auto mb-3" />
                  <h4 className="font-bold text-green-800 text-sm mb-1">Feedback Requested</h4>
                  <p className="text-xs text-green-700 mb-3">It's been over 30 days since your assessment. Help us improve the system!</p>
                  <Button className="w-full bg-green-600 hover:bg-green-700 text-xs py-1.5" onClick={() => navigate('/feedback')}>
                    Provide Feedback
                  </Button>
                </div>
              ) : (
                <div className="text-center py-4">
                  <CheckCircle2 className="w-8 h-8 text-slate-300 mx-auto mb-3" />
                  <h4 className="font-bold text-slate-700 text-sm mb-1">Up to Date</h4>
                  <p className="text-xs text-slate-500">No pending feedback requests at this time. Keep exploring your roadmap!</p>
                </div>
              )}
            </CardContent>
          </Card>

        </div>
      </div>
    </div>
  );
};
