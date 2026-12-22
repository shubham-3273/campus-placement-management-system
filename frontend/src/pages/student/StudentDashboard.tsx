import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Briefcase, Calendar, CheckCircle2, ClipboardList, UserCheck } from 'lucide-react';
import { api } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import type {
  Announcement, Application, EligibilityCheck, PageResponse, ProfileCompletion, RecruitmentRound,
} from '../../types';
import { LoadingSpinner, StatusBadge } from '../../components/UI';

export const StudentDashboard: React.FC = () => {
  const { user } = useAuth();
  const [completion, setCompletion] = useState<ProfileCompletion | null>(null);
  const [profileMissing, setProfileMissing] = useState(false);
  const [applications, setApplications] = useState<Application[]>([]);
  const [eligibility, setEligibility] = useState<EligibilityCheck[]>([]);
  const [rounds, setRounds] = useState<RecruitmentRound[]>([]);
  const [announcements, setAnnouncements] = useState<Announcement[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.allSettled([
      api.get<ProfileCompletion>('/api/student/profile/completion'),
      api.get<PageResponse<Application>>('/api/student/applications?size=5'),
      api.get<EligibilityCheck[]>('/api/student/eligibility'),
      api.get<RecruitmentRound[]>('/api/student/rounds/schedule'),
      api.get<Announcement[]>('/api/announcements'),
    ]).then(([c, a, e, r, ann]) => {
      if (c.status === 'fulfilled') setCompletion(c.value.data);
      else setProfileMissing(true);
      if (a.status === 'fulfilled') setApplications(a.value.data.content);
      if (e.status === 'fulfilled') setEligibility(e.value.data);
      if (r.status === 'fulfilled') setRounds(r.value.data);
      if (ann.status === 'fulfilled') setAnnouncements(ann.value.data.slice(0, 3));
      setLoading(false);
    });
  }, []);

  if (loading) return <LoadingSpinner />;

  const eligibleCount = eligibility.filter((e) => e.eligible).length;

  return (
    <div className="space-y-6">
      <div className="rounded-2xl bg-gradient-to-r from-indigo-600 to-violet-600 p-6 text-white shadow-sm">
        <h1 className="text-2xl font-bold">Welcome back, {user?.name}</h1>
        <p className="mt-1 text-sm text-indigo-100">
          Track your placement readiness, browse eligible opportunities, and stay ahead of interviews.
        </p>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div className="card p-5">
          <div className="flex items-center justify-between text-slate-500">
            <span className="text-xs font-semibold uppercase">Profile Completion</span>
            <UserCheck className="h-5 w-5 text-indigo-600" />
          </div>
          <p className="mt-2 text-2xl font-bold">{completion ? `${completion.completionPercentage}%` : '0%'}</p>
          <div className="mt-2 h-2 w-full rounded-full bg-slate-100">
            <div
              className="h-2 rounded-full bg-indigo-600 transition-all"
              style={{ width: `${completion?.completionPercentage || 0}%` }}
            />
          </div>
          <Link to="/student/profile" className="mt-2 inline-block text-xs font-medium text-indigo-600 hover:underline">
            {profileMissing ? 'Create your profile →' : 'Update profile →'}
          </Link>
        </div>

        <div className="card p-5">
          <div className="flex items-center justify-between text-slate-500">
            <span className="text-xs font-semibold uppercase">Eligible Jobs</span>
            <CheckCircle2 className="h-5 w-5 text-emerald-600" />
          </div>
          <p className="mt-2 text-2xl font-bold">{eligibleCount}</p>
          <p className="mt-1 text-xs text-slate-500">of {eligibility.length} approved jobs</p>
        </div>

        <div className="card p-5">
          <div className="flex items-center justify-between text-slate-500">
            <span className="text-xs font-semibold uppercase">Applications</span>
            <ClipboardList className="h-5 w-5 text-blue-600" />
          </div>
          <p className="mt-2 text-2xl font-bold">{applications.length}</p>
          <Link to="/student/applications" className="mt-1 inline-block text-xs font-medium text-indigo-600 hover:underline">
            Track status →
          </Link>
        </div>

        <div className="card p-5">
          <div className="flex items-center justify-between text-slate-500">
            <span className="text-xs font-semibold uppercase">Upcoming Rounds</span>
            <Calendar className="h-5 w-5 text-amber-600" />
          </div>
          <p className="mt-2 text-2xl font-bold">{rounds.length}</p>
          <Link to="/student/schedule" className="mt-1 inline-block text-xs font-medium text-indigo-600 hover:underline">
            View schedule →
          </Link>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <div className="card p-5">
          <div className="mb-4 flex items-center justify-between">
            <h2 className="text-base font-semibold">Recent Applications</h2>
            <Link to="/student/jobs" className="text-xs font-semibold text-indigo-600 hover:underline">Browse Jobs</Link>
          </div>
          {applications.length === 0 ? (
            <p className="text-sm text-slate-500">No applications yet. Explore approved openings to apply.</p>
          ) : (
            <div className="space-y-3">
              {applications.map((a) => (
                <div key={a.applicationId} className="flex items-center justify-between rounded-lg border border-slate-100 p-3">
                  <div>
                    <p className="text-sm font-semibold text-slate-900">{a.jobTitle}</p>
                    <p className="text-xs text-slate-500">{a.companyName}</p>
                  </div>
                  <StatusBadge status={a.applicationStatus} />
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="card p-5">
          <div className="mb-4 flex items-center justify-between">
            <h2 className="text-base font-semibold">Campus Announcements</h2>
            <Briefcase className="h-4 w-4 text-slate-400" />
          </div>
          {announcements.length === 0 ? (
            <p className="text-sm text-slate-500">No announcements posted yet.</p>
          ) : (
            <div className="space-y-3">
              {announcements.map((ann) => (
                <div key={ann.announcementId} className="rounded-lg bg-slate-50 p-3 border border-slate-100">
                  <p className="text-sm font-semibold text-slate-900">{ann.title}</p>
                  <p className="mt-1 text-xs text-slate-600">{ann.message}</p>
                  <p className="mt-1 text-[11px] text-slate-400">
                    By {ann.createdByName} · {new Date(ann.createdAt).toLocaleDateString()}
                  </p>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
