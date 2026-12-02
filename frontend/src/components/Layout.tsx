import { Link, NavLink, Outlet } from 'react-router-dom'
import { useAuth } from '../context/useAuth'

const navLinkClass = ({ isActive }: { isActive: boolean }) =>
  isActive
    ? 'text-sm font-semibold text-stone-900 underline underline-offset-4'
    : 'text-sm font-medium text-stone-600 hover:text-stone-900'

export function Layout() {
  const { user, logout } = useAuth()

  return (
    <div className="min-h-screen bg-stone-50 text-stone-900">
      <header className="border-b border-stone-200 bg-white">
        <div className="mx-auto flex max-w-4xl items-center justify-between px-4 py-4">
          <Link to="/" className="text-lg font-semibold tracking-tight text-stone-900">
            Perfume Advisor
          </Link>
          <nav className="flex items-center gap-4 sm:gap-6" aria-label="Main navigation">
            {user ? (
              <>
                <NavLink to="/" end className={navLinkClass}>
                  Home
                </NavLink>
                <button
                  type="button"
                  onClick={() => void logout()}
                  className="text-sm font-medium text-stone-600 hover:text-stone-900"
                >
                  Log out
                </button>
              </>
            ) : (
              <>
                <NavLink to="/login" className={navLinkClass}>
                  Login
                </NavLink>
                <NavLink to="/register" className={navLinkClass}>
                  Register
                </NavLink>
              </>
            )}
          </nav>
        </div>
      </header>

      <main className="mx-auto max-w-4xl px-4 py-8 sm:py-10">
        <Outlet />
      </main>
    </div>
  )
}
