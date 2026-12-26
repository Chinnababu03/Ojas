-- ============================================================================
-- Ojas — Isolated Postgres Schema (`ojas`), RLS, Atomic Sync RPC & Private Storage
-- Zero collision with `public` or any other schema (does NOT use `sanctuary`).
-- Uses native Supabase Auth (`auth.users`, `auth.uid()`).
--
-- After applying this migration in Supabase SQL Editor:
--   Expose `ojas` in Supabase Dashboard -> Settings -> Integrations -> Data API -> Exposed schemas
-- ============================================================================

CREATE SCHEMA IF NOT EXISTS ojas;

REVOKE ALL ON SCHEMA ojas FROM PUBLIC;
REVOKE ALL ON SCHEMA ojas FROM anon;
GRANT USAGE ON SCHEMA ojas TO authenticated;

-- 1. User Profiles (`ojas.profiles`)
CREATE TABLE IF NOT EXISTS ojas.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    display_name TEXT NOT NULL DEFAULT '' CHECK (char_length(display_name) <= 40),
    daily_intention TEXT NOT NULL DEFAULT 'Take a breath. Today is yours to shape, gently.' CHECK (char_length(daily_intention) <= 140),
    locale TEXT NOT NULL DEFAULT 'en-IN',
    currency TEXT NOT NULL DEFAULT 'INR',
    theme TEXT NOT NULL DEFAULT 'PEARL',
    surface_style TEXT NOT NULL DEFAULT 'FROST',
    hydration_target INT NOT NULL DEFAULT 8 CHECK (hydration_target BETWEEN 1 AND 24),
    monthly_income_inr NUMERIC(14, 2) NOT NULL DEFAULT 0 CHECK (monthly_income_inr >= 0),
    savings_target_inr NUMERIC(14, 2) NOT NULL DEFAULT 50000 CHECK (savings_target_inr >= 0),
    no_spend_streak INT NOT NULL DEFAULT 0 CHECK (no_spend_streak >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 2. Full Offline/Online Sync Snapshots (`ojas.user_snapshots`)
CREATE TABLE IF NOT EXISTS ojas.user_snapshots (
    user_id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    schema_version INT NOT NULL DEFAULT 1 CHECK (schema_version >= 1),
    state JSONB NOT NULL CHECK (octet_length(state::text) <= 2000000),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Explicit table grants (authenticated only, never anon/public)
REVOKE ALL ON TABLE ojas.profiles FROM PUBLIC, anon;
REVOKE ALL ON TABLE ojas.user_snapshots FROM PUBLIC, anon;
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE ojas.profiles TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE ojas.user_snapshots TO authenticated;

-- Enable & force RLS on every table
ALTER TABLE ojas.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE ojas.profiles FORCE ROW LEVEL SECURITY;
ALTER TABLE ojas.user_snapshots ENABLE ROW LEVEL SECURITY;
ALTER TABLE ojas.user_snapshots FORCE ROW LEVEL SECURITY;

-- Policies for `ojas.profiles`
DROP POLICY IF EXISTS "ojas_profiles_select_own" ON ojas.profiles;
CREATE POLICY "ojas_profiles_select_own"
    ON ojas.profiles FOR SELECT
    TO authenticated
    USING ((SELECT auth.uid()) = id);

DROP POLICY IF EXISTS "ojas_profiles_insert_own" ON ojas.profiles;
CREATE POLICY "ojas_profiles_insert_own"
    ON ojas.profiles FOR INSERT
    TO authenticated
    WITH CHECK ((SELECT auth.uid()) = id);

DROP POLICY IF EXISTS "ojas_profiles_update_own" ON ojas.profiles;
CREATE POLICY "ojas_profiles_update_own"
    ON ojas.profiles FOR UPDATE
    TO authenticated
    USING ((SELECT auth.uid()) = id)
    WITH CHECK ((SELECT auth.uid()) = id);

DROP POLICY IF EXISTS "ojas_profiles_delete_own" ON ojas.profiles;
CREATE POLICY "ojas_profiles_delete_own"
    ON ojas.profiles FOR DELETE
    TO authenticated
    USING ((SELECT auth.uid()) = id);

-- Policies for `ojas.user_snapshots`
DROP POLICY IF EXISTS "ojas_snapshots_select_own" ON ojas.user_snapshots;
CREATE POLICY "ojas_snapshots_select_own"
    ON ojas.user_snapshots FOR SELECT
    TO authenticated
    USING ((SELECT auth.uid()) = user_id);

DROP POLICY IF EXISTS "ojas_snapshots_insert_own" ON ojas.user_snapshots;
CREATE POLICY "ojas_snapshots_insert_own"
    ON ojas.user_snapshots FOR INSERT
    TO authenticated
    WITH CHECK ((SELECT auth.uid()) = user_id);

DROP POLICY IF EXISTS "ojas_snapshots_update_own" ON ojas.user_snapshots;
CREATE POLICY "ojas_snapshots_update_own"
    ON ojas.user_snapshots FOR UPDATE
    TO authenticated
    USING ((SELECT auth.uid()) = user_id)
    WITH CHECK ((SELECT auth.uid()) = user_id);

DROP POLICY IF EXISTS "ojas_snapshots_delete_own" ON ojas.user_snapshots;
CREATE POLICY "ojas_snapshots_delete_own"
    ON ojas.user_snapshots FOR DELETE
    TO authenticated
    USING ((SELECT auth.uid()) = user_id);

-- 3. Atomic Compare-and-Swap Snapshot Sync RPC (SECURITY INVOKER respects RLS!)
CREATE OR REPLACE FUNCTION ojas.upsert_snapshot_if_match(
    p_schema_version INT,
    p_state JSONB,
    p_expected_updated_at TIMESTAMPTZ DEFAULT NULL,
    p_force BOOLEAN DEFAULT FALSE
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY INVOKER
SET search_path = ''
AS $$
DECLARE
    v_uid UUID := (SELECT auth.uid());
    v_existing RECORD;
    v_now TIMESTAMPTZ := now();
BEGIN
    IF v_uid IS NULL THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'Not authenticated');
    END IF;

    SELECT schema_version, updated_at
      INTO v_existing
      FROM ojas.user_snapshots
     WHERE user_id = v_uid
     FOR UPDATE;

    IF FOUND THEN
        IF v_existing.schema_version > p_schema_version THEN
            RETURN jsonb_build_object(
                'ok', FALSE,
                'newer_schema', TRUE,
                'server_updated_at', v_existing.updated_at
            );
        END IF;

        IF NOT p_force AND (
            p_expected_updated_at IS NULL
            OR v_existing.updated_at <> p_expected_updated_at
        ) THEN
            RETURN jsonb_build_object(
                'ok', FALSE,
                'conflict', TRUE,
                'server_updated_at', v_existing.updated_at
            );
        END IF;

        UPDATE ojas.user_snapshots
           SET schema_version = p_schema_version,
               state = p_state,
               updated_at = v_now
         WHERE user_id = v_uid;
    ELSE
        INSERT INTO ojas.user_snapshots (user_id, schema_version, state, updated_at)
        VALUES (v_uid, p_schema_version, p_state, v_now);
    END IF;

    RETURN jsonb_build_object('ok', TRUE, 'updated_at', v_now);
END;
$$;

REVOKE ALL ON FUNCTION ojas.upsert_snapshot_if_match(INT, JSONB, TIMESTAMPTZ, BOOLEAN) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION ojas.upsert_snapshot_if_match(INT, JSONB, TIMESTAMPTZ, BOOLEAN) TO authenticated;

-- 4. Private Storage Bucket for Moment Photos (`ojas-moments`)
INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES (
    'ojas-moments',
    'ojas-moments',
    FALSE,
    2097152, -- 2 MB max per compressed JPEG/PNG/WebP
    ARRAY['image/jpeg', 'image/png', 'image/webp']
)
ON CONFLICT (id) DO NOTHING;

DROP POLICY IF EXISTS "ojas_moments_select_own" ON storage.objects;
CREATE POLICY "ojas_moments_select_own"
    ON storage.objects FOR SELECT
    TO authenticated
    USING (bucket_id = 'ojas-moments' AND (storage.foldername(name))[1] = (SELECT auth.uid())::text);

DROP POLICY IF EXISTS "ojas_moments_insert_own" ON storage.objects;
CREATE POLICY "ojas_moments_insert_own"
    ON storage.objects FOR INSERT
    TO authenticated
    WITH CHECK (bucket_id = 'ojas-moments' AND (storage.foldername(name))[1] = (SELECT auth.uid())::text);

DROP POLICY IF EXISTS "ojas_moments_update_own" ON storage.objects;
CREATE POLICY "ojas_moments_update_own"
    ON storage.objects FOR UPDATE
    TO authenticated
    USING (bucket_id = 'ojas-moments' AND (storage.foldername(name))[1] = (SELECT auth.uid())::text)
    WITH CHECK (bucket_id = 'ojas-moments' AND (storage.foldername(name))[1] = (SELECT auth.uid())::text);

DROP POLICY IF EXISTS "ojas_moments_delete_own" ON storage.objects;
CREATE POLICY "ojas_moments_delete_own"
    ON storage.objects FOR DELETE
    TO authenticated
    USING (bucket_id = 'ojas-moments' AND (storage.foldername(name))[1] = (SELECT auth.uid())::text);
