import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import { getErrorMessage } from '../../services/api'
import '../../App.css'

const ROLE_OPTIONS = [
    {
        value: 'SUPPLIER',
        icon: '🏭',
        title: 'Supplier',
        text: 'List reusable materials and manage requests.'
    },
    {
        value: 'BUYER',
        icon: '🛒',
        title: 'Buyer / Reuse Partner',
        text: 'Search listings, request quantities and collect.'
    },
    {
        value: 'VERIFIER',
        icon: '🛡️',
        title: 'Network Verifier',
        text: 'Review flagged listings and disputed handovers.'
    }
]

const Register = () => {
    const { register } = useAuth()
    const { showToast } = useToast()
    const navigate = useNavigate()

    const [form, setForm] = useState({
        name: '',
        email: '',
        password: '',
        role: 'SUPPLIER'
    })
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    const handleChange = (event) => {
        setForm((prev) => ({ ...prev, [event.target.name]: event.target.value }))
    }

    const handleSubmit = async (event) => {
        event.preventDefault()
        setError('')

        if (!form.name.trim()) {
            setError('Name is required.')
            return
        }

        if (form.password.length < 6) {
            setError('Password must be at least 6 characters.')
            return
        }

        setLoading(true)

        try {
            await register(form.name.trim(), form.email.trim(), form.password, form.role)
            showToast('Account created. Welcome to Material-Mitra!', 'success')
            navigate('/dashboard')
        } catch (err) {
            setError(getErrorMessage(err, 'Unable to create your account.'))
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="auth-page">
            <section className="auth-visual">
                <div className="blob blob-one" />
                <div className="blob blob-two" />

                <div className="auth-brand">
                    <span className="brand-logo">♻</span>
                    <span>Material-Mitra</span>
                </div>

                <h1 className="auth-headline">
                    Turn unused materials into <span>useful resources.</span>
                </h1>

                <p className="auth-text">
                    Choose your role and join the circular-economy network.
                    Every verified exchange is recorded for circularity reporting.
                </p>

                <div className="auth-stat-row">
                    <div>
                        <strong>List</strong>
                        <span>Structured materials</span>
                    </div>
                    <div>
                        <strong>Negotiate</strong>
                        <span>Quantities and terms</span>
                    </div>
                    <div>
                        <strong>Verify</strong>
                        <span>Recorded handovers</span>
                    </div>
                </div>
            </section>

            <section className="auth-panel">
                <form onSubmit={handleSubmit} className="auth-form">
                    <h2>Create your account</h2>
                    <p className="auth-sub">Join the reusable materials exchange.</p>

                    {error && <div className="alert alert-error">{error}</div>}

                    <label className="field">
                        <span>Full name</span>
                        <input
                            type="text"
                            name="name"
                            placeholder="Your name"
                            value={form.name}
                            onChange={handleChange}
                            required
                        />
                    </label>

                    <label className="field">
                        <span>Email address</span>
                        <input
                            type="email"
                            name="email"
                            placeholder="you@organisation.com"
                            value={form.email}
                            onChange={handleChange}
                            required
                        />
                    </label>

                    <label className="field">
                        <span>Password</span>
                        <input
                            type="password"
                            name="password"
                            placeholder="At least 6 characters"
                            value={form.password}
                            onChange={handleChange}
                            minLength={6}
                            required
                        />
                    </label>

                    <div className="field">
                        <span>Choose your role</span>
                        <div className="role-grid">
                            {ROLE_OPTIONS.map((option) => (
                                <button
                                    type="button"
                                    key={option.value}
                                    className={`role-option ${form.role === option.value ? 'active' : ''}`}
                                    onClick={() =>
                                        setForm((prev) => ({ ...prev, role: option.value }))
                                    }
                                >
                                    <span className="role-icon">{option.icon}</span>
                                    <strong>{option.title}</strong>
                                    <small>{option.text}</small>
                                </button>
                            ))}
                        </div>
                    </div>

                    <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
                        {loading ? 'Creating account...' : 'Create account'}
                    </button>

                    <p className="auth-switch">
                        Already have an account? <Link to="/login">Login</Link>
                    </p>
                </form>
            </section>
        </div>
    )
}

export default Register
