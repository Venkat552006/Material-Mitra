import { useEffect, useState } from 'react'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import api, { getErrorMessage } from '../../services/api'
import Layout from '../../components/Layout'
import { EmptyState, Modal, Spinner, StatusBadge, formatDate, formatQty } from '../../components/ui'
import MaterialImage from '../../components/MaterialImage'
import { BUYER_ISSUE_TYPES, SUPPLIER_ISSUE_TYPES } from '../../utils/constants'
import '../../App.css'

const ACTION_LABELS = {
    CREATED: 'Request created',
    COUNTERED: 'Counter offer sent',
    ACCEPTED: 'Request accepted',
    REJECTED: 'Request rejected',
    CANCELLED: 'Request cancelled',
    SCHEDULED: 'Pickup scheduled',
    HANDOVER: 'Handover confirmed',
    VERIFIED: 'Verified by verifier'
}

const RequestCard = ({ request, side, onChanged }) => {
    const { showToast } = useToast()
    const [busy, setBusy] = useState(false)

    const isOpen = request.status === 'PENDING' || request.status === 'COUNTERED'
    const defaultQty = request.status === 'COUNTERED' && request.counterQty
        ? request.counterQty
        : request.requestedQty

    const [qty, setQty] = useState(String(defaultQty))
    const [terms, setTerms] = useState('')
    const [note, setNote] = useState('')

    const act = async (action, extra = {}) => {
        const payload = { action }

        if (extra.quantity !== undefined) {
            const value = Number(extra.quantity)

            if (!value || value <= 0) {
                showToast('Enter a quantity greater than zero.', 'error')
                return
            }

            payload.quantity = value
        }

        if (extra.terms) payload.terms = extra.terms
        if (extra.note) payload.note = extra.note

        setBusy(true)

        try {
            await api.patch(`/exchange-requests/${request.id}`, payload)
            showToast(
                action === 'ACCEPT' || action === 'ACCEPT_COUNTER'
                    ? 'Request accepted. Pickup can now be scheduled.'
                    : action === 'REJECT'
                        ? 'Request rejected.'
                        : action === 'CANCEL'
                            ? 'Request cancelled.'
                            : 'Counter offer sent to the buyer.',
                'success'
            )
            onChanged()
        } catch (err) {
            showToast(getErrorMessage(err, 'Unable to update the request.'), 'error')
        } finally {
            setBusy(false)
        }
    }

    const unit = request.listingUnit || 'units'

    return (
        <article className="order-card fade-up">
            <div className="order-head">
                <MaterialImage src={request.listingImageUrl} alt={request.listingName} className="order-image" />
                <div>
                    <span className="order-kicker">
                        {side === 'supplier' ? `From ${request.buyerName}` : `To supplier ${request.supplierName}`}
                    </span>
                    <h3>{request.listingName}</h3>
                </div>
                <StatusBadge status={request.status} />
            </div>

            <div className="detail-grid">
                <div><span>Requested</span><strong>{formatQty(request.requestedQty, unit)}</strong></div>
                <div><span>Category</span><strong>{request.listingCategory}</strong></div>
                <div><span>Agreed</span><strong>{request.agreedQty ? formatQty(request.agreedQty, unit) : 'Not yet'}</strong></div>
                <div><span>Created</span><strong>{formatDate(request.createdAt)}</strong></div>
            </div>

            {request.proposedTerms && (
                <p className="terms-line"><strong>Buyer terms:</strong> {request.proposedTerms}</p>
            )}

            {request.status === 'COUNTERED' && (
                <div className="counter-box">
                    <strong>Supplier counter offer</strong>
                    <span>
                        {formatQty(request.counterQty, unit)}
                        {request.counterTerms ? ` · ${request.counterTerms}` : ''}
                    </span>
                    {request.supplierNote && <small>Note: {request.supplierNote}</small>}
                </div>
            )}

            {request.supplierNote && request.status !== 'COUNTERED' && (
                <p className="terms-line"><strong>Supplier note:</strong> {request.supplierNote}</p>
            )}

            {request.history?.length > 0 && (
                <details className="history">
                    <summary>Negotiation history ({request.history.length})</summary>
                    <ol className="timeline">
                        {request.history.map((event) => (
                            <li key={event.id}>
                                <span className="timeline-dot" />
                                <div>
                                    <strong>{ACTION_LABELS[event.action] || event.action}</strong>
                                    <small>
                                        {event.actorName} · {formatDate(event.createdAt)}
                                        {event.quantity ? ` · ${formatQty(event.quantity, unit)}` : ''}
                                    </small>
                                    {event.terms && <small>Terms: {event.terms}</small>}
                                    {event.note && <small>Note: {event.note}</small>}
                                </div>
                            </li>
                            ))}
                        </ol>
                </details>
            )}

            {isOpen && side === 'supplier' && (
                <div className="order-actions">
                    <div className="inline-form-row">
                        <label className="field compact">
                            <span>Quantity ({unit})</span>
                            <input
                                type="number"
                                min="1"
                                value={qty}
                                onChange={(event) => setQty(event.target.value)}
                            />
                        </label>
                        <label className="field compact grow">
                            <span>Counter terms</span>
                            <input
                                type="text"
                                value={terms}
                                onChange={(event) => setTerms(event.target.value)}
                                placeholder="e.g. Pickup only on weekdays"
                                maxLength={1000}
                            />
                        </label>
                        <label className="field compact grow">
                            <span>Note</span>
                            <input
                                type="text"
                                value={note}
                                onChange={(event) => setNote(event.target.value)}
                                placeholder="Optional note to buyer"
                                maxLength={500}
                            />
                        </label>
                    </div>

                    <div className="inline-actions">
                        <button
                            className="btn btn-primary btn-sm"
                            disabled={busy}
                            onClick={() => act('ACCEPT', { quantity: qty, terms, note })}
                        >
                            Accept
                        </button>
                        <button
                            className="btn btn-warning btn-sm"
                            disabled={busy}
                            onClick={() => act('COUNTER', { quantity: qty, terms, note })}
                        >
                            Counter offer
                        </button>
                        <button
                            className="btn btn-danger btn-sm"
                            disabled={busy}
                            onClick={() => act('REJECT', { note })}
                        >
                            Reject
                        </button>
                    </div>
                </div>
            )}

            {isOpen && side === 'buyer' && (
                <div className="order-actions">
                    <div className="inline-actions">
                        {request.status === 'COUNTERED' && (
                            <button
                                className="btn btn-primary btn-sm"
                                disabled={busy}
                                onClick={() => act('ACCEPT_COUNTER', { note })}
                            >
                                Accept counter offer
                            </button>
                        )}
                        <button
                            className="btn btn-ghost btn-sm"
                            disabled={busy}
                            onClick={() => act('CANCEL', { note })}
                        >
                            Cancel request
                        </button>
                    </div>
                </div>
            )}

            {request.status === 'ACCEPTED' && (
                <p className="hint-line">
                    Quantity is locked. Go to the Exchanges tab to schedule pickup and confirm handover.
                </p>
            )}
        </article>
    )
}

const ExchangeCard = ({ exchange, onChanged }) => {
    const { user } = useAuth()
    const { showToast } = useToast()

    const isSupplier = user?.id != null && exchange.supplierId === user.id
    const isBuyer = user?.id != null && exchange.buyerId === user.id
    const isParty = isSupplier || isBuyer

    const [busy, setBusy] = useState(false)
    const [slot, setSlot] = useState('')
    const [handoverQty, setHandoverQty] = useState(String(exchange.agreedQty))
    const [proofUrl, setProofUrl] = useState('')
    const [note, setNote] = useState('')

    const [showReport, setShowReport] = useState(false)
    const [reportForm, setReportForm] = useState({
        type: '',
        receivedQuantity: '',
        description: '',
        evidenceImageUrl: ''
    })
    const [reportError, setReportError] = useState('')
    const [reporting, setReporting] = useState(false)

    const reportTypes = isBuyer ? BUYER_ISSUE_TYPES : SUPPLIER_ISSUE_TYPES
    const unit = exchange.listingUnit || 'units'

    const openReportModal = () => {
        setReportForm({
            type: reportTypes[0].value,
            receivedQuantity: '',
            description: '',
            evidenceImageUrl: ''
        })
        setReportError('')
        setShowReport(true)
    }

    const submitReport = async (event) => {
        event.preventDefault()
        setReportError('')

        if (!reportForm.type) {
            setReportError('Choose a reason for the report.')
            return
        }

        if (!reportForm.description.trim()) {
            setReportError('Describe the issue so the verifier can review it.')
            return
        }

        const payload = {
            exchangeId: exchange.id,
            type: reportForm.type,
            description: reportForm.description.trim(),
            evidenceImageUrl: reportForm.evidenceImageUrl.trim() || null
        }

        if (isBuyer && reportForm.receivedQuantity !== '') {
            const received = Number(reportForm.receivedQuantity)

            if (Number.isNaN(received) || received < 0) {
                setReportError('Received quantity must be zero or more.')
                return
            }

            payload.receivedQuantity = received
        }

        setReporting(true)

        try {
            await api.post('/reports/issues', payload)
            showToast('Issue reported. A verifier will review it.', 'success')
            setShowReport(false)
            onChanged()
        } catch (err) {
            setReportError(getErrorMessage(err, 'Unable to submit the issue report.'))
        } finally {
            setReporting(false)
        }
    }
    const myConfirmed = isSupplier ? exchange.supplierConfirmed : exchange.buyerConfirmed
    const myQty = isSupplier ? exchange.supplierQty : exchange.buyerQty

    const schedule = async () => {
        if (!slot) {
            showToast('Choose a pickup date and time.', 'error')
            return
        }

        const readable = new Date(slot).toLocaleString(undefined, {
            dateStyle: 'medium',
            timeStyle: 'short'
        })

        setBusy(true)

        try {
            await api.post(`/exchanges/${exchange.id}/schedule`, { pickupSlot: readable })
            showToast('Pickup slot saved.', 'success')
            onChanged()
        } catch (err) {
            showToast(getErrorMessage(err, 'Unable to schedule pickup.'), 'error')
        } finally {
            setBusy(false)
        }
    }

    const confirmHandover = async () => {
        const qty = Number(handoverQty)

        if (!qty || qty <= 0) {
            showToast('Enter the quantity you received or handed over.', 'error')
            return
        }

        setBusy(true)

        try {
            await api.post(`/exchanges/${exchange.id}/handover`, {
                quantity: qty,
                proofUrl: proofUrl.trim() || null,
                note: note.trim() || null
            })
            showToast('Handover confirmation saved.', 'success')
            onChanged()
        } catch (err) {
            showToast(getErrorMessage(err, 'Unable to confirm handover.'), 'error')
        } finally {
            setBusy(false)
        }
    }

    const canSchedule = exchange.status === 'SCHEDULED'
    const canHandover = exchange.status === 'SCHEDULED' || exchange.status === 'HANDOVER_PENDING'

    return (
        <>
        <article className="order-card fade-up">
            <div className="order-head">
                <MaterialImage src={exchange.listingImageUrl} alt={exchange.listingName} className="order-image" />
                <div>
                    <span className="order-kicker">
                        Exchange #{exchange.id} · {exchange.listingCategory}
                    </span>
                    <h3>{exchange.listingName}</h3>
                </div>
                <StatusBadge status={exchange.status} />
            </div>

            <div className="detail-grid">
                <div><span>Agreed quantity</span><strong>{formatQty(exchange.agreedQty, unit)}</strong></div>
                <div><span>Supplier</span><strong>{exchange.supplierName}</strong></div>
                <div><span>Buyer</span><strong>{exchange.buyerName}</strong></div>
                <div><span>Pickup slot</span><strong>{exchange.pickupSlot || 'Not scheduled'}</strong></div>
            </div>

            {(exchange.status === 'HANDOVER_PENDING' || exchange.status === 'DISPUTED' || exchange.status === 'COMPLETED') && (
                <div className="handover-grid">
                    <div className={`handover-box ${exchange.supplierConfirmed ? 'done' : ''}`}>
                        <span>Supplier confirmed</span>
                        <strong>
                            {exchange.supplierConfirmed
                                ? formatQty(exchange.supplierQty, unit)
                                : 'Waiting'}
                        </strong>
                    </div>
                    <div className={`handover-box ${exchange.buyerConfirmed ? 'done' : ''}`}>
                        <span>Buyer confirmed</span>
                        <strong>
                            {exchange.buyerConfirmed
                                ? formatQty(exchange.buyerQty, unit)
                                : 'Waiting'}
                        </strong>
                    </div>
                    {exchange.finalQty != null && (
                        <div className="handover-box final">
                            <span>Final quantity</span>
                            <strong>{formatQty(exchange.finalQty, unit)}</strong>
                        </div>
                    )}
                </div>
            )}

            {exchange.status === 'DISPUTED' && (
                <div className="alert alert-warning">
                    The two parties confirmed different quantities. A verifier will review the
                    handover and record the final quantity.
                </div>
            )}

            {exchange.status === 'COMPLETED' && (
                <div className="alert alert-success">
                    Exchange completed for {formatQty(exchange.finalQty, unit)}.
                    {exchange.verifiedByName
                        ? ` Verified by ${exchange.verifiedByName} on ${formatDate(exchange.verifiedAt)}.`
                        : ' Confirmed by both parties.'}
                </div>
            )}

            {!isParty && (
                <p className="hint-line">Only the buyer or supplier can act on this exchange.</p>
            )}

            {isParty && canSchedule && (
                <div className="order-actions">
                    <div className="inline-form-row">
                        <label className="field compact grow">
                            <span>Choose pickup slot</span>
                            <input
                                type="datetime-local"
                                value={slot}
                                onChange={(event) => setSlot(event.target.value)}
                            />
                        </label>
                        <button
                            className="btn btn-primary btn-sm"
                            disabled={busy}
                            onClick={schedule}
                        >
                            Set pickup
                        </button>
                    </div>
                </div>
            )}

            {isParty && canHandover && (
                <div className="order-actions">
                    <div className="inline-form-row">
                        <label className="field compact">
                            <span>Your quantity ({unit})</span>
                            <input
                                type="number"
                                min="1"
                                max={exchange.agreedQty}
                                value={handoverQty}
                                onChange={(event) => setHandoverQty(event.target.value)}
                            />
                        </label>
                        <label className="field compact grow">
                            <span>Proof URL (optional)</span>
                            <input
                                type="url"
                                value={proofUrl}
                                onChange={(event) => setProofUrl(event.target.value)}
                                placeholder="https://... photo or receipt"
                                maxLength={1000}
                            />
                        </label>
                        <label className="field compact grow">
                            <span>Note</span>
                            <input
                                type="text"
                                value={note}
                                onChange={(event) => setNote(event.target.value)}
                                placeholder="Optional handover note"
                                maxLength={1000}
                            />
                        </label>
                    </div>

                    {myConfirmed && (
                        <p className="hint-line">
                            You already confirmed {formatQty(myQty, unit)}. You can update your
                            confirmation until the other party confirms.
                        </p>
                    )}

                    <div className="inline-actions">
                        <button
                            className="btn btn-primary btn-sm"
                            disabled={busy}
                            onClick={confirmHandover}
                        >
                            {myConfirmed ? 'Update handover confirmation' : 'Confirm handover'}
                        </button>
                    </div>
                </div>
            )}

            {isParty && !canSchedule && !canHandover && exchange.status === 'SCHEDULED' && (
                <p className="hint-line">Schedule a pickup slot to start handover confirmation.</p>
            )}

            {isParty && (
                <div className="order-actions">
                    <div className="inline-actions">
                        <button
                            type="button"
                            className="btn btn-ghost btn-sm"
                            onClick={openReportModal}
                        >
                            ⚑ Report an issue
                        </button>
                    </div>
                </div>
            )}

        </article>

            {showReport && (
                <Modal title={`Report an issue · ${exchange.listingName}`} onClose={() => setShowReport(false)}>
                    <form onSubmit={submitReport}>
                        <p className="modal-desc">
                            Exchange #{exchange.id} · Agreed quantity {formatQty(exchange.agreedQty, unit)}
                        </p>

                        <label className="field">
                            <span>Reason *</span>
                            <select
                                value={reportForm.type}
                                onChange={(event) =>
                                    setReportForm((prev) => ({ ...prev, type: event.target.value }))
                                }
                            >
                                {reportTypes.map((option) => (
                                    <option key={option.value} value={option.value}>
                                        {option.label}
                                    </option>
                                ))}
                            </select>
                        </label>

                        {isBuyer && (
                            <label className="field" style={{ marginTop: '12px' }}>
                                <span>Received quantity ({unit}, optional)</span>
                                <input
                                    type="number"
                                    min="0"
                                    max={exchange.agreedQty}
                                    value={reportForm.receivedQuantity}
                                    onChange={(event) =>
                                        setReportForm((prev) => ({
                                            ...prev,
                                            receivedQuantity: event.target.value
                                        }))
                                    }
                                    placeholder={`Agreed: ${exchange.agreedQty}`}
                                />
                            </label>
                        )}

                        <label className="field" style={{ marginTop: '12px' }}>
                            <span>Description *</span>
                            <textarea
                                rows={4}
                                value={reportForm.description}
                                onChange={(event) =>
                                    setReportForm((prev) => ({
                                        ...prev,
                                        description: event.target.value
                                    }))
                                }
                                placeholder="Tell the verifier what went wrong."
                                maxLength={2000}
                                required
                            />
                        </label>

                        <label className="field" style={{ marginTop: '12px' }}>
                            <span>Evidence image URL (optional)</span>
                            <input
                                type="url"
                                value={reportForm.evidenceImageUrl}
                                onChange={(event) =>
                                    setReportForm((prev) => ({
                                        ...prev,
                                        evidenceImageUrl: event.target.value
                                    }))
                                }
                                placeholder="https://... photo of the material"
                                maxLength={1000}
                            />
                        </label>

                        {reportError && (
                            <div className="alert alert-error" style={{ marginTop: '12px' }}>
                                {reportError}
                            </div>
                        )}

                        <div className="inline-actions" style={{ marginTop: '16px' }}>
                            <button className="btn btn-primary btn-sm" disabled={reporting}>
                                {reporting ? 'Submitting...' : 'Submit report'}
                            </button>
                            <button
                                type="button"
                                className="btn btn-ghost btn-sm"
                                onClick={() => setShowReport(false)}
                            >
                                Cancel
                            </button>
                        </div>
                    </form>
                </Modal>
            )}
        </>
    )
}

const Orders = () => {
    const [tab, setTab] = useState('incoming')
    const [incoming, setIncoming] = useState([])
    const [outgoing, setOutgoing] = useState([])
    const [exchanges, setExchanges] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    const loadAll = async (silent = false) => {
        try {
            if (!silent) setLoading(true)
            setError('')

            const [requestsResponse, exchangesResponse] = await Promise.all([
                api.get('/requests'),
                api.get('/exchanges')
            ])

            setIncoming(requestsResponse.data.incoming || [])
            setOutgoing(requestsResponse.data.outgoing || [])
            setExchanges(exchangesResponse.data || [])
        } catch (err) {
            if (!silent) {
                setError(getErrorMessage(err, 'Unable to load your orders.'))
            }
        } finally {
            if (!silent) setLoading(false)
        }
    }

    useEffect(() => {
        loadAll()

        const timer = window.setInterval(() => loadAll(true), 15000)

        return () => window.clearInterval(timer)
    }, [])

    const openIncoming = incoming.filter((item) => item.status === 'PENDING' || item.status === 'COUNTERED').length
    const openOutgoing = outgoing.filter((item) => item.status === 'PENDING' || item.status === 'COUNTERED').length
    const activeExchanges = exchanges.filter((item) => item.status !== 'COMPLETED' && item.status !== 'CANCELLED').length

    return (
        <Layout
            active="orders"
            title="Orders & Exchanges"
            subtitle="Negotiate requests, schedule pickups and confirm handovers."
            actions={
                <button className="btn btn-ghost" onClick={() => loadAll()}>
                    ↻ Refresh
                </button>
            }
        >
            <div className="tabs">
                <button
                    type="button"
                    className={`tab ${tab === 'incoming' ? 'active' : ''}`}
                    onClick={() => setTab('incoming')}
                >
                    Incoming Requests
                    {openIncoming > 0 && <span className="tab-badge">{openIncoming}</span>}
                </button>
                <button
                    type="button"
                    className={`tab ${tab === 'outgoing' ? 'active' : ''}`}
                    onClick={() => setTab('outgoing')}
                >
                    My Requests
                    {openOutgoing > 0 && <span className="tab-badge">{openOutgoing}</span>}
                </button>
                <button
                    type="button"
                    className={`tab ${tab === 'exchanges' ? 'active' : ''}`}
                    onClick={() => setTab('exchanges')}
                >
                    Exchanges
                    {activeExchanges > 0 && <span className="tab-badge">{activeExchanges}</span>}
                </button>
            </div>

            {loading ? (
                <Spinner label="Loading orders..." />
            ) : error ? (
                <div className="alert alert-error">{error}</div>
            ) : tab === 'incoming' ? (
                incoming.length === 0 ? (
                    <EmptyState
                        icon="📨"
                        title="No incoming requests yet"
                        text="When a buyer requests one of your listings, it will appear here."
                    />
                ) : (
                    <div className="stack">
                        {incoming.map((request) => (
                            <RequestCard
                                key={request.id}
                                request={request}
                                side="supplier"
                                onChanged={() => loadAll(true)}
                            />
                        ))}
                    </div>
                )
            ) : tab === 'outgoing' ? (
                outgoing.length === 0 ? (
                    <EmptyState
                        icon="🛒"
                        title="You have not requested any materials yet"
                        text="Browse materials and send a request to get started."
                    />
                ) : (
                    <div className="stack">
                        {outgoing.map((request) => (
                            <RequestCard
                                key={request.id}
                                request={request}
                                side="buyer"
                                onChanged={() => loadAll(true)}
                            />
                        ))}
                    </div>
                )
            ) : exchanges.length === 0 ? (
                <EmptyState
                    icon="🚚"
                    title="No exchanges yet"
                    text="An exchange starts when a supplier accepts a request or a buyer accepts a counter offer."
                />
            ) : (
                <div className="stack">
                    {exchanges.map((exchange) => (
                        <ExchangeCard
                            key={exchange.id}
                            exchange={exchange}
                            onChanged={() => loadAll(true)}
                        />
                    ))}
                </div>
            )}
        </Layout>
    )
}

export default Orders
