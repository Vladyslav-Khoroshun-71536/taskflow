INSERT INTO categories (name, color)
SELECT 'University', '#2563eb' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'University');
INSERT INTO categories (name, color)
SELECT 'Work', '#16a34a' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Work');
INSERT INTO categories (name, color)
SELECT 'Personal', '#db2777' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Personal');

INSERT INTO tasks (title, description, completed, priority, due_date, category_id, created_at, updated_at)
SELECT 'Prepare semester project defence', 'Review architecture, REST API and tests', FALSE, 'HIGH', DATEADD('DAY', 5, CURRENT_DATE), id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM categories WHERE name = 'University' AND NOT EXISTS (SELECT 1 FROM tasks);
INSERT INTO tasks (title, description, completed, priority, due_date, category_id, created_at, updated_at)
SELECT 'Write README documentation', 'Architecture diagram, API examples, screenshots', TRUE, 'MEDIUM', DATEADD('DAY', -1, CURRENT_DATE), id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM categories WHERE name = 'University' AND (SELECT COUNT(*) FROM tasks) = 1;
INSERT INTO tasks (title, description, completed, priority, due_date, category_id, created_at, updated_at)
SELECT 'Deploy application to the server', 'Docker Compose with PostgreSQL', FALSE, 'HIGH', DATEADD('DAY', 2, CURRENT_DATE), id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM categories WHERE name = 'Work' AND (SELECT COUNT(*) FROM tasks) = 2;
INSERT INTO tasks (title, description, completed, priority, due_date, category_id, created_at, updated_at)
SELECT 'Buy groceries', NULL, FALSE, 'LOW', DATEADD('DAY', -2, CURRENT_DATE), id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM categories WHERE name = 'Personal' AND (SELECT COUNT(*) FROM tasks) = 3;
