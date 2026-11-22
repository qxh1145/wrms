// Mọi lời gọi zmp-sdk của spike nằm trong src/zalo/ (AD-24).
import { chooseImage, openMediaPicker } from "zmp-sdk";

// Cả album và camera: Zalo cho người dùng chọn nguồn, để thử cả hai đường trong một nút.
export const pickImage = () => chooseImage({ sourceType: ["album", "camera"], count: 1 });

// Zalo tự POST multipart (trường `file`) tới serverUploadUrl; `data` là thân response của server. compressLevel 0 = ảnh gốc.
export const pickAndUploadImage = (serverUploadUrl) =>
  openMediaPicker({ type: "photo", serverUploadUrl, compressLevel: 0 });
