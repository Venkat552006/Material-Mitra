import { useEffect, useState } from 'react'
import { useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import api, { getErrorMessage } from '../../services/api'
import Layout from '../../components/Layout'
import { EmptyState, Modal, Spinner, StatusBadge, formatDateOnly, formatQty } from '../../components/ui'
import { CATEGORIES, CONDITIONS, categoryIcon } from '../../utils/constants'
import MaterialImage from '../../components/MaterialImage'
import '../../App.css'

const Broadcast = () => {
    const navigate = useNavigate()
    const location = useLocation()
    const { user } = useAuth()
    const { showToast } = useToast()

    const [form, setForm] = useState({
        materialName: location.state?.materialName || '',
        category: location.state?.category || 'WOOD',
        quantity: '',
        unit: location.state?.unit || 'kg',
        conditionGrade: '',
        location: location.state?.location || '',
        areaFilter: '',
        neededBy: '',
        note: ''
    })

    const [preview, setPreview] = useState([])
    const [selectedIds, setSelectedIds] = useState(new Set())
    const [previewing, setPreviewing] = useState(false)
    const [sending, setSending] = useState(false)
    const [error, setError] = useState('')
    const [showPreview, setShowPreview] = useState(false)

    const update = (event) => {
        const { name, value } = event.target
        setForm((prev) => ({ ...prev, [name]: value }))
    }

    const loadPreview = async () => {
        setError('')

        if (!form.category) {
            setError('Choose a category first.')
            return
        }

        if (!form.location.trim()) {
            setError('Enter a location to preview matching suppliers.')
            return
        }

        setPreviewing(true)

        try {
            const response = await api.get('/broadcasts/suppliers-preview', {
                params: {
                    category: form.category,
                    location: form.location.trim(),
                    area: form.areaFilter.trim() || undefined
                }
            })
            const suppliers = response.data || []
            setPreview(suppliers)
            setSelectedIds(new Set(suppliers.map((item) => item.supplierId)))
            setShowPreview(true)

            if (suppliers.length === 0) {
                setError('No suppliers match this category and location.')
            }
        } catch (err) {
            setError(getErrorMessage(err, 'Unable to preview suppliers.'))
        } finally {
            setPreviewing(false)
        }
    }

    const toggleSupplier = (id) => {
        setSelectedIds((prev) => {
            const next = new Set(prev)
            if (next.has(id)) {
                next.delete(id)
            } else {
                next.add(id)
            }
            return next
        })
    }

    const submit = async (event) => {
        event.preventDefault()
        setError('')

        if (!form.materialName.trim()) {
            setError('Material name is required.')
            return
        }

        const qty = Number(form.quantity)

        if (!qty || qty <= 0) {
            setError('Enter a positive quantity.')
            return
        }

        if (!form.location.trim()) {
            setError('Location is required.')
            return
        }

        if (!showPreview) {
            setError('Preview matching suppliers before sending.')
            return
        }

        if (selectedIds.size === 0) {
            setError('Select at least one supplier.')
            return
        }

        setSending(true)

        try {
            await api.post('/broadcasts', {
                materialName: form.materialName.trim(),
                category: form.category,
                quantity: qty,
                unit: form.unit.trim(),
                conditionGrade: form.conditionGrade || null,
                location: form.location.trim(),
                areaFilter: form.areaFilter.trim() || null,
                neededBy: form.neededBy || null,
                note: form.note.trim() || null,
                supplierIds: Array.from(selectedIds)
            })
            showToast('Broadcast request sent to suppliers.', 'success')
            navigate('/broadcast/mine')
        } catch (err) {
            setError(getErrorMessage(err, 'Unable to send the broadcast request.'))
        } finally {
            setSending(false)
        }
    }

    const role = (user?.role || 'SUPPLIER').toUpperCase()

    return (
        <Layout
            active="broadcast"
            title="Broadcast request"
            subtitle="Ask multiple nearby suppliers for a material at once."
        >
            {role !== 'BUYER' ? (
                <div className="card notice-card">
                    <h3>Buyer role required</h3>
                    <p>Only buyer accounts can send broadcast requests.</p>
                </div>
            ) : (
                <form className="card form-card material-form" onSubmit={submit} noValidate>
                    {error && <div className="alert alert-error">{error}</div>}

                    <div className="form-grid">
                        <label className="field span-2">
                            <span>Material name *</span>
                            <input
                                type="text"
                                name="materialName"
                                value={form.materialName}
                                onChange={update}
                                placeholder="e.g. Clean cardboard offcuts"
                                maxLength={120}
                            />
                        </label>

                        <label className="field">
                            <span>Category *</span>
                            <select name="category" value={form.category} onChange={update}>
                                {CATEGORIES.map((category) => (
                                    <option key={category} value={category}>{category}</option>
                                ))}
                            </select>
                        </label>

                        <label className="field">
                            <span>Condition (optional)</span>
                            <select name="conditionGrade" value={form.conditionGrade} onChange={update}>
                                <option value="">Any condition</option>
                                {CONDITIONS.map((condition) => (
                                    <option key={condition} value={condition}>{condition}</option>
                                ))}
                            </select>
                        </label>

                        <label className="field">
                            <span>Quantity *</span>
                            <input
                                type="number"
                                name="quantity"
                                min="1"
                                step="1"
                                value={form.quantity}
                                onChange={update}
                                placeholder="e.g. 50"
                            />
                        </label>

                        <label className="field">
                            <span>Unit *</span>
                            <input
                                type="text"
                                name="unit"
                                value={form.unit}
                                onChange={update}
                                placeholder="kg, pieces, boxes..."
                                maxLength={30}
                            />
                        </label>

                        <label className="field">
                            <span>Location (city / area / pincode) *</span>
                            <input
                                type="text"
                                name="location"
                                value={form.location}
                                onChange={update}
                                placeholder="e.g. Vijayawada, Auto Nagar"
                                maxLength={200}
                            />
                        </label>

                        <label className="field">
                            <span>Area / radius filter (optional)</span>
                            <input
                                type="text"
                                name="areaFilter"
                                value={form.areaFilter}
                                onChange={update}
                                placeholder="e.g. 500008"
                                maxLength={200}
                            />
                        </label>

                        <label className="field">
                            <span>Needed by (optional)</span>
                            <input
                                type="date"
                                name="neededBy"
                                value={form.neededBy}
                                onChange={update}
                            />
                        </label>

                        <label className="field span-2">
                            <span>Note (optional)</span>
                            <textarea
                                name="note"
                                value={form.note}
                                onChange={update}
                                rows={3}
                                placeholder="Tell suppliers what you need."
                                maxLength={1000}
                            />
                        </label>
                    </div>

                    <div className="inline-actions" style={{ marginTop: '14px' }}>
                        <button
                            type="button"
                            className="btn btn-ghost"
                            onClick={loadPreview}
                            disabled={previewing}
                        >
                            {previewing ? 'Loading...' : 'Preview matching suppliers'}
                        </button>
                        <button
                            type="submit"
                            className="btn btn-primary"
                            disabled={sending || !showPreview}
                        >
                            {sending ? 'Sending...' : 'Send request'}
                        </button>
                    </div>

                    {showPreview && (
                        <div style={{ marginTop: '18px' }}>
                            <h3 style={{ marginBottom: '10px' }}>Matching suppliers</h3>
                            {preview.length === 0 ? (
                                <EmptyState
                                    icon="📡"
                                    title="No suppliers found"
                                    text="Try a different location or category."
                                />
                            ) : (
                                <div className="stack">
                                    {preview.map((supplier) => (
                                        <label
                                            key={supplier.supplierId}
                                            className="order-card"
                                            style={{ display: 'flex', gap: '12px', alignItems: 'center', cursor: 'pointer' }}
                                        >
                                            <input
                                                type="checkbox"
                                                checked={selectedIds.has(supplier.supplierId)}
                                                onChange={() => toggleSupplier(supplier.supplierId)}
                                            />
                                            <div style={{ flex: 1 }}>
                                                <strong>{supplier.supplierName}</strong>
                                                {supplier.businessName && <small style={{ display: 'block', color: 'var(--muted)' }}>{supplier.businessName}</small>}
                                                <small style={{ display: 'block', color: 'var(--muted)' }}>
                                                    {supplier.location || 'Location not set'} · {supplier.activeListingCount} matching listings
                                                </small>
                                            </div>
                                        </label>
                                    ))}
                                </div>
                            )}
                        </div>
                    )}
                </form>
            )}
        </Layout>
    )
}

export default Broadcast
