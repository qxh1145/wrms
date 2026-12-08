/** Điểm vào duy nhất import zmp-sdk (AD-24). */
import { chooseImage, nativeStorage, openOutApp } from "zmp-sdk";
import { bindChooseImage } from "./media.js";
import { bindOpenLinkFromSdk } from "./open-link.js";
import { bindNativeStorage } from "./storage.js";

export function bindZaloSdkStorage() {
  bindNativeStorage(nativeStorage);
  bindOpenLinkFromSdk({ openOutApp });
  bindChooseImage(chooseImage);
}
