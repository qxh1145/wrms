ALTER TABLE "user"
	ADD COLUMN unit_id uuid NULL REFERENCES unit (id) ON DELETE RESTRICT;

ALTER TABLE "user"
	ADD CONSTRAINT chk_user_unit_only_task_assignee
	CHECK (role = 'TASK_ASSIGNEE' OR unit_id IS NULL);

CREATE INDEX idx_user_unit_id ON "user" (unit_id) WHERE unit_id IS NOT NULL;
CREATE INDEX idx_user_staff_username_lower_id
	ON "user" (lower(username), id)
	WHERE role <> 'RESIDENT';
