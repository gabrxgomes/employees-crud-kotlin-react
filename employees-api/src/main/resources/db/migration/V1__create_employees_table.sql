-- Flyway migration: baseline schema for the employees table.
-- Flyway applies this automatically on application startup (see application.yml).
CREATE TABLE employees
(
    id          BIGSERIAL PRIMARY KEY,
    first_name  VARCHAR(60)    NOT NULL,
    last_name   VARCHAR(60)    NOT NULL,
    email       VARCHAR(120)   NOT NULL,
    job_title   VARCHAR(80)    NOT NULL,
    department  VARCHAR(80)    NOT NULL,
    salary      NUMERIC(12, 2) NOT NULL,
    hire_date   DATE           NOT NULL,
    active      BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ    NOT NULL DEFAULT now(),

    CONSTRAINT uk_employees_email UNIQUE (email),
    CONSTRAINT ck_employees_salary_positive CHECK (salary >= 0)
);

-- Employees are almost always looked up or filtered by department in this domain,
-- so it gets its own index instead of relying on a sequential scan.
CREATE INDEX idx_employees_department ON employees (department);
