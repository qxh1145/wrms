/** Điểm vào duy nhất import zmp-sdk (AD-24). */
import { chooseImage, getAccessToken, getPhoneNumber, nativeStorage, openOutApp } from "zmp-sdk";
import { bindGetAccessToken } from "./auth.js";
import { bindChooseImage } from "./media.js";
import { bindOpenLinkFromSdk } from "./open-link.js";
import { bindGetPhoneNumber } from "./phone.js";
import { bindNativeStorage } from "./storage.js";

/** Gắn mọi API zmp-sdk vỏ đang dùng: nativeStorage, openOutApp, chooseImage, getAccessToken, getPhoneNumber. */
export function bindZaloSdk() {
  bindNativeStorage(nativeStorage);
  bindOpenLinkFromSdk({ openOutApp });
  bindChooseImage(chooseImage);
  bindGetAccessToken(getAccessToken);
  bindGetPhoneNumber(getPhoneNumber);
}
