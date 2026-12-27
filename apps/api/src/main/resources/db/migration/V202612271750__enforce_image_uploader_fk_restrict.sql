-- Story 1.5 (AC8): explicitly enforce ON DELETE RESTRICT on image.uploader_id -> "user"(id).
ALTER TABLE image
    DROP CONSTRAINT image_uploader_id_fkey,
    ADD CONSTRAINT image_uploader_id_fkey
        FOREIGN KEY (uploader_id) REFERENCES "user" (id) ON DELETE RESTRICT;
