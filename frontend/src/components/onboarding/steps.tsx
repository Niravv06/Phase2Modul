import {
  Banknote,
  BriefcaseBusiness,
  CarFront,
  ChartNoAxesCombined,
  CircleHelp,
  Clock3,
  CreditCard,
  GraduationCap,
  HeartPulse,
  Home,
  Lightbulb,
  PiggyBank,
  Plane,
  Shield,
  ShoppingBasket,
  Sparkles,
  Target,
  WalletCards,
} from 'lucide-react'
import type { LucideIcon } from 'lucide-react'
import { CurrencySelect } from '../CurrencySelect'
import { ReviewCharts } from './ReviewCharts'
import {
  ageFromDateOfBirth,
  assetTypes,
  countryDefaults,
  countryOptions,
  expenseCategories,
  formatMoney,
  incomeTypes,
  priorities,
} from './types'
import type { AssetCategory, DebtDraft, ExpenseCategory, IncomeType, StepProps } from './types'

function StepHeading({ title, description }: { title: string; description: string }) {
  return <header className="onboarding-step-heading"><h1>{title}</h1><p className="onboarding-description">{description}</p></header>
}

function FieldError({ message }: { message?: string }) {
  return message ? <small className="onboarding-field-error" role="alert">{message}</small> : null
}

function AmountInput({
  label,
  value,
  currencySymbol,
  onChange,
  error,
  required = false,
  placeholder = '0',
}: {
  label: string
  value: string
  currencySymbol: string
  onChange: (value: string) => void
  error?: string
  required?: boolean
  placeholder?: string
}) {
  return <label className="field amount-field">
    <span>{label}{required && <b aria-hidden="true"> *</b>}</span>
    <span className={`amount-input-wrap ${error ? 'amount-input-error' : ''}`}>
      <span className="amount-currency" aria-hidden="true">{currencySymbol}</span>
      <input
        className="input amount-input"
        type="text"
        inputMode="decimal"
        pattern="[0-9]*[.]?[0-9]*"
        placeholder={placeholder}
        value={value}
        onChange={(event) => onChange(event.target.value)}
        aria-invalid={Boolean(error)}
      />
    </span>
    <FieldError message={error} />
  </label>
}

function IconChoice<T extends string>({
  value,
  selected,
  label,
  Icon,
  onClick,
}: {
  value: T
  selected: boolean
  label: string
  Icon: LucideIcon
  onClick: (value: T) => void
}) {
  return <button
    type="button"
    className={`onboarding-choice ${selected ? 'onboarding-choice-selected' : ''}`}
    aria-pressed={selected}
    onClick={() => onClick(value)}
  >
    <Icon size={20} aria-hidden="true" />
    <span>{label}</span>
  </button>
}

export function PersonalStep({ profile, update, errors }: StepProps) {
  const age = ageFromDateOfBirth(profile.dateOfBirth)
  const updateCountry = (country: string) => {
    const defaults = countryDefaults(country)
    update({ country, currency: defaults.currency, dateFormat: defaults.dateFormat, numberFormat: defaults.numberFormat })
  }
  return <>
    <StepHeading title="Let’s start with you" description="A few personal details help us make your financial picture more relevant." />
    <div className="onboarding-form">
      <label className="field">
        <span>Full name <b aria-hidden="true">*</b></span>
        <input className="input" autoComplete="name" value={profile.fullName} onChange={(event) => update({ fullName: event.target.value })} aria-invalid={Boolean(errors.fullName)} />
        <FieldError message={errors.fullName} />
      </label>
      <label className="field">
        <span>Country <b aria-hidden="true">*</b></span>
        <select className="input" value={profile.country} onChange={(event) => updateCountry(event.target.value)} aria-invalid={Boolean(errors.country)}>
          <option value="">Choose your country</option>
          {countryOptions.map((country) => <option key={country}>{country}</option>)}
        </select>
        <FieldError message={errors.country} />
      </label>
      <label className="field">
        <span>Date of birth <b aria-hidden="true">*</b></span>
        <input className="input" type="date" max={new Date().toISOString().slice(0, 10)} value={profile.dateOfBirth} onChange={(event) => update({ dateOfBirth: event.target.value })} aria-invalid={Boolean(errors.dateOfBirth)} />
        {age !== null && age >= 0 && <small className="field-hint">You’re {age} years old.</small>}
        <FieldError message={errors.dateOfBirth} />
      </label>
      <label className="field">
        <span>Employment status <b aria-hidden="true">*</b></span>
        <select className="input" value={profile.employmentStatus} onChange={(event) => update({ employmentStatus: event.target.value })} aria-invalid={Boolean(errors.employmentStatus)}>
          <option value="">Choose your status</option>
          {['Employed', 'Self-employed', 'Business owner', 'Freelancer', 'Student', 'Unemployed', 'Retired', 'Other'].map((status) => <option key={status}>{status}</option>)}
        </select>
        <FieldError message={errors.employmentStatus} />
      </label>
      <label className="field">
        <span>Occupation <small>(optional)</small></span>
        <select className="input" value={profile.occupation} onChange={(event) => update({ occupation: event.target.value })}>
          <option value="">Choose an occupation</option>
          {profile.occupation && !['Administration', 'Agriculture', 'Arts and media', 'Business and finance', 'Education', 'Healthcare', 'Hospitality', 'Technology', 'Trades', 'Other'].includes(profile.occupation) && <option>{profile.occupation}</option>}
          {['Administration', 'Agriculture', 'Arts and media', 'Business and finance', 'Education', 'Healthcare', 'Hospitality', 'Technology', 'Trades', 'Other'].map((occupation) => <option key={occupation}>{occupation}</option>)}
        </select>
      </label>
      <div className="field">
        <span>Dependents <b aria-hidden="true">*</b></span>
        <div className="dependent-stepper" aria-label={`${profile.dependents} dependents`}>
          <button type="button" aria-label="Remove one dependent" onClick={() => update({ dependents: Math.max(0, profile.dependents - 1) })} disabled={profile.dependents <= 0}>−</button>
          <strong aria-live="polite">{profile.dependents}</strong>
          <button type="button" aria-label="Add one dependent" onClick={() => update({ dependents: Math.min(50, profile.dependents + 1) })} disabled={profile.dependents >= 50}>+</button>
        </div>
      </div>
    </div>
  </>
}

export function MoneyPreferencesStep({ profile, update, errors, currencySymbol }: StepProps) {
  return <>
    <StepHeading title="Choose your money preferences" description="One currency keeps your estimates consistent. You can change it anytime." />
    <div className="onboarding-form">
      <CurrencySelect label="Currency" value={profile.currency} onChange={(currency) => update({ currency })} />
      <AmountInput label="Monthly savings target (optional)" value={profile.monthlySavingsTarget} currencySymbol={currencySymbol} onChange={(monthlySavingsTarget) => update({ monthlySavingsTarget })} error={errors.monthlySavingsTarget} />
      <div className="format-note">
        <span>Date format</span><strong>{profile.dateFormat}</strong>
        <span>Number format</span><strong>{profile.numberFormat}</strong>
        <small>Formats are set from your country.</small>
      </div>
      <FieldError message={errors.preferences} />
    </div>
  </>
}

const incomeIcons: LucideIcon[] = [Banknote, BriefcaseBusiness, BriefcaseBusiness, Home, ChartNoAxesCombined, Sparkles, WalletCards, Shield, CircleHelp]

export function IncomeStep({ profile, update, errors, currencySymbol, monthlyIncome }: StepProps) {
  const setIncome = (index: number, changes: Partial<(typeof profile.incomeSources)[number]>) => {
    update({ incomeSources: profile.incomeSources.map((source, itemIndex) => itemIndex === index ? { ...source, ...changes } : source) })
  }
  return <>
    <StepHeading title="Where does your income come from?" description="A close estimate helps us show a clearer monthly picture." />
    <div className="onboarding-form collection-list">
      <FieldError message={errors.incomeType} />
      {profile.incomeSources.map((source, index) => <section className="onboarding-entry-card" key={`income-${index}`}>
        <div className="onboarding-entry-heading"><h2>Income source {index + 1}</h2>{profile.incomeSources.length > 1 && <button type="button" className="text-button danger-text" onClick={() => update({ incomeSources: profile.incomeSources.filter((_, itemIndex) => itemIndex !== index) })}>Remove</button>}</div>
        <span className="choice-label">Income type <b aria-hidden="true">*</b></span>
        <div className="onboarding-income-types">
          {incomeTypes.map((type, typeIndex) => <IconChoice
            key={type}
            value={type}
            selected={source.category === type}
            label={type}
            Icon={incomeIcons[typeIndex]}
            onClick={(category: IncomeType) => setIncome(index, { category })}
          />)}
        </div>
        <FieldError message={errors[`incomeType-${index}`] ?? (index === 0 ? errors.incomeType : undefined)} />
        <div className="onboarding-entry-fields">
          <AmountInput label="Take-home amount" value={source.amount} currencySymbol={currencySymbol} onChange={(amount) => setIncome(index, { amount })} error={errors[`incomeAmount-${index}`]} required />
          <label className="field">
            <span>How often are you paid? <b aria-hidden="true">*</b></span>
            <select className="input" value={source.frequency} onChange={(event) => setIncome(index, { frequency: event.target.value })}>
              {['Weekly', 'Biweekly', 'Twice a month', 'Monthly', 'Annually'].map((frequency) => <option key={frequency}>{frequency}</option>)}
            </select>
            <FieldError message={errors[`incomeFrequency-${index}`]} />
          </label>
          <label className="field">
            <span>Next payday <small>(optional)</small></span>
            <input className="input" type="date" value={source.nextPaymentDate} onChange={(event) => setIncome(index, { nextPaymentDate: event.target.value })} />
          </label>
        </div>
      </section>)}
      <button type="button" className="button button-outline add-entry-button" onClick={() => update({ incomeSources: [...profile.incomeSources, { category: 'Salary', amount: '', frequency: 'Monthly', nextPaymentDate: '' }] })}>+ Add another income</button>
      <div className="onboarding-live-total"><span>Estimated monthly income</span><strong>{formatMoney(monthlyIncome, profile.currency)}</strong></div>
    </div>
  </>
}

const expenseIcons: Record<ExpenseCategory, LucideIcon> = {
  'Rent/Home': Home,
  Food: ShoppingBasket,
  Transport: CarFront,
  Bills: Lightbulb,
  Education: GraduationCap,
  Health: HeartPulse,
  Entertainment: Plane,
  Other: CircleHelp,
}

export function ExpensesStep({ profile, update, errors, currencySymbol, monthlyExpenses }: StepProps) {
  const setExpense = (category: ExpenseCategory, amount: string) => {
    update({ expenses: profile.expenses.map((expense) => expense.category === category ? { ...expense, amount } : expense) })
  }
  return <>
    <StepHeading title="Let’s look at monthly expenses" description="These simple estimates help us understand what your money needs to cover." />
    <div className="onboarding-expense-grid">
      {expenseCategories.map((category) => {
        const Icon = expenseIcons[category]
        return <article className="onboarding-expense-card" key={category}>
          <div className="onboarding-expense-title"><span><span className="onboarding-choice-icon"><Icon size={18} /></span>{category}</span>{category === 'Bills' && <b aria-label="Required">*</b>}</div>
          <AmountInput label={`${category} amount`} value={profile.expenses.find((expense) => expense.category === category)?.amount ?? ''} currencySymbol={currencySymbol} onChange={(amount) => setExpense(category, amount)} required={category === 'Bills'} error={errors[`expense-${category}`] ?? (category === 'Bills' ? errors.expenses : undefined)} />
        </article>
      })}
    </div>
    <div className="onboarding-live-total"><span>Estimated monthly expenses</span><strong>{formatMoney(monthlyExpenses, profile.currency)}</strong></div>
  </>
}

const debtTypes = ['Home loan', 'Personal loan', 'Car loan', 'Student loan', 'Credit card', 'Other']
const debtIcons: LucideIcon[] = [Home, WalletCards, CarFront, GraduationCap, CreditCard, CircleHelp]

export function DebtsStep({ profile, update, errors, currencySymbol, monthlyDebt }: StepProps) {
  const debts = profile.liabilities
  const setDebt = (index: number, changes: Partial<DebtDraft>) => update({ liabilities: debts.map((debt, debtIndex) => debtIndex === index ? { ...debt, ...changes } : debt) })
  return <>
    <StepHeading title="Any loans or card dues?" description="This helps us include your monthly commitments in the plan." />
    <div className="onboarding-choice-row">
      {[{ value: false, label: 'No' }, { value: true, label: 'Yes' }].map((answer) => <button type="button" key={String(answer.value)} className={`onboarding-answer-card ${profile.hasDebts === answer.value ? 'onboarding-choice-selected' : ''}`} aria-pressed={profile.hasDebts === answer.value} onClick={() => update({ hasDebts: answer.value, liabilities: answer.value && debts.length === 0 ? [{ type: 'Home loan', outstandingBalance: '', monthlyPayment: '', interestRate: '' }] : debts })}>{answer.label}</button>)}
    </div>
    <FieldError message={errors.hasDebts} />
    {profile.hasDebts && <div className="onboarding-form collection-list">
      <FieldError message={errors.debtBalance} />
      {debts.map((debt, index) => <section className="onboarding-entry-card" key={`debt-${index}`}>
        <div className="onboarding-entry-heading"><h2>{index === 0 ? 'Your debt' : `Debt ${index + 1}`}</h2>{debts.length > 1 && <button type="button" className="text-button danger-text" onClick={() => update({ liabilities: debts.filter((_, debtIndex) => debtIndex !== index) })}>Remove</button>}</div>
        <span className="choice-label">Debt type <b aria-hidden="true">*</b></span>
        <div className="onboarding-debt-types">{debtTypes.map((type, typeIndex) => <IconChoice key={type} value={type} selected={debt.type === type} label={type} Icon={debtIcons[typeIndex]} onClick={(nextType) => setDebt(index, { type: nextType })} />)}</div>
        <div className="onboarding-entry-fields">
          <AmountInput label="Amount left" value={debt.outstandingBalance} currencySymbol={currencySymbol} onChange={(outstandingBalance) => setDebt(index, { outstandingBalance })} required error={errors[`debtBalance-${index}`] ?? (index === 0 ? errors.debtBalance : undefined)} />
          <AmountInput label="Monthly EMI" value={debt.monthlyPayment} currencySymbol={currencySymbol} onChange={(monthlyPayment) => setDebt(index, { monthlyPayment })} required error={errors[`debtPayment-${index}`]} />
          <label className="field"><span>Interest rate <small>(optional)</small></span><span className={`rate-input-wrap ${errors[`debtInterest-${index}`] ? 'amount-input-error' : ''}`}><input className="input" type="number" min="0" step="0.01" value={debt.interestRate} onChange={(event) => setDebt(index, { interestRate: event.target.value })} /><span>%</span></span><FieldError message={errors[`debtInterest-${index}`]} /></label>
        </div>
      </section>)}
      <button type="button" className="button button-outline add-entry-button" onClick={() => update({ liabilities: [...debts, { type: 'Home loan', outstandingBalance: '', monthlyPayment: '', interestRate: '' }] })}>+ Add another loan or card</button>
    </div>}
    <div className="onboarding-live-total"><span>Monthly EMI total</span><strong>{formatMoney(monthlyDebt, profile.currency)}</strong></div>
  </>
}

const assetIcons: LucideIcon[] = [PiggyBank, Banknote, ChartNoAxesCombined, ChartNoAxesCombined, Sparkles, Home]

export function AssetsStep({ profile, update, errors, currencySymbol }: StepProps) {
  const updateAsset = (category: AssetCategory, changes: Partial<(typeof profile.assets)[number]>) => {
    update({ assets: profile.assets.map((asset) => asset.category === category ? { ...asset, ...changes } : asset) })
  }
  return <>
    <StepHeading title="Do you have savings or assets?" description="A rough value is enough. Skip this step if you’d rather add it later." />
    <div className="onboarding-asset-grid">
      {assetTypes.map((category, index) => {
        const asset = profile.assets.find((item) => item.category === category)
        const selected = asset?.selected ?? false
        return <article className={`onboarding-asset-card ${selected ? 'onboarding-asset-selected' : ''}`} key={category}>
          <button type="button" className="onboarding-asset-select" aria-pressed={selected} onClick={() => updateAsset(category, { selected: !selected })}>
            {(() => {
              const Icon = assetIcons[index]
              return <Icon size={20} aria-hidden="true" />
            })()}
            <strong>{category}</strong>
            <span>{selected ? 'Added' : 'Add this asset'}</span>
          </button>
          {selected && <AmountInput label="Approximate value" value={asset?.currentValue ?? ''} currencySymbol={currencySymbol} onChange={(currentValue) => updateAsset(category, { selected: true, currentValue })} error={errors[`asset-${category}`]} />}
        </article>
      })}
    </div>
  </>
}

const timeFrames = ['Under 1 year', '1–3 years', '3–5 years', '5+ years']
const priorityIcons: LucideIcon[] = [PiggyBank, CreditCard, Target, ChartNoAxesCombined, WalletCards, Clock3]
const comfortOptions = ['Not comfortable', 'A little uncomfortable', 'Neutral', 'Comfortable', 'Very comfortable']
const horizonOptions: Array<{ label: string; years: number }> = [
  { label: 'Under 1 year', years: 1 },
  { label: '1–3 years', years: 3 },
  { label: '3–5 years', years: 5 },
  { label: '5–10 years', years: 10 },
  { label: '10+ years', years: 20 },
]
const marketOptions = [
  { value: 'sell', label: 'Sell my investments' },
  { value: 'wait', label: 'Wait and see' },
  { value: 'invest_more', label: 'Invest more' },
]

export function PrioritiesStep({ profile, update, errors }: StepProps) {
  const togglePriority = (priority: string) => {
    if (profile.priorities.includes(priority)) update({ priorities: profile.priorities.filter((value) => value !== priority) })
    else if (profile.priorities.length < 3) update({ priorities: [...profile.priorities, priority] })
  }
  return <>
    <StepHeading title="What matters most to you?" description="Choose up to three priorities, then answer three quick questions to personalize guidance." />
    <section className="onboarding-priority-section">
      <div className="onboarding-section-label"><h2>Your priorities</h2><span>{profile.priorities.length}/3 chosen</span></div>
      <div className="onboarding-chip-grid">
        {priorities.map((priority, index) => {
          const Icon = priorityIcons[index]
          return <button type="button" key={priority} className={`onboarding-chip ${profile.priorities.includes(priority) ? 'onboarding-chip-selected' : ''}`} aria-pressed={profile.priorities.includes(priority)} onClick={() => togglePriority(priority)} disabled={!profile.priorities.includes(priority) && profile.priorities.length >= 3}><Icon size={14} aria-hidden="true" />{priority}</button>
        })}
      </div>
      <FieldError message={errors.priorities} />
      <label className="field horizon-field"><span>When would you like to make progress? <b aria-hidden="true">*</b></span><select className="input" value={profile.timeHorizon} onChange={(event) => update({ timeHorizon: event.target.value })}><option value="">Choose a time frame</option>{timeFrames.map((frame) => <option key={frame}>{frame}</option>)}</select><FieldError message={errors.timeHorizon} /></label>
    </section>
    <section className="onboarding-risk-section">
      <h2>Three quick questions</h2>
      <fieldset className="onboarding-question">
        <legend>How comfortable are you with investment ups and downs? <b aria-hidden="true">*</b></legend>
        <div className="onboarding-answer-grid">
          {comfortOptions.map((label, index) => {
            const value = index + 1
            return <button type="button" key={label} className={`onboarding-answer-card ${profile.riskComfort === value ? 'onboarding-choice-selected' : ''}`} aria-pressed={profile.riskComfort === value} onClick={() => update({ riskComfort: value })}>{label}</button>
          })}
        </div>
      </fieldset>
      <FieldError message={errors.riskComfort} />
      <fieldset className="onboarding-question">
        <legend>How long can you leave investments untouched? <b aria-hidden="true">*</b></legend>
        <div className="onboarding-answer-grid">
          {horizonOptions.map(({ label, years }) => <button type="button" key={label} className={`onboarding-answer-card ${profile.investmentHorizon === years ? 'onboarding-choice-selected' : ''}`} aria-pressed={profile.investmentHorizon === years} onClick={() => update({ investmentHorizon: years })}>{label}</button>)}
        </div>
      </fieldset>
      <FieldError message={errors.investmentHorizon} />
      <fieldset className="onboarding-question">
        <legend>If the market fell sharply, what would you most likely do? <b aria-hidden="true">*</b></legend>
        <div className="onboarding-answer-grid">
          {marketOptions.map((option) => <button type="button" key={option.value} className={`onboarding-answer-card ${profile.riskAnswer === option.value ? 'onboarding-choice-selected' : ''}`} aria-pressed={profile.riskAnswer === option.value} onClick={() => update({ riskAnswer: option.value })}>{option.label}</button>)}
        </div>
      </fieldset>
      <FieldError message={errors.riskAnswer} />
    </section>
  </>
}

type ReviewStepProps = StepProps & {
  monthlyLeft: number
  totalAssets: number
  totalDebt: number
  editStep: (step: number) => void
}

export function ReviewStep({
  profile,
  monthlyIncome,
  monthlyExpenses,
  monthlyDebt,
  monthlyLeft,
  totalAssets,
  totalDebt,
  editStep,
}: ReviewStepProps) {
  const shortfall = Math.max(0, -monthlyLeft)
  const summary = [
    { label: 'Personal', step: 0, value: `${profile.fullName || 'Not provided'} · ${profile.country || 'Country not set'}` },
    { label: 'Money preferences', step: 1, value: `${profile.currency} · ${profile.dateFormat}` },
    { label: 'Income', step: 2, value: `${profile.incomeSources.length} source${profile.incomeSources.length === 1 ? '' : 's'}` },
    { label: 'Expenses', step: 3, value: `${profile.expenses.filter((expense) => Number(expense.amount) > 0).length} categories` },
    { label: 'Debts', step: 4, value: profile.hasDebts ? `${profile.liabilities.length} loan${profile.liabilities.length === 1 ? '' : 's'}` : 'No loans or card dues' },
    { label: 'Assets', step: 5, value: `${profile.assets.filter((asset) => asset.selected).length} types` },
    { label: 'Priorities', step: 6, value: profile.priorities.join(', ') || 'No priorities selected' },
  ]
  return <>
    <StepHeading title="Your financial snapshot" description="A clear starting point, based on the estimates you shared." />
    <div className="review-stat-grid">
      {[
        { label: 'Monthly income', value: monthlyIncome, alert: false },
        { label: 'Monthly expenses', value: monthlyExpenses, alert: false },
        { label: 'Monthly EMI', value: monthlyDebt, alert: false },
        { label: 'Money left over', value: monthlyLeft, alert: monthlyLeft < 0 },
      ].map((item) => <article className={`review-stat-card ${item.alert ? 'review-stat-warning' : ''}`} key={item.label}>
        <span>{item.label}</span><strong>{formatMoney(item.value, profile.currency)}</strong>
      </article>)}
    </div>
    {shortfall > 0 && <p className="onboarding-shortfall review-shortfall" role="status">Your monthly expenses and EMI exceed your income by {formatMoney(shortfall, profile.currency)}.</p>}
    <ReviewCharts currency={profile.currency} income={monthlyIncome} expenses={profile.expenses} monthlyExpenses={monthlyExpenses} monthlyDebt={monthlyDebt} monthlyLeft={Math.max(0, monthlyLeft)} assets={profile.assets} totalDebt={totalDebt} />
    <section className="review-summary-section">
      <h2>Review your answers</h2>
      <div className="review-summary-cards">
        {summary.map((item) => <article className="review-summary-card" key={item.label}>
          <div><span>{item.label}</span><strong>{item.value}</strong></div>
          <button type="button" className="text-button" onClick={() => editStep(item.step)}>Edit</button>
        </article>)}
      </div>
      <div className="review-footnote">
        <span>Assets {formatMoney(totalAssets, profile.currency)}</span>
        <span>Debt {formatMoney(totalDebt, profile.currency)}</span>
      </div>
    </section>
  </>
}
