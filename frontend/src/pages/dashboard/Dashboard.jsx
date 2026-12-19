import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import api, { getErrorMessage } from '../../services/api'
import Layout from '../../components/Layout'
import { Spinner, formatQty } from '../../components/ui'
import MaterialImage from '../../components/MaterialImage'
import { ROLE_LABELS, categoryIcon } from '../../utils/constants'
import '../../App.css'

const Dashboard = () => {
    const navigate = useNavigate()
    const { user } = useAuth()

    const [dashboard, setDashboard] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    useEffect(() => {
        const fetchDashboard = async () => {
            try {
                const response = await api.get('/dashboard')
                setDashboard(response.data)
            } catch (err) {
                setError(getErrorMessage(err, 'Unable to load your dashboard.'))
            } finally {
                setLoading(false)
            }
        }

        fetchDashboard()
    }, [])

    const role = (dashboard?.role || user?.role || 'SUPPLIER').toUpperCase()
    const totals = dashboard?.totals || {}

    const stats = role === 'VERIFIER'
        ? [
            { title: 'Open Flags', value: totals.openFlags ?? 0, icon: '🚩', tone: 'danger', hint: 'Listings waiting for review' },
            { title: 'Open Issue Reports', value: totals.openIssueReports ?? 0, icon: '⚠️', tone: 'violet', hint: 'Reports waiting for review' },
            { title: 'Open Broadcasts', value: totals.openBroadcasts ?? 0, icon: '📡', tone: 'info', hint: 'Buyer requests waiting for suppliers' },
            { title: 'Disputed Exchanges', value: totals.disputedExchanges ?? 0, icon: '⚖️', tone: 'warning', hint: 'Quantity mismatches to verify' },
            { title: 'Completed Exchanges', value: totals.completedExchanges ?? 0, icon: '✅', tone: 'success', hint: 'Exchanges you are part of' },
            { title: 'Verified Quantity', value: totals.verifiedQuantity ?? 0, icon: '📊', tone: 'info', hint: 'Confirmed by a verifier' }
        ]
        : role === 'BUYER'
            ? [
                { title: 'Open Requests', value: totals.outgoingRequests ?? 0, icon: '📨', tone: 'info', hint: 'Waiting for supplier reply' },
                { title: 'Active Exchanges', value: totals.activeExchanges ?? 0, icon: '🚚', tone: 'warning', hint: 'Pickup or handover in progress' },
                { title: 'Completed Exchanges', value: totals.completedExchanges ?? 0, icon: '✅', tone: 'success', hint: 'Materials collected' },
                { title: 'Open Issue Reports', value: totals.openIssueReports ?? 0, icon: '⚠️', tone: 'danger', hint: 'Reports involving your exchanges' },
                { title: 'Open Broadcasts', value: totals.openBroadcasts ?? 0, icon: '📡', tone: 'info', hint: 'Broadcast requests open' },
                { title: 'Verified Quantity', value: totals.verifiedQuantity ?? 0, icon: '📊', tone: 'violet', hint: 'Confirmed by a verifier' }
            ]
            : [
                { title: 'My Listings', value: totals.myListings ?? 0, icon: '📋', tone: 'success', hint: `${totals.activeListings ?? 0} active listings` },
                { title: 'Available Quantity', value: totals.availableQuantity ?? 0, icon: '♻️', tone: 'info', hint: 'Open for new requests' },
                { title: 'Incoming Requests', value: totals.incomingRequests ?? 0, icon: '📨', tone: 'warning', hint: 'Waiting for your reply' },
                { title: 'Active Exchanges', value: totals.activeExchanges ?? 0, icon: '🚚', tone: 'violet', hint: 'Pickup or handover in progress' },
                { title: 'Open Issue Reports', value: totals.openIssueReports ?? 0, icon: '⚠️', tone: 'danger', hint: 'Reports involving your exchanges' },
                { title: 'Incoming Broadcasts', value: totals.openBroadcasts ?? 0, icon: '📡', tone: 'warning', hint: 'Buyer requests waiting for your reply' }
            ]

    const quickActions = role === 'SUPPLIER'
        ? [
            { icon: '➕', title: 'List a material', text: 'Add offcuts, packaging or equipment with condition and pickup terms.', path: '/add-material' },
            { icon: '🛒', title: 'Review orders', text: 'Accept, reject or counter buyer requests.', path: '/orders' },
            { icon: '📊', title: 'Circularity report', text: 'See listed, reserved and verified exchange totals.', path: '/reports' }
        ]
        : role === 'VERIFIER'
            ? [
                { icon: '🛡️', title: 'Moderation queue', text: 'Review flagged listings and disputed handovers.', path: '/moderation' },
                { icon: '📊', title: 'Circularity report', text: 'Compare listed, exchanged and verified quantities.', path: '/reports' },
                { icon: '👤', title: 'My profile', text: 'Manage your verifier profile details.', path: '/profile' }
            ]
            : [
                { icon: '📦', title: 'Browse materials', text: 'Find reusable materials and request a quantity.', path: '/browse-materials' },
            { icon: '📡', title: 'Broadcast request', text: 'Ask nearby suppliers for a material.', path: '/broadcast' },
                { icon: '🛒', title: 'My orders', text: 'Track requests, counter offers and handovers.', path: '/orders' },
                { icon: '📊', title: 'Circularity report', text: 'See how much material is diverted to reuse.', path: '/reports' }
            ]

    return (
        <Layout
            active="dashboard"
            title="Dashboard"
            subtitle="Manage your reusable materials exchange."
        >
            {loading ? (
                <Spinner label="Loading dashboard..." />
            ) : error ? (
                <div className="alert alert-error">{error}</div>
            ) : (
                <>
                    <section className="hero-banner fade-in">
                        <div className="hero-blob" />
                        <div className="hero-content">
                            <span className="hero-label">MATERIAL-MITRA MARKETPLACE</span>
                            <h2>
                                Welcome back, {dashboard?.name || user?.name || 'there'}! 👋
                            </h2>
                            <p>
                                {role === 'SUPPLIER'
                                    ? 'Turn unused materials into valuable resources for your community.'
                                    : role === 'VERIFIER'
                                        ? 'Keep the network trusted by reviewing flags and verifying exchanges.'
                                        : 'Find reusable materials from local organisations and give them a second life.'}
                            </p>
                            <div className="hero-actions">
                                <button
                                    className="btn btn-light"
                                    onClick={() =>
                                        navigate(role === 'VERIFIER' ? '/moderation' : '/browse-materials')
                                    }
                                >
                                    {role === 'VERIFIER' ? 'Open moderation queue' : 'Browse materials'}
                                </button>
                                <button className="btn btn-ghost-light" onClick={() => navigate('/orders')}>
                                    View orders
                                </button>
                            </div>
                        </div>
                        <div className="hero-art">♻️</div>
                    </section>

                    <div className="section-head">
                        <h2>Overview</h2>
                        <span className="pill-count">{ROLE_LABELS[role] || role}</span>
                    </div>

                    <div className="stats-grid">
                        {stats.map((stat, index) => (
                            <div
                                className={`stat-card fade-up tone-${stat.tone}`}
                                key={stat.title}
                                style={{ animationDelay: `${index * 70}ms` }}
                            >
                                <div className="stat-icon">{stat.icon}</div>
                                <div>
                                    <p>{stat.title}</p>
                                    <h3>{stat.value}</h3>
                                    <small>{stat.hint}</small>
                                </div>
                            </div>
                        ))}
                    </div>

                    <div className="two-column">
                        <section>
                            <div className="section-head">
                                <h2>Fresh Materials</h2>
                                <button className="link-btn" onClick={() => navigate('/browse-materials')}>
                                    View all →
                                </button>
                            </div>

                            {(dashboard?.recentListings || []).length === 0 ? (
                                <div className="card empty-card">No active materials yet.</div>
                            ) : (
                                <div className="mini-list">
                                    {(dashboard?.recentListings || []).map((material, index) => (
                                        <button
                                            type="button"
                                            key={material.id}
                                            className="mini-item fade-up"
                                            style={{ animationDelay: `${index * 60}ms` }}
                                            onClick={() => navigate('/browse-materials')}
                                        >
                                            <MaterialImage src={material.imageUrl} alt={material.name} className="mini-image" />
                                            <span className="mini-text">
                                                <strong>{material.name}</strong>
                                                <small>
                                                    {material.category} · {formatQty(material.availableQuantity, material.unit)} available · {material.location || 'Location not set'}
                                                </small>
                                            </span>
                                            <span className={`type-badge ${material.type?.toLowerCase()}`}>
                                                {material.type === 'DONATE' ? 'FREE' : `₹${material.price}`}
                                            </span>
                                        </button>
                                    ))}
                                </div>
                            )}
                        </section>

                        <section>
                            <div className="section-head">
                                <h2>Quick Actions</h2>
                            </div>

                            <div className="quick-stack">
                                {quickActions.map((action, index) => (
                                    <button
                                        type="button"
                                        key={action.title}
                                        className="quick-card fade-up"
                                        style={{ animationDelay: `${index * 70}ms` }}
                                        onClick={() => navigate(action.path)}
                                    >
                                        <span className="quick-icon">{action.icon}</span>
                                        <span>
                                            <strong>{action.title}</strong>
                                            <small>{action.text}</small>
                                        </span>
                                        <span className="quick-arrow">→</span>
                                    </button>
                                ))}
                            </div>
                        </section>
                    </div>
                </>
            )}
        </Layout>
    )
}

export default Dashboard
