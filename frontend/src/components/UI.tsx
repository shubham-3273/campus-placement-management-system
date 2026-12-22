import React from 'react';

const COLOR_MAP: Record<string, string> = {
  APPROVED: 'bg-emerald-100 text-emerald-800',
  ACTIVE: 'bg-emerald-100 text-emerald-800',
  ACCEPTED: 'bg-emerald-100 text-emerald-800',
  PASSED: 'bg-emerald-100 text-emerald-800',
  SELECTED: 'bg-emerald-100 text-emerald-800',
  OFFERED: 'bg-teal-100 text-teal-800',
  SHORTLISTED: 'bg-indigo-100 text-indigo-800',
  COMPLETED: 'bg-indigo-100 text-indigo-800',
  SCHEDULED: 'bg-sky-100 text-sky-800',
  APPLIED: 'bg-blue-100 text-blue-800',
  UNDER_REVIEW: 'bg-blue-100 text-blue-800',
  ASSESSMENT: 'bg-violet-100 text-violet-800',
  INTERVIEW: 'bg-purple-100 text-purple-800',
  IN_PROGRESS: 'bg-amber-100 text-amber-800',
  PENDING: 'bg-amber-100 text-amber-800',
  PENDING_APPROVAL: 'bg-amber-100 text-amber-800',
  DRAFT: 'bg-slate-200 text-slate-700',
  CLOSED: 'bg-slate-200 text-slate-700',
  CANCELLED: 'bg-slate-200 text-slate-700',
  REJECTED: 'bg-rose-100 text-rose-800',
  FAILED: 'bg-rose-100 text-rose-800',
  DECLINED: 'bg-rose-100 text-rose-800',
  DEACTIVATED: 'bg-rose-100 text-rose-800',
  ABSENT: 'bg-orange-100 text-orange-800',
};

export const StatusBadge: React.FC<{ status: string }> = ({ status }) => {
  const cls = COLOR_MAP[status] || 'bg-slate-100 text-slate-700';
  return (
    <span className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${cls}`}>
      {status.replace(/_/g, ' ')}
    </span>
  );
};

export const LoadingSpinner: React.FC<{ label?: string }> = ({ label = 'Loading...' }) => (
  <div className="flex flex-col items-center justify-center py-12 text-slate-500 gap-3">
    <div className="h-7 w-7 animate-spin rounded-full border-4 border-indigo-600 border-t-transparent" />
    <span className="text-sm">{label}</span>
  </div>
);

export const EmptyState: React.FC<{ title: string; subtitle?: string }> = ({ title, subtitle }) => (
  <div className="card p-10 text-center">
    <p className="text-sm font-semibold text-slate-700">{title}</p>
    {subtitle && <p className="mt-1 text-xs text-slate-500">{subtitle}</p>}
  </div>
);

export const ErrorAlert: React.FC<{ message: string | null; onDismiss?: () => void }> = ({ message, onDismiss }) => {
  if (!message) return null;
  return (
    <div className="mb-4 flex items-center justify-between rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-800">
      <span>{message}</span>
      {onDismiss && (
        <button onClick={onDismiss} className="ml-4 font-semibold hover:text-rose-900">×</button>
      )}
    </div>
  );
};

export const SuccessAlert: React.FC<{ message: string | null; onDismiss?: () => void }> = ({ message, onDismiss }) => {
  if (!message) return null;
  return (
    <div className="mb-4 flex items-center justify-between rounded-lg border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800">
      <span>{message}</span>
      {onDismiss && (
        <button onClick={onDismiss} className="ml-4 font-semibold hover:text-emerald-900">×</button>
      )}
    </div>
  );
};
