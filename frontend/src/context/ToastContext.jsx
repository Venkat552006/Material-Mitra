import { createContext, useCallback, useContext, useRef, useState } from 'react'

const ToastContext = createContext(null)

const TOAST_ICONS = {
    success: '✓',
    error: '!',
    info: 'i'
}

export const ToastProvider = ({ children }) => {
    const [toasts, setToasts] = useState([])
    const nextId = useRef(1)

    const removeToast = useCallback((id) => {
        setToasts((items) => items.filter((item) => item.id !== id))
    }, [])

    const showToast = useCallback((message, type = 'success') => {
        const id = nextId.current
        nextId.current += 1

        setToasts((items) => [...items, { id, message, type }])

        window.setTimeout(() => removeToast(id), 4000)
    }, [removeToast])

    return (
        <ToastContext.Provider value={{ showToast }}>
            {children}

            <div className="toast-stack" aria-live="polite">
                {toasts.map((toast) => (
                    <div
                        key={toast.id}
                        className={`toast toast-${toast.type}`}
                        onClick={() => removeToast(toast.id)}
                        role="status"
                    >
                        <span className="toast-icon">{TOAST_ICONS[toast.type] || 'i'}</span>
                        <span>{toast.message}</span>
                    </div>
                ))}
            </div>
        </ToastContext.Provider>
    )
}

export const useToast = () => {
    const context = useContext(ToastContext)

    if (!context) {
        return { showToast: () => {} }
    }

    return context
}
