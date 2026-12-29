export const expenseCategories = [
  'Rent/Home',
  'Food',
  'Transport',
  'Bills',
  'Education',
  'Health',
  'Entertainment',
  'Other',
] as const

export const incomeTypes = [
  'Salary',
  'Business Income',
  'Freelancing / Contract Work',
  'Rental Income',
  'Investment Income',
  'Interest Income',
  'Pension / Retirement',
  'Government Benefits',
  'Other Income',
] as const

export const assetTypes = ['Savings', 'FD', 'Mutual funds', 'Stocks', 'Gold', 'Property'] as const

export const priorities = [
  'Emergency fund',
  'Clear debt',
  'Save for a goal',
  'Invest',
  'Control spending',
  'Retirement',
] as const

export type IncomeType = typeof incomeTypes[number]
export type ExpenseCategory = typeof expenseCategories[number]
export type AssetCategory = typeof assetTypes[number]

export type IncomeDraft = {
  category: IncomeType
  amount: string
  frequency: string
  nextPaymentDate: string
}

export type ExpenseDraft = {
  category: ExpenseCategory
  amount: string
}

export type DebtDraft = {
  type: string
  outstandingBalance: string
  monthlyPayment: string
  interestRate: string
}

export type AssetDraft = {
  category: AssetCategory
  currentValue: string
  selected: boolean
}

export type OnboardingDraft = {
  fullName: string
  country: string
  dateOfBirth: string
  employmentStatus: string
  occupation: string
  dependents: number
  currency: string
  dateFormat: string
  numberFormat: string
  timezone: string
  monthlySavingsTarget: string
  incomeSources: IncomeDraft[]
  expenses: ExpenseDraft[]
  hasDebts: boolean | null
  liabilities: DebtDraft[]
  assets: AssetDraft[]
  priorities: string[]
  timeHorizon: string
  riskComfort: number | null
  investmentHorizon: number | null
  riskAnswer: string
}

export type StepProps = {
  profile: OnboardingDraft
  update: (changes: Partial<OnboardingDraft>) => void
  errors: Record<string, string>
  currencySymbol: string
  monthlyIncome: number
  monthlyExpenses: number
  monthlyDebt: number
}

export const countryOptions = [
  'India',
  'United States',
  'United Kingdom',
  'Canada',
  'United Arab Emirates',
  'Australia',
  'Germany',
  'France',
  'Singapore',
  'South Africa',
  'Japan',
  'Other',
]

export function countryDefaults(country: string) {
  const defaults: Record<string, { currency: string; dateFormat: string; numberFormat: string }> = {
    India: { currency: 'INR', dateFormat: 'DD/MM/YYYY', numberFormat: '1,23,456.78' },
    'United States': { currency: 'USD', dateFormat: 'MM/DD/YYYY', numberFormat: '123,456.78' },
    'United Kingdom': { currency: 'GBP', dateFormat: 'DD/MM/YYYY', numberFormat: '123,456.78' },
    Canada: { currency: 'CAD', dateFormat: 'YYYY-MM-DD', numberFormat: '123,456.78' },
    'United Arab Emirates': { currency: 'AED', dateFormat: 'DD/MM/YYYY', numberFormat: '123,456.78' },
    Australia: { currency: 'AUD', dateFormat: 'DD/MM/YYYY', numberFormat: '123,456.78' },
    Germany: { currency: 'EUR', dateFormat: 'DD.MM.YYYY', numberFormat: '123.456,78' },
    France: { currency: 'EUR', dateFormat: 'DD/MM/YYYY', numberFormat: '123 456,78' },
    Singapore: { currency: 'SGD', dateFormat: 'DD/MM/YYYY', numberFormat: '123,456.78' },
    'South Africa': { currency: 'ZAR', dateFormat: 'YYYY/MM/DD', numberFormat: '123 456,78' },
    Japan: { currency: 'JPY', dateFormat: 'YYYY/MM/DD', numberFormat: '123,456' },
  }
  return defaults[country] ?? { currency: 'USD', dateFormat: 'YYYY-MM-DD', numberFormat: '123,456.78' }
}

export function ageFromDateOfBirth(dateOfBirth: string, now = new Date()) {
  if (!dateOfBirth) return null
  const birthDate = new Date(`${dateOfBirth}T00:00:00`)
  if (Number.isNaN(birthDate.getTime())) return null
  let age = now.getFullYear() - birthDate.getFullYear()
  const monthDifference = now.getMonth() - birthDate.getMonth()
  if (monthDifference < 0 || (monthDifference === 0 && now.getDate() < birthDate.getDate())) age -= 1
  return age
}

export function monthlyAmount(amount: string | number, frequency: string) {
  const value = Number(amount || 0)
  if (frequency === 'Weekly') return value * 52 / 12
  if (frequency === 'Biweekly') return value * 26 / 12
  if (frequency === 'Twice a month') return value * 2
  if (frequency === 'Annually') return value / 12
  return value
}

export function currencySymbol(currency: string) {
  try {
    return new Intl.NumberFormat(undefined, { style: 'currency', currency, maximumFractionDigits: 0 })
      .formatToParts(1)
      .find((part) => part.type === 'currency')?.value ?? currency
  } catch {
    return currency
  }
}

export function formatMoney(value: number, currency: string) {
  try {
    return new Intl.NumberFormat(currency === 'INR' ? 'en-IN' : undefined,
      {
        style: 'currency',
        currency,
        minimumFractionDigits: currency === 'INR' ? 0 : undefined,
        maximumFractionDigits: 2,
      }).format(value)
  } catch {
    return `${currency} ${value.toFixed(2)}`
  }
}
