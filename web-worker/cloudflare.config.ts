import { defineConfig } from "cf/config";

export default defineConfig(() => ({
  worker: {
    name: "zora-community-web",
    main: "./src/index.ts",
    compatibilityDate: "2026-12-04",
    assets: {
      directory: "../build/dist/wasmJs/productionExecutable",
      binding: "ASSETS",
    },
  },
}));
