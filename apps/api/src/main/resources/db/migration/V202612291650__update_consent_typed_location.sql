-- A location typed by the resident is also sent to VietMap (AD-21 rule 5, decision 64).
-- Replace only that phrase, so an Admin's other edits to consent_text are kept, and bump
-- consent_version so residents who accepted the old text are asked again (FR-8).
DO $$
BEGIN
    UPDATE setting
    SET value = replace(value, 'tọa độ gửi tới dịch vụ VietMap để đổi sang địa chỉ', 'tọa độ và vị trí Người gửi tự nhập, gửi tới dịch vụ VietMap để đổi thành địa chỉ hoặc tọa độ'),
        updated_at = now()
    WHERE key = 'consent_text'
      AND value_type = 'STRING'
      AND strpos(value, 'tọa độ gửi tới dịch vụ VietMap để đổi sang địa chỉ') > 0;

    IF FOUND THEN
        UPDATE setting
        SET value = (value::integer + 1)::text,
            updated_at = now()
        WHERE key = 'consent_version'
          AND value_type = 'INTEGER'
          AND value ~ '^[0-9]+$';
    END IF;
END $$;
