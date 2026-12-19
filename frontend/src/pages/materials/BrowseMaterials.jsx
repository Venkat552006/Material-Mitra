import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import api, { getErrorMessage } from '../../services/api'
import Layout from '../../components/Layout'
import { EmptyState, Modal, Pagination, Spinner, formatQty } from '../../components/ui'
import MaterialImage from '../../components/MaterialImage'
import { CATEGORIES, CONDITIONS, categoryIcon } from '../../utils/constants'
import '../../App.css'

const DEFAULT_FILTERS = {
    q: '',
    category: '',
    condition: '',
    type: '',
    minQuantity: '',
    location: '',
    sort: 'newest'
}

const BrowseMaterials = () => {
    const navigate = useNavigate()
    const { user } = useAuth()
    const { showToast } = useToast()

    const [filters, setFilters] = useState(DEFAULT_FILTERS)
    const [debouncedQuery, setDebouncedQuery] = useState('')
    const [page, setPage] = useState(0)
    const [data, setData] = useState({ content: [], totalElements: 0, totalPages: 0, number: 0 })
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    const [selected, setSelected] = useState(null)
    const [requestQty, setRequestQty] = useState('')
    const [requestTerms, setRequestTerms] = useState('')
    const [requestError, setRequestError] = useState('')
    const [requesting, setRequesting] = useState(false)
    const [requestMode, setRequestMode] = useState('single')

    const [showFlagForm, setShowFlagForm] = useState(false)
    const [flagReason, setFlagReason] = useState('')
    const [flagDetails, setFlagDetails] = useState('')
    const [flagError, setFlagError] = useState('')
    const [flagging, setFlagging] = useState(false)

    useEffect(() => {
        const timer = window.setTimeout(() => {
            setDebouncedQuery(filters.q)
            setPage(0)
        }, 350)

        return () => window.clearTimeout(timer)
    }, [filters.q])

    const fetchMaterials = async () => {
        try {
            setLoading(true)
            setError('')

            const params = { page, size: 9, sort: filters.sort }

            if (debouncedQuery.trim()) params.q = debouncedQuery.trim()
            if (filters.category) params.category = filters.category
            if (filters.condition) params.condition = filters.condition
            if (filters.type) params.type = filters.type
            if (filters.minQuantity) params.minQuantity = filters.minQuantity
            if (filters.location.trim()) params.location = filters.location.trim()

            const response = await api.get('/materials', { params })
            setData(response.data)
        } catch (err) {
            setError(getErrorMessage(err, 'Unable to load materials. Please try again.'))
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        fetchMaterials()
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [page, filters.category, filters.condition, filters.type, filters.minQuantity, filters.location, filters.sort, debouncedQuery])

    const updateFilter = (name, value) => {
        setFilters((prev) => ({ ...prev, [name]: value }))
        if (name !== 'q') setPage(0)
    }

    const clearFilters = () => {
        setFilters(DEFAULT_FILTERS)
        setDebouncedQuery('')
        setPage(0)
    }

    const openListing = (material) => {
        setSelected(material)
        requestAnimationFrame(() => {
            setRequestQty('')
            setRequestTerms('')
            setRequestError('')
            setRequestMode('single')
            setShowFlagForm(false)
            setFlagReason('')
            setFlagDetails('')
            setFlagError('')
        })
    }

    const closeModal = () => setSelected(null)

    const isOwnListing = selected && user?.id != null && selected.ownerId === user.id

    const canRequest =
        selected &&
        !isOwnListing &&
        (selected.status === 'ACTIVE' || selected.status === 'RESERVED') &&
        selected.availableQuantity > 0

    const submitRequest = async (event) => {
        event.preventDefault()
        setRequestError('')

        const qty = Number(requestQty)

        if (!qty || qty <= 0) {
            setRequestError('Enter a quantity greater than zero.')
            return
        }

        if (qty > selected.availableQuantity) {
            setRequestError(
                `Only ${selected.availableQuantity} ${selected.unit} is available.`
            )
            return
        }

        setRequesting(true)

        try {
            await api.post(`/materials/${selected.id}/requests`, {
                requestedQty: qty,
                proposedTerms: requestTerms.trim() || null
            })
            showToast('Request sent to the supplier.', 'success')
            closeModal()
            fetchMaterials()
        } catch (err) {
            setRequestError(getErrorMessage(err, 'Unable to send the request.'))
        } finally {
            setRequesting(false)
        }
    }

    const submitFlag = async (event) => {
        event.preventDefault()
        setFlagError('')

        if (!flagReason.trim()) {
            setFlagError('Tell the verifier why this listing should be reviewed.')
            return
        }

        setFlagging(true)

        try {
            await api.post(`/materials/${selected.id}/flags`, {
                reason: flagReason.trim(),
                details: flagDetails.trim() || null
            })
            showToast('Listing reported. A verifier will review it.', 'success')
            closeModal()
            fetchMaterials()
        } catch (err) {
            setFlagError(getErrorMessage(err, 'Unable to report this listing.'))
        } finally {
            setFlagging(false)
        }
    }

    return (
        <Layout
            active="browse"
            title="Browse Materials"
            subtitle="Discover reusable offcuts, packaging, fixtures and equipment from local organisations."
            actions={
                <button className="btn btn-primary" onClick={() => navigate('/add-material')}>
                    + List Material
                </button>
            }
        >
            <section className="filters-card fade-in">
                <div className="filter-row">
                    <div className="search-input">
                        <span>🔍</span>
                        <input
                            type="text"
                            placeholder="Search materials, composition, category..."
                            value={filters.q}
                            onChange={(event) => updateFilter('q', event.target.value)}
                        />
                    </div>

                    <select
                        value={filters.sort}
                        onChange={(event) => updateFilter('sort', event.target.value)}
                        aria-label="Sort listings"
                    >
                        <option value="newest">Newest first</option>
                        <option value="oldest">Oldest first</option>
                        <option value="quantity">Most quantity</option>
                        <option value="relevance">Name (A–Z)</option>
                    </select>

                    <button type="button" className="btn btn-ghost" onClick={clearFilters}>
                        Clear filters
                    </button>
                </div>

                <div className="category-chips">
                    <button
                        type="button"
                        className={`chip ${filters.category === '' ? 'active' : ''}`}
                        onClick={() => updateFilter('category', '')}
                    >
                        All categories
                    </button>
                    {CATEGORIES.map((category) => (
                        <button
                            type="button"
                            key={category}
                            className={`chip ${filters.category === category ? 'active' : ''}`}
                            onClick={() => updateFilter('category', category)}
                        >
                            <span>{categoryIcon(category)}</span> {category}
                        </button>
                    ))}
                </div>

                <div className="filter-grid">
                    <label className="field compact">
                        <span>Condition</span>
                        <select
                            value={filters.condition}
                            onChange={(event) => updateFilter('condition', event.target.value)}
                        >
                            <option value="">Any condition</option>
                            {CONDITIONS.map((condition) => (
                                <option key={condition} value={condition}>{condition}</option>
                            ))}
                        </select>
                    </label>

                    <label className="field compact">
                        <span>Type</span>
                        <select
                            value={filters.type}
                            onChange={(event) => updateFilter('type', event.target.value)}
                        >
                            <option value="">Any type</option>
                            <option value="SELL">Sell</option>
                            <option value="DONATE">Donate</option>
                        </select>
                    </label>

                    <label className="field compact">
                        <span>Minimum quantity</span>
                        <input
                            type="number"
                            min="1"
                            placeholder="e.g. 10"
                            value={filters.minQuantity}
                            onChange={(event) => updateFilter('minQuantity', event.target.value)}
                        />
                    </label>

                    <label className="field compact">
                        <span>Location</span>
                        <input
                            type="text"
                            placeholder="Area or city"
                            value={filters.location}
                            onChange={(event) => updateFilter('location', event.target.value)}
                        />
                    </label>
                </div>
            </section>

            <div className="section-head">
                <h2>Available Materials</h2>
                {!loading && !error && (
                    <span className="pill-count">{data.totalElements} materials found</span>
                )}
            </div>

            {loading ? (
                <Spinner label="Loading materials..." />
            ) : error ? (
                <div className="alert alert-error">{error}</div>
            ) : data.content.length === 0 ? (
                <EmptyState
                    icon="🔍"
                    title="No materials found"
                    text="Try a different search word, category or filter."
                >
                    <button className="btn btn-primary" onClick={clearFilters}>
                        Clear all filters
                    </button>
                </EmptyState>
            ) : (
                <>
                    <div className="card-grid">
                        {data.content.map((material, index) => (
                            <article
                                key={material.id}
                                className="listing-card clickable fade-up"
                                style={{ animationDelay: `${Math.min(index, 8) * 60}ms` }}
                                onClick={() => openListing(material)}
                            >
                                <MaterialImage
                                    src={material.imageUrl}
                                    alt={material.name}
                                    className="listing-card-image"
                                />
                                <div className="listing-top">
                                    <span className="listing-icon">{categoryIcon(material.category)}</span>
                                    <span className={`type-badge ${material.type?.toLowerCase()}`}>
                                        {material.type === 'DONATE' ? 'FREE' : `₹${material.price}`}
                                    </span>
                                </div>

                                <h3>{material.name}</h3>
                                <p className="listing-desc">
                                    {material.description || 'No description provided.'}
                                </p>

                                <div className="meta-chips">
                                    <span className="meta-chip">{material.category}</span>
                                    <span className="meta-chip">{material.condition || 'N/A'}</span>
                                    <span className="meta-chip">
                                        {formatQty(material.availableQuantity, material.unit)} available
                                    </span>
                                </div>

                                <div className="listing-footer">
                                    <span>📍 {material.location || 'Location not set'}</span>
                                    <span>by {material.ownerName}</span>
                                </div>
                            </article>
                        ))}
                    </div>

                    <Pagination
                        page={data.number}
                        totalPages={data.totalPages}
                        onChange={setPage}
                    />
                </>
            )}

            {selected && (
                <Modal title={selected.name} onClose={closeModal}>
                    <div className="modal-listing-head">
                        <span className="listing-icon large">{categoryIcon(selected.category)}</span>
                        <div>
                            <div className="badge-row">
                                <span className={`type-badge ${selected.type?.toLowerCase()}`}>
                                    {selected.type === 'DONATE' ? 'FREE' : `₹${selected.price} / ${selected.unit}`}
                                </span>
                                <span className="meta-chip">{selected.condition}</span>
                            </div>
                            <p className="muted">
                                Listed by {selected.ownerName} · {selected.location || 'Location not set'}
                            </p>
                        </div>
                    </div>

                    <p className="modal-desc">
                        {selected.description || 'No description provided.'}
                    </p>

                    <div className="detail-grid">
                        <div><span>Category</span><strong>{selected.category}</strong></div>
                        <div><span>Condition</span><strong>{selected.condition || 'N/A'}</strong></div>
                        <div><span>Total quantity</span><strong>{formatQty(selected.quantity, selected.unit)}</strong></div>
                        <div><span>Available</span><strong>{formatQty(selected.availableQuantity, selected.unit)}</strong></div>
                        <div><span>Composition</span><strong>{selected.composition || 'N/A'}</strong></div>
                        <div><span>Dimensions</span><strong>{selected.dimensions || 'N/A'}</strong></div>
                        <div><span>Pickup window</span><strong>{selected.pickupWindow || 'Contact supplier'}</strong></div>
                        <div><span>Status</span><strong>{selected.status}</strong></div>
                    </div>

                    <MaterialImage
                        src={selected.imageUrl}
                        alt={selected.name}
                        className="modal-image"
                    />

                    {isOwnListing ? (
                        <div className="alert alert-info">
                            This is your listing. Manage it from My Listings.
                        </div>
                    ) : canRequest ? (
                        <>
                            <div className="toggle-row" style={{ marginBottom: '14px' }}>
                                <button
                                    type="button"
                                    className={`chip ${requestMode === 'single' ? 'active' : ''}`}
                                    onClick={() => setRequestMode('single')}
                                >
                                    Send to this supplier only
                                </button>
                                <button
                                    type="button"
                                    className={`chip ${requestMode === 'multiple' ? 'active' : ''}`}
                                    onClick={() => setRequestMode('multiple')}
                                >
                                    Send to multiple suppliers nearby
                                </button>
                            </div>

                            {requestMode === 'single' ? (
                                <form className="inline-form" onSubmit={submitRequest}>
                                    <h3>Request this material</h3>
                            <div className="inline-form-row">
                                <label className="field compact">
                                    <span>Quantity ({selected.unit})</span>
                                    <input
                                        type="number"
                                        min="1"
                                        max={selected.availableQuantity}
                                        value={requestQty}
                                        onChange={(event) => setRequestQty(event.target.value)}
                                        placeholder={`Max ${selected.availableQuantity}`}
                                    />
                                </label>
                                <label className="field compact grow">
                                    <span>Proposed terms (optional)</span>
                                    <input
                                        type="text"
                                        value={requestTerms}
                                        onChange={(event) => setRequestTerms(event.target.value)}
                                        placeholder="e.g. Pickup on Friday morning"
                                        maxLength={1000}
                                    />
                                </label>
                            </div>
                            {requestError && <div className="alert alert-error">{requestError}</div>}
                            <button className="btn btn-primary" disabled={requesting}>
                                {requesting ? 'Sending request...' : 'Send request'}
                            </button>
                        </form>
                                                ) : (
                                <div className="alert alert-info">
                                    This request will be sent to multiple nearby suppliers. Open the broadcast form to continue.
                                    <div className="inline-actions" style={{ marginTop: '10px' }}>
                                        <button
                                            type="button"
                                            className="btn btn-primary btn-sm"
                                            onClick={() => navigate('/broadcast', {
                                                state: {
                                                    materialName: selected.name,
                                                    category: selected.category,
                                                    unit: selected.unit,
                                                    location: selected.location || ''
                                                }
                                            })}
                                        >
                                            Open broadcast form
                                        </button>
                                    </div>
                                </div>
                            )}
                        </>
                    ) : (
                        <div className="alert alert-info">
                            This listing is not open for new requests right now.
                        </div>
                    )}

                    {!isOwnListing && (
                        <div className="flag-box">
                            {!showFlagForm ? (
                                <button
                                    type="button"
                                    className="link-btn"
                                    onClick={() => setShowFlagForm(true)}
                                >
                                    ⚑ Report this listing
                                </button>
                            ) : (
                                <form onSubmit={submitFlag}>
                                    <h3>Report questionable listing</h3>
                                    <label className="field">
                                        <span>Reason *</span>
                                        <select
                                            value={flagReason}
                                            onChange={(event) => setFlagReason(event.target.value)}
                                        >
                                            <option value="">Select a reason</option>
                                            <option value="Prohibited or unsafe material">Prohibited or unsafe material</option>
                                            <option value="Miscategorized listing">Miscategorized listing</option>
                                            <option value="Misleading quantity or condition">Misleading quantity or condition</option>
                                            <option value="Other concern">Other concern</option>
                                        </select>
                                    </label>
                                    <label className="field">
                                        <span>Details</span>
                                        <textarea
                                            rows={3}
                                            value={flagDetails}
                                            onChange={(event) => setFlagDetails(event.target.value)}
                                            placeholder="Give the verifier enough detail to review."
                                            maxLength={1000}
                                        />
                                    </label>
                                    {flagError && <div className="alert alert-error">{flagError}</div>}
                                    <div className="inline-actions">
                                        <button className="btn btn-danger btn-sm" disabled={flagging}>
                                            {flagging ? 'Reporting...' : 'Submit report'}
                                        </button>
                                        <button
                                            type="button"
                                            className="btn btn-ghost btn-sm"
                                            onClick={() => setShowFlagForm(false)}
                                        >
                                            Cancel
                                        </button>
                                    </div>
                                </form>
                            )}
                        </div>
                    )}
                </Modal>
            )}
        </Layout>
    )
}

export default BrowseMaterials
