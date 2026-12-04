import api from './api.js';
import { showMessage, showToast, escapeHTML, extractArray } from './utils.js';

document.addEventListener('DOMContentLoaded', () => {
    const deptSelect = document.getElementById('r-dept');
    const batchSelect = document.getElementById('r-batch');
    const form = document.getElementById('registration-form');
    const submitBtn = document.getElementById('registration-submit-btn');

    let allBatches = [];

    function labels() {
        const org = window.AxentraLayout?.getOrg() || {};
        return {
            unit: org.unitLabel || 'Department',
            cohort: org.cohortLabel || 'Batch',
            member: org.memberLabel || 'Student'
        };
    }

    async function loadDepartments() {
        try {
            const res = await api.get('/admin/departments');
            const depts = extractArray(res).filter(d => d.active !== false);
            const { unit } = labels();
            deptSelect.innerHTML = `<option value="">Select ${escapeHTML(unit)}</option>` +
                depts.map(d => `<option value="${d.id}">${escapeHTML(d.name)}</option>`).join('');
        } catch (e) {
            console.error('Failed to load organizational units:', e);
            showMessage('registration-message', 'Could not load units. Please refresh the page.', 'error');
        }
    }

    async function loadBatches() {
        try {
            const res = await api.get('/admin/batches/detailed');
            allBatches = extractArray(res).filter(b => b.active !== false);
        } catch (e) {
            console.error('Failed to load cohorts:', e);
        }
    }

    function refreshBatchOptions() {
        const deptId = deptSelect.value;
        const { unit, cohort } = labels();
        if (!deptId) {
            batchSelect.innerHTML = `<option value="">Select ${escapeHTML(unit)} first</option>`;
            batchSelect.disabled = true;
            return;
        }
        const filtered = allBatches.filter(b => {
            if (Array.isArray(b.departmentIds) && b.departmentIds.length > 0) {
                return b.departmentIds.some(id => String(id) === String(deptId));
            }
            if (Array.isArray(b.batchDepartments) && b.batchDepartments.length > 0) {
                return b.batchDepartments.some(bd => String(bd.department?.id ?? bd.departmentId) === String(deptId));
            }
            return String(b.department?.id ?? b.departmentId) === String(deptId);
        });
        batchSelect.disabled = false;
        batchSelect.innerHTML = filtered.length
            ? `<option value="">Select ${escapeHTML(cohort)}</option>` + filtered.map(b => `<option value="${b.id}">${escapeHTML(b.name)}</option>`).join('')
            : `<option value="">No ${escapeHTML(cohort.toLowerCase())} entries for this ${escapeHTML(unit.toLowerCase())}</option>`;
    }

    deptSelect.addEventListener('change', refreshBatchOptions);

    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const name = document.getElementById('r-name').value.trim();
        const registerNumber = document.getElementById('r-register-number').value.trim().toUpperCase();
        const departmentId = parseInt(deptSelect.value, 10);
        const batchId = parseInt(batchSelect.value, 10);

        if (!name || !registerNumber || isNaN(departmentId) || isNaN(batchId)) {
            showToast('Please fill in all required fields.', 'warning');
            return;
        }

        const payload = {
            name,
            registerNumber,
            departmentId,
            batchIds: [batchId],
            year: 1,
            gender: null,
            hosteller: false,
            eveningClassEnabled: false,
            active: true
        };

        submitBtn.disabled = true;
        try {
            const { member } = labels();
            await api.post('/admin/students', payload);
            showToast(`✓ ${member} registered successfully`, 'success');
            form.reset();
            refreshBatchOptions();
        } catch (err) {
            showToast(err.message || 'Failed to register member', 'error');
        } finally {
            submitBtn.disabled = false;
        }
    });

    loadDepartments();
    loadBatches();
});
