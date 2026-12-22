import { forwardRef, useState } from 'react'
import type { ButtonHTMLAttributes, InputHTMLAttributes, PropsWithChildren, ReactNode } from 'react'
import { X } from 'lucide-react'

export function Button({ children, className = '', ...props }: ButtonHTMLAttributes<HTMLButtonElement>) {
  return <button className={`button ${className}`} {...props}>{children}</button>
}
export const Input = forwardRef<HTMLInputElement, InputHTMLAttributes<HTMLInputElement> & { label: string; error?: string }>(
  function Input({ label, error, ...props }, ref) {
    return <label className="field"><span>{label}</span><input ref={ref} className={`input ${error ? 'input-error' : ''}`} {...props} />{error && <small className="error-text">{error}</small>}</label>
  },
)
export function Card({ children, className = '' }: PropsWithChildren<{ className?: string }>) { return <section className={`card ${className}`}>{children}</section> }
export function Modal({ open, onClose, title, children }: PropsWithChildren<{ open: boolean; onClose: () => void; title: string }>) {
  if (!open) return null
  return <div className="modal-backdrop" onMouseDown={onClose}><section className="modal" onMouseDown={(e) => e.stopPropagation()}><div className="modal-heading"><h2>{title}</h2><button className="icon-button" onClick={onClose} aria-label="Close"><X size={18} /></button></div>{children}</section></div>
}
export function Toast({ message, onClose }: { message: string; onClose: () => void }) {
  return <div role="status" className="toast">{message}<button className="icon-button" onClick={onClose} aria-label="Dismiss"><X size={16} /></button></div>
}
export function Stepper({ steps, current }: { steps: string[]; current: number }) {
  return <div className="stepper">{steps.map((step, index) => <div key={step} className={`step ${index <= current ? 'step-active' : ''}`}><span className="step-dot">{index + 1}</span><span>{step}</span></div>)}</div>
}
export function Skeleton({ className = '' }: { className?: string }) { return <div className={`skeleton ${className}`} aria-hidden="true" /> }
export function ThemeToggle() {
  const [dark, setDark] = useState(document.documentElement.classList.contains('dark'))
  return <button className="icon-button theme-toggle" title="Toggle dark mode" onClick={() => { document.documentElement.classList.toggle('dark'); setDark(!dark) }}>{dark ? '☼' : '☾'}</button>
}
export function PageTitle({ eyebrow, title, action }: { eyebrow?: string; title: string; action?: ReactNode }) {
  return <div className="page-title"><div>{eyebrow && <span className="eyebrow">{eyebrow}</span>}<h1>{title}</h1></div>{action}</div>
}
