import { beforeEach, expect, it, vi } from 'vitest'
import { fireEvent, render, screen } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router-dom'
import { routes } from '../../app/routes.jsx'
import { authService } from './service.js'
import { validRegistrationPassword } from './passwordPolicy.js'
vi.mock('./service.js', () => ({ authService: { signIn: vi.fn(), currentUser: vi.fn(), register: vi.fn(), googleConfig: vi.fn() } }))
const password = 'abcdefgh'
beforeEach(() => { vi.resetAllMocks(); authService.register.mockResolvedValue({ message: 'Account created.' }); authService.googleConfig.mockResolvedValue({ enabled: false }) })
function renderRoute(path) { const router = createMemoryRouter(routes, { initialEntries: [path] }); return { router, ...render(<RouterProvider router={router} />) } }
function fillRegistration(confirm = password) {
 for (const [label, value] of [[/^Full name/, 'New User'], [/^Username/, 'new.user'], [/^Email/, 'new@example.test'], [/^Password/, password], [/^Confirm password/, confirm]]) fireEvent.change(screen.getByLabelText(label), { target: { value } })
}
it('links Sign In to registration without role or email-verification controls', async () => {
 renderRoute('/login'); fireEvent.click(screen.getByRole('link', { name: 'Sign up' }))
 expect(await screen.findByRole('heading', { name: 'Create your BrewSkill account' })).toBeTruthy()
 expect(screen.queryByRole('combobox')).toBeNull(); expect(screen.queryByText(/verify your email/i)).toBeNull()
})
it('validates required fields and password confirmation before calling the API', () => {
 renderRoute('/register');fireEvent.click(screen.getByRole('button', { name: 'Create account' }))
 expect(screen.queryByText('Enter a valid email address.')).toBeNull();expect(screen.getByText('Passwords must match.')).toBeTruthy()
 fillRegistration('different');fireEvent.click(screen.getByRole('button', { name: 'Create account' }));expect(authService.register).not.toHaveBeenCalled()
})
it('validates exact Unicode password boundaries and every prohibited whitespace', () => {
 for (const good of ['abcdefgh', 'abcdefghi', '12345678', 'abc12345', 'abc@1234', 'é'.repeat(36), '😀'.repeat(8)]) expect(validRegistrationPassword(good)).toBe(true)
 for (const bad of ['abc1234', 'a'.repeat(73), 'é'.repeat(37), 'abcdefgh\uD800']) expect(validRegistrationPassword(bad)).toBe(false)
 for (const cp of [9,10,11,12,13,32,0x85,0xA0,0x1680,0x2000,0x2001,0x2002,0x2003,0x2004,0x2005,0x2006,0x2007,0x2008,0x2009,0x200A,0x2028,0x2029,0x202F,0x205F,0x3000,0xFEFF]) {
  for (const value of [`${String.fromCodePoint(cp)}abcdefgh`, `abcd${String.fromCodePoint(cp)}efgh`, `abcdefgh${String.fromCodePoint(cp)}`]) expect(validRegistrationPassword(value)).toBe(false)
 }
})
it('supports show and hide without storing credentials', () => {
 renderRoute('/register');fillRegistration()
 fireEvent.click(screen.getByRole('button', { name: 'Show passwords' }));expect(screen.getByLabelText(/^Password/).type).toBe('text')
 fireEvent.click(screen.getByRole('button', { name: 'Hide passwords' }));expect(screen.getByLabelText(/^Password/).type).toBe('password')
 expect(localStorage.length + sessionStorage.length).toBe(0)
})
it('registers only identity fields and redirects to Sign In without automatic login', async () => {
 const { router } = renderRoute('/register');fillRegistration();fireEvent.click(screen.getByRole('button', { name: 'Create account' }))
 expect(await screen.findByText('Account created. Sign in to choose your role.')).toBeTruthy();expect(router.state.location.pathname).toBe('/login')
 expect(authService.register).toHaveBeenCalledWith({ fullName: 'New User', username: 'new.user', email: 'new@example.test', password })
 expect(authService.signIn).not.toHaveBeenCalled();expect(authService.currentUser).not.toHaveBeenCalled()
})
it('shows a recoverable duplicate error without verification links', async () => {
 authService.register.mockRejectedValueOnce(new Error('The username or email is already in use.'))
 renderRoute('/register');fillRegistration();fireEvent.click(screen.getByRole('button', { name: 'Create account' }))
 expect(await screen.findByRole('alert')).toBeTruthy();expect(screen.queryByRole('link', { name: /verification/i })).toBeNull()
})
it('removes the obsolete verification route', () => { renderRoute('/verify-email');expect(screen.getByRole('heading', { name: 'Page not found' })).toBeTruthy() })

it('registers without email and sends null instead of a fabricated address', async () => {
 renderRoute('/register');fillRegistration();fireEvent.change(screen.getByLabelText(/^Email/), { target: { value: '' } });fireEvent.click(screen.getByRole('button', { name: 'Create account' }))
 await screen.findByText('Account created. Sign in to choose your role.')
 expect(authService.register).toHaveBeenCalledWith(expect.objectContaining({ email: null }))
})
it('validates an optional email when a nonblank value is supplied', () => {
 renderRoute('/register');fillRegistration();fireEvent.change(screen.getByLabelText(/^Email/), { target: { value: 'invalid' } });fireEvent.click(screen.getByRole('button', { name: 'Create account' }))
 expect(screen.getByText('Enter a valid email address.')).toBeTruthy();expect(authService.register).not.toHaveBeenCalled()
})
