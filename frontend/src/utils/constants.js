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

export const ISSUE_REPORT_STATUSES = ['OPEN', 'UNDER_REVIEW', 'RESOLVED', 'REJECTED']

export const ISSUE_TYPE_LABELS = {
    SHORT_QUANTITY: 'Short quantity received',
    POOR_QUALITY: 'Poor quality material',
    WRONG_MATERIAL: 'Wrong material delivered',
    NOT_DELIVERED: 'Material not delivered',
    NO_SHOW: 'Buyer did not pick up',
    BUYER_NO_PAYMENT_OR_NO_PICKUP: 'Buyer disputed falsely or did not pay',
    MISBEHAVIOUR: 'Misbehaviour',
    OTHER: 'Other'
}

export const BUYER_ISSUE_TYPES = [
    { value: 'SHORT_QUANTITY', label: 'Short quantity' },
    { value: 'POOR_QUALITY', label: 'Poor quality' },
    { value: 'WRONG_MATERIAL', label: 'Wrong material' },
    { value: 'NOT_DELIVERED', label: 'Not delivered' }
]

export const SUPPLIER_ISSUE_TYPES = [
    { value: 'NO_SHOW', label: 'Buyer did not pick up' },
    { value: 'BUYER_NO_PAYMENT_OR_NO_PICKUP', label: 'Buyer disputes falsely' },
    { value: 'MISBEHAVIOUR', label: 'Misbehaviour' },
    { value: 'OTHER', label: 'Other' }
]
