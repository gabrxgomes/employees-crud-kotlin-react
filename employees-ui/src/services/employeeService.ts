import { api } from './api'
import type { Employee, EmployeeInput } from '../types/employee'

export interface EmployeeListParams {
  department?: string
  search?: string
}

export const employeeService = {
  getAll: (params?: EmployeeListParams) =>
    api.get<Employee[]>('/employees', { params }).then((r) => r.data),

  getById: (id: number) => api.get<Employee>(`/employees/${id}`).then((r) => r.data),

  create: (data: EmployeeInput) => api.post<Employee>('/employees', data).then((r) => r.data),

  update: (id: number, data: EmployeeInput) =>
    api.put<Employee>(`/employees/${id}`, data).then((r) => r.data),

  remove: (id: number) => api.delete<void>(`/employees/${id}`).then(() => undefined),
}
