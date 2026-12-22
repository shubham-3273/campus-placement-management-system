import React, { useEffect, useState } from 'react';
import { Download } from 'lucide-react';
import { api, extractErrorMessage } from '../../api/client';
import type { Application, ApplicationRound, PageResponse } from '../../types';
import { EmptyState, ErrorAlert, LoadingSpinner, StatusBadge, SuccessAlert } from '../../components/UI';

export const StudentApplicationsPage: React.FC = () => {
  const [applications, setApplications] = useState<Application[]>([]);
  const [rounds, setRounds] = useState<Record<number, ApplicationRound[]>>({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const load = async () => {
    setLoading(true);
    try {
      const res = await api.get<PageResponse<Application>>('/api/student/applications?size=50');
      setApplications(res.data.content);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const toggleRounds = async (appId: number) => {
    if (rounds[appId]) {
      const copy = { ...rounds };
      delete copy[appId];
      setRounds(copy);
      return;
    }
    try {
      const res = await api.get<ApplicationRound[]>(`/api/student/applications/${appId}/rounds`);
      setRounds((prev) => ({ ...prev, [appId]: res.data }));
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleOffer = async (appId: number, accept: boolean) => {
    setError(null);
    setSuccess(null);
    try {
      await api.patch(`/api/student/applications/${appId}/offer-response`, { accept });
      setSuccess(accept ? 'Offer accepted! Congratulations!' : 'Offer declined.');
      await load();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const downloadResume = async (appId: number, filename?: string) => {
    try {
      const res = await api.get(`/api/applications/${appId}/resume`, { responseType: 'blob' });
      const url = URL.createObjectURL(res.data);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename || 'resume.pdf';
      a.click();
      URL.revokeObjectURL(url);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">My Applications</h1>
      <ErrorAlert message={error} onDismiss={() => setError(null)} />
      <SuccessAlert message={success} onDismiss={() => setSuccess(null)} />

      {applications.length === 0 ? (
        <EmptyState title="No applications submitted yet" subtitle="Browse approved jobs to submit your first application." />
      ) : (
        <div className="space-y-4">
          {applications.map((a) => (
            <div key={a.applicationId} className="card p-5 space-y-3">
              <div className="flex flex-wrap items-start justify-between gap-3">
                <div>
                  <h3 className="text-lg font-bold">{a.jobTitle}</h3>
                  <p className="text-sm text-indigo-600 font-medium">{a.companyName}</p>
                  <p className="text-xs text-slate-500 mt-1">
                    Applied {new Date(a.appliedAt).toLocaleString()} · Package: ₹{Number(a.salaryPackage).toLocaleString()}
                  </p>
                  {a.recruiterRemarks && (
                    <p className="mt-1 text-xs text-slate-600 italic">Remarks: {a.recruiterRemarks}</p>
                  )}
                </div>
                <StatusBadge status={a.applicationStatus} />
              </div>

              <div className="flex flex-wrap gap-2">
                <button onClick={() => toggleRounds(a.applicationId)} className="btn-secondary text-xs">
                  {rounds[a.applicationId] ? 'Hide Rounds' : 'View Round Results'}
                </button>
                {a.hasResume && (
                  <button onClick={() => downloadResume(a.applicationId, a.resumeOriginalName)} className="btn-secondary text-xs">
                    <Download className="h-3.5 w-3.5" /> Resume
                  </button>
                )}
                {a.applicationStatus === 'OFFERED' && (
                  <>
                    <button onClick={() => handleOffer(a.applicationId, true)} className="btn-primary text-xs">Accept Offer</button>
                    <button onClick={() => handleOffer(a.applicationId, false)} className="btn-danger text-xs">Decline Offer</button>
                  </>
                )}
              </div>

              {rounds[a.applicationId] && (
                <div className="mt-2 rounded-lg bg-slate-50 p-3 border border-slate-200 space-y-2">
                  {rounds[a.applicationId].length === 0 ? (
                    <p className="text-xs text-slate-500">No round results evaluated yet.</p>
                  ) : (
                    rounds[a.applicationId].map((r) => (
                      <div key={r.applicationRoundId} className="flex flex-wrap items-center justify-between gap-2 text-xs">
                        <div>
                          <span className="font-semibold">#{r.roundOrder} {r.roundName}</span> ({r.roundType.replace(/_/g, ' ')})
                          {r.marks !== undefined && r.marks !== null && <span className="ml-2 text-slate-600">Score: {r.marks}</span>}
                          {r.feedback && <p className="text-slate-500">{r.feedback}</p>}
                        </div>
                        <StatusBadge status={r.result} />
                      </div>
                    ))
                  )}
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
