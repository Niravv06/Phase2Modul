import { useEffect, useState } from 'react'
import axios from 'axios'
import { Link, Navigate, Outlet, Route, Routes, useLocation, useNavigate } from 'react-router-dom'
import { ArrowUpRight, Bell, ChevronDown, CircleHelp, LayoutDashboard, LogOut, Menu, Settings2, ShieldCheck, Sparkles, Target, WalletCards } from 'lucide-react'
import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { loginSchema, registerSchema } from './auth/schemas'
import type { LoginForm, RegisterForm } from './auth/schemas'
import { useAuth } from './auth/AuthContext'
import { Button, Card, Input, PageTitle, ThemeToggle } from './components/ui'
import { api } from './api/client'
import { CurrencySelect } from './components/CurrencySelect'
import Onboarding from './components/onboarding/Onboarding'
import GoalsPage from './components/goals/GoalsPage'

function ProtectedRoute() {
  const { user, loading } = useAuth()
  const location = useLocation()
  if (loading) return <div className="loading-screen">Preparing your financial workspace…</div>
  if (!user) return <Navigate to="/login" state={{ from: location }} replace />
  if (!user.onboardingCompleted && !location.pathname.startsWith('/onboarding') && !location.pathname.startsWith('/profile')) return <Navigate to="/onboarding" replace />
  return <Outlet />
}
function Shell() {
  const { user, logout } = useAuth()
  const [menuOpen, setMenuOpen] = useState(false)
  return <div className="app-shell">
    <aside className={`sidebar ${menuOpen ? 'sidebar-open' : ''}`}>
      <Link to="/" className="brand"><span className="brand-mark"><Sparkles size={18} /></span><span>finpilot<span className="brand-ai">.ai</span></span></Link>
      <div className="workspace-label">WORKSPACE</div>
      <nav className="nav-links"><Link to="/" className="nav-link"><LayoutDashboard size={18} />Overview</Link><Link to="/goals" className="nav-link"><Target size={18} />Goals</Link><Link to="/onboarding" className="nav-link"><WalletCards size={18} />Financial profile</Link><Link to="/profile" className="nav-link"><Settings2 size={18} />My account</Link></nav>
      <div className="sidebar-bottom"><Card className="upgrade-card"><span className="upgrade-icon"><Sparkles size={15} /></span><strong>Your money, in focus.</strong><p>Build a clearer picture of your financial future.</p><a href="#profile">Explore your profile <ArrowUpRight size={13} /></a></Card><a className="nav-link support-link" href="mailto:support@finpilot.ai"><CircleHelp size={17} />Help & support</a><div className="user-card"><div className="avatar">{user?.firstName?.[0] ?? 'F'}</div><div className="user-meta"><strong>{user?.firstName} {user?.lastName}</strong><span>{user?.email}</span></div><button className="icon-button" aria-label="Sign out" onClick={() => void logout()}><LogOut size={16} /></button></div></div>
    </aside>
    <main className="main-panel"><header className="topbar"><button className="icon-button mobile-menu" onClick={() => setMenuOpen(!menuOpen)} aria-label="Open menu"><Menu size={19} /></button><div className="breadcrumb">Personal finance <span>/</span> <b>Overview</b></div><div className="topbar-actions"><ThemeToggle /><button className="icon-button notification-button" aria-label="Notifications"><Bell size={18} /><i /></button><div className="topbar-divider" /><div className="topbar-user"><span>{user?.firstName}</span><ChevronDown size={14} /></div><div className="avatar avatar-small">{user?.firstName?.[0] ?? 'F'}</div></div></header><div className="content"><Outlet /></div></main>
  </div>
}
function AuthLayout({ children, subtitle }: { children: React.ReactNode; subtitle: string }) {
  return <div className="auth-page"><div className="auth-decoration"><div className="brand"><span className="brand-mark"><Sparkles size={18} /></span>finpilot<span className="brand-ai">.ai</span></div><div className="auth-message"><span className="eyebrow">YOUR FINANCES, WITH DIRECTION</span><h2>A little more clarity.<br />A lot more confidence.</h2><p>One thoughtful place to understand where you are — and where you could go.</p><div className="auth-art"><div className="art-orbit orbit-one" /><div className="art-orbit orbit-two" /><div className="art-core"><Sparkles size={25} /></div><div className="art-note"><span className="art-note-icon">↗</span><div><b>Looking ahead</b><small>Your next chapter starts here</small></div></div></div></div><span className="auth-footnote">A calmer relationship with money starts here.</span></div><div className="auth-form-side"><div className="auth-form-wrap"><div className="mobile-brand"><span className="brand-mark"><Sparkles size={16} /></span>finpilot<span className="brand-ai">.ai</span></div><p className="auth-subtitle">{subtitle}</p>{children}<p className="legal-note">By continuing, you agree to our <a href="#terms">Terms</a> and <a href="#privacy">Privacy Policy</a>.</p></div></div></div>
}
function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [error, setError] = useState('')
  const { register: field, handleSubmit, formState: { errors, isSubmitting } } = useForm<LoginForm>({ resolver: zodResolver(loginSchema) })
  const submit = async (values: LoginForm) => { setError(''); try { await login(values.email, values.password); navigate(location.state?.from?.pathname ?? '/', { replace: true }) } catch { setError('Unable to sign in. Check your email and password, then try again.') } }
  return <AuthLayout subtitle="Welcome back. Let’s pick up where you left off."><h1 className="auth-title">Sign in</h1><p className="auth-description">Your financial picture is right where you left it.</p><form className="auth-form" onSubmit={(e) => void handleSubmit(submit)(e)}><Input label="Email address" type="email" autoComplete="email" error={errors.email?.message} {...field('email')} /><Input label="Password" type="password" autoComplete="current-password" error={errors.password?.message} {...field('password')} /><div className="form-options"><label className="check-label"><input type="checkbox" /> Remember me</label><Link to="/forgot-password">Forgot password?</Link></div>{error && <p className="form-error">{error}</p>}<Button className="button-primary button-full" disabled={isSubmitting}>{isSubmitting ? 'Signing in…' : 'Sign in'} <ArrowUpRight size={16} /></Button></form><p className="auth-switch">New to FinPilot? <Link to="/register">Create an account</Link></p></AuthLayout>
}
function Register() {
  const { register } = useAuth(); const navigate = useNavigate()
  const [error, setError] = useState('')
  const { register: field, handleSubmit, formState: { errors, isSubmitting } } = useForm<RegisterForm>({ resolver: zodResolver(registerSchema) })
  const submit = async (values: RegisterForm) => { setError(''); try { await register(values.firstName, values.lastName, values.email, values.password); navigate('/verify-email?sent=1', { state: { email: values.email } }) } catch (error) { setError(axios.isAxiosError(error) && !error.response ? 'FinPilot’s service is unavailable. Please start the backend and try again.' : 'We couldn’t create your account. Check your details and try again.') } }
  return <AuthLayout subtitle="A clearer relationship with money starts here."><h1 className="auth-title">Create your account</h1><p className="auth-description">A few details, then your financial journey is yours to shape.</p><form className="auth-form" onSubmit={(e) => void handleSubmit(submit)(e)}><div className="form-row"><Input label="First name" autoComplete="given-name" error={errors.firstName?.message} {...field('firstName')} /><Input label="Last name" autoComplete="family-name" error={errors.lastName?.message} {...field('lastName')} /></div><Input label="Email address" type="email" autoComplete="email" error={errors.email?.message} {...field('email')} /><Input label="Password" type="password" autoComplete="new-password" error={errors.password?.message} {...field('password')} /><p className="field-hint">Use at least 8 characters with a number and a symbol.</p>{error && <p className="form-error">{error}</p>}<Button className="button-primary button-full" disabled={isSubmitting}>{isSubmitting ? 'Creating account…' : 'Create account'} <ArrowUpRight size={16} /></Button></form><p className="auth-switch">Already have an account? <Link to="/login">Sign in</Link></p></AuthLayout>
}
function SimpleAuth({ title, endpoint, bodyKey, label }: { title: string; endpoint: string; bodyKey: string; label: string }) {
  const [value, setValue] = useState(''); const [message, setMessage] = useState('')
  const submit = async (e: React.FormEvent) => { e.preventDefault(); try { await api.post(endpoint, { [bodyKey]: value }); setMessage('Request received. Check your email for next steps.') } catch { setMessage('We could not complete that request. Please try again.') } }
  return <AuthLayout subtitle="We’re here to help you get back on track."><h1 className="auth-title">{title}</h1><p className="auth-description">Enter your email address and we’ll send you a secure link.</p><form className="auth-form" onSubmit={(e) => void submit(e)}><Input label={label} type="email" value={value} onChange={(e) => setValue(e.target.value)} required />{message && <p className="form-hint">{message}</p>}<Button className="button-primary button-full">Continue <ArrowUpRight size={16} /></Button></form><p className="auth-switch"><Link to="/login">Back to sign in</Link></p></AuthLayout>
}
function Overview() {
  const { user } = useAuth()
  return <><PageTitle eyebrow="YOUR FINANCIAL OVERVIEW" title={`Good to have you here, ${user?.firstName}.`} action={<Button className="button-outline"><Sparkles size={15} /> Your financial profile</Button>} /><Card className="welcome-card"><div className="welcome-copy"><span className="welcome-tag"><Sparkles size={14} /> YOUR NEXT CHAPTER</span><h2>Your financial picture,<br />all in one place.</h2><p>A thoughtful first step makes everything else feel a little clearer.</p><Link className="button button-primary" to="/onboarding">Explore your profile <ArrowUpRight size={15} /></Link></div><div className="welcome-visual"><div className="welcome-orbit orbit-a" /><div className="welcome-orbit orbit-b" /><div className="welcome-coin"><Sparkles size={26} /></div><span className="float-label label-top">A fresh perspective</span><span className="float-label label-bottom">Your goals, your pace</span></div></Card><div className="section-heading"><div><span className="eyebrow">A GOOD PLACE TO START</span><h2>Small steps, clearer picture.</h2></div><span className="section-caption">A little progress adds up.</span></div><div className="insight-grid">{[{ icon: '01', title: 'Know where you stand', text: 'Bring income, spending and commitments into one simple view.', color: 'sage' }, { icon: '02', title: 'Make goals feel closer', text: 'Turn what matters to you into clear, manageable next steps.', color: 'sand' }, { icon: '03', title: 'See the whole picture', text: 'Get a thoughtful starting point shaped around your own situation.', color: 'lavender' }].map((item) => <Card className="insight-card" key={item.title}><span className={`insight-number ${item.color}`}>{item.icon}</span><h3>{item.title}</h3><p>{item.text}</p><Link to="/onboarding">Get started <ArrowUpRight size={14} /></Link></Card>)}</div><div className="dashboard-footnote"><ShieldCheck size={15} /><span>Built around your choices. Your financial information stays private.</span></div></>
}
function Profile() {
  const { user, logout, refreshUser } = useAuth()
  const [firstName, setFirstName] = useState(user?.firstName ?? '')
  const [lastName, setLastName] = useState(user?.lastName ?? '')
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [currency, setCurrency] = useState('INR')
  const [timezone, setTimezone] = useState('UTC')
  const [language, setLanguage] = useState('English')
  const [emailNotifications, setEmailNotifications] = useState(true)
  const [sessions, setSessions] = useState<Array<{ id: string; createdAt: string; userAgent?: string }>>([])
  const [notice, setNotice] = useState('')
  const [busy, setBusy] = useState(false)
  const refreshSessions = async () => { const { data } = await api.get('/users/me/sessions'); const page = data.data ?? data; setSessions(page.content ?? page) }
  useEffect(() => {
    void refreshSessions().catch(() => setNotice('Could not load active sessions.'))
    void api.get('/users/me').then(({ data }) => {
      const profile = data.data ?? data
      setFirstName(profile.firstName); setLastName(profile.lastName); setCurrency(profile.currency ?? 'INR')
      setTimezone(profile.timezone || 'UTC'); setEmailNotifications(profile.emailNotifications ?? true)
    }).catch(() => setNotice('Could not load your profile.'))
    void api.get('/onboarding/profile').then(({ data }) => {
      const profile = data.data ?? data
      const financialPreferences = profile.financialDetails?.preferences
      if (financialPreferences?.preferredLanguage) setLanguage(financialPreferences.preferredLanguage)
    }).catch(() => setNotice('Could not load your language preference.'))
  }, [])
  const saveProfile = async (e: React.FormEvent) => { e.preventDefault(); setNotice(''); try { await api.put('/users/me', { firstName, lastName }); await refreshUser(); setNotice('Your profile has been updated.') } catch { setNotice('We could not save your profile. Please try again.') } }
  const saveSettings = async (e: React.FormEvent) => { e.preventDefault(); setNotice(''); try { await api.put('/users/me/settings', { currency, emailNotifications, timezone }); await api.put('/onboarding/financial-preferences', { preferredLanguage: language }); setNotice('Your settings have been updated.') } catch { setNotice('We could not save your settings. Please try again.') } }
  const changePassword = async (e: React.FormEvent) => { e.preventDefault(); setBusy(true); setNotice(''); try { await api.put('/users/me/password', { currentPassword, newPassword }); await logout() } catch { setNotice('We could not update your password. Check your current password and try again.') } finally { setBusy(false) } }
  const revoke = async (id: string) => { try { await api.delete(`/users/me/sessions/${id}`); await refreshSessions(); setNotice('Session revoked.') } catch { setNotice('Could not revoke that session.') } }
  const removeAccount = async () => { if (!window.confirm('Delete your account and personal financial profile? This cannot be undone.')) return; try { await api.delete('/users/me'); await logout() } catch { setNotice('Could not delete the account. Please try again.') } }
  return <><PageTitle eyebrow="YOUR ACCOUNT" title="A little about you." /><div className="account-grid"><Card className="profile-card"><h2 className="account-section-title">Personal details</h2><p>Keep your personal details up to date.</p><form className="auth-form" onSubmit={(e) => void saveProfile(e)}><Input label="First name" value={firstName} onChange={(e) => setFirstName(e.target.value)} required /><Input label="Last name" value={lastName} onChange={(e) => setLastName(e.target.value)} required /><Input label="Email address" value={user?.email ?? ''} disabled /><Button className="button-primary">Save changes <ArrowUpRight size={15} /></Button></form></Card><Card className="profile-card"><h2 className="account-section-title">Preferences</h2><p>Choose how FinPilot keeps in touch.</p><form className="auth-form" onSubmit={(e) => void saveSettings(e)}><CurrencySelect label="Preferred currency" value={currency} onChange={setCurrency} /><label className="field"><span>Language</span><select className="input" value={language} onChange={(e) => setLanguage(e.target.value)}>{['English','Hindi','Arabic','French','Spanish','German','Portuguese'].map((value) => <option key={value}>{value}</option>)}</select></label><label className="check-label"><input type="checkbox" checked={emailNotifications} onChange={(e) => setEmailNotifications(e.target.checked)} /> Email updates</label><Input label="Device timezone" value={timezone} onChange={(e) => setTimezone(e.target.value)} /><button type="button" className="text-button" onClick={() => setTimezone((() => { try { return Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC' } catch { return 'UTC' } })())}>Detect my timezone again</button><Button className="button-primary">Save preferences <ArrowUpRight size={15} /></Button></form></Card><Card className="profile-card"><h2 className="account-section-title">Change password</h2><p>Changing your password will sign out all active sessions.</p><form className="auth-form" onSubmit={(e) => void changePassword(e)}><Input label="Current password" type="password" autoComplete="current-password" value={currentPassword} onChange={(e) => setCurrentPassword(e.target.value)} required /><Input label="New password" type="password" autoComplete="new-password" minLength={8} value={newPassword} onChange={(e) => setNewPassword(e.target.value)} required /><Button className="button-primary" disabled={busy}>{busy ? 'Updating…' : 'Update password'}</Button></form></Card><Card className="profile-card"><div className="session-heading"><div><h2 className="account-section-title">Active sessions</h2><p>Review and revoke sessions using your account.</p></div><button className="text-button" onClick={() => void refreshSessions()}>Refresh</button></div>{sessions.length === 0 ? <p>No active sessions found.</p> : <div className="session-list">{sessions.map((session) => <div className="session-row" key={session.id}><div><strong>{session.userAgent || 'Signed-in device'}</strong><span>Started {new Date(session.createdAt).toLocaleString()}</span></div><button className="text-button danger-text" onClick={() => void revoke(session.id)}>Revoke</button></div>)}</div>}</Card></div>{notice && <p className="account-notice" role="status">{notice}</p>}<button className="delete-account" onClick={() => void removeAccount()}>Delete my account</button></>
}
function VerifyEmail() {
  const [message, setMessage] = useState('Check your email for a verification link.')
  const location = useLocation()
  const [email, setEmail] = useState((location.state as { email?: string } | null)?.email ?? '')
  useEffect(() => { const token = new URLSearchParams(location.search).get('token'); if (token) void api.get('/auth/verify-email', { params: { token } }).then(() => setMessage('Your email is verified. You can now sign in.')).catch(() => setMessage('This verification link is invalid or expired.')) }, [])
  const resend = async (event: React.FormEvent) => { event.preventDefault(); try { await api.post('/auth/resend-verification', { email }); setMessage('If your account needs verification, a fresh link is on its way.') } catch { setMessage('We could not resend the link. Please try again later.') } }
  return <AuthLayout subtitle="A quick check to keep your account yours."><div className="result-symbol"><ShieldCheck size={26} /></div><h1 className="auth-title">Check your inbox</h1><p className="auth-description">{message}</p><form className="auth-form" onSubmit={(event) => void resend(event)}><Input label="Email address" type="email" autoComplete="email" value={email} onChange={(event) => setEmail(event.target.value)} required /><Button className="button-primary button-full">Resend verification email</Button></form><p className="auth-switch">Already verified? <Link to="/login">Sign in</Link></p></AuthLayout>
}
function ResetPassword() {
  const [password, setPassword] = useState(''); const [message, setMessage] = useState('')
  const token = new URLSearchParams(location.search).get('token') ?? ''
  const submit = async (e: React.FormEvent) => { e.preventDefault(); try { await api.post('/auth/reset-password', { token, newPassword: password }); setMessage('Your password has been updated. You can now sign in.') } catch { setMessage('This reset link is invalid or expired. Request a new one and try again.') } }
  return <AuthLayout subtitle="Choose a new password to secure your account."><h1 className="auth-title">Choose a new password</h1><p className="auth-description">Use at least eight characters for your new password.</p><form className="auth-form" onSubmit={(e) => void submit(e)}><Input label="New password" type="password" autoComplete="new-password" minLength={8} value={password} onChange={(e) => setPassword(e.target.value)} required />{message && <p className="form-hint">{message}</p>}<Button className="button-primary button-full">Update password <ArrowUpRight size={16} /></Button></form><p className="auth-switch"><Link to="/login">Back to sign in</Link></p></AuthLayout>
}
function App() {
  return <Routes><Route path="/login" element={<Login />} /><Route path="/register" element={<Register />} /><Route path="/forgot-password" element={<SimpleAuth title="Let’s get you back in" endpoint="/auth/forgot-password" bodyKey="email" label="Email address" />} /><Route path="/reset-password" element={<ResetPassword />} /><Route path="/verify-email" element={<VerifyEmail />} /><Route element={<ProtectedRoute />}><Route element={<Shell />}><Route path="/" element={<Overview />} /><Route path="/goals" element={<GoalsPage />} /><Route path="/goals/:goalId" element={<GoalsPage />} /><Route path="/onboarding" element={<Onboarding />} /><Route path="/profile" element={<Profile />} /></Route></Route><Route path="*" element={<Navigate to="/" replace />} /></Routes>
}
export default App
