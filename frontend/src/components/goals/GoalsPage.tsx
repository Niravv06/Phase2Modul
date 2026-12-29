import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import {
  ArrowLeft, CalendarDays, Car, Check, ChevronRight, CircleCheck, Clock3,
  GraduationCap, Heart, House, Lightbulb, Pencil, Plane, Plus, Shield, Smartphone,
  Sparkles, Target, Trash2, Trophy, Wallet, X,
} from 'lucide-react'
import type { LucideIcon } from 'lucide-react'
import {
  Bar, BarChart, CartesianGrid, Cell, Legend, Line, LineChart, Pie, PieChart,
  ResponsiveContainer, Tooltip, XAxis, YAxis,
} from 'recharts'
import { api } from '../../api/client'
import { Button, Card, Input, Modal, PageTitle } from '../ui'
import './goals.css'

type Contribution = {
  id: string
  amount: number
  contributionDate: string
  note: string | null
  createdAt: string
}

type Goal = {
  id: string
  type: string
  name: string
  targetAmount: number
  targetDate: string
  startingAmount: number
  savedAmount: number
  amountLeft: number
  monthlyNeeded: number
  priority: 'LOW' | 'MEDIUM' | 'HIGH'
  lifecycleStatus: 'ACTIVE' | 'PAUSED' | 'COMPLETED'
  progressStatus: 'Ahead' | 'On track' | 'Behind' | 'Completed'
  nextStep: string
  daysLeft: number
  overdue: boolean
  createdAt: string
  contributions: Contribution[]
}

type GoalsOverview = {
  goals: Goal[]
  currency: string
  totalTarget: number
  totalSaved: number
  overallProgress: number
  nextDeadline: string | null
  monthlySurplus: number
  totalMonthlyNeeded: number
  affordabilityStatus: 'ON_TRACK' | 'TIGHT' | 'NOT_POSSIBLE_YET'
  affordabilityMessage: string
  suggestedSmallerTarget: number | null
  suggestedLaterDate: string | null
}

type ApiEnvelope<T> = { data: T }
type UserProfile = { currency?: string | null }
type GoalDraft = {
  type: string
  name: string
  targetAmount: string
  targetDate: string
  startingAmount: string
  priority: 'LOW' | 'MEDIUM' | 'HIGH'
}
type ContributionDraft = { amount: string; contributionDate: string; note: string }
type GoalType = { name: string; icon: LucideIcon }
type ModalState =
  | { kind: 'goal'; goal?: Goal }
  | { kind: 'contribution'; goal: Goal }
  | { kind: 'contribution-edit'; goal: Goal; contribution: Contribution }
  | null

const goalTypes: GoalType[] = [
  { name: 'Emergency fund', icon: Shield },
  { name: 'Bike/Car', icon: Car },
  { name: 'Home', icon: House },
  { name: 'Education', icon: GraduationCap },
  { name: 'Travel', icon: Plane },
  { name: 'Wedding', icon: Heart },
  { name: 'Gadget', icon: Smartphone },
  { name: 'Custom', icon: Sparkles },
]
const chartColors = ['#71956d', '#d4a66a', '#8e83aa', '#6d9aa0', '#c57968', '#9aa65e', '#6684ae', '#b47c9f']
const milestoneMarks = [25, 50, 75, 100]

function localDate(date = new Date()) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function futureDate(months: number) {
  const date = new Date()
  date.setDate(1)
  date.setMonth(date.getMonth() + months)
  const lastDay = new Date(date.getFullYear(), date.getMonth() + 1, 0).getDate()
  date.setDate(Math.min(new Date().getDate(), lastDay))
  return localDate(date)
}

function formatMoney(value: number, currency: string) {
  const resolvedCurrency = currency || 'INR'
  try {
    return new Intl.NumberFormat(resolvedCurrency === 'INR' ? 'en-IN' : undefined, {
      style: 'currency',
      currency: resolvedCurrency,
      minimumFractionDigits: resolvedCurrency === 'INR' ? 0 : undefined,
      maximumFractionDigits: 2,
    }).format(Number(value) || 0)
  } catch {
    return `${resolvedCurrency} ${(Number(value) || 0).toFixed(2)}`
  }
}

function currencySymbol(currency: string) {
  try {
    return new Intl.NumberFormat(undefined, { style: 'currency', currency, maximumFractionDigits: 0 })
      .formatToParts(1).find((part) => part.type === 'currency')?.value ?? currency
  } catch {
    return currency
  }
}

function formatDate(value: string | null) {
  if (!value) return 'No active deadlines'
  const date = new Date(`${value}T00:00:00`)
  return Number.isNaN(date.getTime()) ? value : date.toLocaleDateString(undefined, {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  })
}

function progressValue(goal: Goal) {
  if (goal.targetAmount <= 0) return 0
  return Math.min(100, (goal.savedAmount / goal.targetAmount) * 100)
}

function nextStep(goal: Goal, currency: string) {
  if (goal.lifecycleStatus === 'COMPLETED' || goal.progressStatus === 'Completed') {
    return 'Celebrate this milestone and choose what is next.'
  }
  if (goal.lifecycleStatus === 'PAUSED') return 'Resume this goal when you are ready.'
  if (goal.progressStatus === 'Ahead') return 'Keep your current saving pace.'
  if (goal.overdue || goal.progressStatus === 'Behind') {
    return `Save ${formatMoney(goal.monthlyNeeded, currency)} each month or choose a later date.`
  }
  return `Set aside ${formatMoney(goal.monthlyNeeded, currency)} each month to stay on track.`
}

function unwrap<T>(response: ApiEnvelope<T>) {
  return response.data
}

function StatusBadge({ status }: { status: string }) {
  const className = status.toLowerCase().replace(/ /g, '-')
  return <span className={`goal-status goal-status-${className}`}>{status}</span>
}

function ProgressRing({ percent, size = 92, large = false }: { percent: number; size?: number; large?: boolean }) {
  const stroke = large ? 9 : 7
  const radius = 42
  const circumference = 2 * Math.PI * radius
  const value = Math.min(100, Math.max(0, percent))
  return <svg className={`goal-ring ${large ? 'goal-ring-large' : ''}`} width={size} height={size} viewBox="0 0 100 100" role="img" aria-label={`${Math.round(value)} percent saved`}>
    <circle className="goal-ring-track" cx="50" cy="50" r={radius} fill="none" strokeWidth={stroke} />
    <circle className="goal-ring-value" cx="50" cy="50" r={radius} fill="none" strokeWidth={stroke}
      strokeDasharray={`${circumference * value / 100} ${circumference}`}
      transform="rotate(-90 50 50)" />
    <text className="goal-ring-number" x="50" y={large ? '48' : '47'} textAnchor="middle">{Math.round(value)}%</text>
    {large && <text className="goal-ring-caption" x="50" y="61" textAnchor="middle">SAVED</text>}
  </svg>
}

function GoalEditor({ goal, currency, onSave, onClose }: {
  goal?: Goal
  currency: string
  onSave: (draft: GoalDraft) => Promise<void>
  onClose: () => void
}) {
  const [draft, setDraft] = useState<GoalDraft>(() => ({
    type: goal?.type ?? 'Emergency fund',
    name: goal?.name ?? 'Emergency fund',
    targetAmount: goal ? String(goal.targetAmount) : '',
    targetDate: goal?.targetDate ?? futureDate(12),
    startingAmount: goal ? String(goal.startingAmount) : '0',
    priority: goal?.priority ?? 'MEDIUM',
  }))
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  const chooseType = (type: string) => setDraft((current) => ({
    ...current,
    type,
    name: type === 'Custom' ? (current.type === 'Custom' ? current.name : 'My custom goal') : type,
  }))

  const submit = async (event: React.FormEvent) => {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      await onSave(draft)
      onClose()
    } catch {
      setError('We could not save this goal. Please check the details and try again.')
    } finally {
      setBusy(false)
    }
  }

  return <Modal open onClose={onClose} title={goal ? 'Edit your goal' : 'Start a new goal'}>
    <form className="goal-form" onSubmit={(event) => void submit(event)}>
      <div className="goal-template-grid" aria-label="Choose a goal type">
        {goalTypes.map(({ name, icon: Icon }) => <button type="button" key={name}
          className={`goal-template ${draft.type === name ? 'goal-template-selected' : ''}`}
          aria-pressed={draft.type === name} onClick={() => chooseType(name)}>
          <Icon size={17} /><strong>{name}</strong>
        </button>)}
      </div>
      <Input label="Goal name" value={draft.name}
        onChange={(event) => setDraft({ ...draft, name: event.target.value })} maxLength={160} required />
      <div className="goal-form-row">
        <Input label={`Target amount (${currencySymbol(currency)})`} type="number" min="0.01" step="0.01" required
          value={draft.targetAmount} onChange={(event) => setDraft({ ...draft, targetAmount: event.target.value })} />
        <Input label="Target date" type="date" required value={draft.targetDate}
          onChange={(event) => setDraft({ ...draft, targetDate: event.target.value })} />
      </div>
      <div className="goal-form-row">
        <Input label={`Starting saved amount (${currencySymbol(currency)})`} type="number" min="0" step="0.01"
          value={draft.startingAmount} onChange={(event) => setDraft({ ...draft, startingAmount: event.target.value })} />
        <label className="field"><span>Priority</span>
          <select className="input" value={draft.priority}
            onChange={(event) => setDraft({ ...draft, priority: event.target.value as GoalDraft['priority'] })}>
            <option value="HIGH">High</option><option value="MEDIUM">Medium</option><option value="LOW">Low</option>
          </select>
        </label>
      </div>
      <p className="goal-field-hint">New contributions are tracked separately from your starting amount.</p>
      {error && <p className="goal-form-error" role="alert">{error}</p>}
      <div className="goal-form-actions">
        <Button type="button" className="button-quiet" onClick={onClose}>Cancel</Button>
        <Button className="button-primary" disabled={busy}>{busy ? 'Saving…' : goal ? 'Save changes' : 'Create goal'}</Button>
      </div>
    </form>
  </Modal>
}

function ContributionEditor({ contribution, currency, onSave, onClose }: {
  contribution?: Contribution
  currency: string
  onSave: (draft: ContributionDraft) => Promise<void>
  onClose: () => void
}) {
  const [draft, setDraft] = useState<ContributionDraft>({
    amount: contribution ? String(contribution.amount) : '',
    contributionDate: contribution?.contributionDate ?? localDate(),
    note: contribution?.note ?? '',
  })
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const submit = async (event: React.FormEvent) => {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      await onSave(draft)
      onClose()
    } catch {
      setError('We could not save this contribution. Please try again.')
    } finally {
      setBusy(false)
    }
  }
  return <Modal open onClose={onClose} title={contribution ? 'Edit contribution' : 'Add money'}>
    <form className="goal-form" onSubmit={(event) => void submit(event)}>
      <Input label={`Amount (${currencySymbol(currency)})`} type="number" min="0.01" step="0.01" required value={draft.amount}
        onChange={(event) => setDraft({ ...draft, amount: event.target.value })} />
      <Input label="Date" type="date" max={localDate()} required value={draft.contributionDate}
        onChange={(event) => setDraft({ ...draft, contributionDate: event.target.value })} />
      <Input label="Note (optional)" maxLength={240} value={draft.note}
        onChange={(event) => setDraft({ ...draft, note: event.target.value })} />
      {error && <p className="goal-form-error" role="alert">{error}</p>}
      <div className="goal-form-actions">
        <Button type="button" className="button-quiet" onClick={onClose}>Cancel</Button>
        <Button className="button-primary" disabled={busy}>{busy ? 'Saving…' : contribution ? 'Save changes' : 'Add money'}</Button>
      </div>
    </form>
  </Modal>
}

function GoalCard({ goal, currency, onAddMoney }: {
  goal: Goal
  currency: string
  onAddMoney: (goal: Goal) => void
}) {
  const Icon = goalTypes.find((type) => type.name === goal.type)?.icon ?? Target
  const percent = progressValue(goal)
  const complete = goal.lifecycleStatus === 'COMPLETED' || goal.progressStatus === 'Completed'
  return <Card className="goal-card">
    <div className="goal-card-top">
      <div className="goal-card-icon"><Icon size={20} /></div>
      <div className="goal-card-statuses">
        {goal.lifecycleStatus === 'PAUSED' && <StatusBadge status="Paused" />}
        <StatusBadge status={goal.progressStatus} />
      </div>
    </div>
    <Link to={`/goals/${goal.id}`} className="goal-card-title">{goal.name}<ChevronRight size={16} /></Link>
    <div className="goal-card-progress">
      <ProgressRing percent={percent} />
      <div className="goal-card-amounts">
        <strong>{formatMoney(goal.savedAmount, currency)}</strong>
        <span>of {formatMoney(goal.targetAmount, currency)}</span>
        <small>{formatMoney(goal.amountLeft, currency)} left</small>
      </div>
    </div>
    <div className="goal-card-footer">
      <span><CalendarDays size={14} />{goal.overdue ? 'Past due' : `${goal.daysLeft} days left`}</span>
      <span><Wallet size={14} />{goal.priority.toLowerCase()} priority</span>
    </div>
    <p className="goal-next-step"><Lightbulb size={14} />{nextStep(goal, currency)}</p>
    {!complete && <Button className="button-outline goal-card-action" onClick={() => onAddMoney(goal)}>
      <Plus size={15} /> Add money
    </Button>}
  </Card>
}

function buildPlanChart(goal: Goal) {
  const startDate = new Date(goal.createdAt)
  startDate.setDate(1)
  const deadline = new Date(`${goal.targetDate}T00:00:00`)
  const endDate = new Date(Math.max(Date.now(), deadline.getTime()))
  const monthCount = Math.max(1, (endDate.getFullYear() - startDate.getFullYear()) * 12 + endDate.getMonth() - startDate.getMonth())
  const step = Math.max(1, Math.ceil(monthCount / 36))
  const points: Array<{ month: string; planned: number; actual: number }> = []
  const orderedContributions = [...goal.contributions].sort((a, b) => a.contributionDate.localeCompare(b.contributionDate))
  const deadlineDays = (deadline.getTime() - startDate.getTime()) / 86400000
  const totalDays = Math.max(1, deadlineDays)
  for (let index = 0; index <= monthCount; index += step) {
    const month = new Date(startDate.getFullYear(), startDate.getMonth() + index, 1)
    const monthEnd = new Date(month.getFullYear(), month.getMonth() + 1, 0)
    const progressDays = deadlineDays <= 0 ? totalDays : Math.max(0, Math.min(
      (monthEnd.getTime() - startDate.getTime()) / 86400000, deadlineDays,
    ))
    const planned = goal.startingAmount + Math.max(0, goal.targetAmount - goal.startingAmount) * Math.min(1, progressDays / totalDays)
    const actual = goal.startingAmount + orderedContributions
      .filter((item) => item.contributionDate <= localDate(monthEnd))
      .reduce((sum, item) => sum + item.amount, 0)
    points.push({ month: month.toLocaleDateString(undefined, { month: 'short', year: '2-digit' }), planned, actual })
  }
  if (points.length === 0 || points[points.length - 1].actual !== goal.savedAmount) {
    points.push({ month: 'Today', planned: goal.targetAmount * progressValue(goal) / 100, actual: goal.savedAmount })
  }
  return points
}

function buildContributionChart(goal: Goal) {
  const totalMonths = Math.min(12, Math.max(1,
    (new Date().getFullYear() - new Date(goal.createdAt).getFullYear()) * 12
      + new Date().getMonth() - new Date(goal.createdAt).getMonth() + 1))
  const now = new Date()
  return Array.from({ length: totalMonths }, (_, index) => {
    const month = new Date(now.getFullYear(), now.getMonth() - totalMonths + index + 1, 1)
    const key = `${month.getFullYear()}-${String(month.getMonth() + 1).padStart(2, '0')}`
    const amount = goal.contributions
      .filter((item) => item.contributionDate.startsWith(key))
      .reduce((sum, item) => sum + item.amount, 0)
    return { month: month.toLocaleDateString(undefined, { month: 'short' }), amount }
  })
}

function GoalsDetail({ goal, currency, onAddMoney, onEdit, onDelete, onStatus, onEditContribution, onDeleteContribution }: {
  goal: Goal
  currency: string
  onAddMoney: (goal: Goal) => void
  onEdit: (goal: Goal) => void
  onDelete: (goal: Goal) => void
  onStatus: (goal: Goal, status: Goal['lifecycleStatus']) => void
  onEditContribution: (goal: Goal, contribution: Contribution) => void
  onDeleteContribution: (goal: Goal, contribution: Contribution) => void
}) {
  const Icon = goalTypes.find((type) => type.name === goal.type)?.icon ?? Target
  const percent = progressValue(goal)
  const complete = goal.lifecycleStatus === 'COMPLETED' || goal.progressStatus === 'Completed'
  const planChart = useMemo(() => buildPlanChart(goal), [goal])
  const contributionChart = useMemo(() => buildContributionChart(goal), [goal])
  return <div className="goal-detail">
    <Link to="/goals" className="goal-back-link"><ArrowLeft size={15} /> All goals</Link>
    <PageTitle eyebrow="YOUR GOALS" title={goal.name} action={<div className="goal-detail-actions">
      <Button className="button-outline" onClick={() => onEdit(goal)}><Pencil size={14} /> Edit</Button>
      {!complete && goal.lifecycleStatus === 'ACTIVE' && <Button className="button-outline" onClick={() => onStatus(goal, 'PAUSED')}>Pause</Button>}
      {!complete && goal.lifecycleStatus === 'PAUSED' && <Button className="button-outline" onClick={() => onStatus(goal, 'ACTIVE')}>Resume</Button>}
      {!complete && <Button className="button-primary" onClick={() => onStatus(goal, 'COMPLETED')}><Check size={14} /> Complete</Button>}
      <Button className="button-quiet goal-delete-button" aria-label="Delete goal" onClick={() => onDelete(goal)}><Trash2 size={15} /></Button>
    </div>} />
    <Card className="goal-detail-hero">
      <div className="goal-detail-ring"><ProgressRing percent={percent} size={190} large /></div>
      <div className="goal-detail-summary">
        <div className="goal-detail-kicker"><span className="goal-card-icon"><Icon size={19} /></span><span>{goal.type}</span>
          {goal.lifecycleStatus === 'PAUSED' && <StatusBadge status="Paused" />}
          <StatusBadge status={goal.progressStatus} />
        </div>
        <h2>{formatMoney(goal.savedAmount, currency)} <small>saved</small></h2>
        <p>of {formatMoney(goal.targetAmount, currency)} target</p>
        <div className="goal-detail-stats">
          <div><span>Still to save</span><strong>{formatMoney(goal.amountLeft, currency)}</strong></div>
          <div><span>Monthly needed</span><strong>{formatMoney(goal.monthlyNeeded, currency)}</strong></div>
          <div><span>Target date</span><strong>{formatDate(goal.targetDate)}</strong></div>
        </div>
        <p className="goal-next-step"><Lightbulb size={15} />{nextStep(goal, currency)}</p>
      </div>
    </Card>
    <Card className="goal-milestone-card">
      <div className="goal-section-heading"><div><span className="eyebrow">SMALL STEPS ADD UP</span><h2>Your milestones</h2></div><span>{Math.round(percent)}% complete</span></div>
      <div className="goal-milestone-track" aria-label="Goal milestones">
        <div className="goal-milestone-line"><span style={{ width: `${Math.min(100, percent)}%` }} /></div>
        {milestoneMarks.map((mark) => <div className={`goal-milestone ${percent >= mark ? 'goal-milestone-done' : ''}`} key={mark} style={{ left: `${mark}%` }}>
          <span>{percent >= mark ? <CircleCheck size={19} /> : mark === 100 ? <Trophy size={18} /> : null}</span>
          <small>{mark}%</small>
        </div>)}
      </div>
    </Card>
    <div className="goal-chart-grid">
      <Card className="goal-chart-card">
        <div className="goal-section-heading"><div><span className="eyebrow">YOUR PLAN</span><h2>Planned vs actual</h2></div></div>
        <div className="goal-chart" role="img" aria-label="Planned and actual savings over time">
          <ResponsiveContainer width="100%" height={230}>
            <LineChart data={planChart} margin={{ top: 8, right: 12, bottom: 0, left: 0 }}>
              <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="var(--goal-grid)" />
              <XAxis dataKey="month" tick={{ fontSize: 10 }} />
              <YAxis tick={{ fontSize: 10 }} tickFormatter={(value: number) => formatMoney(value, currency)} width={104} />
              <Tooltip formatter={(value) => formatMoney(Number(value), currency)} />
              <Legend />
              <Line type="monotone" dataKey="planned" name="Planned" stroke="#aebba7" strokeDasharray="5 4" dot={false} />
              <Line type="monotone" dataKey="actual" name="Actual" stroke="#628a5d" strokeWidth={3} dot={{ r: 3 }} />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </Card>
      <Card className="goal-chart-card">
        <div className="goal-section-heading"><div><span className="eyebrow">SAVING RHYTHM</span><h2>Monthly contributions</h2></div></div>
        <div className="goal-chart" role="img" aria-label="Monthly contributions">
          <ResponsiveContainer width="100%" height={230}>
            <BarChart data={contributionChart} margin={{ top: 8, right: 10, bottom: 0, left: 0 }}>
              <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="var(--goal-grid)" />
              <XAxis dataKey="month" tick={{ fontSize: 10 }} />
              <YAxis tick={{ fontSize: 10 }} tickFormatter={(value: number) => formatMoney(value, currency)} width={104} />
              <Tooltip formatter={(value) => formatMoney(Number(value), currency)} />
              <Legend />
              <Bar dataKey="amount" name="Contributed" fill="#71956d" radius={[5, 5, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </Card>
    </div>
    <Card className="goal-history-card">
      <div className="goal-section-heading"><div><span className="eyebrow">YOUR PROGRESS</span><h2>Contribution history</h2></div>
        {!complete && <Button className="button-primary" onClick={() => onAddMoney(goal)}><Plus size={15} /> Add money</Button>}
      </div>
      {goal.contributions.length === 0 ? <div className="goal-history-empty"><Wallet size={20} /><p>Your contributions will appear here.</p></div>
        : <div className="goal-contribution-list">{goal.contributions.map((contribution) => <div className="goal-contribution-row" key={contribution.id}>
          <div className="goal-contribution-date"><span>{formatDate(contribution.contributionDate)}</span><small>{contribution.note || 'Contribution'}</small></div>
          <strong>+{formatMoney(contribution.amount, currency)}</strong>
          <div className="goal-contribution-actions">
            <button className="icon-button" aria-label="Edit contribution" onClick={() => onEditContribution(goal, contribution)}><Pencil size={14} /></button>
            <button className="icon-button goal-delete-button" aria-label="Remove contribution" onClick={() => onDeleteContribution(goal, contribution)}><Trash2 size={14} /></button>
          </div>
        </div>)}</div>}
    </Card>
  </div>
}

export default function GoalsPage() {
  const { goalId } = useParams()
  const navigate = useNavigate()
  const [overview, setOverview] = useState<GoalsOverview | null>(null)
  const [currency, setCurrency] = useState('INR')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [celebration, setCelebration] = useState('')
  const [modal, setModal] = useState<ModalState>(null)

  const load = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const [goalsResponse, profileResponse] = await Promise.all([
        api.get<ApiEnvelope<GoalsOverview>>('/goals'),
        api.get<ApiEnvelope<UserProfile>>('/users/me'),
      ])
      const result = unwrap(goalsResponse.data)
      const profile = unwrap(profileResponse.data)
      setOverview(result)
      setCurrency(profile.currency || result.currency || 'INR')
    } catch {
      setError('We could not load your goals. Please try again.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => { void load() }, [load])
  useEffect(() => {
    if (!celebration) return
    const timer = window.setTimeout(() => setCelebration(''), 3600)
    return () => window.clearTimeout(timer)
  }, [celebration])

  const selectedGoal = useMemo(() => overview?.goals.find((goal) => goal.id === goalId), [overview, goalId])
  const savingsSplit = useMemo(() => (overview?.goals ?? [])
    .filter((goal) => goal.savedAmount > 0)
    .map((goal) => ({ name: goal.name, value: goal.savedAmount })), [overview])

  const saveGoal = async (draft: GoalDraft) => {
    const request = {
      type: draft.type,
      name: draft.name.trim() || (draft.type === 'Custom' ? 'My custom goal' : draft.type),
      targetAmount: Number(draft.targetAmount),
      targetDate: draft.targetDate,
      startingAmount: Number(draft.startingAmount || 0),
      priority: draft.priority,
    }
    if (modal?.kind === 'goal' && modal.goal) {
      await api.put(`/goals/${modal.goal.id}`, request)
      setNotice('Your goal has been updated.')
    } else {
      await api.post('/goals', request)
      setNotice('Your new goal is ready.')
    }
    await load()
  }

  const saveContribution = async (draft: ContributionDraft) => {
    if (!modal || modal.kind === 'goal') return
    const request = { amount: Number(draft.amount), contributionDate: draft.contributionDate, note: draft.note.trim() || null }
    const currentGoal = overview?.goals.find((goal) => goal.id === modal.goal.id)
    const previousSaved = currentGoal?.savedAmount ?? 0
    let response: ApiEnvelope<Goal> | undefined
    if (modal.kind === 'contribution-edit') {
      response = (await api.put<ApiEnvelope<Goal>>(
        `/goals/${modal.goal.id}/contributions/${modal.contribution.id}`, request)).data
      setNotice('Your contribution has been updated.')
    } else {
      response = (await api.post<ApiEnvelope<Goal>>(`/goals/${modal.goal.id}/contributions`, request)).data
      setNotice('Money added to your goal.')
    }
    const updated = unwrap(response)
    if (currentGoal) {
      const crossedMilestone = milestoneMarks.find((mark) =>
        previousSaved / Math.max(1, currentGoal.targetAmount) * 100 < mark
        && updated.savedAmount / Math.max(1, updated.targetAmount) * 100 >= mark)
      if (crossedMilestone) setCelebration(`${crossedMilestone}% milestone reached — look how far you’ve come!`)
      else if (updated.progressStatus === 'Completed' && currentGoal.progressStatus !== 'Completed') {
        setCelebration('Goal reached — take a moment to celebrate!')
      }
    }
    await load()
  }

  const setGoalStatus = async (goal: Goal, status: Goal['lifecycleStatus']) => {
    try {
      await api.put(`/goals/${goal.id}/status`, { status })
      setNotice(status === 'COMPLETED' ? 'Goal marked complete.' : status === 'PAUSED' ? 'Goal paused.' : 'Goal resumed.')
      if (status === 'COMPLETED') setCelebration('Goal complete — take a moment to celebrate!')
      await load()
    } catch {
      setError('We could not update this goal. Please try again.')
    }
  }

  const deleteGoal = async (goal: Goal) => {
    if (!window.confirm(`Delete “${goal.name}” and its contribution history? This cannot be undone.`)) return
    try {
      await api.delete(`/goals/${goal.id}`)
      setNotice('Goal deleted.')
      if (goalId) navigate('/goals', { replace: true })
      await load()
    } catch {
      setError('We could not delete this goal. Please try again.')
    }
  }

  const deleteContribution = async (goal: Goal, contribution: Contribution) => {
    if (!window.confirm(`Remove the ${formatMoney(contribution.amount, currency)} contribution?`)) return
    try {
      await api.delete(`/goals/${goal.id}/contributions/${contribution.id}`)
      setNotice('Contribution removed.')
      await load()
    } catch {
      setError('We could not remove this contribution. Please try again.')
    }
  }

  const addMoney = (goal: Goal) => setModal({ kind: 'contribution', goal })
  const editContribution = (goal: Goal, contribution: Contribution) =>
    setModal({ kind: 'contribution-edit', goal, contribution })

  if (loading && !overview) return <div className="goals-loading" role="status">Loading your goals…</div>
  if (error && !overview) return <div className="goals-load-error" role="alert">{error}<Button className="button-outline" onClick={() => void load()}>Try again</Button></div>

  return <div className="goals-page">
    {error && overview && <p className="goals-inline-error" role="alert">{error}</p>}
    {goalId && selectedGoal ? <GoalsDetail goal={selectedGoal} currency={currency} onAddMoney={addMoney}
      onEdit={(goal) => setModal({ kind: 'goal', goal })} onDelete={(goal) => void deleteGoal(goal)}
      onStatus={(goal, status) => void setGoalStatus(goal, status)}
      onEditContribution={editContribution} onDeleteContribution={(goal, contribution) => void deleteContribution(goal, contribution)} />
      : <>
        <PageTitle eyebrow="YOUR FINANCIAL GOALS" title="The things you’re working toward."
          action={<Button className="button-primary" onClick={() => setModal({ kind: 'goal' })}><Plus size={16} /> Add a goal</Button>} />
        {overview && <div className="goal-summary-grid">
          <Card className="goal-summary-card"><span>Total target</span><strong>{formatMoney(overview.totalTarget, currency)}</strong><small>Across all your goals</small></Card>
          <Card className="goal-summary-card"><span>Total saved</span><strong>{formatMoney(overview.totalSaved, currency)}</strong><small>Starting amount + contributions</small></Card>
          <Card className="goal-summary-card"><span>Overall progress</span><strong>{Math.round(overview.overallProgress)}%</strong><small>{formatMoney(overview.totalSaved, currency)} saved so far</small></Card>
          <Card className="goal-summary-card"><span>Next deadline</span><strong className="goal-summary-date">{formatDate(overview.nextDeadline)}</strong><small>For an active goal</small></Card>
        </div>}
        {overview && <Card className={`goal-budget-card goal-budget-${overview.affordabilityStatus.toLowerCase().replace(/_/g, '-')}`}>
          <div className="goal-budget-heading">
            <div className="goal-budget-icon"><Wallet size={19} /></div>
            <div><span className="eyebrow">A PLAN THAT FITS YOUR MONTH</span><h2>Can your budget cover these goals?</h2></div>
            <StatusBadge status={overview.affordabilityStatus === 'ON_TRACK' ? 'On track'
              : overview.affordabilityStatus === 'TIGHT' ? 'Tight' : 'Not possible yet'} />
          </div>
          <div className="goal-budget-comparison">
            <div><span>Needed for active goals</span><strong>{formatMoney(overview.totalMonthlyNeeded, currency)}<small> / month</small></strong></div>
            <span className="goal-budget-divider" aria-hidden="true">vs</span>
            <div><span>Money left after expenses + EMI</span><strong>{formatMoney(overview.monthlySurplus, currency)}<small> / month</small></strong></div>
          </div>
          <p>{overview.affordabilityMessage}</p>
          {overview.affordabilityStatus === 'NOT_POSSIBLE_YET' && overview.monthlySurplus > 0 && <div className="goal-budget-suggestions">
            {overview.suggestedLaterDate && <span><Clock3 size={14} /> With this budget, consider a later finish around {formatDate(overview.suggestedLaterDate)}.</span>}
            {overview.suggestedSmallerTarget !== null && <span><Lightbulb size={14} /> Or adjust active goals to about {formatMoney(overview.suggestedSmallerTarget, currency)} combined.</span>}
          </div>}
          {overview.affordabilityStatus === 'NOT_POSSIBLE_YET' && overview.monthlySurplus <= 0 &&
            <div className="goal-budget-suggestions"><span><Lightbulb size={14} /> Review your monthly income and expenses, or start with a smaller target.</span></div>}
        </Card>}
        {notice && <p className="goals-notice" role="status">{notice}</p>}
        {!overview?.goals.length ? <Card className="goals-empty-state">
          <div className="goals-empty-icon"><Target size={25} /></div><h2>Every goal starts somewhere.</h2>
          <p>Choose something you’re looking forward to. We’ll help you turn it into a simple plan.</p>
          <Button className="button-primary" onClick={() => setModal({ kind: 'goal' })}><Plus size={16} /> Create your first goal</Button>
        </Card> : <>
          <div className="goals-section-title"><div><span className="eyebrow">YOUR SAVING JOURNEY</span><h2>Your goals</h2></div><span>{overview.goals.length} {overview.goals.length === 1 ? 'goal' : 'goals'}</span></div>
          <div className="goals-layout">
            <div className="goal-cards-grid">{overview.goals.map((goal) => <GoalCard key={goal.id} goal={goal} currency={currency} onAddMoney={addMoney} />)}</div>
            <Card className="goal-split-card">
              <div className="goal-section-heading"><div><span className="eyebrow">AT A GLANCE</span><h2>Savings split</h2></div></div>
              {savingsSplit.length === 0 ? <div className="goal-split-empty"><Wallet size={19} /><p>Add money to a goal to see your savings split.</p></div> : <>
                <div className="goal-donut" role="img" aria-label="Savings split across goals">
                  <ResponsiveContainer width="100%" height={205}>
                    <PieChart>
                      <Pie data={savingsSplit} dataKey="value" nameKey="name" innerRadius={58} outerRadius={83} paddingAngle={3}>
                        {savingsSplit.map((item, index) => <Cell key={item.name} fill={chartColors[index % chartColors.length]} />)}
                      </Pie>
                      <Tooltip formatter={(value) => formatMoney(Number(value), currency)} />
                    </PieChart>
                  </ResponsiveContainer>
                </div>
                <ul className="goal-split-legend">{savingsSplit.map((item, index) => <li key={item.name}>
                  <span style={{ background: chartColors[index % chartColors.length] }} />
                  <span>{item.name}</span><strong>{formatMoney(item.value, currency)}</strong>
                </li>)}</ul>
              </>}
            </Card>
          </div>
        </>}
      </>}
    {modal?.kind === 'goal' && <GoalEditor goal={modal.goal} currency={currency} onSave={saveGoal} onClose={() => setModal(null)} />}
    {modal?.kind === 'contribution' && <ContributionEditor currency={currency} onSave={saveContribution} onClose={() => setModal(null)} />}
    {modal?.kind === 'contribution-edit' && <ContributionEditor contribution={modal.contribution} currency={currency}
      onSave={saveContribution} onClose={() => setModal(null)} />}
    {celebration && <div className="goal-celebration" role="status"><Sparkles size={17} />{celebration}<button className="icon-button" onClick={() => setCelebration('')} aria-label="Dismiss celebration"><X size={15} /></button></div>}
  </div>
}
