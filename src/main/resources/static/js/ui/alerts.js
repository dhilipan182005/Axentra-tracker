// ============================================================================
// JJCET Attendance ERP — Shared Alerts & Confirmation Component (Section 3 & 9)
// Single shared component used everywhere. Top-centre position, no stacking,
// 150ms fade, 2px navy countdown progress bar, pause on hover, Cancel button.
// ============================================================================

let currentAlertTimer = null;
let currentAlertStartTime = null;
let currentAlertRemainingMs = null;
let currentAlertEl = null;
let currentProgressAnimFrame = null;
let currentTotalDuration = 5000;

function ensureAlertContainer() {
    let container = document.getElementById('alert-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'alert-container';
        document.body.appendChild(container);
    }
    // Top-centre, just below the 64px header bar
    container.style.position = 'fixed';
    container.style.top = '72px';
    container.style.left = '50%';
    container.style.transform = 'translateX(-50%)';
    container.style.zIndex = '100000';
    container.style.width = 'calc(100% - 32px)';
    container.style.maxWidth = '520px';
    container.style.pointerEvents = 'none';
    container.style.display = 'flex';
    container.style.flexDirection = 'column';
    container.style.alignItems = 'center';
    return container;
}

/**
 * Show a top-centre, non-stacking alert.
 * @param {Object|string} options - { type: 'success'|'info'|'warning'|'error', message: string, duration?: number } or message string
 * @param {string} [legacyType='info'] - Fallback type if called with (message, type)
 */
export function showAlert(options, legacyType = 'info') {
    let type = 'info';
    let message = '';
    let duration = null;

    if (typeof options === 'string') {
        message = options;
        type = legacyType || 'info';
    } else if (options && typeof options === 'object') {
        type = options.type || 'info';
        message = options.message || '';
        duration = options.duration;
    }

    if (!message) return;

    // Determine duration: explicit duration > cachedSetting ALERT_DURATION_SECONDS > default 5s
    if (typeof duration !== 'number' || duration <= 0) {
        let settingSec = 5;
        try {
            if (window.cachedSettings && window.cachedSettings.ALERT_DURATION_SECONDS) {
                settingSec = parseInt(window.cachedSettings.ALERT_DURATION_SECONDS, 10) || 5;
            }
        } catch (e) {}
        duration = settingSec * 1000;
    }
    currentTotalDuration = duration;
    currentAlertRemainingMs = duration;

    const container = ensureAlertContainer();

    // Remove any currently visible alert immediately (no stacking)
    dismissCurrentAlert(false);

    // Map icon & color per Section 3.3
    // Only the icon has colour (✓ #2E7D32, ! #B26A00, × #C62828, i #1E3A5F)
    let iconChar = 'ℹ';
    let iconColor = '#1E3A5F'; // info
    if (type === 'success') {
        iconChar = '✓';
        iconColor = '#2E7D32';
    } else if (type === 'warning') {
        iconChar = '!';
        iconColor = '#B26A00';
    } else if (type === 'error') {
        iconChar = '×';
        iconColor = '#C62828';
    }

    const alertBox = document.createElement('div');
    alertBox.className = `alert-box alert-${type}`;
    alertBox.setAttribute('role', 'alert');
    alertBox.style.pointerEvents = 'auto';
    alertBox.style.position = 'relative';
    alertBox.style.width = '100%';
    alertBox.style.maxWidth = '520px';
    alertBox.style.background = '#ffffff';
    alertBox.style.border = '1px solid #CCCCCC';
    alertBox.style.color = '#212121';
    alertBox.style.fontFamily = 'Arial, sans-serif';
    alertBox.style.fontSize = '14px';
    alertBox.style.borderRadius = '2px';
    alertBox.style.padding = '10px 14px';
    alertBox.style.boxSizing = 'border-box';
    alertBox.style.display = 'flex';
    alertBox.style.alignItems = 'center';
    alertBox.style.gap = '10px';
    alertBox.style.opacity = '0';
    alertBox.style.transition = 'opacity 150ms ease-in-out';
    alertBox.style.overflow = 'hidden';

    alertBox.innerHTML = `
        <span class="alert-icon" style="color: ${iconColor}; font-weight: bold; font-size: 16px; flex-shrink: 0; line-height: 1;">${iconChar}</span>
        <span class="alert-text" style="flex: 1; line-height: 1.4; color: #212121;">${escapeText(message)}</span>
        <button type="button" class="alert-cancel-btn" style="background: none; border: 1px solid #CCCCCC; border-radius: 2px; padding: 2px 8px; font-size: 12px; color: #555555; cursor: pointer; margin-left: 8px; font-family: Arial, sans-serif; flex-shrink: 0;">Cancel</button>
        <div class="alert-countdown-bar" style="position: absolute; bottom: 0; left: 0; height: 2px; background-color: #1E3A5F; width: 100%; transition: width 50ms linear;"></div>
    `;

    container.appendChild(alertBox);
    currentAlertEl = alertBox;

    // Trigger 150ms fade-in
    requestAnimationFrame(() => {
        alertBox.style.opacity = '1';
    });

    const progressBar = alertBox.querySelector('.alert-countdown-bar');
    const cancelBtn = alertBox.querySelector('.alert-cancel-btn');

    cancelBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        dismissCurrentAlert(true);
    });

    // Timing tracking with pause on hover
    let isPaused = false;
    currentAlertStartTime = Date.now();

    const updateProgress = () => {
        if (!alertBox.parentNode) return;
        if (!isPaused) {
            const elapsed = Date.now() - currentAlertStartTime;
            const remaining = Math.max(0, currentAlertRemainingMs - elapsed);
            const pct = (remaining / currentTotalDuration) * 100;
            if (progressBar) progressBar.style.width = `${pct}%`;

            if (remaining <= 0) {
                dismissCurrentAlert(true);
                return;
            }
        }
        currentProgressAnimFrame = requestAnimationFrame(updateProgress);
    };

    currentProgressAnimFrame = requestAnimationFrame(updateProgress);

    // Pause on hover, resume on leave
    alertBox.addEventListener('mouseenter', () => {
        if (!isPaused) {
            isPaused = true;
            const elapsed = Date.now() - currentAlertStartTime;
            currentAlertRemainingMs = Math.max(0, currentAlertRemainingMs - elapsed);
        }
    });

    alertBox.addEventListener('mouseleave', () => {
        if (isPaused) {
            isPaused = false;
            currentAlertStartTime = Date.now();
        }
    });
}

function dismissCurrentAlert(animate = true) {
    if (currentProgressAnimFrame) {
        cancelAnimationFrame(currentProgressAnimFrame);
        currentProgressAnimFrame = null;
    }
    if (currentAlertTimer) {
        clearTimeout(currentAlertTimer);
        currentAlertTimer = null;
    }
    const el = currentAlertEl;
    currentAlertEl = null;

    if (el && el.parentNode) {
        if (animate) {
            el.style.opacity = '0';
            setTimeout(() => {
                if (el.parentNode) el.parentNode.removeChild(el);
            }, 150);
        } else {
            el.parentNode.removeChild(el);
        }
    }
}

/**
 * Show a professional confirmation dialog (Section 9).
 * Same look as Section 3.3, centred with dim background.
 * "Cancel" (left) and "OK" (right). Does not auto-dismiss.
 * @param {Object} options - { message, okText, cancelText, promptInput }
 * @returns {Promise<boolean>}
 */
export function showConfirm(options = {}) {
    return new Promise((resolve) => {
        const message = options.message || 'Are you sure?';
        const okText = options.okText || 'OK';
        const cancelText = options.cancelText || 'Cancel';
        const promptInput = options.promptInput || null; // e.g. "DELETE" for permanent delete

        // Create overlay
        const overlay = document.createElement('div');
        overlay.className = 'confirm-dialog-overlay';
        overlay.style.position = 'fixed';
        overlay.style.top = '0';
        overlay.style.left = '0';
        overlay.style.width = '100vw';
        overlay.style.height = '100vh';
        overlay.style.background = 'rgba(0, 0, 0, 0.45)';
        overlay.style.zIndex = '100005';
        overlay.style.display = 'flex';
        overlay.style.alignItems = 'center';
        overlay.style.justifyContent = 'center';
        overlay.style.padding = '16px';
        overlay.style.boxSizing = 'border-box';
        overlay.style.opacity = '0';
        overlay.style.transition = 'opacity 150ms ease-in-out';

        const dialog = document.createElement('div');
        dialog.className = 'confirm-dialog-box';
        dialog.style.background = '#ffffff';
        dialog.style.border = '1px solid #CCCCCC';
        dialog.style.borderRadius = '2px';
        dialog.style.color = '#212121';
        dialog.style.fontFamily = 'Arial, sans-serif';
        dialog.style.fontSize = '14px';
        dialog.style.width = '100%';
        dialog.style.maxWidth = '520px';
        dialog.style.padding = '20px';
        dialog.style.boxSizing = 'border-box';
        dialog.style.boxShadow = 'none';

        let inputHtml = '';
        if (promptInput) {
            inputHtml = `
                <div style="margin-top: 14px;">
                    <input type="text" id="confirm-prompt-field" class="form-control" placeholder="Type ${escapeText(promptInput)} to confirm" style="width: 100%; padding: 6px 10px; font-size: 13px; border: 1px solid #CCCCCC; border-radius: 2px; box-sizing: border-box;">
                    <div id="confirm-prompt-error" style="color: #C62828; font-size: 12px; margin-top: 4px; display: none;"></div>
                </div>
            `;
        }

        dialog.innerHTML = `
            <div style="line-height: 1.5; color: #212121; margin-bottom: 16px;">${escapeText(message)}</div>
            ${inputHtml}
            <div style="display: flex; justify-content: flex-end; gap: 10px; margin-top: 20px;">
                <button type="button" id="confirm-btn-cancel" style="background: #ffffff; border: 1px solid #CCCCCC; border-radius: 2px; padding: 6px 16px; font-size: 13px; font-family: Arial, sans-serif; color: #555555; cursor: pointer;">${escapeText(cancelText)}</button>
                <button type="button" id="confirm-btn-ok" style="background: #1E3A5F; border: 1px solid #1E3A5F; border-radius: 2px; padding: 6px 18px; font-size: 13px; font-family: Arial, sans-serif; color: #ffffff; font-weight: 600; cursor: pointer;">${escapeText(okText)}</button>
            </div>
        `;

        overlay.appendChild(dialog);
        document.body.appendChild(overlay);

        requestAnimationFrame(() => {
            overlay.style.opacity = '1';
        });

        const inputEl = dialog.querySelector('#confirm-prompt-field');
        if (inputEl) inputEl.focus();

        const cleanup = (result) => {
            overlay.style.opacity = '0';
            setTimeout(() => {
                if (overlay.parentNode) overlay.parentNode.removeChild(overlay);
            }, 150);
            resolve(result);
        };

        const cancelBtn = dialog.querySelector('#confirm-btn-cancel');
        const okBtn = dialog.querySelector('#confirm-btn-ok');

        cancelBtn.addEventListener('click', () => cleanup(false));

        okBtn.addEventListener('click', () => {
            if (promptInput) {
                const val = inputEl ? inputEl.value.trim() : '';
                if (val !== promptInput) {
                    const errEl = dialog.querySelector('#confirm-prompt-error');
                    if (errEl) {
                        errEl.textContent = `Please type "${promptInput}" exactly to confirm.`;
                        errEl.style.display = 'block';
                    }
                    if (inputEl) inputEl.focus();
                    return;
                }
            }
            cleanup(true);
        });

        overlay.addEventListener('click', (e) => {
            if (e.target === overlay) cleanup(false);
        });

        const keyHandler = (e) => {
            if (e.key === 'Escape') {
                document.removeEventListener('keydown', keyHandler);
                cleanup(false);
            } else if (e.key === 'Enter') {
                document.removeEventListener('keydown', keyHandler);
                okBtn.click();
            }
        };
        document.addEventListener('keydown', keyHandler);
    });
}

function escapeText(str) {
    if (!str) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}

// Global exposure for backward-compatibility and vanilla script tags
window.showAlert = showAlert;
window.showConfirm = showConfirm;
