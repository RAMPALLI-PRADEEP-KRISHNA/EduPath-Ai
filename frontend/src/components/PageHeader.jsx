import React from 'react';

export const PageHeader = ({ title, description, subtitle, actions }) => {
  const subtext = description || subtitle;
  return (
    <div className="mb-6 sm:mb-8 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
      <div>
        <h1 className="text-2xl sm:text-3xl font-bold text-slate-900 tracking-tight">{title}</h1>
        {subtext && <p className="text-sm sm:text-base text-slate-500 mt-1.5">{subtext}</p>}
      </div>
      {actions && <div className="flex flex-wrap items-center gap-2 shrink-0">{actions}</div>}
    </div>
  );
};
