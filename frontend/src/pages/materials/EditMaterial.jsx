import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useToast } from '../../context/ToastContext'
import api, { getErrorMessage } from '../../services/api'
import Layout from '../../components/Layout'
import MaterialForm from '../../components/MaterialForm'
import { Spinner } from '../../components/ui'
import '../../App.css'

const EditMaterial = () => {
    const { id } = useParams()
    const navigate = useNavigate()
    const { showToast } = useToast()

    const [material, setMaterial] = useState(null)
    const [loading, setLoading] = useState(true)
    const [saving, setSaving] = useState(false)
    const [error, setError] = useState('')
    const [loadError, setLoadError] = useState('')

    useEffect(() => {
        const fetchMaterial = async () => {
            try {
                const response = await api.get(`/materials/${id}`)
                setMaterial(response.data)
            } catch (err) {
                setLoadError(getErrorMessage(err, 'Unable to load this listing.'))
            } finally {
                setLoading(false)
            }
        }

        fetchMaterial()
    }, [id])

    const handleSubmit = async (payload) => {
        setError('')
        setSaving(true)

        try {
            await api.put(`/materials/${id}`, payload)
            showToast('Listing updated successfully.', 'success')
            navigate('/my-listings')
        } catch (err) {
            setError(getErrorMessage(err, 'Unable to update the listing.'))
        } finally {
            setSaving(false)
        }
    }

    return (
        <Layout
            active="listings"
            title="Edit Listing"
            subtitle="Update material details. Accepted requests lock the agreed quantity."
            actions={
                <button className="btn btn-ghost" onClick={() => navigate('/my-listings')}>
                    ← Back
                </button>
            }
        >
            {loading ? (
                <Spinner label="Loading listing..." />
            ) : loadError ? (
                <div className="alert alert-error">{loadError}</div>
            ) : material ? (
                <div className="fade-in">
                    {material.reservedQuantity > 0 && (
                        <div className="alert alert-info">
                            {material.reservedQuantity} {material.unit} is locked by accepted
                            requests. Quantity cannot be changed while it is reserved.
                        </div>
                    )}
                    <MaterialForm
                        key={material.id}
                        initial={material}
                        onSubmit={handleSubmit}
                        submitLabel="Save changes"
                        loading={saving}
                        error={error}
                    />
                </div>
            ) : null}
        </Layout>
    )
}

export default EditMaterial
