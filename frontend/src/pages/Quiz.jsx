import React, { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { PageHeader } from '../components/PageHeader';
import { Card, CardContent } from '../components/Card';
import { Button } from '../components/Button';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { ErrorMessage } from '../components/ErrorMessage';
import { quizService } from '../services/quizService';
import { CheckCircle, AlertCircle } from 'lucide-react';

export const Quiz = () => {
  const navigate = useNavigate();

  // Answer State Management
  const [sessionId, setSessionId] = useState(null);
  const [currentQuestion, setCurrentQuestion] = useState(null);
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState(1);
  const [selectedAnswer, setSelectedAnswer] = useState(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);
  const [quizCompleted, setQuizCompleted] = useState(false);
  const [timeTakenSeconds, setTimeTakenSeconds] = useState(0);
  const [timerIntervalId, setTimerIntervalId] = useState(null);
  
  // New state to indicate if we found an unfinished session
  const [resumableSession, setResumableSession] = useState(null);

  useEffect(() => {
    checkExistingSession();
    return () => {
      if (timerIntervalId) clearInterval(timerIntervalId);
    };
  }, []);

  // Browser Refresh Protection
  useEffect(() => {
    const handleBeforeUnload = (e) => {
      if (sessionId && !quizCompleted && currentQuestion) {
        e.preventDefault();
        e.returnValue = 'Assessment in Progress. Unsaved progress may be lost. Continue?';
      }
    };
    window.addEventListener('beforeunload', handleBeforeUnload);
    return () => window.removeEventListener('beforeunload', handleBeforeUnload);
  }, [sessionId, quizCompleted, currentQuestion]);

  const startTimeRef = React.useRef(null);

  const startTimer = useCallback(() => {
    startTimeRef.current = Date.now();
  }, []);

  const stopTimer = useCallback(() => {
    if (startTimeRef.current) {
      const elapsed = Math.round((Date.now() - startTimeRef.current) / 1000);
      setTimeTakenSeconds(elapsed);
      startTimeRef.current = null;
      return elapsed;
    }
    return 0;
  }, []);

  const checkExistingSession = async () => {
    try {
      setLoading(true);
      setError(null);
      const history = await quizService.getHistory();
      // Find the first IN_PROGRESS session
      const activeSession = history.find(s => s.status === 'IN_PROGRESS');
      if (activeSession) {
        setResumableSession(activeSession);
      }
    } catch (err) {
      console.error('Failed to fetch history:', err);
      // We don't block the user, just let them start a new one if it fails
    } finally {
      setLoading(false);
    }
  };

  const resumeAssessment = async () => {
    if (!resumableSession) return;
    try {
      setLoading(true);
      setError(null);
      setSessionId(resumableSession.id);
      
      // Restore the correct frontend question index based on the number of answers already stored
      const answered = resumableSession.answeredCount || 0;
      setCurrentQuestionIndex(answered + 1);
      
      await loadNextQuestion(resumableSession.id, answered + 1);
    } catch (err) {
      setError('Failed to resume assessment. Please check your connection.');
      setLoading(false);
    }
  };

  const startAssessment = async () => {
    try {
      setLoading(true);
      setError(null);
      const session = await quizService.startSession();
      setSessionId(session.id);
      setCurrentQuestionIndex(1);
      await loadNextQuestion(session.id, 1);
    } catch (err) {
      setError('Failed to start assessment. Please try again.');
      setLoading(false);
    }
  };

  const loadNextQuestion = async (sId, index) => {
    try {
      const question = await quizService.getNextQuestion(sId);
      if (!question || !question.id) {
        // No more questions, or completed
        await handleQuizCompletion(sId);
      } else {
        setCurrentQuestion(question);
        setSelectedAnswer(null);
        setCurrentQuestionIndex(index);
        setSubmitting(false);
        setLoading(false);
        startTimer();
      }
    } catch (err) {
      setError('Failed to load next question. Please check your connection.');
      setLoading(false);
      setSubmitting(false);
    }
  };

  const submitAnswer = async (optionIndex) => {
    if (submitting) return;
    
    const elapsed = stopTimer();
    setSubmitting(true);
    setSelectedAnswer(optionIndex);
    setError(null);
    
    try {
      await quizService.submitAnswer(sessionId, {
        answers: [
          {
            questionId: currentQuestion.id,
            selectedOptionIndex: optionIndex,
            timeTakenSeconds: elapsed
          }
        ]
      });
      // Clear current question so user cannot re-submit if the next fetch fails
      setCurrentQuestion(null);
      setLoading(true);
      await loadNextQuestion(sessionId, currentQuestionIndex + 1);
    } catch (err) {
      setError('Failed to submit answer. Please try again.');
      setSubmitting(false);
      startTimer(); // Restart timer if submission failed so they can try again
    }
  };

  const handleQuizCompletion = async (sId) => {
    setQuizCompleted(true);
    setLoading(true); // Reusing loading state for completion
    setError(null);
    
    try {
      await quizService.submitQuiz(sId);
      // Navigate to results page automatically
      navigate('/results', { state: { sessionId: sId } });
    } catch (err) {
      setError('Generating Career Recommendations failed. Please try again.');
      setLoading(false);
      // UI will stay on this state showing the error and a retry button
    }
  };

  const retryCompletion = () => {
    if (sessionId) {
      handleQuizCompletion(sessionId);
    }
  };

  // Rendering logic
  if (loading && !quizCompleted && !submitting) {
    return (
      <div className="max-w-3xl mx-auto py-12">
        <LoadingSpinner />
        <p className="text-center text-slate-500 mt-4 animate-pulse">Loading assessment data...</p>
      </div>
    );
  }

  // Pre-Assessment screen (Start or Resume)
  if (!sessionId) {
    return (
      <div className="max-w-3xl mx-auto space-y-6 animate-in fade-in duration-500">
        <PageHeader 
          title="RIASEC Assessment"
          description="Discover your career interests through our adaptive RIASEC quiz."
        />
        <Card>
          <CardContent className="p-8 text-center space-y-6">
            <div className="bg-blue-50 w-16 h-16 rounded-full flex items-center justify-center mx-auto text-blue-600">
              <CheckCircle className="w-8 h-8" />
            </div>
            <div>
              <h2 className="text-2xl font-bold text-slate-900 mb-2">Ready to begin?</h2>
              <p className="text-slate-500 max-w-md mx-auto">
                This assessment takes about 10-15 minutes. Ensure you are in a quiet environment and try to answer honestly based on your true preferences.
              </p>
            </div>
            
            <ErrorMessage message={error} />
            
            <div className="pt-4 flex flex-col items-center gap-4">
              {resumableSession ? (
                <>
                  <div className="bg-amber-50 border border-amber-200 text-amber-800 px-4 py-3 rounded-lg text-sm max-w-md">
                    We found an unfinished assessment in progress.
                  </div>
                  <Button onClick={resumeAssessment} className="w-full sm:w-auto px-8 py-3 text-lg font-semibold shadow-md">
                    Resume Assessment
                  </Button>
                  <button onClick={startAssessment} className="text-sm text-slate-500 hover:text-blue-600 underline transition-colors">
                    Start over instead
                  </button>
                </>
              ) : (
                <Button onClick={startAssessment} className="w-full sm:w-auto px-8 py-3 text-lg font-semibold shadow-md">
                  Start Assessment
                </Button>
              )}
            </div>
          </CardContent>
        </Card>
      </div>
    );
  }

  // Quiz Completion Screen (Loading Results or Error)
  if (quizCompleted) {
    return (
      <div className="max-w-3xl mx-auto py-16 space-y-6 animate-in fade-in duration-500 text-center">
        {loading ? (
          <>
            <LoadingSpinner fullScreen={false} />
            <h2 className="text-xl font-semibold text-slate-900 mt-6">Generating Career Recommendations...</h2>
            <p className="text-slate-500 mt-2">Our AI is analyzing your responses.</p>
          </>
        ) : (
          <div className="bg-white p-8 rounded-xl shadow-sm border border-red-100 max-w-md mx-auto">
            <div className="w-12 h-12 bg-red-100 text-red-600 rounded-full flex items-center justify-center mx-auto mb-4">
              <AlertCircle className="w-6 h-6" />
            </div>
            <h2 className="text-xl font-bold text-slate-900 mb-2">Recommendation Failed</h2>
            <ErrorMessage message={error} />
            <Button onClick={retryCompletion} className="mt-6">Retry Recommendation</Button>
          </div>
        )}
      </div>
    );
  }

  // Active Quiz View
  if (currentQuestion) {
    const totalQuestions = 60;
    const answeredQuestions = currentQuestionIndex - 1;
    const remainingQuestions = totalQuestions - answeredQuestions;
    const progressPercentage = Math.round((answeredQuestions / totalQuestions) * 100);

    return (
      <div className="max-w-3xl mx-auto space-y-6 animate-in fade-in duration-500">
        
        {/* Progress System */}
        <div className="space-y-2">
          <div className="flex justify-between items-end text-sm font-medium">
            <span className="text-slate-900 font-bold text-lg">Question {currentQuestionIndex} of {totalQuestions}</span>
            <span className="text-blue-600">{progressPercentage}%</span>
          </div>
          <div className="w-full bg-slate-200 rounded-full h-2.5 overflow-hidden">
            <div 
              className="bg-blue-600 h-2.5 rounded-full transition-all duration-500 ease-out" 
              style={{ width: `${progressPercentage}%` }}
            ></div>
          </div>
          <div className="flex justify-between text-xs text-slate-500 pt-1">
            <span>{answeredQuestions} Answered</span>
            <span>{remainingQuestions} Remaining</span>
          </div>
        </div>

        {error && <ErrorMessage message={error} />}

        {/* Question Card */}
        <Card className="shadow-sm border-slate-200">
          <CardContent className="p-6 sm:p-10 text-center">
            <h3 className="text-2xl sm:text-3xl font-semibold text-slate-800 mb-10 leading-snug">
              {currentQuestion.questionText}
            </h3>
            
            {/* Options */}
            <div className="grid grid-cols-1 sm:grid-cols-5 gap-3">
              {currentQuestion.options?.map((option) => {
                const isSelected = selectedAnswer === option.optionIndex;
                return (
                  <button
                    key={option.optionIndex}
                    onClick={() => submitAnswer(option.optionIndex)}
                    disabled={submitting}
                    className={`
                      relative p-4 rounded-xl border-2 transition-all duration-200 flex flex-col items-center justify-center gap-2 min-h-[100px]
                      ${isSelected 
                        ? 'border-blue-500 bg-blue-50 ring-2 ring-blue-200 shadow-md transform scale-[1.02]' 
                        : 'border-slate-100 bg-white hover:border-blue-300 hover:bg-slate-50 hover:shadow-sm'
                      }
                      ${submitting && !isSelected ? 'opacity-50 cursor-not-allowed' : ''}
                      ${submitting && isSelected ? 'opacity-100' : ''}
                      focus:outline-none focus:ring-4 focus:ring-blue-100
                    `}
                    aria-pressed={isSelected}
                  >
                    {submitting && isSelected ? (
                      <svg className="animate-spin h-6 w-6 text-blue-600 mb-1" fill="none" viewBox="0 0 24 24">
                        <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                        <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                      </svg>
                    ) : (
                      <span className={`w-4 h-4 rounded-full border-2 mb-1 ${isSelected ? 'border-4 border-blue-600' : 'border-slate-300'}`}></span>
                    )}
                    <span className={`text-sm font-medium ${isSelected ? 'text-blue-700' : 'text-slate-600'}`}>
                      {option.optionText}
                    </span>
                  </button>
                );
              })}
            </div>
            
            {submitting && (
              <p className="text-sm text-blue-600 mt-6 animate-pulse font-medium">
                Saving response...
              </p>
            )}
            
            {/* If there was a network error during submit, allow retry of next question if we didn't advance */}
            {error && !submitting && (
               <Button onClick={() => loadNextQuestion(sessionId, currentQuestionIndex)} variant="secondary" className="mt-6">
                 Retry Loading Next Question
               </Button>
            )}
          </CardContent>
        </Card>
      </div>
    );
  }

  if (error && !currentQuestion && !quizCompleted) {
    return (
      <div className="max-w-3xl mx-auto py-16 space-y-6 text-center">
        <div className="bg-white p-8 rounded-xl shadow-sm border border-red-100 max-w-md mx-auto">
          <div className="w-12 h-12 bg-red-100 text-red-600 rounded-full flex items-center justify-center mx-auto mb-4">
            <AlertCircle className="w-6 h-6" />
          </div>
          <h2 className="text-xl font-bold text-slate-900 mb-2">Network Error</h2>
          <ErrorMessage message={error} />
          <Button onClick={() => loadNextQuestion(sessionId, currentQuestionIndex)} className="mt-6">
            Retry Loading Question
          </Button>
        </div>
      </div>
    );
  }

  return null;
};
