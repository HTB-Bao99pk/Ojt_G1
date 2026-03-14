import { http } from '../../../../src/utils/axiosClient';

// Use relative path so dev server proxy (`/api` -> API_GATEWAY) handles CORS in development.
export async function login({ email, password }) {
  const payload = { email, password };
  const res = await http('/auth-service/login', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
  // server returns { statusCode, success, message, data: { accessToken, refreshToken, user } }
  return res?.data ?? res;
}

export default { login };
