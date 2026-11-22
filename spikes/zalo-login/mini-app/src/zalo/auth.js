// Mọi lời gọi zmp-sdk của spike nằm trong src/zalo/ (AD-24).
import { getAccessToken } from "zmp-sdk";

export const getZaloAccessToken = () => getAccessToken();
