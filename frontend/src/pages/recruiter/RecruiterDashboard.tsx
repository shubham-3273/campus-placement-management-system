import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Briefcase, Building2, CheckCircle2, Clock } from 'lucide-react';
import { api } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import type { Company, Job, PageResponse } from '../../types';
import { LoadingSpinner, StatusBadge } from '../../components/UI';

export const RecruiterDashboard: React.FC = () => {
  const { user } = useAuth();
  const [company, setCompany] = useState<Company | null>(null);
  const [jobs, setJobs] = useState<Job[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.allSettled([
      api.get<Company>('/api/recruiter/company'),
      api.get<PageResponse<Job>>('/api/recruiter/jobs?size=20'),
    ]).then(([c, j]) => {
      if (c.status === 'fulfilled') setCompany(c.value.data);
      if (j.status === 'fulfilled') setJobs(j.value.data.content);
      setLoading(false);
    });
  }, []);

  if (loading) return <LoadingSpinner />;

  const approvedCount = jobs.filter((j) => j.jobStatus === 'APPROVED').length;
  const pendingCount = jobs.filter((j) => j.jobStatus === 'PENDING_APPROVAL').length;

  return (
    <div className="space-y-6">
      <div className="rounded-2xl bg-gradient-to-r from-slate-900 to-indigo-800 p-6 text-white">
        <h1 className="text-2xl font-bold">Welcome, {user?.name}</h1>
        <p className="mt-1 text-sm text-indigo-100">
          {company ? `${company.companyName} · ${company.industry}` : 'Manage your company postings and candidates'}
        </p>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div className="card p-5">
          <div className="flex items-center justify-between text-slate-500">
            <span className="text-xs font-semibold uppercase">Company Status</span>
            <Building2 className="h-5 w-5 text-indigo-600" />
          </div>
          <div className="mt-3">{company ? <StatusBadge status={company.status} /> : <span className="text-sm text-slate-500">Unassigned</span>}</div>
        </div>
        <div className="card p-5">
          <div className="flex items-center justify-between text-slate-500">
            <span className="text-xs font-semibold uppercase">Total Jobs</span>
            <Briefcase className="h-5 w-5 text-blue-600" />
          </div>
          <p className="mt-2 text-2xl font-bold">{jobs.length}</p>
        </div>
        <div className="card p-5">
          <div className="flex items-center justify-between text-slate-500">
            <span className="text-xs font-semibold uppercase">Live Approved</span>
            <CheckCircle2 className="h-5 w-5 text-emerald-600" />
          </div>
          <p className="mt-2 text-2xl font-bold">{approvedCount}</p>
        </div>
        <div className="card p-5">
          <div className="flex items-center justify-between text-slate-500">
            <span className="text-xs font-semibold uppercase">Pending Approval</span>
            <Clock className="h-5 w-5 text-amber-600" />
          </div>
          <p className="mt-2 text-2xl font-bold">{pendingCount}</p>
        </div>
      </div>

      <div className="card p-5">
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-base font-semibold">Recent Job Postings</h2>
          <Link to="/recruiter/jobs" className="text-xs font-semibold text-indigo-600 hover:underline">Manage All Jobs →</Link>
        </div>
        {jobs.length === 0 ? (
          <p className="text-sm text-slate-500">You have not created any job postings yet.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="border-b border-slate-200 text-left text-xs uppercase text-slate-500">
                <tr>
                  <th className="pb-2 pr-4">Job Title</th>
                  <th className="pb-2 pr-4">Type</th>
                  <th className="pb-2 pr-4">Package</th>
                  <th className="pb-2">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {jobs.slice(0, 5).map((j) => (
                  <tr key={j.jobId}>
                    <td className="py-3 pr-4 font-medium">{j.jobTitle}</td>
                    <td className="py-3 pr-4 text-slate-600">{j.jobType}</td>
                    <td className="py-3 pr-4">₹{Number(j.salaryPackage).toLocaleString()}</td>
                    <td className="py-3"><StatusBadge status={j.jobStatus} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};
