import React, { useEffect, useState } from 'react';
import { Calendar, ExternalLink, MapPin } from 'lucide-react';
import { api } from '../../api/client';
import type { RecruitmentRound } from '../../types';
import { EmptyState, LoadingSpinner, StatusBadge } from '../../components/UI';

export const StudentSchedulePage: React.FC = () => {
  const [rounds, setRounds] = useState<RecruitmentRound[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get<RecruitmentRound[]>('/api/student/rounds/schedule')
      .then((res) => setRounds(res.data))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Recruitment Schedule</h1>
      {rounds.length === 0 ? (
        <EmptyState title="No rounds scheduled yet" subtitle="Scheduled rounds for your active applications will appear here." />
      ) : (
        <div className="space-y-3">
          {rounds.map((r) => (
            <div key={r.roundId} className="card p-5 flex flex-wrap items-start justify-between gap-4">
              <div>
                <div className="flex items-center gap-2">
                  <span className="rounded bg-indigo-100 px-2 py-0.5 text-xs font-semibold text-indigo-700">Round {r.roundOrder}</span>
                  <h3 className="text-base font-bold text-slate-900">{r.roundName}</h3>
                </div>
                <p className="mt-1 text-sm text-indigo-600 font-medium">{r.companyName} — {r.jobTitle}</p>
                {r.description && <p className="mt-1 text-xs text-slate-600">{r.description}</p>}
                <div className="mt-2 flex flex-wrap gap-4 text-xs text-slate-500">
                  <span className="inline-flex items-center gap-1"><Calendar className="h-3.5 w-3.5" />{new Date(r.scheduledAt).toLocaleString()}</span>
                  {r.location && <span className="inline-flex items-center gap-1"><MapPin className="h-3.5 w-3.5" />{r.location}</span>}
                  {r.meetingLink && (
                    <a href={r.meetingLink} target="_blank" rel="noreferrer" className="inline-flex items-center gap-1 text-indigo-600 hover:underline">
                      <ExternalLink className="h-3.5 w-3.5" /> Join Link
                    </a>
                  )}
                </div>
              </div>
              <StatusBadge status={r.status} />
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
