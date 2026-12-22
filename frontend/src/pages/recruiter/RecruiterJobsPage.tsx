import React, { useEffect, useState } from 'react';
import { Calendar, Download, Plus, Send, Users } from 'lucide-react';
import { api, extractErrorMessage } from '../../api/client';
import type {
  Application, ApplicationStatus, Job, JobType, PageResponse, RecruitmentRound, RoundResult, RoundType,
} from '../../types';
import { EmptyState, ErrorAlert, LoadingSpinner, StatusBadge, SuccessAlert } from '../../components/UI';

const STATUS_OPTIONS: ApplicationStatus[] = [
  'UNDER_REVIEW', 'SHORTLISTED', 'ASSESSMENT', 'INTERVIEW', 'SELECTED', 'OFFERED', 'REJECTED',
];

export const RecruiterJobsPage: React.FC = () => {
  const [jobs, setJobs] = useState<Job[]>([]);
  const [loading, setLoading] = useState(true);
  const [showCreate, setShowCreate] = useState(false);
  const [selectedJob, setSelectedJob] = useState<Job | null>(null);
  const [applicants, setApplicants] = useState<Application[]>([]);
  const [rounds, setRounds] = useState<RecruitmentRound[]>([]);
  const [activeTab, setActiveTab] = useState<'applicants' | 'rounds'>('applicants');
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const [jobForm, setJobForm] = useState({
    jobTitle: '', jobDescription: '', jobType: 'FULL_TIME' as JobType, jobLocation: '',
    salaryPackage: '', minimumCgpa: '7.0', maximumBacklogs: '0',
    eligibleBranches: 'Computer Science,Information Technology', graduationYear: '2026',
    applicationDeadline: '',
  });

  const [roundForm, setRoundForm] = useState({
    roundName: '', roundType: 'ONLINE_ASSESSMENT' as RoundType, description: '',
    scheduledAt: '', location: '', meetingLink: '', roundOrder: '1',
  });

  const loadJobs = async () => {
    setLoading(true);
    try {
      const res = await api.get<PageResponse<Job>>('/api/recruiter/jobs?size=50');
      setJobs(res.data.content);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadJobs(); }, []);

  const openJobWorkspace = async (job: Job) => {
    setSelectedJob(job);
    try {
      const [aRes, rRes] = await Promise.all([
        api.get<PageResponse<Application>>(`/api/recruiter/jobs/${job.jobId}/applications?size=50`),
        api.get<RecruitmentRound[]>(`/api/recruiter/jobs/${job.jobId}/rounds`),
      ]);
      setApplicants(aRes.data.content);
      setRounds(rRes.data);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleCreateJob = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);
    try {
      await api.post('/api/recruiter/jobs', {
        ...jobForm,
        salaryPackage: Number(jobForm.salaryPackage),
        minimumCgpa: Number(jobForm.minimumCgpa),
        maximumBacklogs: Number(jobForm.maximumBacklogs),
        graduationYear: Number(jobForm.graduationYear),
        applicationDeadline: jobForm.applicationDeadline.length === 16 ? `${jobForm.applicationDeadline}:00` : jobForm.applicationDeadline,
      });
      setShowCreate(false);
      setSuccess('Draft job created! Submit it for TPO approval when ready.');
      await loadJobs();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleSubmitJob = async (jobId: number) => {
    setError(null);
    setSuccess(null);
    try {
      await api.patch(`/api/recruiter/jobs/${jobId}/submit`);
      setSuccess('Job submitted for TPO approval.');
      await loadJobs();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleStatusUpdate = async (appId: number, status: ApplicationStatus) => {
    setError(null);
    try {
      await api.patch(`/api/recruiter/applications/${appId}/status`, { status });
      setSuccess(`Updated application #${appId} to ${status}.`);
      if (selectedJob) await openJobWorkspace(selectedJob);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleCreateRound = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedJob) return;
    setError(null);
    try {
      await api.post(`/api/recruiter/jobs/${selectedJob.jobId}/rounds`, {
        ...roundForm,
        roundOrder: Number(roundForm.roundOrder),
        scheduledAt: roundForm.scheduledAt.length === 16 ? `${roundForm.scheduledAt}:00` : roundForm.scheduledAt,
      });
      setRoundForm({ roundName: '', roundType: 'ONLINE_ASSESSMENT', description: '', scheduledAt: '', location: '', meetingLink: '', roundOrder: String(rounds.length + 2) });
      setSuccess('Recruitment round scheduled and applicants notified!');
      await openJobWorkspace(selectedJob);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleRecordResult = async (roundId: number, applicationId: number, result: RoundResult) => {
    setError(null);
    try {
      await api.post(`/api/recruiter/rounds/${roundId}/results`, { applicationId, result });
      setSuccess(`Recorded ${result} for application #${applicationId}.`);
      if (selectedJob) await openJobWorkspace(selectedJob);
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
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Manage Job Postings</h1>
          <p className="text-sm text-slate-500">Create jobs, review applicants, schedule rounds, and publish results.</p>
        </div>
        <button onClick={() => setShowCreate(!showCreate)} className="btn-primary">
          <Plus className="h-4 w-4" /> Create Job Posting
        </button>
      </div>

      <ErrorAlert message={error} onDismiss={() => setError(null)} />
      <SuccessAlert message={success} onDismiss={() => setSuccess(null)} />

      {showCreate && (
        <form onSubmit={handleCreateJob} className="card p-6 grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label className="label">Job Title *</label>
            <input required className="input" value={jobForm.jobTitle} onChange={(e) => setJobForm({ ...jobForm, jobTitle: e.target.value })} />
          </div>
          <div>
            <label className="label">Job Type *</label>
            <select className="input" value={jobForm.jobType} onChange={(e) => setJobForm({ ...jobForm, jobType: e.target.value as JobType })}>
              <option value="FULL_TIME">Full Time</option>
              <option value="INTERNSHIP">Internship</option>
              <option value="PPO">PPO</option>
              <option value="CONTRACT">Contract</option>
            </select>
          </div>
          <div>
            <label className="label">Location *</label>
            <input required className="input" value={jobForm.jobLocation} onChange={(e) => setJobForm({ ...jobForm, jobLocation: e.target.value })} />
          </div>
          <div>
            <label className="label">Package / Stipend (₹) *</label>
            <input required type="number" step="0.01" className="input" value={jobForm.salaryPackage} onChange={(e) => setJobForm({ ...jobForm, salaryPackage: e.target.value })} />
          </div>
          <div>
            <label className="label">Minimum CGPA *</label>
            <input required type="number" step="0.01" min={0} max={10} className="input" value={jobForm.minimumCgpa} onChange={(e) => setJobForm({ ...jobForm, minimumCgpa: e.target.value })} />
          </div>
          <div>
            <label className="label">Max Backlogs *</label>
            <input required type="number" min={0} className="input" value={jobForm.maximumBacklogs} onChange={(e) => setJobForm({ ...jobForm, maximumBacklogs: e.target.value })} />
          </div>
          <div>
            <label className="label">Eligible Branches *</label>
            <input required className="input" value={jobForm.eligibleBranches} onChange={(e) => setJobForm({ ...jobForm, eligibleBranches: e.target.value })} placeholder="ALL or comma-separated" />
          </div>
          <div>
            <label className="label">Graduation Year *</label>
            <input required type="number" className="input" value={jobForm.graduationYear} onChange={(e) => setJobForm({ ...jobForm, graduationYear: e.target.value })} />
          </div>
          <div className="sm:col-span-2">
            <label className="label">Application Deadline *</label>
            <input required type="datetime-local" className="input" value={jobForm.applicationDeadline} onChange={(e) => setJobForm({ ...jobForm, applicationDeadline: e.target.value })} />
          </div>
          <div className="sm:col-span-2">
            <label className="label">Description *</label>
            <textarea required minLength={10} rows={3} className="input" value={jobForm.jobDescription} onChange={(e) => setJobForm({ ...jobForm, jobDescription: e.target.value })} />
          </div>
          <div className="sm:col-span-2 flex gap-2">
            <button type="submit" className="btn-primary">Create Draft Job</button>
            <button type="button" onClick={() => setShowCreate(false)} className="btn-secondary">Cancel</button>
          </div>
        </form>
      )}

      {jobs.length === 0 ? (
        <EmptyState title="No jobs yet" subtitle="Click 'Create Job Posting' to add your first opening." />
      ) : (
        <div className="space-y-3">
          {jobs.map((job) => (
            <div key={job.jobId} className="card p-5 flex flex-wrap items-center justify-between gap-4">
              <div>
                <div className="flex items-center gap-2">
                  <h3 className="text-base font-bold">{job.jobTitle}</h3>
                  <StatusBadge status={job.jobStatus} />
                </div>
                <p className="text-xs text-slate-500 mt-1">
                  {job.jobLocation} · ₹{Number(job.salaryPackage).toLocaleString()} · Min CGPA {job.minimumCgpa} · Deadline {new Date(job.applicationDeadline).toLocaleDateString()}
                </p>
                {job.rejectionReason && <p className="text-xs text-rose-600 mt-1">Rejection reason: {job.rejectionReason}</p>}
              </div>
              <div className="flex gap-2">
                {(job.jobStatus === 'DRAFT' || job.jobStatus === 'REJECTED') && (
                  <button onClick={() => handleSubmitJob(job.jobId)} className="btn-primary text-xs">
                    <Send className="h-3.5 w-3.5" /> Submit for Approval
                  </button>
                )}
                <button onClick={() => openJobWorkspace(job)} className="btn-secondary text-xs">
                  <Users className="h-3.5 w-3.5" /> Applicants & Rounds
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {selectedJob && (
        <div className="card p-6 space-y-4 border-indigo-200">
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-bold">{selectedJob.jobTitle} — Workspace</h2>
            <button onClick={() => setSelectedJob(null)} className="btn-secondary text-xs">Close</button>
          </div>
          <div className="flex gap-2 border-b border-slate-200 pb-2">
            <button onClick={() => setActiveTab('applicants')} className={`px-3 py-1.5 rounded-lg text-sm font-medium ${activeTab === 'applicants' ? 'bg-indigo-600 text-white' : 'text-slate-600 hover:bg-slate-100'}`}>
              Applicants ({applicants.length})
            </button>
            <button onClick={() => setActiveTab('rounds')} className={`px-3 py-1.5 rounded-lg text-sm font-medium ${activeTab === 'rounds' ? 'bg-indigo-600 text-white' : 'text-slate-600 hover:bg-slate-100'}`}>
              <Calendar className="inline h-3.5 w-3.5 mr-1" /> Rounds ({rounds.length})
            </button>
          </div>

          {activeTab === 'applicants' && (
            applicants.length === 0 ? (
              <p className="text-sm text-slate-500">No applications received yet.</p>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-sm">
                  <thead className="border-b text-left text-xs uppercase text-slate-500">
                    <tr>
                      <th className="pb-2 pr-3">Student</th>
                      <th className="pb-2 pr-3">Roll / Branch</th>
                      <th className="pb-2 pr-3">CGPA</th>
                      <th className="pb-2 pr-3">Status</th>
                      <th className="pb-2 pr-3">Resume</th>
                      <th className="pb-2">Update Status</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y">
                    {applicants.map((a) => (
                      <tr key={a.applicationId}>
                        <td className="py-3 pr-3 font-medium">{a.studentName}<div className="text-xs text-slate-400">{a.studentEmail}</div></td>
                        <td className="py-3 pr-3 text-xs">{a.rollNumber}<div className="text-slate-500">{a.branch}</div></td>
                        <td className="py-3 pr-3">{a.cgpa}</td>
                        <td className="py-3 pr-3"><StatusBadge status={a.applicationStatus} /></td>
                        <td className="py-3 pr-3">
                          {a.hasResume ? (
                            <button onClick={() => downloadResume(a.applicationId, a.resumeOriginalName)} className="text-xs text-indigo-600 hover:underline inline-flex items-center gap-1">
                              <Download className="h-3.5 w-3.5" /> PDF
                            </button>
                          ) : <span className="text-xs text-slate-400">None</span>}
                        </td>
                        <td className="py-3">
                          <select
                            className="input text-xs py-1 w-40"
                            defaultValue=""
                            onChange={(e) => {
                              if (e.target.value) handleStatusUpdate(a.applicationId, e.target.value as ApplicationStatus);
                              e.target.value = '';
                            }}
                          >
                            <option value="">Change status...</option>
                            {STATUS_OPTIONS.map((st) => <option key={st} value={st}>{st}</option>)}
                          </select>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )
          )}

          {activeTab === 'rounds' && (
            <div className="space-y-4">
              <form onSubmit={handleCreateRound} className="rounded-lg bg-slate-50 p-4 grid grid-cols-1 gap-3 sm:grid-cols-3 border">
                <input required className="input" placeholder="Round name" value={roundForm.roundName} onChange={(e) => setRoundForm({ ...roundForm, roundName: e.target.value })} />
                <select className="input" value={roundForm.roundType} onChange={(e) => setRoundForm({ ...roundForm, roundType: e.target.value as RoundType })}>
                  <option value="ONLINE_ASSESSMENT">Online Assessment</option>
                  <option value="TECHNICAL_INTERVIEW">Technical Interview</option>
                  <option value="HR_INTERVIEW">HR Interview</option>
                  <option value="GROUP_DISCUSSION">Group Discussion</option>
                  <option value="OTHER">Other</option>
                </select>
                <input required type="datetime-local" className="input" value={roundForm.scheduledAt} onChange={(e) => setRoundForm({ ...roundForm, scheduledAt: e.target.value })} />
                <input className="input" placeholder="Meeting link / Venue" value={roundForm.meetingLink} onChange={(e) => setRoundForm({ ...roundForm, meetingLink: e.target.value })} />
                <input required type="number" min={1} className="input" placeholder="Order" value={roundForm.roundOrder} onChange={(e) => setRoundForm({ ...roundForm, roundOrder: e.target.value })} />
                <button type="submit" className="btn-primary">Schedule Round</button>
              </form>

              {rounds.map((r) => (
                <div key={r.roundId} className="rounded-lg border p-4 space-y-2">
                  <div className="flex items-center justify-between">
                    <span className="font-semibold">#{r.roundOrder} {r.roundName} ({r.roundType.replace(/_/g, ' ')})</span>
                    <StatusBadge status={r.status} />
                  </div>
                  <p className="text-xs text-slate-500">Scheduled: {new Date(r.scheduledAt).toLocaleString()}</p>
                  {applicants.length > 0 && (
                    <div className="pt-2 border-t flex flex-wrap gap-2">
                      {applicants.map((a) => (
                        <div key={a.applicationId} className="flex items-center gap-1 rounded bg-slate-100 px-2 py-1 text-xs">
                          <span>{a.studentName}:</span>
                          <select
                            className="bg-transparent font-semibold text-indigo-700 focus:outline-none"
                            defaultValue=""
                            onChange={(e) => {
                              if (e.target.value) handleRecordResult(r.roundId, a.applicationId, e.target.value as RoundResult);
                              e.target.value = '';
                            }}
                          >
                            <option value="">Record...</option>
                            <option value="PASSED">PASSED</option>
                            <option value="SHORTLISTED">SHORTLISTED</option>
                            <option value="FAILED">FAILED</option>
                            <option value="ABSENT">ABSENT</option>
                          </select>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
};
