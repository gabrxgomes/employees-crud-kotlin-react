import { describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { EmployeeList } from './EmployeeList'
import type { Employee } from '../types/employee'

const employees: Employee[] = [
  {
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
  },
  {
    id: 2,
    firstName: 'Grace',
    lastName: 'Hopper',
    email: 'grace.hopper@example.com',
    jobTitle: 'Rear Admiral',
    department: 'Navy',
    salary: 12000,
    hireDate: '1959-01-01',
    active: false,
    createdAt: '2024-03-01T09:00:00Z',
    updatedAt: '2024-03-01T09:00:00Z',
  },
]

describe('EmployeeList', () => {
  it('renders a "no employees" message when the list is empty', () => {
    render(<EmployeeList employees={[]} onEdit={vi.fn()} onDelete={vi.fn()} />)

    expect(screen.getByText(/no employees found/i)).toBeInTheDocument()
  })

  it('renders one row per employee with their key details', () => {
    render(<EmployeeList employees={employees} onEdit={vi.fn()} onDelete={vi.fn()} />)

    expect(screen.getByText('Ada Lovelace')).toBeInTheDocument()
    expect(screen.getByText('grace.hopper@example.com')).toBeInTheDocument()
    expect(screen.getByText('$9,500.00')).toBeInTheDocument()
    expect(screen.getByText('Inactive')).toBeInTheDocument()
  })

  it('calls onEdit with the clicked employee', async () => {
    const onEdit = vi.fn()
    render(<EmployeeList employees={employees} onEdit={onEdit} onDelete={vi.fn()} />)

    await userEvent.click(screen.getAllByRole('button', { name: /edit/i })[0])

    expect(onEdit).toHaveBeenCalledWith(employees[0])
  })

  it('calls onDelete with the clicked employee', async () => {
    const onDelete = vi.fn()
    render(<EmployeeList employees={employees} onEdit={vi.fn()} onDelete={onDelete} />)

    await userEvent.click(screen.getAllByRole('button', { name: /delete/i })[1])

    expect(onDelete).toHaveBeenCalledWith(employees[1])
  })
})
