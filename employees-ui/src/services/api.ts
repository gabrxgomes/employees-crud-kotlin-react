import axios from 'axios'

/**
 * Single axios instance for the whole app. The base URL is read from Vite's env so the same
 * build works against a local backend, a docker-compose backend, or a deployed one — see
 * SETUP.md / .env.example for `VITE_API_BASE_URL`.
 */
export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api',
})
