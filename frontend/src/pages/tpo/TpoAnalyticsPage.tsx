import React, { useEffect, useState } from 'react';
import { Bar, BarChart, CartesianGrid, Legend, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { api } from '../../api/client';
import type { BranchStats, CompanyStats, JobStats } from '../../types';
import { LoadingSpinner, StatusBadge } from '../../components/UI';

export const TpoAnalyticsPage: React.FC = () => {
  const [branches, setBranches] = useState<BranchStats[]>([]);
  const [companies, setCompanies] = useState<CompanyStats[]>([]);
  const [jobs, setJobs] = useState<JobStats[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      api.get<BranchStats[]>('/api/tpo/analytics/branch-wise'),
      api.get<CompanyStats[]>('/api/tpo/analytics/company-wise'),
      api.get<JobStats[]>('/api/tpo/analytics/job-statistics'),
    ])
      .then(([b, c, j]) => {
        setBranches(b.data);
        setCompanies(c.data);
        setJobs(j.data);
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Placement Analytics & Reports</h1>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <div className="card p-5">
          <h2 className="mb-3 text-base font-semibold">Students vs Placed by Branch</h2>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={branches}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="branch" tick={{ fontSize: 11 }} />
                <YAxis allowDecimals={false} />
                <Tooltip />
                <Legend />
                <Bar dataKey="totalStudents" fill="#94a3b8" name="Total Students" radius={[4, 4, 0, 0]} />
                <Bar dataKey="placedStudents" fill="#4f46e5" name="Placed" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card p-5">
          <h2 className="mb-3 text-base font-semibold">Company-Wise Hiring Activity</h2>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={companies}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="companyName" tick={{ fontSize: 11 }} />
                <YAxis allowDecimals={false} />
                <Tooltip />
                <Legend />
                <Bar dataKey="totalApplications" fill="#3b82f6" name="Applications" radius={[4, 4, 0, 0]} />
                <Bar dataKey="offeredCount" fill="#10b981" name="Offered" radius={[4, 4, 0, 0]} />
                <Bar dataKey="acceptedCount" fill="#0f766e" name="Accepted" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <div className="card p-5">
        <h2 className="mb-4 text-base font-semibold">Job-Wise Statistics</h2>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="border-b text-left text-xs uppercase text-slate-500">
              <tr>
                <th className="pb-2 pr-3">Job</th>
                <th className="pb-2 pr-3">Company</th>
                <th className="pb-2 pr-3">Package</th>
                <th className="pb-2 pr-3">Status</th>
                <th className="pb-2 pr-3">Applications</th>
                <th className="pb-2 pr-3">Shortlisted</th>
                <th className="pb-2">Selected / Offered</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {jobs.map((j) => (
                <tr key={j.jobId}>
                  <td className="py-3 pr-3 font-medium">{j.jobTitle}</td>
                  <td className="py-3 pr-3">{j.companyName}</td>
                  <td className="py-3 pr-3">₹{Number(j.salaryPackage).toLocaleString()}</td>
                  <td className="py-3 pr-3"><StatusBadge status={j.jobStatus} /></td>
                  <td className="py-3 pr-3">{j.totalApplications}</td>
                  <td className="py-3 pr-3">{j.shortlistedCount}</td>
                  <td className="py-3 font-semibold text-emerald-700">{j.selectedOrOfferedCount}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
