import { describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { EmployeeForm } from './EmployeeForm'
import type { Employee } from '../types/employee'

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

describe('EmployeeForm', () => {
  it('renders empty fields and a "Create" submit button when there is no initial employee', () => {
    render(<EmployeeForm onSubmit={vi.fn()} onCancel={vi.fn()} />)

    expect(screen.getByLabelText(/first name/i)).toHaveValue('')
    expect(screen.getByRole('button', { name: /create/i })).toBeInTheDocument()
  })

  it('pre-fills the fields and shows an "Update" button when editing an existing employee', () => {
    render(<EmployeeForm initial={existing} onSubmit={vi.fn()} onCancel={vi.fn()} />)

    expect(screen.getByLabelText(/first name/i)).toHaveValue('Ada')
    expect(screen.getByLabelText(/email/i)).toHaveValue('ada.lovelace@example.com')
    expect(screen.getByLabelText(/salary/i)).toHaveValue(9500)
    expect(screen.getByRole('button', { name: /update/i })).toBeInTheDocument()
  })

  it('submits the entered values as an EmployeeInput', async () => {
    const onSubmit = vi.fn()
    render(<EmployeeForm onSubmit={onSubmit} onCancel={vi.fn()} />)

    await userEvent.type(screen.getByLabelText(/first name/i), 'Grace')
    await userEvent.type(screen.getByLabelText(/last name/i), 'Hopper')
    await userEvent.type(screen.getByLabelText(/email/i), 'grace.hopper@example.com')
    await userEvent.type(screen.getByLabelText(/job title/i), 'Rear Admiral')
    await userEvent.type(screen.getByLabelText(/department/i), 'Navy')
    await userEvent.type(screen.getByLabelText(/salary/i), '12000')
    await userEvent.type(screen.getByLabelText(/hire date/i), '1959-01-01')
    await userEvent.click(screen.getByRole('button', { name: /create/i }))

    expect(onSubmit).toHaveBeenCalledWith({
      firstName: 'Grace',
      lastName: 'Hopper',
      email: 'grace.hopper@example.com',
      jobTitle: 'Rear Admiral',
      department: 'Navy',
      salary: 12000,
      hireDate: '1959-01-01',
      active: true,
    })
  })

  it('calls onCancel when the Cancel button is clicked', async () => {
    const onCancel = vi.fn()
    render(<EmployeeForm onSubmit={vi.fn()} onCancel={onCancel} />)

    await userEvent.click(screen.getByRole('button', { name: /cancel/i }))

    expect(onCancel).toHaveBeenCalledOnce()
  })

  it('does not call onSubmit when required fields are left empty', async () => {
    const onSubmit = vi.fn()
    render(<EmployeeForm onSubmit={onSubmit} onCancel={vi.fn()} />)

    await userEvent.click(screen.getByRole('button', { name: /create/i }))

    expect(onSubmit).not.toHaveBeenCalled()
  })
})
