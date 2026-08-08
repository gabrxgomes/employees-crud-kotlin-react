/** Mirrors EmployeeResponse on the backend (employees-api). */
export interface Employee {
  id: number
  firstName: string
  lastName: string
  email: string
  jobTitle: string
  department: string
  salary: number
  hireDate: string // ISO date (yyyy-MM-dd)
  active: boolean
  createdAt: string // ISO instant
  updatedAt: string // ISO instant
}

/** Mirrors EmployeeRequest on the backend — everything a form is allowed to submit. */
export type EmployeeInput = Omit<Employee, 'id' | 'createdAt' | 'updatedAt'>

/** Shape of the uniform error body the backend's GlobalExceptionHandler returns. */
export interface ApiError {
  timestamp: string
  status: number
  error: string
  message: string
  path: string
  fieldErrors: Record<string, string>
}
