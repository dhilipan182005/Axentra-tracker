/**
 * JJCET Attendance Management System — Login Controller
 */

import { loginUser, redirectBasedOnRole } from './auth.js';
import { showAlert } from './alerts.js';
import { verifyBackendConnection } from './api.js';
import { SUPPORT_EMAIL } from './config.js';

document.addEventListener('DOMContentLoaded', () => {

    // Configure support link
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
        showAlert('Session expired. Please login again.', 'error');
    } else if (urlParams.get('reason') === 'unauthorized') {
        showAlert('Your session has ended. Please login again.', 'error');
    }

    const loginForm = document.getElementById('login-form');
    const loginBtn = document.getElementById('login-btn');
    const togglePasswordBtn = document.getElementById('toggle-password');
    const passwordInput = document.getElementById('password');
    const rememberMeCheckbox = document.getElementById('remember-me');
    const userIdInput = document.getElementById('userId');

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

    if (togglePasswordBtn) {
        togglePasswordBtn.addEventListener('click', (e) => {
            e.preventDefault();
            const isPassword = passwordInput.type === 'password';
            passwordInput.type = isPassword ? 'text' : 'password';
            togglePasswordBtn.style.color = isPassword ? '#60a5fa' : '#64748b';
        });
    }

    // Toggle between Sign In and Forgot Password forms in the same card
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
            forgotBtn.querySelector('.spinner').classList.remove('hidden');

            try {
                await fetch('/api/auth/forgot-password', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ identifier })
                });
            } catch (err) {
                // Return neutral response regardless of server error
            } finally {
                forgotBtn.disabled = false;
                forgotBtn.querySelector('.btn-text').textContent = 'Send Reset Link';
                forgotBtn.querySelector('.spinner').classList.add('hidden');
                if (forgotNeutralMsg) {
                    forgotNeutralMsg.style.display = 'block';
                }
            }
        });
    }

    let isSubmitting = false;
    let loginAbortController = null;

    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();

        if (isSubmitting) return;

        const userId = userIdInput.value.trim();
        const password = passwordInput.value;

        if (!userId && !password) {
            showAlert('Please enter User ID / Email and Password', 'warning');
            userIdInput.focus();
            return;
        } else if (!userId) {
            showAlert('Please enter User ID or Email', 'warning');
            userIdInput.focus();
            return;
        } else if (!password) {
            showAlert('Please enter your password', 'warning');
            passwordInput.focus();
            return;
        }

        if (rememberMeCheckbox && rememberMeCheckbox.checked) {
            localStorage.setItem('rememberedUserId', userId);
        } else {
            localStorage.removeItem('rememberedUserId');
        }

        isSubmitting = true;
        loginBtn.disabled = true;
        loginBtn.querySelector('.btn-text').textContent = 'Signing in...';
        loginBtn.querySelector('.spinner').classList.remove('hidden');

        const slowLoadTimer = setTimeout(() => {
            if (isSubmitting) {
                loginBtn.querySelector('.btn-text').textContent = 'Still signing you in...';
            }
        }, 15000);

        loginAbortController = new AbortController();

        try {
            verifyBackendConnection().catch(() => {});

            const result = await loginUser(userId, password, {
                signal: loginAbortController.signal,
                timeout: 90000
            });

            if (result.success) {
                redirectBasedOnRole(result.role);
            } else {
                handleError('Invalid User ID or password.');
            }
        } catch (error) {
            handleError('Unable to reach the server. Check that the backend is running.');
        } finally {
            clearTimeout(slowLoadTimer);
            if (!document.querySelector('.alert.alert-success')) {
                isSubmitting = false;
                loginBtn.disabled = false;
                loginBtn.querySelector('.btn-text').textContent = 'Sign In';
                loginBtn.querySelector('.spinner').classList.add('hidden');
            }
        }
    });

    function handleError(message) {
        isSubmitting = false;
        loginBtn.disabled = false;
        loginBtn.querySelector('.btn-text').textContent = 'Sign In';
        loginBtn.querySelector('.spinner').classList.add('hidden');
        showAlert(message, 'error');
    }
});
