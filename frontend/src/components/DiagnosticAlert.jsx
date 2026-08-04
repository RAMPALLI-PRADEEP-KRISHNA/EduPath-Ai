import React from 'react';
import { AlertTriangle, Info, CheckCircle2 } from 'lucide-react';

export const DiagnosticAlert = ({ type = 'info', title, message, className = '' }) => {
  const configs = {
    info: {
      icon: Info,
      bg: 'bg-blue-50',
      border: 'border-blue-100',
      textTitle: 'text-blue-800',
      textMessage: 'text-blue-700',
      iconColor: 'text-blue-500'
    },
    warning: {
      icon: AlertTriangle,
      bg: 'bg-amber-50',
      border: 'border-amber-200',
      textTitle: 'text-amber-800',
      textMessage: 'text-amber-700',
      iconColor: 'text-amber-500'
    },
    success: {
      icon: CheckCircle2,
      bg: 'bg-green-50',
      border: 'border-green-100',
      textTitle: 'text-green-800',
      textMessage: 'text-green-700',
      iconColor: 'text-green-500'
    }
  };

  const config = configs[type] || configs.info;
  const Icon = config.icon;

  return (
    <div className={`rounded-xl border p-4 flex items-start space-x-3 shadow-sm ${config.bg} ${config.border} ${className}`}>
      <Icon className={`w-5 h-5 flex-shrink-0 mt-0.5 ${config.iconColor}`} />
      <div>
        <h4 className={`text-sm font-bold ${config.textTitle}`}>{title}</h4>
        <p className={`text-sm mt-1 leading-relaxed ${config.textMessage}`}>{message}</p>
      </div>
    </div>
  );
};
