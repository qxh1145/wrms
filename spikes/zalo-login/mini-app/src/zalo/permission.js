// Mọi lời gọi zmp-sdk của spike nằm trong src/zalo/ (AD-24).
import { getLocation, getPhoneNumber } from "zmp-sdk";

// Trả `{ token }`: dùng một lần, hạn 2 phút; backend đổi token lấy dữ liệu qua Graph /v2.0/me/info.
export const getPhoneToken = () => getPhoneNumber();
export const getLocationToken = () => getLocation();
