DROP VIEW IF EXISTS public.users;
DROP VIEW IF EXISTS system.users;
DROP VIEW IF EXISTS client.users;

ALTER TABLE system.system_users
    DROP COLUMN IF EXISTS phone;

ALTER TABLE client.client_users
    DROP COLUMN IF EXISTS phone;

CREATE OR REPLACE VIEW public.users AS
    SELECT id, name, email, password, created_by, created_on, last_modified_by, last_modified_on,
           deleted_by, deleted_on, active, deleted, remark, version, verified FROM system.system_users
    UNION ALL
    SELECT id, name, email, password, created_by, created_on, last_modified_by, last_modified_on,
           deleted_by, deleted_on, active, deleted, remark, version, verified FROM client.client_users;

CREATE OR REPLACE VIEW system.users AS SELECT * FROM system.system_users;
CREATE OR REPLACE VIEW client.users AS SELECT * FROM client.client_users;
