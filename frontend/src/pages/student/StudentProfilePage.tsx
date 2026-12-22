import React, { useEffect, useState } from 'react';
import { api, extractErrorMessage } from '../../api/client';
import type { ProfileCompletion, StudentProfile } from '../../types';
import { ErrorAlert, LoadingSpinner, SuccessAlert } from '../../components/UI';

const BRANCH_OPTIONS = [
  'Computer Science', 'Information Technology', 'ECE', 'Electrical Engineering',
  'Mechanical Engineering', 'Civil Engineering', 'Data Science', 'Chemical Engineering',
];

export const StudentProfilePage: React.FC = () => {
  const [exists, setExists] = useState(false);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [completion, setCompletion] = useState<ProfileCompletion | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [form, setForm] = useState({
    rollNumber: '',
    phoneNumber: '',
    branch: 'Computer Science',
    graduationYear: '2026',
    cgpa: '',
    activeBacklogs: '0',
    dateOfBirth: '',
  });

  const load = async () => {
    setLoading(true);
    try {
      const [pRes, cRes] = await Promise.all([
        api.get<StudentProfile>('/api/student/profile'),
        api.get<ProfileCompletion>('/api/student/profile/completion'),
      ]);
      const p = pRes.data;
      setExists(true);
      setCompletion(cRes.data);
      setForm({
        rollNumber: p.rollNumber || '',
        phoneNumber: p.phoneNumber || '',
        branch: p.branch || '',
        graduationYear: p.graduationYear?.toString() || '',
        cgpa: p.cgpa?.toString() || '',
        activeBacklogs: p.activeBacklogs?.toString() ?? '0',
        dateOfBirth: p.dateOfBirth || '',
      });
    } catch {
      setExists(false);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);
    setSaving(true);
    const payload = {
      rollNumber: form.rollNumber.trim(),
      phoneNumber: form.phoneNumber.trim() || null,
      branch: form.branch.trim(),
      graduationYear: form.graduationYear ? Number(form.graduationYear) : null,
      cgpa: form.cgpa ? Number(form.cgpa) : null,
      activeBacklogs: form.activeBacklogs !== '' ? Number(form.activeBacklogs) : null,
      dateOfBirth: form.dateOfBirth || null,
    };
    try {
      if (exists) {
        await api.put('/api/student/profile', payload);
        setSuccess('Profile updated successfully.');
      } else {
        await api.post('/api/student/profile', payload);
        setSuccess('Profile created successfully.');
      }
      await load();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6 max-w-3xl">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Academic & Placement Profile</h1>
          <p className="text-sm text-slate-500">Keep your academic details accurate for automated eligibility checks.</p>
        </div>
        {completion && (
          <div className="rounded-xl bg-indigo-50 border border-indigo-200 px-4 py-2 text-right">
            <p className="text-xs font-semibold uppercase text-indigo-700">Completion</p>
            <p className="text-xl font-bold text-indigo-900">{completion.completionPercentage}%</p>
          </div>
        )}
      </div>

      {completion && completion.missingFields.length > 0 && (
        <div className="rounded-lg border border-amber-200 bg-amber-50 px-4 py-3 text-xs text-amber-800">
          Missing fields for 100% completion: <strong>{completion.missingFields.join(', ')}</strong>
        </div>
      )}

      <ErrorAlert message={error} onDismiss={() => setError(null)} />
      <SuccessAlert message={success} onDismiss={() => setSuccess(null)} />

      <form onSubmit={handleSubmit} className="card p-6 grid grid-cols-1 gap-4 sm:grid-cols-2">
        <div>
          <label className="label">Roll Number *</label>
          <input required className="input" value={form.rollNumber} onChange={(e) => setForm({ ...form, rollNumber: e.target.value })} placeholder="2026CS001" />
        </div>
        <div>
          <label className="label">Phone Number</label>
          <input className="input" value={form.phoneNumber} onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })} placeholder="+91-9876543210" />
        </div>
        <div>
          <label className="label">Branch *</label>
          <input required list="branches" className="input" value={form.branch} onChange={(e) => setForm({ ...form, branch: e.target.value })} />
          <datalist id="branches">
            {BRANCH_OPTIONS.map((b) => <option key={b} value={b} />)}
          </datalist>
        </div>
        <div>
          <label className="label">Graduation Year</label>
          <input type="number" min={1950} max={2100} className="input" value={form.graduationYear} onChange={(e) => setForm({ ...form, graduationYear: e.target.value })} />
        </div>
        <div>
          <label className="label">CGPA (0.00 - 10.00)</label>
          <input type="number" step="0.01" min={0} max={10} className="input" value={form.cgpa} onChange={(e) => setForm({ ...form, cgpa: e.target.value })} />
        </div>
        <div>
          <label className="label">Active Backlogs</label>
          <input type="number" min={0} className="input" value={form.activeBacklogs} onChange={(e) => setForm({ ...form, activeBacklogs: e.target.value })} />
        </div>
        <div className="sm:col-span-2">
          <label className="label">Date of Birth</label>
          <input type="date" className="input" value={form.dateOfBirth} onChange={(e) => setForm({ ...form, dateOfBirth: e.target.value })} />
        </div>
        <div className="sm:col-span-2 pt-2">
          <button type="submit" disabled={saving} className="btn-primary">
            {saving ? 'Saving...' : exists ? 'Update Profile' : 'Create Profile'}
          </button>
        </div>
      </form>
    </div>
  );
};
