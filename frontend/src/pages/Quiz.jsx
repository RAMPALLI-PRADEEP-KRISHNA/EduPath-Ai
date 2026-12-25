import React, { useState, useEffect, useCallback, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { PageHeader } from '../components/PageHeader';
import { Card, CardContent } from '../components/Card';
import { Button } from '../components/Button';
import { Badge } from '../components/Badge';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { ErrorMessage } from '../components/ErrorMessage';
import { quizService } from '../services/quizService';
import {
  CheckCircle,
  AlertTriangle,
  ArrowLeft,
  ArrowRight,
  Clock,
  Grid,
  Send,
  RotateCcw,
  Sparkles,
  LayoutDashboard,
} from 'lucide-react';

const CATEGORY_LABELS = {
  APTITUDE: 'Aptitude & Reasoning',
  INTEREST: 'Career Interests',
  PERSONALITY_RIASEC: 'Personality (RIASEC)',
  STUDY_PERFORMANCE: 'Study Preferences',
  SITUATIONAL: 'Situational Judgment',
  MENTAL_READINESS: 'Mental Readiness',
  EXTERNAL_INFLUENCE: 'External Influence',
};

export const Quiz = () => {
  const navigate = useNavigate();

  const [questions, setQuestions] = useState([]);
  const [sessionId, setSessionId] = useState(null);
  const [sessionStatus, setSessionStatus] = useState(null);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [answersMap, setAnswersMap] = useState({}); // { [questionId]: selectedOptionIndex }
  const [resumableSession, setResumableSession] = useState(null);

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [showNavGrid, setShowNavGrid] = useState(false);
  const [showConfirmModal, setShowConfirmModal] = useState(false);
  const [quizCompleted, setQuizCompleted] = useState(false);
  const [error, setError] = useState(null);
  const [saveStatusText, setSaveStatusText] = useState('');

  const questionStartRef = useRef(performance.now());

  const initAssessment = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      const [allQuestions, history] = await Promise.all([
        quizService.getActiveQuestions(),
        quizService.getHistory().catch(() => []),
      ]);
      const sorted = [...(allQuestions || [])].sort(
        (a, b) => (a.questionOrder ?? a.id) - (b.questionOrder ?? b.id)
      );
      setQuestions(sorted);

      const inProgress = (history || []).find((s) => s.status === 'IN_PROGRESS');
      if (inProgress) {
        setResumableSession(inProgress);
      }
    } catch {
      setError('Failed to load assessment questions. Please check your connection and retry.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    initAssessment();
  }, [initAssessment]);

  useEffect(() => {
    questionStartRef.current = performance.now();
  }, [currentIndex, sessionId]);

  // Browser Refresh Protection
  useEffect(() => {
    const handleBeforeUnload = (e) => {
      if (sessionId && !quizCompleted && sessionStatus === 'IN_PROGRESS') {
        e.preventDefault();
        e.returnValue = 'Assessment in progress. Your saved answers will be preserved.';
      }
    };
    window.addEventListener('beforeunload', handleBeforeUnload);
    return () => window.removeEventListener('beforeunload', handleBeforeUnload);
  }, [sessionId, quizCompleted, sessionStatus]);

  const persistLocalAnswers = (sId, map) => {
    try {
      localStorage.setItem(`quiz_answers_${sId}`, JSON.stringify(map));
    } catch {
      // ignore storage quota errors
    }
  };

  const startAssessment = async () => {
    try {
      setLoading(true);
      setError(null);
      const session = await quizService.startSession();
      setSessionId(session.id);
      setSessionStatus(session.status || 'IN_PROGRESS');
      setAnswersMap({});
      setCurrentIndex(0);
      persistLocalAnswers(session.id, {});
    } catch {
      setError('Failed to start a new assessment session. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const resumeAssessment = async () => {
    if (!resumableSession) return;
    try {
      setLoading(true);
      setError(null);
      const sId = resumableSession.id;

      let localMap = {};
      try {
        const raw = localStorage.getItem(`quiz_answers_${sId}`);
        if (raw) localMap = JSON.parse(raw);
      } catch {
        localMap = {};
      }

      const serverAnswers = await quizService.getAnswers(sId).catch(() => []);
      const merged = { ...localMap };
      for (const ans of serverAnswers || []) {
        if (ans.questionId != null && ans.selectedOptionIndex != null) {
          merged[ans.questionId] = ans.selectedOptionIndex;
        }
      }

      setSessionId(sId);
      setSessionStatus(resumableSession.status || 'IN_PROGRESS');
      setAnswersMap(merged);
      persistLocalAnswers(sId, merged);

      // Jump to first unanswered question, or last question if all answered
      const firstUnanswered = questions.findIndex((q) => merged[q.id] === undefined);
      setCurrentIndex(firstUnanswered >= 0 ? firstUnanswered : Math.max(0, questions.length - 1));
    } catch {
      setError('Failed to resume assessment. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleSelectOption = async (optionIndex) => {
    if (!sessionId || isSubmitting || quizCompleted) return;
    const currentQ = questions[currentIndex];
    if (!currentQ) return;

    const elapsedMs = Math.max(100, Math.round(performance.now() - questionStartRef.current));
    const updatedMap = { ...answersMap, [currentQ.id]: optionIndex };
    setAnswersMap(updatedMap);
    persistLocalAnswers(sessionId, updatedMap);

    setSaving(true);
    setSaveStatusText('Saving...');
    setError(null);

    try {
      await quizService.submitAnswer(sessionId, {
        answers: [
          {
            questionId: currentQ.id,
            selectedOptionIndex: optionIndex,
            timeTakenMs: elapsedMs,
          },
        ],
      });
      setSaveStatusText('Saved');
    } catch {
      setSaveStatusText('Save failed');
      setError('Could not save your answer to the server. Your selection is kept locally—please retry or re-select.');
    } finally {
      setSaving(false);
    }
  };

  const handleConfirmSubmit = async () => {
    if (!sessionId || isSubmitting || quizCompleted) return;
    if (sessionStatus && sessionStatus !== 'IN_PROGRESS') {
      setError('This assessment session has already been submitted.');
      setShowConfirmModal(false);
      return;
    }

    setIsSubmitting(true);
    setError(null);
    try {
      await quizService.submitQuiz(sessionId);
      setSessionStatus('SCORED');
      setQuizCompleted(true);
      setShowConfirmModal(false);
      try {
        localStorage.removeItem(`quiz_answers_${sessionId}`);
      } catch {
        // ignore
      }
    } catch (err) {
      const msg =
        err.response?.status === 409
          ? 'This assessment has already been submitted.'
          : err.response?.data?.message || 'Submission failed. Please try again.';
      setError(msg);
    } finally {
      setIsSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="max-w-3xl mx-auto py-16 text-center space-y-4">
        <LoadingSpinner />
        <p className="text-sm text-slate-500">Loading University V2 Assessment...</p>
      </div>
    );
  }

  // 10. Completion Screen
  if (quizCompleted) {
    return (
      <div className="max-w-2xl mx-auto py-12">
        <Card>
          <CardContent className="p-8 text-center space-y-6">
            <div className="w-16 h-16 bg-emerald-100 text-emerald-600 rounded-full flex items-center justify-center mx-auto">
              <CheckCircle className="w-9 h-9" />
            </div>
            <div>
              <h2 className="text-2xl font-bold text-slate-900">Assessment Completed!</h2>
              <p className="text-slate-600 mt-2 text-sm">
                Your {Object.keys(answersMap).length} responses have been scored and saved. You can now review your Dashboard and V2 CourseFit explanations.
              </p>
            </div>
            <div className="flex flex-col sm:flex-row gap-3 justify-center pt-2">
              <Button onClick={() => navigate('/dashboard')}>
                <LayoutDashboard className="w-4 h-4 mr-2" /> Go to Dashboard
              </Button>
              <Button variant="secondary" onClick={() => navigate('/v2-results', { state: { sessionId } })}>
                <Sparkles className="w-4 h-4 mr-2" /> View V2 Results
              </Button>
            </div>
          </CardContent>
        </Card>
      </div>
    );
  }

  // 1 & 2. Assessment Introduction & Instructions
  if (!sessionId) {
    return (
      <div className="max-w-3xl mx-auto space-y-6 pb-12">
        <PageHeader
          title="University V2 Career Assessment"
          description="A comprehensive 63-question evaluation across Interests, Aptitude, Personality (RIASEC), Study Preferences, and Situational Judgment."
        />

        {error && (
          <div className="space-y-3">
            <ErrorMessage message={error} />
            <Button variant="secondary" onClick={initAssessment}>
              <RotateCcw className="w-4 h-4 mr-2" /> Retry Loading
            </Button>
          </div>
        )}

        <Card>
          <CardContent className="p-6 sm:p-8 space-y-6">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-sm">
              <div className="bg-blue-50/70 border border-blue-100 rounded-xl p-4">
                <h3 className="font-semibold text-blue-900 mb-1">What It Measures</h3>
                <p className="text-blue-800 text-xs leading-relaxed">
                  {questions.length || 63} questions covering Career Interests, Cognitive Aptitude, Holland RIASEC Personality, Study Style, and Situational Judgment.
                </p>
              </div>
              <div className="bg-slate-50 border border-slate-200 rounded-xl p-4">
                <h3 className="font-semibold text-slate-900 mb-1">Estimated Time & Instructions</h3>
                <p className="text-slate-600 text-xs leading-relaxed">
                  Takes ~15–20 minutes. Answer honestly—there are no trick questions. Every answer is saved automatically so you can resume anytime.
                </p>
              </div>
            </div>

            <div className="pt-2 flex flex-col items-center gap-3">
              {resumableSession ? (
                <>
                  <div className="bg-amber-50 border border-amber-200 text-amber-800 px-4 py-3 rounded-lg text-sm text-center w-full max-w-md">
                    Unfinished session found ({resumableSession.answeredCount || 0} of {questions.length || 63} answered).
                  </div>
                  <div className="flex flex-col sm:flex-row gap-3 w-full sm:w-auto">
                    <Button onClick={resumeAssessment} className="px-6 py-3 font-semibold">
                      Resume Assessment
                    </Button>
                    <Button variant="secondary" onClick={startAssessment} className="px-6 py-3">
                      Start Fresh Session
                    </Button>
                  </div>
                </>
              ) : (
                <Button
                  onClick={startAssessment}
                  disabled={questions.length === 0}
                  className="w-full sm:w-auto px-8 py-3 text-base font-semibold"
                >
                  Start Assessment ({questions.length} Questions)
                </Button>
              )}
            </div>
          </CardContent>
        </Card>
      </div>
    );
  }

  const currentQuestion = questions[currentIndex];
  const answeredCount = Object.keys(answersMap).length;
  const totalCount = questions.length;
  const progressPercent = totalCount > 0 ? Math.round((answeredCount / totalCount) * 100) : 0;
  const selectedOption = currentQuestion ? answersMap[currentQuestion.id] : undefined;
  const unansweredCount = Math.max(0, totalCount - answeredCount);

  return (
    <div className="max-w-4xl mx-auto space-y-6 pb-12">
      {/* Progress & Category Header */}
      <Card>
        <CardContent className="p-4 sm:p-5 space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="flex items-center gap-2 flex-wrap">
              <Badge variant="info">
                {CATEGORY_LABELS[currentQuestion?.category] || currentQuestion?.category || 'Assessment'}
              </Badge>
              {currentQuestion?.timingEnabled && (
                <span className="inline-flex items-center text-xs text-amber-700 bg-amber-50 border border-amber-200 px-2 py-0.5 rounded-full">
                  <Clock className="w-3 h-3 mr-1" /> Timed Aptitude
                </span>
              )}
            </div>
            <div className="flex items-center gap-3 text-xs text-slate-500">
              <span>{saving ? 'Saving...' : saveStatusText}</span>
              <span className="font-semibold text-slate-800">
                {answeredCount} / {totalCount} answered ({progressPercent}%)
              </span>
              <Button
                variant="secondary"
                className="text-xs py-1 px-2.5"
                onClick={() => setShowNavGrid((v) => !v)}
              >
                <Grid className="w-3.5 h-3.5 mr-1" /> {showNavGrid ? 'Hide Map' : 'Question Map'}
              </Button>
            </div>
          </div>

          <div className="w-full bg-slate-100 rounded-full h-2">
            <div
              className="h-2 rounded-full bg-blue-600 transition-all duration-300"
              style={{ width: `${progressPercent}%` }}
            />
          </div>
        </CardContent>
      </Card>

      {error && <ErrorMessage message={error} />}

      {/* 3. Jumpable Question Navigator */}
      {showNavGrid && (
        <Card>
          <CardContent className="p-4">
            <div className="text-xs font-semibold text-slate-600 mb-2">
              Jump to Question (Green = Answered, Blue = Current)
            </div>
            <div className="grid grid-cols-7 sm:grid-cols-10 md:grid-cols-12 gap-1.5">
              {questions.map((q, idx) => {
                const isAnswered = answersMap[q.id] !== undefined;
                const isCurrent = idx === currentIndex;
                return (
                  <button
                    key={q.id}
                    type="button"
                    onClick={() => {
                      setCurrentIndex(idx);
                      setShowNavGrid(false);
                    }}
                    className={`h-9 rounded text-xs font-semibold border transition-colors ${
                      isCurrent
                        ? 'bg-blue-600 text-white border-blue-600'
                        : isAnswered
                        ? 'bg-emerald-50 text-emerald-700 border-emerald-300 hover:bg-emerald-100'
                        : 'bg-white text-slate-600 border-slate-200 hover:bg-slate-50'
                    }`}
                  >
                    {idx + 1}
                  </button>
                );
              })}
            </div>
          </CardContent>
        </Card>
      )}

      {/* 4. Question Card & Touch-Friendly Options */}
      {currentQuestion && (
        <Card>
          <CardContent className="p-5 sm:p-8 space-y-6">
            <div className="space-y-2">
              <div className="text-xs font-semibold text-slate-400 uppercase tracking-wider">
                Question {currentIndex + 1} of {totalCount}
              </div>
              <h2 className="text-lg sm:text-xl font-bold text-slate-900 leading-snug">
                {currentQuestion.questionText}
              </h2>
            </div>

            <div className="space-y-3">
              {(currentQuestion.options || []).map((opt, idx) => {
                const optIndex = opt.optionIndex ?? idx;
                const isSelected = selectedOption === optIndex;
                return (
                  <button
                    key={optIndex}
                    type="button"
                    onClick={() => handleSelectOption(optIndex)}
                    disabled={isSubmitting}
                    className={`w-full text-left p-4 min-h-[52px] rounded-xl border transition-all flex items-start gap-3 ${
                      isSelected
                        ? 'border-blue-600 bg-blue-50/70 ring-1 ring-blue-500 text-slate-900'
                        : 'border-slate-200 bg-white hover:border-slate-300 hover:bg-slate-50 text-slate-700'
                    }`}
                  >
                    <span
                      className={`mt-0.5 flex-shrink-0 w-6 h-6 rounded-full border text-xs font-bold flex items-center justify-center ${
                        isSelected
                          ? 'bg-blue-600 text-white border-blue-600'
                          : 'border-slate-300 text-slate-500'
                      }`}
                    >
                      {String.fromCharCode(65 + idx)}
                    </span>
                    <span className="text-sm sm:text-base leading-relaxed">{opt.optionText}</span>
                  </button>
                );
              })}
            </div>

            {/* 6. Previous / Next / Submit Controls */}
            <div className="flex flex-wrap items-center justify-between gap-3 pt-4 border-t border-slate-100">
              <Button
                variant="secondary"
                className="min-h-[44px]"
                disabled={currentIndex === 0 || isSubmitting}
                onClick={() => setCurrentIndex((i) => Math.max(0, i - 1))}
              >
                <ArrowLeft className="w-4 h-4 mr-1.5" /> Previous
              </Button>

              <div className="flex flex-wrap gap-2">
                {currentIndex < totalCount - 1 ? (
                  <Button
                    className="min-h-[44px]"
                    onClick={() => setCurrentIndex((i) => Math.min(totalCount - 1, i + 1))}
                    disabled={isSubmitting}
                  >
                    Next <ArrowRight className="w-4 h-4 ml-1.5" />
                  </Button>
                ) : (
                  <Button
                    onClick={() => setShowConfirmModal(true)}
                    disabled={isSubmitting || answeredCount === 0}
                    className="min-h-[44px] bg-emerald-600 hover:bg-emerald-700"
                  >
                    <Send className="w-4 h-4 mr-1.5" /> Review & Submit
                  </Button>
                )}

                {currentIndex < totalCount - 1 && answeredCount === totalCount && (
                  <Button
                    onClick={() => setShowConfirmModal(true)}
                    disabled={isSubmitting}
                    className="min-h-[44px] bg-emerald-600 hover:bg-emerald-700"
                  >
                    <Send className="w-4 h-4 mr-1.5" /> Submit Assessment
                  </Button>
                )}
              </div>
            </div>
          </CardContent>
        </Card>
      )}

      {/* 9. Submission Confirmation Modal */}
      {showConfirmModal && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <Card className="max-w-md w-full">
            <CardContent className="p-6 space-y-4">
              <h3 className="text-lg font-bold text-slate-900">Confirm Assessment Submission</h3>
              <p className="text-sm text-slate-600">
                You have answered <span className="font-semibold text-slate-900">{answeredCount}</span> of{' '}
                <span className="font-semibold text-slate-900">{totalCount}</span> questions.
              </p>

              {unansweredCount > 0 && (
                <div className="flex items-start gap-2 bg-amber-50 border border-amber-200 text-amber-800 p-3 rounded-lg text-xs">
                  <AlertTriangle className="w-4 h-4 flex-shrink-0 mt-0.5" />
                  <span>
                    {unansweredCount} question(s) are still unanswered. We recommend answering all questions for accurate scoring.
                  </span>
                </div>
              )}

              <div className="flex justify-end gap-2 pt-2">
                <Button
                  variant="secondary"
                  disabled={isSubmitting}
                  onClick={() => setShowConfirmModal(false)}
                >
                  Back to Quiz
                </Button>
                <Button
                  onClick={handleConfirmSubmit}
                  disabled={isSubmitting}
                  className="bg-emerald-600 hover:bg-emerald-700"
                >
                  {isSubmitting ? 'Submitting...' : 'Confirm & Submit'}
                </Button>
              </div>
            </CardContent>
          </Card>
        </div>
      )}
    </div>
  );
};
