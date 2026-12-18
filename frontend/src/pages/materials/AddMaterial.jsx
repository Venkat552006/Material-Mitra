import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import api, { getErrorMessage } from '../../services/api'
import Layout from '../../components/Layout'
import MaterialForm from '../../components/MaterialForm'
import '../../App.css'

const AddMaterial = () => {
    const navigate = useNavigate()
    const { user } = useAuth()
    const { showToast } = useToast()

    const [loading, setLoading] = useState(false)
    const [error, setError] = useState('')

    const role = (user?.role || 'SUPPLIER').toUpperCase()

    const handleSubmit = async (payload) => {
        setError('')
        setLoading(true)

        try {
            await api.post('/materials', payload)
            showToast('Listing published successfully.', 'success')
            navigate('/my-listings')
        } catch (err) {
            setError(getErrorMessage(err, 'Unable to add the listing. Please try again.'))
        } finally {
            setLoading(false)
        }
    }

    return (
        <Layout
            active="add"
            title="Add Material Listing"
            subtitle="Create a structured listing with quantity, condition grade and pickup terms."
        >
            {role !== 'SUPPLIER' ? (
                <div className="card notice-card">
                    <h3>Supplier role required</h3>
                    <p>
                        Only supplier accounts can create listings. You can switch your role in
                        My Profile if you want to list materials.
                    </p>
                    <button className="btn btn-primary" onClick={() => navigate('/profile')}>
                        Go to My Profile
                    </button>
                </div>
            ) : (
                <div className="fade-in">
                    <MaterialForm
                        onSubmit={handleSubmit}
                        submitLabel="Publish listing"
                        loading={loading}
                        error={error}
                    />
                </div>
            )}
        </Layout>
    )
}

export default AddMaterial
