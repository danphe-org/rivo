WITH travel_groups AS (
    SELECT id
    FROM system.master_data
    WHERE UPPER(code) IN ('TRAVEL', 'TRAVEL_GAMES', 'TRAVEL_ACTIVITIES')
), category_groups AS (
    SELECT id
    FROM system.master_data
    WHERE UPPER(code) = 'CATEGORY'
)
UPDATE system.master_data_items
SET active = false,
    deleted = true,
    deleted_by = 'SYSTEM',
    deleted_on = NOW(),
    last_modified_by = 'SYSTEM',
    last_modified_on = NOW(),
    version = version + 1
WHERE NOT deleted
  AND (
      master_data_id IN (SELECT id FROM travel_groups)
      OR (
          master_data_id IN (SELECT id FROM category_groups)
          AND (UPPER(code) = 'TRAVEL' OR UPPER(title) = 'TRAVEL')
      )
  );

UPDATE system.master_data
SET active = false,
    deleted = true,
    deleted_by = 'SYSTEM',
    deleted_on = NOW(),
    last_modified_by = 'SYSTEM',
    last_modified_on = NOW(),
    version = version + 1
WHERE NOT deleted
  AND UPPER(code) IN ('TRAVEL', 'TRAVEL_GAMES', 'TRAVEL_ACTIVITIES');
