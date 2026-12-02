import { useState, type FormEvent, type ReactNode } from 'react'
import {
  extractServerErrors,
  validateEmail,
  validatePassword,
  type FieldErrors,
} from '../utils/validation'

interface AuthFormProps {
  title: string
  subtitle: string
  submitLabel: string
  submittingLabel: string
  checkPasswordLength?: boolean
  passwordAutoComplete: 'current-password' | 'new-password'
  banner?: ReactNode
  footer: ReactNode
  onSubmit: (email: string, password: string) => Promise<void>
}

export function AuthForm({
  title,
  subtitle,
  submitLabel,
  submittingLabel,
  checkPasswordLength = false,
  passwordAutoComplete,
  banner,
  footer,
  onSubmit,
}: AuthFormProps) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [serverError, setServerError] = useState<string | null>(null)
  const [isSubmitting, setIsSubmitting] = useState(false)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setServerError(null)

    const emailError = validateEmail(email)
    const passwordError = validatePassword(password, { checkLength: checkPasswordLength })
    if (emailError || passwordError) {
      setFieldErrors({ email: emailError, password: passwordError })
      return
    }

    setFieldErrors({})
    setIsSubmitting(true)
    try {
      await onSubmit(email, password)
    } catch (err) {
      const parsed = extractServerErrors(err)
      setServerError(parsed.banner)
      setFieldErrors(parsed.fieldErrors)
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <section className="mx-auto w-full max-w-md rounded-xl border border-stone-200 bg-white p-6 shadow-xs sm:p-8">
      <div className="mb-6 space-y-1">
        <h1 className="text-2xl font-bold tracking-tight text-stone-900">{title}</h1>
        <p className="text-sm text-stone-600">{subtitle}</p>
      </div>

      {banner}

      {serverError && (
        <div
          role="alert"
          className="mb-4 rounded-lg border border-red-200 bg-red-50 px-3.5 py-2.5 text-sm text-red-700"
        >
          {serverError}
        </div>
      )}

      <form onSubmit={handleSubmit} noValidate className="space-y-4">
        <div>
          <label htmlFor="email" className="block text-sm font-medium text-stone-800">
            Email
          </label>
          <input
            id="email"
            name="email"
            type="email"
            autoComplete="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            aria-invalid={Boolean(fieldErrors.email)}
            className="mt-1.5 block w-full rounded-lg border border-stone-300 px-3 py-2.5 text-sm text-stone-900 placeholder:text-stone-400 focus:border-stone-900 focus:outline-none focus:ring-1 focus:ring-stone-900"
            placeholder="you@example.com"
          />
          {fieldErrors.email && (
            <p className="mt-1 text-xs text-red-600">{fieldErrors.email}</p>
          )}
        </div>

        <div>
          <label htmlFor="password" className="block text-sm font-medium text-stone-800">
            Password
          </label>
          <input
            id="password"
            name="password"
            type="password"
            autoComplete={passwordAutoComplete}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            aria-invalid={Boolean(fieldErrors.password)}
            className="mt-1.5 block w-full rounded-lg border border-stone-300 px-3 py-2.5 text-sm text-stone-900 placeholder:text-stone-400 focus:border-stone-900 focus:outline-none focus:ring-1 focus:ring-stone-900"
            placeholder={checkPasswordLength ? '8 to 72 characters' : 'Enter your password'}
          />
          {fieldErrors.password && (
            <p className="mt-1 text-xs text-red-600">{fieldErrors.password}</p>
          )}
        </div>

        <button
          type="submit"
          disabled={isSubmitting}
          className="w-full rounded-lg bg-stone-900 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-stone-800 disabled:cursor-not-allowed disabled:opacity-60"
        >
          {isSubmitting ? submittingLabel : submitLabel}
        </button>
      </form>

      <div className="mt-6 text-center text-sm text-stone-600">{footer}</div>
    </section>
  )
}
