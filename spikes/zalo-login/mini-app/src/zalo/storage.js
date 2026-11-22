// Mọi lời gọi zmp-sdk của spike nằm trong src/zalo/ (AD-24).
import { nativeStorage } from "zmp-sdk";

// Đồng bộ. Giới hạn 5 MB, đầy thì Zalo xóa dữ liệu cũ nhất (zmp-sdk 2.53.4). Tài liệu nói dev rơi về Local Storage,
// nhưng trình giả lập `zmp start` (zmp-cli 4.0.7) trả -1404: chỉ kiểm được trên điện thoại.
export const setItem = (key, value) => nativeStorage.setItem(key, value);
export const getItem = (key) => nativeStorage.getItem(key);
export const removeItem = (key) => nativeStorage.removeItem(key);
export const getStorageInfo = () => nativeStorage.getStorageInfo();
