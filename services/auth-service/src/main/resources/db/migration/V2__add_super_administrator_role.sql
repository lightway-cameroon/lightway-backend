ALTER TABLE credentials DROP CONSTRAINT credentials_role_chk;
ALTER TABLE credentials ADD CONSTRAINT credentials_role_chk
    CHECK (role IN ('CONDUCTEUR', 'ADMINISTRATEUR', 'SUPER_ADMINISTRATEUR'));
