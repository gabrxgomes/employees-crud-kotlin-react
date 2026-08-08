import type { Employee } from '../types/employee'

interface Props {
  employees: Employee[]
  onEdit: (employee: Employee) => void
  onDelete: (employee: Employee) => void
}

const currencyFormatter = new Intl.NumberFormat('en-US', {
  style: 'currency',
  currency: 'USD',
})

export function EmployeeList({ employees, onEdit, onDelete }: Props) {
  if (employees.length === 0) {
    return <p>No employees found.</p>
  }

  return (
    <table>
      <thead>
        <tr>
          <th>Name</th>
          <th>Email</th>
          <th>Job Title</th>
          <th>Department</th>
          <th>Salary</th>
          <th>Hire Date</th>
          <th>Status</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        {employees.map((employee) => (
          <tr key={employee.id}>
            <td>
              {employee.firstName} {employee.lastName}
            </td>
            <td>{employee.email}</td>
            <td>{employee.jobTitle}</td>
            <td>{employee.department}</td>
            <td>{currencyFormatter.format(employee.salary)}</td>
            <td>{employee.hireDate}</td>
            <td>{employee.active ? 'Active' : 'Inactive'}</td>
            <td>
              <button type="button" onClick={() => onEdit(employee)}>
                Edit
              </button>
              <button type="button" onClick={() => onDelete(employee)}>
                Delete
              </button>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
