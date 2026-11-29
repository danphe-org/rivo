DO $$
DECLARE
    compatibility_view text;
BEGIN
    FOR compatibility_view IN
        SELECT viewname
        FROM pg_catalog.pg_views
        WHERE schemaname = 'public'
          AND viewname IN (
              'users', 'user_roles', 'match_requests',
              'master_data', 'master_data_items', 'audit_logs'
          )
    LOOP
        EXECUTE format('DROP VIEW public.%I RESTRICT', compatibility_view);
    END LOOP;
END;
$$;
