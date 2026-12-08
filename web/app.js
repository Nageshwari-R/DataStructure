const elements = {
    inventoryRows: document.querySelector('#inventory-rows'),
    inventorySearch: document.querySelector('#inventory-search'),
    inventoryCount: document.querySelector('#inventory-count'),
    requestList: document.querySelector('#request-list'),
    requestForm: document.querySelector('#request-form'),
    requestEquipment: document.querySelector('#request-equipment'),
    requestMessage: document.querySelector('#request-message'),
    equipmentDialog: document.querySelector('#equipment-dialog'),
    equipmentForm: document.querySelector('#equipment-form'),
    equipmentMessage: document.querySelector('#equipment-message'),
    allocationResults: document.querySelector('#allocation-results'),
    toast: document.querySelector('#toast')
};

let equipment = [];
let pendingRequests = [];
let toastTimer;
const itemColors = ['green', 'orange', 'yellow', 'blue'];
const itemGlyphs = ['◈', '⌁', '⊙', '⌑'];

function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, character => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    })[character]);
}

async function request(path, values) {
    const options = values
        ? { method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body: new URLSearchParams(values) }
        : {};
    const response = await fetch(path, options);
    const result = await response.json();
    if (response.status === 401) {
        window.location.replace('/login');
        throw new Error('Your session has expired. Please sign in again.');
    }
    if (!response.ok) throw new Error(result.error || 'The request could not be completed.');
    return result;
}

function showToast(message, isError = false) {
    elements.toast.textContent = message;
    elements.toast.classList.toggle('error', isError);
    elements.toast.classList.add('show');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => elements.toast.classList.remove('show'), 3000);
}

function renderEquipment() {
    const query = elements.inventorySearch ? elements.inventorySearch.value.trim().toLowerCase() : '';
    const visible = equipment.filter(item => [item.equipmentName, item.equipmentId, item.category, item.location]
        .some(value => value.toLowerCase().includes(query)));
    if (elements.inventoryRows) {
        elements.inventoryRows.innerHTML = visible.length
            ? visible.map((item, index) => {
                const low = item.quantity <= 2;
                const maintenance = item.availability.toLowerCase().includes('maintenance');
                return `<tr>
                    <td><div class="item-cell"><span class="item-mark ${itemColors[index % itemColors.length]}">${itemGlyphs[index % itemGlyphs.length]}</span>${escapeHtml(item.equipmentName)}</div></td>
                    <td class="asset-id">${escapeHtml(item.equipmentId)}</td>
                    <td>${escapeHtml(item.category)}</td>
                    <td>${escapeHtml(item.location)}</td>
                    <td><span class="stock-value ${low ? 'low' : ''}">${item.quantity} units</span></td>
                    <td><span class="status-pill ${maintenance ? 'maintenance' : ''}">${escapeHtml(item.availability)}</span></td>
                    <td><button class="row-action" type="button" data-remove="${escapeHtml(item.equipmentId)}" aria-label="Remove ${escapeHtml(item.equipmentName)}" title="Remove equipment">×</button></td>
                </tr>`;
            }).join('')
            : `<tr><td colspan="7" class="empty-cell">${equipment.length ? 'No equipment matches this search.' : 'No equipment records yet.'}</td></tr>`;
    }

    const units = equipment.reduce((sum, item) => sum + item.quantity, 0);
    const metricUnits = document.querySelector('#metric-units');
    if (metricUnits) metricUnits.textContent = units;
    const metricItems = document.querySelector('#metric-items');
    if (metricItems) metricItems.textContent = equipment.length;
    const metricLow = document.querySelector('#metric-low');
    if (metricLow) metricLow.textContent = equipment.filter(item => item.quantity <= 2).length;
    if (elements.inventoryCount) {
        elements.inventoryCount.textContent = `${visible.length} ${visible.length === 1 ? 'item' : 'items'}`;
    }

    if (elements.requestEquipment) {
        const selected = elements.requestEquipment.value;
        elements.requestEquipment.innerHTML = equipment.length
            ? equipment.map(item => `<option value="${escapeHtml(item.equipmentId)}">${escapeHtml(item.equipmentName)} · ${item.quantity} left</option>`).join('')
            : '<option value="">Add equipment first</option>';
        if (equipment.some(item => item.equipmentId === selected)) elements.requestEquipment.value = selected;
        elements.requestEquipment.disabled = equipment.length === 0;
    }
}

function renderRequests() {
    const count = pendingRequests.length;
    const metricRequests = document.querySelector('#metric-requests');
    if (metricRequests) metricRequests.textContent = count;
    const headingCount = document.querySelector('#heading-request-count');
    if (headingCount) headingCount.textContent = count;
    const navCount = document.querySelector('#nav-request-count');
    if (navCount) navCount.textContent = count;
    if (elements.requestList) elements.requestList.innerHTML = count
        ? pendingRequests.map(item => {
            const linkedItem = equipment.find(record => record.equipmentId.toLowerCase() === item.equipmentId.toLowerCase());
            return `<div class="request-item">
                <div class="request-person"><strong>${escapeHtml(item.studentName)}</strong><small>${escapeHtml(item.requestId)} · ${escapeHtml(item.equipmentId)}</small></div>
                <span class="request-equip">${escapeHtml(linkedItem ? linkedItem.equipmentName : 'Item removed')}</span>
                <span class="request-qty">×${item.requestedQuantity}</span>
            </div>`;
        }).join('')
        : '<div class="empty-state">No requests in the queue.</div>';
}

async function refresh() {
    const state = await request('/api/state');
    equipment = state.equipment;
    pendingRequests = state.requests;
    renderEquipment();
    renderRequests();
}

function renderAllocation(outcomes) {
    if (!outcomes.length) {
        elements.allocationResults.innerHTML = '<div class="empty-state">Queue is empty. Add requests to allocate.</div>';
        return;
    }
    elements.allocationResults.innerHTML = outcomes.map(outcome => {
        const requestItem = outcome.request;
        const status = outcome.allocated ? `Allocated · ${outcome.remainingQuantity} left` : 'Not fulfilled';
        return `<div class="result-row"><span>${escapeHtml(requestItem.studentName)} · ${requestItem.requestedQuantity} units</span><strong class="${outcome.allocated ? '' : 'failed'}">${status}</strong></div>`;
    }).join('');
}

const todayDate = document.querySelector('#today-date');
if (todayDate) todayDate.textContent = new Intl.DateTimeFormat('en', { month: 'short', day: '2-digit', year: 'numeric' }).format(new Date());
if (elements.inventorySearch) elements.inventorySearch.addEventListener('input', renderEquipment);
document.querySelector('#logout-button').addEventListener('click', async () => {
    try {
        await request('/api/logout', {});
        window.location.replace('/login');
    } catch (error) {
        showToast(error.message, true);
    }
});

const openEquipmentDialog = document.querySelector('#open-equipment-dialog');
if (openEquipmentDialog) openEquipmentDialog.addEventListener('click', () => {
    elements.equipmentMessage.textContent = '';
    elements.equipmentDialog.showModal();
});
const closeEquipmentDialog = document.querySelector('#close-equipment-dialog');
if (closeEquipmentDialog) closeEquipmentDialog.addEventListener('click', () => elements.equipmentDialog.close());
const cancelEquipment = document.querySelector('#cancel-equipment');
if (cancelEquipment) cancelEquipment.addEventListener('click', () => elements.equipmentDialog.close());
if (elements.equipmentDialog) elements.equipmentDialog.addEventListener('click', event => {
    if (event.target === elements.equipmentDialog) elements.equipmentDialog.close();
});

if (elements.equipmentForm) elements.equipmentForm.addEventListener('submit', async event => {
    event.preventDefault();
    elements.equipmentMessage.textContent = '';
    const values = Object.fromEntries(new FormData(elements.equipmentForm));
    try {
        await request('/api/equipment', values);
        elements.equipmentForm.reset();
        elements.equipmentDialog.close();
        await refresh();
        showToast('Equipment added to inventory.');
    } catch (error) {
        elements.equipmentMessage.textContent = error.message;
    }
});

if (elements.requestForm) elements.requestForm.addEventListener('submit', async event => {
    event.preventDefault();
    elements.requestMessage.textContent = '';
    const values = Object.fromEntries(new FormData(elements.requestForm));
    try {
        await request('/api/requests', values);
        elements.requestForm.reset();
        elements.requestForm.elements.requestedQuantity.value = 1;
        await refresh();
        showToast('Request added to the queue.');
    } catch (error) {
        elements.requestMessage.textContent = error.message;
    }
});

const runAllocation = document.querySelector('#run-allocation');
if (runAllocation) runAllocation.addEventListener('click', async event => {
    const button = event.currentTarget;
    button.disabled = true;
    try {
        const result = await request('/api/allocate', {});
        renderAllocation(result.outcomes);
        await refresh();
        showToast(result.outcomes.length ? 'Greedy allocation complete.' : 'No pending requests to allocate.');
    } catch (error) {
        showToast(error.message, true);
    } finally {
        button.disabled = false;
    }
});

const processNext = document.querySelector('#process-next');
if (processNext) processNext.addEventListener('click', async () => {
    try {
        const result = await request('/api/process', {});
        if (!result.outcome) {
            showToast('There are no pending requests.');
            return;
        }
        renderAllocation([result.outcome]);
        await refresh();
        showToast(result.outcome.allocated ? 'Oldest request processed.' : 'Oldest request could not be fulfilled.', !result.outcome.allocated);
    } catch (error) {
        showToast(error.message, true);
    }
});

if (elements.inventoryRows) elements.inventoryRows.addEventListener('click', async event => {
    const button = event.target.closest('[data-remove]');
    if (!button) return;
    if (!window.confirm(`Remove equipment ${button.dataset.remove}?`)) return;
    try {
        await request('/api/equipment/delete', { equipmentId: button.dataset.remove });
        await refresh();
        showToast('Equipment removed.');
    } catch (error) {
        showToast(error.message, true);
    }
});

refresh().catch(() => {
    const serverState = document.querySelector('.server-state');
    if (serverState) serverState.innerHTML = '<i style="background:#df6848"></i> Server offline';
    if (elements.inventoryRows) elements.inventoryRows.innerHTML = '<tr><td colspan="7" class="empty-cell">Could not reach the Java server.</td></tr>';
    showToast('Start the Java web server to load inventory.', true);
});
