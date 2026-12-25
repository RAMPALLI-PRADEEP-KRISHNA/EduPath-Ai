import React from 'react';
import { Badge } from './Badge';
import { Button } from './Button';
import { ConfidenceGauge } from './ConfidenceGauge';
import { Map, AlertCircle, Info } from 'lucide-react';

export const RecommendationCard = ({ 
  recommendation, 
  onViewRoadmap 
}) => {
  const { 
    title, 
    matchScore, 
    confidenceScore, 
    rationale, 
    explanation, 
    supportingFactors, 
    rankOrder 
  } = recommendation;

  return (
    <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden flex flex-col hover:border-blue-300 transition-all">
      {/* Header */}
      <div className="p-5 border-b border-slate-100 flex justify-between items-start bg-slate-50/50">
        <div className="flex items-center space-x-3">
          <span className="flex items-center justify-center w-8 h-8 rounded-full bg-blue-100 text-blue-700 font-bold text-sm">
            #{rankOrder}
          </span>
          <h3 className="text-lg font-bold text-slate-900">{title}</h3>
        </div>
        <Badge variant="success" className="text-sm px-2.5 py-1">
          {matchScore}% Match
        </Badge>
      </div>

      {/* Body */}
      <div className="p-5 flex-1 space-y-5">
        
        {/* Confidence Gauge */}
        <div className="bg-slate-50 p-3 rounded-lg border border-slate-100">
          <ConfidenceGauge score={confidenceScore} />
        </div>

        {/* Explainability Core */}
        <div>
          <h4 className="text-xs font-bold text-slate-500 uppercase tracking-wider mb-2 flex items-center">
            <Info className="w-3.5 h-3.5 mr-1" />
            Why this career?
          </h4>
          <p className="text-slate-700 text-sm leading-relaxed">
            {explanation || rationale}
          </p>
        </div>

        {/* Supporting Factors (if any) */}
        {supportingFactors && (
          <div>
            <h4 className="text-xs font-bold text-slate-500 uppercase tracking-wider mb-2 flex items-center">
              <AlertCircle className="w-3.5 h-3.5 mr-1" />
              Algorithmic Adjustments
            </h4>
            <div className="bg-blue-50/50 text-blue-800 text-sm p-3 rounded-lg border border-blue-100 leading-relaxed">
              {supportingFactors}
            </div>
          </div>
        )}
      </div>

      {/* Footer / Actions */}
      <div className="p-5 border-t border-slate-100 bg-slate-50 flex justify-end">
        <Button 
          variant="secondary" 
          className="w-full sm:w-auto flex items-center justify-center space-x-2"
          onClick={() => onViewRoadmap(recommendation)}
        >
          <Map className="w-4 h-4" />
          <span>View Career Roadmap</span>
        </Button>
      </div>
    </div>
  );
};
