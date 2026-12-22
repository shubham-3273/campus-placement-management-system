import React, { useEffect, useState } from 'react';
import { api, extractErrorMessage } from '../../api/client';
import type { Job, PageResponse } from '../../types';
import { ErrorAlert, LoadingSpinner, StatusBadge, SuccessAlert } from '../../components/UI';

export const TpoJobsPage: React.FC = () => {
  const [jobs, setJobs] = useState<Job[]>([]);
  const [filter, setFilter] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const load = async () => {
    setLoading(true);
    try {
      const qs = filter ? `?status=${filter}&size=50` : '?size=50';
      const res = await api.get<PageResponse<Job>>(`/api/tpo/jobs${qs}`);
      setJobs(res.data.content);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [filter]);

  const act = async (jobId: number, action: 'approve' | 'reject' | 'close') => {
    setError(null);
    try {
      if (action === 'reject') {
        const reason = window.prompt('Enter rejection reason (optional):') || '';
        await api.patch(`/api/tpo/jobs/${jobId}/reject`, { reason });
      } else {
        await api.patch(`/api/tpo/jobs/${jobId}/${action}`);
      }
      setSuccess(`Job #${jobId} updated (${action}).`);
      await load();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-900">Jobs & Approvals</h1>
        <select className="input w-48" value={filter} onChange={(e) => setFilter(e.target.value)}>
          <option value="">All Statuses</option>
          <option value="PENDING_APPROVAL">Pending Approval</option>
          <option value="APPROVED">Approved</option>
          <option value="REJECTED">Rejected</option>
          <option value="CLOSED">Closed</option>
          <option value="DRAFT">Draft</option>
        </select>
      </div>
      <ErrorAlert message={error} onDismiss={() => setError(null)} />
      <SuccessAlert message={success} onDismiss={() => setSuccess(null)} />

      {loading ? <LoadingSpinner /> : (
        <div className="space-y-3">
          {jobs.map((j) => (
            <div key={j.jobId} className="card p-5 flex flex-wrap items-center justify-between gap-4">
              <div>
                <div className="flex items-center gap-2">
                  <h3 className="font-bold">{j.jobTitle}</h3>
                  <StatusBadge status={j.jobStatus} />
                </div>
                <p className="text-sm text-indigo-600 font-medium">{j.companyName}</p>
                <p className="text-xs text-slate-500 mt-1">
                  ₹{Number(j.salaryPackage).toLocaleString()} · {j.jobLocation} · Min CGPA {j.minimumCgpa} · Branches: {j.eligibleBranches}
                </p>
              </div>
              <div className="flex gap-2">
                {j.jobStatus === 'PENDING_APPROVAL' && (
                  <>
                    <button onClick={() => act(j.jobId, 'approve')} className="btn-primary text-xs">Approve</button>
                    <button onClick={() => act(j.jobId, 'reject')} className="btn-danger text-xs">Reject</button>
                  </>
                )}
                {j.jobStatus === 'APPROVED' && (
                  <button onClick={() => act(j.jobId, 'close')} className="btn-secondary text-xs">Close Posting</button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
