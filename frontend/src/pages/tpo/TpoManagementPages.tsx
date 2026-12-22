import React, { useEffect, useState } from 'react';
import { api, extractErrorMessage } from '../../api/client';
import type {
  Announcement, Application, EligibilityCriteria, PageResponse, RecruitmentOverview, StudentProfile,
} from '../../types';
import { ErrorAlert, LoadingSpinner, StatusBadge, SuccessAlert } from '../../components/UI';

export const TpoStudentsPage: React.FC = () => {
  const [students, setStudents] = useState<StudentProfile[]>([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);

  const load = () => {
    setLoading(true);
    const qs = search.trim() ? `?search=${encodeURIComponent(search.trim())}&size=50` : '?size=50';
    api.get<PageResponse<StudentProfile>>(`/api/tpo/students${qs}`)
      .then((res) => setStudents(res.data.content))
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-900">Student Management</h1>
        <div className="flex gap-2">
          <input className="input w-64" placeholder="Search name, roll, or email..." value={search} onChange={(e) => setSearch(e.target.value)} onKeyDown={(e) => e.key === 'Enter' && load()} />
          <button onClick={load} className="btn-primary text-xs">Search</button>
        </div>
      </div>
      {loading ? <LoadingSpinner /> : (
        <div className="card p-5 overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="border-b text-left text-xs uppercase text-slate-500">
              <tr>
                <th className="pb-2 pr-3">Name</th>
                <th className="pb-2 pr-3">Roll No.</th>
                <th className="pb-2 pr-3">Branch</th>
                <th className="pb-2 pr-3">Grad Year</th>
                <th className="pb-2 pr-3">CGPA</th>
                <th className="pb-2">Backlogs</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {students.map((s) => (
                <tr key={s.studentId}>
                  <td className="py-3 pr-3 font-medium">{s.name}<div className="text-xs text-slate-400">{s.email}</div></td>
                  <td className="py-3 pr-3">{s.rollNumber}</td>
                  <td className="py-3 pr-3">{s.branch}</td>
                  <td className="py-3 pr-3">{s.graduationYear ?? '—'}</td>
                  <td className="py-3 pr-3 font-semibold">{s.cgpa ?? '—'}</td>
                  <td className="py-3">{s.activeBacklogs ?? '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};

export const TpoEligibilityPage: React.FC = () => {
  const [list, setList] = useState<EligibilityCriteria[]>([]);
  const [form, setForm] = useState({
    criteriaName: '', minimumCgpa: '6.50', maximumBacklogs: '1', eligibleBranches: 'ALL',
    graduationYear: '2026', minimumProfileCompletion: '100', description: '',
  });
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const load = () => api.get<EligibilityCriteria[]>('/api/tpo/eligibility/criteria').then((r) => setList(r.data));
  useEffect(() => { load(); }, []);

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/api/tpo/eligibility/criteria', {
        ...form,
        minimumCgpa: Number(form.minimumCgpa),
        maximumBacklogs: Number(form.maximumBacklogs),
        graduationYear: form.graduationYear ? Number(form.graduationYear) : null,
        minimumProfileCompletion: Number(form.minimumProfileCompletion),
        requireCompleteProfile: true,
        active: true,
      });
      setSuccess('Eligibility policy created.');
      setForm({ ...form, criteriaName: '', description: '' });
      load();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Eligibility Criteria Configuration</h1>
      <ErrorAlert message={error} onDismiss={() => setError(null)} />
      <SuccessAlert message={success} onDismiss={() => setSuccess(null)} />

      <form onSubmit={submit} className="card p-6 grid grid-cols-1 gap-4 sm:grid-cols-3">
        <input required className="input sm:col-span-2" placeholder="Policy Name *" value={form.criteriaName} onChange={(e) => setForm({ ...form, criteriaName: e.target.value })} />
        <input type="number" className="input" placeholder="Grad Year" value={form.graduationYear} onChange={(e) => setForm({ ...form, graduationYear: e.target.value })} />
        <input required type="number" step="0.01" className="input" placeholder="Min CGPA" value={form.minimumCgpa} onChange={(e) => setForm({ ...form, minimumCgpa: e.target.value })} />
        <input required type="number" className="input" placeholder="Max Backlogs" value={form.maximumBacklogs} onChange={(e) => setForm({ ...form, maximumBacklogs: e.target.value })} />
        <input required className="input" placeholder="Branches (ALL or CSV)" value={form.eligibleBranches} onChange={(e) => setForm({ ...form, eligibleBranches: e.target.value })} />
        <input className="input sm:col-span-2" placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
        <button type="submit" className="btn-primary">Add Policy</button>
      </form>

      <div className="space-y-3">
        {list.map((c) => (
          <div key={c.criteriaId} className="card p-5 flex items-center justify-between">
            <div>
              <h3 className="font-bold">{c.criteriaName}</h3>
              <p className="text-xs text-slate-500 mt-1">
                Min CGPA: {c.minimumCgpa} · Max Backlogs: {c.maximumBacklogs} · Branches: {c.eligibleBranches} · Profile ≥ {c.minimumProfileCompletion}%
              </p>
            </div>
            <StatusBadge status={c.active ? 'ACTIVE' : 'DEACTIVATED'} />
          </div>
        ))}
      </div>
    </div>
  );
};

export const TpoApplicationsPage: React.FC = () => {
  const [apps, setApps] = useState<Application[]>([]);
  const [status, setStatus] = useState('');
  const [loading, setLoading] = useState(true);

  const load = () => {
    setLoading(true);
    const qs = status ? `?status=${status}&size=50` : '?size=50';
    api.get<PageResponse<Application>>(`/api/tpo/applications${qs}`)
      .then((res) => setApps(res.data.content))
      .finally(() => setLoading(false));
  };
  useEffect(() => { load(); }, [status]);

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-slate-900">Application Monitoring</h1>
        <select className="input w-48" value={status} onChange={(e) => setStatus(e.target.value)}>
          <option value="">All Statuses</option>
          {['APPLIED', 'SHORTLISTED', 'ASSESSMENT', 'INTERVIEW', 'SELECTED', 'OFFERED', 'ACCEPTED', 'DECLINED', 'REJECTED'].map((s) => (
            <option key={s} value={s}>{s}</option>
          ))}
        </select>
      </div>
      {loading ? <LoadingSpinner /> : (
        <div className="card p-5 overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="border-b text-left text-xs uppercase text-slate-500">
              <tr>
                <th className="pb-2 pr-3">Student</th>
                <th className="pb-2 pr-3">Branch</th>
                <th className="pb-2 pr-3">Job</th>
                <th className="pb-2 pr-3">Company</th>
                <th className="pb-2">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {apps.map((a) => (
                <tr key={a.applicationId}>
                  <td className="py-3 pr-3 font-medium">{a.studentName}<div className="text-xs text-slate-400">{a.rollNumber}</div></td>
                  <td className="py-3 pr-3">{a.branch}</td>
                  <td className="py-3 pr-3">{a.jobTitle}</td>
                  <td className="py-3 pr-3">{a.companyName}</td>
                  <td className="py-3"><StatusBadge status={a.applicationStatus} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};

export const TpoRecruitmentPage: React.FC = () => {
  const [data, setData] = useState<RecruitmentOverview | null>(null);
  useEffect(() => { api.get<RecruitmentOverview>('/api/tpo/recruitment/overview').then((r) => setData(r.data)); }, []);
  if (!data) return <LoadingSpinner />;
  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Recruitment Monitoring</h1>
      <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <div className="card p-4"><p className="text-xs uppercase text-slate-500">Total Rounds</p><p className="text-2xl font-bold mt-1">{data.totalRounds}</p></div>
        <div className="card p-4"><p className="text-xs uppercase text-slate-500">Scheduled</p><p className="text-2xl font-bold mt-1">{data.scheduledRounds}</p></div>
        <div className="card p-4"><p className="text-xs uppercase text-slate-500">Passed</p><p className="text-2xl font-bold text-emerald-700 mt-1">{data.passedCount}</p></div>
        <div className="card p-4"><p className="text-xs uppercase text-slate-500">Shortlisted</p><p className="text-2xl font-bold text-indigo-700 mt-1">{data.shortlistedCount}</p></div>
      </div>
      <div className="space-y-3">
        {data.rounds.map((r) => (
          <div key={r.roundId} className="card p-4 flex items-center justify-between">
            <div>
              <p className="font-semibold">#{r.roundOrder} {r.roundName} — {r.companyName}</p>
              <p className="text-xs text-slate-500">{r.jobTitle} · {new Date(r.scheduledAt).toLocaleString()}</p>
            </div>
            <StatusBadge status={r.status} />
          </div>
        ))}
      </div>
    </div>
  );
};

export const TpoAnnouncementsPage: React.FC = () => {
  const [items, setItems] = useState<Announcement[]>([]);
  const [form, setForm] = useState({ title: '', message: '', targetRole: 'ALL' });
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const load = () => api.get<Announcement[]>('/api/tpo/announcements').then((r) => setItems(r.data));
  useEffect(() => { load(); }, []);

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/api/tpo/announcements', form);
      setSuccess('Announcement published and notifications delivered!');
      setForm({ title: '', message: '', targetRole: 'ALL' });
      load();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <div className="space-y-6 max-w-3xl">
      <h1 className="text-2xl font-bold text-slate-900">Campus Announcements</h1>
      <ErrorAlert message={error} onDismiss={() => setError(null)} />
      <SuccessAlert message={success} onDismiss={() => setSuccess(null)} />
      <form onSubmit={submit} className="card p-6 space-y-4">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <input required className="input sm:col-span-2" placeholder="Announcement Title *" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} />
          <select className="input" value={form.targetRole} onChange={(e) => setForm({ ...form, targetRole: e.target.value })}>
            <option value="ALL">All Users</option>
            <option value="STUDENT">Students Only</option>
            <option value="RECRUITER">Recruiters Only</option>
          </select>
        </div>
        <textarea required rows={3} className="input" placeholder="Announcement message..." value={form.message} onChange={(e) => setForm({ ...form, message: e.target.value })} />
        <button type="submit" className="btn-primary">Publish Announcement</button>
      </form>
      <div className="space-y-3">
        {items.map((a) => (
          <div key={a.announcementId} className="card p-4">
            <div className="flex items-center justify-between">
              <h3 className="font-semibold">{a.title}</h3>
              <span className="rounded bg-indigo-50 px-2 py-0.5 text-xs font-medium text-indigo-700">{a.targetRole}</span>
            </div>
            <p className="mt-1 text-sm text-slate-600">{a.message}</p>
            <p className="mt-1 text-xs text-slate-400">Posted by {a.createdByName} · {new Date(a.createdAt).toLocaleString()}</p>
          </div>
        ))}
      </div>
    </div>
  );
};
