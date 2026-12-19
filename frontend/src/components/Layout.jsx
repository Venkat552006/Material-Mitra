import { useEffect, useRef, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import api from '../services/api'
import { initials } from './ui'
import { ROLE_LABELS } from '../utils/constants'

const NAV_ITEMS = [
    { key: 'dashboard', label: 'Dashboard', icon: '▦', path: '/dashboard' },
    { key: 'browse', label: 'Browse Materials', icon: '📦', path: '/browse-materials' },
    { key: 'add', label: 'Add Listing', icon: '➕', path: '/add-material', roles: ['SUPPLIER'] },
    { key: 'listings', label: 'My Listings', icon: '📋', path: '/my-listings', roles: ['SUPPLIER'] },
    { key: 'orders', label: 'Orders', icon: '🛒', path: '/orders' },
    { key: 'broadcast', label: 'Broadcast Request', icon: '📡', path: '/broadcast', roles: ['BUYER'] },
    { key: 'broadcast-mine', label: 'My Broadcasts', icon: '📡', path: '/broadcast/mine', roles: ['BUYER'] },
    { key: 'broadcast-incoming', label: 'Incoming Requests', icon: '📡', path: '/broadcast/incoming', roles: ['SUPPLIER'] },
    { key: 'issues', label: 'Issue Reports', icon: '⚠️', path: '/issue-reports' },
    { key: 'reports', label: 'Circularity Reports', icon: '📊', path: '/reports' },
    { key: 'moderation', label: 'Moderation', icon: '🛡️', path: '/moderation', roles: ['VERIFIER'] },
    { key: 'profile', label: 'My Profile', icon: '👤', path: '/profile' }
]

const Layout = ({ active, title, subtitle, actions, children }) => {
    const navigate = useNavigate()
    const location = useLocation()
    const { user, logout } = useAuth()
    const { showToast } = useToast()

    const [mobileOpen, setMobileOpen] = useState(false)
    const [notificationsOpen, setNotificationsOpen] = useState(false)
    const [notifications, setNotifications] = useState([])
    const [unread, setUnread] = useState(0)
    const bellRef = useRef(null)

    const role = (user?.role || 'SUPPLIER').toUpperCase()
    const visibleNav = NAV_ITEMS.filter(
        (item) => !item.roles || item.roles.includes(role)
    )

    const loadNotifications = async () => {
        try {
            const response = await api.get('/notifications')
            setNotifications(response.data.items || [])
            setUnread(response.data.unread || 0)
        } catch {
            // Keep the last known notifications if the request fails.
        }
    }

    useEffect(() => {
        loadNotifications()

        const timer = window.setInterval(loadNotifications, 20000)

        return () => window.clearInterval(timer)
    }, [])

    useEffect(() => {
        setMobileOpen(false)
        setNotificationsOpen(false)
    }, [location.pathname])

    useEffect(() => {
        const handleClickOutside = (event) => {
            if (bellRef.current && !bellRef.current.contains(event.target)) {
                setNotificationsOpen(false)
            }
        }

        document.addEventListener('mousedown', handleClickOutside)

        return () => document.removeEventListener('mousedown', handleClickOutside)
    }, [])

    const handleLogout = () => {
        logout()
        navigate('/login')
    }

    const handleOpenNotification = async (notification) => {
        try {
            if (!notification.read) {
                await api.patch(`/notifications/${notification.id}/read`)
                setUnread((count) => Math.max(0, count - 1))
                setNotifications((items) =>
                    items.map((item) =>
                        item.id === notification.id ? { ...item, read: true } : item
                    )
                )
            }
        } catch {
            // Ignore read errors and still navigate.
        }

        setNotificationsOpen(false)

        if (notification.link) {
            navigate(notification.link)
        }
    }

    const markAllRead = async () => {
        try {
            await api.patch('/notifications/read-all')
            setUnread(0)
            setNotifications((items) => items.map((item) => ({ ...item, read: true })))
            showToast('All notifications marked as read', 'info')
        } catch {
            showToast('Unable to update notifications', 'error')
        }
    }

    return (
        <div className="app-shell">
            <aside className={`sidebar ${mobileOpen ? 'open' : ''}`}>
                <div className="brand" onClick={() => navigate('/dashboard')}>
                    <span className="brand-logo">♻</span>
                    <div>
                        <strong>Material-Mitra</strong>
                        <small>Reusable materials exchange</small>
                    </div>
                </div>

                <p className="menu-heading">MAIN MENU</p>

                <nav className="sidebar-nav">
                    {visibleNav.map((item) => (
                        <button
                            key={item.key}
                            type="button"
                            className={`nav-item ${active === item.key ? 'active' : ''}`}
                            onClick={() => navigate(item.path)}
                        >
                            <span className="nav-icon">{item.icon}</span>
                            <span className="nav-label">{item.label}</span>
                            {active === item.key && <span className="nav-dot" />}
                        </button>
                    ))}
                </nav>

                <div className="sidebar-bottom">
                    <div className="sidebar-user">
                        <span className="avatar">{initials(user?.name)}</span>
                        <div>
                            <strong>{user?.name || 'User'}</strong>
                            <small>{ROLE_LABELS[role] || role}</small>
                        </div>
                    </div>

                    <button type="button" className="logout-btn" onClick={handleLogout}>
                        <span>↪</span> Logout
                    </button>
                </div>
            </aside>

            {mobileOpen && (
                <div className="sidebar-backdrop" onClick={() => setMobileOpen(false)} />
            )}

            <div className="app-main">
                <header className="topbar">
                    <button
                        type="button"
                        className="menu-toggle"
                        onClick={() => setMobileOpen((open) => !open)}
                        aria-label="Toggle menu"
                    >
                        ☰
                    </button>

                    <div className="topbar-title">
                        <h1>{title}</h1>
                        {subtitle && <p>{subtitle}</p>}
                    </div>

                    <div className="topbar-actions">
                        {actions}

                        <div className="notification-wrap" ref={bellRef}>
                            <button
                                type="button"
                                className="icon-btn bell-btn"
                                onClick={() => setNotificationsOpen((open) => !open)}
                                aria-label="Notifications"
                            >
                                🔔
                                {unread > 0 && (
                                    <span className="bell-badge">
                                        {unread > 9 ? '9+' : unread}
                                    </span>
                                )}
                            </button>

                            {notificationsOpen && (
                                <div className="notification-panel">
                                    <div className="notification-head">
                                        <strong>Notifications</strong>
                                        {unread > 0 && (
                                            <button type="button" onClick={markAllRead}>
                                                Mark all read
                                            </button>
                                        )}
                                    </div>

                                    <div className="notification-list">
                                        {notifications.length === 0 ? (
                                            <p className="notification-empty">
                                                No notifications yet.
                                            </p>
                                        ) : (
                                            notifications.map((item) => (
                                                <button
                                                    type="button"
                                                    key={item.id}
                                                    className={`notification-item ${item.read ? '' : 'unread'}`}
                                                    onClick={() => handleOpenNotification(item)}
                                                >
                                                    <span className="notification-dot" />
                                                    <span>
                                                        <span className="notification-message">
                                                            {item.message}
                                                        </span>
                                                        <small>
                                                            {item.createdAt
                                                                ? new Date(item.createdAt).toLocaleString()
                                                                : ''}
                                                        </small>
                                                    </span>
                                                </button>
                                            ))
                                        )}
                                    </div>
                                </div>
                            )}
                        </div>

                        <button
                            type="button"
                            className="profile-chip"
                            onClick={() => navigate('/profile')}
                        >
                            <span className="avatar small">{initials(user?.name)}</span>
                            <span className="profile-chip-text">
                                <strong>{user?.name || 'User'}</strong>
                                <small>{ROLE_LABELS[role] || role}</small>
                            </span>
                        </button>
                    </div>
                </header>

                <main className="page-content">{children}</main>

                <footer className="app-footer">
                    Material-Mitra © 2026 · Give reusable materials a second life.
                </footer>
            </div>
        </div>
    )
}

export default Layout
