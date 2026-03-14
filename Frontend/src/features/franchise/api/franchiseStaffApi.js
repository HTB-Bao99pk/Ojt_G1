import { http } from '../../../utils/axiosClient';

const BASE = '/franchise-service/franchise-staff';

export async function assignStaff(franchiseId, staffId) {
  const payload = { franchiseId, staffId };
  return http(`${BASE}/assign`, { method: 'POST', body: JSON.stringify(payload) });
}

export async function getStaffByFranchise(franchiseId) {
  return http(`${BASE}/franchise/${franchiseId}`);
}

export async function getFranchiseByStaff(staffId) {
  return http(`${BASE}/staff/${encodeURIComponent(staffId)}/franchise`);
}

export async function removeStaff(franchiseId, staffId) {
  return http(`${BASE}/remove?franchiseId=${franchiseId}&staffId=${encodeURIComponent(staffId)}`, { method: 'DELETE' });
}

// Helper: fetch staff detail from shift-service
export async function getStaffDetail(staffId) {
  return http(`/shift-service/staffs/${encodeURIComponent(staffId)}`);
}

export default {
  assignStaff,
  getStaffByFranchise,
  getFranchiseByStaff,
  removeStaff,
  getStaffDetail,
};
