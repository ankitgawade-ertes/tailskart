import React, { useEffect, useState } from 'react';
import {
  LayoutDashboard, Package, Box, FolderTree, ShoppingBag,
  Users, Ticket, Star, Settings as SettingsIcon, Plus, Trash2, RefreshCw, LogOut,
  Bell, CheckCircle2, AlertCircle, Info, X, TrendingUp, CreditCard, Calendar, ArrowUpRight
} from 'lucide-react';
import { api, formatINR } from './api';
import AdminLogin from './AdminLogin';

const NAV = [
  { id: 'dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { id: 'products', label: 'Products', icon: Package },
  { id: 'inventory', label: 'Inventory', icon: Box },
  { id: 'categories', label: 'Categories', icon: FolderTree },
  { id: 'orders', label: 'Orders', icon: ShoppingBag },
  { id: 'track-order', label: 'Track your order', icon: RefreshCw },
  { id: 'customers', label: 'Customers', icon: Users },
  { id: 'coupons', label: 'Coupons', icon: Ticket },
  { id: 'reviews', label: 'Reviews', icon: Star },
  { id: 'messages', label: 'Contact Inquiries', icon: Users },
  { id: 'settings', label: 'Settings', icon: SettingsIcon },
];

const stickyHeader = {
  position: 'sticky',
  top: 0,
  background: '#f8fafc',
  zIndex: 20,
  padding: '10px 0 14px 0',
  marginBottom: 12,
  borderBottom: '1px solid #e2e8f0',
};

const cardStyle = {
  background: '#fff',
  borderRadius: 16,
  padding: 20,
  boxShadow: '0 1px 3px rgba(15,23,42,0.08)',
  border: '1px solid #e2e8f0',
};

const btnPrimary = {
  background: '#2438C8',
  color: '#fff',
  border: 'none',
  borderRadius: 10,
  padding: '8px 16px',
  fontWeight: 600,
  cursor: 'pointer',
  display: 'inline-flex',
  alignItems: 'center',
  gap: 6,
};

const inputStyle = {
  width: '100%',
  padding: '8px 12px',
  borderRadius: 10,
  border: '1px solid #cbd5e1',
  fontSize: 14,
  boxSizing: 'border-box',
};

function Pagination({ total, page, pageSize = 10, onPage }) {
  const pages = Math.max(1, Math.ceil(total / pageSize));
  if (total <= pageSize) return null;
  return (
    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: 14, fontSize: 13, color: '#64748b' }}>
      <span>Showing {Math.min((page - 1) * pageSize + 1, total)}–{Math.min(page * pageSize, total)} of {total}</span>
      <div style={{ display: 'flex', gap: 6 }}>
        <button type="button" disabled={page <= 1} onClick={() => onPage(page - 1)} style={{ padding: '4px 10px', borderRadius: 6, border: '1px solid #cbd5e1', background: '#fff', cursor: page <= 1 ? 'not-allowed' : 'pointer', opacity: page <= 1 ? 0.5 : 1 }}>Prev</button>
        <span style={{ padding: '4px 8px' }}>Page {page} / {pages}</span>
        <button type="button" disabled={page >= pages} onClick={() => onPage(page + 1)} style={{ padding: '4px 10px', borderRadius: 6, border: '1px solid #cbd5e1', background: '#fff', cursor: page >= pages ? 'not-allowed' : 'pointer', opacity: page >= pages ? 0.5 : 1 }}>Next</button>
      </div>
    </div>
  );
}

function downloadCsv(filename, rows) {
  const csv = rows.map((r) => r.map((c) => `"${String(c ?? '').replace(/"/g, '""')}"`).join(',')).join('\n');
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  a.click();
  URL.revokeObjectURL(url);
}

export default function App() {
  const [tab, setTab] = useState('dashboard');
  const [authed, setAuthed] = useState(() => localStorage.getItem('tk_admin_logged_in') === '1');
  const [adminUser, setAdminUser] = useState(() => {
    try {
      const raw = localStorage.getItem('tk_admin_user');
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  });
  const [toasts, setToasts] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [showNotifs, setShowNotifs] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);

  const notify = (msg, type, targetTab) => {
    const text = String(msg || '');
    const inferredType = type || (/^(failed|error|cannot|invalid)/i.test(text) ? 'error' : 'success');
    const id = `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`;
    const time = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
    const section = targetTab || tab;
    setToasts((prev) => [...prev, { id, msg: text, type: inferredType }]);
    setNotifications((prev) => [{ id, msg: text, type: inferredType, time, tab: section }, ...prev].slice(0, 30));
    setUnreadCount((c) => c + 1);
    setTimeout(() => {
      setToasts((prev) => prev.filter((t) => t.id !== id));
    }, 3500);
  };

  if (!authed) {
    return (
      <AdminLogin
        onSuccess={(admin) => {
          if (admin) {
            localStorage.setItem('tk_admin_user', JSON.stringify(admin));
            setAdminUser(admin);
            if (admin.role !== 'SUPER_ADMIN' && Array.isArray(admin.permissions) && admin.permissions.length > 0 && !admin.permissions.includes(tab)) {
              setTab(admin.permissions[0]);
            }
          }
          setAuthed(true);
          notify('Signed in to Admin Portal', 'info');
        }}
      />
    );
  }

  const logout = () => {
    api('/auth/logout', { method: 'POST' }).catch(() => { });
    localStorage.removeItem('tk_admin_logged_in');
    localStorage.removeItem('tk_admin_user');
    setAdminUser(null);
    setAuthed(false);
  };

  const visibleNav =
    adminUser && adminUser.role !== 'SUPER_ADMIN' && Array.isArray(adminUser.permissions)
      ? NAV.filter((item) => adminUser.permissions.includes(item.id))
      : NAV;

  return (
    <div style={{ display: 'flex', minHeight: '100vh' }}>
      <aside style={{ width: 240, background: '#172554', color: '#fff', padding: 20, display: 'flex', flexDirection: 'column', gap: 6, position: 'sticky', top: 0, height: '100vh', overflowY: 'auto', flexShrink: 0 }}>
        <div style={{ fontSize: 22, fontWeight: 800, letterSpacing: '-0.02em', marginBottom: 4 }}>tailskart</div>
        <div style={{ fontSize: 12, color: '#93c5fd', marginBottom: 20 }}>Admin Portal · {adminUser?.email || 'admin@gmail.com'}</div>
        {visibleNav.map((item) => {
          const Icon = item.icon;
          const active = tab === item.id;
          return (
            <button
              key={item.id}
              onClick={() => setTab(item.id)}
              style={{
                display: 'flex',
                alignItems: 'center',
                gap: 10,
                padding: '10px 12px',
                borderRadius: 10,
                border: 'none',
                cursor: 'pointer',
                textAlign: 'left',
                fontWeight: active ? 600 : 500,
                background: active ? '#2438C8' : 'transparent',
                color: active ? '#fff' : '#cbd5e1',
              }}
            >
              <Icon size={18} />
              {item.label}
            </button>
          );
        })}
        <button
          onClick={logout}
          style={{
            marginTop: 'auto',
            display: 'flex',
            alignItems: 'center',
            gap: 10,
            padding: '10px 12px',
            borderRadius: 10,
            border: 'none',
            cursor: 'pointer',
            background: 'rgba(255,255,255,0.08)',
            color: '#fca5a5',
            fontWeight: 600,
          }}
        >
          <LogOut size={18} />
          Logout
        </button>
      </aside>

      <main style={{ flex: 1, padding: '28px 76px 28px 28px', maxWidth: 1280, position: 'relative' }}>
        {/* Notification Bell & Dropdown (top-right, aligned with header action buttons) */}
        <div style={{ position: 'fixed', top: 38, right: 20, zIndex: 9990 }}>
          <button
            type="button"
            onClick={() => { setShowNotifs((s) => !s); setUnreadCount(0); }}
            title="Notifications"
            style={{
              position: 'relative',
              background: '#fff',
              border: '1px solid #cbd5e1',
              borderRadius: 10,
              width: 36,
              height: 36,
              padding: 0,
              cursor: 'pointer',
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
              boxShadow: '0 2px 6px rgba(15,23,42,0.08)',
              color: '#0f172a',
            }}
          >
            <Bell size={18} />
            {unreadCount > 0 && (
              <span style={{
                position: 'absolute',
                top: -6,
                right: -6,
                background: '#dc2626',
                color: '#fff',
                fontSize: 10,
                fontWeight: 700,
                borderRadius: 999,
                minWidth: 18,
                height: 18,
                display: 'inline-flex',
                alignItems: 'center',
                justifyContent: 'center',
                padding: '0 4px',
              }}>
                {unreadCount > 9 ? '9+' : unreadCount}
              </span>
            )}
          </button>

          {showNotifs && (
            <>
              <div onClick={() => setShowNotifs(false)} style={{ position: 'fixed', inset: 0, zIndex: 9989 }} />
              <div style={{
                position: 'absolute',
                top: 44,
                right: 0,
                width: 320,
                maxHeight: 400,
                overflowY: 'auto',
                background: '#fff',
                border: '1px solid #e2e8f0',
                borderRadius: 14,
                boxShadow: '0 10px 25px rgba(15,23,42,0.18)',
                padding: 12,
                zIndex: 9990,
              }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 10, paddingBottom: 8, borderBottom: '1px solid #e2e8f0' }}>
                  <span style={{ fontWeight: 700, fontSize: 14, color: '#0f172a' }}>Notifications ({notifications.length})</span>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                    {notifications.length > 0 && (
                      <button
                        type="button"
                        onClick={() => setNotifications([])}
                        style={{ background: 'none', border: 'none', color: '#2438C8', fontSize: 12, fontWeight: 600, cursor: 'pointer' }}
                      >
                        Clear all
                      </button>
                    )}
                    <button
                      type="button"
                      onClick={() => setShowNotifs(false)}
                      style={{ background: 'none', border: 'none', color: '#64748b', cursor: 'pointer', padding: 0, display: 'flex' }}
                    >
                      <X size={15} />
                    </button>
                  </div>
                </div>
                {notifications.length === 0 ? (
                  <div style={{ fontSize: 13, color: '#64748b', textAlign: 'center', padding: '18px 0' }}>
                    No recent operations yet.
                  </div>
                ) : (
                  <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                    {notifications.map((n) => {
                      const navLabel = NAV.find((item) => item.id === n.tab)?.label;
                      return (
                        <div
                          key={n.id}
                          onClick={() => {
                            if (n.tab && visibleNav.some((item) => item.id === n.tab)) setTab(n.tab);
                            setShowNotifs(false);
                          }}
                          style={{
                            display: 'flex',
                            alignItems: 'flex-start',
                            gap: 8,
                            padding: '8px 10px',
                            borderRadius: 10,
                            background: n.type === 'error' ? '#fef2f2' : n.type === 'info' ? '#eff6ff' : '#f0fdf4',
                            border: `1px solid ${n.type === 'error' ? '#fecaca' : n.type === 'info' ? '#bfdbfe' : '#bbf7d0'}`,
                            fontSize: 12,
                            cursor: 'pointer',
                          }}
                        >
                          {n.type === 'error' ? <AlertCircle size={15} color="#dc2626" style={{ flexShrink: 0, marginTop: 1 }} /> :
                            n.type === 'info' ? <Info size={15} color="#2563eb" style={{ flexShrink: 0, marginTop: 1 }} /> :
                              <CheckCircle2 size={15} color="#16a34a" style={{ flexShrink: 0, marginTop: 1 }} />}
                          <div style={{ flex: 1 }}>
                            <div style={{ color: '#0f172a', fontWeight: 500 }}>{n.msg}</div>
                            <div style={{ color: '#64748b', fontSize: 11, marginTop: 2 }}>
                              {n.time}{navLabel ? ` · ${navLabel}` : ''}
                            </div>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                )}
              </div>
            </>
          )}
        </div>

        {/* Floating Toast Stack */}
        {toasts.length > 0 && (
          <div style={{ position: 'fixed', bottom: 20, right: 24, display: 'flex', flexDirection: 'column', gap: 8, zIndex: 9999 }}>
            {toasts.map((t) => (
              <div key={t.id} style={{
                display: 'flex',
                alignItems: 'center',
                gap: 10,
                background: t.type === 'error' ? '#991b1b' : t.type === 'info' ? '#1e3a8a' : '#0f172a',
                color: '#fff',
                padding: '10px 14px',
                borderRadius: 10,
                boxShadow: '0 8px 20px rgba(15,23,42,0.2)',
                fontSize: 13,
                fontWeight: 500,
                minWidth: 240,
                maxWidth: 380,
              }}>
                {t.type === 'error' ? <AlertCircle size={16} color="#fca5a5" /> :
                  t.type === 'info' ? <Info size={16} color="#93c5fd" /> :
                    <CheckCircle2 size={16} color="#4ade80" />}
                <span style={{ flex: 1 }}>{t.msg}</span>
                <button
                  type="button"
                  onClick={() => setToasts((prev) => prev.filter((x) => x.id !== t.id))}
                  style={{ background: 'none', border: 'none', color: '#cbd5e1', cursor: 'pointer', padding: 0, display: 'flex' }}
                >
                  <X size={14} />
                </button>
              </div>
            ))}
          </div>
        )}
        {tab === 'dashboard' && <DashboardView onNav={setTab} />}
        {tab === 'products' && <ProductsView notify={notify} />}
        {tab === 'inventory' && <InventoryView notify={notify} />}
        {tab === 'categories' && <CategoriesView notify={notify} />}
        {tab === 'orders' && <OrdersView notify={notify} />}
        {tab === 'track-order' && <TrackOrderView notify={notify} />}
        {tab === 'customers' && <CustomersView notify={notify} />}
        {tab === 'coupons' && <CouponsView notify={notify} />}
        {tab === 'reviews' && <ReviewsView notify={notify} />}
        {tab === 'messages' && <MessagesView notify={notify} />}
        {tab === 'settings' && <SettingsView notify={notify} />}
      </main>
    </div>
  );
}

const STATUS_COLORS = {
  PLACED: '#3b82f6',
  PACKED: '#f59e0b',
  SHIPPED: '#8b5cf6',
  OUT_FOR_DELIVERY: '#06b6d4',
  DELIVERED: '#10b981',
  CANCELLED: '#f43f5e',
};

const PALETTE = ['#4f46e5', '#10b981', '#f59e0b', '#ec4899', '#06b6d4', '#8b5cf6', '#f97316', '#14b8a6'];

function buildTimeSeries(orders, mode, customStart, customEnd) {
  if (mode === 'daily') {
    const start = new Date();
    start.setDate(start.getDate() - 13);
    return Array.from({ length: 14 }, (_, i) => {
      const d = new Date(start);
      d.setDate(start.getDate() + i);
      const key = d.toISOString().slice(0, 10);
      const matched = orders.filter((o) => (o.createdAt || '').slice(0, 10) === key);
      return {
        label: d.toLocaleDateString('en-IN', { day: 'numeric', month: 'short' }),
        rev: matched.reduce((s, o) => s + (o.total || 0), 0),
        count: matched.length,
      };
    });
  }
  if (mode === 'monthly') {
    const now = new Date();
    return Array.from({ length: 12 }, (_, i) => {
      const d = new Date(now.getFullYear(), now.getMonth() - (11 - i), 1);
      const key = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
      const matched = orders.filter((o) => (o.createdAt || '').startsWith(key));
      return {
        label: d.toLocaleDateString('en-IN', { month: 'short' }),
        rev: matched.reduce((s, o) => s + (o.total || 0), 0),
        count: matched.length,
      };
    });
  }
  if (mode === 'quarterly') {
    const year = new Date().getFullYear();
    return [1, 2, 3, 4].map((q) => {
      const matched = orders.filter((o) => {
        if (!o.createdAt) return false;
        const d = new Date(o.createdAt);
        return d.getFullYear() === year && Math.floor(d.getMonth() / 3) + 1 === q;
      });
      return {
        label: `Q${q} ${year}`,
        rev: matched.reduce((s, o) => s + (o.total || 0), 0),
        count: matched.length,
      };
    });
  }
  // custom range
  const sDate = customStart ? new Date(customStart) : new Date(Date.now() - 29 * 86400000);
  const eDate = customEnd ? new Date(customEnd) : new Date();
  const days = Math.max(1, Math.min(31, Math.round((eDate - sDate) / 86400000) + 1));
  return Array.from({ length: days }, (_, i) => {
    const d = new Date(sDate);
    d.setDate(sDate.getDate() + i);
    const key = d.toISOString().slice(0, 10);
    const matched = orders.filter((o) => (o.createdAt || '').slice(0, 10) === key);
    return {
      label: d.toLocaleDateString('en-IN', { day: 'numeric', month: 'short' }),
      rev: matched.reduce((s, o) => s + (o.total || 0), 0),
      count: matched.length,
    };
  });
}

function AnimatedNumber({ value, format = (n) => Math.round(n).toLocaleString('en-IN'), duration = 550 }) {
  const [display, setDisplay] = useState(value);
  const prevRef = React.useRef(value);

  useEffect(() => {
    const start = prevRef.current;
    const end = Number(value) || 0;
    if (start === end) return;
    let rafId = 0;
    const startTime = performance.now();
    const tick = (now) => {
      const progress = Math.min(1, (now - startTime) / duration);
      const eased = 1 - Math.pow(1 - progress, 3);
      setDisplay(start + (end - start) * eased);
      if (progress < 1) {
        rafId = requestAnimationFrame(tick);
      } else {
        prevRef.current = end;
        setDisplay(end);
      }
    };
    rafId = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(rafId);
  }, [value, duration]);

  return <>{format(display)}</>;
}

function DashboardView({ onNav }) {
  const [data, setData] = useState({ products: [], orders: [], customers: 0, reviews: 0 });
  const [filterMode, setFilterMode] = useState('monthly');
  const [isFiltering, setIsFiltering] = useState(false);
  const [customStart, setCustomStart] = useState(() => {
    const d = new Date();
    d.setDate(d.getDate() - 14);
    return d.toISOString().slice(0, 10);
  });
  const [customEnd, setCustomEnd] = useState(() => new Date().toISOString().slice(0, 10));

  const handleFilterChange = (nextMode) => {
    if (nextMode === filterMode) return;
    setIsFiltering(true);
    setTimeout(() => {
      setFilterMode(nextMode);
      setTimeout(() => setIsFiltering(false), 60);
    }, 260);
  };

  useEffect(() => {
    Promise.all([
      api('/products').catch(() => ({ items: [] })),
      api('/orders').catch(() => ({ orders: [] })),
      api('/customers').catch(() => ({ total: 0 })),
      api('/reviews').catch(() => ({ reviews: [] })),
    ]).then(([p, o, c, r]) => {
      setData({
        products: p.items || p.products || [],
        orders: o.orders || o.items || [],
        customers: c.total ?? (c.customers?.length || 0),
        reviews: r.reviews?.length || 0,
      });
    });
  }, []);

  const filteredOrders = data.orders.filter((o) => {
    if (!o.createdAt) return true;
    const t = new Date(o.createdAt).getTime();
    const now = Date.now();
    if (filterMode === 'daily') return t >= now - 14 * 86400000;
    if (filterMode === 'monthly') return t >= now - 365 * 86400000;
    if (filterMode === 'quarterly') return new Date(o.createdAt).getFullYear() === new Date().getFullYear();
    const s = customStart ? new Date(`${customStart}T00:00:00`).getTime() : 0;
    const e = customEnd ? new Date(`${customEnd}T23:59:59`).getTime() : Infinity;
    return t >= s && t <= e;
  });

  const totalRevenue = filteredOrders.reduce((s, o) => s + (o.total || 0), 0);
  const avgOrderValue = filteredOrders.length ? Math.round(totalRevenue / filteredOrders.length) : 0;
  const series = buildTimeSeries(filteredOrders, filterMode, customStart, customEnd);
  const maxRev = Math.max(1, ...series.map((d) => d.rev));
  const maxCount = Math.max(1, ...series.map((d) => d.count));

  const statusCounts = Object.keys(STATUS_COLORS).map((st) => ({
    status: st,
    count: filteredOrders.filter((o) => o.status === st).length,
    color: STATUS_COLORS[st],
  }));
  const totalStatusCount = Math.max(1, statusCounts.reduce((s, x) => s + x.count, 0));

  // Donut chart segments
  let cumulative = 0;
  const donutSegments = statusCounts.map((s) => {
    const pct = (s.count / totalStatusCount) * 100;
    const seg = { ...s, pct, offset: cumulative };
    cumulative += pct;
    return seg;
  });

  // Payment method / breakdown bar chart
  const paymentMap = {};
  for (const o of filteredOrders) {
    const key = o.paymentMethod || o.paymentStatus || 'ONLINE';
    paymentMap[key] = (paymentMap[key] || 0) + (o.total || 0);
  }
  const paymentRows = Object.entries(paymentMap).map(([label, amount], idx) => ({
    label,
    amount,
    color: PALETTE[idx % PALETTE.length],
  }));
  const maxPayment = Math.max(1, ...paymentRows.map((r) => r.amount));

  // SVG line/area chart points for order volume
  const svgW = 520;
  const svgH = 140;
  const padX = 24;
  const padY = 16;
  const points = series.map((d, i) => {
    const x = series.length === 1 ? svgW / 2 : padX + (i / (series.length - 1)) * (svgW - padX * 2);
    const y = svgH - padY - (d.count / maxCount) * (svgH - padY * 2);
    return { x, y, ...d };
  });
  const linePath = points.map((p, i) => `${i === 0 ? 'M' : 'L'} ${p.x} ${p.y}`).join(' ');
  const areaPath = points.length
    ? `${linePath} L ${points[points.length - 1].x} ${svgH - padY} L ${points[0].x} ${svgH - padY} Z`
    : '';

  const lowStock = data.products.flatMap((p) =>
    (p.variants || []).filter((v) => (v.stock ?? 0) <= 5).map((v) => ({ name: p.name, label: v.label, stock: v.stock ?? 0 }))
  ).slice(0, 6);

  const kpis = [
    { label: 'Total Revenue', val: totalRevenue, isCurrency: true, target: 'orders', icon: TrendingUp },
    { label: 'Orders', val: filteredOrders.length, target: 'orders', icon: ShoppingBag },
    { label: 'Avg Order Value', val: avgOrderValue, isCurrency: true, target: 'orders', icon: CreditCard },
    { label: 'Products', val: data.products.length, target: 'products', icon: Package },
    { label: 'Customers', val: data.customers, target: 'customers', icon: Users },
    { label: 'Reviews', val: data.reviews, target: 'reviews', icon: Star },
  ];

  const filterModes = [
    { id: 'daily', label: 'Daily' },
    { id: 'monthly', label: 'Monthly' },
    { id: 'quarterly', label: 'Quarterly' },
    { id: 'custom', label: 'Custom' },
  ];

  const proCard = {
    background: '#fff',
    borderRadius: 18,
    padding: 22,
    border: '1px solid #e2e8f0',
    boxShadow: '0 4px 20px rgba(15, 23, 42, 0.05)',
  };

  const activeLabel = filterModes.find((m) => m.id === filterMode)?.label || 'Monthly';
  const deliveredCount = filteredOrders.filter((o) => o.status === 'DELIVERED').length;
  const fulfillmentRate = filteredOrders.length ? Math.round((deliveredCount / filteredOrders.length) * 100) : 0;

  return (
    <div style={{ display: 'grid', gap: 22 }}>
      {/* Minimal Header */}
      <div
        style={{
          display: 'flex',
          flexWrap: 'wrap',
          justifyContent: 'space-between',
          alignItems: 'flex-end',
          gap: 16,
          paddingBottom: 16,
          borderBottom: '1px solid #e2e8f0',
        }}
      >
        <div>
          <h1 style={{ margin: 0, fontSize: 24, fontWeight: 700, color: '#0f172a', letterSpacing: '-0.025em' }}>
            Dashboard
          </h1>
          <div style={{ fontSize: 13, color: '#64748b', marginTop: 4 }}>
            {activeLabel} overview · {filteredOrders.length} order{filteredOrders.length === 1 ? '' : 's'} · {fulfillmentRate}% fulfilled
          </div>
        </div>

        <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: 10 }}>
          {filterMode === 'custom' && (
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, background: '#fff', padding: '7px 12px', borderRadius: 10, border: '1px solid #e2e8f0' }}>
              <input type="date" value={customStart} onChange={(e) => setCustomStart(e.target.value)} style={{ border: 'none', fontSize: 13, color: '#0f172a', outline: 'none', background: 'transparent' }} />
              <span style={{ color: '#94a3b8', fontSize: 12 }}>to</span>
              <input type="date" value={customEnd} onChange={(e) => setCustomEnd(e.target.value)} style={{ border: 'none', fontSize: 13, color: '#0f172a', outline: 'none', background: 'transparent' }} />
            </div>
          )}
          <div style={{ display: 'inline-flex', alignItems: 'center', gap: 8, background: '#fff', border: '1px solid #e2e8f0', borderRadius: 10, padding: '6px 12px', boxShadow: '0 1px 2px rgba(15, 23, 42, 0.04)' }}>
            <Calendar size={14} color="#64748b" />
            <select
              value={filterMode}
              onChange={(e) => handleFilterChange(e.target.value)}
              aria-label="Filter sales period"
              style={{
                background: 'transparent',
                color: '#0f172a',
                border: 'none',
                fontSize: 13,
                fontWeight: 600,
                cursor: 'pointer',
                outline: 'none',
                minWidth: 130,
              }}
            >
              {filterModes.map((m) => (
                <option key={m.id} value={m.id}>
                  {m.label} Sales
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Minimal KPI Cards */}
      <div
        style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fit, minmax(175px, 1fr))',
          gap: 14,
          opacity: isFiltering ? 0.35 : 1,
          transform: isFiltering ? 'translateY(8px) scale(0.99)' : 'translateY(0) scale(1)',
          transition: 'opacity 0.28s ease, transform 0.28s ease',
        }}
      >
        {kpis.map((k) => {
          const Icon = k.icon;
          return (
            <div
              key={k.label}
              onClick={() => onNav(k.target)}
              style={{
                ...proCard,
                padding: 18,
                cursor: 'pointer',
                transition: 'border-color 0.15s ease',
              }}
            >
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <span style={{ fontSize: 12, fontWeight: 500, color: '#64748b' }}>{k.label}</span>
                <Icon size={16} color="#94a3b8" />
              </div>
              <div style={{ fontSize: 24, fontWeight: 700, marginTop: 10, color: '#0f172a', letterSpacing: '-0.025em', fontVariantNumeric: 'tabular-nums' }}>
                <AnimatedNumber value={k.val} format={k.isCurrency ? (n) => formatINR(Math.round(n)) : (n) => Math.round(n).toLocaleString('en-IN')} />
              </div>
            </div>
          );
        })}
      </div>

      {/* Row 1: Revenue Bar Chart + Order Status Donut Chart */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(340px, 1fr))', gap: 18 }}>
        <div style={proCard}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 16 }}>
            <div>
              <h2 style={{ margin: 0, fontSize: 16, fontWeight: 700, color: '#0f172a' }}>Revenue Trend</h2>
              <div style={{ fontSize: 12, color: '#64748b', marginTop: 2 }}>{activeLabel} sales breakdown</div>
            </div>
            <span style={{ fontSize: 12, fontWeight: 700, color: '#4f46e5', background: '#eef2ff', padding: '5px 10px', borderRadius: 999 }}>
              {formatINR(totalRevenue)}
            </span>
          </div>
          <div style={{ position: 'relative', height: 210, display: 'flex', flexDirection: 'column', justifyContent: 'flex-end' }}>
            {/* Subtle horizontal gridlines */}
            {[0, 1, 2, 3].map((g) => (
              <div key={g} style={{ position: 'absolute', left: 0, right: 0, bottom: 26 + g * 45, borderTop: '1px dashed #e2e8f0', pointerEvents: 'none' }} />
            ))}
            <div style={{ position: 'relative', zIndex: 1, display: 'flex', alignItems: 'flex-end', gap: 10, height: '100%', overflowX: 'auto', paddingTop: 16 }}>
              {series.map((d, i) => {
                const c = PALETTE[i % PALETTE.length];
                const barH = Math.max(8, Math.round((d.rev / maxRev) * 145));
                return (
                  <div key={i} style={{ flex: 1, minWidth: 28, display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 6, height: '100%', justifyContent: 'flex-end' }}>
                    <div style={{ fontSize: 10, color: '#475569', fontWeight: 700 }}>{d.count > 0 ? d.count : ''}</div>
                    <div
                      style={{
                        width: '100%',
                        maxWidth: 36,
                        height: `${barH}px`,
                        background: `linear-gradient(180deg, ${c} 0%, ${c}aa 100%)`,
                        borderRadius: '8px 8px 3px 3px',
                        boxShadow: `0 4px 12px ${c}33`,
                        transition: 'height 0.3s ease',
                      }}
                      title={`${d.label}: ${formatINR(d.rev)} (${d.count} orders)`}
                    />
                    <div style={{ fontSize: 10, color: '#64748b', fontWeight: 500, whiteSpace: 'nowrap' }}>{d.label}</div>
                  </div>
                );
              })}
            </div>
          </div>
        </div>

        <div style={proCard}>
          <div style={{ marginBottom: 16 }}>
            <h2 style={{ margin: 0, fontSize: 16, fontWeight: 700, color: '#0f172a' }}>Order Status Breakdown</h2>
            <div style={{ fontSize: 12, color: '#64748b', marginTop: 2 }}>Distribution across fulfillment stages</div>
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 24, flexWrap: 'wrap' }}>
            <svg viewBox="0 0 42 42" width="170" height="170" style={{ flexShrink: 0, filter: 'drop-shadow(0 4px 10px rgba(15,23,42,0.08))' }}>
              <circle cx="21" cy="21" r="15.915" fill="transparent" stroke="#f1f5f9" strokeWidth="5.5" />
              {donutSegments.filter((s) => s.pct > 0).map((s) => (
                <circle
                  key={s.status}
                  cx="21"
                  cy="21"
                  r="15.915"
                  fill="transparent"
                  stroke={s.color}
                  strokeWidth="5.5"
                  strokeDasharray={`${s.pct} ${100 - s.pct}`}
                  strokeDashoffset={25 - s.offset}
                />
              ))}
              <text x="21" y="20" textAnchor="middle" dominantBaseline="central" fontSize="6.5" fontWeight="800" fill="#0f172a">
                {filteredOrders.length}
              </text>
              <text x="21" y="26.2" textAnchor="middle" dominantBaseline="central" fontSize="2.5" fontWeight="700" fill="#64748b">
                ORDERS
              </text>
            </svg>
            <div style={{ flex: 1, display: 'grid', gap: 10, minWidth: 160 }}>
              {statusCounts.map((s) => {
                const pct = filteredOrders.length ? Math.round((s.count / filteredOrders.length) * 100) : 0;
                return (
                  <div key={s.status} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', fontSize: 12, padding: '6px 10px', borderRadius: 10, background: '#f8fafc' }}>
                    <span style={{ display: 'inline-flex', alignItems: 'center', gap: 8, fontWeight: 600, color: '#334155' }}>
                      <span style={{ width: 10, height: 10, borderRadius: 999, background: s.color, display: 'inline-block' }} />
                      {s.status.replace(/_/g, ' ')}
                    </span>
                    <span style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}>
                      <span style={{ color: '#94a3b8', fontSize: 11 }}>{pct}%</span>
                      <strong style={{ color: s.color, minWidth: 18, textAlign: 'right' }}>{s.count}</strong>
                    </span>
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      </div>

      {/* Row 2: Orders Volume Area Chart + Revenue by Payment Method */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(340px, 1fr))', gap: 18 }}>
        <div style={proCard}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 12 }}>
            <div>
              <h2 style={{ margin: 0, fontSize: 16, fontWeight: 700, color: '#0f172a' }}>Order Volume Trend</h2>
              <div style={{ fontSize: 12, color: '#64748b', marginTop: 2 }}>Orders placed per period</div>
            </div>
            <span style={{ fontSize: 12, fontWeight: 700, color: '#0d9488', background: '#f0fdfa', padding: '5px 10px', borderRadius: 999 }}>
              {filteredOrders.length} total
            </span>
          </div>
          <svg viewBox={`0 0 ${svgW} ${svgH}`} style={{ width: '100%', height: 175, overflow: 'visible' }}>
            <defs>
              <linearGradient id="tkAreaGrad" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" stopColor="#10b981" stopOpacity="0.38" />
                <stop offset="100%" stopColor="#06b6d4" stopOpacity="0.02" />
              </linearGradient>
            </defs>
            {[0, 1, 2, 3].map((g) => (
              <line key={g} x1={padX} y1={padY + g * ((svgH - padY * 2) / 3)} x2={svgW - padX} y2={padY + g * ((svgH - padY * 2) / 3)} stroke="#e2e8f0" strokeDasharray="4 4" strokeWidth="1" />
            ))}
            {areaPath && <path d={areaPath} fill="url(#tkAreaGrad)" />}
            {linePath && <path d={linePath} fill="none" stroke="#0d9488" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round" />}
            {points.map((p, i) => (
              <circle key={i} cx={p.x} cy={p.y} r="4.5" fill={PALETTE[i % PALETTE.length]} stroke="#fff" strokeWidth="2">
                <title>{`${p.label}: ${p.count} orders (${formatINR(p.rev)})`}</title>
              </circle>
            ))}
          </svg>
        </div>

        <div style={proCard}>
          <div style={{ marginBottom: 16 }}>
            <h2 style={{ margin: 0, fontSize: 16, fontWeight: 700, color: '#0f172a' }}>Revenue by Payment Method</h2>
            <div style={{ fontSize: 12, color: '#64748b', marginTop: 2 }}>Share of total sales volume</div>
          </div>
          {paymentRows.length === 0 ? (
            <div style={{ fontSize: 13, color: '#64748b', background: '#f8fafc', padding: 20, borderRadius: 12, textAlign: 'center' }}>
              No orders in the selected period.
            </div>
          ) : (
            <div style={{ display: 'grid', gap: 14 }}>
              {paymentRows.map((r) => {
                const share = totalRevenue ? Math.round((r.amount / totalRevenue) * 100) : 0;
                return (
                  <div key={r.label}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 13, marginBottom: 6 }}>
                      <span style={{ fontWeight: 700, color: '#1e293b' }}>{r.label} <span style={{ color: '#94a3b8', fontWeight: 500 }}>({share}%)</span></span>
                      <strong style={{ color: r.color }}>{formatINR(r.amount)}</strong>
                    </div>
                    <div style={{ height: 12, background: '#f1f5f9', borderRadius: 999, overflow: 'hidden' }}>
                      <div style={{ width: `${Math.max(4, Math.round((r.amount / maxPayment) * 100))}%`, height: '100%', background: `linear-gradient(90deg, ${r.color}, ${r.color}bb)`, borderRadius: 999, transition: 'width 0.3s ease' }} />
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </div>

      {/* Low Stock Alerts */}
      <div style={proCard}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
          <div>
            <h2 style={{ margin: 0, fontSize: 16, fontWeight: 700, color: '#0f172a' }}>Low Stock Alerts</h2>
            <div style={{ fontSize: 12, color: '#64748b', marginTop: 2 }}>Variants with 5 or fewer units remaining</div>
          </div>
          <button
            type="button"
            onClick={() => onNav('inventory')}
            style={{ background: '#eef2ff', border: 'none', color: '#4f46e5', fontWeight: 700, cursor: 'pointer', fontSize: 13, padding: '8px 14px', borderRadius: 10 }}
          >
            Manage Inventory →
          </button>
        </div>
        {lowStock.length === 0 ? (
          <div style={{ fontSize: 13, color: '#059669', background: '#ecfdf5', padding: '12px 16px', borderRadius: 12, fontWeight: 600 }}>
            All product variants are well-stocked.
          </div>
        ) : (
          <div style={{ display: 'grid', gap: 8 }}>
            {lowStock.map((it, idx) => {
              const critical = it.stock <= 2;
              return (
                <div key={idx} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '10px 14px', borderRadius: 12, background: '#f8fafc', fontSize: 13 }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                    <span style={{ width: 8, height: 8, borderRadius: 999, background: critical ? '#e11d48' : '#f59e0b' }} />
                    <span style={{ fontWeight: 600, color: '#0f172a' }}>{it.name}</span>
                    <span style={{ color: '#64748b' }}>({it.label})</span>
                  </div>
                  <span style={{ background: critical ? '#fff1f2' : '#fffbeb', color: critical ? '#e11d48' : '#d97706', padding: '3px 10px', borderRadius: 999, fontWeight: 700, fontSize: 12 }}>
                    {critical ? 'CRITICAL · ' : 'LOW · '}{it.stock} left
                  </span>
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
}

function ProductsView({ notify }) {
  const [items, setItems] = useState([]);
  const [cats, setCats] = useState([]);
  const [search, setSearch] = useState('');
  const [petFilter, setPetFilter] = useState('ALL');
  const [page, setPage] = useState(1);
  const [showAdd, setShowAdd] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState({
    name: '', slug: '', brand: '', pet: 'DOG', categoryId: '', description: '', badge: '',
    imageUrl: '', variants: [{ label: '1 kg', sku: '', price: 49900, mrp: 59900, stock: 25, imageUrl: '' }]
  });

  const load = async () => {
    const [p, c] = await Promise.all([api('/products'), api('/categories')]);
    setItems(p.items || p.products || []);
    const catList = c.items || c.categories || [];
    setCats(catList);
    if (!form.categoryId && catList[0]?.id) {
      setForm((f) => ({ ...f, categoryId: catList[0].id }));
    }
  };
  useEffect(() => { load(); }, []);

  const filtered = items.filter((p) => {
    const matchPet = petFilter === 'ALL' || p.pet === petFilter;
    const q = search.trim().toLowerCase();
    const matchQ = !q || p.name?.toLowerCase().includes(q) || p.brand?.toLowerCase().includes(q);
    return matchPet && matchQ;
  });

  const uploadImage = async (file, field) => {
    if (!file) return;
    const fd = new FormData();
    fd.append('file', file);
    try {
      const res = await fetch('/v1/admin/upload', { method: 'POST', credentials: 'include', body: fd });
      const data = await res.json();
      if (!res.ok) throw new Error(data?.error?.message || 'Upload failed');
      setForm((f) => ({ ...f, [field]: data.url }));
      notify('Image uploaded');
    } catch (err) {
      notify(err.message);
    }
  };

  const openEdit = (p) => {
    setEditingId(p.id);
    setForm({
      name: p.name || '', slug: p.slug || '', brand: p.brand || '', pet: p.pet || 'DOG',
      categoryId: p.categoryId || cats[0]?.id || '', description: p.description || '', badge: p.badge || '',
      imageUrl: p.images?.[0]?.url || '',
      variants: (p.variants && p.variants.length > 0)
        ? p.variants.map((v) => ({ id: v.id, label: v.label || '', sku: v.sku || '', price: v.price || 0, mrp: v.mrp || 0, stock: v.stock || 0, imageUrl: v.imageUrl || '', images: Array.isArray(v.images) && v.images.length > 0 ? v.images : (v.imageUrl ? [v.imageUrl] : []) }))
        : [{ label: '1 kg', sku: '', price: 49900, mrp: 59900, stock: 25, imageUrl: '', images: [] }]
    });
    setShowAdd(true);
  };

  const uploadVariantImages = async (files, idx) => {
    if (!files || files.length === 0) return;
    const urls = [];
    for (const file of files) {
      const fd = new FormData();
      fd.append('file', file);
      const res = await fetch('/v1/admin/upload', { method: 'POST', credentials: 'include', body: fd });
      const data = await res.json();
      if (res.ok && data.url) urls.push(data.url);
    }
    if (urls.length > 0) {
      setForm((f) => {
        const next = [...f.variants];
        const prevImgs = next[idx].images || (next[idx].imageUrl ? [next[idx].imageUrl] : []);
        const merged = [...prevImgs, ...urls];
        next[idx] = { ...next[idx], images: merged, imageUrl: merged[0] || '' };
        return { ...f, variants: next };
      });
      notify(`${urls.length} variant image(s) uploaded`);
    }
  };

  const create = async (e) => {
    e.preventDefault();
    try {
      if (editingId) {
        await api(`/products/${editingId}`, { method: 'PUT', body: { ...form } });
        notify('Product updated');
      } else {
        await api('/products', { method: 'POST', body: { ...form, status: 'ACTIVE' } });
        notify('Product created');
      }
      setShowAdd(false);
      setEditingId(null);
      setForm({ name: '', slug: '', brand: '', pet: 'DOG', categoryId: cats[0]?.id || '', description: '', badge: '', imageUrl: '', variants: [{ label: '1 kg', sku: '', price: 49900, mrp: 59900, stock: 25, imageUrl: '' }] });
      load();
    } catch (err) {
      notify(err.message);
    }
  };

  const remove = async (id) => {
    await api(`/products/${id}`, { method: 'DELETE' });
    notify('Product deleted');
    load();
  };

  return (
    <div>
      <div style={{ ...stickyHeader, display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 12, flexWrap: 'wrap' }}>
        <h1 style={{ margin: 0 }}>Products ({filtered.length})</h1>
        <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
          <input style={{ ...inputStyle, width: 220 }} placeholder="Search name or brand..." value={search} onChange={(e) => setSearch(e.target.value)} />
          <select style={{ ...inputStyle, width: 120 }} value={petFilter} onChange={(e) => setPetFilter(e.target.value)}>
            <option value="ALL">All Pets</option>
            <option value="DOG">DOG</option>
            <option value="CAT">CAT</option>
            <option value="SMALL">SMALL</option>
            <option value="PARENT">PARENT</option>
          </select>
          <button type="button" onClick={() => downloadCsv('products-sample.csv', [['name', 'slug', 'brand', 'pet', 'categoryId', 'badge', 'description', 'variantLabel', 'sku', 'price', 'mrp', 'stock'], ['Sample Dog Food', 'sample-dog-food', 'Tailskart', 'DOG', cats[0]?.id || '', 'New', 'Healthy meal', '1 kg', 'TK-DOG-1KG', '49900', '59900', '25']])} style={{ padding: '8px 12px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer', fontSize: 12 }}>Sample CSV</button>
          <button type="button" onClick={() => downloadCsv('products-export.csv', [['id', 'seq', 'name', 'slug', 'brand', 'pet', 'status', 'variantLabel', 'sku', 'price', 'mrp', 'stock'], ...filtered.flatMap((p) => (p.variants?.length ? p.variants : [{}]).map((v) => [p.id, p.seq, p.name, p.slug, p.brand, p.pet, p.status, v.label || '', v.sku || '', v.price || 0, v.mrp || 0, v.stock || 0]))])} style={{ padding: '8px 12px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer', fontSize: 12 }}>Export CSV</button>
          <label style={{ padding: '8px 12px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer', fontSize: 12 }}>
            Import CSV
            <input type="file" accept=".csv" style={{ display: 'none' }} onChange={async (e) => {
              const file = e.target.files?.[0];
              if (!file) return;
              const text = await file.text();
              const lines = text.split(/\r?\n/).filter(Boolean);
              const header = lines[0]?.toLowerCase() || '';
              const isExportFormat = header.includes('seq') && header.includes('variantlabel');
              let count = 0;
              for (let i = 1; i < lines.length; i++) {
                const cols = lines[i].split(',').map((s) => s.replace(/^"|"$/g, '').trim());
                if (!cols[0]) continue;
                const name = isExportFormat ? cols[2] : cols[0];
                if (!name) continue;
                const slug = (isExportFormat ? cols[3] : cols[1]) || name.toLowerCase().replace(/[^a-z0-9]+/g, '-');
                const brand = (isExportFormat ? cols[4] : cols[2]) || 'Tailskart';
                const pet = ((isExportFormat ? cols[5] : cols[3]) || 'dog').toLowerCase();
                const categoryId = isExportFormat ? cats[0]?.id : (cols[4] || cats[0]?.id);
                const badge = isExportFormat ? '' : (cols[5] || '');
                const description = isExportFormat ? '' : (cols[6] || '');
                const variants = cols[7] ? [{ label: cols[7], sku: cols[8] || `${slug.toUpperCase()}-1`, price: Number(cols[9] || 0), mrp: Number(cols[10] || cols[9] || 0), stock: Number(cols[11] || 0) }] : [];
                await api('/products', { method: 'POST', body: { name, slug, brand, pet, categoryId, badge, description, status: 'ACTIVE', variants } }).catch(() => { });
                count++;
              }
              notify(`Imported ${count} product(s)`);
              load();
            }} />
          </label>
          <button style={btnPrimary} onClick={() => setShowAdd(!showAdd)}><Plus size={16} /> Add Product</button>
        </div>
      </div>

      {showAdd && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(15,23,42,0.5)', display: 'grid', placeItems: 'center', zIndex: 100, padding: 16 }}>
          <form onSubmit={create} style={{ ...cardStyle, width: '100%', maxWidth: 640, maxHeight: '90vh', overflowY: 'auto', display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
            <div style={{ gridColumn: '1 / -1', display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 4 }}>
              <h2 style={{ margin: 0, fontSize: 18 }}>Add New Product</h2>
              <button type="button" onClick={() => setShowAdd(false)} style={{ background: 'none', border: 'none', fontSize: 20, cursor: 'pointer', color: '#64748b' }}>×</button>
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Product Name</label>
              <input style={inputStyle} placeholder="e.g. Royal Canin Maxi" required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value, slug: e.target.value.toLowerCase().replace(/[^a-z0-9]+/g, '-') })} />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Slug</label>
              <input style={inputStyle} placeholder="e.g. royal-canin-maxi" required value={form.slug} onChange={(e) => setForm({ ...form, slug: e.target.value })} />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Brand</label>
              <input style={inputStyle} placeholder="e.g. Royal Canin" required value={form.brand} onChange={(e) => setForm({ ...form, brand: e.target.value })} />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Pet Type</label>
              <select style={inputStyle} value={form.pet} onChange={(e) => setForm({ ...form, pet: e.target.value })}>
                <option value="DOG">DOG</option>
                <option value="CAT">CAT</option>
                <option value="SMALL">SMALL</option>
                <option value="PARENT">PARENT</option>
              </select>
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Category</label>
              <select style={inputStyle} value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: e.target.value })}>
                {cats.map((c) => <option key={c.id} value={c.id}>{c.name} ({c.pet})</option>)}
              </select>
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Badge</label>
              <input style={inputStyle} placeholder="e.g. Bestseller" value={form.badge} onChange={(e) => setForm({ ...form, badge: e.target.value })} />
            </div>
            <div style={{ gridColumn: '1 / -1' }}>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Default Product Image</label>
              <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
                <input type="file" accept="image/*" onChange={(e) => uploadImage(e.target.files?.[0], 'imageUrl')} />
                {form.imageUrl && <img src={form.imageUrl} alt="preview" style={{ width: 36, height: 36, objectFit: 'cover', borderRadius: 6 }} />}
              </div>
            </div>
            <div style={{ gridColumn: '1 / -1', borderTop: '1px solid #e2e8f0', paddingTop: 10 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
                <label style={{ fontSize: 13, fontWeight: 700 }}>Variants ({form.variants.length})</label>
                <button type="button" onClick={() => setForm((f) => ({ ...f, variants: [...f.variants, { label: '', sku: '', price: 0, mrp: 0, stock: 0, imageUrl: '' }] }))} style={{ padding: '4px 10px', borderRadius: 8, border: '1px solid #2438C8', color: '#2438C8', background: '#fff', cursor: 'pointer', fontSize: 12, fontWeight: 600 }}>+ Add Variant</button>
              </div>
              <div style={{ display: 'grid', gridTemplateColumns: '1.2fr 1fr 1fr 1fr 0.8fr 24px', gap: 6, padding: '0 8px 4px 8px', fontSize: 11, fontWeight: 600, color: '#64748b' }}>
                <span>Label</span>
                <span>SKU</span>
                <span>Price</span>
                <span>MRP</span>
                <span>Stock</span>
                <span />
              </div>
              <div style={{ display: 'grid', gap: 8, maxHeight: 200, overflowY: 'auto' }}>
                {form.variants.map((v, i) => (
                  <div key={i} style={{ background: '#f8fafc', padding: 8, borderRadius: 8, display: 'grid', gap: 6 }}>
                    <div style={{ display: 'grid', gridTemplateColumns: '1.2fr 1fr 1fr 1fr 0.8fr auto', gap: 6, alignItems: 'center' }}>
                      <input style={inputStyle} placeholder="Label (e.g. 1 kg)" value={v.label} onChange={(e) => { const next = [...form.variants]; next[i] = { ...v, label: e.target.value }; setForm({ ...form, variants: next }); }} />
                      <input style={inputStyle} placeholder="SKU" value={v.sku} onChange={(e) => { const next = [...form.variants]; next[i] = { ...v, sku: e.target.value }; setForm({ ...form, variants: next }); }} />
                      <input style={inputStyle} type="number" placeholder="Price" value={v.price} onChange={(e) => { const next = [...form.variants]; next[i] = { ...v, price: Number(e.target.value) }; setForm({ ...form, variants: next }); }} />
                      <input style={inputStyle} type="number" placeholder="MRP" value={v.mrp} onChange={(e) => { const next = [...form.variants]; next[i] = { ...v, mrp: Number(e.target.value) }; setForm({ ...form, variants: next }); }} />
                      <input style={inputStyle} type="number" placeholder="Stock" value={v.stock} onChange={(e) => { const next = [...form.variants]; next[i] = { ...v, stock: Number(e.target.value) }; setForm({ ...form, variants: next }); }} />
                      <button type="button" onClick={() => setForm((f) => ({ ...f, variants: f.variants.filter((_, idx) => idx !== i) }))} style={{ background: 'none', border: 'none', color: '#dc2626', cursor: 'pointer' }}>×</button>
                    </div>
                    <div style={{ display: 'flex', gap: 8, alignItems: 'center', flexWrap: 'wrap' }}>
                      <input type="file" accept="image/*" multiple onChange={(e) => uploadVariantImages(e.target.files, i)} style={{ fontSize: 12 }} />
                      {(v.images || (v.imageUrl ? [v.imageUrl] : [])).map((u, ui) => (
                        <div key={ui} style={{ position: 'relative', display: 'inline-block' }}>
                          <img
                            src={u}
                            alt=""
                            draggable
                            onDragStart={(e) => e.dataTransfer.setData('text/plain', String(ui))}
                            onDragOver={(e) => e.preventDefault()}
                            onDrop={(e) => {
                              e.preventDefault();
                              const from = Number(e.dataTransfer.getData('text/plain'));
                              if (Number.isNaN(from) || from === ui) return;
                              const list = [...(v.images || (v.imageUrl ? [v.imageUrl] : []))];
                              const [moved] = list.splice(from, 1);
                              list.splice(ui, 0, moved);
                              const next = [...form.variants];
                              next[i] = { ...v, images: list, imageUrl: list[0] || '' };
                              setForm({ ...form, variants: next });
                            }}
                            title="Drag to reorder"
                            style={{ width: 36, height: 36, objectFit: 'cover', borderRadius: 4, border: '1px solid #cbd5e1', cursor: 'grab', display: 'block' }}
                          />
                          <button
                            type="button"
                            onClick={() => {
                              const list = (v.images || (v.imageUrl ? [v.imageUrl] : [])).filter((_, idx) => idx !== ui);
                              const next = [...form.variants];
                              next[i] = { ...v, images: list, imageUrl: list[0] || '' };
                              setForm({ ...form, variants: next });
                            }}
                            style={{ position: 'absolute', top: -6, right: -6, width: 16, height: 16, borderRadius: '50%', background: '#dc2626', color: '#fff', border: 'none', fontSize: 10, lineHeight: '16px', padding: 0, cursor: 'pointer' }}
                            title="Remove image"
                          >×</button>
                        </div>
                      ))}
                    </div>
                  </div>
                ))}
              </div>
            </div>
            <div style={{ gridColumn: '1 / -1' }}>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Description</label>
              <textarea style={{ ...inputStyle, minHeight: 70 }} placeholder="Product description..." value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
            </div>
            <div style={{ gridColumn: '1 / -1', display: 'flex', justifyContent: 'flex-end', gap: 10, marginTop: 4 }}>
              <button type="button" onClick={() => setShowAdd(false)} style={{ padding: '8px 16px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer' }}>Cancel</button>
              <button type="submit" style={btnPrimary}>Save Product</button>
            </div>
          </form>
        </div>
      )}

      <div style={cardStyle}>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
          <thead>
            <tr style={{ textAlign: 'left', borderBottom: '1px solid #e2e8f0', color: '#64748b' }}>
              <th style={{ padding: 10 }}>Name</th>
              <th>Brand</th>
              <th>Pet</th>
              <th>Variants</th>
              <th>Min Price</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {filtered.slice((page - 1) * 10, page * 10).map((p) => (
              <tr key={p.id} style={{ borderBottom: '1px solid #f1f5f9' }}>
                <td style={{ padding: 10, fontWeight: 600 }}>{p.name}</td>
                <td>{p.brand}</td>
                <td>{p.pet}</td>
                <td>{(p.variants?.length || 0)} variants</td>
                <td>{formatINR(p.minPrice > 0 ? p.minPrice : Math.min(...((p.variants || []).map((v) => Number(v.price) || 0).filter((n) => n > 0).concat([0]).slice(0, -1).length ? (p.variants || []).map((v) => Number(v.price) || 0).filter((n) => n > 0) : [0])))}</td>
                <td>{p.status}</td>
                <td style={{ display: 'flex', gap: 10, padding: 10 }}>
                  <button onClick={() => openEdit(p)} style={{ background: 'none', border: '1px solid #cbd5e1', borderRadius: 6, padding: '2px 8px', cursor: 'pointer', fontSize: 12 }}>Edit</button>
                  <button onClick={() => remove(p.id)} style={{ background: 'none', border: 'none', color: '#dc2626', cursor: 'pointer' }}><Trash2 size={16} /></button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        <Pagination total={filtered.length} page={page} onPage={setPage} />
      </div>
    </div>
  );
}

function InventoryView({ notify }) {
  const [products, setProducts] = useState([]);
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(1);
  const [selected, setSelected] = useState(null);
  const [motherSku, setMotherSku] = useState('');
  const [motherSkuCode, setMotherSkuCode] = useState('');
  const [draftStocks, setDraftStocks] = useState({});
  const [draftSkus, setDraftSkus] = useState({});
  const [draftSkuCodes, setDraftSkuCodes] = useState({});
  const [totalAllowed, setTotalAllowed] = useState(0);
  const [err, setErr] = useState('');

  const load = () => api('/products?limit=100').then((r) => setProducts(r.items || []));
  useEffect(() => { load(); }, []);
  useEffect(() => {
    if (!selected) return;
    const onKey = (e) => { if (e.key === 'Escape') setSelected(null); };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [selected]);

  const openModal = (p) => {
    const map = {};
    const skuMap = {};
    const codeMap = {};
    let sum = 0;
    (p.variants || []).forEach((v) => {
      map[v.id] = v.stock ?? 0;
      skuMap[v.id] = v.sku ?? '';
      codeMap[v.id] = v.barcode ?? '';
      sum += v.stock ?? 0;
    });
    setMotherSku(p.slug || '');
    setMotherSkuCode(p.hsn || p.id || '');
    setDraftStocks(map);
    setDraftSkus(skuMap);
    setDraftSkuCodes(codeMap);
    setTotalAllowed(sum);
    setErr('');
    setSelected(p);
  };

  const draftSum = selected ? (selected.variants || []).reduce((s, v) => s + Number(draftStocks[v.id] || 0), 0) : 0;

  const saveStocks = async (e) => {
    e.preventDefault();
    setErr('');
    if (draftSum > totalAllowed) {
      setErr(`Limit reached: Allocation (${draftSum}) exceeds Total Stock Limit (${totalAllowed}).`);
      return;
    }
    try {
      const variants = selected.variants || [];
      const targetStocks = { ...draftStocks };
      if (variants.length > 0 && draftSum < totalAllowed) {
        const firstId = variants[0].id;
        targetStocks[firstId] = Number(targetStocks[firstId] ?? variants[0].stock ?? 0) + (totalAllowed - draftSum);
      }
      const updated = await Promise.all(
        variants.map((v) => {
          const nextStock = Math.max(0, Math.round(Number(targetStocks[v.id] ?? v.stock ?? 0)));
          const delta = nextStock - (v.stock ?? 0);
          if (delta === 0) return Promise.resolve(v);
          return api(`/variants/${v.id}/stock`, {
            method: 'POST',
            body: { delta, reason: 'ADJUST', note: 'Inventory modal update' },
          }).then((r) => r.variant || r);
        })
      );
      const updatedMap = Object.fromEntries(updated.map((u) => [u.id, u]));
      setProducts((prev) =>
        prev.map((p) =>
          p.id !== selected.id
            ? p
            : {
                ...p,
                variants: (p.variants || []).map((v) =>
                  updatedMap[v.id] ? { ...v, stock: updatedMap[v.id].stock } : v
                ),
              }
        )
      );
      notify('Inventory stock updated');
      setSelected(null);
      await load();
    } catch (error) {
      setErr(error.message);
    }
  };

  const filteredInv = products.filter((p) => {
    const q = search.trim().toLowerCase();
    return !q || p.name?.toLowerCase().includes(q) || p.slug?.toLowerCase().includes(q);
  });

  return (
    <div>
      <div style={{ ...stickyHeader, display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 12, flexWrap: 'wrap' }}>
        <h1 style={{ margin: 0 }}>Inventory ({filteredInv.length})</h1>
        <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
          <input style={{ ...inputStyle, width: 220 }} placeholder="Search product or Mother SKU..." value={search} onChange={(e) => setSearch(e.target.value)} />
          <button type="button" onClick={() => downloadCsv('inventory-sample.csv', [['variantId', 'delta', 'note'], ['variant_id_here', '10', 'Restock']])} style={{ padding: '8px 12px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer', fontSize: 12 }}>Sample CSV</button>
          <button type="button" onClick={() => downloadCsv('inventory-export.csv', [['productId', 'product', 'variantId', 'variant', 'sku', 'price', 'stock'], ...filteredInv.flatMap((p) => (p.variants || []).map((v) => [p.seq ?? p.id, p.name, v.id, v.label, v.sku || '', v.price, v.stock]))])} style={{ padding: '8px 12px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer', fontSize: 12 }}>Export CSV</button>
          <label style={{ padding: '8px 12px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer', fontSize: 12 }}>
            Import CSV
            <input type="file" accept=".csv" style={{ display: 'none' }} onChange={async (e) => {
              const file = e.target.files?.[0];
              if (!file) return;
              const text = await file.text();
              const lines = text.split(/\r?\n/).filter(Boolean);
              let count = 0;
              for (let i = 1; i < lines.length; i++) {
                const cols = lines[i].split(',').map((s) => s.replace(/^"|"$/g, '').trim());
                if (!cols[0] || !cols[1]) continue;
                await api(`/variants/${cols[0]}/stock`, { method: 'POST', body: { delta: Number(cols[1]), reason: 'IMPORT', note: cols[2] || 'CSV import' } }).catch(() => { });
                count++;
              }
              notify(`Updated ${count} variant(s)`);
              load();
            }} />
          </label>
        </div>
      </div>
      <div style={cardStyle}>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
          <thead>
            <tr style={{ textAlign: 'left', borderBottom: '1px solid #e2e8f0', color: '#64748b' }}>
              <th style={{ padding: 10 }}>Product ID</th>
              <th>Product</th>
              <th>Variants</th>
              <th>Mother SKU</th>
              <th>Mother SKU Code</th>
              <th>Price</th>
              <th>Total Stock</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {filteredInv.slice((page - 1) * 10, page * 10).map((p) => {
              const totalStock = (p.variants || []).reduce((s, v) => s + (v.stock || 0), 0);
              return (
                <tr key={p.id} onClick={() => openModal(p)} style={{ borderBottom: '1px solid #f1f5f9', cursor: 'pointer' }}>
                  <td style={{ padding: 10, fontSize: 12, color: '#64748b', fontWeight: 600 }}>{p.seq ?? p.id}</td>
                  <td style={{ fontWeight: 600 }}>{p.name}</td>
                  <td style={{ fontSize: 13 }}>{(p.variants || []).map((v) => v.label).join(', ') || '—'}</td>
                  <td style={{ fontSize: 12, color: '#64748b' }}>{p.slug}</td>
                  <td style={{ fontSize: 12, color: '#64748b' }}>{p.hsn || p.id}</td>
                  <td>{formatINR(p.minPrice > 0 ? p.minPrice : Math.min(...((p.variants || []).map((v) => Number(v.price) || 0).filter((n) => n > 0).concat([0]).slice(0, -1).length ? (p.variants || []).map((v) => Number(v.price) || 0).filter((n) => n > 0) : [0])))}</td>
                  <td style={{ fontWeight: 700, color: totalStock <= 5 ? '#dc2626' : '#0f172a' }}>
                    {totalStock} {totalStock <= 5 && <span style={{ fontSize: 11, background: '#fee2e2', color: '#dc2626', padding: '2px 6px', borderRadius: 6, marginLeft: 4 }}>LOW</span>}
                  </td>
                  <td>
                    <button type="button" onClick={(e) => { e.stopPropagation(); openModal(p); }} style={{ padding: '4px 10px', borderRadius: 6, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer', fontSize: 12 }}>Manage</button>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
        <Pagination total={filteredInv.length} page={page} onPage={setPage} />
      </div>

      {selected && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(15,23,42,0.5)', display: 'grid', placeItems: 'center', zIndex: 100, padding: 16 }}>
          <form onSubmit={saveStocks} style={{ ...cardStyle, width: '100%', maxWidth: 500, display: 'grid', gap: 12 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h2 style={{ margin: 0, fontSize: 18 }}>{selected.name}</h2>
              <button type="button" onClick={() => setSelected(null)} style={{ background: 'none', border: 'none', fontSize: 20, cursor: 'pointer', color: '#64748b' }}>×</button>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
              <div>
                <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Mother SKU</label>
                <input style={inputStyle} value={motherSku} onChange={(e) => setMotherSku(e.target.value)} />
              </div>
              <div>
                <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Mother SKU Code</label>
                <input style={inputStyle} value={motherSkuCode} onChange={(e) => setMotherSkuCode(e.target.value)} />
              </div>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 12, background: '#f8fafc', padding: '10px 14px', borderRadius: 10, fontSize: 14 }}>
              <label style={{ display: 'inline-flex', alignItems: 'center', gap: 8 }}>
                Total Stock Limit:
                <input
                  type="number"
                  min="0"
                  style={{ ...inputStyle, width: 90, padding: '4px 8px', fontWeight: 700 }}
                  value={totalAllowed}
                  onChange={(e) => setTotalAllowed(Math.max(0, Number(e.target.value)))}
                />
              </label>
              <label style={{ display: 'inline-flex', alignItems: 'center', gap: 8, color: draftSum > totalAllowed ? '#dc2626' : '#0f172a' }}>
                Allocation:
                <input
                  type="number"
                  min="0"
                  style={{ ...inputStyle, width: 90, padding: '4px 8px', fontWeight: 700, color: draftSum > totalAllowed ? '#dc2626' : '#0f172a' }}
                  value={draftSum}
                  onChange={(e) => {
                    const nextTotal = Math.max(0, Number(e.target.value));
                    const variants = selected.variants || [];
                    if (variants.length === 0) return;
                    if (variants.length === 1) {
                      setDraftStocks({ ...draftStocks, [variants[0].id]: nextTotal });
                      return;
                    }
                    const restSum = variants.slice(1).reduce((s, v) => s + Number(draftStocks[v.id] || 0), 0);
                    const firstVal = Math.max(0, nextTotal - restSum);
                    setDraftStocks({ ...draftStocks, [variants[0].id]: firstVal });
                  }}
                />
              </label>
            </div>
            {(err || draftSum > totalAllowed) && (
              <div style={{ background: '#fee2e2', color: '#dc2626', padding: '8px 12px', borderRadius: 8, fontSize: 13, fontWeight: 600 }}>
                {err || `Limit reached: Allocation (${draftSum}) exceeds Total Stock Limit (${totalAllowed}).`}
              </div>
            )}
            {!err && draftSum < totalAllowed && (
              <div style={{ background: '#eff6ff', color: '#1d4ed8', padding: '8px 12px', borderRadius: 8, fontSize: 12, fontWeight: 500 }}>
                Unallocated: <strong>{totalAllowed - draftSum}</strong> unit(s). Distribute them across variants below to update saved stock.
              </div>
            )}
            <div style={{ display: 'grid', gap: 8, maxHeight: 260, overflowY: 'auto' }}>
              {(selected.variants || []).map((v) => (
                <div key={v.id} style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr 80px', gap: 8, alignItems: 'center', padding: '8px 10px', border: '1px solid #e2e8f0', borderRadius: 8 }}>
                  <div>
                    <div style={{ fontWeight: 600, fontSize: 13 }}>{v.label}</div>
                    <div style={{ fontSize: 12, color: '#64748b' }}>{formatINR(v.price)}</div>
                  </div>
                  <input
                    style={{ ...inputStyle, fontSize: 12, padding: '6px 8px' }}
                    placeholder="Variant SKU"
                    value={draftSkus[v.id] ?? ''}
                    onChange={(e) => setDraftSkus({ ...draftSkus, [v.id]: e.target.value })}
                  />
                  <input
                    style={{ ...inputStyle, fontSize: 12, padding: '6px 8px' }}
                    placeholder="Variant SKU Code"
                    value={draftSkuCodes[v.id] ?? ''}
                    onChange={(e) => setDraftSkuCodes({ ...draftSkuCodes, [v.id]: e.target.value })}
                  />
                  <input
                    type="number"
                    min="0"
                    style={{ ...inputStyle, width: 80 }}
                    value={draftStocks[v.id] ?? 0}
                    onChange={(e) => setDraftStocks({ ...draftStocks, [v.id]: Number(e.target.value) })}
                  />
                </div>
              ))}
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 10 }}>
              <button type="button" onClick={() => setSelected(null)} style={{ padding: '8px 16px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer' }}>Cancel</button>
              <button
                type="submit"
                disabled={draftSum > totalAllowed}
                style={{ ...btnPrimary, opacity: draftSum > totalAllowed ? 0.5 : 1, cursor: draftSum > totalAllowed ? 'not-allowed' : 'pointer' }}
              >Save Stock</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}

function CategoriesView({ notify }) {
  const [cats, setCats] = useState([]);
  const [page, setPage] = useState(1);
  const [showAdd, setShowAdd] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState({ name: '', slug: '', pet: 'DOG', group: 'Food', blurb: '' });
  const load = () => api('/categories').then((r) => setCats(r.items || r.categories || []));
  useEffect(() => { load(); }, []);

  const uploadImage = async (file, field) => {
    if (!file) return;
    const fd = new FormData();
    fd.append('file', file);
    try {
      const res = await fetch('/v1/admin/upload', { method: 'POST', credentials: 'include', body: fd });
      const data = await res.json();
      if (!res.ok) throw new Error(data?.error?.message || 'Upload failed');
      setForm((f) => ({ ...f, [field]: data.url }));
      notify('Image uploaded');
    } catch (err) {
      notify(err.message);
    }
  };

  const uploadVariantImages = async (files, idx) => {
    if (!files || files.length === 0) return;
    const urls = [];
    for (const file of files) {
      const fd = new FormData();
      fd.append('file', file);
      const res = await fetch('/v1/admin/upload', { method: 'POST', credentials: 'include', body: fd });
      const data = await res.json();
      if (res.ok && data.url) urls.push(data.url);
    }
    if (urls.length > 0) {
      setForm((f) => {
        const next = [...f.variants];
        const prevImgs = next[idx].images || (next[idx].imageUrl ? [next[idx].imageUrl] : []);
        const merged = [...prevImgs, ...urls];
        next[idx] = { ...next[idx], images: merged, imageUrl: merged[0] || '' };
        return { ...f, variants: next };
      });
      notify(`${urls.length} variant image(s) uploaded`);
    }
  };

  const create = async (e) => {
    e.preventDefault();
    await api('/categories', { method: 'POST', body: form });
    notify('Category created');
    setShowAdd(false);
    setForm({ name: '', slug: '', pet: 'DOG', group: 'Food', blurb: '' });
    load();
  };

  return (
    <div>
      <div style={{ ...stickyHeader, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h1 style={{ margin: 0 }}>Categories ({cats.length})</h1>
        <button style={btnPrimary} onClick={() => setShowAdd(true)}><Plus size={16} /> Add Category</button>
      </div>
      {showAdd && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(15,23,42,0.5)', display: 'grid', placeItems: 'center', zIndex: 100, padding: 16 }}>
          <form onSubmit={create} style={{ ...cardStyle, width: '100%', maxWidth: 480, display: 'grid', gap: 12 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h2 style={{ margin: 0, fontSize: 18 }}>Add Category</h2>
              <button type="button" onClick={() => setShowAdd(false)} style={{ background: 'none', border: 'none', fontSize: 20, cursor: 'pointer', color: '#64748b' }}>×</button>
            </div>
            <input style={inputStyle} placeholder="Name" required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value, slug: e.target.value.toLowerCase().replace(/[^a-z0-9]+/g, '-') })} />
            <input style={inputStyle} placeholder="Slug" required value={form.slug} onChange={(e) => setForm({ ...form, slug: e.target.value })} />
            <select style={inputStyle} value={form.pet} onChange={(e) => setForm({ ...form, pet: e.target.value })}>
              <option value="DOG">DOG</option>
              <option value="CAT">CAT</option>
              <option value="SMALL">SMALL</option>
              <option value="PARENT">PARENT</option>
            </select>
            <input style={inputStyle} placeholder="Group (e.g. Food)" required value={form.group} onChange={(e) => setForm({ ...form, group: e.target.value })} />
            <input style={inputStyle} placeholder="Blurb" value={form.blurb} onChange={(e) => setForm({ ...form, blurb: e.target.value })} />
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 10 }}>
              <button type="button" onClick={() => setShowAdd(false)} style={{ padding: '8px 16px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer' }}>Cancel</button>
              <button type="submit" style={btnPrimary}>Save Category</button>
            </div>
          </form>
        </div>
      )}
      <div style={cardStyle}>
        {cats.slice((page - 1) * 10, page * 10).map((c) => (
          <div key={c.id} style={{ display: 'flex', justifyContent: 'space-between', padding: '8px 0', borderBottom: '1px solid #f1f5f9' }}>
            <span><strong>{c.name}</strong> ({c.slug})</span>
            <span style={{ color: '#64748b' }}>{c.pet} · {c.group}</span>
          </div>
        ))}
        <Pagination total={cats.length} page={page} onPage={setPage} />
      </div>
    </div>
  );
}

function OrdersView({ notify }) {
  const [orders, setOrders] = useState([]);
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(1);
  const load = () => api('/orders').then((r) => setOrders(r.items || r.orders || []));
  useEffect(() => { load(); }, []);

  const filtered = orders.filter((o) => {
    const q = search.trim().toLowerCase();
    return !q || (o.number || o.id || '').toLowerCase().includes(q) || (o.address?.name || '').toLowerCase().includes(q) || (o.status || '').toLowerCase().includes(q);
  });
  const paged = filtered.slice((page - 1) * 10, page * 10);

  return (
    <div>
      <div style={{ ...stickyHeader, display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
        <h1 style={{ margin: 0 }}>Orders ({filtered.length})</h1>
        <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
          <input style={{ ...inputStyle, width: 220 }} placeholder="Search order ID, customer, status..." value={search} onChange={(e) => { setSearch(e.target.value); setPage(1); }} />
          <button type="button" onClick={() => downloadCsv('orders-export.csv', [['orderId', 'customer', 'total', 'status', 'createdAt'], ...filtered.map((o) => [o.number || o.id, o.address?.name || 'Customer', o.total, o.status, o.createdAt])])} style={{ padding: '8px 12px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer', fontSize: 12 }}>Export CSV</button>
          <button style={btnPrimary} onClick={load}><RefreshCw size={15} /> Refresh</button>
        </div>
      </div>
      <div style={cardStyle}>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
          <thead>
            <tr style={{ textAlign: 'left', borderBottom: '1px solid #e2e8f0', color: '#64748b' }}>
              <th style={{ padding: 10 }}>Order ID</th>
              <th>Customer</th>
              <th>Products & Variants</th>
              <th>Total</th>
              <th>Status</th>
              <th>Timestamp</th>
            </tr>
          </thead>
          <tbody>
            {paged.map((o) => (
              <tr key={o.id} style={{ borderBottom: '1px solid #f1f5f9' }}>
                <td style={{ padding: 10, fontWeight: 700 }}>{o.number || o.id}</td>
                <td>{o.address?.name || 'Customer'}</td>
                <td style={{ fontSize: 13, padding: '8px 0' }}>
                  {(o.items && o.items.length > 0)
                    ? o.items.map((it, idx) => <div key={it.id || idx} style={{ marginBottom: 2 }}>{it.name} ({it.variantLabel}) × {it.qty}</div>)
                    : '—'}
                </td>
                <td>{formatINR(o.total)}</td>
                <td>
                  <span style={{ padding: '4px 10px', borderRadius: 999, fontSize: 12, fontWeight: 600, background: '#eff6ff', color: '#1d4ed8' }}>{o.status}</span>
                </td>
                <td style={{ fontSize: 12, color: '#64748b' }}>{o.createdAt ? new Date(o.createdAt).toLocaleString() : '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
        <Pagination total={filtered.length} page={page} onPage={setPage} />
      </div>
    </div>
  );
}

function TrackOrderView({ notify }) {
  const [orders, setOrders] = useState([]);
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(1);
  const load = () => api('/orders').then((r) => setOrders(r.items || r.orders || []));
  useEffect(() => { load(); }, []);

  const updateStatus = async (id, status) => {
    await api(`/orders/${id}`, { method: 'PATCH', body: { status } });
    notify('Delivery status updated');
    load();
  };

  const filtered = orders.filter((o) => {
    const q = search.trim().toLowerCase();
    return !q || (o.number || o.id || '').toLowerCase().includes(q) || (o.address?.name || '').toLowerCase().includes(q) || (o.address?.pincode || '').includes(q);
  });
  const paged = filtered.slice((page - 1) * 10, page * 10);

  return (
    <div>
      <div style={{ ...stickyHeader, display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
        <h1 style={{ margin: 0 }}>Track your order ({filtered.length})</h1>
        <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
          <input style={{ ...inputStyle, width: 220 }} placeholder="Search order, customer, pincode..." value={search} onChange={(e) => { setSearch(e.target.value); setPage(1); }} />
          <button type="button" onClick={() => downloadCsv('track-orders-export.csv', [['orderId', 'customer', 'pincode', 'amount', 'status', 'createdAt'], ...filtered.map((o) => [o.number || o.id, o.address?.name || 'Customer', o.address?.pincode || '', o.total, o.status, o.createdAt])])} style={{ padding: '8px 12px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer', fontSize: 12 }}>Export CSV</button>
          <button style={btnPrimary} onClick={load}><RefreshCw size={15} /> Refresh</button>
        </div>
      </div>
      <div style={cardStyle}>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
          <thead>
            <tr style={{ textAlign: 'left', borderBottom: '1px solid #e2e8f0', color: '#64748b' }}>
              <th style={{ padding: 10 }}>Order ID</th>
              <th>Customer</th>
              <th>Address</th>
              <th>Amount</th>
              <th>Timestamp</th>
              <th>Delivery Status</th>
            </tr>
          </thead>
          <tbody>
            {paged.map((o) => (
              <tr key={o.id} style={{ borderBottom: '1px solid #f1f5f9' }}>
                <td style={{ padding: 10, fontWeight: 700 }}>{o.number || o.id}</td>
                <td>{o.address?.name || 'Customer'}</td>
                <td style={{ fontSize: 12, color: '#475569', maxWidth: 280 }}>
                  {[o.address?.line1, o.address?.city, o.address?.state, o.address?.pincode].filter(Boolean).join(', ') || '—'}
                </td>
                <td>{formatINR(o.total)}</td>
                <td style={{ fontSize: 12, color: '#64748b' }}>{o.createdAt ? new Date(o.createdAt).toLocaleString() : '—'}</td>
                <td>
                  <select value={o.status} onChange={(e) => updateStatus(o.id, e.target.value)} style={{ padding: '4px 8px', borderRadius: 6 }}>
                    {['PENDING_PAYMENT', 'PLACED', 'PACKED', 'SHIPPED', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED'].map((s) => (
                      <option key={s} value={s}>{s}</option>
                    ))}
                  </select>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        <Pagination total={filtered.length} page={page} onPage={setPage} />
      </div>
    </div>
  );
}

function CustomersView({ notify }) {
  const [customers, setCustomers] = useState([]);
  const load = () => api('/customers').then((r) => setCustomers(r.items || r.customers || []));
  useEffect(() => { load(); }, []);

  const toggleBlock = async (c) => {
    await api(`/customers/${c.id}`, { method: 'PATCH', body: { isBlocked: !c.isBlocked } });
    notify(c.isBlocked ? 'Customer unblocked' : 'Customer blocked');
    load();
  };

  return (
    <div>
      <h1 style={{ marginTop: 0 }}>Customers ({customers.length})</h1>
      <div style={cardStyle}>
        {customers.map((c) => (
          <div key={c.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '10px 0', borderBottom: '1px solid #f1f5f9' }}>
            <div>
              <strong>{c.name || 'Customer'}</strong> · {c.phone} {c.email ? `· ${c.email}` : ''}
              <div style={{ fontSize: 12, color: '#64748b' }}>Points: {c.points}</div>
            </div>
            <button onClick={() => toggleBlock(c)} style={{ padding: '6px 12px', borderRadius: 8, border: '1px solid #cbd5e1', cursor: 'pointer' }}>
              {c.isBlocked ? 'Unblock' : 'Block'}
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}

function CouponsView({ notify }) {
  const [coupons, setCoupons] = useState([]);
  const [products, setProducts] = useState([]);
  const [form, setForm] = useState({ code: '', type: 'PERCENT', value: 10, minOrder: 49900, scope: 'ALL', scopeIds: [], isPublic: true, isActive: true });
  const load = () => {
    api('/coupons').then((r) => setCoupons(r.items || r.coupons || []));
    api('/products').then((r) => setProducts(r.items || r.products || [])).catch(() => { });
  };
  useEffect(() => { load(); }, []);

  const uploadImage = async (file, field) => {
    if (!file) return;
    const fd = new FormData();
    fd.append('file', file);
    try {
      const res = await fetch('/v1/admin/upload', { method: 'POST', credentials: 'include', body: fd });
      const data = await res.json();
      if (!res.ok) throw new Error(data?.error?.message || 'Upload failed');
      setForm((f) => ({ ...f, [field]: data.url }));
      notify('Image uploaded');
    } catch (err) {
      notify(err.message);
    }
  };

  const uploadVariantImages = async (files, idx) => {
    if (!files || files.length === 0) return;
    const urls = [];
    for (const file of files) {
      const fd = new FormData();
      fd.append('file', file);
      const res = await fetch('/v1/admin/upload', { method: 'POST', credentials: 'include', body: fd });
      const data = await res.json();
      if (res.ok && data.url) urls.push(data.url);
    }
    if (urls.length > 0) {
      setForm((f) => {
        const next = [...f.variants];
        const prevImgs = next[idx].images || (next[idx].imageUrl ? [next[idx].imageUrl] : []);
        const merged = [...prevImgs, ...urls];
        next[idx] = { ...next[idx], images: merged, imageUrl: merged[0] || '' };
        return { ...f, variants: next };
      });
      notify(`${urls.length} variant image(s) uploaded`);
    }
  };

  const [showAdd, setShowAdd] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [err, setErr] = useState('');
  const openEdit = (c) => {
    setEditingId(c.id);
    setForm({
      code: c.code || '', type: c.type || 'PERCENT', value: c.value ?? 10, minOrder: c.minOrder ?? 49900,
      buyQty: c.buyQty ?? 1, getQty: c.getQty ?? 1, scope: c.scope || 'ALL', scopeIds: c.scopeIds || [],
      firstOrderOnly: !!c.firstOrderOnly, badgeText: c.badgeText || '', isPublic: c.isPublic ?? true, isActive: c.isActive ?? true
    });
    setErr('');
    setShowAdd(true);
  };
  const create = async (e) => {
    e.preventDefault();
    setErr('');
    try {
      if (editingId) {
        await api(`/coupons/${editingId}`, { method: 'PUT', body: form });
        notify('Coupon updated');
      } else {
        await api('/coupons', { method: 'POST', body: form });
        notify('Coupon created');
      }
      setShowAdd(false);
      setEditingId(null);
      setForm({ code: '', type: 'PERCENT', value: 10, minOrder: 49900, buyQty: 1, getQty: 1, scope: 'ALL', scopeIds: [], firstOrderOnly: false, badgeText: '', isPublic: true, isActive: true });
      load();
    } catch (error) {
      setErr(error.message);
    }
  };

  const remove = async (id) => {
    await api(`/coupons/${id}`, { method: 'DELETE' });
    notify('Coupon deleted');
    load();
  };

  return (
    <div>
      <div style={{ ...stickyHeader, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h1 style={{ margin: 0 }}>Coupons ({coupons.length})</h1>
        <button style={btnPrimary} onClick={() => setShowAdd(true)}><Plus size={16} /> Add Coupon</button>
      </div>
      {showAdd && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(15,23,42,0.5)', display: 'grid', placeItems: 'center', zIndex: 100, padding: 16 }}>
          <form onSubmit={create} style={{ ...cardStyle, width: '100%', maxWidth: 480, display: 'grid', gap: 12 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h2 style={{ margin: 0, fontSize: 18 }}>Create Coupon</h2>
              <button type="button" onClick={() => setShowAdd(false)} style={{ background: 'none', border: 'none', fontSize: 20, cursor: 'pointer', color: '#64748b' }}>×</button>
            </div>
            {err && <div style={{ background: '#fee2e2', color: '#dc2626', padding: '8px 12px', borderRadius: 8, fontSize: 13 }}>{err}</div>}
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Coupon Code</label>
              <input style={inputStyle} placeholder="e.g. TAILS15" required value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value.toUpperCase() })} />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Discount Type</label>
              <select style={inputStyle} value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })}>
                <option value="PERCENT">Percentage (%)</option>
                <option value="FLAT">Flat</option>
                <option value="BXGY">Buy X Get Y</option>
              </select>
            </div>
            {form.type === 'BXGY' ? (
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                <div>
                  <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Buy Qty</label>
                  <input style={inputStyle} type="number" min="1" value={form.buyQty ?? 1} onChange={(e) => setForm({ ...form, buyQty: Number(e.target.value) })} />
                </div>
                <div>
                  <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Get Qty</label>
                  <input style={inputStyle} type="number" min="1" value={form.getQty ?? 1} onChange={(e) => setForm({ ...form, getQty: Number(e.target.value) })} />
                </div>
                <div style={{ gridColumn: '1 / -1' }}>
                  <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Applicable Product & Variant</label>
                  <select
                    style={inputStyle}
                    value={form.scopeIds?.[0] || ''}
                    onChange={(e) => setForm({ ...form, scope: e.target.value ? 'PRODUCT' : 'ALL', scopeIds: e.target.value ? [e.target.value] : [] })}
                  >
                    <option value="">All Products</option>
                    {products.map((p) => (
                      <option key={p.id} value={p.id}>
                        {p.name} ({(p.variants || []).map((v) => v.label).join(', ') || 'Default'})
                      </option>
                    ))}
                  </select>
                </div>
              </div>
            ) : (
              <div>
                <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>{form.type === 'PERCENT' ? 'Percentage (1-100)' : 'Flat Amount'}</label>
                <input style={inputStyle} type="number" required value={form.value} onChange={(e) => setForm({ ...form, value: Number(e.target.value) })} />
              </div>
            )}
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Refer / Badge Tag</label>
              <input style={inputStyle} placeholder="e.g. Refer & Earn" value={form.badgeText ?? ''} onChange={(e) => setForm({ ...form, badgeText: e.target.value })} />
            </div>
            <label style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 13 }}>
              <input type="checkbox" checked={!!form.firstOrderOnly} onChange={(e) => setForm({ ...form, firstOrderOnly: e.target.checked })} />
              First Order Only
            </label>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 10 }}>
              <button type="button" onClick={() => setShowAdd(false)} style={{ padding: '8px 16px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer' }}>Cancel</button>
              <button type="submit" style={btnPrimary}>Save Coupon</button>
            </div>
          </form>
        </div>
      )}
      <div style={cardStyle}>
        {coupons.map((c) => (
          <div key={c.id} style={{ display: 'flex', justifyContent: 'space-between', padding: '10px 0', borderBottom: '1px solid #f1f5f9' }}>
            <span><strong>{c.code}</strong> · {c.type} ({c.type === 'BXGY' ? `Buy ${c.buyQty ?? 1} Get ${c.getQty ?? 1}` : c.value}) {c.firstOrderOnly ? '· First Order' : ''} {c.badgeText ? `· ${c.badgeText}` : ''}</span>
            <div style={{ display: 'flex', gap: 10 }}>
              <button onClick={() => openEdit(c)} style={{ background: 'none', border: '1px solid #cbd5e1', borderRadius: 6, padding: '2px 8px', cursor: 'pointer', fontSize: 12 }}>Edit</button>
              <button onClick={() => remove(c.id)} style={{ background: 'none', border: 'none', color: '#dc2626', cursor: 'pointer' }}><Trash2 size={16} /></button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

function ReviewsView({ notify }) {
  const [reviews, setReviews] = useState([]);
  const load = () => api('/reviews').then((r) => setReviews(r.reviews || []));
  useEffect(() => { load(); }, []);

  const setStatus = async (id, status) => {
    await api(`/reviews/${id}`, { method: 'PATCH', body: { status } });
    notify(`Review ${status.toLowerCase()}`);
    load();
  };

  return (
    <div>
      <h1 style={{ marginTop: 0 }}>Reviews ({reviews.length})</h1>
      <div style={cardStyle}>
        {reviews.length === 0 && <div style={{ color: '#64748b' }}>No reviews yet.</div>}
        {reviews.map((r) => (
          <div key={r.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '10px 0', borderBottom: '1px solid #f1f5f9' }}>
            <div>
              <strong>{r.title}</strong> ({r.rating}★) · <span style={{ color: '#64748b' }}>{r.status}</span>
              <div style={{ fontSize: 13 }}>{r.body}</div>
            </div>
            <div style={{ display: 'flex', gap: 8 }}>
              <button onClick={() => setStatus(r.id, 'APPROVED')} style={{ padding: '4px 10px', borderRadius: 6, border: '1px solid #16a34a', color: '#16a34a', cursor: 'pointer' }}>Approve</button>
              <button onClick={() => setStatus(r.id, 'REJECTED')} style={{ padding: '4px 10px', borderRadius: 6, border: '1px solid #dc2626', color: '#dc2626', cursor: 'pointer' }}>Reject</button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

function MessagesView({ notify }) {
  const [messages, setMessages] = useState([]);
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(1);
  const load = () => api('/messages').then((r) => setMessages(r.items || r.messages || []));
  useEffect(() => { load(); }, []);

  const resolve = async (id) => {
    await api(`/messages/${id}`, { method: 'PATCH', body: { status: 'RESOLVED' } });
    notify('Inquiry marked as resolved');
    load();
  };

  const filtered = messages.filter((m) => {
    const q = search.trim().toLowerCase();
    return !q || (m.name || '').toLowerCase().includes(q) || (m.topic || '').toLowerCase().includes(q) || (m.email || '').toLowerCase().includes(q);
  });
  const paged = filtered.slice((page - 1) * 10, page * 10);

  return (
    <div>
      <div style={{ ...stickyHeader, display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
        <h1 style={{ margin: 0 }}>Contact Inquiries ({filtered.length})</h1>
        <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
          <input style={{ ...inputStyle, width: 220 }} placeholder="Search name, topic, email..." value={search} onChange={(e) => { setSearch(e.target.value); setPage(1); }} />
          <button type="button" onClick={() => downloadCsv('inquiries-export.csv', [['name', 'email', 'phone', 'topic', 'message', 'status', 'createdAt'], ...filtered.map((m) => [m.name, m.email || '', m.phone || '', m.topic, m.message, m.status, m.createdAt])])} style={{ padding: '8px 12px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer', fontSize: 12 }}>Export CSV</button>
          <button style={btnPrimary} onClick={load}><RefreshCw size={15} /> Refresh</button>
        </div>
      </div>
      <div style={cardStyle}>
        {paged.length === 0 && <div style={{ color: '#64748b' }}>No contact inquiries found.</div>}
        {paged.map((m) => (
          <div key={m.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', padding: '12px 0', borderBottom: '1px solid #f1f5f9', gap: 16 }}>
            <div>
              <div style={{ fontWeight: 700 }}>{m.name} · <span style={{ color: '#2438C8' }}>{m.topic}</span></div>
              <div style={{ fontSize: 12, color: '#64748b', marginTop: 2 }}>
                {m.email || '—'} · {m.phone || '—'} · {m.createdAt ? new Date(m.createdAt).toLocaleString() : ''}
              </div>
              <div style={{ fontSize: 14, marginTop: 6 }}>{m.message}</div>
            </div>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <span style={{ padding: '4px 10px', borderRadius: 999, fontSize: 12, fontWeight: 600, background: m.status === 'RESOLVED' ? '#dcfce7' : '#fef3c7', color: m.status === 'RESOLVED' ? '#166534' : '#92400e' }}>
                {m.status}
              </span>
              {m.status !== 'RESOLVED' && (
                <button onClick={() => resolve(m.id)} style={{ padding: '4px 10px', borderRadius: 6, border: '1px solid #16a34a', color: '#16a34a', background: '#fff', cursor: 'pointer', fontSize: 12 }}>
                  Mark Resolved
                </button>
              )}
            </div>
          </div>
        ))}
        <Pagination total={filtered.length} page={page} onPage={setPage} />
      </div>
    </div>
  );
}

function SettingsView({ notify }) {
  const [settings, setSettings] = useState(null);
  const [allProducts, setAllProducts] = useState([]);
  const [staff, setStaff] = useState([]);
  const [showAddStaff, setShowAddStaff] = useState(false);
  const [staffForm, setStaffForm] = useState({ email: '', name: '', password: '', role: 'STAFF', accessLevel: 'VIEW_EDIT', permissions: ['dashboard', 'products', 'inventory', 'orders', 'track-order'] });
  const loadStaff = () => api('/staff').then((r) => setStaff(r.staff || [])).catch(() => { });
  useEffect(() => {
    api('/settings').then((r) => setSettings(r.settings || r));
    api('/products').then((r) => setAllProducts(r.items || r.products || [])).catch(() => { });
    loadStaff();
  }, []);

  const save = async (e) => {
    e.preventDefault();
    await api('/settings', { method: 'PUT', body: settings });
    notify('Settings saved');
  };

  if (!settings) return <div>Loading...</div>;
  const l = settings.loyalty || {};
  const setL = (patch) => setSettings({ ...settings, ...patch, loyalty: { ...l, ...patch } });

  return (
    <div>
      <h1 style={{ marginTop: 0 }}>Store Settings</h1>
      <form onSubmit={save} style={{ display: 'grid', gap: 20, maxWidth: 720 }}>
        <div style={cardStyle}>
          <h2 style={{ marginTop: 0, fontSize: 16 }}>Admin Profile & Login Details</h2>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Admin Email</label>
              <input style={{ ...inputStyle, background: '#f8fafc' }} value="admin@gmail.com" readOnly />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Role</label>
              <input style={{ ...inputStyle, background: '#f8fafc' }} value="SUPER_ADMIN" readOnly />
            </div>
          </div>
        </div>

        <div style={cardStyle}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 10 }}>
            <h2 style={{ margin: 0, fontSize: 16 }}>Staff & Role Permissions (Super Admin)</h2>
            <button type="button" style={btnPrimary} onClick={() => setShowAddStaff(true)}><Plus size={15} /> Add Staff</button>
          </div>
          {showAddStaff && (
            <div style={{ position: 'fixed', inset: 0, background: 'rgba(15,23,42,0.5)', display: 'grid', placeItems: 'center', zIndex: 100, padding: 16 }}>
              <div style={{ ...cardStyle, width: '100%', maxWidth: 560, display: 'grid', gap: 12 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <h2 style={{ margin: 0, fontSize: 18 }}>Create Staff Credentials</h2>
                  <button type="button" onClick={() => setShowAddStaff(false)} style={{ background: 'none', border: 'none', fontSize: 20, cursor: 'pointer', color: '#64748b' }}>×</button>
                </div>
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                  <input style={inputStyle} placeholder="Staff Name" value={staffForm.name} onChange={(e) => setStaffForm({ ...staffForm, name: e.target.value })} />
                  <input style={inputStyle} placeholder="Email" value={staffForm.email} onChange={(e) => setStaffForm({ ...staffForm, email: e.target.value })} />
                  <input style={inputStyle} type="password" placeholder="Password" value={staffForm.password} onChange={(e) => setStaffForm({ ...staffForm, password: e.target.value })} />
                  <select style={inputStyle} value={staffForm.role} onChange={(e) => setStaffForm({ ...staffForm, role: e.target.value })}>
                    <option value="SUPER_ADMIN">SUPER_ADMIN</option>
                    <option value="ADMIN">ADMIN</option>
                    <option value="STAFF">STAFF</option>
                  </select>
                  <select style={{ ...inputStyle, gridColumn: '1 / -1' }} value={staffForm.accessLevel} onChange={(e) => setStaffForm({ ...staffForm, accessLevel: e.target.value })}>
                    <option value="VIEW">View Only</option>
                    <option value="VIEW_EDIT">View & Edit</option>
                    <option value="FULL">View, Edit & Delete</option>
                  </select>
                </div>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                  {NAV.map((n) => {
                    const checked = staffForm.permissions.includes(n.id);
                    return (
                      <label key={n.id} style={{ display: 'flex', alignItems: 'center', gap: 4, fontSize: 12, background: '#f8fafc', padding: '4px 8px', borderRadius: 6, border: '1px solid #e2e8f0' }}>
                        <input
                          type="checkbox"
                          checked={checked}
                          onChange={(e) => {
                            const next = e.target.checked ? [...staffForm.permissions, n.id] : staffForm.permissions.filter((x) => x !== n.id);
                            setStaffForm({ ...staffForm, permissions: next });
                          }}
                        />
                        {n.label}
                      </label>
                    );
                  })}
                </div>
                <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 10 }}>
                  <button type="button" onClick={() => setShowAddStaff(false)} style={{ padding: '8px 16px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer' }}>Cancel</button>
                  <button
                    type="button"
                    style={btnPrimary}
                    onClick={async () => {
                      try {
                        await api('/staff', { method: 'POST', body: staffForm });
                        notify('Staff account created');
                        setShowAddStaff(false);
                        setStaffForm({ email: '', name: '', password: '', role: 'STAFF', accessLevel: 'VIEW_EDIT', permissions: ['dashboard', 'products', 'inventory', 'orders', 'track-order'] });
                        loadStaff();
                      } catch (err) {
                        notify(err.message);
                      }
                    }}
                  >
                    Create Staff Credentials
                  </button>
                </div>
              </div>
            </div>
          )}
          <div style={{ marginTop: 14 }}>
            {staff.map((s) => (
              <div key={s.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '8px 0', borderBottom: '1px solid #f1f5f9', fontSize: 13 }}>
                <span><strong>{s.name}</strong> ({s.email})</span>
                <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                  <span style={{ padding: '2px 8px', borderRadius: 999, background: '#eff6ff', color: '#1d4ed8', fontWeight: 600, fontSize: 12 }}>{s.role}</span>
                  <button
                    type="button"
                    onClick={async () => {
                      try {
                        await api(`/staff/${s.id}`, { method: 'DELETE' });
                        notify('Staff removed');
                        loadStaff();
                      } catch (err) {
                        notify(err.message);
                      }
                    }}
                    style={{ background: 'none', border: 'none', color: '#dc2626', cursor: 'pointer' }}
                    title="Remove"
                  >
                    <Trash2 size={15} />
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>

        <div style={cardStyle}>
          <h2 style={{ marginTop: 0, fontSize: 16 }}>Delivery Details</h2>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 12 }}>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Free Shipping Minimum</label>
              <input style={inputStyle} type="number" value={settings.freeShippingMin ?? 49900} onChange={(e) => setSettings({ ...settings, freeShippingMin: Number(e.target.value) })} />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Serviceable Pincodes (leave empty for all)</label>
              <div style={{ display: 'flex', gap: 6, marginBottom: 6 }}>
                <input
                  id="new-pincode-input"
                  style={inputStyle}
                  placeholder="Add pincode (e.g. 560001)"
                  maxLength={6}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter') {
                      e.preventDefault();
                      const val = e.currentTarget.value.trim();
                      if (!/^\d{6}$/.test(val)) return;
                      const list = (settings.shipping?.serviceablePincodes ?? settings.serviceablePincodes ?? '').split(',').map((s) => s.trim()).filter(Boolean);
                      if (!list.includes(val)) {
                        const next = [...list, val].join(', ');
                        setSettings({ ...settings, serviceablePincodes: next, shipping: { ...(settings.shipping || {}), serviceablePincodes: next } });
                      }
                      e.currentTarget.value = '';
                    }
                  }}
                />
                <button
                  type="button"
                  style={{ padding: '8px 12px', borderRadius: 10, border: '1px solid #cbd5e1', background: '#fff', cursor: 'pointer', fontSize: 12, fontWeight: 600 }}
                  onClick={() => {
                    const el = document.getElementById('new-pincode-input');
                    const val = el?.value?.trim() || '';
                    if (!/^\d{6}$/.test(val)) return;
                    const list = (settings.shipping?.serviceablePincodes ?? settings.serviceablePincodes ?? '').split(',').map((s) => s.trim()).filter(Boolean);
                    if (!list.includes(val)) {
                      const next = [...list, val].join(', ');
                      setSettings({ ...settings, serviceablePincodes: next, shipping: { ...(settings.shipping || {}), serviceablePincodes: next } });
                    }
                    if (el) el.value = '';
                  }}
                >
                  Add
                </button>
              </div>
              {(() => {
                const list = (settings.shipping?.serviceablePincodes ?? settings.serviceablePincodes ?? '').split(',').map((s) => s.trim()).filter(Boolean);
                if (!list.length) return <div style={{ fontSize: 12, color: '#64748b' }}>All pincodes serviceable</div>;
                return (
                  <div style={{ display: 'flex', gap: 6 }}>
                    <select id="remove-pincode-select" style={inputStyle} defaultValue={list[0]}>
                      {list.map((pin) => (
                        <option key={pin} value={pin}>{pin}</option>
                      ))}
                    </select>
                    <button
                      type="button"
                      style={{ padding: '8px 12px', borderRadius: 10, border: '1px solid #fecaca', background: '#fef2f2', color: '#dc2626', cursor: 'pointer', fontSize: 12, fontWeight: 600 }}
                      onClick={() => {
                        const sel = document.getElementById('remove-pincode-select');
                        const val = sel?.value;
                        const next = list.filter((p) => p !== val).join(', ');
                        setSettings({ ...settings, serviceablePincodes: next, shipping: { ...(settings.shipping || {}), serviceablePincodes: next } });
                      }}
                    >
                      Remove
                    </button>
                  </div>
                );
              })()}
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Standard Shipping Fee</label>
              <input style={inputStyle} type="number" value={settings.shippingFee ?? 4900} onChange={(e) => setSettings({ ...settings, shippingFee: Number(e.target.value) })} />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Express Fee</label>
              <input style={inputStyle} type="number" value={settings.expressFee ?? 4900} onChange={(e) => setSettings({ ...settings, expressFee: Number(e.target.value) })} />
            </div>
          </div>
        </div>

        <div style={cardStyle}>
          <h2 style={{ marginTop: 0, fontSize: 16 }}>Reward Points</h2>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: 12 }}>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Points Earned Per Purchase (per ₹100)</label>
              <input style={inputStyle} type="number" min="0" value={l.earnRate ?? settings.loyaltyEarnRate ?? 1} onChange={(e) => setL({ earnRate: Number(e.target.value), loyaltyEarnRate: Number(e.target.value) })} />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Point Redemption Value (per point)</label>
              <input style={inputStyle} type="number" min="1" value={l.redeemValue ?? settings.loyaltyRedeemValue ?? 100} onChange={(e) => setL({ redeemValue: Number(e.target.value), loyaltyRedeemValue: Number(e.target.value) })} />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Point Min Value</label>
              <input style={inputStyle} type="number" min="0" value={l.pointMin ?? 0} onChange={(e) => setL({ pointMin: Number(e.target.value) })} />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Point Max Value</label>
              <input style={inputStyle} type="number" min="0" value={l.pointMax ?? 50000} onChange={(e) => setL({ pointMax: Number(e.target.value) })} />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Point Scope</label>
              <select style={inputStyle} value={l.pointScope ?? 'ALL'} onChange={(e) => setL({ pointScope: e.target.value })}>
                <option value="ALL">All Products</option>
                <option value="SELECTED">Selected Products</option>
              </select>
            </div>
            {(l.pointScope === 'SELECTED') && (
              <div style={{ gridColumn: '1 / -1', background: '#f8fafc', padding: 10, borderRadius: 10, maxHeight: 150, overflowY: 'auto' }}>
                <div style={{ fontSize: 12, fontWeight: 600, marginBottom: 6 }}>Select Products for Points</div>
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: 6 }}>
                  {allProducts.map((p) => {
                    const selectedIds = l.pointProductIds || [];
                    const checked = selectedIds.includes(p.id);
                    return (
                      <label key={p.id} style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: 12 }}>
                        <input
                          type="checkbox"
                          checked={checked}
                          onChange={(e) => {
                            const next = e.target.checked ? [...selectedIds, p.id] : selectedIds.filter((id) => id !== p.id);
                            setL({ pointProductIds: next });
                          }}
                        />
                        {p.name}
                      </label>
                    );
                  })}
                </div>
              </div>
            )}
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>New Customer / Referral Bonus Points</label>
              <input style={inputStyle} type="number" min="0" value={l.referralBonusPoints ?? settings.referralBonusPoints ?? 100} onChange={(e) => setL({ referralBonusPoints: Number(e.target.value) })} />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Referral Min Value</label>
              <input style={inputStyle} type="number" min="0" value={l.referralMin ?? 0} onChange={(e) => setL({ referralMin: Number(e.target.value) })} />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Referral Max Value</label>
              <input style={inputStyle} type="number" min="0" value={l.referralMax ?? 50000} onChange={(e) => setL({ referralMax: Number(e.target.value) })} />
            </div>
            <div>
              <label style={{ display: 'block', fontSize: 12, fontWeight: 600, marginBottom: 4 }}>Referral Scope</label>
              <select style={inputStyle} value={l.referralScope ?? 'ALL'} onChange={(e) => setL({ referralScope: e.target.value })}>
                <option value="ALL">All Products</option>
                <option value="SELECTED">Selected Products</option>
              </select>
            </div>
            {(l.referralScope === 'SELECTED') && (
              <div style={{ gridColumn: '1 / -1', background: '#f8fafc', padding: 10, borderRadius: 10, maxHeight: 150, overflowY: 'auto' }}>
                <div style={{ fontSize: 12, fontWeight: 600, marginBottom: 6 }}>Select Products for Referral</div>
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: 6 }}>
                  {allProducts.map((p) => {
                    const selectedIds = l.referralProductIds || [];
                    const checked = selectedIds.includes(p.id);
                    return (
                      <label key={p.id} style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: 12 }}>
                        <input
                          type="checkbox"
                          checked={checked}
                          onChange={(e) => {
                            const next = e.target.checked ? [...selectedIds, p.id] : selectedIds.filter((id) => id !== p.id);
                            setL({ referralProductIds: next });
                          }}
                        />
                        {p.name}
                      </label>
                    );
                  })}
                </div>
              </div>
            )}
          </div>
        </div>

        <div><button type="submit" style={btnPrimary}>Save Settings</button></div>
      </form>
    </div>
  );
}
