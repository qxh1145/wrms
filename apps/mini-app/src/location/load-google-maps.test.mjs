import assert from "node:assert/strict";
import { test } from "node:test";

import { loadGoogleMaps, resetGoogleMapsLoaderForTests } from "./load-google-maps.js";

test("thiếu khóa thì không nạp SDK", async () => {
  resetGoogleMapsLoaderForTests();
  await assert.rejects(() => loadGoogleMaps("  "), /missing-maps-key/);
});

test("loader chỉ gọi setOptions/importLibrary một lần cho cùng khóa", async () => {
  resetGoogleMapsLoaderForTests();
  let setCalls = 0;
  let importCalls = 0;
  const loader = {
    setOptions() {
      setCalls += 1;
    },
    async importLibrary(name) {
      importCalls += 1;
      assert.equal(name, "maps");
      return { Map: function Map() {} };
    },
  };
  const first = await loadGoogleMaps("browser-key", loader);
  const second = await loadGoogleMaps("browser-key", loader);
  assert.equal(first, second);
  assert.equal(setCalls, 1);
  assert.equal(importCalls, 1);
});
