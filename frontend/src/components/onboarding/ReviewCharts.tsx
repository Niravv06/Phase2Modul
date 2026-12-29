import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts'
import type { AssetDraft, ExpenseDraft } from './types'
import { expenseCategories, formatMoney } from './types'

const chartColors = ['#72936e', '#b89b68', '#7892aa', '#9a83b4', '#c47d69', '#739f99', '#b5819b', '#8e9887', '#526e50', '#c7ae78']

type ReviewChartsProps = {
  currency: string
  income: number
  expenses: ExpenseDraft[]
  monthlyExpenses: number
  monthlyDebt: number
  monthlyLeft: number
  assets: AssetDraft[]
  totalDebt: number
}

function EmptyChart({ children }: { children: string }) {
  return <p className="onboarding-chart-empty">{children}</p>
}

function MoneyTooltip({ active, payload, currency }: { active?: boolean; payload?: Array<{ name?: string; value?: number }>; currency: string }) {
  if (!active || !payload?.length) return null
  return <div className="onboarding-chart-tooltip">
    <strong>{payload[0].name}</strong>
    <span>{formatMoney(Number(payload[0].value ?? 0), currency)}</span>
  </div>
}

export function ReviewCharts({
  currency,
  income,
  expenses,
  monthlyExpenses,
  monthlyDebt,
  monthlyLeft,
  assets,
  totalDebt,
}: ReviewChartsProps) {
  const expenseSlices = expenseCategories
    .map((category) => ({
      name: category,
      value: expenses.filter((expense) => expense.category === category)
        .reduce((sum, expense) => sum + Number(expense.amount || 0), 0),
    }))
    .filter((slice) => slice.value > 0)
  const allocation = [
    ...expenseSlices,
    ...(monthlyDebt > 0 ? [{ name: 'EMI', value: monthlyDebt }] : []),
    ...(monthlyLeft > 0 ? [{ name: 'Money left', value: monthlyLeft }] : []),
  ]
  const assetSlices = assets
    .filter((asset) => asset.selected && Number(asset.currentValue) > 0)
    .map((asset) => ({ name: asset.category, value: Number(asset.currentValue) }))
  const totalAssets = assetSlices.reduce((sum, asset) => sum + asset.value, 0)
  const barData = [
    { name: 'Income', value: income },
    { name: 'Expenses', value: monthlyExpenses },
    { name: 'EMI', value: monthlyDebt },
  ]
  const hasMonthlyData = income > 0 || monthlyExpenses > 0 || monthlyDebt > 0
  const axisColor = 'var(--onboarding-muted)'

  return <section className="onboarding-charts" aria-label="Financial charts">
    <h2>Your monthly picture</h2>
    <div className="onboarding-chart-grid">
      <article className="onboarding-chart-card">
        <h3>Where your income goes</h3>
        {income <= 0 || allocation.length === 0
          ? <EmptyChart>{income <= 0 ? 'Add income to see how your monthly money is allocated.' : 'Add expenses to see where your income goes.'}</EmptyChart>
          : <>
            <div className="onboarding-chart">
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie data={allocation} dataKey="value" nameKey="name" innerRadius="54%" outerRadius="78%" paddingAngle={2}>
                    {allocation.map((entry, index) => <Cell key={entry.name} fill={chartColors[index % chartColors.length]} />)}
                  </Pie>
                  <Tooltip content={<MoneyTooltip currency={currency} />} />
                  <Legend />
                </PieChart>
              </ResponsiveContainer>
            </div>
          </>}
      </article>
      <article className="onboarding-chart-card">
        <h3>Monthly income vs outflow</h3>
        {!hasMonthlyData
          ? <EmptyChart>Add income or monthly amounts to compare your cash flow.</EmptyChart>
          : <div className="onboarding-chart onboarding-chart-bar">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={barData} margin={{ top: 8, right: 8, bottom: 4, left: 8 }}>
                <CartesianGrid stroke="var(--onboarding-grid)" strokeDasharray="3 3" />
                <XAxis dataKey="name" tick={{ fill: axisColor, fontSize: 11 }} />
                <YAxis tick={{ fill: axisColor, fontSize: 10 }} tickFormatter={(value: number) => new Intl.NumberFormat(undefined, { notation: 'compact' }).format(value)} />
                <Tooltip content={<MoneyTooltip currency={currency} />} />
                <Legend />
                <Bar dataKey="value" name="Monthly amount" radius={[5, 5, 0, 0]}>
                  {barData.map((entry, index) => <Cell key={entry.name} fill={chartColors[index]} />)}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>}
      </article>
      <article className="onboarding-chart-card">
        <h3>Assets by type</h3>
        {assetSlices.length === 0
          ? <EmptyChart>No assets added yet. You can add them later from your profile.</EmptyChart>
          : <div className="onboarding-chart">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={assetSlices} dataKey="value" nameKey="name" innerRadius="54%" outerRadius="78%" paddingAngle={2}>
                  {assetSlices.map((entry, index) => <Cell key={entry.name} fill={chartColors[index % chartColors.length]} />)}
                </Pie>
                <Tooltip content={<MoneyTooltip currency={currency} />} />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </div>}
      </article>
      <article className="onboarding-chart-card">
        <h3>Total assets vs total debt</h3>
        {totalAssets === 0 && totalDebt === 0
          ? <EmptyChart>No assets or debt added to compare yet.</EmptyChart>
          : <div className="onboarding-chart onboarding-chart-bar">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={[{ name: 'Assets', value: totalAssets }, { name: 'Debt', value: totalDebt }]} margin={{ top: 8, right: 8, bottom: 4, left: 8 }}>
                <CartesianGrid stroke="var(--onboarding-grid)" strokeDasharray="3 3" />
                <XAxis dataKey="name" tick={{ fill: axisColor, fontSize: 11 }} />
                <YAxis tick={{ fill: axisColor, fontSize: 10 }} tickFormatter={(value: number) => new Intl.NumberFormat(undefined, { notation: 'compact' }).format(value)} />
                <Tooltip content={<MoneyTooltip currency={currency} />} />
                <Legend />
                <Bar dataKey="value" name="Total value" radius={[5, 5, 0, 0]}>
                  <Cell fill={chartColors[0]} />
                  <Cell fill={chartColors[4]} />
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>}
      </article>
    </div>
  </section>
}
