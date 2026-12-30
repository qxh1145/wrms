-- Update the legacy PR #38 default consent_text ("24 tháng") in existing databases
-- without overwriting values already customized by an Admin, and bump consent_version.
DO $$
BEGIN
    UPDATE setting
    SET value = 'Khi gửi phản ánh qua hệ thống WRMS, bạn đồng ý cho UBND phường thu thập và xử lý ảnh hiện trường, vị trí và thông tin liên hệ (họ tên, số điện thoại) nhằm tiếp nhận, xác minh và giải quyết phản ánh. Dữ liệu được xem bởi Admin và Cán bộ phường của UBND phường, Lãnh đạo UBND phường, Cán bộ phòng ban được giao việc. Thời hạn lưu trữ: dữ liệu chi tiết của phản ánh bị từ chối và ảnh bị loại được ẩn rồi xóa sau 90 ngày; các phản ánh khác được lưu trữ trong 5 năm (theo cấu hình hiện hành của hệ thống; nếu thời hạn lưu trữ thay đổi, UBND phường sẽ cập nhật nội dung đồng ý này). WRMS không gửi ảnh, mô tả hay thông tin liên hệ của Người gửi ra ngoài UBND phường, ngoại lệ duy nhất là tọa độ gửi tới Map Service (Google Maps Platform). Khi phường chuyển việc lên cấp trên, báo Công an phường hoặc đơn vị thu gom chất thải nguy hại, cán bộ có thể chia sẻ ảnh, mô tả, vị trí, không kèm họ tên và số điện thoại của Người gửi.',
        updated_at = now()
    WHERE key = 'consent_text'
      AND value_type = 'STRING'
      AND value = 'Khi gửi phản ánh qua hệ thống WRMS, bạn đồng ý cho UBND phường thu thập và xử lý ảnh hiện trường, vị trí và thông tin liên hệ (họ tên, số điện thoại) nhằm tiếp nhận, xác minh và giải quyết phản ánh. Dữ liệu được xem bởi Admin và Cán bộ phường của UBND phường, Lãnh đạo UBND phường, Cán bộ phòng ban được giao việc. Thời hạn lưu trữ: dữ liệu chi tiết của phản ánh bị từ chối và ảnh bị loại được ẩn rồi xóa sau 90 ngày (mặc định 90 ngày, đặt trong setting); các phản ánh khác được lưu trữ trong 24 tháng (mặc định 24 tháng, đặt trong setting). WRMS không gửi ảnh, mô tả hay thông tin liên hệ của Người gửi ra ngoài UBND phường, ngoại lệ duy nhất là tọa độ gửi tới Map Service (Google Maps Platform). Khi phường chuyển việc lên cấp trên, báo Công an phường hoặc đơn vị thu gom chất thải nguy hại, cán bộ có thể chia sẻ ảnh, mô tả, vị trí, không kèm họ tên và số điện thoại của Người gửi.';

    IF FOUND THEN
        UPDATE setting
        SET value = (value::integer + 1)::text,
            updated_at = now()
        WHERE key = 'consent_version'
          AND value_type = 'INTEGER'
          AND value ~ '^[0-9]+$';
    END IF;
END $$;
