import { useEffect, useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ArrowLeft, ArrowUpRight, ShieldCheck, Sparkles } from 'lucide-react'
import { Button, Card } from '../ui'
import { useAuth } from '../../auth/AuthContext'
import { api } from '../../api/client'
import {
  AssetsStep,
  DebtsStep,
  ExpensesStep,
  IncomeStep,
  MoneyPreferencesStep,
  PersonalStep,
  PrioritiesStep,
  ReviewStep,
} from './steps'
import {
  ageFromDateOfBirth,
  assetTypes,
  countryDefaults,
  currencySymbol,
  expenseCategories,
  formatMoney,
  incomeTypes,
  monthlyAmount,
} from './types'
import type {
  AssetCategory,
  AssetDraft,
  DebtDraft,
  ExpenseDraft,
  IncomeDraft,
  OnboardingDraft,
  StepProps,
} from './types'

const stepNames = ['Personal', 'Money preferences', 'Income', 'Expenses', 'Debts', 'Assets', 'Priorities', 'Review']
const draftKey = 'finpilot:onboarding:draft'
const stepKey = 'finpilot:onboarding:step'

function createDefaults(fullName: string): OnboardingDraft {
  const defaults = countryDefaults('')
  return {
    fullName,
    country: '',
    dateOfBirth: '',
    employmentStatus: '',
    occupation: '',
    dependents: 0,
    currency: defaults.currency,
    dateFormat: defaults.dateFormat,
    numberFormat: defaults.numberFormat,
    timezone: (() => {
      try { return Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC' } catch { return 'UTC' }
    })(),
    monthlySavingsTarget: '',
    incomeSources: [{ category: 'Salary', amount: '', frequency: 'Monthly', nextPaymentDate: '' }],
    expenses: expenseCategories.map((category) => ({ category, amount: '' })),
    hasDebts: null,
    liabilities: [],
    assets: assetTypes.map((category) => ({ category, currentValue: '', selected: false })),
    priorities: [],
    timeHorizon: '',
    riskComfort: null,
    investmentHorizon: null,
    riskAnswer: '',
  }
}

function objectValue(value: unknown): Record<string, unknown> {
  return value && typeof value === 'object' && !Array.isArray(value) ? value as Record<string, unknown> : {}
}

function arrayValue(value: unknown): Array<Record<string, unknown>> {
  return Array.isArray(value) ? value.map(objectValue) : []
}

function text(value: unknown, fallback = '') {
  return value === null || value === undefined ? fallback : String(value)
}

function numberText(value: unknown) {
  return value === null || value === undefined ? '' : String(value)
}

function canonicalExpense(value: string): (typeof expenseCategories)[number] | null {
  const category = value.toLowerCase()
  if (category.includes('hous') || category.includes('rent') || category.includes('mortgage')) return 'Rent/Home'
  if (category.includes('food') || category.includes('grocer') || category.includes('restaurant')) return 'Food'
  if (category.includes('transport') || category.includes('fuel')) return 'Transport'
  if (category.includes('utilit') || category.includes('internet') || category.includes('mobile') || category.includes('bill')) return 'Bills'
  if (category.includes('educat')) return 'Education'
  if (category.includes('health') || category.includes('medical')) return 'Health'
  if (category.includes('entertain') || category.includes('subscription')) return 'Entertainment'
  if (category) return 'Other'
  return null
}

function canonicalAsset(value: string): AssetCategory {
  const category = value.toLowerCase()
  if (category.includes('saving') || category.includes('deposit') || category === 'fd') return 'Savings'
  if (category.includes('stock') || category.includes('share')) return 'Stocks'
  if (category.includes('gold')) return 'Gold'
  if (category.includes('property') || category.includes('real estate')) return 'Property'
  return 'Mutual funds'
}

function restoreProfile(savedValue: unknown, current: OnboardingDraft): OnboardingDraft {
  const saved = objectValue(savedValue)
  const details = objectValue(saved.financialDetails)
  const personal = objectValue(details.personal)
  const preferences = objectValue(details.preferences)
  const profilePreferences = objectValue(saved.preferences)
  const riskAnswers = objectValue(saved.riskAnswers)
  const savedCurrency = text(preferences.displayCurrency,
    text(preferences.baseCurrency, text(profilePreferences.currency, current.currency)))
  const savedCountry = text(personal.country, text(preferences.country, current.country))
  const countryDefaultsForSaved = countryDefaults(savedCountry)
  const incomeSources = arrayValue(details.incomeSources).map((item): IncomeDraft => ({
    category: incomeTypes.includes(text(item.category) as (typeof incomeTypes)[number])
      ? text(item.category) as (typeof incomeTypes)[number] : 'Other Income',
    amount: numberText(item.amount),
    frequency: text(item.frequency, 'Monthly'),
    nextPaymentDate: text(item.nextPaymentDate),
  }))
  const storedExpenses = arrayValue(details.expenses)
  const expenses = storedExpenses.length ? expenseCategories.map((category): ExpenseDraft => {
    const total = storedExpenses
      .filter((item) => canonicalExpense(text(item.category)) === category)
      .reduce((sum, item) => sum + monthlyAmount(numberText(item.amount), text(item.frequency, 'Monthly')), 0)
    return { category, amount: total > 0 ? String(total) : '' }
  }) : current.expenses
  const liabilities = arrayValue(details.liabilities).map((item): DebtDraft => ({
    type: text(item.type, 'Other'),
    outstandingBalance: numberText(item.outstandingBalance),
    monthlyPayment: numberText(item.monthlyPayment),
    interestRate: numberText(item.interestRate),
  }))
  const storedAssets = arrayValue(details.assets)
  const assets = assetTypes.map((category): AssetDraft => {
    const matches = storedAssets.filter((item) => canonicalAsset(text(item.category, text(item.assetType))) === category)
    const currentValue = matches.reduce((sum, item) => sum + Number(item.currentValue || 0), 0)
    return { category, currentValue: currentValue > 0 ? String(currentValue) : '', selected: matches.length > 0 }
  })
  const dateOfBirth = text(personal.dateOfBirth)
  const status = objectValue(saved.status)
  const hasCompletedDebtStep = typeof status.currentStep === 'number' && status.currentStep >= 6
  return {
    ...current,
    fullName: text(personal.fullName, current.fullName),
    country: savedCountry,
    dateOfBirth,
    employmentStatus: text(personal.employmentStatus, current.employmentStatus),
    occupation: text(personal.occupation, current.occupation),
    dependents: Number(personal.dependents ?? objectValue(saved.personalInfo).dependents ?? current.dependents),
    currency: savedCurrency,
    dateFormat: text(preferences.dateFormat, countryDefaultsForSaved.dateFormat),
    numberFormat: text(preferences.numberFormat, countryDefaultsForSaved.numberFormat),
    timezone: text(preferences.timezone, current.timezone),
    monthlySavingsTarget: numberText(preferences.monthlySavingsTarget ?? current.monthlySavingsTarget),
    incomeSources: incomeSources.length ? incomeSources : current.incomeSources,
    expenses,
    hasDebts: liabilities.length ? true : hasCompletedDebtStep ? false : current.hasDebts,
    liabilities: liabilities.length ? liabilities : current.liabilities,
    assets: storedAssets.length ? assets : current.assets,
    priorities: Array.isArray(profilePreferences.priorities) && profilePreferences.priorities.length
      ? profilePreferences.priorities.map(String) : current.priorities,
    timeHorizon: text(profilePreferences.timeHorizon, current.timeHorizon),
    riskComfort: typeof riskAnswers.riskComfort === 'number' ? riskAnswers.riskComfort : current.riskComfort,
    investmentHorizon: typeof riskAnswers.investmentHorizon === 'number' ? riskAnswers.investmentHorizon : current.investmentHorizon,
    riskAnswer: text(riskAnswers.riskAnswer, current.riskAnswer),
  }
}

function readLocalDraft(fullName: string) {
  const defaults = createDefaults(fullName)
  try {
    const parsed: unknown = JSON.parse(localStorage.getItem(draftKey) ?? 'null')
    const draft = objectValue(parsed)
    return { ...defaults, ...draft } as OnboardingDraft
  } catch {
    return defaults
  }
}

function amountValue(value: string) {
  return value.trim() === '' ? null : Number(value)
}

function validAmount(value: string) {
  const amount = amountValue(value)
  return amount !== null && Number.isFinite(amount) && amount >= 0
}

function ageError(dateOfBirth: string) {
  const age = ageFromDateOfBirth(dateOfBirth)
  if (!dateOfBirth) return 'Add your date of birth.'
  if (age === null || age < 0) return 'Enter a valid date of birth.'
  if (age < 18) return 'You must be at least 18 to create a profile.'
  return ''
}

function validate(step: number, profile: OnboardingDraft) {
  const errors: Record<string, string> = {}
  if (step === 0) {
    if (!profile.fullName.trim()) errors.fullName = 'Add your full name.'
    if (!profile.country) errors.country = 'Choose your country.'
    const dobError = ageError(profile.dateOfBirth)
    if (dobError) errors.dateOfBirth = dobError
    if (!profile.employmentStatus) errors.employmentStatus = 'Choose your employment status.'
  }
  if (step === 1) {
    if (!profile.currency) errors.preferences = 'Choose a currency.'
    if (profile.monthlySavingsTarget && !validAmount(profile.monthlySavingsTarget)) errors.monthlySavingsTarget = 'Enter zero or a positive amount.'
  }
  if (step === 2) {
    if (!profile.incomeSources.length) errors.incomeType = 'Add at least one income source.'
    profile.incomeSources.forEach((source, index) => {
      if (!source.category) errors[`incomeType-${index}`] = 'Choose an income type.'
      if (!validAmount(source.amount)) errors[`incomeAmount-${index}`] = 'Enter a valid take-home amount.'
      if (!source.frequency) errors[`incomeFrequency-${index}`] = 'Choose how often you are paid.'
    })
  }
  if (step === 3) {
    const billsAmount = profile.expenses.find((expense) => expense.category === 'Bills')?.amount ?? ''
    if (!validAmount(billsAmount)) errors.expenses = 'Enter a monthly amount for bills.'
    profile.expenses.forEach((expense) => {
      if (expense.amount && !validAmount(expense.amount)) errors[`expense-${expense.category}`] = `Enter a valid ${expense.category.toLowerCase()} amount.`
    })
  }
  if (step === 4) {
    if (profile.hasDebts === null) errors.hasDebts = 'Choose Yes or No.'
    if (profile.hasDebts && !profile.liabilities.length) errors.debtBalance = 'Add at least one loan or card due.'
    if (profile.hasDebts) profile.liabilities.forEach((debt, index) => {
      if (!validAmount(debt.outstandingBalance)) errors[`debtBalance-${index}`] = 'Enter the amount left.'
      if (!validAmount(debt.monthlyPayment)) errors[`debtPayment-${index}`] = 'Enter the monthly EMI.'
      if (debt.interestRate && !validAmount(debt.interestRate)) errors[`debtInterest-${index}`] = 'Enter a valid interest rate.'
    })
  }
  if (step === 5) profile.assets.forEach((asset) => {
    if (asset.selected && !validAmount(asset.currentValue)) errors[`asset-${asset.category}`] = `Enter a valid value for ${asset.category.toLowerCase()}.`
  })
  if (step === 6) {
    if (profile.priorities.length > 3) errors.priorities = 'Choose up to three priorities.'
    if (!profile.timeHorizon) errors.timeHorizon = 'Choose a time frame.'
    if (profile.riskComfort === null) errors.riskComfort = 'Choose the answer that feels closest to you.'
    if (profile.investmentHorizon === null) errors.investmentHorizon = 'Choose an investment time horizon.'
    if (!profile.riskAnswer) errors.riskAnswer = 'Choose what you would do in a market fall.'
  }
  return errors
}

function amountOrZero(value: string) {
  return Number(value || 0)
}

function SkeletonBlock() {
  return <div aria-label="Loading your profile"><div className="skeleton" /><div className="skeleton onboarding-skeleton" /><div className="skeleton onboarding-skeleton" /></div>
}

export default function Onboarding() {
  const { user, refreshUser } = useAuth()
  const navigate = useNavigate()
  const [profile, setProfile] = useState<OnboardingDraft>(() => readLocalDraft(user ? `${user.firstName} ${user.lastName}`.trim() : ''))
  const [step, setStep] = useState(() => {
    const savedStep = Number(localStorage.getItem(stepKey) ?? 0)
    return Number.isFinite(savedStep) ? Math.min(Math.max(savedStep, 0), 7) : 0
  })
  const [editingFromReview, setEditingFromReview] = useState(false)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [error, setError] = useState('')
  const [completed, setCompleted] = useState(false)
  const symbol = useMemo(() => currencySymbol(profile.currency), [profile.currency])
  const monthlyIncome = profile.incomeSources.reduce((sum, source) => sum + monthlyAmount(source.amount, source.frequency), 0)
  const monthlyExpenses = profile.expenses.reduce((sum, expense) => sum + amountOrZero(expense.amount), 0)
  const monthlyDebt = profile.hasDebts
    ? profile.liabilities.reduce((sum, debt) => sum + amountOrZero(debt.monthlyPayment), 0)
    : 0
  const monthlyLeft = monthlyIncome - monthlyExpenses - monthlyDebt
  const totalAssets = profile.assets.filter((asset) => asset.selected).reduce((sum, asset) => sum + amountOrZero(asset.currentValue), 0)
  const totalDebt = profile.hasDebts ? profile.liabilities.reduce((sum, debt) => sum + amountOrZero(debt.outstandingBalance), 0) : 0

  useEffect(() => {
    let active = true
    void Promise.all([api.get('/onboarding/profile'), api.get('/onboarding/status')])
      .then(([profileResponse, statusResponse]) => {
        if (!active) return
        const saved = profileResponse.data.data ?? profileResponse.data
        const status = statusResponse.data.data ?? statusResponse.data
        setProfile((current) => restoreProfile(saved, current))
        if (typeof status.currentStep === 'number' && status.currentStep > 0) {
          setStep((current) => Math.max(current, Math.min(status.currentStep - 1, 7)))
        }
      })
      .catch(() => {
        if (active) setError('We couldn’t restore your saved answers. Your saved draft is still available.')
      })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [])

  useEffect(() => {
    if (loading) return
    const timer = window.setTimeout(() => {
      localStorage.setItem(draftKey, JSON.stringify(profile))
      localStorage.setItem(stepKey, String(step))
    }, 250)
    return () => window.clearTimeout(timer)
  }, [profile, step, loading])

  const update = (changes: Partial<OnboardingDraft>) => setProfile((current) => ({ ...current, ...changes }))
  const saveFinancialDetails = async (nextCurrentStep: number, state = profile) => {
    const incomeSources = state.incomeSources.map((source, index) => ({
      name: source.category,
      category: source.category,
      amount: amountValue(source.amount),
      currency: state.currency,
      frequency: source.frequency,
      nextPaymentDate: source.nextPaymentDate || null,
      mainIncome: index === 0,
    }))
    const expenses = state.expenses.filter((expense) => expense.amount !== '').map((expense) => ({
      name: expense.category,
      category: expense.category,
      amount: Number(expense.amount),
      currency: state.currency,
      frequency: 'Monthly',
    }))
    const liabilities = state.hasDebts ? state.liabilities.map((debt) => ({
      name: debt.type,
      type: debt.type,
      outstandingBalance: Number(debt.outstandingBalance),
      currency: state.currency,
      interestRate: debt.interestRate ? Number(debt.interestRate) : null,
      monthlyPayment: Number(debt.monthlyPayment),
      remainingMonths: null,
      paymentFrequency: 'Monthly',
    })) : []
    const assets = state.assets.filter((asset) => asset.selected && validAmount(asset.currentValue)).map((asset) => ({
      name: asset.category,
      category: asset.category,
      currentValue: Number(asset.currentValue),
      currency: state.currency,
      assetType: asset.category === 'Savings' || asset.category === 'FD' ? 'SAVINGS' : 'INVESTMENT',
    }))
    await api.put('/onboarding/financial-details', {
      personal: null,
      preferences: null,
      incomeSources,
      expenses,
      liabilities,
      assets,
      priorities: state.priorities,
      currentStep: nextCurrentStep,
    })
  }

  const saveStep = async () => {
    setError('')
    const validationErrors = validate(step, profile)
    setErrors(validationErrors)
    if (Object.keys(validationErrors).length) return
    setSaving(true)
    try {
      if (step === 0) {
        await api.put('/onboarding/personal-profile', {
          fullName: profile.fullName.trim(),
          country: profile.country,
          dateOfBirth: profile.dateOfBirth,
          employmentStatus: profile.employmentStatus,
          occupation: profile.occupation || null,
          dependents: profile.dependents,
        })
      } else if (step === 1) {
        await api.put('/onboarding/financial-preferences', {
          country: profile.country,
          primaryCurrency: profile.currency,
          baseCurrency: profile.currency,
          displayCurrency: profile.currency,
          timezone: profile.timezone,
          dateFormat: profile.dateFormat,
          numberFormat: profile.numberFormat,
          monthlySavingsTarget: amountValue(profile.monthlySavingsTarget),
        })
      } else if (step >= 2 && step <= 5) {
        await saveFinancialDetails(editingFromReview ? 8 : step + 2)
      } else if (step === 6) {
        await api.put('/onboarding/risk-questionnaire', {
          riskComfort: profile.riskComfort,
          investmentHorizon: profile.investmentHorizon,
          riskAnswer: profile.riskAnswer,
        })
        await api.put('/onboarding/preferences', {
          primaryGoal: profile.priorities[0] ?? 'Financial clarity',
          currency: profile.currency,
          emailNotifications: true,
          priorities: profile.priorities,
          timeHorizon: profile.timeHorizon,
        })
      }
      setErrors({})
      if (editingFromReview && step < 7) {
        setEditingFromReview(false)
        setStep(7)
      } else {
        setStep(Math.min(step + 1, 7))
      }
    } catch {
      setError('We couldn’t save this step. Please check the values and try again.')
    } finally {
      setSaving(false)
    }
  }

  const skipAssets = async () => {
    setSaving(true)
    setError('')
    try {
      await saveFinancialDetails(editingFromReview ? 8 : 7)
      if (editingFromReview) {
        setEditingFromReview(false)
        setStep(7)
      } else {
        setStep(6)
      }
    } catch {
      setError('We couldn’t save this step. Please try again.')
    } finally {
      setSaving(false)
    }
  }

  const finish = async () => {
    setSaving(true)
    setError('')
    try {
      await api.post('/onboarding/complete')
      await refreshUser()
      localStorage.removeItem(draftKey)
      localStorage.removeItem(stepKey)
      setCompleted(true)
    } catch {
      setError('We couldn’t finish your profile. Please try again.')
    } finally {
      setSaving(false)
    }
  }

  const editStep = (targetStep: number) => {
    setEditingFromReview(true)
    setErrors({})
    setStep(targetStep)
  }

  const stepProps: StepProps = {
    profile,
    update,
    errors,
    currencySymbol: symbol,
    monthlyIncome,
    monthlyExpenses,
    monthlyDebt,
  }

  if (loading) return <div className="onboarding-wrap"><Card className="onboarding-card"><SkeletonBlock /></Card></div>
  if (completed) return <div className="onboarding-wrap"><Card className="onboarding-card result-card">
    <div className="result-symbol"><ShieldCheck size={26} /></div><span className="eyebrow">YOUR FINANCIAL SNAPSHOT</span>
    <h1>You’re all set, {user?.firstName}.</h1><p>Your profile is saved. You can revise these answers at any time.</p>
    <div className="result-stats"><div><span>Monthly income</span><strong>{formatMoney(monthlyIncome, profile.currency)}</strong></div><div><span>Monthly expenses</span><strong>{formatMoney(monthlyExpenses, profile.currency)}</strong></div><div><span>Monthly EMI</span><strong>{formatMoney(monthlyDebt, profile.currency)}</strong></div><div><span>Money left over</span><strong>{formatMoney(monthlyLeft, profile.currency)}</strong></div></div>
    <Link to="/" className="button button-primary">Go to overview <ArrowUpRight size={16} /></Link>
  </Card></div>

  return <div className="onboarding-wrap onboarding-flow">
    <div className="onboarding-top">
      <Link to="/" className="brand"><span className="brand-mark"><Sparkles size={17} /></span>finpilot<span className="brand-ai">.ai</span></Link>
      <button className="text-button" type="button" onClick={() => navigate('/profile')}>Finish later</button>
    </div>
    <div className="onboarding-progress">
      <span>YOUR FINANCIAL PROFILE</span>
      <span>Step {step + 1} of 8</span>
    </div>
    <div className="onboarding-progress-track" role="progressbar" aria-label="Onboarding progress" aria-valuemin={1} aria-valuemax={8} aria-valuenow={step + 1}>
      <span style={{ width: `${((step + 1) / 8) * 100}%` }} />
    </div>
    <nav className="onboarding-step-labels" aria-label="Onboarding steps">
      {stepNames.map((name, index) => <span className={index === step ? 'onboarding-step-current' : index < step ? 'onboarding-step-done' : ''} key={name}>{index + 1}. {name}</span>)}
    </nav>
    <Card className="onboarding-card">
      {step === 0 && <PersonalStep {...stepProps} />}
      {step === 1 && <MoneyPreferencesStep {...stepProps} />}
      {step === 2 && <IncomeStep {...stepProps} />}
      {step === 3 && <ExpensesStep {...stepProps} />}
      {step === 4 && <DebtsStep {...stepProps} />}
      {step === 5 && <AssetsStep {...stepProps} />}
      {step === 6 && <PrioritiesStep {...stepProps} />}
      {step === 7 && <ReviewStep {...stepProps} monthlyLeft={monthlyLeft} totalAssets={totalAssets} totalDebt={totalDebt} editStep={editStep} />}
      {error && <p className="form-error onboarding-save-error" role="alert">{error}</p>}
      <div className="wizard-actions">
        {step > 0 && <Button type="button" className="button-quiet" onClick={() => { setErrors({}); setError(''); setStep(step - 1) }} disabled={saving}><ArrowLeft size={15} /> Back</Button>}
        {step === 5 && <Button type="button" className="button-quiet" onClick={() => void skipAssets()} disabled={saving}>Skip for now</Button>}
        {step < 7
          ? <Button type="button" className="button-primary" onClick={() => void saveStep()} disabled={saving}>{saving ? 'Saving…' : 'Continue'} <ArrowUpRight size={15} /></Button>
          : <Button type="button" className="button-primary" onClick={() => void finish()} disabled={saving}>{saving ? 'Saving…' : 'Confirm profile'} <ArrowUpRight size={15} /></Button>}
      </div>
    </Card>
    <p className="wizard-privacy"><ShieldCheck size={13} /> We never ask for account or card numbers.</p>
  </div>
}
