import { useMemo, useState } from 'react'

const currencies: Array<[string, string, string]> = [
  ['INR','₹','Indian Rupee'], ['USD','$','US Dollar'], ['EUR','€','Euro'], ['GBP','£','British Pound'],
  ['AED','د.إ','UAE Dirham'], ['CAD','$','Canadian Dollar'], ['AUD','$','Australian Dollar'],
  ['JPY','¥','Japanese Yen'], ['SGD','$','Singapore Dollar'], ['CHF','CHF','Swiss Franc'],
  ['CNY','¥','Chinese Yuan'], ['NZD','$','New Zealand Dollar'], ['HKD','$','Hong Kong Dollar'],
  ['KRW','₩','South Korean Won'], ['ZAR','R','South African Rand'], ['BRL','R$','Brazilian Real'],
  ['MXN','$','Mexican Peso'], ['RUB','₽','Russian Ruble'], ['SAR','﷼','Saudi Riyal'],
  ['THB','฿','Thai Baht'], ['MYR','RM','Malaysian Ringgit'], ['IDR','Rp','Indonesian Rupiah'],
  ['PHP','₱','Philippine Peso'], ['PKR','₨','Pakistani Rupee'], ['BDT','৳','Bangladeshi Taka'],
  ['LKR','Rs','Sri Lankan Rupee'], ['NPR','₨','Nepalese Rupee'], ['QAR','ر.ق','Qatari Riyal'],
  ['KWD','د.ك','Kuwaiti Dinar'], ['BHD','د.ب','Bahraini Dinar'], ['OMR','ر.ع','Omani Rial'],
  ['EGP','E£','Egyptian Pound'], ['NGN','₦','Nigerian Naira'], ['KES','KSh','Kenyan Shilling'],
  ['GHS','₵','Ghanaian Cedi'], ['TRY','₺','Turkish Lira'], ['ILS','₪','Israeli New Shekel'],
  ['PLN','zł','Polish Zloty'], ['CZK','Kč','Czech Koruna'], ['HUF','Ft','Hungarian Forint'],
  ['RON','lei','Romanian Leu'], ['DKK','kr','Danish Krone'], ['SEK','kr','Swedish Krona'],
  ['NOK','kr','Norwegian Krone'], ['ISK','kr','Icelandic Krona'], ['TWD','NT$','New Taiwan Dollar'],
]

export function CurrencySelect({ label, value, onChange }: { label: string; value: string; onChange: (code: string) => void }) {
  const [open, setOpen] = useState(false)
  const [search, setSearch] = useState('')
  const selected = currencies.find(([code]) => code === value)
  const options = useMemo(() => {
    const query = search.trim().toLowerCase()
    return currencies.filter(([code, symbol, name]) => !query || code.toLowerCase().includes(query) || name.toLowerCase().includes(query) || symbol.toLowerCase().includes(query))
  }, [search])
  return <label className="field currency-field">
    <span>{label}</span>
    <button type="button" className="input currency-trigger" aria-haspopup="listbox" aria-expanded={open} onClick={() => setOpen(!open)}>
      <span>{selected ? `${selected[1]} ${selected[0]} — ${selected[2]}` : `${value || 'Choose currency'}`}</span>
      <span aria-hidden="true">⌄</span>
    </button>
    {open && <div className="currency-menu">
      <input className="input currency-search" autoFocus placeholder="Search currency or code…" value={search} onChange={(e) => setSearch(e.target.value)} />
      <div className="currency-options" role="listbox">
        {options.map(([code, symbol, name]) => <button type="button" role="option" aria-selected={value === code} key={code} className={value === code ? 'currency-option currency-option-selected' : 'currency-option'} onClick={() => { onChange(code); setOpen(false); setSearch('') }}>
          <strong>{symbol}</strong><span><b>{code}</b><small>{name}</small></span>
        </button>)}
        {options.length === 0 && <div className="currency-empty">No matching currency</div>}
      </div>
    </div>}
  </label>
}
