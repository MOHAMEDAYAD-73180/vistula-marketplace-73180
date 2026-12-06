// Mohamed Ayad (73180) - frontend for the Vistula Marketplace.
// The page only talks to OUR backend:
//   /api/products           -> our products (our database)
//   /api/external-products  -> partner products (our backend calls the partner's API)

const $ = (id) => document.getElementById(id);


// Escape text before putting it into HTML (protects against script injection)
function esc(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#39;');
}

// Shows the price in the product's own currency (ours: PLN, partner's may be EUR)
function formatPrice(price, currency) {
    const n = Number(price);
    if (!Number.isFinite(n)) return '—';
    try {
        return new Intl.NumberFormat('pl-PL', { style: 'currency', currency: currency || 'PLN' }).format(n);
    } catch (e) {
        return n.toFixed(2) + ' ' + esc(currency || '');
    }
}

// ---------------- App info ----------------
async function loadInfo() {
    try {
        const res = await fetch('api/info');
        const info = await res.json();
        $('storeName').textContent = info.application;
        $('studentId').textContent = info.studentId;
        $('partnerName').textContent = info.partner ? '(' + info.partner + ')' : '';
    } catch (e) {
        // not critical
    }
}

// ---------------- Our products (CRUD) ----------------
let localProducts = [];

async function loadLocal() {
    const term = $('search').value.trim();
    const url = term ? 'api/products?name=' + encodeURIComponent(term) : 'api/products';
    try {
        const res = await fetch(url);
        if (!res.ok) throw new Error('HTTP ' + res.status);
        const data = await res.json();
        localProducts = data.products || [];   // shared format: { "products": [...] }
        renderLocal();
    } catch (e) {
        $('localBody').innerHTML = `<tr><td colspan="7" class="muted">Could not load products: ${esc(e.message)}</td></tr>`;
    }
}

function renderLocal() {
    if (localProducts.length === 0) {
        $('localBody').innerHTML = '<tr><td colspan="7" class="muted">No products.</td></tr>';
        return;
    }
    $('localBody').innerHTML = localProducts.map(p => `
        <tr>
            <td>${esc(p.id)}</td>
            <td><strong>${esc(p.name)}</strong></td>
            <td>${esc(p.description)}</td>
            <td>${esc(p.category)}</td>
            <td class="num">${formatPrice(p.price, p.currency)}</td>
            <td class="num">${esc(p.stock)}</td>
            <td class="actions">
                <button class="secondary small" data-edit="${esc(p.id)}">Edit</button>
                <button class="danger small" data-delete="${esc(p.id)}">Delete</button>
            </td>
        </tr>`).join('');
}

function showMessage(text, type) {
    const el = $('formMessage');
    el.textContent = text;
    el.className = 'form-message ' + (type || '');
}

function resetForm() {
    $('productForm').reset();
    $('productId').value = '';
    $('saveBtn').textContent = 'Add product';
    $('cancelBtn').hidden = true;
}

function startEdit(id) {
    const p = localProducts.find(x => String(x.id) === String(id));
    if (!p) return;
    $('productId').value = p.id;
    $('name').value = p.name ?? '';
    $('description').value = p.description ?? '';
    $('price').value = p.price ?? '';
    $('category').value = p.category ?? '';
    $('stock').value = p.stock ?? '';
    $('saveBtn').textContent = 'Save changes';
    $('cancelBtn').hidden = false;
    showMessage('Editing product #' + p.id, '');
    $('name').focus();
}

async function saveProduct(event) {
    event.preventDefault();
    const id = $('productId').value;
    const body = {
        name: $('name').value.trim(),
        description: $('description').value.trim(),
        price: $('price').value === '' ? null : Number($('price').value),
        category: $('category').value.trim(),
        stock: $('stock').value === '' ? null : parseInt($('stock').value, 10)
    };

    const res = await fetch(id ? 'api/products/' + id : 'api/products', {
        method: id ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });

    if (res.ok) {
        showMessage(id ? 'Product updated.' : 'Product added.', 'ok');
        resetForm();
        loadLocal();
    } else {
        let msg = 'HTTP ' + res.status;
        try { msg = (await res.json()).error || msg; } catch (e) { /* ignore */ }
        showMessage('Error: ' + msg, 'error');
    }
}

async function deleteProduct(id) {
    if (!confirm('Delete product #' + id + '?')) return;
    const res = await fetch('api/products/' + id, { method: 'DELETE' });
    if (res.ok) {
        showMessage('Product #' + id + ' deleted.', 'ok');
        if ($('productId').value === String(id)) resetForm();
        loadLocal();
    } else {
        showMessage('Error: could not delete (HTTP ' + res.status + ')', 'error');
    }
}

// ---------------- External supplier products ----------------
async function loadExternal() {
    const status = $('externalStatus');
    status.className = 'status status-loading';
    status.textContent = 'Contacting partner API...';

    try {
        const res = await fetch('api/external-products');
        if (!res.ok) throw new Error('HTTP ' + res.status);
        const data = await res.json();

        const when = data.fetchedAt ? ' (received ' + new Date(data.fetchedAt).toLocaleString() + ')' : '';
        if (data.available) {
            status.className = 'status status-ok';
            status.textContent = '● Connected — ' + data.message + when;
        } else if (data.fromCache) {
            status.className = 'status status-cache';
            status.textContent = '● ' + data.message + when;
        } else {
            status.className = 'status status-down';
            status.textContent = '● ' + data.message;
        }
        renderExternal(data.products || []);
    } catch (e) {
        status.className = 'status status-down';
        status.textContent = '● Could not load external products: ' + e.message;
        renderExternal([]);
    }
}

function renderExternal(products) {
    if (products.length === 0) {
        $('externalBody').innerHTML = '<tr><td colspan="6" class="muted">No external products to show.</td></tr>';
        return;
    }
    $('externalBody').innerHTML = products.map(p => `
        <tr>
            <td>${esc(p.id)}</td>
            <td><strong>${esc(p.name)}</strong></td>
            <td>${esc(p.description)}</td>
            <td>${esc(p.category)}</td>
            <td class="num">${formatPrice(p.price, p.currency)}</td>
            <td class="num">${esc(p.stock ?? '—')}</td>
        </tr>`).join('');
}

// ---------------- Events ----------------
$('productForm').addEventListener('submit', saveProduct);
$('cancelBtn').addEventListener('click', () => { resetForm(); showMessage('', ''); });
$('refreshExternal').addEventListener('click', loadExternal);

let searchTimer;
$('search').addEventListener('input', () => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(loadLocal, 250);
});

$('localBody').addEventListener('click', (e) => {
    const editId = e.target.dataset.edit;
    const deleteId = e.target.dataset.delete;
    if (editId) startEdit(editId);
    if (deleteId) deleteProduct(deleteId);
});

// Local and external load independently: if the partner is down, our products still show.
loadInfo();
loadLocal();
loadExternal();
