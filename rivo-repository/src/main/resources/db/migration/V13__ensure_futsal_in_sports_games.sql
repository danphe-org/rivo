WITH sports_groups AS (
    SELECT id
    FROM system.master_data
    WHERE UPPER(code) = 'SPORTS_GAMES' AND active AND NOT deleted
), existing_futsal AS (
    SELECT item.id
    FROM system.master_data_items item
    JOIN sports_groups sports ON sports.id = item.master_data_id
    WHERE UPPER(item.code) = 'FUTSAL' OR LOWER(item.title) = 'futsal'
    ORDER BY (item.active AND NOT item.deleted) DESC, item.deleted, item.id
    LIMIT 1
), restored_futsal AS (
    UPDATE system.master_data_items item
    SET code = 'FUTSAL',
        title = CASE WHEN item.deleted THEN 'Futsal' ELSE item.title END,
        active = true,
        deleted = false,
        deleted_by = NULL,
        deleted_on = NULL,
        last_modified_by = 'SYSTEM',
        last_modified_on = NOW(),
        version = item.version + 1
    FROM existing_futsal
    WHERE item.id = existing_futsal.id
      AND (NOT item.active OR item.deleted OR item.code IS DISTINCT FROM 'FUTSAL')
    RETURNING item.id
)
INSERT INTO system.master_data_items (
    id, master_data_id, title, code, description, created_by, created_on,
    last_modified_by, last_modified_on, remark
)
SELECT '2ec9ed36-31cb-4d3e-9b34-d905827ff384'::uuid, sports.id, 'Futsal', 'FUTSAL',
       '5v5 or 6v6 indoor/outdoor futsal', 'SYSTEM', NOW(), 'SYSTEM', NOW(), 'Predefined Sports item'
FROM sports_groups sports
WHERE NOT EXISTS (SELECT 1 FROM existing_futsal)
ORDER BY sports.id
LIMIT 1;
