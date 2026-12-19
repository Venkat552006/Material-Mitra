import { useEffect, useState } from 'react'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import api, { getErrorMessage } from '../../services/api'
import Layout from '../../components/Layout'
import { EmptyState, Spinner, StatusBadge, formatDate, formatQty } from '../../components/ui'
import '../../App.css'

const BroadcastIncoming = () => {
    const { user } = useAuth()
    const { showToast } = useToast()

    const [items, setItems] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [busyId, setBusyId] = useState(null)
    const [forms, setForms] = useState({})

    const load = async () => {
        try {
            setLoading(true)
            setError('')
            const response = await api.get('/broadcasts/incoming')
            setItems(response.data || [])
        } catch (err) {
            setError(getErrorMessage(err, 'Unable to load incoming requests.'))
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        load()
    }, [])

    const updateForm = (id, field, value) => {
        setForms((prev) => ({
            ...prev,
            [id]: { ...(prev[id] || {}), [field]: value }
        }))
    }

    const respond = async (recipientId, status) => {
        const form = forms[recipientId] || {}
        setBusyId(recipientId)

        try {
            await api.put(`/broadcasts/recipients/${recipientId}/respond`, {
                status,
                quoteQuantity: form.quoteQuantity ? Number(form.quoteQuantity) : null,
                note: form.note?.trim() || null
            })
            showToast(status === 'ACCEPTED' ? 'Request accepted.' : 'Request declined.', 'success')
            await load()
        } catch (err) {
            showToast(getErrorMessage(err, 'Unable to respond to this request.'), 'error')
        } finally {
            setBusyId(null)
        }
    }

    const role = (user?.role || 'SUPPLIER').toUpperCase()

    return (
        <Layout
            active="broadcast-incoming"
            title="Incoming broadcast requests"
            subtitle="Buyers looking for materials. Accept or decline each request."
            actions={
                <button className="btn btn-ghost" onClick={load}>↻ Refresh</button>
            }
        >
            {role !== 'SUPPLIER' ? (
                <div className="card notice-card">
                    <h3>Supplier role required</h3>
                    <p>Only supplier accounts can view incoming requests.</p>
                </div>
            ) : loading ? (
                <Spinner label="Loading incoming requests..." />
            ) : error ? (
                <div className="alert alert-error">{error}</div>
            ) : items.length === 0 ? (
                <EmptyState
                    icon="📡"
                    title="No incoming requests"
                    text="Buyer broadcast requests sent to you will appear here."
                />
            ) : (
                <div className="stack">
                    {items.map((item) => {
                        const form = forms[item.recipientId] || {}
                        const isOpen = item.status === 'SENT' || item.status === 'VIEWED'

                        return (
                            <article key={item.recipientId} className="order-card fade-up">
                                <div className="order-head">
                                    <div>
                                        <span className="order-kicker">
                                            From {item.buyerName} · {formatDate(item.createdAt)}
                                        </span>
                                        <h3>{item.materialName}</h3>
                                    </div>
                                    <StatusBadge status={item.status} />
                                </div>

                                <div className="detail-grid">
                                    <div><span>Category</span><strong>{item.category}</strong></div>
                                    <div><span>Quantity</span><strong>{formatQty(item.quantity, item.unit)}</strong></div>
                                    <div><span>Location</span><strong>{item.location}</strong></div>
                                    <div><span>Condition</span><strong>{item.conditionGrade || 'Any'}</strong></div>
                                    <div><span>Needed by</span><strong>{item.neededBy ? formatDate(item.neededBy) : '—'}</strong></div>
                                    <div><span>Broadcast status</span><strong>{item.broadcastStatus}</strong></div>
                                </div>

                                {item.note && (
                                    <p className="terms-line"><strong>Buyer note:</strong> {item.note}</p>
                                )}

                                {isOpen ? (
                                    <div className="order-actions">
                                        <div className="inline-form-row">
                                            <label className="field compact">
                                                <span>Quote quantity ({item.unit})</span>
                                                <input
                                                    type="number"
                                                    min="1"
                                                    value={form.quoteQuantity || ''}
                                                    onChange={(event) => updateForm(item.recipientId, 'quoteQuantity', event.target.value)}
                                                    placeholder={`Requested ${item.quantity}`}
                                                />
                                            </label>
                                            <label className="field compact grow">
                                                <span>Note</span>
                                                <input
                                                    type="text"
                                                    value={form.note || ''}
                                                    onChange={(event) => updateForm(item.recipientId, 'note', event.target.value)}
                                                    placeholder="Optional note to buyer"
                                                    maxLength={1000}
                                                />
                                            </label>
                                        </div>

                                        <div className="inline-actions">
                                            <button
                                                type="button"
                                                className="btn btn-primary btn-sm"
                                                disabled={busyId === item.recipientId}
                                                onClick={() => respond(item.recipientId, 'ACCEPTED')}
                                            >
                                                {busyId === item.recipientId ? 'Working...' : 'Accept'}
                                            </button>
                                            <button
                                                type="button"
                                                className="btn btn-danger btn-sm"
                                                disabled={busyId === item.recipientId}
                                                onClick={() => respond(item.recipientId, 'DECLINED')}
                                            >
                                                Decline
                                            </button>
                                        </div>
                                    </div>
                                ) : (
                                    <p className="hint-line">
                                        You {item.status.toLowerCase()} this request
                                        {item.quoteQuantity != null ? ` with a quote of ${formatQty(item.quoteQuantity, item.unit)}` : ''}.
                                    </p>
                                )}
                            </article>
                        )
                    })}
                </div>
            )}
        </Layout>
    )
}

export default BroadcastIncoming
