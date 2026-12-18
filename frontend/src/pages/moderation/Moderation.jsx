import { useEffect, useState } from 'react'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import api, { getErrorMessage } from '../../services/api'
import Layout from '../../components/Layout'
import { EmptyState, Spinner, StatusBadge, formatDate, formatQty } from '../../components/ui'
import '../../App.css'

const Moderation = () => {
    const { user } = useAuth()
    const { showToast } = useToast()

    const [tab, setTab] = useState('flags')
    const [flags, setFlags] = useState([])
    const [exchanges, setExchanges] = useState([])
    const [flagNotes, setFlagNotes] = useState({})
    const [exchangeForms, setExchangeForms] = useState({})
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [busyId, setBusyId] = useState(null)

    const isVerifier = (user?.role || '').toUpperCase() === 'VERIFIER'

    const loadAll = async (silent = false) => {
        if (!isVerifier) {
            setLoading(false)
            return
        }

        try {
            if (!silent) setLoading(true)
            setError('')

            const [flagsResponse, exchangesResponse] = await Promise.all([
                api.get('/moderation/flags', { params: { status: 'OPEN' } }),
                api.get('/moderation/exchanges')
            ])

            setFlags(flagsResponse.data || [])
            setExchanges(exchangesResponse.data || [])

            const formDefaults = {}
            for (const exchange of exchangesResponse.data || []) {
                formDefaults[exchange.id] = {
                    quantity: String(exchange.agreedQty),
                    note: ''
                }
            }
            setExchangeForms((prev) => ({ ...formDefaults, ...prev }))
        } catch (err) {
            if (!silent) {
                setError(getErrorMessage(err, 'Unable to load the moderation queue.'))
            }
        } finally {
            if (!silent) setLoading(false)
        }
    }

    useEffect(() => {
        loadAll()
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [isVerifier])

    const resolveFlag = async (flag, action) => {
        setBusyId(`flag-${flag.id}`)

        try {
            await api.patch(`/moderation/flags/${flag.id}`, {
                action,
                note: flagNotes[flag.id] || null
            })
            showToast(
                action === 'APPROVE'
                    ? 'Flag approved. The listing was removed.'
                    : 'Flag dismissed. The listing was restored.',
                'success'
            )
            setFlagNotes((prev) => ({ ...prev, [flag.id]: '' }))
            await loadAll(true)
        } catch (err) {
            showToast(getErrorMessage(err, 'Unable to resolve the flag.'), 'error')
        } finally {
            setBusyId(null)
        }
    }

    const verifyExchange = async (exchange) => {
        const form = exchangeForms[exchange.id] || { quantity: String(exchange.agreedQty), note: '' }
        const qty = Number(form.quantity)

        if (!qty || qty <= 0) {
            showToast('Enter the verified quantity.', 'error')
            return
        }

        setBusyId(`exchange-${exchange.id}`)

        try {
            await api.post(`/exchanges/${exchange.id}/verify`, {
                quantity: qty,
                note: form.note?.trim() || null
            })
            showToast('Exchange verified and recorded for reporting.', 'success')
            await loadAll(true)
        } catch (err) {
            showToast(getErrorMessage(err, 'Unable to verify the exchange.'), 'error')
        } finally {
            setBusyId(null)
        }
    }

    return (
        <Layout
            active="moderation"
            title="Moderation"
            subtitle="Review flagged listings and verify disputed handovers."
            actions={
                isVerifier ? (
                    <button className="btn btn-ghost" onClick={() => loadAll()}>
                        ↻ Refresh
                    </button>
                ) : null
            }
        >
            {!isVerifier ? (
                <EmptyState
                    icon="🛡️"
                    title="Verifier access required"
                    text="Only network verifier accounts can review flags and disputed handovers."
                />
            ) : loading ? (
                <Spinner label="Loading moderation queue..." />
            ) : error ? (
                <div className="alert alert-error">{error}</div>
            ) : (
                <>
                    <div className="tabs">
                        <button
                            type="button"
                            className={`tab ${tab === 'flags' ? 'active' : ''}`}
                            onClick={() => setTab('flags')}
                        >
                            Flagged Listings
                            {flags.length > 0 && <span className="tab-badge">{flags.length}</span>}
                        </button>
                        <button
                            type="button"
                            className={`tab ${tab === 'exchanges' ? 'active' : ''}`}
                            onClick={() => setTab('exchanges')}
                        >
                            Disputed Handovers
                            {exchanges.length > 0 && <span className="tab-badge">{exchanges.length}</span>}
                        </button>
                    </div>

                    {tab === 'flags' ? (
                        flags.length === 0 ? (
                            <EmptyState
                                icon="✅"
                                title="No open flags"
                                text="Flagged listings waiting for review will appear here."
                            />
                        ) : (
                            <div className="stack">
                                {flags.map((flag) => (
                                    <article className="order-card fade-up" key={flag.id}>
                                        <div className="order-head">
                                            <div>
                                                <span className="order-kicker">
                                                    Reported by {flag.reporterName} · {formatDate(flag.createdAt)}
                                                </span>
                                                <h3>{flag.listingName}</h3>
                                            </div>
                                            <StatusBadge status={flag.status} />
                                        </div>

                                        <div className="detail-grid">
                                            <div><span>Listing ID</span><strong>#{flag.listingId}</strong></div>
                                            <div><span>Supplier</span><strong>{flag.supplierName}</strong></div>
                                            <div><span>Reason</span><strong>{flag.reason}</strong></div>
                                            <div><span>Listing status</span><strong>{flag.listingStatus}</strong></div>
                                        </div>

                                        {flag.details && (
                                            <p className="terms-line"><strong>Details:</strong> {flag.details}</p>
                                        )}

                                        <div className="order-actions">
                                            <label className="field compact">
                                                <span>Resolution note</span>
                                                <input
                                                    type="text"
                                                    value={flagNotes[flag.id] || ''}
                                                    onChange={(event) =>
                                                        setFlagNotes((prev) => ({
                                                            ...prev,
                                                            [flag.id]: event.target.value
                                                        }))
                                                    }
                                                    placeholder="Optional note for the reporter and supplier"
                                                    maxLength={500}
                                                />
                                            </label>
                                            <div className="inline-actions">
                                                <button
                                                    className="btn btn-danger btn-sm"
                                                    disabled={busyId === `flag-${flag.id}`}
                                                    onClick={() => resolveFlag(flag, 'APPROVE')}
                                                >
                                                    Approve flag & remove listing
                                                </button>
                                                <button
                                                    className="btn btn-primary btn-sm"
                                                    disabled={busyId === `flag-${flag.id}`}
                                                    onClick={() => resolveFlag(flag, 'DISMISS')}
                                                >
                                                    Dismiss & restore listing
                                                </button>
                                            </div>
                                        </div>
                                    </article>
                                ))}
                            </div>
                        )
                    ) : exchanges.length === 0 ? (
                        <EmptyState
                            icon="✅"
                            title="No disputed or pending handovers"
                            text="Exchanges with a quantity mismatch or waiting for review will appear here."
                        />
                    ) : (
                        <div className="stack">
                            {exchanges.map((exchange) => {
                                const form = exchangeForms[exchange.id] || {
                                    quantity: String(exchange.agreedQty),
                                    note: ''
                                }

                                return (
                                    <article className="order-card fade-up" key={exchange.id}>
                                        <div className="order-head">
                                            <div>
                                                <span className="order-kicker">
                                                    Exchange #{exchange.id} · {exchange.listingCategory}
                                                </span>
                                                <h3>{exchange.listingName}</h3>
                                            </div>
                                            <StatusBadge status={exchange.status} />
                                        </div>

                                        <div className="detail-grid">
                                            <div><span>Agreed quantity</span><strong>{formatQty(exchange.agreedQty, exchange.listingUnit)}</strong></div>
                                            <div><span>Supplier</span><strong>{exchange.supplierName}</strong></div>
                                            <div><span>Buyer</span><strong>{exchange.buyerName}</strong></div>
                                            <div><span>Pickup slot</span><strong>{exchange.pickupSlot || 'Not scheduled'}</strong></div>
                                        </div>

                                        <div className="handover-grid">
                                            <div className={`handover-box ${exchange.supplierConfirmed ? 'done' : ''}`}>
                                                <span>Supplier confirmed</span>
                                                <strong>
                                                    {exchange.supplierConfirmed
                                                        ? formatQty(exchange.supplierQty, exchange.listingUnit)
                                                        : 'Not confirmed'}
                                                </strong>
                                            </div>
                                            <div className={`handover-box ${exchange.buyerConfirmed ? 'done' : ''}`}>
                                                <span>Buyer confirmed</span>
                                                <strong>
                                                    {exchange.buyerConfirmed
                                                        ? formatQty(exchange.buyerQty, exchange.listingUnit)
                                                        : 'Not confirmed'}
                                                </strong>
                                            </div>
                                        </div>

                                        {exchange.proofUrl && (
                                            <p className="terms-line">
                                                <strong>Proof:</strong>{' '}
                                                <a href={exchange.proofUrl} target="_blank" rel="noreferrer">
                                                    {exchange.proofUrl}
                                                </a>
                                            </p>
                                        )}

                                        {exchange.status === 'DISPUTED' && (
                                            <div className="alert alert-warning">
                                                Quantity mismatch: supplier confirmed{' '}
                                                {formatQty(exchange.supplierQty, exchange.listingUnit)}, buyer
                                                confirmed {formatQty(exchange.buyerQty, exchange.listingUnit)}.
                                            </div>
                                        )}

                                        {exchange.status === 'HANDOVER_PENDING' && (
                                            <div className="alert alert-info">
                                                One party confirmed the handover. Verifier review is needed to
                                                complete the exchange.
                                            </div>
                                        )}

                                        <div className="order-actions">
                                            <div className="inline-form-row">
                                                <label className="field compact">
                                                    <span>Verified quantity ({exchange.listingUnit})</span>
                                                    <input
                                                        type="number"
                                                        min="1"
                                                        max={exchange.agreedQty}
                                                        value={form.quantity}
                                                        onChange={(event) =>
                                                            setExchangeForms((prev) => ({
                                                                ...prev,
                                                                [exchange.id]: {
                                                                    ...form,
                                                                    quantity: event.target.value
                                                                }
                                                            }))
                                                        }
                                                    />
                                                </label>
                                                <label className="field compact grow">
                                                    <span>Verification note</span>
                                                    <input
                                                        type="text"
                                                        value={form.note}
                                                        onChange={(event) =>
                                                            setExchangeForms((prev) => ({
                                                                ...prev,
                                                                [exchange.id]: {
                                                                    ...form,
                                                                    note: event.target.value
                                                                }
                                                            }))
                                                        }
                                                        placeholder="Optional note about the resolution"
                                                        maxLength={500}
                                                    />
                                                </label>
                                            </div>
                                            <div className="inline-actions">
                                                <button
                                                    className="btn btn-primary btn-sm"
                                                    disabled={busyId === `exchange-${exchange.id}`}
                                                    onClick={() => verifyExchange(exchange)}
                                                >
                                                    Verify & complete exchange
                                                </button>
                                            </div>
                                        </div>
                                    </article>
                                )
                            })}
                        </div>
                    )}
                </>
            )}
        </Layout>
    )
}

export default Moderation
