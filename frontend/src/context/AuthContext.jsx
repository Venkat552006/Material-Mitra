import { createContext, useContext, useState } from 'react'
import api from '../services/api'

const AuthContext = createContext()

const loadStoredUser = () => {
    try {
        return JSON.parse(localStorage.getItem('user') || 'null')
    } catch {
        return null
    }
}

const storeSession = (data, fallbackEmail) => {
    const loggedInUser = {
        id: data.id ?? null,
        name: data.name || 'User',
        email: data.email || fallbackEmail,
        role: (data.role || 'SUPPLIER').toUpperCase()
    }

    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(loggedInUser))

    return loggedInUser
}

export const AuthProvider = ({ children }) => {
    const [token, setToken] = useState(localStorage.getItem('token'))
    const [user, setUser] = useState(loadStoredUser)

    const login = async (email, password) => {
        const response = await api.post('/auth/login', { email, password })
        const loggedInUser = storeSession(response.data, email)

        setToken(response.data.token)
        setUser(loggedInUser)

        return response.data
    }

    const register = async (name, email, password, role) => {
        const response = await api.post('/auth/register', { name, email, password, role })
        const loggedInUser = storeSession(response.data, email)

        setToken(response.data.token)
        setUser(loggedInUser)

        return response.data
    }

    const updateUser = (updates) => {
        setUser((prev) => {
            const next = { ...(prev || {}), ...updates }
            localStorage.setItem('user', JSON.stringify(next))
            return next
        })
    }

    const logout = () => {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        setToken(null)
        setUser(null)
    }

    return (
        <AuthContext.Provider value={{ token, user, setUser, updateUser, login, register, logout }}>
            {children}
        </AuthContext.Provider>
    )
}

export const useAuth = () => useContext(AuthContext)
