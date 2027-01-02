import assert from "node:assert/strict";
import { test } from "node:test";

import { hasWebGl } from "./webgl.js";

test("hasWebGl không ném khi document không có canvas WebGL", () => {
  const previous = globalThis.document;
  globalThis.document = {
    createElement() {
      return {
        getContext() {
          return null;
        },
      };
    },
  };
  try {
    assert.equal(hasWebGl(), false);
  } finally {
    globalThis.document = previous;
  }
});
