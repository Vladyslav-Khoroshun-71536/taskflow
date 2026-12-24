function card(value, label) {
  return el('div', { className: 'card' }, el('div', { className: 'value', textContent: value }), el('div', { className: 'label', textContent: label }));
}

function progress(completed, total) {
  const percent = total === 0 ? 0 : Math.round(completed * 100 / total);
  return el('div', { className: 'bar' }, el('span', { style: 'width:' + percent + '%' }));
}

async function load() {
  try {
    const stats = await Api.statistics();
    document.getElementById('cards').replaceChildren(
      card(stats.total, 'Total tasks'),
      card(stats.open, 'Open'),
      card(stats.completed, 'Completed'),
      card(stats.overdue, 'Overdue')
    );
    document.getElementById('completion-bar').style.width = stats.completionRate + '%';
    document.getElementById('completion-text').textContent = stats.completionRate + '% of tasks completed';
    document.getElementById('by-category').replaceChildren(...stats.byCategory.map(row => el('tr', {},
      el('td', { textContent: row.name }),
      el('td', { textContent: row.total }),
      el('td', { textContent: row.completed }),
      el('td', {}, progress(row.completed, row.total)))));
    document.getElementById('by-priority').replaceChildren(...Object.entries(stats.byPriority).map(([priority, total]) => el('tr', {},
      el('td', {}, el('span', { className: 'badge ' + priority, textContent: priority })),
      el('td', { textContent: total }))));
  } catch (error) {
    showMessage(error.message);
  }
}

load();
