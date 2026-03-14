import { useNavigate } from 'react-router';
import { useEffect, useState } from 'react';
import { getManagerFranchises } from '../../features/franchise/api/franchiseApi';
import { Settings, Clock, Package, ShieldCheck, CheckCircle, AlertTriangle, ArrowUpRight } from 'lucide-react';
// ── Mock Config Data (for the current manager's franchise) ────────────────────
const MY_FRANCHISE = { franchiseCode: '-', franchiseName: 'Unknown Franchise', region: '-' };
const CONFIG_STATUS = {
  openingHours: { configured: false, detail: 'Not configured' },
  menuProfile: { configured: false, detail: 'Not configured' },
  warehouseMapping: { configured: false, detail: 'Not configured' },
  supplierList: { configured: false, detail: 'Not configured' },
  featureFlags: { configured: false, detail: 'Not configured' },
  contract: { configured: false, detail: 'Not configured' },
};
const READINESS_ITEMS = [
    { id: 'hours', label: 'Opening Hours', done: CONFIG_STATUS.openingHours.configured },
    { id: 'menu', label: 'Menu Profile', done: CONFIG_STATUS.menuProfile.configured },
    { id: 'wh', label: 'Warehouse Mapping', done: CONFIG_STATUS.warehouseMapping.configured },
    { id: 'supplier', label: 'Supplier List', done: CONFIG_STATUS.supplierList.configured },
    { id: 'contract', label: 'Active Contract', done: CONFIG_STATUS.contract.configured },
];

function extractFranchiseList(payload) {
  if (Array.isArray(payload)) return payload;

  // Common backend shapes seen in this project:
  // 1) { success, data: { content: [...] } }
  // 2) { data: [...] }
  // 3) { content: [...] }
  const fromSuccessData = payload?.data?.content;
  if (Array.isArray(fromSuccessData)) return fromSuccessData;

  const fromData = payload?.data;
  if (Array.isArray(fromData)) return fromData;
  if (Array.isArray(fromData?.content)) return fromData.content;

  if (Array.isArray(payload?.content)) return payload.content;

  return [];
}

export function FranchiseConfigPage() {
  const navigate = useNavigate();
  const [franchises, setFranchises] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const totalItems = READINESS_ITEMS.length;
  const doneItems = READINESS_ITEMS.filter(i => i.done).length;
  const readinessPct = Math.round((doneItems / totalItems) * 100);
  const selectedFranchise = franchises[0] || MY_FRANCHISE;

  const CARDS = [
    {
      icon: Clock,
      label: 'Opening Hours',
      desc: CONFIG_STATUS.openingHours.detail,
      configured: CONFIG_STATUS.openingHours.configured,
      path: '/manager/opening-hours',
      cta: 'Edit Hours',
    },
    {
      icon: Package,
      label: 'Menu Profile',
      desc: CONFIG_STATUS.menuProfile.detail,
      configured: CONFIG_STATUS.menuProfile.configured,
      path: '/manager/franchise-config',
      cta: 'View Profile',
    },
    {
      icon: Settings,
      label: 'Warehouse Mapping',
      desc: CONFIG_STATUS.warehouseMapping.detail,
      configured: CONFIG_STATUS.warehouseMapping.configured,
      path: '/manager/franchise-config',
      cta: 'View Mapping',
    },
    {
      icon: ShieldCheck,
      label: 'Supplier List',
      desc: CONFIG_STATUS.supplierList.detail,
      configured: CONFIG_STATUS.supplierList.configured,
      path: '/manager/supplier-request',
      cta: 'Manage Suppliers',
    },
  ];

  useEffect(() => {
    let mounted = true;
    async function load() {
      setLoading(true);
      setError('');
      try {
        const resp = await getManagerFranchises();
        const list = extractFranchiseList(resp);
        if (mounted) {
          setFranchises(list);
        }
      } catch (err) {
        if (mounted) setError(err?.message || 'Failed to load franchises');
      } finally {
        if (mounted) setLoading(false);
      }
    }
    load();
    return () => {
      mounted = false;
    };
  }, []);

    return (<div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Franchise Configuration</h1>
        <p className="text-gray-600 mt-1">S29 – Operational readiness overview for <strong>{selectedFranchise.franchiseName}</strong></p>
      </div>

      {/* Manager's franchises list */}
      <div className="bg-white rounded-xl border border-gray-200 p-4">
        <h3 className="font-semibold text-gray-900 mb-2">Your Franchises</h3>
        {loading && <p className="text-sm text-gray-600">Loading…</p>}
        {error && <p className="text-sm text-red-600">{error}</p>}
        {!loading && franchises.length === 0 && <p className="text-sm text-gray-600">No franchises found.</p>}
        <div className="mt-2 grid grid-cols-1 md:grid-cols-2 gap-2">
          {(franchises.length > 0 ? franchises : [MY_FRANCHISE]).map(f => (
            <div key={f.franchiseId || f.franchiseCode || f.franchiseName} className="p-3 border rounded-lg flex items-center justify-between">
              <div>
                <div className="font-medium text-gray-900">{f.franchiseName || f.franchiseCode}</div>
                <div className="text-xs text-gray-500">{f.franchiseCode || '-'} · {f.region || '-'}</div>
              </div>
              <div>
                <button
                  onClick={() => navigate(`/manager/opening-hours?id=${f.franchiseId || f.franchiseCode || ''}`)}
                  className="px-3 py-1 rounded bg-amber-50 text-amber-700 border border-amber-200 text-sm"
                >
                  Configure
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Readiness Banner */}
      <div className={`rounded-2xl p-6 ${readinessPct === 100 ? 'bg-green-50 border border-green-200' : 'bg-amber-50 border border-amber-200'}`}>
        <div className="flex items-start justify-between mb-3">
          <div>
            <p className="font-semibold text-gray-900 text-lg">Operational Readiness</p>
            <p className="text-sm text-gray-600 mt-0.5">{doneItems} of {totalItems} items configured</p>
          </div>
          <span className={`text-3xl font-bold ${readinessPct === 100 ? 'text-green-600' : 'text-amber-600'}`}>{readinessPct}%</span>
        </div>
        <div className="h-3 bg-white rounded-full overflow-hidden border border-gray-200">
          <div className={`h-full rounded-full transition-all ${readinessPct === 100 ? 'bg-green-500' : 'bg-amber-400'}`} style={{ width: `${readinessPct}%` }}/>
        </div>
        <div className="mt-4 flex flex-wrap gap-2">
          {READINESS_ITEMS.map(item => (<div key={item.id} className={`flex items-center gap-1.5 px-3 py-1.5 rounded-full text-xs font-medium ${item.done ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
              {item.done ? <CheckCircle className="w-3 h-3"/> : <AlertTriangle className="w-3 h-3"/>}
              {item.label}
            </div>))}
        </div>
      </div>

      {/* Config Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {CARDS.map(card => (<div key={card.label} className="bg-white rounded-xl shadow-sm border border-gray-200 p-5 flex flex-col">
            <div className="flex items-start justify-between mb-4">
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-xl bg-amber-50 flex items-center justify-center">
                  <card.icon className="w-5 h-5 text-amber-600"/>
                </div>
                <div>
                  <p className="font-semibold text-gray-900">{card.label}</p>
                  <span className={`px-2 py-0.5 rounded-full text-xs font-medium ${card.configured ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'}`}>
                    {card.configured ? '✓ Configured' : 'Not Configured'}
                  </span>
                </div>
              </div>
            </div>
            <p className="text-sm text-gray-500 flex-1">{card.desc}</p>
            <button onClick={() => navigate(card.path)} className="mt-4 w-full flex items-center justify-center gap-2 py-2 text-sm font-medium text-amber-700 bg-amber-50 hover:bg-amber-100 rounded-lg transition-colors">
              {card.cta} <ArrowUpRight className="w-3.5 h-3.5"/>
            </button>
          </div>))}
      </div>

      {/* Contract Info */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
        <h2 className="font-semibold text-gray-900 mb-3">Active Contract</h2>
        <p className="text-sm text-gray-700">{CONFIG_STATUS.contract.detail}</p>
        <div className="mt-4 grid grid-cols-3 gap-4 text-sm">
          {[
            { label: 'Franchise', value: selectedFranchise.franchiseCode || MY_FRANCHISE.franchiseCode },
            { label: 'Region', value: selectedFranchise.region || MY_FRANCHISE.region },
            { label: 'Royalty Rate', value: '5.5%' },
        ].map(item => (<div key={item.label} className="p-3 bg-gray-50 rounded-lg">
              <p className="text-xs text-gray-500 mb-0.5">{item.label}</p>
              <p className="font-semibold text-gray-900">{item.value}</p>
            </div>))}
        </div>
      </div>
    </div>);
}
