import { createContext, useContext, useState, useEffect } from 'react';
import * as authApi from '../features/auth/api/authApi';
import { http } from '../utils/axiosClient';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
    const [user, setUser] = useState(null);

    useEffect(() => {
        try {
            const raw = localStorage.getItem('auth_user');
            if (raw) setUser(JSON.parse(raw));
        } catch (e) {
            // ignore
        }
    }, []);

    const login = async (email, password) => {
        const resp = await authApi.login({ email, password });
        // Expected resp: { accessToken, refreshToken, expiresIn, user: { id, name, email, role, ... } }
        const accessToken = resp?.accessToken || resp?.token || null;
        const refreshToken = resp?.refreshToken || null;
        const expiresIn = resp?.expiresIn ?? null;
        const userData = resp?.user ?? resp;
        const role = userData?.role || 'CUSTOMER';
        const username = userData?.name || userData?.username || userData?.email || '';
        const userObj = { id: userData?.id, username, role, raw: resp };
        if (accessToken) localStorage.setItem('auth_token', accessToken);
        if (refreshToken) localStorage.setItem('refresh_token', refreshToken);
        if (expiresIn) localStorage.setItem('auth_expires_in', String(expiresIn));
        // decode JWT to extract user_id (account user id)
        const decodeJwt = (token) => {
            try {
                const parts = token.split('.');
                if (parts.length < 2) return null;
                const payload = parts[1].replace(/-/g, '+').replace(/_/g, '/');
                const json = decodeURIComponent(atob(payload).split('').map(function(c) {
                    return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
                }).join(''));
                return JSON.parse(json);
            } catch (e) {
                return null;
            }
        };

        if (accessToken) {
            const payload = decodeJwt(accessToken);
            const accountUserId = payload?.user_id ?? payload?.sub ?? payload?.userId ?? null;
            if (accountUserId) userObj.accountUserId = accountUserId;

            // try fetching franchises for manager using deployed gateway URL
            try {
                const mgrUrl = 'https://microservice-1-7foh.onrender.com/api/franchise-service/franchises/manager';
                const franchises = await http(mgrUrl);
                if (Array.isArray(franchises)) {
                    userObj.managerFranchises = franchises;
                } else if (franchises?.data) {
                    userObj.managerFranchises = franchises.data;
                }
            } catch (e) {
                // non-blocking: if manager endpoint fails, continue without franchises
                console.warn('Could not fetch manager franchises', e.message || e);
            }
        }

        localStorage.setItem('auth_user', JSON.stringify(userObj));
        setUser(userObj);
        return userObj;
    };

    const logout = () => {
        setUser(null);
        localStorage.removeItem('auth_token');
        localStorage.removeItem('refresh_token');
        localStorage.removeItem('auth_expires_in');
        localStorage.removeItem('auth_user');
    };

    return (
        <AuthContext.Provider value={{ user, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth() {
    const context = useContext(AuthContext);
    if (!context) {
        throw new Error('useAuth must be used within AuthProvider');
    }
    return context;
}
