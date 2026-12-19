import { useState } from 'react'
import { CATEGORIES, CONDITIONS, UNITS } from '../utils/constants'
import MaterialImage from './MaterialImage'
import api, { getErrorMessage } from '../services/api'

const FieldError = ({ message }) => (
    message ? <small className="field-error">{message}</small> : null
)

const MaterialForm = ({ initial, onSubmit, submitLabel = 'Save listing', loading = false, error = '' }) => {
    const [form, setForm] = useState({
        name: initial?.name || '',
        description: initial?.description || '',
        category: initial?.category || 'WOOD',
        type: initial?.type || 'SELL',
        price: initial?.price ? String(initial.price) : '',
        quantity: initial?.quantity ? String(initial.quantity) : '',
        unit: initial?.unit || 'kg',
        condition: initial?.condition || 'GOOD',
        composition: initial?.composition || '',
        dimensions: initial?.dimensions || '',
        pickupWindow: initial?.pickupWindow || '',
        location: initial?.location || '',
        imageUrl: initial?.imageUrl || ''
    })
    const [errors, setErrors] = useState({})
    const [uploading, setUploading] = useState(false)
    const [uploadError, setUploadError] = useState('')

    const handleFileUpload = async (event) => {
        const file = event.target.files?.[0]
        event.target.value = ''

        if (!file) {
            return
        }

        if (file.size > 5 * 1024 * 1024) {
            setUploadError('Image must be 5 MB or smaller.')
            return
        }

        const allowed = ['image/jpeg', 'image/png', 'image/webp']

        if (!allowed.includes(file.type)) {
            setUploadError('Only JPG, PNG or WEBP images are allowed.')
            return
        }

        setUploadError('')
        setUploading(true)

        try {
            const formData = new FormData()
            formData.append('file', file)
            const response = await api.post('/uploads/images', formData)
            setForm((prev) => ({ ...prev, imageUrl: response.data?.url || response.data?.imageUrl || '' }))
            setErrors((prev) => ({ ...prev, imageUrl: '' }))
        } catch (err) {
            setUploadError(getErrorMessage(err, 'Unable to upload the image.'))
        } finally {
            setUploading(false)
        }
    }

    const update = (event) => {
        const { name, value } = event.target
        setForm((prev) => ({ ...prev, [name]: value }))
        setErrors((prev) => ({ ...prev, [name]: '' }))
    }

    const validate = () => {
        const next = {}

        if (!form.name.trim()) next.name = 'Material name is required.'
        if (!form.quantity || Number(form.quantity) <= 0) next.quantity = 'Enter a positive quantity.'
        if (!form.unit.trim()) next.unit = 'Unit is required.'
        if (!form.condition) next.condition = 'Condition grade is required.'
        if (form.type === 'SELL' && (!form.price || Number(form.price) <= 0)) {
            next.price = 'Enter a price greater than zero.'
        }
        if (form.imageUrl && !/^(https?:\/\/|\/uploads\/)/i.test(form.imageUrl.trim())) {
            next.imageUrl = 'Image URL must start with http://, https:// or /uploads/'
        }

        setErrors(next)
        return Object.keys(next).length === 0
    }

    const handleSubmit = (event) => {
        event.preventDefault()

        if (!validate()) {
            return
        }

        onSubmit({
            name: form.name.trim(),
            description: form.description.trim() || null,
            category: form.category,
            type: form.type,
            price: form.type === 'DONATE' ? 0 : Number(form.price),
            quantity: Number(form.quantity),
            unit: form.unit.trim(),
            condition: form.condition,
            composition: form.composition.trim() || null,
            dimensions: form.dimensions.trim() || null,
            pickupWindow: form.pickupWindow.trim() || null,
            location: form.location.trim() || null,
            imageUrl: form.imageUrl.trim() || null
        })
    }

    return (
        <form className="card form-card material-form" onSubmit={handleSubmit} noValidate>
            {error && <div className="alert alert-error">{error}</div>}

            <div className="form-grid">
                <label className="field span-2">
                    <span>Material name *</span>
                    <input
                        type="text"
                        name="name"
                        value={form.name}
                        onChange={update}
                        placeholder="e.g. Clean cardboard offcuts"
                        maxLength={120}
                    />
                    <FieldError message={errors.name} />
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
                    <span>Listing type *</span>
                    <select name="type" value={form.type} onChange={update}>
                        <option value="SELL">Sell</option>
                        <option value="DONATE">Donate (free)</option>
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
                    <FieldError message={errors.quantity} />
                </label>

                <label className="field">
                    <span>Unit *</span>
                    <input
                        type="text"
                        name="unit"
                        list="unit-options"
                        value={form.unit}
                        onChange={update}
                        placeholder="kg, pieces, boxes..."
                        maxLength={30}
                    />
                    <datalist id="unit-options">
                        {UNITS.map((unit) => (
                            <option key={unit} value={unit} />
                        ))}
                    </datalist>
                    <FieldError message={errors.unit} />
                </label>

                <label className="field">
                    <span>Condition grade *</span>
                    <select name="condition" value={form.condition} onChange={update}>
                        {CONDITIONS.map((condition) => (
                            <option key={condition} value={condition}>{condition}</option>
                        ))}
                    </select>
                    <FieldError message={errors.condition} />
                </label>

                {form.type === 'SELL' && (
                    <label className="field">
                        <span>Price (₹) *</span>
                        <input
                            type="number"
                            name="price"
                            min="1"
                            step="0.01"
                            value={form.price}
                            onChange={update}
                            placeholder="Price per unit"
                        />
                        <FieldError message={errors.price} />
                    </label>
                )}

                <label className="field">
                    <span>Composition</span>
                    <input
                        type="text"
                        name="composition"
                        value={form.composition}
                        onChange={update}
                        placeholder="e.g. 80% cotton, 20% polyester"
                        maxLength={300}
                    />
                </label>

                <label className="field">
                    <span>Dimensions</span>
                    <input
                        type="text"
                        name="dimensions"
                        value={form.dimensions}
                        onChange={update}
                        placeholder="e.g. 120cm x 80cm sheets"
                        maxLength={120}
                    />
                </label>

                <label className="field">
                    <span>Location / area</span>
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
                    <span>Pickup window</span>
                    <input
                        type="text"
                        name="pickupWindow"
                        value={form.pickupWindow}
                        onChange={update}
                        placeholder="e.g. Mon–Sat, 9:00–18:00"
                        maxLength={120}
                    />
                </label>

                <label className="field span-2">
                    <span>Image URL (optional)</span>
                    <input
                        type="url"
                        name="imageUrl"
                        value={form.imageUrl}
                        onChange={update}
                        placeholder="https://example.com/photo.jpg"
                        maxLength={1000}
                    />
                    <FieldError message={errors.imageUrl} />
                </label>

                <label className="field span-2">
                    <span>Upload an image (optional, max 5 MB)</span>
                    <input
                        type="file"
                        accept="image/jpeg,image/png,image/webp"
                        onChange={handleFileUpload}
                        disabled={uploading}
                    />
                    {uploading && <small className="field-hint">Uploading...</small>}
                    {uploadError && <small className="field-error">{uploadError}</small>}
                    {form.imageUrl && (
                        <button
                            type="button"
                            className="btn btn-ghost btn-sm"
                            style={{ marginTop: '8px', alignSelf: 'flex-start' }}
                            onClick={() => setForm((prev) => ({ ...prev, imageUrl: '' }))}
                        >
                            Remove image
                        </button>
                    )}
                </label>

                <div className="field span-2">
                    <span>Image preview</span>
                    <MaterialImage src={form.imageUrl} alt="Listing image" className="upload-preview" />
                </div>

                <label className="field span-2">
                    <span>Description</span>
                    <textarea
                        name="description"
                        value={form.description}
                        onChange={update}
                        rows={4}
                        placeholder="Describe the material, packaging and pickup conditions."
                        maxLength={1000}
                    />
                </label>
            </div>

            <div className="form-actions">
                <button type="submit" className="btn btn-primary" disabled={loading}>
                    {loading ? 'Saving...' : submitLabel}
                </button>
            </div>
        </form>
    )
}

export default MaterialForm
