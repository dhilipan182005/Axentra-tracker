import { loginUser, redirectBasedOnRole } from './auth.js';
import { showAlert } from './alerts.js';
import { API_ORIGIN, verifyBackendConnection } from './api.js';
import { SUPPORT_EMAIL } from './config.js';

document.addEventListener('DOMContentLoaded', () => {
    const supportLink = document.getElementById('support-email-link');
    if (supportLink) {
        supportLink.href = 'mailto:' + SUPPORT_EMAIL;
        supportLink.textContent = SUPPORT_EMAIL;
    }

    const existingToken = localStorage.getItem('authToken');
    const existingRole = localStorage.getItem('userRole');
    if (existingToken && existingRole) {
        redirectBasedOnRole(existingRole);
        return;
    }

    const urlParams = new URLSearchParams(window.location.search);
    if (urlParams.get('reason') === 'session_expired') {
        showAlert('Session expired. Please sign in again.', 'error');
    } else if (urlParams.get('reason') === 'unauthorized') {
        showAlert('Your session has ended. Please sign in again.', 'error');
    }

    const loginForm = document.getElementById('login-form');
    const loginBtn = document.getElementById('login-btn');
    const demoBtn = document.getElementById('btn-demo-login') || document.getElementById('btn-demo-viewer');
    const togglePasswordBtn = document.getElementById('toggle-password');
    const passwordInput = document.getElementById('password');
    const rememberMeCheckbox = document.getElementById('remember-me');
    const userIdInput = document.getElementById('userId');
    const demoPasswordHint = document.getElementById('demo-password-hint');

    const forgotPasswordLink = document.getElementById('forgot-password-link');
    const forgotPasswordForm = document.getElementById('forgot-password-form');
    const backToSigninLink = document.getElementById('back-to-signin-link');
    const forgotIdentifierInput = document.getElementById('forgot-identifier');
    const forgotBtn = document.getElementById('forgot-btn');
    const forgotNeutralMsg = document.getElementById('forgot-neutral-msg');

    if (localStorage.getItem('rememberedUserId')) {
        userIdInput.value = localStorage.getItem('rememberedUserId');
        if (rememberMeCheckbox) rememberMeCheckbox.checked = true;
    }

    function updateDemoHint() {
        const val = (userIdInput?.value || '').trim().toLowerCase();
        const isDemo = val === 'demo' || val === 'demo@axentra.io';
        if (demoPasswordHint) {
            demoPasswordHint.style.display = isDemo ? 'block' : 'none';
        }
    }
    userIdInput?.addEventListener('input', updateDemoHint);
    updateDemoHint();

    if (togglePasswordBtn) {
        togglePasswordBtn.addEventListener('click', (e) => {
            e.preventDefault();
            const isPassword = passwordInput.type === 'password';
            passwordInput.type = isPassword ? 'text' : 'password';
            togglePasswordBtn.style.color = isPassword ? 'var(--ax-blue)' : 'var(--ax-text-muted)';
        });
    }

    if (forgotPasswordLink && forgotPasswordForm && loginForm) {
        forgotPasswordLink.addEventListener('click', (e) => {
            e.preventDefault();
            loginForm.style.display = 'none';
            forgotPasswordForm.style.display = 'block';
            forgotPasswordForm.classList.remove('hidden');
            if (forgotNeutralMsg) forgotNeutralMsg.style.display = 'none';
            if (forgotIdentifierInput) {
                forgotIdentifierInput.value = userIdInput.value.trim();
                forgotIdentifierInput.focus();
            }
        });
    }

    if (backToSigninLink && forgotPasswordForm && loginForm) {
        backToSigninLink.addEventListener('click', (e) => {
            e.preventDefault();
            forgotPasswordForm.style.display = 'none';
            loginForm.style.display = 'block';
            if (forgotNeutralMsg) forgotNeutralMsg.style.display = 'none';
        });
    }

    if (forgotPasswordForm) {
        forgotPasswordForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const identifier = forgotIdentifierInput.value.trim();
            if (!identifier) {
                showAlert('Please enter your User ID or Email Address.', 'warning');
                forgotIdentifierInput.focus();
                return;
            }
            forgotBtn.disabled = true;
            forgotBtn.querySelector('.btn-text').textContent = 'Sending...';
            forgotBtn.querySelector('.spinner')?.classList.remove('hidden');

            try {
                await fetch(`${API_ORIGIN}/api/auth/forgot-password`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ identifier })
                });
            } catch (_) {
            } finally {
                forgotBtn.disabled = false;
                forgotBtn.querySelector('.btn-text').textContent = 'Send Reset Link';
                forgotBtn.querySelector('.spinner')?.classList.add('hidden');
                if (forgotNeutralMsg) forgotNeutralMsg.style.display = 'block';
            }
        });
    }

    let isSubmitting = false;

    async function performSignIn(userId, password) {
        if (isSubmitting) return;
        isSubmitting = true;
        if (loginBtn) {
            loginBtn.disabled = true;
            loginBtn.querySelector('.btn-text').textContent = 'Signing in...';
            loginBtn.querySelector('.spinner')?.classList.remove('hidden');
        }
        if (demoBtn) demoBtn.disabled = true;

        try {
            verifyBackendConnection().catch(() => {});
            const result = await loginUser(userId, password, { timeout: 90000 });
            if (result.success) {
                redirectBasedOnRole(result.role);
            } else {
                handleError(result.message || 'Invalid User ID or password.');
            }
        } catch (_) {
            handleError('Unable to reach the server. Check that the backend is running.');
        } finally {
            if (!document.querySelector('.alert.alert-success')) {
                isSubmitting = false;
                if (loginBtn) {
                    loginBtn.disabled = false;
                    loginBtn.querySelector('.btn-text').textContent = 'Sign In';
                    loginBtn.querySelector('.spinner')?.classList.add('hidden');
                }
                if (demoBtn) demoBtn.disabled = false;
            }
        }
    }

    if (demoBtn) {
        demoBtn.addEventListener('click', () => {
            performSignIn('demo', '');
        });
    }

    loginForm?.addEventListener('submit', async (e) => {
        e.preventDefault();
        const userId = userIdInput.value.trim();
        const password = passwordInput.value;
        const isDemo = userId.toLowerCase() === 'demo' || userId.toLowerCase() === 'demo@axentra.io';

        if (!userId) {
            showAlert('Please enter your User ID or Email', 'warning');
            userIdInput.focus();
            return;
        }
        if (!isDemo && !password) {
            showAlert('Please enter your password', 'warning');
            passwordInput.focus();
            return;
        }

        if (rememberMeCheckbox && rememberMeCheckbox.checked) {
            localStorage.setItem('rememberedUserId', userId);
        } else {
            localStorage.removeItem('rememberedUserId');
        }

        await performSignIn(userId, isDemo ? '' : password);
    });

    function handleError(message) {
        isSubmitting = false;
        if (loginBtn) {
            loginBtn.disabled = false;
            loginBtn.querySelector('.btn-text').textContent = 'Sign In';
            loginBtn.querySelector('.spinner')?.classList.add('hidden');
        }
        if (demoBtn) demoBtn.disabled = false;
        showAlert(message, 'error');
    }
});
