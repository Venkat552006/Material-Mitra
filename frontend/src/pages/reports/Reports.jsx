import { useEffect, useState } from 'react'
import { useToast } from '../../context/ToastContext'
import api, { getErrorMessage } from '../../services/api'
import Layout from '../../components/Layout'
import { Spinner } from '../../components/ui'
import { CATEGORIES } from '../../utils/constants'
import '../../App.css'

const STATUS_LABELS = {
    ACTIVE: 'Active',
    RESERVED: 'Reserved',
    FLAGGED: 'Flagged',
    REMOVED: 'Removed',
    PENDING: 'Pending',
    COUNTERED: 'Countered',
    ACCEPTED: 'Accepted',
    REJECTED: 'Rejected',
    CANCELLED: 'Cancelled',
    SCHEDULED: 'Scheduled',
    HANDOVER_PENDING: 'Handover pending',
    COMPLETED: 'Completed',
    DISPUTED: 'Disputed'
}

const downloadBlob = (blob, filename) => {
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = filename
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
}

const ReportBar = ({ row, max }) => {
    const safeMax = Math.max(max, 1)
    const bars = [
        { key: 'listedQty', label: 'Listed', value: row.listedQty, tone: 'listed' },
        { key: 'requestedQty', label: 'Requested', value: row.requestedQty, tone: 'requested' },
        { key: 'acceptedQty', label: 'Accepted', value: row.acceptedQty, tone: 'accepted' },
        { key: 'exchangedQty', label: 'Exchanged', value: row.exchangedQty, tone: 'exchanged' },
        { key: 'verifiedQty', label: 'Verified', value: row.verifiedQty, tone: 'verified' }
    ]

    return (
        <div className="report-row">
            <div className="report-row-head">
                <strong>{row.category}</strong>
                <span>{row.listings} listings · {row.requests} requests</span>
            </div>
            <div className="report-bars">
                {bars.map((bar) => (
                    <div className="report-bar-line" key={bar.key}>
                        <span className="report-bar-label">{bar.label}</span>
                        <div className="report-bar-track">
                            <div
                                className={`report-bar-fill tone-${bar.tone}`}
                                style={{ width: `${Math.min(100, (bar.value / safeMax) * 100)}%` }}
                            />
                        </div>
                        <span className="report-bar-value">{bar.value}</span>
                    </div>
                ))}
            </div>
        </div>
    )
}

const Reports = () => {
    const { showToast } = useToast()

    const [filters, setFilters] = useState({ from: '', to: '', category: '' })
    const [report, setReport] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [downloading, setDownloading] = useState('')

    const fetchReport = async () => {
        try {
            setLoading(true)
            setError('')

            const params = {}
            if (filters.from) params.from = filters.from
            if (filters.to) params.to = filters.to
            if (filters.category) params.category = filters.category

            const response = await api.get('/reports/circularity', { params })
            setReport(response.data)
        } catch (err) {
            setError(getErrorMessage(err, 'Unable to load the circularity report.'))
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        fetchReport()
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [filters.from, filters.to, filters.category])

    const download = async (path, filename) => {
        setDownloading(path)

        try {
            const params = {}
            if (filters.from) params.from = filters.from
            if (filters.to) params.to = filters.to
            if (filters.category) params.category = filters.category

            const response = await api.get(path, { params, responseType: 'blob' })
            downloadBlob(new Blob([response.data], { type: 'text/csv' }), filename)
            showToast('CSV export downloaded.', 'success')
        } catch (err) {
            showToast(getErrorMessage(err, 'Unable to export the CSV.'), 'error')
        } finally {
            setDownloading('')
        }
    }

    const totals = report?.totals || {}
    const byCategory = report?.byCategory || []
    const maxCategoryValue = Math.max(
        1,
        ...byCategory.map((row) =>
            Math.max(row.listedQty, row.requestedQty, row.acceptedQty, row.exchangedQty, row.verifiedQty)
        )
    )

    const statusGroups = [
        { title: 'Listing status', data: report?.listingStatusCounts || {} },
        { title: 'Request status', data: report?.requestStatusCounts || {} },
        { title: 'Exchange status', data: report?.exchangeStatusCounts || {} }
    ]

    return (
        <Layout
            active="reports"
            title="Circularity Reports"
            subtitle="Report actual platform records by date, status and material category."
            actions={
                <div className="inline-actions">
                    <button
                        className="btn btn-ghost"
                        disabled={downloading === '/reports/circularity.csv'}
                        onClick={() => download('/reports/circularity.csv', 'circularity-report.csv')}
                    >
                        ⬇ Category CSV
                    </button>
                    <button
                        className="btn btn-ghost"
                        disabled={downloading === '/reports/exchanges.csv'}
                        onClick={() => download('/reports/exchanges.csv', 'exchange-records.csv')}
                    >
                        ⬇ Exchanges CSV
                    </button>
                </div>
            }
        >
            <section className="filters-card fade-in">
                <div className="filter-grid report-filters">
                    <label className="field compact">
                        <span>From date</span>
                        <input
                            type="date"
                            value={filters.from}
                            onChange={(event) =>
                                setFilters((prev) => ({ ...prev, from: event.target.value }))
                            }
                        />
                    </label>
                    <label className="field compact">
                        <span>To date</span>
                        <input
                            type="date"
                            value={filters.to}
                            onChange={(event) =>
                                setFilters((prev) => ({ ...prev, to: event.target.value }))
                            }
                        />
                    </label>
                    <label className="field compact">
                        <span>Category</span>
                        <select
                            value={filters.category}
                            onChange={(event) =>
                                setFilters((prev) => ({ ...prev, category: event.target.value }))
                            }
                        >
                            <option value="">All categories</option>
                            {CATEGORIES.map((category) => (
                                <option key={category} value={category}>{category}</option>
                            ))}
                        </select>
                    </label>
                    <button
                        type="button"
                        className="btn btn-ghost"
                        onClick={() => setFilters({ from: '', to: '', category: '' })}
                    >
                        Reset
                    </button>
                </div>
            </section>

            {loading ? (
                <Spinner label="Building report..." />
            ) : error ? (
                <div className="alert alert-error">{error}</div>
            ) : report ? (
                <>
                    <div className="stats-grid report-stats">
                        <div className="stat-card tone-info fade-up">
                            <div className="stat-icon">📦</div>
                            <div>
                                <p>Listed Quantity</p>
                                <h3>{totals.listedQty ?? 0}</h3>
                                <small>{totals.listings ?? 0} active listings</small>
                            </div>
                        </div>
                        <div className="stat-card tone-warning fade-up" style={{ animationDelay: '70ms' }}>
                            <div className="stat-icon">📨</div>
                            <div>
                                <p>Requested Quantity</p>
                                <h3>{totals.requestedQty ?? 0}</h3>
                                <small>{totals.requests ?? 0} requests</small>
                            </div>
                        </div>
                        <div className="stat-card tone-violet fade-up" style={{ animationDelay: '140ms' }}>
                            <div className="stat-icon">🔒</div>
                            <div>
                                <p>Accepted / Reserved</p>
                                <h3>{totals.acceptedQty ?? 0}</h3>
                                <small>{totals.acceptedRequests ?? 0} accepted requests</small>
                            </div>
                        </div>
                        <div className="stat-card tone-success fade-up" style={{ animationDelay: '210ms' }}>
                            <div className="stat-icon">✅</div>
                            <div>
                                <p>Exchanged Quantity</p>
                                <h3>{totals.exchangedQty ?? 0}</h3>
                                <small>{totals.completedExchanges ?? 0} completed exchanges</small>
                            </div>
                        </div>
                        <div className="stat-card tone-success fade-up" style={{ animationDelay: '280ms' }}>
                            <div className="stat-icon">🛡️</div>
                            <div>
                                <p>Verified Quantity</p>
                                <h3>{totals.verifiedQty ?? 0}</h3>
                                <small>{totals.verifiedExchanges ?? 0} verifier-confirmed</small>
                            </div>
                        </div>
                        <div className="stat-card tone-danger fade-up" style={{ animationDelay: '350ms' }}>
                            <div className="stat-icon">🚩</div>
                            <div>
                                <p>Open Flags</p>
                                <h3>{totals.openFlags ?? 0}</h3>
                                <small>Waiting for verifier review</small>
                            </div>
                        </div>
                    </div>

                    <div className="alert alert-info">
                        <strong>How to read this report:</strong> Listed and reserved quantities show
                        listing activity. Exchanged quantity counts completed handovers. Verified
                        quantity counts only exchanges confirmed by a verifier. These are platform
                        records, not lifecycle emissions savings.
                    </div>

                    <div className="two-column report-columns">
                        <section className="card">
                            <div className="section-head">
                                <h2>Quantities by Category</h2>
                                <span className="pill-count">
                                    {report.from || report.to
                                        ? `${report.from || 'Start'} → ${report.to || 'Today'}`
                                        : 'All time'}
                                </span>
                            </div>

                            {byCategory.length === 0 ? (
                                <p className="muted">No records found for this period.</p>
                            ) : (
                                <div className="report-rows">
                                    {byCategory.map((row) => (
                                        <ReportBar key={row.category} row={row} max={maxCategoryValue} />
                                    ))}
                                </div>
                            )}
                        </section>

                        <section className="card">
                            <div className="section-head">
                                <h2>Records by Status</h2>
                            </div>

                            <div className="status-groups">
                                {statusGroups.map((group) => (
                                    <div key={group.title}>
                                        <h3>{group.title}</h3>
                                        {Object.keys(group.data).length === 0 ? (
                                            <p className="muted">No records.</p>
                                        ) : (
                                            <div className="status-grid">
                                                {Object.entries(group.data).map(([status, count]) => (
                                                    <div className="status-tile" key={status}>
                                                        <span>{STATUS_LABELS[status] || status}</span>
                                                        <strong>{count}</strong>
                                                    </div>
                                                ))}
                                            </div>
                                        )}
                                    </div>
                                ))}
                            </div>
                        </section>
                    </div>

                    {(report.timeline || []).length > 0 && (
                        <section className="card">
                            <div className="section-head">
                                <h2>Recorded Activity by Date</h2>
                            </div>
                            <div className="table-wrap">
                                <table className="data-table">
                                    <thead>
                                        <tr>
                                            <th>Date</th>
                                            <th>Listed qty</th>
                                            <th>Requested qty</th>
                                            <th>Exchanged qty</th>
                                            <th>Verified qty</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {report.timeline.map((row) => (
                                            <tr key={row.date}>
                                                <td>{row.date}</td>
                                                <td>{row.listedQty}</td>
                                                <td>{row.requestedQty}</td>
                                                <td>{row.exchangedQty}</td>
                                                <td>{row.verifiedQty}</td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        </section>
                    )}
                </>
            ) : null}
        </Layout>
    )
}

export default Reports
