/**
 * JJCET Attendance Management System — Simple Student Registration
 *
 * Deliberately minimal: Name, Register Number, Department, Batch.
 * This is step one of the "simple fixed form now, full Google-Forms-style
 * builder later" plan. It reuses the existing, already-working
 * POST /admin/students endpoint (the same one the fuller "Register New
 * Student" admin form uses) rather than introducing a new backend contract.
 *
 * ASSUMPTION: the backend's Student creation endpoint currently requires a
 * "year" field (see handleCreateStudent in admin.js). Since Year isn't one
 * of the four agreed fields, this page defaults it to 1. If that's wrong,
 * either relax the backend validation or add a 5th field here.
 */
import api from './api.js';
import { showMessage, showToast, escapeHTML, extractArray } from './utils.js';

document.addEventListener('DOMContentLoaded', () => {
    const deptSelect = document.getElementById('r-dept');
    const batchSelect = document.getElementById('r-batch');
    const form = document.getElementById('registration-form');
    const submitBtn = document.getElementById('registration-submit-btn');

    let allBatches = [];

    async function loadDepartments() {
        try {
            const res = await api.get('/admin/departments');
            const depts = extractArray(res).filter(d => d.active !== false);
            deptSelect.innerHTML = '<option value="">Select Department</option>' +
                depts.map(d => `<option value="${d.id}">${escapeHTML(d.name)}</option>`).join('');
        } catch (e) {
            console.error('Failed to load departments:', e);
            showMessage('registration-message', 'Could not load departments. Please refresh the page.', 'error');
        }
    }

    async function loadBatches() {
        try {
            const res = await api.get('/admin/batches');
            allBatches = extractArray(res).filter(b => b.active !== false);
        } catch (e) {
            console.error('Failed to load batches:', e);
        }
    }

    function refreshBatchOptions() {
        const deptId = deptSelect.value;
        if (!deptId) {
            batchSelect.innerHTML = '<option value="">Select Department first</option>';
            batchSelect.disabled = true;
            return;
        }
        const filtered = allBatches.filter(b => String(b.department?.id ?? b.departmentId) === String(deptId));
        batchSelect.disabled = false;
        batchSelect.innerHTML = filtered.length
            ? '<option value="">Select Batch</option>' + filtered.map(b => `<option value="${b.id}">${escapeHTML(b.name)}</option>`).join('')
            : '<option value="">No batches for this department</option>';
    }

    deptSelect.addEventListener('change', refreshBatchOptions);

    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const name = document.getElementById('r-name').value.trim();
        const registerNumber = document.getElementById('r-register-number').value.trim().toUpperCase();
        const departmentId = parseInt(deptSelect.value, 10);
        const batchId = parseInt(batchSelect.value, 10);

        if (!name || !registerNumber || isNaN(departmentId) || isNaN(batchId)) {
            showToast('Please fill in all fields.', 'warning');
            return;
        }

        const payload = {
            name: name,
            registerNumber: registerNumber,
            departmentId: departmentId,
            batchId: batchId,
            year: 1, // see ASSUMPTION note at top of file
            gender: null,
            hosteller: false,
            eveningClassEnabled: false,
            active: true
        };

        submitBtn.disabled = true;
        try {
            await api.post('/admin/students', payload);
            showToast('✓ Student registered successfully', 'success');
            form.reset();
            refreshBatchOptions();
        } catch (err) {
            showToast(err.message || 'Failed to register student', 'error');
        } finally {
            submitBtn.disabled = false;
        }
    });

    loadDepartments();
    loadBatches();
});
