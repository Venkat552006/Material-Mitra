import { useEffect, useState } from 'react'
import api, { getErrorMessage } from '../../services/api'
import Layout from '../../components/Layout'
import { EmptyState, Spinner, StatusBadge, formatDate, formatQty } from '../../components/ui'
import { ISSUE_TYPE_LABELS } from '../../utils/constants'
import '../../App.css'

const ReportCard = ({ report, side }) => {
    const unit = report.listingUnit || 'units'

    return (
        <article className="order-card fade-up">
            <div className="order-head">
                <div>
                    <span className="order-kicker">
                        Exchange #{report.exchangeId} · {formatDate(report.createdAt)}
                    </span>
                    <h3>{report.listingName}</h3>
                </div>
                <StatusBadge status={report.status} />
            </div>

            <div className="detail-grid">
                <div>
                    <span>Reason</span>
                    <strong>{ISSUE_TYPE_LABELS[report.type] || report.type}</strong>
                </div>
                <div>
                    <span>{side === 'mine' ? 'Reported user' : 'Reported by'}</span>
                    <strong>
                        {side === 'mine' ? report.reportedUserName : report.reporterName}
                        {side === 'against' ? ` (${report.reporterRole})` : ''}
                    </strong>
                </div>
                <div>
                    <span>Agreed quantity</span>
                    <strong>{formatQty(report.agreedQuantity, unit)}</strong>
                </div>
                <div>
                    <span>Received quantity</span>
                    <strong>{formatQty(report.receivedQuantity, unit)}</strong>
                </div>
            </div>

            <p className="terms-line">
                <strong>Description:</strong> {report.description}
            </p>

            {report.evidenceImageUrl && (
                <p className="terms-line">
                    <strong>Evidence:</strong>{' '}
                    <a href={report.evidenceImageUrl} target="_blank" rel="noreferrer">
                        Open image
                    </a>
                </p>
            )}

            {report.verifierNote && (
                <div className="alert alert-info" style={{ marginTop: '12px', marginBottom: 0 }}>
                    <strong>Verifier note:</strong> {report.verifierNote}
                </div>
            )}
        </article>
    )
}

const IssueReports = () => {
    const [tab, setTab] = useState('mine')
    const [mine, setMine] = useState([])
    const [againstMe, setAgainstMe] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    const loadAll = async (silent = false) => {
        try {
            if (!silent) setLoading(true)
            setError('')

            const [mineResponse, againstResponse] = await Promise.all([
                api.get('/reports/issues/mine'),
                api.get('/reports/issues/against-me')
            ])

            setMine(mineResponse.data || [])
            setAgainstMe(againstResponse.data || [])
        } catch (err) {
            if (!silent) {
                setError(getErrorMessage(err, 'Unable to load your issue reports.'))
            }
        } finally {
            if (!silent) setLoading(false)
        }
    }

    useEffect(() => {
        loadAll()
    }, [])

    const openMine = mine.filter(
        (item) => item.status === 'OPEN' || item.status === 'UNDER_REVIEW'
    ).length
    const openAgainst = againstMe.filter(
        (item) => item.status === 'OPEN' || item.status === 'UNDER_REVIEW'
    ).length

    const current = tab === 'mine' ? mine : againstMe

    return (
        <Layout
            active="issues"
            title="Issue Reports"
            subtitle="Reports filed after an exchange and the reports filed against you."
            actions={
                <button className="btn btn-ghost" onClick={() => loadAll()}>
                    ↻ Refresh
                </button>
            }
        >
            <div className="tabs">
                <button
                    type="button"
                    className={`tab ${tab === 'mine' ? 'active' : ''}`}
                    onClick={() => setTab('mine')}
                >
                    Reports I filed
                    {openMine > 0 && <span className="tab-badge">{openMine}</span>}
                </button>
                <button
                    type="button"
                    className={`tab ${tab === 'against' ? 'active' : ''}`}
                    onClick={() => setTab('against')}
                >
                    Reports against me
                    {openAgainst > 0 && <span className="tab-badge">{openAgainst}</span>}
                </button>
            </div>

            {loading ? (
                <Spinner label="Loading issue reports..." />
            ) : error ? (
                <div className="alert alert-error">{error}</div>
            ) : current.length === 0 ? (
                <EmptyState
                    icon="⚠️"
                    title={tab === 'mine' ? 'You have not filed any issue reports' : 'No reports against you'}
                    text={
                        tab === 'mine'
                            ? 'Use "Report an issue" on an exchange in Orders when something goes wrong.'
                            : 'Reports filed about your exchanges will appear here.'
                    }
                />
            ) : (
                <div className="stack">
                    {current.map((report) => (
                        <ReportCard key={report.id} report={report} side={tab === 'mine' ? 'mine' : 'against'} />
                    ))}
                </div>
            )}
        </Layout>
    )
}

export default IssueReports
