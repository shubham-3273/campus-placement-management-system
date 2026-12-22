import React, { useEffect, useState } from 'react';
import { MapPin, Search, Upload } from 'lucide-react';
import { api, extractErrorMessage } from '../../api/client';
import type { EligibilityCheck, Job, JobType, PageResponse } from '../../types';
import { EmptyState, ErrorAlert, LoadingSpinner, StatusBadge, SuccessAlert } from '../../components/UI';

export const StudentJobsPage: React.FC = () => {
  const [jobs, setJobs] = useState<Job[]>([]);
  const [eligibilityMap, setEligibilityMap] = useState<Record<number, EligibilityCheck>>({});
  const [search, setSearch] = useState('');
  const [jobType, setJobType] = useState<string>('');
  const [loading, setLoading] = useState(true);
  const [selectedJob, setSelectedJob] = useState<Job | null>(null);
  const [resumeFile, setResumeFile] = useState<File | null>(null);
  const [applying, setApplying] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const loadJobs = async () => {
    setLoading(true);
    try {
      const params = new URLSearchParams({ size: '50' });
      if (search.trim()) params.set('search', search.trim());
      if (jobType) params.set('jobType', jobType);
      const [jRes, eRes] = await Promise.allSettled([
        api.get<PageResponse<Job>>(`/api/student/jobs?${params.toString()}`),
        api.get<EligibilityCheck[]>('/api/student/eligibility'),
      ]);
      if (jRes.status === 'fulfilled') setJobs(jRes.value.data.content);
      if (eRes.status === 'fulfilled') {
        const map: Record<number, EligibilityCheck> = {};
        eRes.value.data.forEach((c) => { map[c.jobId] = c; });
        setEligibilityMap(map);
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadJobs(); }, [jobType]);

  const handleApply = async (job: Job) => {
    setError(null);
    setSuccess(null);
    setApplying(true);
    try {
      if (resumeFile) {
        const fd = new FormData();
        fd.append('resume', resumeFile);
        await api.post(`/api/student/jobs/${job.jobId}/apply`, fd, {
          headers: { 'Content-Type': 'multipart/form-data' },
        });
      } else {
        await api.post(`/api/student/jobs/${job.jobId}/apply`);
      }
      setSuccess(`Successfully applied to ${job.jobTitle} at ${job.companyName}!`);
      setSelectedJob(null);
      setResumeFile(null);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setApplying(false);
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Browse Placement Openings</h1>
        <p className="text-sm text-slate-500">Only TPO-approved jobs are listed. Eligibility is verified by the backend.</p>
      </div>

      <ErrorAlert message={error} onDismiss={() => setError(null)} />
      <SuccessAlert message={success} onDismiss={() => setSuccess(null)} />

      <div className="card p-4 flex flex-wrap gap-3 items-center">
        <div className="relative flex-1 min-w-[220px]">
          <Search className="absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
          <input
            className="input pl-9"
            placeholder="Search by job title, company, or location..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && loadJobs()}
          />
        </div>
        <select className="input w-44" value={jobType} onChange={(e) => setJobType(e.target.value as JobType | '')}>
          <option value="">All Job Types</option>
          <option value="FULL_TIME">Full Time</option>
          <option value="INTERNSHIP">Internship</option>
          <option value="PPO">PPO</option>
          <option value="CONTRACT">Contract</option>
        </select>
        <button onClick={loadJobs} className="btn-primary">Search</button>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : jobs.length === 0 ? (
        <EmptyState title="No approved jobs found" subtitle="Try adjusting your search filters." />
      ) : (
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
          {jobs.map((job) => {
            const elig = eligibilityMap[job.jobId];
            return (
              <div key={job.jobId} className="card p-5 flex flex-col justify-between gap-4">
                <div>
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <h3 className="text-lg font-bold text-slate-900">{job.jobTitle}</h3>
                      <p className="text-sm font-medium text-indigo-600">{job.companyName}</p>
                    </div>
                    <StatusBadge status={job.jobType} />
                  </div>
                  <p className="mt-2 text-sm text-slate-600 line-clamp-2">{job.jobDescription}</p>
                  <div className="mt-3 flex flex-wrap gap-3 text-xs text-slate-500">
                    <span className="inline-flex items-center gap-1"><MapPin className="h-3.5 w-3.5" />{job.jobLocation}</span>
                    <span>Package: ₹{Number(job.salaryPackage).toLocaleString()}</span>
                    <span>Min CGPA: {job.minimumCgpa}</span>
                    <span>Max Backlogs: {job.maximumBacklogs}</span>
                  </div>
                  <p className="mt-2 text-xs text-slate-500">
                    Branches: <strong>{job.eligibleBranches}</strong> · Deadline: {new Date(job.applicationDeadline).toLocaleDateString()}
                  </p>
                  {elig && (
                    <div className={`mt-3 rounded-lg p-2.5 text-xs ${elig.eligible ? 'bg-emerald-50 text-emerald-800 border border-emerald-200' : 'bg-rose-50 text-rose-800 border border-rose-200'}`}>
                      {elig.eligible ? (
                        <strong>✓ You are eligible to apply</strong>
                      ) : (
                        <>
                          <strong>Not eligible:</strong>
                          <ul className="mt-1 list-disc pl-4 space-y-0.5">
                            {elig.reasons.map((r, i) => <li key={i}>{r}</li>)}
                          </ul>
                        </>
                      )}
                    </div>
                  )}
                </div>
                <button
                  onClick={() => { setSelectedJob(job); setResumeFile(null); }}
                  disabled={elig ? !elig.eligible : false}
                  className="btn-primary w-full"
                >
                  {elig && !elig.eligible ? 'Not Eligible' : 'Apply Now'}
                </button>
              </div>
            );
          })}
        </div>
      )}

      {selectedJob && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="w-full max-w-lg rounded-2xl bg-white p-6 shadow-xl space-y-4">
            <h2 className="text-xl font-bold">{selectedJob.jobTitle}</h2>
            <p className="text-sm text-indigo-600 font-medium">{selectedJob.companyName}</p>
            <p className="text-sm text-slate-600">{selectedJob.jobDescription}</p>
            <div className="rounded-lg border border-dashed border-slate-300 p-4">
              <label className="flex cursor-pointer flex-col items-center gap-1 text-center">
                <Upload className="h-5 w-5 text-indigo-600" />
                <span className="text-sm font-medium text-slate-700">
                  {resumeFile ? resumeFile.name : 'Attach PDF Resume (optional, max 5 MB)'}
                </span>
                <input
                  type="file"
                  accept="application/pdf,.pdf"
                  className="hidden"
                  onChange={(e) => setResumeFile(e.target.files?.[0] || null)}
                />
              </label>
            </div>
            <div className="flex justify-end gap-3 pt-2">
              <button onClick={() => setSelectedJob(null)} className="btn-secondary">Cancel</button>
              <button onClick={() => handleApply(selectedJob)} disabled={applying} className="btn-primary">
                {applying ? 'Submitting...' : 'Confirm Application'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
