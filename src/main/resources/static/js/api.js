const API = '/api/v1';

async function request(path, options = {}) {
  const response = await fetch(API + path, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  });
  if (response.status === 204) {
    return null;
  }
  const body = await response.json().catch(() => null);
  if (!response.ok) {
    const fields = body && body.fieldErrors ? Object.values(body.fieldErrors).join(', ') : '';
    const message = body && body.message ? body.message : 'Request failed with status ' + response.status;
    throw new Error(fields ? message + ': ' + fields : message);
  }
  return body;
}

const Api = {
  tasks: (params) => request('/tasks' + (params ? '?' + params : '')),
  task: (id) => request('/tasks/' + id),
  createTask: (task) => request('/tasks', { method: 'POST', body: JSON.stringify(task) }),
  updateTask: (id, task) => request('/tasks/' + id, { method: 'PUT', body: JSON.stringify(task) }),
  setStatus: (id, completed) => request('/tasks/' + id + '/status', { method: 'PATCH', body: JSON.stringify({ completed }) }),
  deleteTask: (id) => request('/tasks/' + id, { method: 'DELETE' }),
  categories: () => request('/categories'),
  createCategory: (category) => request('/categories', { method: 'POST', body: JSON.stringify(category) }),
  updateCategory: (id, category) => request('/categories/' + id, { method: 'PUT', body: JSON.stringify(category) }),
  deleteCategory: (id) => request('/categories/' + id, { method: 'DELETE' }),
  statistics: () => request('/statistics')
};

function showMessage(text, type = 'error') {
  const box = document.getElementById('message');
  box.textContent = text;
  box.className = 'message ' + type;
  if (type === 'success') {
    setTimeout(() => { box.className = 'message'; }, 2500);
  }
}

function el(tag, props = {}, ...children) {
  const node = document.createElement(tag);
  Object.assign(node, props);
  node.append(...children);
  return node;
}

function renderNav() {
  const current = location.pathname.split('/').pop() || 'index.html';
  const links = [['index.html', 'Tasks'], ['categories.html', 'Categories'], ['statistics.html', 'Statistics'], ['/swagger-ui.html', 'API docs']];
  const nav = el('nav', {}, el('a', { href: 'index.html', className: 'brand', textContent: 'TaskFlow' }));
  links.forEach(([href, text]) => nav.append(el('a', { href, textContent: text, className: href === current ? 'active' : '' })));
  document.querySelector('header').append(nav);
}

document.addEventListener('DOMContentLoaded', renderNav);
