import axios from 'axios'

declare module 'axios' {
  export interface AxiosRequestConfig<D = any> { _retried?: boolean }
  export interface InternalAxiosRequestConfig<D = any> { _retried?: boolean }
}

export const api = axios.create({ baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api' })
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})
api.interceptors.response.use((response) => response, async (error) => {
  const original = error.config
  if (error.response?.status === 401 && original && !original._retried && !original.url?.includes('/auth/')) {
    original._retried = true
    const refreshToken = localStorage.getItem('refreshToken')
    if (refreshToken) {
      try {
        const { data } = await axios.post(`${api.defaults.baseURL}/auth/refresh`, { refreshToken })
        const payload = data.data ?? data
        localStorage.setItem('accessToken', payload.accessToken)
        if (payload.refreshToken) localStorage.setItem('refreshToken', payload.refreshToken)
        original.headers.Authorization = `Bearer ${payload.accessToken}`
        return api(original)
      } catch {
        localStorage.removeItem('accessToken')
        localStorage.removeItem('refreshToken')
        window.dispatchEvent(new Event('finpilot:unauthorized'))
      }
    } else {
      window.dispatchEvent(new Event('finpilot:unauthorized'))
    }
  }
  return Promise.reject(error)
})
