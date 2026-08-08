import { describe, expect, it, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import App from './App'
import { employeeService } from './services/employeeService'
import type { Employee } from './types/employee'

vi.mock('./services/employeeService', () => ({
  employeeService: {
    getAll: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    remove: vi.fn(),
  },
}))

const mockedService = vi.mocked(employeeService)

const existing: Employee = {
  id: 1,
  firstName: 'Ada',
  lastName: 'Lovelace',
  email: 'ada.lovelace@example.com',
  jobTitle: 'Software Engineer',
  department: 'Engineering',
  salary: 9500,
  hireDate: '2024-03-01',
  active: true,
  createdAt: '2024-03-01T09:00:00Z',
  updatedAt: '2024-03-01T09:00:00Z',
}

beforeEach(() => {
  vi.clearAllMocks()
  mockedService.getAll.mockResolvedValue([existing])
})

describe('App', () => {
  it('loads and displays employees on mount', async () => {
    render(<App />)

    expect(await screen.findByText('Ada Lovelace')).toBeInTheDocument()
    expect(mockedService.getAll).toHaveBeenCalledWith(undefined)
  })

  it('shows an error banner when loading fails', async () => {
    mockedService.getAll.mockRejectedValueOnce(new Error('network down'))

    render(<App />)

    expect(await screen.findByRole('alert')).toHaveTextContent(/could not load employees/i)
  })

  it('creates a new employee and refreshes the list', async () => {
    mockedService.create.mockResolvedValue(existing)
    render(<App />)
    await screen.findByText('Ada Lovelace')

    await userEvent.click(screen.getByRole('button', { name: /new employee/i }))
    await userEvent.type(screen.getByLabelText(/first name/i), 'Grace')
    await userEvent.type(screen.getByLabelText(/last name/i), 'Hopper')
    await userEvent.type(screen.getByLabelText(/email/i), 'grace.hopper@example.com')
    await userEvent.type(screen.getByLabelText(/job title/i), 'Rear Admiral')
    await userEvent.type(screen.getByLabelText(/department/i), 'Navy')
    await userEvent.type(screen.getByLabelText(/salary/i), '12000')
    await userEvent.type(screen.getByLabelText(/hire date/i), '1959-01-01')
    await userEvent.click(screen.getByRole('button', { name: /^create$/i }))

    await waitFor(() => expect(mockedService.create).toHaveBeenCalledTimes(1))
    expect(mockedService.getAll).toHaveBeenCalledTimes(2)
    expect(screen.queryByRole('button', { name: /^create$/i })).not.toBeInTheDocument()
  })

  it('deletes an employee after confirmation', async () => {
    vi.stubGlobal('confirm', vi.fn(() => true))
    mockedService.remove.mockResolvedValue(undefined)
    render(<App />)
    await screen.findByText('Ada Lovelace')

    await userEvent.click(screen.getByRole('button', { name: /delete/i }))

    await waitFor(() => expect(mockedService.remove).toHaveBeenCalledWith(1))
    vi.unstubAllGlobals()
  })
})
