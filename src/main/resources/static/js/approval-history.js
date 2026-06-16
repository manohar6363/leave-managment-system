/* =============================================
   approval-history.js
   Reusable modal for leave approval history.
   Depends on: GET /api/leaves/{id}/history (JWT-secured)
   ============================================= */

(function () {
    'use strict';

    /* ── Helpers ─────────────────────────────── */

    function getJwtToken() {
        // Adjust key name if your app stores the token differently
        return localStorage.getItem('jwtToken') || sessionStorage.getItem('jwtToken') || '';
    }

    function formatDateTime(isoString) {
        if (!isoString) return '—';
        try {
            return new Intl.DateTimeFormat('en-GB', {
                day: '2-digit', month: 'short', year: 'numeric',
                hour: '2-digit', minute: '2-digit', hour12: false
            }).format(new Date(isoString));
        } catch (e) {
            return isoString;
        }
    }

    function getActionBadgeClass(action) {
        switch (action) {
            case 'SUBMITTED': return 'ah-badge ah-badge--submitted';
            case 'APPROVED':  return 'ah-badge ah-badge--approved';
            case 'REJECTED':  return 'ah-badge ah-badge--rejected';
            default:          return 'ah-badge';
        }
    }

    /* ── State elements ──────────────────────── */

    function showState(stateId) {
        ['ahLoading', 'ahError', 'ahEmpty', 'ahTableWrapper'].forEach(function (id) {
            var el = document.getElementById(id);
            if (el) el.style.display = (id === stateId) ? '' : 'none';
        });
    }

    /* ── Core functions ──────────────────────── */

    /**
     * Fetch history from API and populate modal table.
     * @param {number|string} leaveId
     */
    window.loadHistory = function (leaveId) {
        showState('ahLoading');

        var token = getJwtToken();
        var headers = { 'Content-Type': 'application/json' };
        if (token) {
            headers['Authorization'] = 'Bearer ' + token;
        }

        fetch('/api/leaves/' + leaveId + '/history', {
            method: 'GET',
            credentials: 'include',   // also sends session cookie if present
            headers: headers
        })
            .then(function (response) {
                if (!response.ok) {
                    throw new Error('Server returned ' + response.status + ' ' + response.statusText);
                }
                return response.json();
            })
            .then(function (data) {
                if (!Array.isArray(data) || data.length === 0) {
                    showState('ahEmpty');
                    return;
                }

                var tbody = document.getElementById('ahTableBody');
                tbody.innerHTML = '';

                data.forEach(function (entry) {
                    var tr = document.createElement('tr');
                    var remarks = (entry.remarks && entry.remarks.trim() !== '')
                        ? escapeHtml(entry.remarks)
                        : '<span class="ah-no-remarks">—</span>';

                    tr.innerHTML =
                        '<td><span class="' + getActionBadgeClass(entry.action) + '">' +
                        escapeHtml(entry.action) +
                        '</span></td>' +
                        '<td>' + escapeHtml(entry.performedBy) + '</td>' +
                        '<td>' + remarks + '</td>' +
                        '<td>' + formatDateTime(entry.actionDate) + '</td>';

                    tbody.appendChild(tr);
                });

                showState('ahTableWrapper');
            })
            .catch(function (err) {
                console.error('[ApprovalHistory] Fetch error:', err);
                var msgEl = document.getElementById('ahErrorMessage');
                if (msgEl) {
                    msgEl.textContent = 'Failed to load approval history. ' + err.message;
                }
                showState('ahError');
            });
    };

    /**
     * Open the modal and load history for the given leave ID.
     * @param {number|string} leaveId
     */
    window.openHistoryModal = function (leaveId) {
        var modal = document.getElementById('approvalHistoryModal');
        if (!modal) {
            console.error('[ApprovalHistory] Modal element not found in DOM.');
            return;
        }
        modal.style.display = 'flex';
        document.body.classList.add('ah-no-scroll');
        loadHistory(leaveId);
    };

    /**
     * Close and reset the modal.
     */
    window.closeHistoryModal = function () {
        var modal = document.getElementById('approvalHistoryModal');
        if (modal) {
            modal.style.display = 'none';
        }
        document.body.classList.remove('ah-no-scroll');
        showState('ahLoading'); // reset to loading for next open
    };

    /* ── Keyboard / overlay close ────────────── */

    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape') {
            var modal = document.getElementById('approvalHistoryModal');
            if (modal && modal.style.display !== 'none') {
                closeHistoryModal();
            }
        }
    });

    document.addEventListener('click', function (e) {
        var modal = document.getElementById('approvalHistoryModal');
        if (modal && e.target === modal) {
            closeHistoryModal();
        }
    });

    /* ── XSS guard ───────────────────────────── */

    function escapeHtml(str) {
        if (str == null) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#039;');
    }

}());