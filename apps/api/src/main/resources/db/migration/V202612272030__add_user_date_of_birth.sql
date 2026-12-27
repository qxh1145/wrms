-- Story 1.7 follow-up: Add full date_of_birth column while preserving year_of_birth for backward compatibility.
ALTER TABLE "user"
	ADD COLUMN date_of_birth date NULL;

ALTER TABLE "user"
	ADD CONSTRAINT chk_user_date_of_birth_range
		CHECK (date_of_birth IS NULL OR (date_of_birth >= DATE '1900-01-01' AND date_of_birth <= DATE '2100-12-31'));
