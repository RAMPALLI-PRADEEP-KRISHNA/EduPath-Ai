import React from 'react';
import { Badge } from './Badge';
import { AlertCircle, CheckCircle2, Info, Map } from 'lucide-react';

export const V2RecommendationCard = ({ 
  recommendation,
  rankOrder
}) => {
  const { 
    courseName, 
    courseFit,
    interestCompatibility,
    aptitudeCompatibility,
    riasecCompatibility,
    studyCompatibility,
    situationalCompatibility,
    matchSummary,
    topContributingDimensions,
    strengths,
    areasToExplore,
    insufficientEvidenceAreas,
    context,
    careerPathways
  } = recommendation;

  return (
    <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden flex flex-col hover:border-indigo-300 transition-all mb-6">
      {/* Header */}
      <div className="p-4 sm:p-5 border-b border-slate-100 flex flex-wrap justify-between items-center gap-3 bg-slate-50/50">
        <div className="flex items-center space-x-3 min-w-0">
          <span className="flex-shrink-0 flex items-center justify-center w-8 h-8 rounded-full bg-indigo-100 text-indigo-700 font-bold text-sm">
            #{rankOrder}
          </span>
          <h3 className="text-base sm:text-lg font-bold text-slate-900 break-words">{courseName}</h3>
        </div>
        <Badge variant="success" className="shrink-0 text-sm px-2.5 py-1 bg-indigo-100 text-indigo-800 border border-indigo-200">
          {Number(courseFit).toFixed(1)}% Fit
        </Badge>
      </div>

      {/* Body */}
      <div className="p-4 sm:p-5 flex-1 space-y-6">
        {matchSummary && (
          <div className="bg-indigo-50/50 border border-indigo-100 rounded-lg p-3.5 text-sm text-slate-700">
            <p>{matchSummary}</p>
            {topContributingDimensions && topContributingDimensions.length > 0 && (
              <div className="mt-2 flex flex-wrap gap-1.5">
                {topContributingDimensions.map((dim, i) => (
                  <span key={i} className="text-xs font-medium bg-white text-indigo-700 px-2 py-0.5 rounded border border-indigo-200">
                    {dim}
                  </span>
                ))}
              </div>
            )}
          </div>
        )}
        
        {/* Compatibility Metrics */}
        <div>
          <h4 className="text-xs font-bold text-slate-500 uppercase tracking-wider mb-3">Compatibility Breakdown</h4>
          <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-5 gap-3">
            {[
              { label: 'Interest', val: interestCompatibility },
              { label: 'Aptitude', val: aptitudeCompatibility },
              { label: 'Personality', val: riasecCompatibility },
              { label: 'Study', val: studyCompatibility },
              { label: 'Situational', val: situationalCompatibility }
            ].map((metric, idx) => (
              <div key={idx} className="bg-slate-50 p-2.5 rounded border border-slate-100 text-center">
                <div className="text-xs text-slate-500 mb-1">{metric.label}</div>
                <div className="font-bold text-slate-800">{Number(metric.val).toFixed(1)}%</div>
              </div>
            ))}
          </div>
        </div>

        {/* Strengths */}
        {strengths && strengths.length > 0 && (
          <div>
            <h4 className="text-xs font-bold text-emerald-600 uppercase tracking-wider mb-2 flex items-center">
              <CheckCircle2 className="w-3.5 h-3.5 mr-1" />
              Strengths
            </h4>
            <ul className="space-y-2">
              {strengths.map((str, idx) => (
                <li key={idx} className="text-sm text-slate-700 bg-emerald-50/50 p-2.5 rounded border border-emerald-100 flex flex-col sm:flex-row sm:items-start gap-1 sm:gap-2">
                  <div className="font-medium shrink-0">{str.dimension}:</div>
                  <div className="flex-1">{str.explanation}</div>
                </li>
              ))}
            </ul>
          </div>
        )}

        {/* Compatibility Gaps */}
        {areasToExplore && areasToExplore.length > 0 && (
          <div>
            <h4 className="text-xs font-bold text-amber-600 uppercase tracking-wider mb-2 flex items-center">
              <AlertCircle className="w-3.5 h-3.5 mr-1" />
              Compatibility Gaps / Areas to Explore
            </h4>
            <ul className="space-y-2">
              {areasToExplore.map((area, idx) => (
                <li key={idx} className="text-sm text-slate-700 bg-amber-50/50 p-2.5 rounded border border-amber-100 flex flex-col sm:flex-row sm:items-start gap-1 sm:gap-2">
                  <div className="font-medium shrink-0">{area.dimension}:</div>
                  <div className="flex-1">{area.explanation}</div>
                </li>
              ))}
            </ul>
          </div>
        )}

        {/* Insufficient Evidence Areas */}
        {insufficientEvidenceAreas && insufficientEvidenceAreas.length > 0 && (
          <div>
            <h4 className="text-xs font-bold text-slate-600 uppercase tracking-wider mb-2 flex items-center">
              <Info className="w-3.5 h-3.5 mr-1" />
              Areas with Insufficient Evidence
            </h4>
            <ul className="space-y-2">
              {insufficientEvidenceAreas.map((item, idx) => (
                <li key={idx} className="text-sm text-slate-600 bg-slate-50 p-2.5 rounded border border-slate-200 flex flex-col sm:flex-row sm:items-start gap-1 sm:gap-2">
                  <div className="font-medium shrink-0">{item.dimension}:</div>
                  <div className="flex-1">{item.explanation}</div>
                </li>
              ))}
            </ul>
          </div>
        )}

        {/* Context */}
        {context && context.length > 0 && (
          <div>
            <h4 className="text-xs font-bold text-blue-600 uppercase tracking-wider mb-2 flex items-center">
              <Info className="w-3.5 h-3.5 mr-1" />
              Context & Considerations
            </h4>
            <ul className="space-y-2">
              {context.map((ctx, idx) => (
                <li key={idx} className="text-sm text-blue-800 bg-blue-50/50 p-2.5 rounded border border-blue-100">
                  {ctx}
                </li>
              ))}
            </ul>
          </div>
        )}

        {/* Career Pathways */}
        {careerPathways && careerPathways.length > 0 && (
          <div>
            <h4 className="text-xs font-bold text-purple-600 uppercase tracking-wider mb-2 flex items-center">
              <Map className="w-3.5 h-3.5 mr-1" />
              Associated Career Pathways
            </h4>
            <div className="flex flex-wrap gap-2">
              {careerPathways.map((pathway, idx) => (
                <span key={idx} className="text-xs font-medium bg-purple-100 text-purple-700 px-2.5 py-1 rounded-full border border-purple-200">
                  {pathway}
                </span>
              ))}
            </div>
          </div>
        )}

      </div>
    </div>
  );
};
