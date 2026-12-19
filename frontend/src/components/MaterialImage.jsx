import { useEffect, useState } from 'react'

export const resolveImageUrl = (src) => {
    if (!src) return ''
    const trimmed = String(src).trim()
    if (!trimmed) return ''
    if (/^(https?:|data:|blob:)/i.test(trimmed)) return trimmed

    const apiBase = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'
    const origin = apiBase.replace(/\/api\/?$/i, '')

    if (trimmed.startsWith('/')) return `${origin}${trimmed}`
    return `${origin}/${trimmed}`
}

const MaterialImage = ({ src, alt = '', className = '' }) => {
    const [failed, setFailed] = useState(false)

    useEffect(() => {
        setFailed(false)
    }, [src])

    const resolved = resolveImageUrl(src)

    if (!resolved || failed) {
        return (
            <div className={`material-image-fallback ${className}`.trim()} role="img" aria-label={alt || 'No image available'}>
                <span className="material-image-fallback-icon" aria-hidden="true">📦</span>
            </div>
        )
    }

    return (
        <img
            className={`material-image ${className}`.trim()}
            src={resolved}
            alt={alt}
            loading="lazy"
            onError={() => setFailed(true)}
        />
    )
}

export default MaterialImage
