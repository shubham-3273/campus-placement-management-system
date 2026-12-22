import React, { useEffect, useState } from 'react';
import { api, extractErrorMessage } from '../../api/client';
import type { Company } from '../../types';
import { ErrorAlert, LoadingSpinner, StatusBadge, SuccessAlert } from '../../components/UI';

export const RecruiterCompanyPage: React.FC = () => {
  const [company, setCompany] = useState<Company | null>(null);
  const [form, setForm] = useState({
    companyName: '', industry: '', description: '', website: '', location: '', companyEmail: '', contactNumber: '',
  });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  useEffect(() => {
    api.get<Company>('/api/recruiter/company')
      .then((res) => {
        const c = res.data;
        setCompany(c);
        setForm({
          companyName: c.companyName || '',
          industry: c.industry || '',
          description: c.description || '',
          website: c.website || '',
          location: c.location || '',
          companyEmail: c.companyEmail || '',
          contactNumber: c.contactNumber || '',
        });
      })
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);
    setSaving(true);
    try {
      const res = await api.put<Company>('/api/recruiter/company', form);
      setCompany(res.data);
      setSuccess('Company details updated successfully.');
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6 max-w-3xl">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-slate-900">Company Profile</h1>
        {company && <StatusBadge status={company.status} />}
      </div>
      <ErrorAlert message={error} onDismiss={() => setError(null)} />
      <SuccessAlert message={success} onDismiss={() => setSuccess(null)} />

      <form onSubmit={handleSubmit} className="card p-6 grid grid-cols-1 gap-4 sm:grid-cols-2">
        <div>
          <label className="label">Company Name *</label>
          <input required className="input" value={form.companyName} onChange={(e) => setForm({ ...form, companyName: e.target.value })} />
        </div>
        <div>
          <label className="label">Industry *</label>
          <input required className="input" value={form.industry} onChange={(e) => setForm({ ...form, industry: e.target.value })} />
        </div>
        <div>
          <label className="label">Company Email *</label>
          <input required type="email" className="input" value={form.companyEmail} onChange={(e) => setForm({ ...form, companyEmail: e.target.value })} />
        </div>
        <div>
          <label className="label">Contact Number</label>
          <input className="input" value={form.contactNumber} onChange={(e) => setForm({ ...form, contactNumber: e.target.value })} />
        </div>
        <div>
          <label className="label">Website</label>
          <input className="input" value={form.website} onChange={(e) => setForm({ ...form, website: e.target.value })} />
        </div>
        <div>
          <label className="label">Location</label>
          <input className="input" value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} />
        </div>
        <div className="sm:col-span-2">
          <label className="label">Description</label>
          <textarea rows={3} className="input" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
        </div>
        <div className="sm:col-span-2">
          <button type="submit" disabled={saving} className="btn-primary">{saving ? 'Saving...' : 'Save Changes'}</button>
        </div>
      </form>
    </div>
  );
};
