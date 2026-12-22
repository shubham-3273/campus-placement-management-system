import React, { useEffect, useState } from 'react';
import { Bell, CheckCheck } from 'lucide-react';
import { api, extractErrorMessage } from '../api/client';
import type { NotificationItem, PageResponse } from '../types';
import { EmptyState, ErrorAlert, LoadingSpinner } from '../components/UI';

export const NotificationsPage: React.FC = () => {
  const [items, setItems] = useState<NotificationItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    setLoading(true);
    try {
      const res = await api.get<PageResponse<NotificationItem>>('/api/notifications?size=50');
      setItems(res.data.content);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const markRead = async (id: number) => {
    await api.patch(`/api/notifications/${id}/read`);
    setItems((prev) => prev.map((n) => (n.notificationId === id ? { ...n, isRead: true } : n)));
  };

  const markAllRead = async () => {
    await api.patch('/api/notifications/read-all');
    setItems((prev) => prev.map((n) => ({ ...n, isRead: true })));
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6 max-w-3xl">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-slate-900">Notifications</h1>
        {items.some((i) => !i.isRead) && (
          <button onClick={markAllRead} className="btn-secondary text-xs">
            <CheckCheck className="h-4 w-4" /> Mark all read
          </button>
        )}
      </div>
      <ErrorAlert message={error} onDismiss={() => setError(null)} />
      {items.length === 0 ? (
        <EmptyState title="You're all caught up!" subtitle="No notifications yet." />
      ) : (
        <div className="space-y-3">
          {items.map((n) => (
            <div
              key={n.notificationId}
              className={`card p-4 flex items-start justify-between gap-4 ${n.isRead ? 'opacity-75' : 'border-indigo-300 bg-indigo-50/30'}`}
            >
              <div className="flex gap-3">
                <Bell className={`h-5 w-5 mt-0.5 ${n.isRead ? 'text-slate-400' : 'text-indigo-600'}`} />
                <div>
                  <p className="text-sm font-semibold text-slate-900">{n.title}</p>
                  <p className="mt-0.5 text-sm text-slate-600">{n.message}</p>
                  <p className="mt-1 text-[11px] text-slate-400">
                    {n.notificationType.replace(/_/g, ' ')} · {new Date(n.createdAt).toLocaleString()}
                  </p>
                </div>
              </div>
              {!n.isRead && (
                <button onClick={() => markRead(n.notificationId)} className="text-xs font-semibold text-indigo-600 hover:underline whitespace-nowrap">
                  Mark read
                </button>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
