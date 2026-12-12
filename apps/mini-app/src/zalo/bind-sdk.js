/** Điểm vào duy nhất import zmp-sdk (AD-24). */
import { chooseImage, nativeStorage, openOutApp } from "zmp-sdk";
import { bindChooseImage } from "./media.js";
import { bindOpenLinkFromSdk } from "./open-link.js";
import { bindNativeStorage } from "./storage.js";

/** Gắn mọi API zmp-sdk vỏ đang dùng: nativeStorage, openOutApp, chooseImage. */
export function bindZaloSdk() {
  bindNativeStorage(nativeStorage);
  bindOpenLinkFromSdk({ openOutApp });
  bindChooseImage(chooseImage);
}
