// API Base URL
const API_BASE_URL = 'http://localhost:8080/api/leaves';

// DOM Elements
const leaveForm = document.getElementById('leaveForm');
const leaveTableBody = document.getElementById('leaveTableBody');
const statusFilter = document.getElementById('statusFilter');
const refreshBtn = document.getElementById('refreshBtn');
const loadingSpinner = document.getElementById('loadingSpinner');
const errorMessage = document.getElementById('errorMessage');
const submitBtn = document.getElementById('submitBtn');
const cancelBtn = document.getElementById('cancelBtn');
const formTitle = document.getElementById('formTitle');
const toast = document.getElementById('toast');

// Edit mode tracking
let isEditMode = false;
let editingLeaveId = null;

// Initialize the application
document.addEventListener('DOMContentLoaded', () => {
    console.log('Leave Management System initialized');
    loadLeaveRequests();
    setupEventListeners();
    setMinDate();
});

// Set minimum date to today for date inputs
function setMinDate() {
    const today = new Date().toISOString().split('T')[0];
    document.getElementById('fromDate').setAttribute('min', today);
    document.getElementById('toDate').setAttribute('min', today);
}

function setupEventListeners() {
    leaveForm.addEventListener('submit', handleFormSubmit);
    statusFilter.addEventListener('change', handleFilterChange);
    refreshBtn.addEventListener('click', () => loadLeaveRequests());
    cancelBtn.addEventListener('click', resetForm);
    
    // Date validation
    document.getElementById('fromDate').addEventListener('change', validateDates);
    document.getElementById('toDate').addEventListener('change', validateDates);
}

// Validate dates
function validateDates() {
    const fromDate = document.getElementById('fromDate').value;
    const toDate = document.getElementById('toDate').value;
    
    if (fromDate && toDate) {
        if (new Date(fromDate) > new Date(toDate)) {
            showToast('From Date cannot be after To Date', 'error');
            document.getElementById('toDate').value = '';
        }
    }
}

// Handle form submission
async function handleFormSubmit(e) {
    e.preventDefault();
    
    const leaveData = {
        employeeId: document.getElementById('employeeId').value.trim(),
        employeeName: document.getElementById('employeeName').value.trim(),
        leaveType: document.getElementById('leaveType').value,
        fromDate: document.getElementById('fromDate').value,
        toDate: document.getElementById('toDate').value,
        reason: document.getElementById('reason').value.trim()
    };
    
    console.log('Submitting leave data:', leaveData);  // debug
    
    // Validate required fields
    if (!leaveData.employeeId || !leaveData.employeeName || !leaveData.leaveType || 
        !leaveData.fromDate || !leaveData.toDate) {
        showToast('Please fill all required fields', 'error');
        return;
    }
    
    try {
        submitBtn.disabled = true;
        submitBtn.textContent = 'Submitting...';
        
        if (isEditMode) {
            await updateLeaveRequest(editingLeaveId, leaveData);
        } else {
            await createLeaveRequest(leaveData);
        }
        
        resetForm();
        await loadLeaveRequests();
        
    } catch (error) {
        showToast(error.message || 'Operation failed', 'error');
    } finally {
        submitBtn.disabled = false;
        submitBtn.textContent = isEditMode ? 'Update Leave Request' : 'Submit Leave Request';
    }
}

async function createLeaveRequest(leaveData) {
    try {
        const response = await fetch(API_BASE_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(leaveData)
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.error || 'Failed to create leave request');
        }
        
        console.log('Leave created successfully');
        showToast('Leave request submitted successfully!', 'success');
    } catch (error) {
        throw error;
    }
}

// Update leave request
async function updateLeaveRequest(leaveId, leaveData) {
    try {
        const response = await fetch(`${API_BASE_URL}/${leaveId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(leaveData)
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.error || 'Failed to update leave request');
        }
        
        showToast('Leave request updated successfully!', 'success');
    } catch (error) {
        throw error;
    }
}

// Load all leave requests
async function loadLeaveRequests(filterStatus = 'All') {
    try {
        showLoading(true);
        hideError();
        
        let url = API_BASE_URL;
        if (filterStatus !== 'All') {
            url = `${API_BASE_URL}/status/${filterStatus}`;
        }
        
        console.log('Loading leaves from:', url);  // helpful for debugging
        
        const response = await fetch(url);
        
        if (!response.ok) {
            throw new Error('Failed to fetch leave requests');
        }
        
        const leaves = await response.json();
        console.log('Loaded', leaves.length, 'leave requests');
        displayLeaveRequests(leaves);
        
    } catch (error) {
        showError(error.message);
        leaveTableBody.innerHTML = `
            <tr>
                <td colspan="10" class="no-data">Error loading data. Please try again.</td>
            </tr>
        `;
    } finally {
        showLoading(false);
    }
}

// Display leave requests in table
function displayLeaveRequests(leaves) {
    if (!leaves || leaves.length === 0) {
        leaveTableBody.innerHTML = `
            <tr>
                <td colspan="10" class="no-data">No leave requests found. Apply for a leave to get started!</td>
            </tr>
        `;
        return;
    }
    
    // build the table rows
    leaveTableBody.innerHTML = leaves.map(leave => `
        <tr class="${getRowClass(leave.status)}">
            <td>${leave.leaveId}</td>
            <td>${leave.employeeId}</td>
            <td>${leave.employeeName}</td>
            <td>${leave.leaveType}</td>
            <td>${formatDate(leave.fromDate)}</td>
            <td>${formatDate(leave.toDate)}</td>
            <td>${leave.reason || 'N/A'}</td>
            <td><span class="status-badge status-${leave.status.toLowerCase()}">${leave.status}</span></td>
            <td>${formatDateTime(leave.appliedDateTime)}</td>
            <td>
                <div class="action-buttons">
                    ${leave.status === 'Pending' ? `
                        <button class="btn btn-warning" onclick="editLeave(${leave.leaveId})">Edit</button>
                        <button class="btn btn-success" onclick="updateStatus(${leave.leaveId}, 'Approved')">Approve</button>
                        <button class="btn btn-danger" onclick="updateStatus(${leave.leaveId}, 'Rejected')">Reject</button>
                    ` : ''}
                    <button class="btn btn-danger" onclick="deleteLeave(${leave.leaveId})">Delete</button>
                </div>
            </td>
        </tr>
    `).join('');
}

function getRowClass(status) {
    if (status === 'Approved') return 'approved-row';
    if (status === 'Rejected') return 'rejected-row';
    return '';
}

// Edit leave request
async function editLeave(leaveId) {
    try {
        const response = await fetch(`${API_BASE_URL}/${leaveId}`);
        
        if (!response.ok) {
            throw new Error('Failed to fetch leave details');
        }
        
        const leave = await response.json();
        
        // Check if leave is still pending
        if (leave.status !== 'Pending') {
            showToast('Only pending leave requests can be edited', 'error');
            return;
        }
        
        // Populate form
        document.getElementById('leaveId').value = leave.leaveId;
        document.getElementById('employeeId').value = leave.employeeId;
        document.getElementById('employeeName').value = leave.employeeName;
        document.getElementById('leaveType').value = leave.leaveType;
        document.getElementById('fromDate').value = leave.fromDate;
        document.getElementById('toDate').value = leave.toDate;
        document.getElementById('reason').value = leave.reason || '';
        
        // Update UI for edit mode
        isEditMode = true;
        editingLeaveId = leaveId;
        formTitle.textContent = 'Update Leave Request';
        submitBtn.textContent = 'Update Leave Request';
        cancelBtn.style.display = 'inline-block';
        
        // Scroll to form
        window.scrollTo({ top: 0, behavior: 'smooth' });
        
    } catch (error) {
        showToast(error.message, 'error');
    }
}

// Update leave status (Approve/Reject)
async function updateStatus(leaveId, status) {
    if (!confirm(`Are you sure you want to ${status.toLowerCase()} this leave request?`)) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/${leaveId}/status`, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ status })
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.error || 'Failed to update status');
        }
        
        showToast(`Leave request ${status.toLowerCase()} successfully!`, 'success');
        await loadLeaveRequests(statusFilter.value);
        
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function deleteLeave(leaveId) {
    if (!confirm('Are you sure you want to delete this leave request?')) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/${leaveId}`, {
            method: 'DELETE'
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.error || 'Failed to delete leave request');
        }
        
        console.log('Leave deleted:', leaveId);
        showToast('Leave request deleted successfully!', 'success');
        await loadLeaveRequests(statusFilter.value);
        
    } catch (error) {
        showToast(error.message, 'error');
    }
}

function handleFilterChange() {
    loadLeaveRequests(statusFilter.value);
}

// Reset form
function resetForm() {
    leaveForm.reset();
    isEditMode = false;
    editingLeaveId = null;
    formTitle.textContent = 'Apply for Leave';
    submitBtn.textContent = 'Submit Leave Request';
    cancelBtn.style.display = 'none';
    document.getElementById('leaveId').value = '';
}

function showLoading(show) {
    loadingSpinner.style.display = show ? 'block' : 'none';
}

function showError(message) {
    errorMessage.textContent = message;
    errorMessage.style.display = 'block';
}

function hideError() {
    errorMessage.style.display = 'none';
}

// Show toast notification
function showToast(message, type = 'success') {
    toast.textContent = message;
    toast.className = `toast ${type}`;
    toast.classList.add('show');
    
    setTimeout(() => {
        toast.classList.remove('show');
    }, 3000);  // hide after 3 seconds  // hide after 3 seconds
}

// format dates nicely
function formatDate(dateString) {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    const day = String(date.getDate()).padStart(2, '0');
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const year = date.getFullYear();
    return `${day}/${month}/${year}`;
}

// Format date time
function formatDateTime(dateTimeString) {
    if (!dateTimeString) return 'N/A';
    const date = new Date(dateTimeString);
    return date.toLocaleString('en-GB', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}
