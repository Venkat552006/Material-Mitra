export const StatusBadge = ({ status }) => {
    const value = (status || 'UNKNOWN').toUpperCase()

    return (
        <span className={`status-badge status-${value.toLowerCase().replace(/_/g, '-')}`}>
            {value.replace(/_/g, ' ')}
        </span>
    )
}

export const Spinner = ({ label }) => (
    <div className="spinner-wrap">
        <span className="spinner" />
        {label && <span>{label}</span>}
    </div>
)

export const EmptyState = ({ icon = '📦', title, text, children }) => (
    <div className="empty-state">
        <span className="empty-icon">{icon}</span>
        <h3>{title}</h3>
        {text && <p>{text}</p>}
        {children && <div className="empty-actions">{children}</div>}
    </div>
)

export const Pagination = ({ page, totalPages, onChange }) => {
    if (totalPages <= 1) {
        return null
    }

    return (
        <div className="pagination">
            <button
                type="button"
                className="btn btn-ghost"
                disabled={page <= 0}
                onClick={() => onChange(page - 1)}
            >
                ← Previous
            </button>

            <span className="pagination-info">
                Page {page + 1} of {totalPages}
            </span>

            <button
                type="button"
                className="btn btn-ghost"
                disabled={page >= totalPages - 1}
                onClick={() => onChange(page + 1)}
            >
                Next →
            </button>
        </div>
    )
}

export const Modal = ({ title, onClose, children }) => (
    <div className="modal-backdrop" onClick={onClose}>
        <div
            className="modal-card"
            role="dialog"
            aria-modal="true"
            onClick={(event) => event.stopPropagation()}
        >
            <div className="modal-head">
                <h2>{title}</h2>
                <button type="button" className="icon-btn" onClick={onClose} aria-label="Close">
                    ✕
                </button>
            </div>
            <div className="modal-body">{children}</div>
        </div>
    </div>
)

export const formatDate = (value) => {
    if (!value) {
        return '—'
    }

    const date = new Date(value)

    if (Number.isNaN(date.getTime())) {
        return String(value)
    }

    return date.toLocaleString(undefined, {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    })
}

export const formatDateOnly = (value) => {
    if (!value) {
        return '—'
    }

    const date = new Date(value)

    if (Number.isNaN(date.getTime())) {
        return String(value)
    }

    return date.toLocaleDateString(undefined, {
        day: 'numeric',
        month: 'short',
        year: 'numeric'
    })
}

export const formatQty = (quantity, unit) => {
    if (quantity === null || quantity === undefined) {
        return '—'
    }

    return `${quantity} ${unit || 'units'}`.trim()
}

export const initials = (name) => {
    if (!name) {
        return 'U'
    }

    return name
        .trim()
        .split(/\s+/)
        .slice(0, 2)
        .map((part) => part[0]?.toUpperCase())
        .join('')
}
