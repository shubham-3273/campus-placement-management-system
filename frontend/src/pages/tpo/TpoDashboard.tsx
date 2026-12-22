import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Briefcase, Building2, CheckCircle2, ClipboardList, Percent, Users } from 'lucide-react';
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { api } from '../../api/client';
import type { BranchStats, DashboardAnalytics, FunnelStage } from '../../types';
import { LoadingSpinner } from '../../components/UI';

export const TpoDashboard: React.FC = () => {
  const [metrics, setMetrics] = useState<DashboardAnalytics | null>(null);
  const [branchStats, setBranchStats] = useState<BranchStats[]>([]);
  const [funnel, setFunnel] = useState<FunnelStage[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      api.get<DashboardAnalytics>('/api/tpo/analytics/dashboard'),
      api.get<BranchStats[]>('/api/tpo/analytics/branch-wise'),
      api.get<FunnelStage[]>('/api/tpo/analytics/recruitment-funnel'),
    ])
      .then(([m, b, f]) => {
        setMetrics(m.data);
        setBranchStats(b.data);
        setFunnel(f.data);
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading || !metrics) return <LoadingSpinner />;

  const cards = [
    { label: 'Registered Students', value: metrics.totalRegisteredStudents, sub: `${metrics.totalStudentProfiles} profiles`, icon: <Users className="h-5 w-5 text-indigo-600" /> },
    { label: 'Companies', value: metrics.totalCompanies, sub: `${metrics.pendingCompanies} pending approval`, icon: <Building2 className="h-5 w-5 text-blue-600" /> },
    { label: 'Active Jobs', value: metrics.totalActiveJobs, sub: `${metrics.pendingApprovalJobs} awaiting review`, icon: <Briefcase className="h-5 w-5 text-violet-600" /> },
    { label: 'Applications', value: metrics.totalApplications, sub: `${metrics.offeredStudents} offered`, icon: <ClipboardList className="h-5 w-5 text-amber-600" /> },
    { label: 'Accepted Offers', value: metrics.acceptedOffers, sub: `${metrics.selectedStudents} selected`, icon: <CheckCircle2 className="h-5 w-5 text-emerald-600" /> },
    { label: 'Placement Rate', value: `${metrics.placementPercentage}%`, sub: 'of profiled students', icon: <Percent className="h-5 w-5 text-teal-600" /> },
  ];

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">TPO Placement Command Center</h1>
          <p className="text-sm text-slate-500">Live placement metrics, approvals, and hiring funnel insights.</p>
        </div>
        <div className="flex gap-2">
          <Link to="/tpo/companies" className="btn-secondary text-xs">Approve Companies ({metrics.pendingCompanies})</Link>
          <Link to="/tpo/jobs" className="btn-primary text-xs">Approve Jobs ({metrics.pendingApprovalJobs})</Link>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {cards.map((c) => (
          <div key={c.label} className="card p-5">
            <div className="flex items-center justify-between text-slate-500">
              <span className="text-xs font-semibold uppercase">{c.label}</span>
              {c.icon}
            </div>
            <p className="mt-2 text-3xl font-bold text-slate-900">{c.value}</p>
            <p className="mt-1 text-xs text-slate-500">{c.sub}</p>
          </div>
        ))}
      </div>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <div className="card p-5">
          <h2 className="mb-4 text-base font-semibold">Branch-Wise Placement (%)</h2>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={branchStats}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="branch" tick={{ fontSize: 11 }} />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip />
                <Bar dataKey="placementPercentage" fill="#4f46e5" radius={[6, 6, 0, 0]} name="Placed %" />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card p-5">
          <h2 className="mb-4 text-base font-semibold">Recruitment Funnel</h2>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={funnel.filter((f) => f.count > 0 || ['APPLIED', 'SHORTLISTED', 'INTERVIEW', 'OFFERED', 'ACCEPTED'].includes(f.stage))}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="stage" tick={{ fontSize: 10 }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 11 }} />
                <Tooltip />
                <Bar dataKey="count" fill="#0d9488" radius={[6, 6, 0, 0]} name="Applications" />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>
    </div>
  );
};
