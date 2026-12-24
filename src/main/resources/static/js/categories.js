const form = document.getElementById('category-form');
const tbody = document.getElementById('categories');
const submitButton = document.getElementById('category-submit');
const cancelButton = document.getElementById('category-cancel');
let editingId = null;

async function load() {
  try {
    const categories = await Api.categories();
    if (categories.length === 0) {
      tbody.replaceChildren(el('tr', {}, el('td', { colSpan: 3, className: 'empty', textContent: 'No categories yet.' })));
      return;
    }
    tbody.replaceChildren(...categories.map(renderRow));
  } catch (error) {
    showMessage(error.message);
  }
}

function renderRow(category) {
  const editButton = el('button', { className: 'small secondary', textContent: 'Edit' });
  editButton.addEventListener('click', () => startEdit(category));
  const deleteButton = el('button', { className: 'small danger', textContent: 'Delete' });
  deleteButton.addEventListener('click', () => remove(category));
  return el('tr', {},
    el('td', {}, el('span', { className: 'swatch', style: 'background:' + category.color }), category.name),
    el('td', { textContent: category.taskCount }),
    el('td', {}, el('div', { className: 'actions', style: 'display:flex;gap:6px;justify-content:flex-end' }, editButton, deleteButton)));
}

function startEdit(category) {
  editingId = category.id;
  form.elements.name.value = category.name;
  form.elements.color.value = category.color;
  submitButton.textContent = 'Save changes';
  cancelButton.hidden = false;
}

function resetForm() {
  editingId = null;
  form.reset();
  submitButton.textContent = 'Add category';
  cancelButton.hidden = true;
}

async function remove(category) {
  const warning = category.taskCount > 0 ? ' Its ' + category.taskCount + ' task(s) will become uncategorized.' : '';
  if (!confirm('Delete category "' + category.name + '"?' + warning)) {
    return;
  }
  try {
    await Api.deleteCategory(category.id);
    showMessage('Category deleted', 'success');
    await load();
  } catch (error) {
    showMessage(error.message);
  }
}

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const payload = { name: form.elements.name.value, color: form.elements.color.value };
  try {
    if (editingId) {
      await Api.updateCategory(editingId, payload);
      showMessage('Category updated', 'success');
    } else {
      await Api.createCategory(payload);
      showMessage('Category created', 'success');
    }
    resetForm();
    await load();
  } catch (error) {
    showMessage(error.message);
  }
});

cancelButton.addEventListener('click', resetForm);
load();
