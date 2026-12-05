import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it, vi } from 'vitest'
import { ApiError } from '../api/client'
import { AuthContext, type AuthContextValue } from '../context/useAuth'
import { LoginPage } from './LoginPage'

function renderLoginPage(overrides: Partial<AuthContextValue> = {}) {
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
      <MemoryRouter initialEntries={['/login']}>
        <LoginPage />
      </MemoryRouter>
    </AuthContext.Provider>,
  )

  return value
}

describe('LoginPage', () => {
  it('calls login on submit with valid credentials', async () => {
    const loginMock = vi.fn().mockResolvedValue({
      id: 'user-1',
      email: 'alice@example.com',
      createdAt: '2026-12-03T00:00:00Z',
    })
    renderLoginPage({ login: loginMock })

    fireEvent.change(screen.getByLabelText(/email/i), {
      target: { value: 'alice@example.com' },
    })
    fireEvent.change(screen.getByLabelText(/password/i), {
      target: { value: 'strongPass123' },
    })
    fireEvent.click(screen.getByRole('button', { name: /sign in/i }))

    await waitFor(() => {
      expect(loginMock).toHaveBeenCalledWith('alice@example.com', 'strongPass123')
    })
  })

  it('shows ProblemDetail error message on 401 response', async () => {
    const loginMock = vi.fn().mockRejectedValue(
      new ApiError(401, 'Invalid email or password', {
        status: 401,
        title: 'Unauthorized',
        detail: 'Invalid email or password',
      }),
    )
    renderLoginPage({ login: loginMock })

    fireEvent.change(screen.getByLabelText(/email/i), {
      target: { value: 'alice@example.com' },
    })
    fireEvent.change(screen.getByLabelText(/password/i), {
      target: { value: 'wrongPass123' },
    })
    fireEvent.click(screen.getByRole('button', { name: /sign in/i }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Invalid email or password')
  })
})
