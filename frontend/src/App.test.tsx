import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it, vi } from 'vitest'
import { AppRoutes } from './App'
import { AuthContext, type AuthContextValue } from './context/useAuth'

function renderRoutes(initialPath: string, overrides: Partial<AuthContextValue> = {}) {
  const value: AuthContextValue = {
    user: null,
    isLoading: false,
    login: vi.fn(),
    register: vi.fn(),
    logout: vi.fn(),
    ...overrides,
  }

  render(
    <AuthContext.Provider value={value}>
      <MemoryRouter initialEntries={[initialPath]}>
        <AppRoutes />
      </MemoryRouter>
    </AuthContext.Provider>,
  )
}

describe('AppRoutes', () => {
  it('renders the header and signed-in home page at /', () => {
    renderRoutes('/', {
      user: {
        id: 'user-1',
        email: 'alice@example.com',
        createdAt: '2026-12-03T00:00:00Z',
      },
    })

    expect(screen.getByRole('link', { name: 'Perfume Advisor' })).toBeInTheDocument()
    expect(screen.getByRole('heading', { name: /Welcome to Perfume Advisor/i })).toBeInTheDocument()
    expect(screen.getByText('alice@example.com')).toBeInTheDocument()
  })

  it('renders the login route at /login', () => {
    renderRoutes('/login')

    expect(screen.getByRole('heading', { name: /Sign in/i })).toBeInTheDocument()
  })

  it('renders the register route at /register', () => {
    renderRoutes('/register')

    expect(screen.getByRole('heading', { name: /Create an account/i })).toBeInTheDocument()
  })
})
