console.log("Hello World");

const API_BASE = 'http://localhost:2626';

const api = {
  async request(method, path, data = null, token = null) {
    const headers = { 'Content-Type': 'application/json' };
    if (token) headers['Authorization'] = `Bearer ${token}`;
    const res = await fetch(`${API_BASE}${path}`, {
      method, headers,
      body: data ? JSON.stringify(data) : undefined
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ error: 'Erreur réseau' }));
      throw new Error(err.error || `HTTP ${res.status}`);
    }
    if (res.status === 204) return null;
    return res.json();
  },
  get: (path, token) => api.request('GET', path, null, token),
  post: (path, data, token) => api.request('POST', path, data, token),
  patch: (path, data, token) => api.request('PATCH', path, data, token),
  delete: (path, token) => api.request('DELETE', path, null, token),
};

// ─── AUTH CONTEXT ─────────────────────────────────────────────────────────────
const AuthContext = React.createContext(null);
const useAuth = () => React.useContext(AuthContext);

function AuthProvider({ children }) {
  const [user, setUser] = React.useState(() => {
    try { return JSON.parse(localStorage.getItem('th_user')); } catch { return null; }
  });
  const [token, setToken] = React.useState(() => localStorage.getItem('th_token') || null);

  const login = (userData, tokenData) => {
    setUser(userData); setToken(tokenData);
    localStorage.setItem('th_user', JSON.stringify(userData));
    localStorage.setItem('th_token', tokenData);
  };
  const logout = () => {
    setUser(null); setToken(null);
    localStorage.removeItem('th_user'); localStorage.removeItem('th_token');
  };

  return React.createElement(AuthContext.Provider, { value: { user, token, login, logout } }, children);
}

// ─── ICONS (SVG inline) ───────────────────────────────────────────────────────
const Icon = {
  Ticket: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('path', { d: 'M15 5v2M15 11v2M15 17v2M5 5h14a2 2 0 012 2v3a2 2 0 000 4v3a2 2 0 01-2 2H5a2 2 0 01-2-2v-3a2 2 0 000-4V7a2 2 0 012-2z' })
  ),
  Users: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('path', { d: 'M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2' }),
    React.createElement('circle', { cx: 9, cy: 7, r: 4 }),
    React.createElement('path', { d: 'M23 21v-2a4 4 0 00-3-3.87M16 3.13a4 4 0 010 7.75' })
  ),
  Hotel: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('path', { d: 'M3 9l9-7 9 7v11a2 2 0 01-2 2H5a2 2 0 01-2-2z' }),
    React.createElement('polyline', { points: '9 22 9 12 15 12 15 22' })
  ),
  Chart: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('line', { x1: 18, y1: 20, x2: 18, y2: 10 }),
    React.createElement('line', { x1: 12, y1: 20, x2: 12, y2: 4 }),
    React.createElement('line', { x1: 6, y1: 20, x2: 6, y2: 14 })
  ),
  Plus: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2.5 },
    React.createElement('line', { x1: 12, y1: 5, x2: 12, y2: 19 }),
    React.createElement('line', { x1: 5, y1: 12, x2: 19, y2: 12 })
  ),
  Search: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('circle', { cx: 11, cy: 11, r: 8 }),
    React.createElement('line', { x1: 21, y1: 21, x2: 16.65, y2: 16.65 })
  ),
  X: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('line', { x1: 18, y1: 6, x2: 6, y2: 18 }),
    React.createElement('line', { x1: 6, y1: 6, x2: 18, y2: 18 })
  ),
  Check: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2.5 },
    React.createElement('polyline', { points: '20 6 9 17 4 12' })
  ),
  Arrow: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('polyline', { points: '9 18 15 12 9 6' })
  ),
  Back: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('polyline', { points: '15 18 9 12 15 6' })
  ),
  Clock: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('circle', { cx: 12, cy: 12, r: 10 }),
    React.createElement('polyline', { points: '12 6 12 12 16 14' })
  ),
  User: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('path', { d: 'M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2' }),
    React.createElement('circle', { cx: 12, cy: 7, r: 4 })
  ),
  Tag: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('path', { d: 'M20.59 13.41l-7.17 7.17a2 2 0 01-2.83 0L2 12V2h10l8.59 8.59a2 2 0 010 2.82z' }),
    React.createElement('line', { x1: 7, y1: 7, x2: 7.01, y2: 7 })
  ),
  Send: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('line', { x1: 22, y1: 2, x2: 11, y2: 13 }),
    React.createElement('polygon', { points: '22 2 15 22 11 13 2 9 22 2' })
  ),
  Star: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('polygon', { points: '12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2' })
  ),
  Shield: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('path', { d: 'M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z' })
  ),
  LogOut: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('path', { d: 'M9 21H5a2 2 0 01-2-2V5a2 2 0 012-2h4M16 17l5-5-5-5M21 12H9' })
  ),
  Refresh: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('polyline', { points: '23 4 23 10 17 10' }),
    React.createElement('path', { d: 'M20.49 15a9 9 0 11-2.12-9.36L23 10' })
  ),
  AlertCircle: () => React.createElement('svg', { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 },
    React.createElement('circle', { cx: 12, cy: 12, r: 10 }),
    React.createElement('line', { x1: 12, y1: 8, x2: 12, y2: 12 }),
    React.createElement('line', { x1: 12, y1: 16, x2: 12.01, y2: 16 })
  ),
};

// ─── HELPERS ──────────────────────────────────────────────────────────────────
const statusConfig = {
  OPEN:        { label: 'Ouvert',      cls: 'badge-yellow' },
  ASSIGNED:    { label: 'Assigné',     cls: 'badge-blue' },
  IN_PROGRESS: { label: 'En cours',    cls: 'badge-orange' },
  RESOLVED:    { label: 'Résolu',      cls: 'badge-green' },
  CLOSED:      { label: 'Fermé',       cls: 'badge-gray' },
};
const roleConfig = {
  SUPER_ADMIN: { label: 'Super Admin', cls: 'badge-purple' },
  HOTEL_ADMIN: { label: 'Admin',       cls: 'badge-blue' },
  TECHNICIAN:  { label: 'Technicien',  cls: 'badge-orange' },
  CLIENT:      { label: 'Client',      cls: 'badge-green' },
};
const planConfig = {
  BASIC:      { cls: 'badge plan-basic' },
  PRO:        { cls: 'badge plan-pro' },
  ENTERPRISE: { cls: 'badge plan-enterprise' },
};
const StatusBadge = ({ status }) => {
  const c = statusConfig[status] || { label: status, cls: 'badge-gray' };
  return React.createElement('span', { className: `badge ${c.cls}` }, c.label);
};
const RoleBadge = ({ role }) => {
  const c = roleConfig[role] || { label: role, cls: 'badge-gray' };
  return React.createElement('span', { className: `badge ${c.cls}` }, c.label);
};
const initials = (firstName = '', lastName = '') => `${firstName[0] || ''}${lastName[0] || ''}`.toUpperCase();
const avatarColors = ['#4F6EF7','#A855F7','#22C55E','#F97316','#EF4444','#3B82F6','#EAB308'];
const getAvatarColor = (str) => avatarColors[(str || '').charCodeAt(0) % avatarColors.length];
const fmtDate = (d) => d ? new Date(d).toLocaleDateString('fr-FR', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' }) : '—';
const fmtDateShort = (d) => d ? new Date(d).toLocaleDateString('fr-FR', { day: '2-digit', month: 'short' }) : '—';

// ─── MODAL ────────────────────────────────────────────────────────────────────
function Modal({ open, onClose, title, children, wide }) {
  if (!open) return null;
  return React.createElement('div', { className: 'modal-overlay', onClick: (e) => e.target === e.currentTarget && onClose() },
    React.createElement('div', { className: `modal ${wide ? 'modal-wide' : ''}` },
      React.createElement('div', { className: 'modal-header' },
        React.createElement('span', { className: 'modal-title' }, title),
        React.createElement('button', { className: 'modal-close', onClick: onClose }, React.createElement(Icon.X))
      ),
      children
    )
  );
}

// ─── LOGIN PAGE ───────────────────────────────────────────────────────────────
function LoginPage() {
  const { login } = useAuth();
  const [email, setEmail] = React.useState('');
  const [password, setPassword] = React.useState('');
  const [loading, setLoading] = React.useState(false);
  const [error, setError] = React.useState('');

  const demos = [
    { role: 'SUPER_ADMIN', email: 'superadmin@tickethotel.com', password: 'Admin1234!', label: 'Super Admin' },
    { role: 'HOTEL_ADMIN', email: 'marie.dupont@hoteldulac.fr', password: 'Admin1234!', label: 'Hotel Admin' },
    { role: 'TECHNICIAN', email: 'pierre.martin@hoteldulac.fr', password: 'Tech1234!', label: 'Technicien' },
    { role: 'CLIENT', email: 'jean.bernard@gmail.com', password: 'Client1234!', label: 'Client' },
  ];

  const handleLogin = async (e) => {
    e?.preventDefault();
    setLoading(true); setError('');
    try {
      const data = await api.post('/auth/login', { email, password });
      login({ email: data.email, role: data.role, hotelId: data.hotelId, firstName: data.firstName, lastName: data.lastName }, data.token);
    } catch (err) {
      setError(err.message || 'Connexion échouée');
    } finally { setLoading(false); }
  };

  return React.createElement('div', { className: 'login-page' },
    React.createElement('div', { className: 'login-bg' }),
    React.createElement('div', { className: 'login-card' },
      React.createElement('div', { className: 'login-logo' },
        React.createElement('h1', null, 'Ticket', React.createElement('span', null, 'Hotel')),
        React.createElement('p', null, 'Plateforme SaaS de gestion d\'incidents')
      ),
      error && React.createElement('div', { className: 'alert alert-error' }, React.createElement(Icon.AlertCircle), error),
      React.createElement('form', { onSubmit: handleLogin },
        React.createElement('div', { className: 'form-group' },
          React.createElement('label', { className: 'form-label' }, 'Email'),
          React.createElement('input', { className: 'form-input', type: 'email', placeholder: 'votre@email.com', value: email, onChange: (e) => setEmail(e.target.value), required: true })
        ),
        React.createElement('div', { className: 'form-group' },
          React.createElement('label', { className: 'form-label' }, 'Mot de passe'),
          React.createElement('input', { className: 'form-input', type: 'password', placeholder: '••••••••', value: password, onChange: (e) => setPassword(e.target.value), required: true })
        ),
        React.createElement('button', { type: 'submit', className: 'btn btn-primary', style: { width: '100%', justifyContent: 'center', padding: '11px' }, disabled: loading },
          loading ? React.createElement('span', { className: 'spinner', style: { width: 16, height: 16 } }) : 'Se connecter'
        )
      ),
      React.createElement('div', { className: 'login-demo' },
        React.createElement('p', null, 'Comptes de démonstration'),
        ...demos.map(d => React.createElement('div', { key: d.role, className: 'demo-item' },
          React.createElement('span', { style: { display: 'flex', alignItems: 'center', gap: 8 } },
            React.createElement(RoleBadge, { role: d.role }),
            React.createElement('span', { style: { color: 'var(--text2)', fontSize: 12 } }, d.email)
          ),
          React.createElement('button', { className: 'demo-fill', onClick: () => { setEmail(d.email); setPassword(d.password); } }, 'Remplir')
        ))
      )
    )
  );
}

// ─── MAIN APP ─────────────────────────────────────────────────────────────────
function AppInner() {
  const { user } = useAuth();
  const defaultPage = () => {
    if (!user) return 'login';
    if (user.role === 'SUPER_ADMIN') return 'hotels';
    if (user.role === 'HOTEL_ADMIN') return 'dashboard';
    return 'tickets';
  };
  const [page, setPage] = React.useState(defaultPage);

  React.useEffect(() => { setPage(defaultPage()); }, [user?.role]);

  if (!user) return React.createElement(LoginPage);

  return React.createElement('div', { className: 'app' },
    React.createElement('div', { className: 'main' },
      React.createElement('div', { className: 'topbar' },
        React.createElement('h2', null, 'TicketHotel'),
        React.createElement('div', { className: 'topbar-actions' },
          React.createElement('span', { style: { fontSize: 12, color: 'var(--text3)' } },
            'Connecté en tant que ', React.createElement('strong', { style: { color: 'var(--text2)' } }, user.firstName || user.email)
          )
        )
      ),
      React.createElement('div', { className: 'content' },
        React.createElement('div', { className: 'card' },
          React.createElement('div', { className: 'card-title' }, 'Bienvenue sur TicketHotel'),
          React.createElement('p', null, 'Votre application de gestion de tickets est prête !')
        )
      )
    )
  );
}

function App() {
  return React.createElement(AuthProvider, null, React.createElement(AppInner));
}

ReactDOM.createRoot(document.getElementById('root')).render(React.createElement(App));