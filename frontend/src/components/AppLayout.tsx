import React, { useEffect, useState } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  BarChart3, Bell, Briefcase, Building2, Calendar, CheckSquare,
  ClipboardList, GraduationCap, LayoutDashboard, LogOut, Megaphone,
  Menu, ShieldCheck, User, Users, X,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { api } from '../api/client';

interface NavItem {
  label: string;
  to: string;
  icon: React.ReactNode;
}

export const AppLayout: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);

  useEffect(() => {
    if (!user) return;
    api.get<{ unreadCount: number }>('/api/notifications/unread-count')
      .then((res) => setUnreadCount(res.data.unreadCount))
      .catch(() => setUnreadCount(0));
  }, [user]);

  const navItems: NavItem[] = (() => {
    if (user?.role === 'STUDENT') {
      return [
        { label: 'Dashboard', to: '/student', icon: <LayoutDashboard className="h-4 w-4" /> },
        { label: 'My Profile', to: '/student/profile', icon: <User className="h-4 w-4" /> },
        { label: 'Browse Jobs', to: '/student/jobs', icon: <Briefcase className="h-4 w-4" /> },
        { label: 'My Applications', to: '/student/applications', icon: <ClipboardList className="h-4 w-4" /> },
        { label: 'Schedule', to: '/student/schedule', icon: <Calendar className="h-4 w-4" /> },
        { label: 'Notifications', to: '/notifications', icon: <Bell className="h-4 w-4" /> },
      ];
    }
    if (user?.role === 'RECRUITER') {
      return [
        { label: 'Dashboard', to: '/recruiter', icon: <LayoutDashboard className="h-4 w-4" /> },
        { label: 'Company Profile', to: '/recruiter/company', icon: <Building2 className="h-4 w-4" /> },
        { label: 'Manage Jobs', to: '/recruiter/jobs', icon: <Briefcase className="h-4 w-4" /> },
        { label: 'Notifications', to: '/notifications', icon: <Bell className="h-4 w-4" /> },
      ];
    }
    return [
      { label: 'Dashboard', to: '/tpo', icon: <LayoutDashboard className="h-4 w-4" /> },
      { label: 'Analytics', to: '/tpo/analytics', icon: <BarChart3 className="h-4 w-4" /> },
      { label: 'Students', to: '/tpo/students', icon: <Users className="h-4 w-4" /> },
      { label: 'Companies', to: '/tpo/companies', icon: <Building2 className="h-4 w-4" /> },
      { label: 'Jobs & Approvals', to: '/tpo/jobs', icon: <Briefcase className="h-4 w-4" /> },
      { label: 'Eligibility Rules', to: '/tpo/eligibility', icon: <ShieldCheck className="h-4 w-4" /> },
      { label: 'Applications', to: '/tpo/applications', icon: <CheckSquare className="h-4 w-4" /> },
      { label: 'Recruitment', to: '/tpo/recruitment', icon: <Calendar className="h-4 w-4" /> },
      { label: 'Announcements', to: '/tpo/announcements', icon: <Megaphone className="h-4 w-4" /> },
      { label: 'Notifications', to: '/notifications', icon: <Bell className="h-4 w-4" /> },
    ];
  })();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="flex min-h-screen bg-slate-50">
      {/* Mobile overlay */}
      {sidebarOpen && (
        <div
          className="fixed inset-0 z-20 bg-slate-900/40 lg:hidden"
          onClick={() => setSidebarOpen(false)}
        />
      )}

      {/* Sidebar */}
      <aside
        className={`fixed inset-y-0 left-0 z-30 flex w-64 flex-col bg-slate-900 text-slate-100 transition-transform lg:static lg:translate-x-0 ${
          sidebarOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="flex h-16 items-center justify-between border-b border-slate-800 px-5">
          <Link to="/" className="flex items-center gap-2.5 font-semibold tracking-tight">
            <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-indigo-600">
              <GraduationCap className="h-5 w-5 text-white" />
            </div>
            <div className="leading-tight">
              <div className="text-sm font-bold text-white">PlacePro Portal</div>
              <div className="text-[11px] text-slate-400">Campus Placement Cell</div>
            </div>
          </Link>
          <button onClick={() => setSidebarOpen(false)} className="lg:hidden text-slate-400 hover:text-white">
            <X className="h-5 w-5" />
          </button>
        </div>

        <nav className="flex-1 overflow-y-auto px-3 py-4 space-y-1">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.to === '/student' || item.to === '/recruiter' || item.to === '/tpo'}
              onClick={() => setSidebarOpen(false)}
              className={({ isActive }) =>
                `flex items-center justify-between rounded-lg px-3 py-2.5 text-sm font-medium transition ${
                  isActive
                    ? 'bg-indigo-600 text-white'
                    : 'text-slate-300 hover:bg-slate-800 hover:text-white'
                }`
              }
            >
              <span className="flex items-center gap-3">
                {item.icon}
                {item.label}
              </span>
              {item.to === '/notifications' && unreadCount > 0 && (
                <span className="rounded-full bg-rose-500 px-2 py-0.5 text-[10px] font-bold text-white">
                  {unreadCount}
                </span>
              )}
            </NavLink>
          ))}
        </nav>

        <div className="border-t border-slate-800 p-4">
          <div className="mb-3 rounded-lg bg-slate-800/70 p-3">
            <p className="truncate text-sm font-semibold text-white">{user?.name}</p>
            <p className="truncate text-xs text-slate-400">{user?.email}</p>
            <span className="mt-1.5 inline-block rounded bg-indigo-500/20 px-2 py-0.5 text-[10px] font-semibold uppercase text-indigo-300">
              {user?.role}
            </span>
          </div>
          <button
            onClick={handleLogout}
            className="flex w-full items-center justify-center gap-2 rounded-lg border border-slate-700 px-3 py-2 text-sm text-slate-300 hover:bg-slate-800 hover:text-white transition"
          >
            <LogOut className="h-4 w-4" />
            Sign out
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <div className="flex flex-1 flex-col min-w-0">
        <header className="sticky top-0 z-10 flex h-16 items-center justify-between border-b border-slate-200 bg-white px-4 lg:px-8">
          <div className="flex items-center gap-3">
            <button
              onClick={() => setSidebarOpen(true)}
              className="rounded-lg p-2 text-slate-600 hover:bg-slate-100 lg:hidden"
            >
              <Menu className="h-5 w-5" />
            </button>
            <span className="text-sm font-medium text-slate-500">
              University Placement Management System
            </span>
          </div>
          <Link to="/notifications" className="relative rounded-lg p-2 text-slate-600 hover:bg-slate-100">
            <Bell className="h-5 w-5" />
            {unreadCount > 0 && (
              <span className="absolute right-1.5 top-1.5 h-2 w-2 rounded-full bg-rose-500" />
            )}
          </Link>
        </header>

        <main className="flex-1 p-4 lg:p-8 max-w-7xl w-full mx-auto">
          <Outlet />
        </main>
      </div>
    </div>
  );
};
