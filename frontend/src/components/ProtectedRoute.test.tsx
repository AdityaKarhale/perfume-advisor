import { render, screen } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { describe, expect, it, vi } from 'vitest'
import { AuthContext, type AuthContextValue } from '../context/useAuth'
import { ProtectedRoute } from './ProtectedRoute'

function renderWithAuth(overrides: Partial<AuthContextValue>) {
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
      <MemoryRouter initialEntries={['/']}>
        <Routes>
          <Route element={<ProtectedRoute />}>
            <Route path="/" element={<h1>Protected Home</h1>} />
          </Route>
          <Route path="/login" element={<h1>Login Screen</h1>} />
        </Routes>
      </MemoryRouter>
    </AuthContext.Provider>,
  )
}

describe('ProtectedRoute', () => {
  it('redirects to /login when logged out', () => {
    renderWithAuth({ user: null, isLoading: false })

    expect(screen.getByRole('heading', { name: 'Login Screen' })).toBeInTheDocument()
    expect(screen.queryByRole('heading', { name: 'Protected Home' })).not.toBeInTheDocument()
  })

  it('renders child route when user is authenticated', () => {
    renderWithAuth({
      user: {
        id: 'user-1',
        email: 'alice@example.com',
        createdAt: '2026-12-03T00:00:00Z',
      },
      isLoading: false,
    })

    expect(screen.getByRole('heading', { name: 'Protected Home' })).toBeInTheDocument()
  })
})
