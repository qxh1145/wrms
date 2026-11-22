// S7: gói React 19 cùng workspace với Mini App React 18 phải tự giải ra React 19.
import React from "react";

console.log(React.version);
if (!React.version.startsWith("19.")) process.exit(1);
