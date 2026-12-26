import React, { useState, useEffect } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { Card, CardContent } from '../components/Card';
import { Button } from '../components/Button';
import { Badge } from '../components/Badge';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { ErrorMessage } from '../components/ErrorMessage';
import { DiagnosticAlert } from '../components/DiagnosticAlert';
import { RecommendationCard } from '../components/RecommendationCard';
import { dashboardService } from '../services/dashboardService';
import { quizService } from '../services/quizService';
import { recommendationService } from '../services/recommendationService';
import { Radar, RadarChart, PolarGrid, PolarAngleAxis, ResponsiveContainer, Tooltip as RechartsTooltip, BarChart, Bar, XAxis, YAxis, CartesianGrid, Cell } from 'recharts';
import { Download, Home, FileText, ArrowRight, Activity, Brain, Target, Compass } from 'lucide-react';

const getHollandTraitName = (code) => {
  const map = { R: 'Realistic', I: 'Investigative', A: 'Artistic', S: 'Social', E: 'Enterprising', C: 'Conventional' };
  return map[code] || 'Unknown';
};

const getHollandTraitDescription = (code) => {
  const map = {
    R: "You enjoy practical work, engineering, technology, machines, and solving real-world problems.",
    I: "You enjoy analytical thinking, research, learning, and understanding how systems work.",
    A: "You value creativity, self-expression, design, and environments that allow for artistic freedom.",
    S: "You are drawn to helping, teaching, and counseling others, thriving in collaborative settings.",
    E: "You have a talent for leadership, persuasion, business, and driving projects to success.",
    C: "You excel in organization, data management, structured environments, and attention to detail."
  };
  return map[code] || "No distinct interest profile available.";
};

export const Results = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const stateSessionId = location.state?.sessionId;

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [student, setStudent] = useState(null);
  const [session, setSession] = useState(null);
  const [recommendations, setRecommendations] = useState([]);

  useEffect(() => {
    const fetchResults = async () => {
      try {
        setLoading(true);
        setError(null);

        let currentStudent = null;
        let currentSession = null;
        let currentRecs = [];

        if (stateSessionId) {
          const dashData = await dashboardService.getDashboardData();
          currentStudent = dashData.student;
          currentSession = await quizService.getSession(stateSessionId);
          currentRecs = await recommendationService.getRecommendations(stateSessionId);
        } else {
          const dashData = await dashboardService.getDashboardData();
          currentStudent = dashData.student;
          currentSession = dashData.latestQuizSession;
          currentRecs = dashData.topRecommendations || [];
        }

        setStudent(currentStudent);
        setSession(currentSession);
        setRecommendations(currentRecs);

      } catch (err) {
        if (err.response?.status === 401) {
          setError("Your session has expired. Please log in again.");
        } else {
          setError("Failed to load your Student DNA Report. Please try again.");
        }
      } finally {
        setLoading(false);
      }
    };

    fetchResults();
  }, [stateSessionId]);

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] space-y-4">
        <LoadingSpinner />
        <p className="text-slate-500 font-medium animate-pulse">Compiling your Student DNA Report...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="max-w-2xl mx-auto py-16">
        <ErrorMessage message={error} />
        <div className="mt-6 text-center">
          <Button onClick={() => navigate('/dashboard')} variant="secondary">Return to Dashboard</Button>
        </div>
      </div>
    );
  }

  if (!session || (session.status !== 'COMPLETED' && session.status !== 'SCORED')) {
    return (
      <div className="max-w-2xl mx-auto py-16 text-center">
        <Card>
          <CardContent className="p-12">
            <FileText className="w-16 h-16 text-slate-300 mx-auto mb-4" />
            <h2 className="text-2xl font-bold text-slate-900 mb-2">No Report Available</h2>
            <p className="text-slate-500 mb-8">You must complete the RIASEC assessment to unlock your Student DNA Report.</p>
            <Button onClick={() => navigate('/quiz')}>Start Assessment Now</Button>
          </CardContent>
        </Card>
      </div>
    );
  }

  const primaryCode = session.primaryCode || 'N/A';
  
  // Chart Data
  const riasecData = [
    { subject: 'Realistic', code: 'R', score: session.scoreR || 0, fullMark: 40 },
    { subject: 'Investigative', code: 'I', score: session.scoreI || 0, fullMark: 40 },
    { subject: 'Artistic', code: 'A', score: session.scoreA || 0, fullMark: 40 },
    { subject: 'Social', code: 'S', score: session.scoreS || 0, fullMark: 40 },
    { subject: 'Enterprising', code: 'E', score: session.scoreE || 0, fullMark: 40 },
    { subject: 'Conventional', code: 'C', score: session.scoreC || 0, fullMark: 40 }
  ];

  const dimensionData = [
    { name: 'Interest', score: session.interestScore || 0 },
    { name: 'Aptitude', score: session.aptitudeScore || 0 },
    { name: 'Personality', score: session.personalityScore || 0 },
    { name: 'Academic', score: session.academicScore || 0 }
  ];

  const careerRecs = recommendations.filter(r => r.recommendationType === 'CAREER');
  const streamRecs = recommendations.filter(r => r.recommendationType === 'STREAM');

  return (
    <div className="max-w-6xl mx-auto space-y-10 pb-16">
      
      {/* HEADER SECTION */}
      <div className="flex flex-col md:flex-row justify-between items-start md:items-end gap-4 border-b border-slate-200 pb-6">
        <div>
          <Badge variant="info" className="mb-3 px-3 py-1">Official Student DNA Report</Badge>
          <h1 className="text-4xl font-black text-slate-900 tracking-tight">DNA Profile: {student?.fullName}</h1>
          <p className="text-slate-500 mt-2 text-lg">Comprehensive career analysis generated on {new Date(session.scoredAt || session.submittedAt).toLocaleDateString()}</p>
        </div>
        <div className="flex gap-3 w-full md:w-auto">
          <Button variant="secondary" className="flex-1 md:flex-none" onClick={() => navigate('/v2-results', { state: { sessionId: stateSessionId } })}>
            Try V2 Engine (Beta)
          </Button>
          <Button variant="secondary" className="flex-1 md:flex-none" onClick={() => window.print()}>
            <Download className="w-4 h-4 mr-2" /> Download PDF
          </Button>
          <Button onClick={() => navigate('/dashboard')} className="flex-1 md:flex-none bg-slate-900 text-white hover:bg-slate-800">
            <Home className="w-4 h-4 mr-2" /> Dashboard
          </Button>
        </div>
      </div>

      {/* DIAGNOSTIC ALERTS */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {session.parentPressureClassification && session.parentPressureClassification !== 'NONE' && (
          <DiagnosticAlert 
            type="warning"
            title="External Pressure Detected" 
            message="Our analysis indicates your responses may be influenced by external expectations rather than genuine interest. We have dynamically adjusted our recommendations to prioritize your true aptitudes."
          />
        )}
        {session.roteLearningFlag && (
          <DiagnosticAlert 
            type="info"
            title="Learning Style Insight" 
            message="Your answers suggest a reliance on theoretical memorization over practical application. Exploring hands-on, applied learning environments is strongly recommended."
          />
        )}
      </div>

      {/* CORE PROFILE HIGHLIGHTS */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <Card className="md:col-span-2 bg-gradient-to-br from-blue-900 to-indigo-900 text-white border-0 shadow-xl">
          <CardContent className="p-8 h-full flex flex-col justify-center">
            <div className="flex items-center space-x-2 text-blue-200 mb-4">
              <Compass className="w-5 h-5" />
              <span className="font-semibold uppercase tracking-wider text-sm">Primary Holland Type</span>
            </div>
            <h2 className="text-4xl font-black mb-3">{getHollandTraitName(primaryCode)} ({primaryCode})</h2>
            <p className="text-blue-100 text-lg leading-relaxed max-w-2xl">
              {getHollandTraitDescription(primaryCode)}
            </p>
          </CardContent>
        </Card>

        <Card className="bg-white border-slate-200">
          <CardContent className="p-8 flex flex-col items-center justify-center text-center h-full">
            <div className="w-16 h-16 bg-blue-50 text-blue-600 rounded-full flex items-center justify-center mb-4">
              <Activity className="w-8 h-8" />
            </div>
            <p className="text-sm font-bold text-slate-400 uppercase tracking-wider">Career Clarity Score</p>
            <p className="text-5xl font-black text-slate-900 mt-2">
              {session.careerClarityScore ?? (session.careerClarity === 'HIGH' ? 85 : session.careerClarity === 'MEDIUM' ? 60 : session.careerClarity === 'LOW' ? 35 : 0)}
            </p>
            <p className="text-sm text-slate-500 mt-2">Out of 100</p>
            <p className="text-xs text-slate-400 mt-2 max-w-[220px]" title="Derived deterministically from Mental Readiness signals and RIASEC/Interest profile differentiation.">
              Based on readiness &amp; profile differentiation
            </p>
          </CardContent>
        </Card>
      </div>

      {/* VISUALIZATIONS ROW */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        
        {/* RIASEC Radar */}
        <Card className="flex flex-col h-full">
          <CardContent className="p-8 flex-1 flex flex-col">
            <div className="flex items-center space-x-2 mb-6">
              <Target className="w-5 h-5 text-indigo-500" />
              <h3 className="text-xl font-bold text-slate-900">RIASEC Distribution</h3>
            </div>
            <div className="w-full aspect-square md:aspect-video lg:aspect-square flex-1 min-h-[300px]">
              <ResponsiveContainer width="100%" height="100%">
                <RadarChart cx="50%" cy="50%" outerRadius="70%" data={riasecData}>
                  <PolarGrid stroke="#e2e8f0" />
                  <PolarAngleAxis dataKey="subject" tick={{ fill: '#64748b', fontSize: 13, fontWeight: 500 }} />
                  <Radar name="Score" dataKey="score" stroke="#4f46e5" strokeWidth={2} fill="#4f46e5" fillOpacity={0.2} />
                  <RechartsTooltip contentStyle={{ borderRadius: '8px', border: 'none', boxShadow: '0 10px 15px -3px rgb(0 0 0 / 0.1)' }} />
                </RadarChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>

        {/* 4D Assessment Bar Chart */}
        <Card className="flex flex-col h-full">
          <CardContent className="p-8 flex-1 flex flex-col">
            <div className="flex items-center space-x-2 mb-6">
              <Brain className="w-5 h-5 text-blue-500" />
              <h3 className="text-xl font-bold text-slate-900">4D Assessment Metrics</h3>
            </div>
            <div className="w-full aspect-square md:aspect-video lg:aspect-square flex-1 min-h-[300px]">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={dimensionData} margin={{ top: 20, right: 30, left: -20, bottom: 5 }}>
                  <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                  <XAxis dataKey="name" tick={{ fill: '#64748b', fontSize: 13, fontWeight: 500 }} axisLine={false} tickLine={false} />
                  <YAxis domain={[0, 100]} tick={{ fill: '#64748b', fontSize: 12 }} axisLine={false} tickLine={false} />
                  <RechartsTooltip cursor={{ fill: '#f8fafc' }} contentStyle={{ borderRadius: '8px', border: 'none', boxShadow: '0 4px 6px -1px rgb(0 0 0 / 0.1)' }} />
                  <Bar dataKey="score" radius={[4, 4, 0, 0]} maxBarSize={60}>
                    {dimensionData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={['#3b82f6', '#8b5cf6', '#ec4899', '#10b981'][index % 4]} />
                    ))}
                  </Bar>
                </BarChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* TOP CAREER RECOMMENDATIONS */}
      <div>
        <div className="mb-8 border-b border-slate-200 pb-4 flex flex-col md:flex-row md:items-end justify-between gap-4">
          <div>
            <Badge variant="warning" className="mb-2">Legacy RIASEC-Only Preview</Badge>
            <h2 className="text-3xl font-bold text-slate-900">Your Recommended Career Paths</h2>
            <p className="text-slate-500 mt-2 text-lg">Generated from your primary &amp; secondary RIASEC codes only. For full 5-dimension CourseFit rankings, view the V2 Engine report.</p>
          </div>
          <Button
            className="shrink-0 bg-blue-600 hover:bg-blue-700 text-white"
            onClick={() => navigate('/v2-results', { state: { sessionId: stateSessionId || session.id } })}
          >
            View Full 5-Dimension V2 Recommendations <ArrowRight className="w-4 h-4 ml-2" />
          </Button>
        </div>
        
        {careerRecs.length === 0 ? (
          <div className="bg-slate-50 border border-slate-200 rounded-xl p-12 text-center">
            <p className="text-slate-600 font-medium text-lg">No Career Recommendations Available</p>
          </div>
        ) : (
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            {careerRecs.map((rec, index) => (
              <RecommendationCard 
                key={rec.id || index}
                recommendation={rec}
                onViewRoadmap={() => { alert('Detailed Career Roadmap feature coming soon!'); }}
              />
            ))}
          </div>
        )}
      </div>

      {/* ACADEMIC STREAM RECOMMENDATIONS */}
      <div>
        <h3 className="text-xl font-bold text-slate-900 mb-4">Suggested Academic Streams</h3>
        {streamRecs.length === 0 ? (
          <p className="text-slate-500 italic">No stream recommendations generated.</p>
        ) : (
          <div className="flex flex-wrap gap-4">
            {streamRecs.map((rec, index) => (
              <div key={rec.id || index} className="px-5 py-3 bg-white border border-slate-200 shadow-sm rounded-xl font-medium flex items-center space-x-3 hover:border-blue-300 transition-colors">
                 <span className="text-slate-800">{rec.title}</span>
                 {rec.matchScore && <Badge variant="success">{rec.matchScore}% Match</Badge>}
              </div>
            ))}
          </div>
        )}
      </div>

      {/* FEEDBACK CTA */}
      <Card className="bg-blue-50 border-blue-100 mt-12">
        <CardContent className="p-8 flex flex-col md:flex-row items-center justify-between gap-6">
          <div>
            <h3 className="text-xl font-bold text-blue-900 mb-2">Help Us Learn</h3>
            <p className="text-blue-800 max-w-2xl">This system is feedback-driven. By letting us know which career you actually pursue, you help refine the recommendation rules for future students.</p>
          </div>
          <Button className="shrink-0 bg-blue-600 hover:bg-blue-700 shadow-md" onClick={() => navigate('/feedback')}>
            Provide Feedback <ArrowRight className="w-4 h-4 ml-2" />
          </Button>
        </CardContent>
      </Card>

    </div>
  );
};


