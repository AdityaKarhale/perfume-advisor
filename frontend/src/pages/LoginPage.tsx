import { Link, useLocation, useNavigate } from 'react-router-dom'
import { AuthForm } from '../components/AuthForm'
import { useAuth } from '../context/useAuth'

export function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const registered = Boolean((location.state as { registered?: boolean } | null)?.registered)

  async function handleLogin(email: string, password: string) {
    await login(email, password)
    navigate('/', { replace: true })
  }

  return (
    <AuthForm
      title="Sign in"
      subtitle="Access your perfume collection and recommendations."
      submitLabel="Sign in"
      submittingLabel="Signing in..."
      passwordAutoComplete="current-password"
      onSubmit={handleLogin}
      banner={
        registered ? (
          <div
            role="status"
            className="mb-4 rounded-lg border border-emerald-200 bg-emerald-50 px-3.5 py-2.5 text-sm text-emerald-800"
          >
            Account created. Please sign in.
          </div>
        ) : undefined
      }
      footer={
        <>
          Don&apos;t have an account?{' '}
          <Link to="/register" className="font-semibold text-stone-900 underline underline-offset-4">
            Create one
          </Link>
        </>
      }
    />
  )
}
