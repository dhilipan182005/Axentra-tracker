/**
 * JJCET Attendance Management System — API Client (Local-First)
 * Single source of truth for HTTP/REST communications with backend.
 */

let redirectInProgress = false;
export function redirectOnce(url) {
    if (redirectInProgress) return;
    redirectInProgress = true;
    window.location.replace(url);
}

/**
 * Resolves API Base URL cleanly.
 * In local dev, automatically uses current origin if served from backend (e.g. port 8080),
 * or falls back to http://localhost:8080/api.
 */
const getApiBaseUrl = () => {
    if (window.APP_CONFIG && window.APP_CONFIG.API_BASE_URL) {
        return window.APP_CONFIG.API_BASE_URL;
    }
    const origin = window.location.origin;
    if (origin && origin !== 'null' && !origin.startsWith('file://')) {
        const port = window.location.port;
        // If served from the Spring Boot backend directly
        if (port === '8080') {
            return `${origin}/api`;
        }
    }
    return 'http://localhost:8080/api';
};

export const API_BASE_URL = getApiBaseUrl();
export const API_ORIGIN = API_BASE_URL.replace(/\/api$/, '');

export async function verifyBackendConnection() {
    try {
        const healthUrl = API_ORIGIN + '/health';
        const controller = new AbortController();
        const timeoutId = setTimeout(() => controller.abort(), 3000);
        const response = await fetch(healthUrl, { signal: controller.signal });
        clearTimeout(timeoutId);
        return response.ok;
    } catch (error) {
        return false;
    }
}

export class ApiError extends Error {
    constructor(message, status, code, validationErrors, data) {
        super(message);
        this.status = status;
        this.code = code || 'UNKNOWN_ERROR';
        this.validationErrors = validationErrors || {};
        this.data = data;
        this.name = 'ApiError';
    }
}

class ApiManager {
    constructor() {
        this.baseURL = API_BASE_URL;
        this.tokenKey = "authToken";
        this.tokenExpireKey = "tokenExpire";
        this.roleKey = "userRole";
        this.userIdKey = "userId";
        this.teacherIdKey = "teacherId";
    }

    getToken() {
        const token = localStorage.getItem(this.tokenKey);
        const expireTime = localStorage.getItem(this.tokenExpireKey);
        if (!token) return null;
        if (expireTime && Date.now() > parseInt(expireTime)) {
            this.clearToken();
            if (!window.location.pathname.includes('/login.html') && !window.location.pathname.includes('/index.html')) {
                redirectOnce("login.html?reason=unauthenticated");
            }
            return null;
        }
        return token;
    }

    setToken(token, role, userId, teacherId, expiresInSeconds = 86400) {
        localStorage.setItem(this.tokenKey, token);
        if (role) localStorage.setItem(this.roleKey, role);
        if (userId) localStorage.setItem(this.userIdKey, userId);
        if (teacherId) localStorage.setItem(this.teacherIdKey, teacherId);
        const expireTime = Date.now() + (expiresInSeconds * 1000);
        localStorage.setItem(this.tokenExpireKey, expireTime.toString());
    }

    clearToken() {
        localStorage.removeItem(this.tokenKey);
        localStorage.removeItem(this.tokenExpireKey);
        localStorage.removeItem(this.roleKey);
        localStorage.removeItem(this.userIdKey);
        localStorage.removeItem(this.teacherIdKey);
    }

    async request(endpoint, options = {}) {
        let normalizedEndpoint = endpoint ? endpoint.trim() : "";
        
        // Strip any redundant leading '/api'
        if (normalizedEndpoint.startsWith('/api/')) {
            normalizedEndpoint = normalizedEndpoint.substring(4);
        }
        if (!normalizedEndpoint.startsWith('/')) {
            normalizedEndpoint = '/' + normalizedEndpoint;
        }

        const url = `${this.baseURL}${normalizedEndpoint}`.replace(/([^:]\/)\/+/g, "$1");

        const token = this.getToken();
        const isFormData = (typeof FormData !== 'undefined') && options.body instanceof FormData;
        const headers = isFormData
            ? { ...options.headers }
            : { "Content-Type": "application/json", ...options.headers };

        const isPublicEndpoint = normalizedEndpoint === '/auth/login' || normalizedEndpoint === '/health';
        if (token && !isPublicEndpoint) {
            headers["Authorization"] = `Bearer ${token}`;
        }

        const fetchOptions = { ...options, headers };
        const controller = new AbortController();
        if (options.signal) {
            options.signal.addEventListener('abort', () => controller.abort());
        }

        const timeoutDuration = options.timeout || 15000;
        const timeoutId = setTimeout(() => controller.abort(), timeoutDuration);

        try {
            const { timeout, ...fetchArgs } = fetchOptions;
            const response = await fetch(url, { ...fetchArgs, signal: controller.signal });
            clearTimeout(timeoutId);

            let data = {};
            try {
                const contentType = response.headers.get("content-type");
                if (contentType && contentType.includes("application/json")) {
                    data = await response.json();
                }
            } catch (e) {
                // Ignore JSON parsing errors for empty bodies
            }

            if (response.status === 401) {
                this.clearToken();
                if (!window.location.pathname.includes('/login.html') && !window.location.pathname.includes('/index.html')) {
                    redirectOnce("login.html?reason=unauthorized");
                }
                throw new ApiError(data.message || "Session expired. Please log in again.", 401, data.code, null, data);
            }

            if (response.status === 403) {
                if (window.showToast) window.showToast("You do not have permission to access this resource.", "error");
                throw new ApiError(data.message || "Access Denied", 403, data.code, null, data);
            }

            if (!response.ok) {
                throw new ApiError(data.message || `Request failed with status ${response.status}`, response.status, data.code, data.validationErrors, data);
            }

            return data;
        } catch (error) {
            clearTimeout(timeoutId);
            const isTimeout = error.name === 'AbortError';
            const isConnectionError = error.name === 'TypeError' || error.message.includes('fetch') || isTimeout;

            if (isTimeout) throw new ApiError('Request timed out. Please check if the local server is running.', 408, 'TIMEOUT');
            if (isConnectionError && !(error instanceof ApiError)) {
                throw new ApiError('Unable to connect to local server at http://localhost:8080. Please ensure the backend is started.', 503, 'SERVER_UNAVAILABLE');
            }
            throw error;
        }
    }

    get(endpoint, options = {}) {
        return this.request(endpoint, { ...options, method: "GET" });
    }

    post(endpoint, data, options = {}) {
        return this.request(endpoint, {
            ...options,
            method: "POST",
            body: JSON.stringify(data)
        });
    }

    uploadFile(endpoint, formData, options = {}) {
        return this.request(endpoint, {
            ...options,
            method: "POST",
            body: formData
        });
    }

    put(endpoint, data, options = {}) {
        return this.request(endpoint, {
            ...options,
            method: "PUT",
            body: JSON.stringify(data)
        });
    }

    deleteRequest(endpoint, options = {}) {
        return this.request(endpoint, { ...options, method: "DELETE" });
    }
}

export const api = new ApiManager();
export default api;
window.api = api;
window.apiManager = api;
