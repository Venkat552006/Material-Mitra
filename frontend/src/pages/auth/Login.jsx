import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import { getErrorMessage } from '../../services/api'
import '../../App.css'

const Login = () => {
    const { login } = useAuth()
    const { showToast } = useToast()
    const navigate = useNavigate()

    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    const handleSubmit = async (event) => {
        event.preventDefault()
        setError('')
        setLoading(true)

        try {
            await login(email, password)
            showToast('Welcome back!', 'success')
            navigate('/dashboard')
        } catch (err) {
            setError(getErrorMessage(err, 'Invalid email or password'))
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
                    Give reusable materials a <span>second life.</span>
                </h1>

                <p className="auth-text">
                    A trusted local exchange for offcuts, packaging, fixtures and equipment.
                    List materials, request quantities and record verified handovers.
                </p>

                <ul className="auth-points">
                    <li>
                        <span>📦</span> Structured listings with condition grades
                    </li>
                    <li>
                        <span>🤝</span> Request, counter offer and reserve quantities
                    </li>
                    <li>
                        <span>✅</span> Two-party handover confirmation and circularity reports
                    </li>
                </ul>
            </section>

            <section className="auth-panel">
                <form onSubmit={handleSubmit} className="auth-form" autoComplete="on">
                    <h2>Welcome back</h2>
                    <p className="auth-sub">Login to continue to your marketplace.</p>

                    {error && <div className="alert alert-error">{error}</div>}

                    <label className="field">
                        <span>Email address</span>
                        <input
                            type="email"
                            placeholder="you@organisation.com"
                            value={email}
                            onChange={(event) => setEmail(event.target.value)}
                            required
                        />
                    </label>

                    <label className="field">
                        <span>Password</span>
                        <input
                            type="password"
                            placeholder="Enter your password"
                            value={password}
                            onChange={(event) => setPassword(event.target.value)}
                            required
                        />
                    </label>

                    <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
                        {loading ? 'Logging in...' : 'Login'}
                    </button>

                    <p className="auth-switch">
                        New to Material-Mitra? <Link to="/register">Create an account</Link>
                    </p>
                </form>
            </section>
        </div>
    )
}

export default Login
