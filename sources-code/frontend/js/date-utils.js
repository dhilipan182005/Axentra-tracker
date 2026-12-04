(function (global) {
    'use strict';

    function toDate(value) {
        if (value === null || value === undefined || value === '') return null;
        const d = value instanceof Date ? value : new Date(value);
        return isNaN(d.getTime()) ? null : d;
    }

    function isDateOnly(value) {

        return typeof value === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(value);
    }

    function toLocalDateOnly(value) {
        const [y, m, d] = value.split('-').map(Number);
        return new Date(y, m - 1, d);
    }

    function formatDate(value) {
        if (value === null || value === undefined || value === '') return '—';
        const d = isDateOnly(value) ? toLocalDateOnly(value) : toDate(value);
        if (!d) return '—';
        return d.toLocaleDateString('en-GB', { day: 'numeric', month: 'long', year: 'numeric' });
    }

    function formatDateTime(value) {
        const d = toDate(value);
        if (!d) return '—';
        return d.toLocaleDateString('en-GB', { day: 'numeric', month: 'long', year: 'numeric' })
            + ', ' + d.toLocaleTimeString('en-US', { hour: 'numeric', minute: '2-digit', hour12: true });
    }

    function formatRelative(value) {
        const d = toDate(value);
        if (!d) return '—';
        const now = new Date();
        const diffMs = now.getTime() - d.getTime();

        if (diffMs < 0 && diffMs > -60000) return 'Just now';
        if (diffMs < 0) return formatDateTime(value);

        const diffSec = Math.floor(diffMs / 1000);
        if (diffSec < 60) return 'Just now';
        const diffMin = Math.floor(diffSec / 60);
        if (diffMin < 60) return diffMin + (diffMin === 1 ? ' minute ago' : ' minutes ago');
        const diffHr = Math.floor(diffMin / 60);
        if (diffHr < 24) return diffHr + (diffHr === 1 ? ' hour ago' : ' hours ago');

        const startOfToday = new Date(now.getFullYear(), now.getMonth(), now.getDate());
        const startOfValueDay = new Date(d.getFullYear(), d.getMonth(), d.getDate());
        const dayDiff = Math.round((startOfToday - startOfValueDay) / 86400000);

        if (dayDiff === 0) return 'Today';
        if (dayDiff === 1) return 'Yesterday';
        if (dayDiff > 1 && dayDiff < 7) return dayDiff + ' days ago';

        return formatDate(value);
    }

    function formatUpdated(value) {
        const rel = formatRelative(value);
        if (rel === '—') return '—';
        if (rel === 'Today' || rel === 'Yesterday' || /ago$/.test(rel)) return 'Updated ' + rel.charAt(0).toLowerCase() + rel.slice(1);
        return 'Updated on ' + rel;
    }

    function formatStarted(value) {
        const d = toDate(value);
        if (!d) return '—';
        const time = d.toLocaleTimeString('en-US', { hour: 'numeric', minute: '2-digit', hour12: true });
        const rel = formatRelative(value);
        if (rel === 'Today') return 'Started today at ' + time;
        if (rel === 'Yesterday') return 'Started yesterday at ' + time;
        return 'Started on ' + formatDate(value) + ' at ' + time;
    }

    global.DateUtils = { formatDate, formatDateTime, formatRelative, formatUpdated, formatStarted };
})(window);

export const { formatDate, formatDateTime, formatRelative, formatUpdated, formatStarted } = window.DateUtils;
