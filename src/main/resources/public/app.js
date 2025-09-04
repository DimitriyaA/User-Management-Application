// Simple client for /api/users
const apiBase = '/api/users';

let state = { page: 0, size: 10, totalPages: 1, search: '' };

const els = {
  tbody: document.querySelector('#usersTable tbody'),
  pageInfo: document.getElementById('pageInfo'),
  prevPage: document.getElementById('prevPage'),
  nextPage: document.getElementById('nextPage'),
  refresh: document.getElementById('refresh'),
  search: document.getElementById('search'),
  newUserBtn: document.getElementById('newUserBtn'),
  listSection: document.getElementById('listSection'),
  formSection: document.getElementById('formSection'),
  userForm: document.getElementById('userForm'),
  formTitle: document.getElementById('formTitle'),
  cancelBtn: document.getElementById('cancelBtn')
};

async function fetchList() {
  const params = new URLSearchParams({
    page: state.page,
    size: state.size,
    search: state.search || ''
  });
  const res = await fetch(`${apiBase}?${params.toString()}`);
  if (!res.ok) {
    alert('Error loading users');
    return;
  }
  const data = await res.json();
  renderList(data);
}

function renderList(pageResp) {
  els.tbody.innerHTML = '';
  const content = pageResp.content || [];
  content.forEach(u => {
    const tr = document.createElement('tr');
    tr.innerHTML = `
      <td>${u.id}</td>
      <td>${u.firstName || ''} ${u.lastName || ''}</td>
      <td>${u.email || ''}</td>
      <td>${u.phoneNumber || ''}</td>
      <td>${u.dateOfBirth || ''}</td>
      <td class="actions">
        <button onclick="editUser(${u.id})">Edit</button>
        <button onclick="deleteUser(${u.id})">Delete</button>
      </td>`;
    els.tbody.appendChild(tr);
  });
  state.totalPages = pageResp.totalPages ?? 1;
  els.pageInfo.textContent = `Page ${(pageResp.pageNumber ?? state.page) + 1} of ${state.totalPages}`;
  els.prevPage.disabled = (pageResp.pageNumber ?? state.page) <= 0;
  els.nextPage.disabled = (pageResp.pageNumber ?? state.page) >= state.totalPages - 1;
}

window.prevPage = async function () {
  if (state.page > 0) {
    state.page--;
    await fetchList();
  }
};

window.nextPage = async function () {
  if (state.page < state.totalPages - 1) {
    state.page++;
    await fetchList();
  }
};

els.refresh.addEventListener('click', () => fetchList());
els.search.addEventListener('input', (e) => {
  state.search = e.target.value;
  state.page = 0;
  fetchList();
});
els.newUserBtn.addEventListener('click', () => showForm());

function showForm(user) {
  els.listSection.classList.add('hidden');
  els.formSection.classList.remove('hidden');
  if (user) {
    document.getElementById('userId').value = user.id || '';
    document.getElementById('firstName').value = user.firstName || '';
    document.getElementById('lastName').value = user.lastName || '';
    document.getElementById('email').value = user.email || '';
    document.getElementById('phone').value = user.phoneNumber || '';
    document.getElementById('dateOfBirth').value = user.dateOfBirth || '';
    els.formTitle.textContent = 'Edit user';
  } else {
    els.formTitle.textContent = 'New user';
    document.getElementById('userForm').reset();
    document.getElementById('userId').value = '';
  }
}

els.cancelBtn.addEventListener('click', () => {
  els.formSection.classList.add('hidden');
  els.listSection.classList.remove('hidden');
});

els.userForm.addEventListener('submit', async (ev) => {
  ev.preventDefault();
  const id = document.getElementById('userId').value;

  const firstName = document.getElementById('firstName').value.trim();
  const lastName = document.getElementById('lastName').value.trim();
  const email = document.getElementById('email').value.trim();
  const phoneNumber = document.getElementById('phone').value.trim();
  const dateOfBirth = document.getElementById('dateOfBirth').value;

  // Strong validation - ensure all fields are provided
  if (!firstName || !lastName || !email || !phoneNumber || !dateOfBirth) {
    alert('Please fill in all fields: first name, last name, email, phone number, date of birth.');
    return;
  }

  // Validate date format with regex YYYY-MM-DD
  const dateRegex = /^\d{4}-\d{2}-\d{2}$/;
  if (!dateRegex.test(dateOfBirth)) {
    alert('Date of birth must be in format YYYY-MM-DD');
    return;
  }

  const payload = { firstName, lastName, email, phoneNumber, dateOfBirth };

  try {
    if (id) {
      const res = await fetch(`${apiBase}/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      if (!res.ok) {
        const txt = await res.text();
        if (res.status === 409) {
          alert('Email already exists');
        } else {
          throw new Error(`Update failed (${res.status}): ${txt}`);
        }
      }
    } else {
      const res = await fetch(apiBase, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      if (!res.ok) {
        const txt = await res.text();
        if (res.status === 409) {
          alert('Email already exists');
        } else {
          throw new Error(`Create failed (${res.status}): ${txt}`);
        }
      }
    }
    els.formSection.classList.add('hidden');
    els.listSection.classList.remove('hidden');
    fetchList();
  } catch (err) {
    alert(err.message || 'Error while saving');
  }
});

window.editUser = async function (id) {
  const res = await fetch(`${apiBase}/${id}`);
  if (!res.ok) {
    alert('Could not load user');
    return;
  }
  const user = await res.json();
  showForm(user);
};

window.deleteUser = async function (id) {
  if (!confirm('Are you sure you want to delete this user?')) return;
  const res = await fetch(`${apiBase}/${id}`, { method: 'DELETE' });
  if (res.status === 204) {
    fetchList();
  } else {
    alert('Error deleting user');
  }
};

// initial load
fetchList();
