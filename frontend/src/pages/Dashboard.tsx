import { useState, useEffect, useCallback } from 'react'
import { transactionApi, fraudApi } from '../api/client'
import { User, Transaction, FraudAlert } from '../types'
import {
  AreaChart, Area, XAxis, YAxis, CartesianGrid,
  Tooltip, ResponsiveContainer, PieChart, Pie, Cell
} from 'recharts'

interface Props { user: User; onLogout: () => void }

export default function Dashboard({ user, onLogout }: Props) {
  const [transactions, setTransactions] = useState<Transaction[]>([])
  const [alerts, setAlerts] = useState<FraudAlert[]>([])
  const [activeTab, setActiveTab] = useState<'dashboard'|'submit'|'alerts'>('dashboard')
  const [submitForm, setSubmitForm] = useState({
    cardNumber: '4111111111111111',
    amount: '9999.99',
    currency: 'USD',
    merchantId: 'MERCH_001',
    merchantCategory: 'ONLINE',
    locationCity: 'London',
    locationCountry: 'GB',
    locationLat: '51.5074',
    locationLon: '-0.1278',
    ipAddress: '203.0.113.42',
    deviceFingerprint: 'device-abc-123'
  })
  const [submitResult, setSubmitResult] = useState<any>(null)
  const [submitting, setSubmitting] = useState(false)

  const fetchData = useCallback(async () => {
    try {
      const res = await transactionApi.getAll(user.userId, user.accessToken)
      setTransactions(res.data.content || [])
    } catch {}
    try {
      const res = await fraudApi.getAlerts(user.accessToken)
      setAlerts(res.data.content || res.data || [])
    } catch {}
  }, [user])

  useEffect(() => {
    fetchData()
    const interval = setInterval(fetchData, 15000)
    return () => clearInterval(interval)
  }, [fetchData])

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setSubmitting(true)
    setSubmitResult(null)
    try {
      const res = await transactionApi.submit({
        cardNumber: submitForm.cardNumber,
        amount: parseFloat(submitForm.amount),
        currency: submitForm.currency,
        merchantId: submitForm.merchantId,
        merchantCategory: submitForm.merchantCategory,
        locationLat: parseFloat(submitForm.locationLat),
        locationLon: parseFloat(submitForm.locationLon),
        locationCity: submitForm.locationCity,
        locationCountry: submitForm.locationCountry,
        ipAddress: submitForm.ipAddress,
        deviceFingerprint: submitForm.deviceFingerprint,
      }, user.userId, user.accessToken)
      setSubmitResult({ success: true, data: res.data })
      setTimeout(fetchData, 3000)
    } catch (err: any) {
      setSubmitResult({ success: false, error: err.response?.data?.message || 'Failed to submit' })
    } finally {
      setSubmitting(false)
    }
  }

  const fraudCount = alerts.filter(a => a.isFraudulent).length
  const pieData = [
    { name: 'Fraudulent', value: fraudCount },
    { name: 'Safe', value: Math.max(0, alerts.length - fraudCount) }
  ]
  const COLORS = ['#EF4444', '#22C55E']
  const chartData = [...transactions].reverse().slice(0, 10).map((t, i) => ({
    name: `#${i + 1}`,
    amount: t.amount,
  }))

  return (
    <div className="min-h-screen bg-slate-900">
      <header className="bg-slate-800 border-b border-slate-700 px-6 py-4">
        <div className="max-w-7xl mx-auto flex items-center justify-between">
          <div className="flex items-center gap-3">
            <span className="text-2xl">🛡️</span>
            <div>
              <h1 className="text-white font-bold text-lg">FraudShield</h1>
              <p className="text-slate-400 text-xs">Real-Time Detection Dashboard</p>
            </div>
          </div>
          <div className="flex items-center gap-4">
            <div className="flex items-center gap-2">
              <span className="w-2 h-2 bg-green-400 rounded-full animate-pulse"></span>
              <span className="text-slate-300 text-sm">{user.firstName} {user.lastName}</span>
              <span className="bg-blue-600/30 text-blue-400 text-xs px-2 py-0.5 rounded-full">{user.role}</span>
            </div>
            <button onClick={onLogout} className="text-slate-400 hover:text-white text-sm transition-colors">
              Sign Out
            </button>
          </div>
        </div>
      </header>

      <div className="bg-slate-800/50 border-b border-slate-700 px-6">
        <div className="max-w-7xl mx-auto flex gap-1">
          {(['dashboard', 'submit', 'alerts'] as const).map(tab => (
            <button key={tab} onClick={() => setActiveTab(tab)}
              className={`px-4 py-3 text-sm font-medium transition-colors border-b-2 ${
                activeTab === tab
                  ? 'border-blue-500 text-blue-400'
                  : 'border-transparent text-slate-400 hover:text-white'
              }`}>
              {tab === 'dashboard' ? '📊 Dashboard' : tab === 'submit' ? '💳 Submit Transaction' : '🚨 Fraud Alerts'}
            </button>
          ))}
        </div>
      </div>

      <main className="max-w-7xl mx-auto px-6 py-6">
        {activeTab === 'dashboard' && (
          <div className="space-y-6">
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
              {[
                { label: 'Total Transactions', value: transactions.length },
                { label: 'Total Alerts', value: alerts.length },
                { label: 'Fraud Detected', value: fraudCount },
                { label: 'Fraud Rate', value: alerts.length > 0 ? `${((fraudCount/alerts.length)*100).toFixed(1)}%` : '0%' },
              ].map(card => (
                <div key={card.label} className="bg-slate-800 rounded-xl p-5 border border-slate-700">
                  <p className="text-slate-400 text-xs uppercase tracking-wide mb-2">{card.label}</p>
                  <p className="text-3xl font-bold text-white">{card.value}</p>
                </div>
              ))}
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              <div className="lg:col-span-2 bg-slate-800 rounded-xl p-5 border border-slate-700">
                <h3 className="text-white font-semibold mb-4">Transaction Amounts</h3>
                {chartData.length > 0 ? (
                  <ResponsiveContainer width="100%" height={220}>
                    <AreaChart data={chartData}>
                      <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                      <XAxis dataKey="name" tick={{ fill: '#94a3b8', fontSize: 11 }} />
                      <YAxis tick={{ fill: '#94a3b8', fontSize: 11 }} />
                      <Tooltip contentStyle={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 8 }} />
                      <Area type="monotone" dataKey="amount" stroke="#3b82f6" fill="#3b82f6" fillOpacity={0.15} strokeWidth={2} name="Amount ($)" />
                    </AreaChart>
                  </ResponsiveContainer>
                ) : (
                  <div className="h-[220px] flex items-center justify-center text-slate-500 text-sm">
                    No transactions yet — submit one to see chart
                  </div>
                )}
              </div>

              <div className="bg-slate-800 rounded-xl p-5 border border-slate-700">
                <h3 className="text-white font-semibold mb-4">Fraud Distribution</h3>
                {alerts.length > 0 ? (
                  <ResponsiveContainer width="100%" height={220}>
                    <PieChart>
                      <Pie data={pieData} cx="50%" cy="50%" innerRadius={55} outerRadius={85} dataKey="value">
                        {pieData.map((_, i) => <Cell key={i} fill={COLORS[i]} />)}
                      </Pie>
                      <Tooltip contentStyle={{ background: '#1e293b', border: '1px solid #334155' }} />
                    </PieChart>
                  </ResponsiveContainer>
                ) : (
                  <div className="h-[220px] flex items-center justify-center text-slate-500 text-sm">No alerts yet</div>
                )}
                <div className="flex justify-center gap-4 mt-2">
                  <span className="flex items-center gap-1 text-xs text-slate-400"><span className="w-3 h-3 rounded-full bg-red-500 inline-block"></span>Fraud</span>
                  <span className="flex items-center gap-1 text-xs text-slate-400"><span className="w-3 h-3 rounded-full bg-green-500 inline-block"></span>Safe</span>
                </div>
              </div>
            </div>

            <div className="bg-slate-800 rounded-xl border border-slate-700 overflow-hidden">
              <div className="px-6 py-4 border-b border-slate-700 flex justify-between items-center">
                <h3 className="text-white font-semibold">Recent Transactions</h3>
                <button onClick={fetchData} className="text-blue-400 hover:text-blue-300 text-xs">🔄 Refresh</button>
              </div>
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead>
                    <tr className="text-slate-400 text-xs uppercase tracking-wide bg-slate-800/50">
                      <th className="px-6 py-3 text-left">Card</th>
                      <th className="px-6 py-3 text-left">Amount</th>
                      <th className="px-6 py-3 text-left">Merchant</th>
                      <th className="px-6 py-3 text-left">Status</th>
                      <th className="px-6 py-3 text-left">Result</th>
                      <th className="px-6 py-3 text-left">Time</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-700">
                    {transactions.slice(0, 15).map(t => (
                      <tr key={t.id} className="hover:bg-slate-700/30 transition-colors">
                        <td className="px-6 py-4 text-sm text-slate-300 font-mono">{t.maskedCardNumber}</td>
                        <td className="px-6 py-4 text-sm text-white font-semibold">${Number(t.amount).toLocaleString()}</td>
                        <td className="px-6 py-4 text-sm text-slate-300">{t.merchantId}</td>
                        <td className="px-6 py-4">
                          <span className="text-xs bg-yellow-500/10 text-yellow-400 px-2 py-1 rounded-full">{t.status}</span>
                        </td>
                        <td className="px-6 py-4">
                          {t.isFraudulent
                            ? <span className="text-xs bg-red-500/10 text-red-400 px-2 py-1 rounded-full font-semibold">🚨 FRAUD</span>
                            : <span className="text-xs bg-green-500/10 text-green-400 px-2 py-1 rounded-full">✅ SAFE</span>}
                        </td>
                        <td className="px-6 py-4 text-xs text-slate-400">{new Date(t.timestamp).toLocaleTimeString()}</td>
                      </tr>
                    ))}
                    {transactions.length === 0 && (
                      <tr><td colSpan={6} className="px-6 py-12 text-center text-slate-500 text-sm">No transactions yet</td></tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {activeTab === 'submit' && (
          <div className="max-w-2xl mx-auto">
            <div className="bg-slate-800 rounded-xl p-6 border border-slate-700">
              <h2 className="text-white font-semibold text-lg mb-2">Submit Transaction</h2>
              <p className="text-slate-400 text-sm mb-6">Transaction will be analyzed for fraud in real-time via Kafka + ML pipeline</p>
              <form onSubmit={handleSubmit} className="space-y-4">
                <div className="grid grid-cols-2 gap-4">
                  {[
                    { label: 'Card Number', key: 'cardNumber' },
                    { label: 'Amount ($)', key: 'amount', type: 'number' },
                    { label: 'Merchant ID', key: 'merchantId' },
                    { label: 'Category', key: 'merchantCategory' },
                    { label: 'City', key: 'locationCity' },
                    { label: 'Country Code', key: 'locationCountry' },
                    { label: 'IP Address', key: 'ipAddress' },
                    { label: 'Currency', key: 'currency' },
                  ].map(field => (
                    <div key={field.key}>
                      <label className="text-slate-400 text-xs block mb-1">{field.label}</label>
                      <input
                        type={field.type || 'text'}
                        value={(submitForm as any)[field.key]}
                        onChange={e => setSubmitForm({...submitForm, [field.key]: e.target.value})}
                        className="w-full bg-slate-700 border border-slate-600 text-white rounded-lg px-3 py-2 text-sm focus:outline-none focus:border-blue-500"
                      />
                    </div>
                  ))}
                </div>
                <div className="bg-slate-700/50 rounded-lg p-3 text-xs text-slate-400">
                  💡 Try <strong className="text-slate-300">amount &gt; $5000</strong> + <strong className="text-slate-300">country = GB</strong> to trigger fraud rules
                </div>
                <button type="submit" disabled={submitting}
                  className="w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 rounded-lg transition-colors disabled:opacity-50 text-sm">
                  {submitting ? '⏳ Processing...' : '💳 Submit Transaction'}
                </button>
              </form>
              {submitResult && (
                <div className={`mt-4 p-4 rounded-lg border ${
                  submitResult.success ? 'bg-green-500/10 border-green-500/30' : 'bg-red-500/10 border-red-500/30'
                }`}>
                  {submitResult.success ? (
                    <div className="space-y-1">
                      <p className="text-green-400 font-semibold text-sm">✅ Transaction Submitted!</p>
                      <p className="text-slate-300 text-xs font-mono">ID: {submitResult.data.id}</p>
                      <p className="text-slate-300 text-xs">Card: {submitResult.data.maskedCardNumber}</p>
                      <p className="text-slate-300 text-xs">Amount: ${submitResult.data.amount}</p>
                      <p className="text-slate-400 text-xs mt-2">⚡ Fraud analysis running via Kafka pipeline...</p>
                    </div>
                  ) : (
                    <p className="text-red-400 text-sm">{submitResult.error}</p>
                  )}
                </div>
              )}
            </div>
          </div>
        )}

        {activeTab === 'alerts' && (
          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="text-white font-semibold text-lg">
                Fraud Alerts <span className="text-red-400 ml-2 text-base">({fraudCount} fraudulent)</span>
              </h2>
              <button onClick={fetchData} className="text-blue-400 hover:text-blue-300 text-sm">🔄 Refresh</button>
            </div>
            {alerts.length === 0 && (
              <div className="bg-slate-800 rounded-xl p-12 text-center text-slate-500 border border-slate-700">
                No alerts yet — submit a high-value transaction to trigger fraud detection
              </div>
            )}
            {alerts.map(alert => (
              <div key={alert.id} className={`bg-slate-800 rounded-xl p-5 border ${
                alert.isFraudulent ? 'border-red-500/40' : 'border-slate-700'
              }`}>
                <div className="flex items-start justify-between">
                  <div className="space-y-1">
                    <div className="flex items-center gap-2">
                      {alert.isFraudulent
                        ? <span className="bg-red-500/20 text-red-400 text-xs font-bold px-2 py-1 rounded">🚨 FRAUD</span>
                        : <span className="bg-green-500/20 text-green-400 text-xs font-bold px-2 py-1 rounded">✅ SAFE</span>}
                      <span className={`text-xs px-2 py-1 rounded ${
                        alert.status === 'OPEN' ? 'bg-orange-500/20 text-orange-400' : 'bg-slate-600/50 text-slate-400'
                      }`}>{alert.status}</span>
                    </div>
                    <p className="text-slate-300 text-xs font-mono">Transaction: {alert.transactionId}</p>
                    <p className="text-slate-400 text-xs">Alert ID: {alert.id}</p>
                  </div>
                  <div className="text-right space-y-1">
                    <p className="text-white font-bold text-lg">
                      {(Number(alert.finalRiskScore) * 100).toFixed(1)}%
                    </p>
                    <p className="text-slate-400 text-xs">Risk Score</p>
                  </div>
                </div>
                <div className="mt-3 pt-3 border-t border-slate-700 grid grid-cols-3 gap-4 text-xs">
                  <div>
                    <p className="text-slate-500">Rule Score</p>
                    <p className="text-slate-300 font-mono">{(Number(alert.ruleScore) * 100).toFixed(1)}%</p>
                  </div>
                  <div>
                    <p className="text-slate-500">ML Score</p>
                    <p className="text-slate-300 font-mono">{(Number(alert.mlScore) * 100).toFixed(1)}%</p>
                  </div>
                  <div>
                    <p className="text-slate-500">Detected</p>
                    <p className="text-slate-300">{new Date(alert.createdAt).toLocaleString()}</p>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  )
}
