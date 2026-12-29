-- Coordinates now go to VietMap instead of Google Maps Platform (AD-21, decision 63).
-- Replace only that phrase, so an Admin's other edits to consent_text are kept, and bump
-- consent_version so residents who accepted the old text are asked again (FR-8).
DO $$
BEGIN
    UPDATE setting
    SET value = replace(value, 'tọa độ gửi tới Map Service (Google Maps Platform)', 'tọa độ gửi tới dịch vụ VietMap để đổi sang địa chỉ'),
        updated_at = now()
    WHERE key = 'consent_text'
      AND value_type = 'STRING'
      AND strpos(value, 'tọa độ gửi tới Map Service (Google Maps Platform)') > 0;

    IF FOUND THEN
        UPDATE setting
        SET value = (value::integer + 1)::text,
            updated_at = now()
        WHERE key = 'consent_version'
          AND value_type = 'INTEGER'
          AND value ~ '^[0-9]+$';
    END IF;
END $$;
