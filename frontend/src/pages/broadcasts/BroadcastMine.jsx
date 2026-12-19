import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import api, { getErrorMessage } from '../../services/api'
import Layout from '../../components/Layout'
import { EmptyState, Spinner, StatusBadge, formatDate, formatQty } from '../../components/ui'
import '../../App.css'

const BroadcastMine = () => {
    const navigate = useNavigate()
    const { user } = useAuth()
    const { showToast } = useToast()

    const [broadcasts, setBroadcasts] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [selecting, setSelecting] = useState(null)

    const load = async () => {
        try {
            setLoading(true)
            setError('')
            const response = await api.get('/broadcasts/mine')
            setBroadcasts(response.data || [])
        } catch (err) {
            setError(getErrorMessage(err, 'Unable to load your broadcast requests.'))
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        load()
        const timer = window.setInterval(load, 15000)
        return () => window.clearInterval(timer)
    }, [])

    const handleSelect = async (recipientId) => {
        setSelecting(recipientId)

        try {
            const response = await api.post(`/broadcasts/recipients/${recipientId}/select`)
            showToast('Supplier selected. Check Orders for the new exchange.', 'success')
            await load()
            if (response.data?.exchangeId) {
                // no-op; Orders link is enough
            }
        } catch (err) {
            showToast(getErrorMessage(err, 'Unable to select this supplier.'), 'error')
        } finally {
            setSelecting(null)
        }
    }

    const role = (user?.role || 'SUPPLIER').toUpperCase()

    return (
        <Layout
            active="broadcast-mine"
            title="My broadcast requests"
            subtitle="Track supplier responses and select the best match."
            actions={
                <button className="btn btn-ghost" onClick={load}>↻ Refresh</button>
            }
        >
            {role !== 'BUYER' ? (
                <div className="card notice-card">
                    <h3>Buyer role required</h3>
                    <p>Only buyer accounts can view broadcast requests.</p>
                </div>
            ) : loading ? (
                <Spinner label="Loading broadcast requests..." />
            ) : error ? (
                <div className="alert alert-error">{error}</div>
            ) : broadcasts.length === 0 ? (
                <EmptyState
                    icon="📡"
                    title="No broadcast requests yet"
                    text="Create one to ask nearby suppliers for a material."
                >
                    <button className="btn btn-primary" onClick={() => navigate('/broadcast')}>
                        New broadcast request
                    </button>
                </EmptyState>
            ) : (
                <div className="stack">
                    {broadcasts.map((broadcast) => (
                        <article key={broadcast.id} className="order-card fade-up">
                            <div className="order-head">
                                <div>
                                    <span className="order-kicker">
                                        Broadcast #{broadcast.id} · {broadcast.category}
                                    </span>
                                    <h3>{broadcast.materialName}</h3>
                                </div>
                                <StatusBadge status={broadcast.status} />
                            </div>

                            <div className="detail-grid">
                                <div><span>Quantity</span><strong>{formatQty(broadcast.quantity, broadcast.unit)}</strong></div>
                                <div><span>Location</span><strong>{broadcast.location}</strong></div>
                                <div><span>Needed by</span><strong>{broadcast.neededBy ? formatDate(broadcast.neededBy) : '—'}</strong></div>
                                <div><span>Created</span><strong>{formatDate(broadcast.createdAt)}</strong></div>
                            </div>

                            {broadcast.note && (
                                <p className="terms-line"><strong>Note:</strong> {broadcast.note}</p>
                            )}

                            {broadcast.status === 'FULFILLED' && broadcast.exchangeId && (
                                <div className="alert alert-success" style={{ marginTop: '12px', marginBottom: 0 }}>
                                    Fulfilled. Exchange #{broadcast.exchangeId} created.
                                    <button
                                        type="button"
                                        className="link-btn"
                                        style={{ marginLeft: '8px' }}
                                        onClick={() => navigate('/orders')}
                                    >
                                        Open Orders
                                    </button>
                                </div>
                            )}

                            <div style={{ marginTop: '14px' }}>
                                <h4 style={{ marginBottom: '8px' }}>Supplier responses</h4>
                                {broadcast.recipients?.length === 0 ? (
                                    <p className="muted">No suppliers targeted.</p>
                                ) : (
                                    <div className="stack">
                                        {broadcast.recipients.map((recipient) => (
                                            <div
                                                key={recipient.id}
                                                className="handover-box"
                                                style={{ display: 'flex', alignItems: 'center', gap: '12px', justifyContent: 'space-between' }}
                                            >
                                                <div>
                                                    <strong>{recipient.supplierName}</strong>
                                                    {recipient.supplierBusiness && (
                                                        <small style={{ display: 'block', color: 'var(--muted)' }}>
                                                            {recipient.supplierBusiness}
                                                        </small>
                                                    )}
                                                    {recipient.quoteQuantity != null && (
                                                        <small style={{ display: 'block', color: 'var(--muted)' }}>
                                                            Quote: {formatQty(recipient.quoteQuantity, broadcast.unit)}
                                                        </small>
                                                    )}
                                                    {recipient.note && (
                                                        <small style={{ display: 'block', color: 'var(--muted)' }}>
                                                            Note: {recipient.note}
                                                        </small>
                                                    )}
                                                </div>
                                                <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                                                    <StatusBadge status={recipient.status} />
                                                    {broadcast.status === 'OPEN' && recipient.status === 'ACCEPTED' && (
                                                        <button
                                                            type="button"
                                                            className="btn btn-primary btn-sm"
                                                            disabled={selecting === recipient.id}
                                                            onClick={() => handleSelect(recipient.id)}
                                                        >
                                                            {selecting === recipient.id ? 'Selecting...' : 'Select this supplier'}
                                                        </button>
                                                    )}
                                                </div>
                                            </div>
                                        ))}
                                    </div>
                                )}
                            </div>
                        </article>
                    ))}
                </div>
            )}
        </Layout>
    )
}

export default BroadcastMine
