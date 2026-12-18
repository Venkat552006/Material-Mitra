export const CATEGORIES = [
    'WOOD', 'METAL', 'PLASTIC', 'TEXTILE', 'PACKAGING',
    'EQUIPMENT', 'FIXTURES', 'PAPER', 'GLASS', 'OTHER'
]

export const CONDITIONS = ['NEW', 'GOOD', 'FAIR', 'POOR', 'RECYCLED']

export const UNITS = [
    'kg', 'tonnes', 'pieces', 'units', 'metres', 'litres', 'boxes', 'rolls', 'pallets'
]

export const CATEGORY_ICONS = {
    WOOD: '🪵',
    METAL: '⚙️',
    PLASTIC: '♻️',
    TEXTILE: '🧵',
    PACKAGING: '📦',
    EQUIPMENT: '🛠️',
    FIXTURES: '🪑',
    PAPER: '📄',
    GLASS: '🫙',
    OTHER: '🧱'
}

export const categoryIcon = (category) =>
    CATEGORY_ICONS[(category || '').toUpperCase()] || '📦'

export const ROLE_LABELS = {
    SUPPLIER: 'Supplier',
    BUYER: 'Buyer / Reuse Partner',
    VERIFIER: 'Network Verifier'
}

export const REQUEST_STATUSES = ['PENDING', 'COUNTERED', 'ACCEPTED', 'REJECTED', 'CANCELLED']

export const EXCHANGE_STATUSES = ['SCHEDULED', 'HANDOVER_PENDING', 'COMPLETED', 'DISPUTED', 'CANCELLED']
