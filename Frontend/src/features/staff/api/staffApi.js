import { http } from '../../../utils/axiosClient';

const BRANCH_ID = 'BR-001';

export async function getAllStaffs(page = 0, size = 10) {
  return http(`/shift-service/staffs?page=${page}&size=${size}&branchId=${BRANCH_ID}`);
}

export async function getStaffById(id) {
  return http(`/shift-service/staffs/${id}`);
}

export async function createStaff(payload) {
  return http('/shift-service/staffs', {
    method: 'POST',
    body: JSON.stringify({ ...payload, branchId: BRANCH_ID }),
  });
}

export async function updateStaff(id, payload) {
  return http(`/shift-service/staffs/${id}`, {
    method: 'PUT',
    body: JSON.stringify({ ...payload, branchId: BRANCH_ID }),
  });
}

export async function updateStaffStatus(id, status) {
  return http(`/shift-service/staffs/${id}/status`, {
    method: 'PATCH',
    body: JSON.stringify({ status }),
  });
}

export async function getSchedulesByStaff(staffId) {
  return http(`/shift-service/staff/${staffId}/schedules`);
}
