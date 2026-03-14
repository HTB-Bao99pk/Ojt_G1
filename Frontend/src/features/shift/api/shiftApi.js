import { http } from '../../../utils/axiosClient';

const BRANCH_ID  = 'BR-001';
const MANAGER_ID = 'admin_01';

export async function getShiftsByDate(date) {
  return http(`/shift-service/shifts?date=${date}`);
}

export async function getShiftById(id) {
  return http(`/shift-service/shifts/${id}`);
}

export async function createShift(dataBody, user = MANAGER_ID) {
  return http('/shift-service/shifts', {
    method: 'POST',
    headers: { USER: user },
    body: JSON.stringify({ ...dataBody, branchId: BRANCH_ID }),
  });
}

export async function updateShift(id, dataBody, user = MANAGER_ID) {
  return http(`/shift-service/shifts/${id}`, {
    method: 'PUT',
    headers: { USER: user },
    body: JSON.stringify({ ...dataBody, branchId: BRANCH_ID }),
  });
}

export async function deleteShift(id) {
  await http(`/shift-service/shifts/${id}`, { method: 'DELETE' });
  return true;
}

export async function fetchStaffByShift(shiftId) {
  return http(`/shift-service/shifts/${shiftId}/staff`, {
    headers: { 'X-User-Id': MANAGER_ID, USER: MANAGER_ID },
  });
}

export async function assignStaffToShift(shiftId, staffId) {
  return http(`/shift-service/shifts/${shiftId}/assign`, {
    method: 'POST',
    headers: { 'X-User-Id': MANAGER_ID, USER: MANAGER_ID },
    body: JSON.stringify({ staffId }),
  });
}

export async function getDashboardOverview(date) {
  return http(`/shift-service/attendance-reports/dashboard?date=${date}`, {
    headers: { 'X-User-Id': MANAGER_ID, USER: MANAGER_ID },
  });
}
