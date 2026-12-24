INSERT INTO categories (name, color) VALUES
    ('University', '#2563eb'),
    ('Work', '#16a34a'),
    ('Personal', '#db2777')
ON CONFLICT (name) DO NOTHING;

INSERT INTO tasks (title, description, completed, priority, due_date, category_id)
SELECT v.title, v.description, v.completed, v.priority, CURRENT_DATE + v.days, c.id
FROM (VALUES
    ('Prepare semester project defence', 'Review architecture, REST API and tests', FALSE, 'HIGH', 5, 'University'),
    ('Write README documentation', 'Architecture diagram, API examples, screenshots', TRUE, 'MEDIUM', -1, 'University'),
    ('Deploy application to the server', 'Docker Compose with PostgreSQL', FALSE, 'HIGH', 2, 'Work'),
    ('Buy groceries', NULL, FALSE, 'LOW', -2, 'Personal')
) AS v(title, description, completed, priority, days, category)
JOIN categories c ON c.name = v.category
WHERE NOT EXISTS (SELECT 1 FROM tasks);
