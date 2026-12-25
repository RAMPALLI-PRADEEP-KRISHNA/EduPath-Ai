import React from 'react';

export const ConfidenceGauge = ({ score }) => {
  const value = Number(score) || 0;
  
  // Calculate width percentage (cap at 100)
  const percentage = Math.min(Math.max(value, 0), 100);
  
  // Determine color based on confidence level
  let colorClass = 'bg-red-500'; // Low confidence
  let textClass = 'text-red-700';
  let label = 'Low Confidence';
  
  if (value >= 80) {
    colorClass = 'bg-green-500';
    textClass = 'text-green-700';
    label = 'High Confidence';
  } else if (value >= 50) {
    colorClass = 'bg-amber-500';
    textClass = 'text-amber-700';
    label = 'Moderate Confidence';
  }

  return (
    <div className="flex flex-col space-y-1.5">
      <div className="flex justify-between items-center text-xs font-semibold">
        <span className="text-slate-500 uppercase tracking-wider">System Confidence</span>
        <span className={textClass}>{label} ({percentage.toFixed(1)}%)</span>
      </div>
      <div className="h-2 w-full bg-slate-100 rounded-full overflow-hidden">
        <div 
          className={`h-full rounded-full transition-all duration-1000 ease-out ${colorClass}`}
          style={{ width: `${percentage}%` }}
        />
      </div>
    </div>
  );
};
