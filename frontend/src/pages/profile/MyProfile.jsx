import { useEffect, useState } from 'react'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import api, { getErrorMessage } from '../../services/api'
import Layout from '../../components/Layout'
import { Spinner, StatusBadge, formatDateOnly, initials } from '../../components/ui'
import { ROLE_LABELS } from '../../utils/constants'
import '../../App.css'

const MyProfile = () => {
    const { user, updateUser } = useAuth()
    const { showToast } = useToast()

    const [profile, setProfile] = useState(null)
    const [form, setForm] = useState({
        name: '',
        role: 'SUPPLIER',
        organizationName: '',
        businessType: '',
        serviceArea: '',
        contactPhone: ''
    })
    const [loading, setLoading] = useState(true)
    const [saving, setSaving] = useState(false)
    const [error, setError] = useState('')

    useEffect(() => {
        const fetchProfile = async () => {
            try {
                const response = await api.get('/profile')
                const data = response.data
                setProfile(data)
                setForm({
                    name: data.name || '',
                    role: data.role || 'SUPPLIER',
                    organizationName: data.organizationName || '',
                    businessType: data.businessType || '',
                    serviceArea: data.serviceArea || '',
                    contactPhone: data.contactPhone || ''
                })
            } catch (err) {
                setError(getErrorMessage(err, 'Unable to load your profile.'))
            } finally {
                setLoading(false)
            }
        }

        fetchProfile()
    }, [])

    const update = (event) => {
        const { name, value } = event.target
        setForm((prev) => ({ ...prev, [name]: value }))
    }

    const handleSubmit = async (event) => {
        event.preventDefault()
        setError('')

        if (!form.name.trim()) {
            setError('Name is required.')
            return
        }

        setSaving(true)

        try {
            const payload = {
                name: form.name.trim(),
                organizationName: form.organizationName.trim() || null,
                businessType: form.businessType.trim() || null,
                serviceArea: form.serviceArea.trim() || null,
                contactPhone: form.contactPhone.trim() || null
            }

            if (profile?.role !== 'VERIFIER') {
                payload.role = form.role
            }

            const response = await api.put('/profile', payload)
            setProfile(response.data)
            updateUser({
                name: response.data.name,
                role: response.data.role,
                email: response.data.email
            })
            showToast('Profile updated successfully.', 'success')
        } catch (err) {
            setError(getErrorMessage(err, 'Unable to update your profile.'))
        } finally {
            setSaving(false)
        }
    }

    const role = profile?.role || user?.role || 'SUPPLIER'
    const isVerifier = role === 'VERIFIER'

    return (
        <Layout
            active="profile"
            title="My Profile"
            subtitle="Manage your account and business profile."
        >
            {loading ? (
                <Spinner label="Loading profile..." />
            ) : !profile ? (
                <div className="alert alert-error">{error || 'Profile could not be loaded.'}</div>
            ) : (
                <div className="profile-layout">
                    <aside className="card profile-card fade-in">
                        <div className="profile-avatar">{initials(profile.name)}</div>
                        <h2>{profile.name}</h2>
                        <p className="muted">{profile.email}</p>
                        <div className="profile-tags">
                            <span className="role-chip">{ROLE_LABELS[role] || role}</span>
                            <StatusBadge status={profile.verificationStatus || 'PENDING'} />
                        </div>
                        <div className="profile-meta">
                            <div>
                                <span>Member since</span>
                                <strong>{formatDateOnly(profile.joinedAt)}</strong>
                            </div>
                            {profile.organizationName && (
                                <div>
                                    <span>Organisation</span>
                                    <strong>{profile.organizationName}</strong>
                                </div>
                            )}
                            {profile.serviceArea && (
                                <div>
                                    <span>Service area</span>
                                    <strong>{profile.serviceArea}</strong>
                                </div>
                            )}
                        </div>
                    </aside>

                    <form className="card form-card fade-in" onSubmit={handleSubmit}>
                        <h2>Account details</h2>

                        {error && <div className="alert alert-error">{error}</div>}

                        <div className="form-grid">
                            <label className="field">
                                <span>Full name *</span>
                                <input
                                    type="text"
                                    name="name"
                                    value={form.name}
                                    onChange={update}
                                    maxLength={100}
                                    required
                                />
                            </label>

                            <label className="field">
                                <span>Email</span>
                                <input type="email" value={profile.email} disabled />
                            </label>

                            <label className="field">
                                <span>Role</span>
                                {isVerifier ? (
                                    <input type="text" value="VERIFIER (fixed)" disabled />
                                ) : (
                                    <select name="role" value={form.role} onChange={update}>
                                        <option value="SUPPLIER">Supplier</option>
                                        <option value="BUYER">Buyer / Reuse Partner</option>
                                    </select>
                                )}
                                <small className="field-hint">
                                    {isVerifier
                                        ? 'Verifier accounts are managed by the network.'
                                        : 'Switch between supplier and buyer at any time.'}
                                </small>
                            </label>

                            <label className="field">
                                <span>Organisation name</span>
                                <input
                                    type="text"
                                    name="organizationName"
                                    value={form.organizationName}
                                    onChange={update}
                                    placeholder="e.g. Green Works Pvt Ltd"
                                    maxLength={150}
                                />
                            </label>

                            <label className="field">
                                <span>Business type</span>
                                <input
                                    type="text"
                                    name="businessType"
                                    value={form.businessType}
                                    onChange={update}
                                    placeholder="e.g. Small manufacturer, repair shop"
                                    maxLength={100}
                                />
                            </label>

                            <label className="field">
                                <span>Service area</span>
                                <input
                                    type="text"
                                    name="serviceArea"
                                    value={form.serviceArea}
                                    onChange={update}
                                    placeholder="e.g. Vijayawada and nearby areas"
                                    maxLength={150}
                                />
                            </label>

                            <label className="field">
                                <span>Contact phone</span>
                                <input
                                    type="text"
                                    name="contactPhone"
                                    value={form.contactPhone}
                                    onChange={update}
                                    placeholder="+91 ..."
                                    maxLength={30}
                                />
                            </label>
                        </div>

                        <div className="form-actions">
                            <button type="submit" className="btn btn-primary" disabled={saving}>
                                {saving ? 'Saving...' : 'Save profile'}
                            </button>
                        </div>
                    </form>
                </div>
            )}
        </Layout>
    )
}

export default MyProfile
