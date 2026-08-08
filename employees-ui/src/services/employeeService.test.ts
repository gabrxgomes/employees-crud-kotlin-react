import { describe, expect, it, vi } from 'vitest'
import { employeeService } from './employeeService'
import { api } from './api'
import type { Employee, EmployeeInput } from '../types/employee'

vi.mock('./api', () => ({
  api: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn(),
  },
}))

const mockedApi = vi.mocked(api)

const sampleEmployee: Employee = {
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

const sampleInput: EmployeeInput = {
  firstName: 'Ada',
  lastName: 'Lovelace',
  email: 'ada.lovelace@example.com',
  jobTitle: 'Software Engineer',
  department: 'Engineering',
  salary: 9500,
  hireDate: '2024-03-01',
  active: true,
}

describe('employeeService', () => {
  it('getAll fetches /employees and forwards filter params', async () => {
    mockedApi.get.mockResolvedValueOnce({ data: [sampleEmployee] })

    const result = await employeeService.getAll({ department: 'Engineering' })

    expect(mockedApi.get).toHaveBeenCalledWith('/employees', {
      params: { department: 'Engineering' },
    })
    expect(result).toEqual([sampleEmployee])
  })

  it('getById fetches /employees/{id}', async () => {
    mockedApi.get.mockResolvedValueOnce({ data: sampleEmployee })

    const result = await employeeService.getById(1)

    expect(mockedApi.get).toHaveBeenCalledWith('/employees/1')
    expect(result).toEqual(sampleEmployee)
  })

  it('create posts to /employees with the given payload', async () => {
    mockedApi.post.mockResolvedValueOnce({ data: sampleEmployee })

    const result = await employeeService.create(sampleInput)

    expect(mockedApi.post).toHaveBeenCalledWith('/employees', sampleInput)
    expect(result).toEqual(sampleEmployee)
  })

  it('update puts to /employees/{id} with the given payload', async () => {
    mockedApi.put.mockResolvedValueOnce({ data: sampleEmployee })

    const result = await employeeService.update(1, sampleInput)

    expect(mockedApi.put).toHaveBeenCalledWith('/employees/1', sampleInput)
    expect(result).toEqual(sampleEmployee)
  })

  it('remove deletes /employees/{id} and resolves with no value', async () => {
    mockedApi.delete.mockResolvedValueOnce({ data: undefined })

    const result = await employeeService.remove(1)

    expect(mockedApi.delete).toHaveBeenCalledWith('/employees/1')
    expect(result).toBeUndefined()
  })
})
