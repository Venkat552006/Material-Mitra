import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useToast } from '../../context/ToastContext'
import api, { getErrorMessage } from '../../services/api'
import Layout from '../../components/Layout'
import { EmptyState, Spinner, StatusBadge, formatDateOnly, formatQty } from '../../components/ui'
import MaterialImage from '../../components/MaterialImage'
import { categoryIcon } from '../../utils/constants'
import '../../App.css'

const MyListings = () => {
    const navigate = useNavigate()
    const { showToast } = useToast()

    const [materials, setMaterials] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [busyId, setBusyId] = useState(null)

    const fetchMyListings = async () => {
        try {
            setLoading(true)
            setError('')
            const response = await api.get('/materials/my-listings')
            setMaterials(response.data)
        } catch (err) {
            setError(getErrorMessage(err, 'Unable to load your listings.'))
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        fetchMyListings()
    }, [])

    const handleDelete = async (material) => {
        const confirmed = window.confirm(
            `Delete "${material.name}"? If it has exchange history, it will be removed from the marketplace instead.`
        )

        if (!confirmed) {
            return
        }

        setBusyId(material.id)

        try {
            const response = await api.delete(`/materials/${material.id}`)
            showToast(response.data?.message || 'Listing deleted.', 'success')
            await fetchMyListings()
        } catch (err) {
            showToast(getErrorMessage(err, 'Unable to delete the listing.'), 'error')
        } finally {
            setBusyId(null)
        }
    }

    return (
        <Layout
            active="listings"
            title="My Listings"
            subtitle="Manage your materials, availability and listing status."
            actions={
                <button className="btn btn-primary" onClick={() => navigate('/add-material')}>
                    + Add Listing
                </button>
            }
        >
            {loading ? (
                <Spinner label="Loading your listings..." />
            ) : error ? (
                <div className="alert alert-error">{error}</div>
            ) : materials.length === 0 ? (
                <EmptyState
                    icon="📋"
                    title="You have not added any materials yet"
                    text="Create your first listing to start receiving requests from reuse partners."
                >
                    <button className="btn btn-primary" onClick={() => navigate('/add-material')}>
                        + Add Listing
                    </button>
                </EmptyState>
            ) : (
                <>
                    <div className="section-head">
                        <h2>Your Materials</h2>
                        <span className="pill-count">{materials.length} listings</span>
                    </div>

                    <div className="card-grid">
                        {materials.map((material, index) => (
                            <article
                                className="listing-card fade-up"
                                key={material.id}
                                style={{ animationDelay: `${Math.min(index, 8) * 60}ms` }}
                            >
                                <MaterialImage
                                    src={material.imageUrl}
                                    alt={material.name}
                                    className="listing-card-image"
                                />
                                <div className="listing-top">
                                    <span className="listing-icon">{categoryIcon(material.category)}</span>
                                    <div className="badge-row">
                                        <StatusBadge status={material.status} />
                                        <span className={`type-badge ${material.type?.toLowerCase()}`}>
                                            {material.type === 'DONATE' ? 'FREE' : 'SELL'}
                                        </span>
                                    </div>
                                </div>

                                <h3>{material.name}</h3>
                                <p className="listing-desc">{material.description || 'No description provided.'}</p>

                                <div className="detail-grid">
                                    <div><span>Category</span><strong>{material.category}</strong></div>
                                    <div><span>Condition</span><strong>{material.condition || 'N/A'}</strong></div>
                                    <div><span>Total qty</span><strong>{formatQty(material.quantity, material.unit)}</strong></div>
                                    <div><span>Available</span><strong>{formatQty(material.availableQuantity, material.unit)}</strong></div>
                                    <div><span>Reserved</span><strong>{formatQty(material.reservedQuantity, material.unit)}</strong></div>
                                    <div>
                                        <span>Price</span>
                                        <strong>{material.type === 'DONATE' ? 'Free' : `₹${material.price}`}</strong>
                                    </div>
                                    <div><span>Location</span><strong>{material.location || 'N/A'}</strong></div>
                                    <div><span>Listed on</span><strong>{formatDateOnly(material.createdAt)}</strong></div>
                                </div>

                                <div className="listing-actions">
                                    <button
                                        className="btn btn-primary btn-sm"
                                        onClick={() => navigate(`/edit-material/${material.id}`)}
                                        disabled={material.status === 'REMOVED' || material.status === 'FLAGGED'}
                                    >
                                        Edit Listing
                                    </button>
                                    <button
                                        className="btn btn-danger btn-sm"
                                        onClick={() => handleDelete(material)}
                                        disabled={busyId === material.id || material.status === 'REMOVED'}
                                    >
                                        {busyId === material.id ? 'Working...' : 'Delete'}
                                    </button>
                                </div>
                            </article>
                        ))}
                    </div>
                </>
            )}
        </Layout>
    )
}

export default MyListings
