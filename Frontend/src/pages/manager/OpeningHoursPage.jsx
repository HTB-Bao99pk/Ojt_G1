import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router';
import { getManagerFranchises } from '../../features/franchise/api/franchiseApi';
import { Clock, Save, CheckCircle, X } from 'lucide-react';

const DAYS = [
  { key: 'monday', label: 'Monday' },
  { key: 'tuesday', label: 'Tuesday' },
  { key: 'wednesday', label: 'Wednesday' },
  { key: 'thursday', label: 'Thursday' },
  { key: 'friday', label: 'Friday' },
  { key: 'saturday', label: 'Saturday' },
  { key: 'sunday', label: 'Sunday' },
];

const INITIAL_SCHEDULE = {
  monday: { open: '07:00', close: '22:00', closed: false },
  tuesday: { open: '07:00', close: '22:00', closed: false },
  wednesday: { open: '07:00', close: '22:00', closed: false },
  thursday: { open: '07:00', close: '22:00', closed: false },
  friday: { open: '07:00', close: '23:00', closed: false },
  saturday: { open: '07:00', close: '23:00', closed: false },
  sunday: { open: '08:00', close: '21:00', closed: false },
};

function Toast({ msg, onClose, type = 'success' }) {
  return (
    <div className="fixed bottom-6 right-6 z-50 flex items-center gap-3 bg-gray-900 text-white px-5 py-3 rounded-xl shadow-xl">
      <CheckCircle className={`w-4 h-4 ${type === 'error' ? 'text-red-400' : 'text-green-400'}`} />
      <span className="text-sm">{msg}</span>
      <button onClick={onClose}>
        <X className="w-4 h-4 opacity-60 hover:opacity-100" />
      </button>
    </div>
  );
}

function toTimeString(value, closed) {
  if (closed) return '00:00:00';
  if (!value) return null;
  return value.length === 5 ? `${value}:00` : value;
}

export function OpeningHoursPage() {
  const [searchParams] = useSearchParams();
  const franchiseId = searchParams.get('id');

  const [resolvedFranchiseId, setResolvedFranchiseId] = useState(franchiseId || '');
  const [schedule, setSchedule] = useState(INITIAL_SCHEDULE);
  const [errors, setErrors] = useState({});
  const [toast, setToast] = useState('');
  const [toastType, setToastType] = useState('success');
  const [hasChanges, setHasChanges] = useState(false);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    let mounted = true;

    async function resolveFranchiseId() {
      if (franchiseId) {
        setResolvedFranchiseId(franchiseId);
        return;
      }

      try {
        const resp = await getManagerFranchises();
        const list = resp?.data?.data?.content || [];
        const first = Array.isArray(list) && list.length > 0 ? list[0] : null;

        if (mounted && first?.franchiseId) {
          setResolvedFranchiseId(first.franchiseId);
          setToastType('success');
          setToast('No franchise id in URL, using your first franchise automatically.');
          setTimeout(() => setToast(''), 4000);
        }
      } catch (err) {
        if (mounted) {
          setToastType('error');
          setToast('Cannot determine franchise id. Open from Franchise Config or include ?id=.');
          setTimeout(() => setToast(''), 5000);
        }
      }
    }

    resolveFranchiseId();

    return () => {
      mounted = false;
    };
  }, [franchiseId]);

  const updateDay = (day, field, value) => {
    setSchedule((prev) => ({
      ...prev,
      [day]: {
        ...prev[day],
        [field]: value,
      },
    }));

    setErrors((prev) => ({
      ...prev,
      [day]: undefined,
    }));

    setHasChanges(true);
  };

  const validate = () => {
    const newErrors = {};

    for (const { key } of DAYS) {
      const day = schedule[key];

      if (!day.closed) {
        if (!day.open || !day.close) {
          newErrors[key] = 'Open time and close time are required';
          continue;
        }

        if (day.open >= day.close) {
          newErrors[key] = 'Close time must be after open time';
        }
      }
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSave = async () => {
    if (!validate()) return;

    if (!resolvedFranchiseId) {
      setToastType('error');
      setToast('Missing franchise id. Please open this page from Franchise Config.');
      setTimeout(() => setToast(''), 5000);
      return;
    }

    try {
      setSaving(true);

      for (const { key } of DAYS) {
        const item = schedule[key];

        const payload = {
          dayOfWeek: key.toUpperCase(),
          openTime: toTimeString(item.open, item.closed),
          closeTime: toTimeString(item.close, item.closed),
        };

        const url = `/api/franchise-service/opening-hour/${resolvedFranchiseId}/opening-hours`;

        console.log('Sending payload:', payload);

        const response = await fetch(url, {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify(payload),
          credentials: 'include',
        });

        const result = await response.json().catch(() => null);

        if (!response.ok) {
          throw {
            response: {
              data: result,
            },
          };
        }
      }

      setHasChanges(false);
      setToastType('success');
      setToast('Opening hours saved successfully');
      setTimeout(() => setToast(''), 4000);
    } catch (err) {
      const backendMessage =
        err?.response?.data?.message ||
        err?.response?.data?.error?.message ||
        err?.message ||
        'Save failed';

      setToastType('error');
      setToast(`Save failed: ${backendMessage}`);
      setTimeout(() => setToast(''), 5000);
      console.error('Save opening hours error:', err);
    } finally {
      setSaving(false);
    }
  };

  const handleReset = () => {
    setSchedule(INITIAL_SCHEDULE);
    setErrors({});
    setHasChanges(false);
  };

  const handleApplyAll = (day) => {
    const source = schedule[day];

    setSchedule((prev) => {
      const updated = { ...prev };
      for (const { key } of DAYS) {
        if (key !== day) {
          updated[key] = { ...source };
        }
      }
      return updated;
    });

    setHasChanges(true);
  };

  const openDays = DAYS.filter((d) => !schedule[d.key].closed).length;
  const closedDays = DAYS.length - openDays;

  return (
    <div className="space-y-6">
      <div className="flex items-start justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Opening Hours</h1>
          <p className="text-gray-600 mt-1">
            S28 – Configure store opening hours for each day of the week
          </p>
          {resolvedFranchiseId && (
            <p className="text-xs text-gray-400 mt-1">
              Franchise ID: {resolvedFranchiseId}
            </p>
          )}
        </div>

        {hasChanges && (
          <div className="flex items-center gap-2 px-3 py-1.5 bg-amber-50 border border-amber-200 rounded-xl">
            <div className="w-2 h-2 rounded-full bg-amber-500" />
            <span className="text-xs text-amber-700 font-medium">Unsaved changes</span>
          </div>
        )}
      </div>

      <div className="grid grid-cols-3 gap-4">
        <div className="bg-white rounded-xl border border-gray-200 p-4">
          <p className="text-2xl font-bold text-green-600">{openDays}</p>
          <p className="text-sm text-gray-600 mt-0.5">Days Open</p>
        </div>

        <div className="bg-white rounded-xl border border-gray-200 p-4">
          <p className="text-2xl font-bold text-gray-500">{closedDays}</p>
          <p className="text-sm text-gray-600 mt-0.5">Days Closed</p>
        </div>

        <div className="bg-white rounded-xl border border-gray-200 p-4">
          <p className="text-2xl font-bold text-amber-600">
            {openDays > 0
              ? (() => {
                  const opens = DAYS.filter((d) => !schedule[d.key].closed).map(
                    (d) => schedule[d.key].open
                  );
                  const closes = DAYS.filter((d) => !schedule[d.key].closed).map(
                    (d) => schedule[d.key].close
                  );
                  const minOpen = [...opens].sort()[0];
                  const maxClose = [...closes].sort().reverse()[0];
                  return `${minOpen}–${maxClose}`;
                })()
              : '—'}
          </p>
          <p className="text-sm text-gray-600 mt-0.5">Typical Hours</p>
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
        <div className="p-4 border-b border-gray-100 flex items-center justify-between">
          <h2 className="font-semibold text-gray-900 flex items-center gap-2">
            <Clock className="w-4 h-4 text-amber-600" />
            Weekly Schedule
          </h2>
          <p className="text-xs text-gray-400">
            Click &quot;Apply to All&quot; to copy a day&apos;s hours to all other days
          </p>
        </div>

        <div className="divide-y divide-gray-100">
          {DAYS.map(({ key, label }) => {
            const day = schedule[key];
            const isWeekend = key === 'saturday' || key === 'sunday';

            return (
              <div
                key={key}
                className={`flex items-center gap-4 px-6 py-4 ${
                  isWeekend ? 'bg-amber-50/40' : ''
                } ${day.closed ? 'opacity-50' : ''}`}
              >
                <div className="w-28 flex-shrink-0">
                  <p className="text-sm font-semibold text-gray-900">{label}</p>
                  {isWeekend && <span className="text-xs text-amber-600">Weekend</span>}
                </div>

                <label
                  htmlFor={`closed-${key}`}
                  className="flex items-center gap-2 cursor-pointer select-none flex-shrink-0"
                >
                  <div
                    className={`relative w-10 h-5 rounded-full transition-colors ${
                      day.closed ? 'bg-gray-400' : 'bg-amber-600'
                    }`}
                    onClick={() => updateDay(key, 'closed', !day.closed)}
                  >
                    <div
                      className={`absolute top-0.5 left-0.5 w-4 h-4 bg-white rounded-full shadow transition-transform ${
                        day.closed ? 'translate-x-0' : 'translate-x-5'
                      }`}
                    />
                  </div>

                  <input
                    id={`closed-${key}`}
                    type="checkbox"
                    className="sr-only"
                    checked={day.closed}
                    onChange={(e) => updateDay(key, 'closed', e.target.checked)}
                  />

                  <span className="text-xs text-gray-500 w-10">
                    {day.closed ? 'Closed' : 'Open'}
                  </span>
                </label>

                <div className="flex items-center gap-3 flex-1">
                  <div className="flex-1">
                    <label htmlFor={`open-${key}`} className="block text-xs text-gray-500 mb-1">
                      Open
                    </label>
                    <input
                      id={`open-${key}`}
                      type="time"
                      value={day.open}
                      disabled={day.closed}
                      onChange={(e) => updateDay(key, 'open', e.target.value)}
                      className="w-full px-3 py-2 rounded-lg border border-gray-200 text-sm focus:outline-none focus:ring-2 focus:ring-amber-500 disabled:bg-gray-100 disabled:text-gray-400"
                    />
                  </div>

                  <span className="text-gray-400 text-sm mt-4">→</span>

                  <div className="flex-1">
                    <label htmlFor={`close-${key}`} className="block text-xs text-gray-500 mb-1">
                      Close
                    </label>
                    <input
                      id={`close-${key}`}
                      type="time"
                      value={day.close}
                      disabled={day.closed}
                      onChange={(e) => updateDay(key, 'close', e.target.value)}
                      className={`w-full px-3 py-2 rounded-lg border text-sm focus:outline-none focus:ring-2 focus:ring-amber-500 disabled:bg-gray-100 disabled:text-gray-400 ${
                        errors[key] ? 'border-red-400 bg-red-50' : 'border-gray-200'
                      }`}
                    />
                  </div>
                </div>

                {!day.closed && !errors[key] && (
                  <div className="text-xs text-gray-500 w-20 text-right">
                    {(() => {
                      const [oh, om] = day.open.split(':').map(Number);
                      const [ch, cm] = day.close.split(':').map(Number);
                      const mins = ch * 60 + cm - (oh * 60 + om);
                      const h = Math.floor(mins / 60);
                      const m = mins % 60;
                      return mins > 0 ? `${h}h${m > 0 ? ` ${m}m` : ''}` : '';
                    })()}
                  </div>
                )}

                {!day.closed && (
                  <button
                    onClick={() => handleApplyAll(key)}
                    className="text-xs text-amber-600 hover:text-amber-800 whitespace-nowrap px-2 py-1 hover:bg-amber-50 rounded-lg"
                  >
                    Apply to All
                  </button>
                )}

                {errors[key] && <p className="text-xs text-red-600 w-40">{errors[key]}</p>}
              </div>
            );
          })}
        </div>
      </div>

      <div className="flex gap-3">
        <button
          onClick={handleSave}
          disabled={saving}
          className="flex items-center gap-2 px-6 py-2.5 bg-amber-600 hover:bg-amber-700 disabled:bg-amber-300 text-white rounded-lg text-sm font-medium"
        >
          <Save className="w-4 h-4" />
          {saving ? 'Saving...' : 'Save Opening Hours'}
        </button>

        <button
          onClick={handleReset}
          className="px-6 py-2.5 border border-gray-200 text-gray-700 rounded-lg text-sm hover:bg-gray-50"
        >
          Reset to Original
        </button>
      </div>

      {toast && <Toast msg={toast} onClose={() => setToast('')} type={toastType} />}
    </div>
  );
}