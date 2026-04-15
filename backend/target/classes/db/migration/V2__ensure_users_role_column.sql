DO $$
BEGIN
  IF EXISTS (
    SELECT 1
    FROM information_schema.tables
    WHERE table_schema = 'public' AND table_name = 'users'
  ) THEN
    ALTER TABLE public.users
      ADD COLUMN IF NOT EXISTS role VARCHAR(20);

    UPDATE public.users
    SET role = 'STUDENT'
    WHERE role IS NULL OR TRIM(role) = '';

    ALTER TABLE public.users
      ALTER COLUMN role SET DEFAULT 'STUDENT';

    ALTER TABLE public.users
      ALTER COLUMN role SET NOT NULL;
  END IF;
END $$;
