const filtersForm = document.getElementById('filters');
const list = document.getElementById('tasks');
const dialog = document.getElementById('task-dialog');
const taskForm = document.getElementById('task-form');
let categories = [];
let editingId = null;

function filterParams() {
  const params = new URLSearchParams();
  const data = new FormData(filtersForm);
  for (const [key, value] of data.entries()) {
    if (value !== '') {
      params.append(key, value);
    }
  }
  return params.toString();
}

async function loadCategories() {
  categories = await Api.categories();
  const options = categories.map(c => el('option', { value: c.id, textContent: c.name }));
  filtersForm.elements.categoryId.replaceChildren(el('option', { value: '', textContent: 'All' }), ...options.map(o => o.cloneNode(true)));
  taskForm.elements.categoryId.replaceChildren(el('option', { value: '', textContent: 'No category' }), ...options);
}

async function loadTasks() {
  try {
    const tasks = await Api.tasks(filterParams());
    if (tasks.length === 0) {
      list.replaceChildren(el('li', { className: 'empty', textContent: 'No tasks match the filters.' }));
      return;
    }
    list.replaceChildren(...tasks.map(renderTask));
  } catch (error) {
    showMessage(error.message);
  }
}

function renderTask(task) {
  const checkbox = el('input', { type: 'checkbox', checked: task.completed, title: 'Mark as completed' });
  checkbox.addEventListener('change', () => toggle(task, checkbox.checked));

  const meta = el('div', { className: 'meta' }, el('span', { className: 'badge ' + task.priority, textContent: task.priority }));
  if (task.overdue) {
    meta.append(el('span', { className: 'badge overdue', textContent: 'OVERDUE' }));
  }
  if (task.categoryName) {
    meta.append(el('span', {}, el('span', { className: 'swatch', style: 'background:' + task.categoryColor }), task.categoryName));
  }
  if (task.dueDate) {
    meta.append(el('span', { textContent: 'Due ' + task.dueDate }));
  }

  const body = el('div', { className: 'body' }, el('span', { className: 'title', textContent: task.title }));
  if (task.description) {
    body.append(el('span', { textContent: task.description }));
  }
  body.append(meta);

  const editButton = el('button', { className: 'small secondary', textContent: 'Edit' });
  editButton.addEventListener('click', () => openDialog(task));
  const deleteButton = el('button', { className: 'small danger', textContent: 'Delete' });
  deleteButton.addEventListener('click', () => remove(task));

  const item = el('li', { className: 'task' + (task.completed ? ' done' : '') }, checkbox, body, el('div', { className: 'actions' }, editButton, deleteButton));
  if (task.categoryColor) {
    item.style.borderLeftColor = task.categoryColor;
  }
  return item;
}

async function toggle(task, completed) {
  try {
    await Api.setStatus(task.id, completed);
    await loadTasks();
  } catch (error) {
    showMessage(error.message);
  }
}

async function remove(task) {
  if (!confirm('Delete "' + task.title + '"?')) {
    return;
  }
  try {
    await Api.deleteTask(task.id);
    showMessage('Task deleted', 'success');
    await loadTasks();
  } catch (error) {
    showMessage(error.message);
  }
}

function openDialog(task) {
  editingId = task ? task.id : null;
  document.getElementById('dialog-title').textContent = task ? 'Edit task' : 'New task';
  taskForm.reset();
  taskForm.elements.title.value = task ? task.title : '';
  taskForm.elements.description.value = task && task.description ? task.description : '';
  taskForm.elements.priority.value = task ? task.priority : 'MEDIUM';
  taskForm.elements.dueDate.value = task && task.dueDate ? task.dueDate : '';
  taskForm.elements.categoryId.value = task && task.categoryId ? task.categoryId : '';
  dialog.showModal();
}

function readTaskForm() {
  const data = new FormData(taskForm);
  return {
    title: data.get('title'),
    description: data.get('description'),
    priority: data.get('priority'),
    dueDate: data.get('dueDate') || null,
    categoryId: data.get('categoryId') ? Number(data.get('categoryId')) : null
  };
}

taskForm.addEventListener('submit', async (event) => {
  event.preventDefault();
  try {
    if (editingId) {
      await Api.updateTask(editingId, readTaskForm());
      showMessage('Task updated', 'success');
    } else {
      await Api.createTask(readTaskForm());
      showMessage('Task created', 'success');
    }
    dialog.close();
    await loadTasks();
  } catch (error) {
    showMessage(error.message);
  }
});

document.getElementById('new-task').addEventListener('click', () => openDialog(null));
document.getElementById('cancel').addEventListener('click', () => dialog.close());
filtersForm.addEventListener('input', loadTasks);
filtersForm.addEventListener('submit', (event) => event.preventDefault());

loadCategories().then(loadTasks).catch(error => showMessage(error.message));
