import { http } from '../../../utils/axiosClient';

const MANAGER_ID = 'admin_01';

export async function fetchAttendanceByShift(shiftId) {
  return http(`/shift-service/shifts/${shiftId}/attendance`, {
    headers: { 'X-User-Id': MANAGER_ID, USER: MANAGER_ID },
  });
}

export async function bulkMarkAttendance(shiftId, attendances) {
  return http(`/shift-service/shifts/${shiftId}/attendance/bulk`, {
    method: 'POST',
    headers: { 'X-User-Id': MANAGER_ID, USER: MANAGER_ID },
    body: JSON.stringify({ attendances }),
  });
}

export async function getAttendanceReport(month, year) {
  const q = new URLSearchParams();
  if (month) q.append('month', parseInt(month, 10));
  if (year)  q.append('year',  parseInt(year,  10));
  return http(`/shift-service/attendance-reports?${q.toString()}`, {
    headers: { 'X-User-Id': MANAGER_ID, USER: MANAGER_ID },
  });
}

export async function getStaffAttendanceHistory(staffId, month, year, date) {
  const q = new URLSearchParams();
  if (month) q.append('month',     parseInt(month, 10));
  if (year)  q.append('year',      parseInt(year,  10));
  if (date)  q.append('exactDate', date);
  return http(`/shift-service/attendance-reports/staff/${staffId}?${q.toString()}`, {
    headers: { 'X-User-Id': MANAGER_ID, USER: MANAGER_ID },
  });
}
