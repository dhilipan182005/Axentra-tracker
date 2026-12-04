import api, { redirectOnce } from './api.js';

function parseToken(token) {
    try {
        const base64Url = token.split('.')[1];
        const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
        const jsonPayload = decodeURIComponent(atob(base64).split('').map(function(c) {
            return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
        }).join(''));
        return JSON.parse(jsonPayload);
    } catch (error) {
        return null;
    }
}

async function loginUser(userId, password, options = {}) {
    try {
        const response = await api.post('/auth/login', { identifier: userId, password }, options);

        if (response && response.token) {
            const token = response.token;
            api.setToken(token, response.role || '', response.userId || '', response.teacherId || '', response.expiresIn || 86400);
            if (response.userIdStr) {
                localStorage.setItem('username', response.userIdStr);
            }
            if (response.roleDisplayName) {
                localStorage.setItem('roleDisplayName', response.roleDisplayName);
            }
            localStorage.setItem('operatorModeEnabled', String(Boolean(response.operatorModeEnabled)));
            localStorage.setItem('userPermissions', JSON.stringify(response.permissions || []));
            return { success: true, role: response.role };
        }
        return { success: false, message: response.message || 'Invalid credentials' };
    } catch (error) {
        return { success: false, message: error.message };
    }
}

async function logoutUser() {
    try {
        if (localStorage.getItem('authToken')) {
            await api.post('/auth/logout').catch(err => console.warn("Logout audit failed: ", err));
        }
    } finally {
        clearAuthStorage();
        if (!window.location.pathname.includes('login.html')) {
            redirectOnce('login.html?reason=logout');
        }
    }
}

function clearAuthStorage() {
    const savedTheme = localStorage.getItem('axentra_theme');
    const savedFont = localStorage.getItem('axentra_font_scale');
    const savedRemember = localStorage.getItem('rememberedUserId');
    localStorage.clear();
    sessionStorage.clear();
    if (savedTheme) localStorage.setItem('axentra_theme', savedTheme);
    if (savedFont) localStorage.setItem('axentra_font_scale', savedFont);
    if (savedRemember) localStorage.setItem('rememberedUserId', savedRemember);
}

function verifyRoleAccess(requiredRole) {
    const token = localStorage.getItem('authToken');
    const role = (localStorage.getItem('userRole') || '').toUpperCase();

    if (!token || !role) {
        if (!window.location.pathname.includes('login.html')) {
            redirectOnce('login.html');
        }
        return false;
    }

    if (requiredRole) {
        if (Array.isArray(requiredRole)) {
            const allowed = requiredRole.map(r => String(r).toUpperCase());
            if (!allowed.includes(role)) {
                redirectBasedOnRole(role);
                return false;
            }
        } else {
            if (role !== String(requiredRole).toUpperCase()) {
                redirectBasedOnRole(role);
                return false;
            }
        }
    }

    return true;
}

function redirectBasedOnRole(role) {
    const upper = String(role || '').toUpperCase();
    if (upper === 'ADMIN' || upper === 'CO_ADMIN') {
        redirectOnce('admin-dashboard.html');
    } else if (upper === 'USER' || upper === 'TEACHER') {
        redirectOnce('teacher-dashboard.html');
    } else {
        redirectOnce('login.html');
    }
}

function getCurrentUser() {
    return {
        userId: localStorage.getItem('userId'),
        role: localStorage.getItem('userRole')
    };
}

let _inactivityTimer = null;
let _warningTimer = null;
let _countdownInterval = null;
let _activityListenersAttached = false;

function initSessionTimeout(role) {
    const TOTAL_TIMEOUT = 3 * 60 * 60 * 1000;
    const WARNING_TIMEOUT = (3 * 60 - 5) * 60 * 1000;

    function removeWarningModal() {
        clearInterval(_countdownInterval);
        const modal = document.getElementById('session-warning-modal');
        if (modal) modal.remove();
    }

    function showWarningModal() {
        if (document.getElementById('session-warning-modal')) return;
        let remainingSeconds = 300;

        const modal = document.createElement('div');
        modal.id = 'session-warning-modal';
        modal.className = 'ax-modal-backdrop';
        modal.innerHTML = `
            <div class="ax-modal-card" style="max-width: 420px; text-align: center;">
                <div style="width: 48px; height: 48px; background: var(--ax-warning-bg); color: var(--ax-warning); border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 16px;">
                    <svg style="width: 28px; height: 28px;" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
                </div>
                <h3 style="margin: 0 0 8px; font-size: 20px; font-weight: 700;">Session Expiring Soon</h3>
                <p style="margin: 0 0 16px; color: var(--ax-text-muted); font-size: 14px; line-height: 1.5;">You have been inactive. For security, your Axentra™ session will end in <strong id="session-countdown-timer" style="color: var(--ax-danger); font-size: 16px;">05:00</strong>.</p>
                <div style="display: flex; gap: 12px; justify-content: center;">
                    <button id="btn-extend-session" class="ax-btn-primary">Continue Session</button>
                    <button id="btn-logout-session" class="ax-btn-secondary">Logout Now</button>
                </div>
            </div>
        `;
        document.body.appendChild(modal);

        document.getElementById('btn-extend-session')?.addEventListener('click', () => {
            removeWarningModal();
            resetTimer();
        });
        document.getElementById('btn-logout-session')?.addEventListener('click', () => {
            removeWarningModal();
            logoutUser();
        });

        _countdownInterval = setInterval(() => {
            remainingSeconds--;
            const mins = Math.floor(remainingSeconds / 60).toString().padStart(2, '0');
            const secs = (remainingSeconds % 60).toString().padStart(2, '0');
            const timerEl = document.getElementById('session-countdown-timer');
            if (timerEl) timerEl.textContent = `${mins}:${secs}`;
            if (remainingSeconds <= 0) {
                removeWarningModal();
                logoutUser();
            }
        }, 1000);
    }

    function resetTimer() {
        clearTimeout(_inactivityTimer);
        clearTimeout(_warningTimer);
        removeWarningModal();

        _warningTimer = setTimeout(showWarningModal, WARNING_TIMEOUT);
        _inactivityTimer = setTimeout(() => {
            removeWarningModal();
            clearAuthStorage();
            if (!window.location.pathname.includes('/login.html')) {
                redirectOnce('/login.html?reason=session_expired');
            }
        }, TOTAL_TIMEOUT);
    }

    if (!_activityListenersAttached) {
        let throttleTimer = null;
        ['mousedown', 'mousemove', 'keydown', 'scroll', 'touchstart', 'click'].forEach(evt => {
            document.addEventListener(evt, () => {
                if (!throttleTimer) {
                    throttleTimer = setTimeout(() => {
                        throttleTimer = null;
                        if (!document.getElementById('session-warning-modal')) {
                            resetTimer();
                        }
                    }, 2000);
                }
            }, { passive: true });
        });
        _activityListenersAttached = true;
    }

    resetTimer();
}

export { loginUser, logoutUser, verifyRoleAccess, redirectBasedOnRole, getCurrentUser, initSessionTimeout, parseToken };
