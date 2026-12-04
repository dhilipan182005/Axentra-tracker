import { API_BASE_URL as CONFIG_API_BASE_URL } from './config.js';

const THEME_STORAGE_KEY = 'axentra_theme';
const INITIAL_LOADED_KEY = 'axentra_initial_loaded';

function esc(str) {
    if (str === null || str === undefined) return '';
    return String(str).replace(/[&<>"']/g, (ch) => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    }[ch]));
}

function getApiBase() {
    if (CONFIG_API_BASE_URL) {
        return CONFIG_API_BASE_URL;
    }
    if (window.APP_CONFIG && window.APP_CONFIG.API_BASE_URL) {
        return window.APP_CONFIG.API_BASE_URL;
    }
    const origin = window.location.origin;
    if (origin && origin !== 'null' && !origin.startsWith('file://')) {
        return `${origin}/api`;
    }
    return '/api';
}

function axentraLogoSvg(size = 26) {
    return `
    <svg width="${size}" height="${size}" viewBox="0 0 32 32" fill="none" xmlns="http://www.w3.org/2000/svg" style="flex-shrink:0;display:block;" aria-hidden="true">
        <rect width="32" height="32" rx="8" fill="#2563EB"/>
        <path d="M10.5 22.5L16 8.5L21.5 22.5H18.9L17.7 19.2H14.3L13.1 22.5H10.5ZM14.95 17H17.05L16 14.05L14.95 17Z" fill="#FFFFFF"/>
    </svg>`;
}

const initialTheme = localStorage.getItem(THEME_STORAGE_KEY) === 'dark' ? 'dark' : 'light';
document.documentElement.setAttribute('data-theme', initialTheme);

let loaderEl = null;

function create3DLoader() {
    if (loaderEl && document.body.contains(loaderEl)) return loaderEl;
    const existing = document.getElementById('axentra-loader');
    if (existing) {
        loaderEl = existing;
        return existing;
    }
    const el = document.createElement('div');
    el.id = 'axentra-loader';
    el.className = 'ax-loader-overlay';
    el.setAttribute('role', 'status');
    el.setAttribute('aria-live', 'polite');
    el.innerHTML = `
        <div class="ax-loader-3d-stage">
            <div class="ax-loader-3d-shield">
                <div class="ax-loader-3d-facet ax-loader-3d-back"></div>
                <div class="ax-loader-3d-facet ax-loader-3d-front">
                    <svg width="28" height="28" viewBox="0 0 32 32" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
                        <path d="M10.5 22.5L16 8.5L21.5 22.5H18.9L17.7 19.2H14.3L13.1 22.5H10.5ZM14.95 17H17.05L16 14.05L14.95 17Z" fill="#FFFFFF"/>
                    </svg>
                </div>
            </div>
        </div>
        <div class="ax-loader-label" id="ax-loader-text">Loading Axentra™ workspace...</div>
    `;
    document.body.prepend(el);
    loaderEl = el;
    return el;
}

window.AxentraLoader = {
    show(label = 'Loading Axentra™ workspace...') {
        if (!document.body) return;

        if (sessionStorage.getItem(INITIAL_LOADED_KEY) === '1') return;
        const overlay = create3DLoader();
        const textEl = overlay.querySelector('#ax-loader-text');
        if (textEl) textEl.textContent = label;
        overlay.classList.remove('hidden-loader');
    },
    hide() {
        sessionStorage.setItem(INITIAL_LOADED_KEY, '1');
        const overlay = document.getElementById('axentra-loader') || loaderEl;
        if (overlay) {
            overlay.classList.add('hidden-loader');
        }
    }
};

function rethemeCharts(theme) {
    if (!window.Chart) return;
    const isDark = theme === 'dark';
    const textColor = isDark ? '#D1D5DB' : '#475569';
    const gridColor = isDark ? 'rgba(255, 255, 255, 0.08)' : 'rgba(15, 23, 42, 0.06)';

    Chart.defaults.color = textColor;
    Chart.defaults.borderColor = gridColor;

    if (Chart.instances) {
        const list = typeof Chart.instances.values === 'function'
            ? Array.from(Chart.instances.values())
            : Object.values(Chart.instances);
        list.forEach((chart) => {
            if (!chart || !chart.options) return;
            if (chart.options.plugins?.legend?.labels) chart.options.plugins.legend.labels.color = textColor;
            if (chart.options.plugins?.title) chart.options.plugins.title.color = textColor;
            if (chart.options.scales) {
                Object.values(chart.options.scales).forEach((scale) => {
                    if (scale.ticks) scale.ticks.color = textColor;
                    if (scale.grid) scale.grid.color = gridColor;
                });
            }
            try { chart.update('none'); } catch (_) {}
        });
    }
}

function setTheme(theme) {
    const normalized = theme === 'dark' ? 'dark' : 'light';
    document.documentElement.setAttribute('data-theme', normalized);
    localStorage.setItem(THEME_STORAGE_KEY, normalized);

    const btn = document.getElementById('ax-theme-toggle-btn');
    if (btn) {
        btn.innerHTML = normalized === 'dark' ? '☀ Light' : '☾ Dark';
        btn.setAttribute('aria-pressed', normalized === 'dark' ? 'true' : 'false');
    }
    rethemeCharts(normalized);
    window.dispatchEvent(new CustomEvent('axentra:theme-changed', { detail: { theme: normalized } }));
}

const defaultOrgConfig = {
    orgCode: 'AXW01',
    orgName: 'Axentra Workspace',
    orgType: 'ORGANIZATION',
    unitLabel: 'Department',
    cohortLabel: 'Batch',
    groupLabel: 'Section',
    memberLabel: 'Member',
    operatorLabel: 'User',
    adminRoleLabel: 'Admin',
    coAdminRoleLabel: 'Co-Admin',
    userRoleLabel: 'User',
    idFormatPrefix: 'AXN'
};

const state = {
    org: { ...defaultOrgConfig },
    profile: null,
    readyPromise: null
};

function getRoleDisplayName(role, org) {
    const cfg = org || state.org || defaultOrgConfig;
    const upper = String(role || '').toUpperCase();
    if (upper === 'ADMIN') return cfg.adminRoleLabel || 'Admin';
    if (upper === 'CO_ADMIN') return cfg.coAdminRoleLabel || 'Co-Admin';
    return cfg.userRoleLabel || cfg.operatorLabel || 'User';
}

function applyOrgLabelsToDom(org) {
    if (!org) return;
    document.querySelectorAll('[data-ax-org-name]').forEach((el) => {
        el.textContent = org.orgName || defaultOrgConfig.orgName;
    });
    document.querySelectorAll('[data-ax-label]').forEach((el) => {
        const key = el.getAttribute('data-ax-label');
        const map = {
            department: org.unitLabel || 'Department',
            unit: org.unitLabel || 'Department',
            batch: org.cohortLabel || 'Batch',
            cohort: org.cohortLabel || 'Batch',
            section: org.groupLabel || 'Section',
            group: org.groupLabel || 'Section',
            student: org.memberLabel || 'Member',
            member: org.memberLabel || 'Member',
            teacher: org.operatorLabel || 'User',
            operator: org.operatorLabel || 'User',
            adminRole: org.adminRoleLabel || 'Admin',
            coAdminRole: org.coAdminRoleLabel || 'Co-Admin',
            userRole: org.userRoleLabel || 'User'
        };
        if (map[key]) el.textContent = map[key];
    });
}

function renderTopBar() {
    let mount = document.getElementById('axentra-top-floor');
    if (!mount) {
        mount = document.createElement('div');
        mount.id = 'axentra-top-floor';
        document.body.prepend(mount);
    }

    const org = state.org || defaultOrgConfig;
    const profile = state.profile;
    const storedRole = (profile?.role || localStorage.getItem('userRole') || '').toUpperCase();
    const storedName = profile?.fullName || profile?.name || profile?.username || localStorage.getItem('userId') || '';
    const roleDisplay = profile?.roleDisplayName
        || localStorage.getItem('roleDisplayName')
        || (storedRole ? getRoleDisplayName(storedRole, org) : '');

    const currentTheme = document.documentElement.getAttribute('data-theme') || 'light';
    const currentPath = window.location.pathname.toLowerCase();
    const isAdminPage = currentPath.includes('admin-dashboard');
    const isTeacherPage = currentPath.includes('teacher-dashboard');
    const hasSidebar = Boolean(document.querySelector('.dashboard-sidebar'));

    const canSwitchToTeacher = Boolean(
        profile && (profile.role === 'ADMIN' || (profile.role === 'CO_ADMIN' && profile.operatorModeEnabled))
    );
    const canSwitchToAdmin = Boolean(
        profile && (profile.role === 'ADMIN' || profile.role === 'CO_ADMIN')
    );

    let switcherLink = '';
    if (isAdminPage && canSwitchToTeacher) {
        switcherLink = `<a href="/teacher-dashboard.html" class="ax-nav-pill ax-nav-pill-accent" title="Switch to Attendance View">Attendance View</a>`;
    } else if (isTeacherPage && canSwitchToAdmin) {
        switcherLink = `<a href="/admin-dashboard.html" class="ax-nav-pill ax-nav-pill-accent" title="Switch to Admin Console">Admin Console</a>`;
    }

    const userSection = storedName
        ? `
            ${switcherLink}
            <button type="button" id="ax-theme-toggle-btn" class="ax-nav-pill" aria-pressed="${currentTheme === 'dark' ? 'true' : 'false'}">
                ${currentTheme === 'dark' ? '☀ Light' : '☾ Dark'}
            </button>
            <div class="ax-user-chip">
                <span class="ax-user-chip-name">${esc(storedName)}</span>
                ${roleDisplay ? `<span class="ax-role-tag">${esc(roleDisplay)}</span>` : ''}
            </div>
            <button type="button" id="ax-layout-logout-btn" class="ax-signout-btn">Logout</button>`
        : `
            <button type="button" id="ax-theme-toggle-btn" class="ax-nav-pill" aria-pressed="${currentTheme === 'dark' ? 'true' : 'false'}">
                ${currentTheme === 'dark' ? '☀ Light' : '☾ Dark'}
            </button>
            <a href="/login.html" class="ax-nav-pill ax-nav-pill-accent">Sign In</a>`;

    mount.innerHTML = `
    <header class="ax-topbar" role="banner">
        <div class="ax-topbar-inner">
            <div class="ax-topbar-left">
                ${hasSidebar ? `
                <button type="button" id="ax-sidebar-hamburger" class="ax-sidebar-hamburger" aria-label="Toggle Menu">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <line x1="3" y1="6" x2="21" y2="6"></line>
                        <line x1="3" y1="12" x2="21" y2="12"></line>
                        <line x1="3" y1="18" x2="21" y2="18"></line>
                    </svg>
                </button>` : ''}
                <a href="/index.html" class="ax-brand-link">
                    ${axentraLogoSvg(26)}
                    <span class="ax-brand-wordmark">Axentra™</span>
                </a>
                <span class="ax-org-pill" data-ax-org-name>${esc(org.orgName || 'Axentra Workspace')}</span>
            </div>
            <div class="ax-topbar-right">
                ${userSection}
            </div>
        </div>
    </header>`;

    document.getElementById('ax-sidebar-hamburger')?.addEventListener('click', () => {
        document.querySelector('.dashboard-sidebar')?.classList.toggle('sidebar-open');
    });

    document.getElementById('ax-theme-toggle-btn')?.addEventListener('click', () => {
        const next = document.documentElement.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
        setTheme(next);
    });

    document.getElementById('ax-layout-logout-btn')?.addEventListener('click', async () => {
        try {
            const { logoutUser } = await import('./auth.js');
            await logoutUser();
        } catch (_) {
            localStorage.clear();
            window.location.href = '/login.html';
        }
    });
}

function renderMinimalFooter() {
    let mount = document.getElementById('axentra-down-floor');
    if (!mount) {
        mount = document.createElement('div');
        mount.id = 'axentra-down-floor';
        document.body.appendChild(mount);
    }

    mount.innerHTML = `
    <footer class="ax-footer" role="contentinfo">
        <div class="ax-footer-inner">
            <div class="ax-footer-left">
                ${axentraLogoSvg(18)}
                <span>© 2026 Axentra™</span>
            </div>
            <div class="ax-footer-right">
                <span style="display:inline-flex;align-items:center;gap:6px;">
                    <span class="ax-status-dot"></span>
                    <span>System Operational</span>
                </span>
            </div>
        </div>
    </footer>`;
}

async function initLayout() {
    if (state.readyPromise) return state.readyPromise;

    state.readyPromise = (async () => {
        try {
            const cachedOrg = JSON.parse(localStorage.getItem('axentra_org_config') || 'null');
            if (cachedOrg) state.org = { ...defaultOrgConfig, ...cachedOrg };
        } catch (_) {}

        renderTopBar();
        renderMinimalFooter();

        const apiBase = getApiBase();
        const token = localStorage.getItem('authToken') || localStorage.getItem('jwt_token');

        const orgPromise = fetch(`${apiBase}/org/config`, { cache: 'no-store' })
            .then(async (orgRes) => {
                if (!orgRes.ok) return;
                const orgPayload = await orgRes.json();
                state.org = { ...defaultOrgConfig, ...(orgPayload.data || orgPayload) };
                localStorage.setItem('axentra_org_config', JSON.stringify(state.org));
            })
            .catch(() => {});

        const mePromise = token
            ? fetch(`${apiBase}/auth/me`, {
                headers: { Authorization: `Bearer ${token}` },
                cache: 'no-store'
            }).then(async (meRes) => {
                if (!meRes.ok) return;
                const mePayload = await meRes.json();
                const profile = mePayload.data || mePayload;
                state.profile = profile;
                if (profile.organization) state.org = { ...state.org, ...profile.organization };
                if (profile.role) localStorage.setItem('userRole', profile.role);
                if (profile.username) localStorage.setItem('username', profile.username);
                if (profile.roleDisplayName) localStorage.setItem('roleDisplayName', profile.roleDisplayName);
                localStorage.setItem('operatorModeEnabled', String(Boolean(profile.operatorModeEnabled)));
                localStorage.setItem('userPermissions', JSON.stringify(profile.permissions || []));
            }).catch(() => {})
            : Promise.resolve();

        await Promise.allSettled([orgPromise, mePromise]);

        renderTopBar();
        renderMinimalFooter();
        applyOrgLabelsToDom(state.org);
        window.dispatchEvent(new CustomEvent('axentra:layout-ready', { detail: { org: state.org, profile: state.profile } }));
        return { org: state.org, profile: state.profile };
    })();

    return state.readyPromise;
}

window.AxentraLayout = {
    init: initLayout,
    getOrg: () => state.org,
    getProfile: () => state.profile,
    getRoleDisplayName: (role) => getRoleDisplayName(role, state.org),
    setOrganization(newOrg) {
        state.org = { ...state.org, ...newOrg };
        localStorage.setItem('axentra_org_config', JSON.stringify(state.org));
        renderTopBar();
        renderMinimalFooter();
        applyOrgLabelsToDom(state.org);
        window.dispatchEvent(new CustomEvent('axentra:layout-ready', { detail: { org: state.org, profile: state.profile } }));
    },
    setTheme,
    hasPermission(permKey) {
        const profile = state.profile;
        const role = (profile?.role || localStorage.getItem('userRole') || '').toUpperCase();
        if (role === 'ADMIN') return true;
        if (profile && Array.isArray(profile.permissions)) return profile.permissions.includes(permKey);
        try {
            const cached = JSON.parse(localStorage.getItem('userPermissions') || '[]');
            return Array.isArray(cached) && cached.includes(permKey);
        } catch (_) {
            return false;
        }
    }
};

document.addEventListener('DOMContentLoaded', () => {
    const path = window.location.pathname.toLowerCase();
    const isDashboard = path.includes('admin-dashboard') || path.includes('teacher-dashboard');
    if (isDashboard && sessionStorage.getItem(INITIAL_LOADED_KEY) !== '1') {
        window.AxentraLoader.show('Loading Axentra™ workspace...');
    }
    initLayout().finally(() => {
        setTimeout(() => window.AxentraLoader.hide(), 80);
    });
});
