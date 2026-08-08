import { useEffect, useState } from 'react'
import type { ChangeEvent, FormEvent } from 'react'
import type { Employee, EmployeeInput } from '../types/employee'

interface Props {
  initial?: Employee
  onSubmit: (data: EmployeeInput) => void
  onCancel: () => void
}

const emptyForm: EmployeeInput = {
  firstName: '',
  lastName: '',
  email: '',
  jobTitle: '',
  department: '',
  salary: 0,
  hireDate: '',
  active: true,
}

function toFormValues(employee?: Employee): EmployeeInput {
  if (!employee) return emptyForm
  const { firstName, lastName, email, jobTitle, department, salary, hireDate, active } = employee
  return { firstName, lastName, email, jobTitle, department, salary, hireDate, active }
}

export function EmployeeForm({ initial, onSubmit, onCancel }: Props) {
  const [form, setForm] = useState<EmployeeInput>(() => toFormValues(initial))

  useEffect(() => {
    setForm(toFormValues(initial))
  }, [initial])

  const handleChange = (e: ChangeEvent<HTMLInputElement>) => {
    const { name, value, type, checked } = e.target
    setForm((prev) => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : type === 'number' ? Number(value) : value,
    }))
  }

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault()
    onSubmit(form)
  }

  return (
    <form onSubmit={handleSubmit}>
      <h2>{initial ? 'Edit Employee' : 'New Employee'}</h2>

      <label htmlFor="firstName">First Name</label>
      <input id="firstName" name="firstName" value={form.firstName} onChange={handleChange} required />

      <label htmlFor="lastName">Last Name</label>
      <input id="lastName" name="lastName" value={form.lastName} onChange={handleChange} required />

      <label htmlFor="email">Email</label>
      <input id="email" name="email" type="email" value={form.email} onChange={handleChange} required />

      <label htmlFor="jobTitle">Job Title</label>
      <input id="jobTitle" name="jobTitle" value={form.jobTitle} onChange={handleChange} required />

      <label htmlFor="department">Department</label>
      <input id="department" name="department" value={form.department} onChange={handleChange} required />

      <label htmlFor="salary">Salary</label>
      <input
        id="salary"
        name="salary"
        type="number"
        min="0"
        step="0.01"
        value={form.salary}
        onChange={handleChange}
        required
      />

      <label htmlFor="hireDate">Hire Date</label>
      <input
        id="hireDate"
        name="hireDate"
        type="date"
        value={form.hireDate}
        onChange={handleChange}
        required
      />

      <label htmlFor="active">
        <input id="active" name="active" type="checkbox" checked={form.active} onChange={handleChange} />
        Active
      </label>

      <div>
        <button type="submit">{initial ? 'Update' : 'Create'}</button>
        <button type="button" onClick={onCancel}>
          Cancel
        </button>
      </div>
    </form>
  )
}
