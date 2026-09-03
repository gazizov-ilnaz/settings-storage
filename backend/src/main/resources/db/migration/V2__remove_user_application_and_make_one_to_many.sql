ALTER TABLE applications
    ADD COLUMN account_id INTEGER;

UPDATE applications
SET account_id = sub.account_id FROM (
    SELECT DISTINCT ON (application_id) application_id, account_id
    FROM user_application
    ORDER BY application_id ASC
) sub
WHERE applications.id = sub.application_id;

DROP TABLE IF EXISTS user_application CASCADE;

-- ALTER TABLE applications
--     ALTER COLUMN account_id SET NOT NULL;