import { afterEach } from 'vitest'
import { cleanup } from '@testing-library/react'
import '@testing-library/jest-dom/vitest'

// @testing-library/react only auto-registers its afterEach(cleanup) hook when it detects Jest's
// globals; since this project runs Vitest without `test.globals`, it has to be wired up explicitly
// or DOM from one test leaks into the next (e.g. duplicate buttons breaking role queries).
afterEach(() => {
  cleanup()
})
