import React, { useEffect, useState } from 'react';
import { Plus, UserPlus } from 'lucide-react';
import { api, extractErrorMessage } from '../../api/client';
import type { Company, CompanyStatus, PageResponse } from '../../types';
import { ErrorAlert, LoadingSpinner, StatusBadge, SuccessAlert } from '../../components/UI';

export const TpoCompaniesPage: React.FC = () => {
  const [companies, setCompanies] = useState<Company[]>([]);
  const [loading, setLoading] = useState(true);
  const [showCreate, setShowCreate] = useState(false);
  const [recruiterTarget, setRecruiterTarget] = useState<Company | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [form, setForm] = useState({ companyName: '', industry: '', description: '', website: '', location: '', companyEmail: '', contactNumber: '' });
  const [recForm, setRecForm] = useState({ name: '', email: '', password: '', designation: '' });

  const load = async () => {
    setLoading(true);
    try {
      const res = await api.get<PageResponse<Company>>('/api/tpo/companies?size=50');
      setCompanies(res.data.content);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const createCompany = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/api/tpo/companies', form);
      setShowCreate(false);
      setForm({ companyName: '', industry: '', description: '', website: '', location: '', companyEmail: '', contactNumber: '' });
      setSuccess('Company created successfully.');
      await load();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const setStatus = async (id: number, status: CompanyStatus) => {
    setError(null);
    try {
      await api.patch(`/api/tpo/companies/${id}/status`, { status });
      setSuccess(`Company status updated to ${status}.`);
      await load();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const onboardRecruiter = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!recruiterTarget) return;
    setError(null);
    try {
      await api.post(`/api/tpo/companies/${recruiterTarget.companyId}/recruiters`, recForm);
      setSuccess(`Recruiter account created for ${recruiterTarget.companyName}!`);
      setRecruiterTarget(null);
      setRecForm({ name: '', email: '', password: '', designation: '' });
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-slate-900">Company & Recruiter Management</h1>
        <button onClick={() => setShowCreate(!showCreate)} className="btn-primary"><Plus className="h-4 w-4" /> Add Company</button>
      </div>
      <ErrorAlert message={error} onDismiss={() => setError(null)} />
      <SuccessAlert message={success} onDismiss={() => setSuccess(null)} />

      {showCreate && (
        <form onSubmit={createCompany} className="card p-6 grid grid-cols-1 gap-4 sm:grid-cols-2">
          <input required className="input" placeholder="Company Name *" value={form.companyName} onChange={(e) => setForm({ ...form, companyName: e.target.value })} />
          <input required className="input" placeholder="Industry *" value={form.industry} onChange={(e) => setForm({ ...form, industry: e.target.value })} />
          <input required type="email" className="input" placeholder="Company Email *" value={form.companyEmail} onChange={(e) => setForm({ ...form, companyEmail: e.target.value })} />
          <input className="input" placeholder="Location" value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} />
          <input className="input" placeholder="Website" value={form.website} onChange={(e) => setForm({ ...form, website: e.target.value })} />
          <input className="input" placeholder="Contact Number" value={form.contactNumber} onChange={(e) => setForm({ ...form, contactNumber: e.target.value })} />
          <textarea className="input sm:col-span-2" rows={2} placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          <div className="sm:col-span-2 flex gap-2">
            <button type="submit" className="btn-primary">Create Company</button>
            <button type="button" onClick={() => setShowCreate(false)} className="btn-secondary">Cancel</button>
          </div>
        </form>
      )}

      <div className="space-y-3">
        {companies.map((c) => (
          <div key={c.companyId} className="card p-5 flex flex-wrap items-center justify-between gap-4">
            <div>
              <div className="flex items-center gap-2">
                <h3 className="text-base font-bold">{c.companyName}</h3>
                <StatusBadge status={c.status} />
              </div>
              <p className="text-xs text-slate-500 mt-1">{c.industry} · {c.location || 'N/A'} · {c.companyEmail}</p>
            </div>
            <div className="flex flex-wrap gap-2">
              {c.status !== 'APPROVED' && (
                <button onClick={() => setStatus(c.companyId, 'APPROVED')} className="btn-primary text-xs">Approve</button>
              )}
              {c.status !== 'DEACTIVATED' && (
                <button onClick={() => setStatus(c.companyId, 'DEACTIVATED')} className="btn-danger text-xs">Deactivate</button>
              )}
              <button onClick={() => setRecruiterTarget(c)} className="btn-secondary text-xs">
                <UserPlus className="h-3.5 w-3.5" /> Add Recruiter
              </button>
            </div>
          </div>
        ))}
      </div>

      {recruiterTarget && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <form onSubmit={onboardRecruiter} className="w-full max-w-md rounded-2xl bg-white p-6 space-y-4 shadow-xl">
            <h2 className="text-lg font-bold">Onboard Recruiter — {recruiterTarget.companyName}</h2>
            <input required className="input" placeholder="Full Name" value={recForm.name} onChange={(e) => setRecForm({ ...recForm, name: e.target.value })} />
            <input required type="email" className="input" placeholder="Email" value={recForm.email} onChange={(e) => setRecForm({ ...recForm, email: e.target.value })} />
            <input required type="password" minLength={8} className="input" placeholder="Initial Password (min 8 chars)" value={recForm.password} onChange={(e) => setRecForm({ ...recForm, password: e.target.value })} />
            <input className="input" placeholder="Designation (e.g., Campus HR Lead)" value={recForm.designation} onChange={(e) => setRecForm({ ...recForm, designation: e.target.value })} />
            <div className="flex justify-end gap-2">
              <button type="button" onClick={() => setRecruiterTarget(null)} className="btn-secondary">Cancel</button>
              <button type="submit" className="btn-primary">Create Recruiter</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
