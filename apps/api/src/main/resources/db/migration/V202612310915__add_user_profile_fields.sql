-- Story 1.7: Add staff profile fields and avatar reference to "user".
-- Column "phone" is created by V202612292310__add_user_resident_registration_columns.sql;
-- only add the stricter length/content constraint here.
ALTER TABLE "user"
	ADD COLUMN year_of_birth integer NULL,
	ADD COLUMN email text NULL,
	ADD COLUMN avatar_image_id uuid NULL REFERENCES image (id) ON DELETE RESTRICT,
	ADD COLUMN position text NULL;

ALTER TABLE "user"
	ADD CONSTRAINT chk_user_year_of_birth_range
		CHECK (year_of_birth IS NULL OR (year_of_birth >= 1900 AND year_of_birth <= 2100)),
	ADD CONSTRAINT chk_user_phone_valid
		CHECK (phone IS NULL OR (btrim(phone) <> '' AND char_length(phone) <= 20)),
	ADD CONSTRAINT chk_user_email_valid
		CHECK (email IS NULL OR (btrim(email) <> '' AND char_length(email) <= 254)),
	ADD CONSTRAINT chk_user_position_valid
		CHECK (position IS NULL OR (btrim(position) <> '' AND char_length(position) <= 120));

CREATE INDEX idx_user_avatar_image_id
	ON "user" (avatar_image_id)
	WHERE avatar_image_id IS NOT NULL;
