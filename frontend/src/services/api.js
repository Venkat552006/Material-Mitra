import axios from 'axios'

const baseURL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'

const api = axios.create({
    baseURL,
    headers: {
        'Content-Type': 'application/json'
    }
})

api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token')

        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }

        if (typeof FormData !== 'undefined' && config.data instanceof FormData) {
            if (config.headers && typeof config.headers.delete === 'function') {
                config.headers.delete('Content-Type')
            } else if (config.headers) {
                delete config.headers['Content-Type']
            }
        }

        return config
    },
    (error) => Promise.reject(error)
)

api.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response?.status === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('user')

            const path = window.location.pathname

            if (path !== '/login' && path !== '/register') {
                window.location.assign('/login')
            }
        }

        return Promise.reject(error)
    }
)

export const getErrorMessage = (err, fallback) => {
    const data = err?.response?.data

    if (typeof data === 'string' && data.trim()) {
        return data
    }

    if (data?.errors && typeof data.errors === 'object') {
        const firstError = Object.values(data.errors)[0]

        if (firstError) {
            return firstError
        }
    }

    if (data?.message) {
        return data.message
    }

    if (err?.message === 'Network Error') {
        return 'Cannot reach the server. Check that the backend is running.'
    }

    return fallback
}

export default api
