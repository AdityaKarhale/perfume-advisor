import { ApiError } from '../api/client'

export interface FieldErrors {
  email?: string
  password?: string
}

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

export function validateEmail(email: string): string | undefined {
  const trimmed = email.trim()
  if (!trimmed) {
    return 'Email is required'
  }
  if (!EMAIL_PATTERN.test(trimmed)) {
    return 'Email must be valid'
  }
  return undefined
}

export function validatePassword(
  password: string,
  options: { checkLength?: boolean } = {},
): string | undefined {
  if (!password.trim()) {
    return 'Password is required'
  }
  if (options.checkLength && (password.length < 8 || password.length > 72)) {
    return 'Password must be between 8 and 72 characters'
  }
  return undefined
}

export function extractServerErrors(err: unknown): {
  banner: string
  fieldErrors: FieldErrors
} {
  if (err instanceof ApiError) {
    return {
      banner: err.problem?.detail ?? err.message,
      fieldErrors: {
        email: err.problem?.errors?.email,
        password: err.problem?.errors?.password,
      },
    }
  }
  return {
    banner: 'Something went wrong. Please try again.',
    fieldErrors: {},
  }
}
