ALTER TABLE users DROP CONSTRAINT users_role_chk;
ALTER TABLE users ADD CONSTRAINT users_role_chk
    CHECK (role IN ('CONDUCTEUR', 'ADMINISTRATEUR', 'SUPER_ADMINISTRATEUR'));

ALTER TABLE consent_subjects DROP CONSTRAINT consent_subjects_role_chk;
ALTER TABLE consent_subjects ADD CONSTRAINT consent_subjects_role_chk
    CHECK (role IN ('CONDUCTEUR', 'ADMINISTRATEUR', 'SUPER_ADMINISTRATEUR'));
