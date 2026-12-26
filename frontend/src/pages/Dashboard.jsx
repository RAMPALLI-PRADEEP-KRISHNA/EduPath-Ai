import React, { useState, useEffect, useCallback } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { Card, CardHeader, CardContent } from '../components/Card';
import { Button } from '../components/Button';
import { Badge } from '../components/Badge';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
} from 'recharts';
import {
  Brain,
  Activity,
  LogOut,
  FileText,
  User,
  Play,
  CheckCircle2,
  MessageSquare,
  ShieldAlert,
  RefreshCw,
  ArrowRight,
  AlertTriangle,
  Map,
  History,
  Sparkles,
} from 'lucide-react';
import { dashboardService } from '../services/dashboardService';
import { recommendationService } from '../services/recommendationService';
import { quizService } from '../services/quizService';
import { ErrorMessage } from '../components/ErrorMessage';
import { LoadingSpinner } from '../components/LoadingSpinner';

const getHollandTraitName = (code) => {
  const map = { R: 'Realistic', I: 'Investigative', A: 'Artistic', S: 'Social', E: 'Enterprising', C: 'Conventional' };
  return map[code] || 'Not Assigned';
};

export const Dashboard = () => {
  const { logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [dashData, setDashData] = useState(null);
  const [v2Data, setV2Data] = useState(null);
  const [sessionHistory, setSessionHistory] = useState([]);
  const [selectedCourseIndex, setSelectedCourseIndex] = useState(0);

  const fetchData = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);

      const [data, history] = await Promise.all([
        dashboardService.getDashboardData(),
        quizService.getHistory().catch(() => []),
      ]);

      setDashData(data);
      setSessionHistory(Array.isArray(history) ? history : []);

      const latest = data?.latestQuizSession;
      if (latest && (latest.status === 'COMPLETED' || latest.status === 'SCORED')) {
        try {
          const v2 = await recommendationService.getV2Recommendations(latest.id);
          setV2Data(v2);
          setSelectedCourseIndex(0);
        } catch {
          setV2Data({ recommendations: [] });
        }
      } else {
        setV2Data(null);
      }
    } catch (err) {
      if (err.response?.status === 401) {
        setError('Session expired. Please log out and log in again.');
      } else if (err.response?.status === 403 || err.accessDenied) {
        setError(err.userMessage || 'Access denied.');
      } else {
        setError('Failed to load dashboard data. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchData();
  }, [fetchData, location.key]);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[50vh] space-y-3">
        <LoadingSpinner />
        <p className="text-sm text-slate-500">Loading your assessment & recommendation dashboard...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="max-w-2xl mx-auto py-12 space-y-4">
        <ErrorMessage message={error} />
        <div className="flex justify-center">
          <Button onClick={fetchData} variant="secondary">
            <RefreshCw className="w-4 h-4 mr-2" /> Retry
          </Button>
        </div>
      </div>
    );
  }

  const student = dashData?.student;
  const latestSession = dashData?.latestQuizSession;
  const activeSession = dashData?.activeQuizSession;
  const displaySession = activeSession || latestSession;

  const answeredCount = displaySession?.answeredCount || 0;
  const totalQuestions = 63;
  const completionPercent = displaySession ? Math.min(100, Math.round((answeredCount / totalQuestions) * 100)) : 0;
  const sessionStatus = displaySession?.status || 'NOT_STARTED';

  const hasCompletedBefore = latestSession?.status === 'COMPLETED' || latestSession?.status === 'SCORED';
  const isCurrentlyCompleted = sessionStatus === 'COMPLETED' || sessionStatus === 'SCORED';

  const top5V2 = (v2Data?.recommendations || []).slice(0, 5);
  const activeV2Course = top5V2[selectedCourseIndex] || top5V2[0] || null;

  const chartData = activeV2Course
    ? [
        { name: 'Interest', score: Number(activeV2Course.interestCompatibility || 0) },
        { name: 'Aptitude', score: Number(activeV2Course.aptitudeCompatibility || 0) },
        { name: 'RIASEC', score: Number(activeV2Course.riasecCompatibility || 0) },
        { name: 'Study', score: Number(activeV2Course.studyCompatibility || 0) },
        { name: 'Situational', score: Number(activeV2Course.situationalCompatibility || 0) },
      ]
    : [];

  const completedHistory = sessionHistory.filter(
    (s) => s.status === 'COMPLETED' || s.status === 'SCORED'
  );

  const scoredAtDate = latestSession?.scoredAt ? new Date(latestSession.scoredAt) : null;
  const isFeedbackEligible =
    hasCompletedBefore && scoredAtDate && new Date() - scoredAtDate > 30 * 24 * 60 * 60 * 1000;

  return (
    <div className="space-y-8 pb-12">
      {/* 1. Welcome & Recommendation Summary Header */}
      <div className="bg-gradient-to-r from-slate-900 to-slate-800 rounded-2xl p-5 sm:p-8 text-white shadow-lg flex flex-col md:flex-row justify-between items-start md:items-center gap-6">
        <div>
          <Badge
            variant="info"
            className="bg-blue-900/50 text-blue-200 ring-blue-500/30 mb-4 px-3 py-1 text-sm border border-blue-500/20"
          >
            Student Command Center
          </Badge>
          <h1 className="text-2xl sm:text-3xl font-bold mb-2 text-white">Welcome, {student?.fullName || 'Student'}!</h1>
          <p className="text-slate-300 text-sm sm:text-base max-w-2xl">
            {hasCompletedBefore
              ? top5V2.length > 0
                ? `Your latest assessment (${v2Data?.assessmentVersion || 'V2'}) ranked ${top5V2.length} top course fit matches.`
                : 'Your assessment is complete. No active CourseFit profiles are currently published to generate course rankings.'
              : sessionStatus === 'IN_PROGRESS'
              ? 'You have an assessment in progress. Resume below to unlock your personalized course recommendations.'
              : 'Complete your 63-question assessment to generate your personalized CourseFit recommendations.'}
          </p>
        </div>

        {latestSession?.primaryCode && (
          <div className="bg-white/5 rounded-xl p-4 sm:p-5 border border-white/10 backdrop-blur-md w-full md:w-auto md:min-w-[220px]">
            <div className="flex items-center space-x-2 mb-1">
              <Brain className="w-5 h-5 text-blue-400" />
              <span className="text-slate-300 text-sm font-medium">Primary RIASEC</span>
            </div>
            <p className="text-xl font-bold text-white">
              {latestSession.primaryCode} — {getHollandTraitName(latestSession.primaryCode)}
            </p>
            {latestSession.secondaryCode && (
              <p className="text-xs text-slate-300 mt-1">
                Secondary: {latestSession.secondaryCode} ({getHollandTraitName(latestSession.secondaryCode)})
              </p>
            )}
          </div>
        )}
      </div>

      {/* 2. Assessment Completion & Action Bar */}
      <div className="flex flex-wrap gap-3">
        {sessionStatus === 'IN_PROGRESS' ? (
          <Button onClick={() => navigate('/quiz')} className="bg-amber-600 hover:bg-amber-700">
            <Play className="w-4 h-4 mr-2" /> Resume Assessment
          </Button>
        ) : (
          <Button onClick={() => navigate('/quiz')} variant={hasCompletedBefore ? 'secondary' : 'primary'}>
            <Play className="w-4 h-4 mr-2" /> {hasCompletedBefore ? 'Retake Assessment' : 'Start Assessment'}
          </Button>
        )}

        <Button
          onClick={() => navigate('/v2-results', { state: { sessionId: latestSession?.id } })}
          disabled={!hasCompletedBefore}
          variant={hasCompletedBefore ? 'primary' : 'secondary'}
        >
          <Sparkles className="w-4 h-4 mr-2" /> Detailed V2 Explanations
        </Button>

        <Button
          onClick={() => navigate('/results')}
          disabled={!hasCompletedBefore}
          variant="secondary"
        >
          <FileText className="w-4 h-4 mr-2" /> Student DNA Report
        </Button>

        {isFeedbackEligible && (
          <Button onClick={() => navigate('/feedback')} className="bg-green-600 hover:bg-green-700 text-white">
            <MessageSquare className="w-4 h-4 mr-2" /> Submit Feedback
          </Button>
        )}

        <Button onClick={handleLogout} variant="secondary" className="sm:ml-auto">
          <LogOut className="w-4 h-4 mr-2" /> Logout
        </Button>
      </div>

      <div className="grid grid-cols-1 xl:grid-cols-3 gap-8">
        {/* Main Column */}
        <div className="xl:col-span-2 space-y-8">
          {/* 3. Assessment Status & Progress */}
          <Card>
            <CardContent className="p-6">
              <div className="flex items-center justify-between mb-4">
                <div className="flex items-center space-x-3">
                  <div
                    className={`p-2.5 rounded-xl ${
                      sessionStatus === 'IN_PROGRESS'
                        ? 'bg-amber-100 text-amber-600'
                        : isCurrentlyCompleted
                        ? 'bg-emerald-100 text-emerald-600'
                        : 'bg-blue-100 text-blue-600'
                    }`}
                  >
                    <Activity className="w-5 h-5" />
                  </div>
                  <div>
                    <h3 className="text-base font-bold text-slate-900">Assessment Status</h3>
                    <p className="text-xs text-slate-500">University V2 Career Assessment</p>
                  </div>
                </div>
                <Badge
                  variant={
                    sessionStatus === 'IN_PROGRESS' ? 'warning' : isCurrentlyCompleted ? 'success' : 'neutral'
                  }
                >
                  {sessionStatus.replace('_', ' ')}
                </Badge>
              </div>

              <div className="space-y-2">
                <div className="flex justify-between text-xs font-medium">
                  <span className="text-slate-700">
                    {answeredCount} of {totalQuestions} Questions Answered
                  </span>
                  <span className="text-blue-600">{completionPercent}%</span>
                </div>
                <div className="w-full bg-slate-100 rounded-full h-2.5">
                  <div
                    className={`h-2.5 rounded-full transition-all duration-700 ${
                      sessionStatus === 'IN_PROGRESS'
                        ? 'bg-amber-500'
                        : isCurrentlyCompleted
                        ? 'bg-emerald-500'
                        : 'bg-blue-600'
                    }`}
                    style={{ width: `${completionPercent}%` }}
                  />
                </div>
              </div>
            </CardContent>
          </Card>

          {/* 4. Top 5 Recommended Courses & Recharts Compatibility Breakdown */}
          {top5V2.length > 0 ? (
            <div className="space-y-6">
              <div className="flex items-center justify-between">
                <div>
                  <h2 className="text-xl font-bold text-slate-900">Top {top5V2.length} Recommended Courses</h2>
                  <p className="text-xs text-slate-500">
                    Engine: {v2Data?.assessmentVersion || 'UNIVERSITY_V2'} · Scoring: {v2Data?.scoringVersion || '2.0'}
                  </p>
                </div>
                <Button
                  variant="secondary"
                  onClick={() => navigate('/v2-results', { state: { sessionId: latestSession?.id } })}
                  className="text-xs"
                >
                  Full V2 Report <ArrowRight className="w-3.5 h-3.5 ml-1" />
                </Button>
              </div>

              {/* Recharts Compatibility Chart for Selected Course */}
              {activeV2Course && (
                <Card>
                  <CardHeader
                    title={`Compatibility Breakdown — ${activeV2Course.courseName}`}
                    subtitle={`Overall CourseFit: ${Number(activeV2Course.courseFit).toFixed(1)}%`}
                  />
                  <CardContent className="p-5">
                    <div className="h-56 w-full">
                      <ResponsiveContainer width="100%" height="100%">
                        <BarChart data={chartData} margin={{ top: 10, right: 16, left: -12, bottom: 0 }}>
                          <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                          <XAxis dataKey="name" tick={{ fontSize: 12, fill: '#475569' }} />
                          <YAxis domain={[0, 100]} tick={{ fontSize: 12, fill: '#475569' }} />
                          <Tooltip formatter={(val) => [`${Number(val).toFixed(1)}%`, 'Compatibility']} />
                          <Bar dataKey="score" fill="#2563eb" radius={[6, 6, 0, 0]} />
                        </BarChart>
                      </ResponsiveContainer>
                    </div>
                  </CardContent>
                </Card>
              )}

              {/* Top 5 Course Cards */}
              <div className="space-y-4">
                {top5V2.map((rec, idx) => {
                  const shortExplanation =
                    rec.strengths?.[0]?.explanation ||
                    rec.context?.[0] ||
                    `Balanced compatibility across core assessment dimensions (${Number(rec.courseFit).toFixed(1)}% overall fit).`;

                  return (
                    <Card
                      key={rec.courseId || idx}
                      className={`transition-all border ${
                        selectedCourseIndex === idx ? 'border-blue-400 ring-1 ring-blue-100' : 'border-slate-200'
                      }`}
                    >
                      <CardContent className="p-5 space-y-4">
                        <div className="flex flex-wrap justify-between items-start gap-3">
                          <div className="flex items-center gap-3">
                            <span className="flex items-center justify-center w-8 h-8 rounded-full bg-blue-100 text-blue-700 font-bold text-sm">
                              #{idx + 1}
                            </span>
                            <div>
                              <h3 className="text-lg font-bold text-slate-900">{rec.courseName}</h3>
                              <span className="text-xs text-slate-500">
                                {rec.courseCategory || `Course ID #${rec.courseId}`}
                              </span>
                            </div>
                          </div>
                          <Badge variant="success" className="text-sm px-3 py-1 bg-indigo-100 text-indigo-800 border border-indigo-200">
                            {Number(rec.courseFit).toFixed(1)}% CourseFit
                          </Badge>
                        </div>

                        <p className="text-sm text-slate-600">{shortExplanation}</p>

                        {/* 5 Compatibility Dimensions */}
                        <div className="grid grid-cols-2 sm:grid-cols-5 gap-2">
                          {[
                            { label: 'Interest', val: rec.interestCompatibility },
                            { label: 'Aptitude', val: rec.aptitudeCompatibility },
                            { label: 'RIASEC', val: rec.riasecCompatibility },
                            { label: 'Study', val: rec.studyCompatibility },
                            { label: 'Situational', val: rec.situationalCompatibility },
                          ].map((m) => (
                            <div key={m.label} className="bg-slate-50 rounded p-2 text-center border border-slate-100">
                              <div className="text-[11px] text-slate-500">{m.label}</div>
                              <div className="text-sm font-bold text-slate-800">{Number(m.val).toFixed(1)}%</div>
                            </div>
                          ))}
                        </div>

                        {/* Strengths & Gaps */}
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-3 text-xs">
                          <div className="bg-emerald-50/60 border border-emerald-100 rounded-lg p-3">
                            <div className="font-semibold text-emerald-700 flex items-center gap-1 mb-1">
                              <CheckCircle2 className="w-3.5 h-3.5" /> Strengths
                            </div>
                            {rec.strengths && rec.strengths.length > 0 ? (
                              <ul className="space-y-1 text-slate-700">
                                {rec.strengths.map((s, i) => (
                                  <li key={i}>
                                    <span className="font-medium">{s.dimension}:</span> {s.explanation}
                                  </li>
                                ))}
                              </ul>
                            ) : (
                              <p className="text-slate-500">No standout strengths flagged.</p>
                            )}
                          </div>

                          <div className="bg-amber-50/60 border border-amber-100 rounded-lg p-3">
                            <div className="font-semibold text-amber-700 flex items-center gap-1 mb-1">
                              <AlertTriangle className="w-3.5 h-3.5" /> Gaps / Areas to Explore
                            </div>
                            {rec.areasToExplore && rec.areasToExplore.length > 0 ? (
                              <ul className="space-y-1 text-slate-700">
                                {rec.areasToExplore.map((g, i) => (
                                  <li key={i}>
                                    <span className="font-medium">{g.dimension}:</span> {g.explanation}
                                  </li>
                                ))}
                              </ul>
                            ) : (
                              <p className="text-slate-500">No significant compatibility gaps identified.</p>
                            )}
                          </div>
                        </div>

                        {/* Career Pathways & Actions */}
                        <div className="flex flex-wrap items-center justify-between gap-3 pt-2 border-t border-slate-100">
                          <div className="flex flex-wrap items-center gap-1.5">
                            <Map className="w-3.5 h-3.5 text-purple-600 mr-1" />
                            {rec.careerPathways && rec.careerPathways.length > 0 ? (
                              rec.careerPathways.map((p, i) => (
                                <span
                                  key={i}
                                  className="text-xs bg-purple-50 text-purple-700 px-2 py-0.5 rounded-full border border-purple-200"
                                >
                                  {p}
                                </span>
                              ))
                            ) : (
                              <span className="text-xs text-slate-400">No pathways listed</span>
                            )}
                          </div>

                          <div className="flex gap-2">
                            <Button
                              variant="secondary"
                              className="text-xs py-1.5 px-3"
                              onClick={() => setSelectedCourseIndex(idx)}
                            >
                              Inspect Chart
                            </Button>
                            <Button
                              className="text-xs py-1.5 px-3"
                              onClick={() =>
                                navigate('/v2-results', {
                                  state: { sessionId: latestSession?.id, courseId: rec.courseId },
                                })
                              }
                            >
                              Detailed Explanation <ArrowRight className="w-3.5 h-3.5 ml-1" />
                            </Button>
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  );
                })}
              </div>
            </div>
          ) : (
            <Card>
              <CardContent className="p-10 text-center space-y-3">
                <div className="w-14 h-14 bg-slate-100 text-slate-400 rounded-full flex items-center justify-center mx-auto">
                  <ShieldAlert className="w-7 h-7" />
                </div>
                <h3 className="text-lg font-bold text-slate-900">
                  {hasCompletedBefore ? 'No CourseFit Recommendations Available Yet' : 'Recommendations Locked'}
                </h3>
                <p className="text-sm text-slate-500 max-w-md mx-auto">
                  {hasCompletedBefore
                    ? 'Your assessment is scored, and no active CourseProfiles are currently published to rank courses.'
                    : 'Complete your assessment to generate your Student DNA Report and unlock personalized CourseFit recommendations.'}
                </p>
                {!hasCompletedBefore && (
                  <Button onClick={() => navigate('/quiz')} className="mt-2">
                    <Play className="w-4 h-4 mr-2" /> {sessionStatus === 'IN_PROGRESS' ? 'Resume Assessment' : 'Start Assessment'}
                  </Button>
                )}
              </CardContent>
            </Card>
          )}
        </div>

        {/* Sidebar Column */}
        <div className="space-y-8">
          {/* Student Profile Summary */}
          <Card>
            <CardHeader title="Student Profile" />
            <CardContent className="space-y-5">
              <div className="flex items-center gap-4">
                <div className="w-12 h-12 shrink-0 bg-slate-100 rounded-full flex items-center justify-center text-slate-500">
                  <User className="w-6 h-6" />
                </div>
                <div className="min-w-0 flex-1">
                  <p className="font-bold text-slate-900 break-words">{student?.fullName}</p>
                  <p className="text-sm text-slate-500 break-all">{student?.email}</p>
                </div>
              </div>

              <div className="pt-4 border-t border-slate-100 space-y-2.5 text-sm">
                <div className="flex justify-between">
                  <span className="text-slate-500">Current Class</span>
                  <span className="font-medium text-slate-900">{student?.currentClass || 'Not Set'}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-500">Board</span>
                  <span className="font-medium text-slate-900">{student?.board || 'Not Set'}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-500">State</span>
                  <span className="font-medium text-slate-900">{student?.state || 'Not Set'}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-500">Joined</span>
                  <span className="font-medium text-slate-900">
                    {student?.createdAt ? new Date(student.createdAt).toLocaleDateString() : '—'}
                  </span>
                </div>
              </div>

              <Button variant="secondary" className="w-full text-sm" onClick={() => navigate('/profile')}>
                Update Profile
              </Button>
            </CardContent>
          </Card>

          {/* Recommendation History */}
          <Card>
            <CardHeader title="Recommendation History" />
            <CardContent>
              {completedHistory.length === 0 ? (
                <p className="text-xs text-slate-500 py-4 text-center">
                  No completed assessment sessions yet.
                </p>
              ) : (
                <div className="space-y-2.5">
                  {completedHistory.map((s) => (
                    <div
                      key={s.id}
                      className="p-3 rounded-lg border border-slate-200 bg-slate-50/60 flex items-center justify-between gap-2"
                    >
                      <div>
                        <div className="text-xs font-semibold text-slate-800">
                          Session #{s.id} · {s.primaryCode ? `RIASEC ${s.primaryCode}` : s.status}
                        </div>
                        <div className="text-[11px] text-slate-500">
                          {s.scoredAt ? new Date(s.scoredAt).toLocaleString() : s.submittedAt ? new Date(s.submittedAt).toLocaleString() : 'Completed'}
                        </div>
                      </div>
                      <Button
                        variant="secondary"
                        className="text-xs py-1 px-2.5"
                        onClick={() => navigate('/v2-results', { state: { sessionId: s.id } })}
                      >
                        <History className="w-3.5 h-3.5 mr-1" /> View
                      </Button>
                    </div>
                  ))}
                </div>
              )}
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
};
