-- Check if movies have directors
SELECT m.id, m.title, m.year, d.name as director_name, m.director_id
FROM movies m
LEFT JOIN directors d ON m.director_id = d.id
LIMIT 10;

-- Count movies without directors
SELECT COUNT(*) as movies_without_directors
FROM movies
WHERE director_id IS NULL;

-- Count directors in database
SELECT COUNT(*) as total_directors FROM directors;
