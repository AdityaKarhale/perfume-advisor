import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it } from 'vitest'
import { AppRoutes } from './App'

describe('AppRoutes', () => {
  it('renders the header and placeholder home page at /', () => {
    render(
      <MemoryRouter initialEntries={['/']}>
        <AppRoutes />
      </MemoryRouter>,
    )

    expect(screen.getByRole('link', { name: 'Perfume Advisor' })).toBeInTheDocument()
    expect(screen.getByRole('heading', { name: /Welcome to Perfume Advisor/i })).toBeInTheDocument()
  })

  it('renders the login route at /login', () => {
    render(
      <MemoryRouter initialEntries={['/login']}>
        <AppRoutes />
      </MemoryRouter>,
    )

    expect(screen.getByRole('heading', { name: /Sign in/i })).toBeInTheDocument()
  })

  it('renders the register route at /register', () => {
    render(
      <MemoryRouter initialEntries={['/register']}>
        <AppRoutes />
      </MemoryRouter>,
    )

    expect(screen.getByRole('heading', { name: /Create an account/i })).toBeInTheDocument()
  })
})
