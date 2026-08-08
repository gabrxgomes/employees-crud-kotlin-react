import { useCallback, useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { EmployeeForm } from './components/EmployeeForm'
import { EmployeeList } from './components/EmployeeList'
import { employeeService } from './services/employeeService'
import type { ApiError, Employee, EmployeeInput } from './types/employee'
import { isAxiosError } from 'axios'

export default function App() {
  const [employees, setEmployees] = useState<Employee[]>([])
  const [editing, setEditing] = useState<Employee | null>(null)
  const [showForm, setShowForm] = useState(false)
  const [search, setSearch] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const load = useCallback(async (searchTerm?: string) => {
    setLoading(true)
    setError(null)
    try {
      setEmployees(await employeeService.getAll(searchTerm ? { search: searchTerm } : undefined))
    } catch {
      setError('Could not load employees. Is the API running?')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    load()
  }, [load])

  const handleSearchSubmit = (e: FormEvent) => {
    e.preventDefault()
    load(search.trim() || undefined)
  }

  const handleSubmit = async (data: EmployeeInput) => {
    setError(null)
    try {
      if (editing) {
        await employeeService.update(editing.id, data)
      } else {
        await employeeService.create(data)
      }
      setShowForm(false)
      setEditing(null)
      await load()
    } catch (err) {
      setError(extractErrorMessage(err))
    }
  }

  const handleEdit = (employee: Employee) => {
    setEditing(employee)
    setShowForm(true)
  }

  const handleDelete = async (employee: Employee) => {
    if (!confirm(`Delete ${employee.firstName} ${employee.lastName}?`)) return
    setError(null)
    try {
      await employeeService.remove(employee.id)
      await load()
    } catch {
      setError('Could not delete this employee.')
    }
  }

  return (
    <main>
      <h1>Employees</h1>

      {error && <p role="alert">{error}</p>}

      <form onSubmit={handleSearchSubmit}>
        <label htmlFor="search">Search</label>
        <input
          id="search"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder="Name or email"
        />
        <button type="submit">Search</button>
      </form>

      {!showForm && (
        <button
          type="button"
          onClick={() => {
            setEditing(null)
            setShowForm(true)
          }}
        >
          + New Employee
        </button>
      )}

      {showForm && (
        <EmployeeForm
          initial={editing ?? undefined}
          onSubmit={handleSubmit}
          onCancel={() => {
            setShowForm(false)
            setEditing(null)
          }}
        />
      )}

      {loading ? (
        <p>Loading…</p>
      ) : (
        <EmployeeList employees={employees} onEdit={handleEdit} onDelete={handleDelete} />
      )}
    </main>
  )
}

function extractErrorMessage(err: unknown): string {
  if (isAxiosError<ApiError>(err) && err.response?.data?.message) {
    return err.response.data.message
  }
  return 'Something went wrong. Please try again.'
}
