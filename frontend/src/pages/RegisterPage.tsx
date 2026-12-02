import { Link, useNavigate } from 'react-router-dom'
import { AuthForm } from '../components/AuthForm'
import { useAuth } from '../context/useAuth'

export function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()

  async function handleRegister(email: string, password: string) {
    await register(email, password)
    navigate('/login', { replace: true, state: { registered: true } })
  }

  return (
    <AuthForm
      title="Create an account"
      subtitle="Start building your personal perfume collection."
      submitLabel="Create account"
      submittingLabel="Creating account..."
      checkPasswordLength
      passwordAutoComplete="new-password"
      onSubmit={handleRegister}
      footer={
        <>
          Already have an account?{' '}
          <Link to="/login" className="font-semibold text-stone-900 underline underline-offset-4">
            Sign in
          </Link>
        </>
      }
    />
  )
}
