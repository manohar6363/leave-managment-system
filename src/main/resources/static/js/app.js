/**
 * app.js
 * Client-side JavaScript for Leave Management System.
 * Handles:
 *   - Auth (login, register) via REST API calls
 *   - JWT storage in cookies
 *   - Leave application form submission
 *   - Manager approve/reject actions
 *   - UI feedback (loading states, alerts)
 */

// =============================================
// JWT Cookie Utilities
// =============================================

/**
 * Store JWT token in a browser cookie (24hr expiry).
 */
function setJwtCookie(token) {
    const expiryDate = new Date();
    expiryDate.setDate(expiryDate.getDate() + 1);
    document.cookie = `jwt=${token}; expires=${expiryDate.toUTCString()}; path=/; SameSite=Strict`;
}

/**
 * Read JWT token from cookies.
 */
function getJwtCookie() {
    const match = document.cookie.match(/(?:^|;\s*)jwt=([^;]*)/);
    return match ? match[1] : null;
}

/**
 * Clear JWT cookie (logout).
 */
function clearJwtCookie() {
    document.cookie = 'jwt=; expires=Thu, 01 Jan 1970 00:00:00 UTC; path=/;';
}

// =============================================
// Alert Helpers
// =============================================

/**
 * Display an alert message in the given container.
 * @param {string} containerId - Element ID to show alert in
 * @param {string} message     - Message text
 * @param {'error'|'success'|'info'} type - Alert type
 */
function showAlert(containerId, message, type = 'error') {
    const container = document.getElementById(containerId);
    if (!container) return;
    const icon = type === 'error' ? '⚠️' : type === 'success' ? '✅' : 'ℹ️';
    container.innerHTML = `<div class="alert alert-${type}">${icon} ${message}</div>`;
    container.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

/**
 * Clear alerts from the given container.
 */
function clearAlert(containerId) {
    const container = document.getElementById(containerId);
    if (container) container.innerHTML = '';
}

// =============================================
// Button Loading State
// =============================================

function setButtonLoading(btn, loading, originalText) {
    if (loading) {
        btn.disabled = true;
        btn.dataset.originalText = btn.innerHTML;
        btn.innerHTML = '<span class="spinner"></span> Please wait...';
    } else {
        btn.disabled = false;
        btn.innerHTML = originalText || btn.dataset.originalText;
    }
}

// =============================================
// LOGIN FORM
// =============================================

document.addEventListener('DOMContentLoaded', function () {
    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', async function (e) {
            e.preventDefault();
            clearAlert('alertBox');

            const username = document.getElementById('username').value.trim();
            const password = document.getElementById('password').value.trim();

            if (!username || !password) {
                showAlert('alertBox', 'Please enter both username and password.', 'error');
                return;
            }

            const btn = loginForm.querySelector('button[type="submit"]');
            setButtonLoading(btn, true);

            try {
                const response = await fetch('/api/auth/login', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ username, password })
                });

                const data = await response.json();

                if (response.ok && data.token) {
                    setJwtCookie(data.token);
                    showAlert('alertBox', 'Login successful! Redirecting...', 'success');

                    // Redirect based on role
                    setTimeout(() => {
                        if (data.role === 'MANAGER') {
                            window.location.href = '/manager/dashboard';
                        } else {
                            window.location.href = '/employee/dashboard';
                        }
                    }, 600);
                } else {
                    showAlert('alertBox', data.message || 'Invalid username or password.', 'error');
                    setButtonLoading(btn, false);
                }
            } catch (err) {
                showAlert('alertBox', 'Connection error. Please try again.', 'error');
                setButtonLoading(btn, false);
            }
        });
    }

    // =============================================
    // REGISTER FORM
    // =============================================

    const registerForm = document.getElementById('registerForm');
    if (registerForm) {
        registerForm.addEventListener('submit', async function (e) {
            e.preventDefault();
            clearAlert('alertBox');

            const username = document.getElementById('username').value.trim();
            const email    = document.getElementById('email').value.trim();
            const password = document.getElementById('password').value.trim();
            const role     = document.getElementById('role').value;

            if (!username || !email || !password || !role) {
                showAlert('alertBox', 'Please fill in all fields.', 'error');
                return;
            }

            if (password.length < 6) {
                showAlert('alertBox', 'Password must be at least 6 characters.', 'error');
                return;
            }

            const btn = registerForm.querySelector('button[type="submit"]');
            setButtonLoading(btn, true);

            try {
                const response = await fetch('/api/auth/register', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ username, email, password, role })
                });

                const data = await response.json();

                if (response.ok && data.token) {
                    setJwtCookie(data.token);
                    showAlert('alertBox', 'Account created! Redirecting...', 'success');

                    setTimeout(() => {
                        if (data.role === 'MANAGER') {
                            window.location.href = '/manager/dashboard';
                        } else {
                            window.location.href = '/employee/dashboard';
                        }
                    }, 600);
                } else {
                    showAlert('alertBox', data.message || 'Registration failed. Please try again.', 'error');
                    setButtonLoading(btn, false);
                }
            } catch (err) {
                showAlert('alertBox', 'Connection error. Please try again.', 'error');
                setButtonLoading(btn, false);
            }
        });
    }

    // =============================================
    // APPLY LEAVE FORM
    // =============================================

    const applyLeaveForm = document.getElementById('applyLeaveForm');
    if (applyLeaveForm) {
        // Set minimum date for date pickers to today
        const today = new Date().toISOString().split('T')[0];
        const startDateInput = document.getElementById('startDate');
        const endDateInput   = document.getElementById('endDate');
        if (startDateInput) startDateInput.min = today;
        if (endDateInput)   endDateInput.min   = today;

        // Update end date min when start date changes
        if (startDateInput && endDateInput) {
            startDateInput.addEventListener('change', function () {
                endDateInput.min = this.value;
                if (endDateInput.value && endDateInput.value < this.value) {
                    endDateInput.value = this.value;
                }
            });
        }

        applyLeaveForm.addEventListener('submit', async function (e) {
            e.preventDefault();
            clearAlert('alertBox');

            const reason    = document.getElementById('reason').value.trim();
            const startDate = document.getElementById('startDate').value;
            const endDate   = document.getElementById('endDate').value;

            if (!reason || !startDate || !endDate) {
                showAlert('alertBox', 'Please fill in all fields.', 'error');
                return;
            }

            if (endDate < startDate) {
                showAlert('alertBox', 'End date cannot be before start date.', 'error');
                return;
            }

            const btn = applyLeaveForm.querySelector('button[type="submit"]');
            setButtonLoading(btn, true);

            try {
                const token = getJwtCookie();
                const response = await fetch('/api/leaves/apply', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Authorization': `Bearer ${token}`
                    },
                    body: JSON.stringify({ reason, startDate, endDate })
                });

                if (response.ok) {
                    showAlert('alertBox', 'Leave request submitted successfully!', 'success');
                    applyLeaveForm.reset();
                    setTimeout(() => {
                        window.location.href = '/employee/my-leaves';
                    }, 1200);
                } else {
                    const data = await response.json();
                    showAlert('alertBox', data.message || 'Failed to submit leave request.', 'error');
                    setButtonLoading(btn, false);
                }
            } catch (err) {
                showAlert('alertBox', 'Connection error. Please try again.', 'error');
                setButtonLoading(btn, false);
            }
        });
    }

    // =============================================
    // MANAGER: Approve / Reject Leave Actions
    // =============================================

    document.querySelectorAll('.btn-approve').forEach(btn => {
        btn.addEventListener('click', async function () {
            const leaveId = this.dataset.id;
            if (!confirm('Approve this leave request?')) return;

            const originalText = this.innerHTML;
            setButtonLoading(this, true);

            try {
                const token = getJwtCookie();
                const response = await fetch(`/api/leaves/approve/${leaveId}`, {
                    method: 'PUT',
                    headers: { 'Authorization': `Bearer ${token}` }
                });

                if (response.ok) {
                    const row = this.closest('tr');
                    if (row) {
                        const badge = row.querySelector('.badge');
                        if (badge) {
                            badge.className = 'badge badge-approved';
                            badge.textContent = '✓ Approved';
                        }
                        const actions = row.querySelector('.action-btns');
                        if (actions) actions.innerHTML = '<span class="text-muted text-small">Decision recorded</span>';
                    }
                    showPageAlert('Leave approved successfully.', 'success');
                } else {
                    setButtonLoading(this, false, originalText);
                    showPageAlert('Failed to approve leave. Please try again.', 'error');
                }
            } catch (err) {
                setButtonLoading(this, false, originalText);
                showPageAlert('Connection error.', 'error');
            }
        });
    });

    document.querySelectorAll('.btn-reject').forEach(btn => {
        btn.addEventListener('click', async function () {
            const leaveId = this.dataset.id;
            if (!confirm('Reject this leave request?')) return;

            const originalText = this.innerHTML;
            setButtonLoading(this, true);

            try {
                const token = getJwtCookie();
                const response = await fetch(`/api/leaves/reject/${leaveId}`, {
                    method: 'PUT',
                    headers: { 'Authorization': `Bearer ${token}` }
                });

                if (response.ok) {
                    const row = this.closest('tr');
                    if (row) {
                        const badge = row.querySelector('.badge');
                        if (badge) {
                            badge.className = 'badge badge-rejected';
                            badge.textContent = '✕ Rejected';
                        }
                        const actions = row.querySelector('.action-btns');
                        if (actions) actions.innerHTML = '<span class="text-muted text-small">Decision recorded</span>';
                    }
                    showPageAlert('Leave rejected.', 'success');
                } else {
                    setButtonLoading(this, false, originalText);
                    showPageAlert('Failed to reject leave. Please try again.', 'error');
                }
            } catch (err) {
                setButtonLoading(this, false, originalText);
                showPageAlert('Connection error.', 'error');
            }
        });
    });
});

// =============================================
// Show a floating page-level alert (top of content)
// =============================================
function showPageAlert(message, type = 'success') {
    let container = document.getElementById('pageAlert');
    if (!container) {
        container = document.createElement('div');
        container.id = 'pageAlert';
        container.style.cssText = 'position:fixed;top:1.5rem;right:1.5rem;z-index:9999;max-width:360px;';
        document.body.appendChild(container);
    }
    const icon = type === 'success' ? '✅' : '⚠️';
    container.innerHTML = `<div class="alert alert-${type}" style="box-shadow:0 4px 20px rgba(0,0,0,0.15);">${icon} ${message}</div>`;
    setTimeout(() => { container.innerHTML = ''; }, 3500);
}
